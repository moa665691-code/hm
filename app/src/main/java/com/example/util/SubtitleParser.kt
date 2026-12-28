package com.example.util

import android.content.Context
import android.net.Uri
import com.example.data.model.SubtitleCue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object SubtitleParser {

    suspend fun parseFromUri(context: Context, uri: Uri, displayName: String?): List<SubtitleCue> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).readText()
                }?.let { content ->
                    parseContent(content, displayName.orEmpty())
                } ?: emptyList()
            }.getOrDefault(emptyList())
        }

    fun parseContent(raw: String, fileName: String = ""): List<SubtitleCue> {
        val text = raw.removePrefix("\uFEFF").replace("\r\n", "\n").replace("\r", "\n")
        val lower = fileName.lowercase()
        return when {
            lower.endsWith(".ass") || lower.endsWith(".ssa") || text.contains("[Events]") -> parseAssSsa(text)
            lower.endsWith(".vtt") || text.trimStart().startsWith("WEBVTT") -> parseSrtOrVtt(text)
            else -> parseSrtOrVtt(text)
        }.sortedBy { it.startMs }
    }

    private fun parseSrtOrVtt(text: String): List<SubtitleCue> {
        val cues = mutableListOf<SubtitleCue>()
        val blocks = text.split(Regex("\\n{2,}"))
        val timeRegex = Regex(
            """(?:(\d{1,2}):)?(\d{2}):(\d{2})[.,](\d{3})\s*-->\s*(?:(\d{1,2}):)?(\d{2}):(\d{2})[.,](\d{3})"""
        )

        for (block in blocks) {
            val lines = block.lines().map { it.trimEnd() }.filter { it.isNotBlank() }
            if (lines.isEmpty()) continue
            val timeLineIndex = lines.indexOfFirst { timeRegex.containsMatchIn(it) }
            if (timeLineIndex < 0) continue

            val match = timeRegex.find(lines[timeLineIndex]) ?: continue
            val startMs = toMillis(
                hours = match.groupValues[1].toLongOrNull() ?: 0L,
                minutes = match.groupValues[2].toLongOrNull() ?: 0L,
                seconds = match.groupValues[3].toLongOrNull() ?: 0L,
                millis = match.groupValues[4].toLongOrNull() ?: 0L,
            )
            val endMs = toMillis(
                hours = match.groupValues[5].toLongOrNull() ?: 0L,
                minutes = match.groupValues[6].toLongOrNull() ?: 0L,
                seconds = match.groupValues[7].toLongOrNull() ?: 0L,
                millis = match.groupValues[8].toLongOrNull() ?: 0L,
            )
            val cueBody = lines.drop(timeLineIndex + 1)
                .joinToString("\n")
                .let(::stripFormattingTags)
                .trim()
            if (cueBody.isNotEmpty() && endMs > startMs) {
                cues.add(SubtitleCue(startMs = startMs, endMs = endMs, text = cueBody))
            }
        }
        return cues
    }

    private fun parseAssSsa(text: String): List<SubtitleCue> {
        val cues = mutableListOf<SubtitleCue>()
        var inEvents = false
        var startIdx = -1
        var endIdx = -1
        var textIdx = -1
        var totalFields = 0

        for (rawLine in text.lines()) {
            val line = rawLine.trim()
            if (line.equals("[Events]", ignoreCase = true)) {
                inEvents = true
                continue
            }
            if (inEvents && line.startsWith("[")) {
                break
            }
            if (!inEvents) continue

            if (line.startsWith("Format:", ignoreCase = true)) {
                val fields = line.substringAfter(":").split(",").map { it.trim().lowercase() }
                startIdx = fields.indexOf("start")
                endIdx = fields.indexOf("end")
                textIdx = fields.indexOf("text")
                totalFields = fields.size
                continue
            }

            if (line.startsWith("Dialogue:", ignoreCase = true) && startIdx >= 0 && endIdx >= 0 && textIdx >= 0) {
                val payload = line.substringAfter(":").trimStart()
                val parts = payload.split(",", limit = totalFields.coerceAtLeast(textIdx + 1))
                if (parts.size > textIdx) {
                    val startMs = parseAssTimestamp(parts[startIdx].trim())
                    val endMs = parseAssTimestamp(parts[endIdx].trim())
                    val clean = parts[textIdx]
                        .replace("\\N", "\n")
                        .replace("\\n", "\n")
                        .replace("\\h", " ")
                        .let(::stripFormattingTags)
                        .trim()
                    if (clean.isNotEmpty() && endMs > startMs) {
                        cues.add(SubtitleCue(startMs = startMs, endMs = endMs, text = clean))
                    }
                }
            }
        }
        return cues
    }

    private fun parseAssTimestamp(raw: String): Long {
        val match = Regex("""(\d+):(\d{2}):(\d{2})[.](\d{1,3})""").find(raw) ?: return 0L
        val h = match.groupValues[1].toLongOrNull() ?: 0L
        val m = match.groupValues[2].toLongOrNull() ?: 0L
        val s = match.groupValues[3].toLongOrNull() ?: 0L
        val fracStr = match.groupValues[4]
        val ms = when (fracStr.length) {
            1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
            2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
            else -> fracStr.take(3).toLongOrNull() ?: 0L
        }
        return toMillis(h, m, s, ms)
    }

    private fun stripFormattingTags(text: String): String {
        return text
            .replace(Regex("""\{[^}]*\}"""), "") // ASS/SSA override tags
            .replace(Regex("""<[^>]+>"""), "")   // HTML/VTT tags
            .trim()
    }

    private fun toMillis(hours: Long, minutes: Long, seconds: Long, millis: Long): Long {
        return (hours * 3600L + minutes * 60L + seconds) * 1000L + millis
    }

    fun findActiveCueText(cues: List<SubtitleCue>, positionMs: Long, offsetMs: Long): String? {
        if (cues.isEmpty()) return null
        val adjusted = positionMs - offsetMs
        // Binary search / linear filter supporting overlapping cues
        val active = cues.filter { adjusted in it.startMs..it.endMs }
        return if (active.isEmpty()) null else active.joinToString("\n") { it.text }
    }
}
