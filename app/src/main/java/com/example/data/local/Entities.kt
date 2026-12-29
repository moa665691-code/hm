package com.example.data.local

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val uriString: String,
    val title: String,
    val collection: String = "Local Library",
    val format: String = "MP4",
    val mimeType: String? = null,
    val durationMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val frameRate: Float = 24f,
    val bitrateBps: Long = 0L,
    val videoCodec: String? = null,
    val audioTrackCount: Int = 0,
    val subtitleTrackCount: Int = 0,
    val lastPositionMs: Long = 0L,
    val playCount: Int = 0,
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long = 0L,
    val dateAdded: Long = System.currentTimeMillis(),
    val thumbnailPath: String? = null,
    val notes: String = "",
    val externalSubtitleUri: String? = null,
    val externalSubtitleName: String? = null,
    val subtitleOffsetMs: Long = 0L,
    val isNetworkStream: Boolean = false,
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val isWatched: Boolean
        get() = durationMs > 0L && progressFraction >= 0.92f

    val hasResumeProgress: Boolean
        get() = lastPositionMs > 3000L && !isWatched
}

@Immutable
@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val accentIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "playlist_items",
    primaryKeys = ["playlistId", "videoUri"],
)
data class PlaylistItemEntity(
    val playlistId: Long,
    val videoUri: String,
    val position: Int,
)

@Immutable
@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val videoUri: String,
    val title: String,
    val timestampMs: Long,
)

@Immutable
@Entity(tableName = "eq_presets")
data class EqPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val bandsCsv: String, // 7 comma-separated floats in dB (-12..12)
    val bassBoost: Int = 0, // 0..1000
    val isBuiltIn: Boolean = false,
) {
    fun parseBands(): List<Float> {
        val parsed = bandsCsv.split(",").mapNotNull { it.trim().toFloatOrNull() }
        return if (parsed.size == 7) parsed else List(7) { 0f }
    }
}
