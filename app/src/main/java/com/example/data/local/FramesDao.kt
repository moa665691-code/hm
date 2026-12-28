package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY dateAdded DESC")
    fun observeAllVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE uriString = :uri LIMIT 1")
    fun observeVideo(uri: String): Flow<VideoEntity?>

    @Query("SELECT * FROM videos WHERE uriString = :uri LIMIT 1")
    suspend fun getVideo(uri: String): VideoEntity?

    @Query("SELECT * FROM videos WHERE isFavorite = 1 ORDER BY lastPlayedAt DESC, dateAdded DESC")
    fun observeFavorites(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT 20")
    fun observeRecentlyPlayed(): Flow<List<VideoEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVideo(video: VideoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideo(video: VideoEntity)

    @Update
    suspend fun updateVideo(video: VideoEntity)

    @Query("UPDATE videos SET lastPositionMs = :positionMs, durationMs = CASE WHEN :durationMs > 0 THEN :durationMs ELSE durationMs END, lastPlayedAt = :timestamp WHERE uriString = :uri")
    suspend fun updateProgress(uri: String, positionMs: Long, durationMs: Long, timestamp: Long)

    @Query("UPDATE videos SET playCount = playCount + 1, lastPlayedAt = :timestamp WHERE uriString = :uri")
    suspend fun incrementPlayCount(uri: String, timestamp: Long)

    @Query("UPDATE videos SET isFavorite = :favorite WHERE uriString = :uri")
    suspend fun setFavorite(uri: String, favorite: Boolean)

    @Query("UPDATE videos SET notes = :notes WHERE uriString = :uri")
    suspend fun updateNotes(uri: String, notes: String)

    @Query("UPDATE videos SET title = :title, collection = :collection WHERE uriString = :uri")
    suspend fun updateTitleAndCollection(uri: String, title: String, collection: String)

    @Query("UPDATE videos SET externalSubtitleUri = :subUri, externalSubtitleName = :subName WHERE uriString = :uri")
    suspend fun setExternalSubtitle(uri: String, subUri: String?, subName: String?)

    @Query("UPDATE videos SET subtitleOffsetMs = :offsetMs WHERE uriString = :uri")
    suspend fun setSubtitleOffset(uri: String, offsetMs: Long)

    @Query("UPDATE videos SET audioTrackCount = :audioCount, subtitleTrackCount = :subCount, width = CASE WHEN :width > 0 THEN :width ELSE width END, height = CASE WHEN :height > 0 THEN :height ELSE height END, videoCodec = COALESCE(:videoCodec, videoCodec), frameRate = CASE WHEN :frameRate > 0 THEN :frameRate ELSE frameRate END, bitrateBps = CASE WHEN :bitrateBps > 0 THEN :bitrateBps ELSE bitrateBps END WHERE uriString = :uri")
    suspend fun updateStreamTelemetry(
        uri: String,
        audioCount: Int,
        subCount: Int,
        width: Int,
        height: Int,
        videoCodec: String?,
        frameRate: Float,
        bitrateBps: Long,
    )

    @Query("UPDATE videos SET lastPositionMs = 0, lastPlayedAt = 0, playCount = 0")
    suspend fun clearPlaybackHistory()

    @Query("DELETE FROM videos WHERE uriString = :uri")
    suspend fun deleteVideo(uri: String)
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observeAllPlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlist_items ORDER BY playlistId, position ASC")
    fun observeAllPlaylistItems(): Flow<List<PlaylistItemEntity>>

    @Query("SELECT * FROM playlist_items WHERE playlistId = :playlistId ORDER BY position ASC")
    suspend fun getPlaylistItems(playlistId: Long): List<PlaylistItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: Long)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId")
    suspend fun clearPlaylistItems(playlistId: Long)

    @Query("DELETE FROM playlist_items WHERE videoUri = :videoUri")
    suspend fun removeVideoFromAllPlaylists(videoUri: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistItems(items: List<PlaylistItemEntity>)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND videoUri = :videoUri")
    suspend fun removeVideoFromPlaylist(playlistId: Long, videoUri: String)

    @Transaction
    suspend fun replacePlaylistOrder(playlistId: Long, orderedVideoUris: List<String>) {
        clearPlaylistItems(playlistId)
        insertPlaylistItems(
            orderedVideoUris.mapIndexed { index, uri ->
                PlaylistItemEntity(playlistId = playlistId, videoUri = uri, position = index)
            }
        )
    }
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE videoUri = :videoUri ORDER BY timestampMs ASC")
    fun observeChapters(videoUri: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE videoUri = :videoUri ORDER BY timestampMs ASC")
    suspend fun getChapters(videoUri: String): List<ChapterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Query("DELETE FROM chapters WHERE id = :id")
    suspend fun deleteChapter(id: Long)

    @Query("DELETE FROM chapters WHERE videoUri = :videoUri")
    suspend fun deleteChaptersForVideo(videoUri: String)
}

@Dao
interface EqPresetDao {
    @Query("SELECT * FROM eq_presets ORDER BY isBuiltIn DESC, id ASC")
    fun observePresets(): Flow<List<EqPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: EqPresetEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllPresets(presets: List<EqPresetEntity>)

    @Query("DELETE FROM eq_presets WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomPreset(id: Long)
}
