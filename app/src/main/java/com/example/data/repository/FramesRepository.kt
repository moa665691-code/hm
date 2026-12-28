package com.example.data.repository

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Size
import com.example.data.local.ChapterEntity
import com.example.data.local.EqPresetEntity
import com.example.data.local.FramesDatabase
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistItemEntity
import com.example.data.model.VideoFormatUtils
import com.example.data.local.VideoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

class FramesRepository(private val context: Context) {
    private val db = FramesDatabase.getInstance(context)
    private val videoDao = db.videoDao()
    private val playlistDao = db.playlistDao()
    private val chapterDao = db.chapterDao()
    private val eqPresetDao = db.eqPresetDao()

    private val thumbDir: File by lazy {
        File(context.cacheDir, "frames_thumbs").apply { mkdirs() }
    }

    val allVideos: Flow<List<VideoEntity>> = videoDao.observeAllVideos()
    val favorites: Flow<List<VideoEntity>> = videoDao.observeFavorites()
    val recentlyPlayed: Flow<List<VideoEntity>> = videoDao.observeRecentlyPlayed()
    val allPlaylists: Flow<List<PlaylistEntity>> = playlistDao.observeAllPlaylists()
    val allPlaylistItems: Flow<List<PlaylistItemEntity>> = playlistDao.observeAllPlaylistItems()
    val allEqPresets: Flow<List<EqPresetEntity>> = eqPresetDao.observePresets()

    fun observeVideo(uri: String): Flow<VideoEntity?> = videoDao.observeVideo(uri)
    fun observeChapters(uri: String): Flow<List<ChapterEntity>> = chapterDao.observeChapters(uri)
    suspend fun getVideo(uri: String): VideoEntity? = videoDao.getVideo(uri)

    suspend fun importLocalVideos(uris: List<Uri>, collection: String = "Local Library"): List<VideoEntity> =
        withContext(Dispatchers.IO) {
            val imported = mutableListOf<VideoEntity>()
            for (uri in uris) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                } catch (_: SecurityException) {
                    // Some providers do not support persistable permissions; still import for session
                }
                val entity = extractMetadataForUri(uri, collection = collection, isNetwork = false)
                videoDao.upsertVideo(
                    videoDao.getVideo(entity.uriString)?.copy(
                        thumbnailPath = entity.thumbnailPath ?: videoDao.getVideo(entity.uriString)?.thumbnailPath,
                        durationMs = if (entity.durationMs > 0) entity.durationMs else videoDao.getVideo(entity.uriString)?.durationMs ?: 0L,
                        width = if (entity.width > 0) entity.width else videoDao.getVideo(entity.uriString)?.width ?: 0,
                        height = if (entity.height > 0) entity.height else videoDao.getVideo(entity.uriString)?.height ?: 0,
                    ) ?: entity
                )
                imported.add(entity)
            }
            imported
        }

    suspend fun importStreamUrl(url: String, customTitle: String?, collection: String = "Streams"): VideoEntity =
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(url.trim())
            val guessedName = customTitle?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')?.replace('_', ' ')?.replace('-', ' ')
                ?: "Network Stream"
            val format = VideoFormatUtils.detectContainer(url, null)
            val entity = VideoEntity(
                uriString = uri.toString(),
                title = guessedName,
                collection = collection,
                format = format,
                mimeType = null,
                isNetworkStream = true,
                dateAdded = System.currentTimeMillis(),
            )
            videoDao.upsertVideo(entity)
            entity
        }

    /**
     * Scans device videos via MediaStore, grouping by folder (BUCKET_DISPLAY_NAME).
     * Never overwrites existing user state (progress, favorites, notes, external subtitles).
     * Returns the count of newly discovered videos added to Room.
     */
    suspend fun scanDeviceVideos(): Int = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val projection = buildList {
            add(MediaStore.Video.Media._ID)
            add(MediaStore.Video.Media.DISPLAY_NAME)
            add(MediaStore.Video.Media.TITLE)
            add(MediaStore.Video.Media.DURATION)
            add(MediaStore.Video.Media.SIZE)
            add(MediaStore.Video.Media.WIDTH)
            add(MediaStore.Video.Media.HEIGHT)
            add(MediaStore.Video.Media.MIME_TYPE)
            add(MediaStore.Video.Media.DATE_ADDED)
            add(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
        }.toTypedArray()

        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"
        var newlyAddedCount = 0

        runCatching {
            resolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder,
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME)
                val titleCol = cursor.getColumnIndex(MediaStore.Video.Media.TITLE)
                val durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE)
                val widthCol = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)
                val mimeCol = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE)
                val dateCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
                val bucketCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val contentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                    val uriStr = contentUri.toString()

                    val displayName = if (nameCol >= 0 && !cursor.isNull(nameCol)) cursor.getString(nameCol) else null
                    val rawTitle = if (titleCol >= 0 && !cursor.isNull(titleCol)) cursor.getString(titleCol) else null
                    val durationMs = if (durCol >= 0 && !cursor.isNull(durCol)) cursor.getLong(durCol).coerceAtLeast(0L) else 0L
                    val fileSize = if (sizeCol >= 0 && !cursor.isNull(sizeCol)) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                    val width = if (widthCol >= 0 && !cursor.isNull(widthCol)) cursor.getInt(widthCol).coerceAtLeast(0) else 0
                    val height = if (heightCol >= 0 && !cursor.isNull(heightCol)) cursor.getInt(heightCol).coerceAtLeast(0) else 0
                    val mimeType = if (mimeCol >= 0 && !cursor.isNull(mimeCol)) cursor.getString(mimeCol) else null
                    val dateAddedSec = if (dateCol >= 0 && !cursor.isNull(dateCol)) cursor.getLong(dateCol) else 0L
                    val bucketName = if (bucketCol >= 0 && !cursor.isNull(bucketCol)) cursor.getString(bucketCol) else null

                    val collection = bucketName?.takeIf { it.isNotBlank() } ?: "Device Videos"
                    val nameForFormat = displayName ?: rawTitle ?: "Video"
                    val cleanTitle = (displayName?.substringBeforeLast('.', displayName) ?: rawTitle ?: "Untitled Video")
                        .replace('.', ' ')
                        .replace('_', ' ')
                        .trim()
                        .ifBlank { nameForFormat }

                    val format = VideoFormatUtils.detectContainer(nameForFormat, mimeType)
                    val dateAddedMs = if (dateAddedSec > 0L) dateAddedSec * 1000L else System.currentTimeMillis()
                    val existing = videoDao.getVideo(uriStr)

                    // Cache thumbnail if missing (skip if already generated on disk)
                    val cachedThumbFile = File(thumbDir, "${md5(uriStr)}.jpg")
                    val thumbPath = when {
                        existing?.thumbnailPath != null && File(existing.thumbnailPath).exists() -> existing.thumbnailPath
                        cachedThumbFile.exists() -> cachedThumbFile.absolutePath
                        else -> generateThumbnailForUri(contentUri, cachedThumbFile, durationMs)
                    }

                    val bitrateBps = if (fileSize > 0L && durationMs > 0L) {
                        (fileSize * 8L * 1000L) / durationMs
                    } else 0L

                    if (existing == null) {
                        videoDao.insertVideo(
                            VideoEntity(
                                uriString = uriStr,
                                title = cleanTitle,
                                collection = collection,
                                format = format,
                                mimeType = mimeType,
                                durationMs = durationMs,
                                fileSizeBytes = fileSize,
                                width = width,
                                height = height,
                                bitrateBps = bitrateBps,
                                dateAdded = dateAddedMs,
                                thumbnailPath = thumbPath,
                                isNetworkStream = false,
                            )
                        )
                        newlyAddedCount++
                    } else {
                        // Enrich missing metadata/thumbnail without clobbering user playback state
                        val needsUpdate =
                            (existing.thumbnailPath == null && thumbPath != null) ||
                                (existing.durationMs == 0L && durationMs > 0L) ||
                                (existing.width == 0 && width > 0) ||
                                (existing.height == 0 && height > 0) ||
                                (existing.fileSizeBytes == 0L && fileSize > 0L)
                        if (needsUpdate) {
                            videoDao.updateVideo(
                                existing.copy(
                                    thumbnailPath = existing.thumbnailPath ?: thumbPath,
                                    durationMs = if (existing.durationMs > 0L) existing.durationMs else durationMs,
                                    width = if (existing.width > 0) existing.width else width,
                                    height = if (existing.height > 0) existing.height else height,
                                    fileSizeBytes = if (existing.fileSizeBytes > 0L) existing.fileSizeBytes else fileSize,
                                    bitrateBps = if (existing.bitrateBps > 0L) existing.bitrateBps else bitrateBps,
                                )
                            )
                        }
                    }
                }
            }
        }
        newlyAddedCount
    }

    private fun generateThumbnailForUri(uri: Uri, outFile: File, durationMs: Long): String? {
        // Prefer MediaStore's fast system thumbnailer on Android 10+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val loaded = runCatching {
                context.contentResolver.loadThumbnail(uri, Size(480, 270), null)
            }.getOrNull()
            if (loaded != null) {
                return saveBitmapToFile(loaded, outFile, maxEdge = 480)
            }
        }
        // Fallback to MediaMetadataRetriever
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val captureTimeUs = if (durationMs > 2000L) (durationMs * 1000L) / 5L else 0L
            val frame = retriever.getFrameAtTime(captureTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
                ?: return null
            saveBitmapToFile(frame, outFile, maxEdge = 480)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun saveBitmapToFile(bitmap: Bitmap, outFile: File, maxEdge: Int): String? {
        return runCatching {
            val scaled = scaleBitmap(bitmap, maxEdge = maxEdge)
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 80, fos)
            }
            if (scaled !== bitmap) scaled.recycle()
            bitmap.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    /**
     * Searches the video's folder for a matching SRT, VTT, ASS, or SSA subtitle file.
     * Prefers exact base-name matches (e.g. "Movie.srt"), then language variants (e.g. "Movie.en.srt").
     * Uses both direct File parent directory listing (for file:// or readable DATA paths)
     * and MediaStore.Files query (for content:// URIs within scoped storage limits).
     */
    suspend fun findMatchingSubtitleForVideo(video: VideoEntity): Pair<Uri, String>? =
        withContext(Dispatchers.IO) {
            if (video.isNetworkStream) return@withContext null
            val supportedExts = setOf("srt", "vtt", "ass", "ssa")
            val videoUri = Uri.parse(video.uriString)
            val resolver = context.contentResolver

            var displayName: String? = null
            var relativePath: String? = null
            var dataPath: String? = null

            if (videoUri.scheme == "file") {
                dataPath = videoUri.path
                displayName = dataPath?.substringAfterLast('/')
            } else {
                val projection = buildList {
                    add(OpenableColumns.DISPLAY_NAME)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        add(MediaStore.MediaColumns.RELATIVE_PATH)
                    }
                    @Suppress("DEPRECATION")
                    add(MediaStore.MediaColumns.DATA)
                }.toTypedArray()
                runCatching {
                    resolver.query(videoUri, projection, null, null, null)?.use { c ->
                        if (c.moveToFirst()) {
                            val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (nameIdx >= 0 && !c.isNull(nameIdx)) displayName = c.getString(nameIdx)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                val relIdx = c.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
                                if (relIdx >= 0 && !c.isNull(relIdx)) relativePath = c.getString(relIdx)
                            }
                            @Suppress("DEPRECATION")
                            val dataIdx = c.getColumnIndex(MediaStore.MediaColumns.DATA)
                            if (dataIdx >= 0 && !c.isNull(dataIdx)) dataPath = c.getString(dataIdx)
                        }
                    }
                }
            }

            val baseName = (displayName?.substringBeforeLast('.', displayName.orEmpty())
                ?: video.title).trim()
            if (baseName.length < 2) return@withContext null
            val baseLower = baseName.lowercase()

            fun scoreCandidate(fileName: String): Int {
                val ext = fileName.substringAfterLast('.', "").lowercase()
                if (ext !in supportedExts) return -1
                val stem = fileName.substringBeforeLast('.', "").lowercase()
                return when {
                    stem == baseLower -> 100
                    stem.startsWith("$baseLower.") || stem.startsWith("$baseLower-") || stem.startsWith("${baseLower}_") -> 80
                    stem.startsWith(baseLower) -> 60
                    else -> -1
                }
            }

            // 1. Direct sibling file check when parent directory is readable
            val parentDir = dataPath?.let { runCatching { File(it).parentFile }.getOrNull() }
            if (parentDir != null && parentDir.exists() && parentDir.canRead()) {
                val bestFile = runCatching {
                    parentDir.listFiles()
                        ?.filter { it.isFile && it.canRead() }
                        ?.mapNotNull { f ->
                            val s = scoreCandidate(f.name)
                            if (s > 0) Triple(f, f.name, s) else null
                        }
                        ?.maxByOrNull { it.third }
                }.getOrNull()
                if (bestFile != null) {
                    return@withContext Uri.fromFile(bestFile.first) to bestFile.second
                }
            }

            // 2. MediaStore.Files sibling lookup (same RELATIVE_PATH or parent folder prefix)
            runCatching {
                val filesUri = MediaStore.Files.getContentUri("external")
                val queryProj = buildList {
                    add(MediaStore.Files.FileColumns._ID)
                    add(MediaStore.Files.FileColumns.DISPLAY_NAME)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        add(MediaStore.MediaColumns.RELATIVE_PATH)
                    }
                }.toTypedArray()

                val selection: String
                val selectionArgs: Array<String>
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !relativePath.isNullOrBlank()) {
                    selection = "${MediaStore.MediaColumns.RELATIVE_PATH} = ? AND ${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE ?"
                    selectionArgs = arrayOf(relativePath!!, "$baseName%")
                } else {
                    selection = "${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE ?"
                    selectionArgs = arrayOf("$baseName%")
                }

                var bestMatch: Triple<Uri, String, Int>? = null
                resolver.query(filesUri, queryProj, selection, selectionArgs, null)?.use { c ->
                    val idIdx = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                    val nameIdx = c.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
                    while (c.moveToNext()) {
                        val name = if (nameIdx >= 0 && !c.isNull(nameIdx)) c.getString(nameIdx) else continue
                        val s = scoreCandidate(name)
                        if (s > 0 && (bestMatch == null || s > bestMatch!!.third)) {
                            val subUri = ContentUris.withAppendedId(filesUri, c.getLong(idIdx))
                            bestMatch = Triple(subUri, name, s)
                        }
                    }
                }
                if (bestMatch != null) {
                    return@withContext bestMatch!!.first to bestMatch!!.second
                }
            }

            null
        }

    private fun extractMetadataForUri(uri: Uri, collection: String, isNetwork: Boolean): VideoEntity {
        val resolver = context.contentResolver
        var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "Untitled Video"
        var fileSize = 0L
        val mimeType = runCatching { resolver.getType(uri) }.getOrNull()

        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                            displayName = cursor.getString(nameIdx)
                        }
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            fileSize = cursor.getLong(sizeIdx)
                        }
                    }
                }
        }

        val cleanTitle = displayName.substringBeforeLast('.', displayName)
            .replace('.', ' ')
            .replace('_', ' ')
            .trim()
            .ifBlank { displayName }

        val format = VideoFormatUtils.detectContainer(displayName, mimeType)

        var durationMs = 0L
        var width = 0
        var height = 0
        var bitrateBps = 0L
        var frameRate = 24f
        var thumbPath: String? = null

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            bitrateBps = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toLongOrNull() ?: 0L
            val frameCount = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT)?.toFloatOrNull()
            if (frameCount != null && durationMs > 0L) {
                val computed = frameCount / (durationMs / 1000f)
                if (computed in 10f..144f) frameRate = computed
            }

            val captureTimeUs = if (durationMs > 2000L) (durationMs * 1000L) / 5L else 0L
            val frame = retriever.getFrameAtTime(captureTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
            if (frame != null) {
                val scaled = scaleBitmap(frame, maxEdge = 640)
                val outFile = File(thumbDir, "${md5(uri.toString())}.jpg")
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                }
                if (scaled !== frame) scaled.recycle()
                frame.recycle()
                thumbPath = outFile.absolutePath
            }
        } catch (_: Exception) {
            // Some MKV/AVI/HEVC codecs cannot be read by MediaMetadataRetriever; ExoPlayer/FFmpeg handles playback!
        } finally {
            runCatching { retriever.release() }
        }

        if (bitrateBps == 0L && fileSize > 0L && durationMs > 0L) {
            bitrateBps = (fileSize * 8L * 1000L) / durationMs
        }

        return VideoEntity(
            uriString = uri.toString(),
            title = cleanTitle,
            collection = collection,
            format = format,
            mimeType = mimeType,
            durationMs = durationMs,
            fileSizeBytes = fileSize,
            width = width,
            height = height,
            frameRate = frameRate,
            bitrateBps = bitrateBps,
            lastPositionMs = 0L,
            playCount = 0,
            isFavorite = false,
            lastPlayedAt = 0L,
            dateAdded = System.currentTimeMillis(),
            thumbnailPath = thumbPath,
            isNetworkStream = isNetwork,
        )
    }

    suspend fun extractFramePreview(uriString: String, positionMs: Long): Bitmap? =
        withContext(Dispatchers.IO) {
            if (uriString.startsWith("http://") || uriString.startsWith("https://")) return@withContext null
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, Uri.parse(uriString))
                val frame = retriever.getFrameAtTime(
                    positionMs * 1000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                ) ?: return@withContext null
                val scaled = scaleBitmap(frame, maxEdge = 280)
                if (scaled !== frame) frame.recycle()
                scaled
            } catch (_: Exception) {
                null
            } finally {
                runCatching { retriever.release() }
            }
        }

    suspend fun updateProgress(uri: String, positionMs: Long, durationMs: Long) {
        videoDao.updateProgress(uri, positionMs.coerceAtLeast(0L), durationMs, System.currentTimeMillis())
    }

    suspend fun recordPlaybackStart(uri: String) {
        videoDao.incrementPlayCount(uri, System.currentTimeMillis())
    }

    suspend fun updateStreamTelemetry(
        uri: String,
        audioCount: Int,
        subCount: Int,
        width: Int,
        height: Int,
        videoCodec: String?,
        frameRate: Float,
        bitrateBps: Long,
    ) {
        videoDao.updateStreamTelemetry(uri, audioCount, subCount, width, height, videoCodec, frameRate, bitrateBps)
    }

    suspend fun toggleFavorite(uri: String, current: Boolean) = videoDao.setFavorite(uri, !current)
    suspend fun updateNotes(uri: String, notes: String) = videoDao.updateNotes(uri, notes)
    suspend fun updateTitleAndCollection(uri: String, title: String, collection: String) =
        videoDao.updateTitleAndCollection(uri, title, collection)

    suspend fun setExternalSubtitle(uri: String, subUri: String?, subName: String?) =
        videoDao.setExternalSubtitle(uri, subUri, subName)

    suspend fun setSubtitleOffset(uri: String, offsetMs: Long) =
        videoDao.setSubtitleOffset(uri, offsetMs)

    suspend fun deleteVideo(uri: String) {
        playlistDao.removeVideoFromAllPlaylists(uri)
        chapterDao.deleteChaptersForVideo(uri)
        videoDao.deleteVideo(uri)
    }

    suspend fun clearHistory() = videoDao.clearPlaybackHistory()

    // Playlists
    suspend fun createPlaylist(name: String, description: String, accentIndex: Int): Long {
        return playlistDao.insertPlaylist(
            PlaylistEntity(name = name.trim(), description = description.trim(), accentIndex = accentIndex)
        )
    }

    suspend fun updatePlaylist(playlist: PlaylistEntity) = playlistDao.updatePlaylist(playlist)
    suspend fun deletePlaylist(id: Long) {
        playlistDao.clearPlaylistItems(id)
        playlistDao.deletePlaylist(id)
    }

    suspend fun addVideoToPlaylist(playlistId: Long, videoUri: String) {
        val current = playlistDao.getPlaylistItems(playlistId).map { it.videoUri }
        if (!current.contains(videoUri)) {
            playlistDao.replacePlaylistOrder(playlistId, current + videoUri)
        }
    }

    suspend fun removeVideoFromPlaylist(playlistId: Long, videoUri: String) {
        playlistDao.removeVideoFromPlaylist(playlistId, videoUri)
        val remaining = playlistDao.getPlaylistItems(playlistId).map { it.videoUri }
        playlistDao.replacePlaylistOrder(playlistId, remaining)
    }

    suspend fun reorderPlaylist(playlistId: Long, orderedUris: List<String>) {
        playlistDao.replacePlaylistOrder(playlistId, orderedUris)
    }

    // Chapters
    suspend fun addChapter(videoUri: String, title: String, timestampMs: Long) {
        chapterDao.insertChapter(ChapterEntity(videoUri = videoUri, title = title.trim(), timestampMs = timestampMs))
    }

    suspend fun deleteChapter(chapterId: Long) = chapterDao.deleteChapter(chapterId)

    // EQ Presets
    suspend fun saveCustomEqPreset(name: String, bandsDb: List<Float>, bassBoost: Int): Long {
        val csv = bandsDb.joinToString(",") { "%.1f".format(it) }
        return eqPresetDao.insertPreset(
            EqPresetEntity(name = name.trim(), bandsCsv = csv, bassBoost = bassBoost.coerceIn(0, 1000), isBuiltIn = false)
        )
    }

    suspend fun deleteCustomEqPreset(id: Long) = eqPresetDao.deleteCustomPreset(id)

    fun getFileDisplayName(uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && !c.isNull(idx)) return c.getString(idx)
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "Subtitle"
    }

    private fun scaleBitmap(src: Bitmap, maxEdge: Int): Bitmap {
        val w = src.width
        val h = src.height
        val longest = maxOf(w, h)
        if (longest <= maxEdge) return src
        val ratio = maxEdge.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(src, (w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1), true)
    }

    private fun md5(input: String): String {
        val bytes = MessageDigest.getInstance("MD5").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
