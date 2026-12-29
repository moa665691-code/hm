package com.example.data.model

import androidx.compose.runtime.Immutable
import androidx.media3.common.Player
import java.util.Locale
import kotlin.math.roundToInt

enum class DecoderMode(val label: String, val description: String) {
    AUTO("Auto (HW + FFmpeg)", "Hardware decoders first, FFmpeg fallback for MKV/extra codecs"),
    PREFER_FFMPEG("Prefer FFmpeg", "Prioritize software FFmpeg decoders for maximum compatibility"),
    HARDWARE_ONLY("Hardware Only", "Use Android platform MediaCodec decoders exclusively"),
}

enum class RepeatMode(val label: String) {
    OFF("Off"),
    ALL("Repeat All"),
    ONE("Repeat One");

    fun toMedia3Mode(): Int = when (this) {
        OFF -> Player.REPEAT_MODE_OFF
        ALL -> Player.REPEAT_MODE_ALL
        ONE -> Player.REPEAT_MODE_ONE
    }

    fun next(): RepeatMode = when (this) {
        OFF -> ALL
        ALL -> ONE
        ONE -> OFF
    }
}

enum class AspectMode(val label: String) {
    FIT("Fit"),
    ZOOM("Zoom"),
    FILL("Fill"),
}

enum class LibrarySort(val label: String) {
    RECENT("Recent"),
    TITLE("Title"),
    DURATION("Duration"),
    SIZE("Size"),
    PROGRESS("Progress"),
}

enum class LibraryFilter(val label: String) {
    ALL("All"),
    MKV("MKV"),
    MP4_MOV("MP4 / MOV"),
    WEBM_AVI("WebM / AVI"),
    FAVORITES("Favorites"),
    UNWATCHED("Unwatched"),
}

enum class SubtitleEdgeStyle(val label: String) {
    NONE("Clean"),
    SHADOW("Drop Shadow"),
    OUTLINE("Outline"),
}

@Immutable
data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String,
)

@Immutable
data class AudioTrackOption(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String,
    val codec: String,
    val channels: Int,
    val sampleRateHz: Int,
    val isSelected: Boolean,
    val isSupported: Boolean,
)

@Immutable
data class SubtitleTrackOption(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String,
    val format: String,
    val isSelected: Boolean,
    val isSupported: Boolean,
    val isExternal: Boolean = false,
)

@Immutable
data class PlayerErrorInfo(
    val title: String,
    val message: String,
    val errorCodeName: String,
    val codecHint: String?,
    val canRetryWithFfmpeg: Boolean,
)

@Immutable
data class EqualizerState(
    val activePresetId: Long = 1L,
    val activePresetName: String = "Flat",
    val bandsDb: List<Float> = List(7) { 0f }, // -12f .. +12f
    val bassBoostStrength: Int = 0, // 0 .. 1000
    val volumeBoostPercent: Int = 100, // 100 .. 200 (via LoudnessEnhancer)
    val isEnabled: Boolean = true,
    val hardwareEqAvailable: Boolean = true,
) {
    companion object {
        val BAND_LABELS = listOf("60Hz", "150Hz", "400Hz", "1kHz", "2.4kHz", "6kHz", "15kHz")
        val BAND_FREQUENCIES_HZ = listOf(60, 150, 400, 1000, 2400, 6000, 15000)
    }
}

@Immutable
data class SubtitleStylePrefs(
    val fontSizeSp: Float = 20f,
    val colorArgb: Long = 0xFFFFFFFF,
    val bgOpacity: Float = 0.58f,
    val verticalBias: Float = 0.08f, // distance from bottom (0.04..0.35)
    val edgeStyle: SubtitleEdgeStyle = SubtitleEdgeStyle.SHADOW,
)

@Immutable
data class AppPreferences(
    val decoderMode: DecoderMode = DecoderMode.AUTO,
    val autoPlayNext: Boolean = true,
    val rememberSpeed: Boolean = true,
    val defaultSpeed: Float = 1.0f,
    val defaultSkipSeconds: Int = 10,
    val resumeAutomatically: Boolean = true,
    val subtitleStyle: SubtitleStylePrefs = SubtitleStylePrefs(),
)

object VideoFormatUtils {
    fun formatDuration(ms: Long): String {
        if (ms <= 0L) return "0:00"
        val totalSeconds = ms / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    fun formatDurationCompact(ms: Long): String {
        if (ms <= 0L) return "0m"
        val totalMinutes = ms / 60_000L
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            totalMinutes > 0 -> "${totalMinutes}m"
            else -> "${(ms / 1000L).coerceAtLeast(1)}s"
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "—"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun formatBitrate(bps: Long): String {
        if (bps <= 0L) return "—"
        val mbps = bps / 1_000_000.0
        return if (mbps >= 1.0) {
            String.format(Locale.US, "%.1f Mbps", mbps)
        } else {
            "${(bps / 1000.0).roundToInt()} kbps"
        }
    }

    fun formatSpeed(speed: Float): String {
        val rounded = (speed * 100).roundToInt() / 100f
        return if (rounded == rounded.toInt().toFloat()) {
            "${rounded.toInt()}.0x"
        } else {
            "${rounded.toString().trimEnd('0')}x"
        }
    }

    fun formatOffsetMs(offsetMs: Long): String {
        if (offsetMs == 0L) return "0 ms"
        val sign = if (offsetMs > 0) "+" else ""
        return if (kotlin.math.abs(offsetMs) >= 1000) {
            String.format(Locale.US, "%s%.2fs", sign, offsetMs / 1000.0)
        } else {
            "$sign${offsetMs} ms"
        }
    }

    fun formatResolutionBadge(width: Int, height: Int): String = when {
        width >= 3800 || height >= 2100 -> "4K"
        width >= 2500 || height >= 1400 -> "1440p"
        width >= 1900 || height >= 1060 -> "1080p"
        width >= 1260 || height >= 700 -> "720p"
        height > 0 -> "${height}p"
        else -> "SD"
    }

    fun detectContainer(name: String, mimeType: String?): String {
        val lowerName = name.lowercase(Locale.US)
        val lowerMime = mimeType.orEmpty().lowercase(Locale.US)
        return when {
            lowerName.endsWith(".mkv") || lowerMime.contains("matroska") -> "MKV"
            lowerName.endsWith(".webm") || lowerMime.contains("webm") -> "WEBM"
            lowerName.endsWith(".mov") || lowerMime.contains("quicktime") -> "MOV"
            lowerName.endsWith(".avi") || lowerMime.contains("avi") -> "AVI"
            lowerName.endsWith(".m3u8") || lowerMime.contains("mpegurl") -> "HLS"
            lowerName.endsWith(".mpd") || lowerMime.contains("dash") -> "DASH"
            lowerName.endsWith(".flv") -> "FLV"
            lowerName.endsWith(".wmv") -> "WMV"
            lowerName.endsWith(".ts") || lowerName.endsWith(".m2ts") -> "TS"
            lowerName.endsWith(".mp4") || lowerName.endsWith(".m4v") || lowerMime.contains("mp4") -> "MP4"
            else -> "VIDEO"
        }
    }

    fun humanizeCodec(mime: String?): String {
        val m = mime.orEmpty().lowercase(Locale.US)
        return when {
            m.contains("hevc") || m.contains("h265") -> "HEVC (H.265)"
            m.contains("avc") || m.contains("h264") -> "H.264 / AVC"
            m.contains("av01") || m.contains("av1") -> "AV1"
            m.contains("vp9") -> "VP9"
            m.contains("vp8") -> "VP8"
            m.contains("mp4v") -> "MPEG-4"
            m.contains("eac3") -> "E-AC-3"
            m.contains("ac3") -> "AC-3"
            m.contains("dts") -> "DTS"
            m.contains("truehd") -> "TrueHD"
            m.contains("opus") -> "Opus"
            m.contains("vorbis") -> "Vorbis"
            m.contains("flac") -> "FLAC"
            m.contains("mp4a") || m.contains("aac") -> "AAC"
            m.contains("mpeg") -> "MP3"
            m.contains("subrip") || m.contains("srt") -> "SRT"
            m.contains("ssa") || m.contains("ass") -> "ASS/SSA"
            m.contains("vtt") -> "WebVTT"
            m.contains("pgs") -> "PGS"
            m.contains("dvdsub") -> "VobSub"
            m.isBlank() -> "Unknown"
            else -> mime!!.substringAfter('/').uppercase(Locale.US)
        }
    }
}
