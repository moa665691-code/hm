package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChapterEntity
import com.example.data.local.VideoEntity
import com.example.data.model.VideoFormatUtils
import com.example.ui.components.VideoPosterArt
import com.example.ui.components.pressableScale
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeBright
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.CinemaCharcoal
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.FrostedEspresso
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.OnPosterPrimary
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.TerracottaRose
import com.example.ui.theme.WarmHairline
import com.example.ui.theme.WarmSand
import com.example.viewmodel.PlaylistWithVideos

/**
 * Clean Apple TV / Infuse-style video detail screen:
 * 16:9 widescreen preview player header -> Primary Play/Resume button & action bar ->
 * Chapters & Bookmarks -> Inset-grouped technical specifications & notes.
 */
@Composable
fun VideoDetailScreen(
    video: VideoEntity,
    chapters: List<ChapterEntity>,
    playlists: List<PlaylistWithVideos>,
    onBack: () -> Unit,
    onPlay: (startAtMs: Long?) -> Unit,
    onToggleFavorite: () -> Unit,
    onUpdateNotes: (String) -> Unit,
    onUpdateMeta: (title: String, collection: String) -> Unit,
    onAddToPlaylist: (Long) -> Unit,
    onAddChapter: (title: String, timestampMs: Long) -> Unit,
    onDeleteChapter: (Long) -> Unit,
    onDeleteVideo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var showEditDialog by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showAddChapterDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryCanvas),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        // Widescreen 16:9 Video Preview Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CinemaCharcoal),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .aspectRatio(16f / 9f)
                        .clickable { onPlay(null) },
                ) {
                    VideoPosterArt(video = video, isHero = true, modifier = Modifier.fillMaxSize())
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.45f),
                                    0.4f to Color.Transparent,
                                    1f to IvoryCanvas.copy(alpha = 0.92f),
                                )
                            )
                    )

                    // Top back button
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .testTag("detail_back_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(FrostedEspresso)
                                .border(0.75.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = OnPosterPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    // Format pill
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = FrostedEspresso,
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp),
                    ) {
                        Text(
                            text = buildList {
                                add(video.format)
                                if (video.height > 0) add(VideoFormatUtils.formatResolutionBadge(video.width, video.height))
                            }.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall.copy(color = OnPosterPrimary),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }

                    // Centered Play trigger
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(BurntOrange.copy(alpha = 0.94f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play ${video.title}",
                            tint = OnPosterPrimary,
                            modifier = Modifier.size(34.dp),
                        )
                    }

                    // Bottom progress bar
                    if (video.progressFraction > 0.01f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(Color.White.copy(alpha = 0.22f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(video.progressFraction)
                                    .height(3.dp)
                                    .background(BurntOrangeBright),
                            )
                        }
                    }
                }
            }
        }

        // Title, Metadata Summary, Primary Play Button & Quick Action Row
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = EspressoInk,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    val summary = buildList {
                        add(video.collection)
                        if (video.durationMs > 0L) add(VideoFormatUtils.formatDuration(video.durationMs))
                        if (video.fileSizeBytes > 0L) add(VideoFormatUtils.formatFileSize(video.fileSizeBytes))
                        if (video.playCount > 0) add("Played ${video.playCount}×")
                    }.joinToString(" · ")
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                    )
                }

                // Primary Play / Resume button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onPlay(null) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurntOrange,
                            contentColor = OnPosterPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("detail_play_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (video.hasResumeProgress) {
                                "Resume from ${VideoFormatUtils.formatDuration(video.lastPositionMs)}"
                            } else {
                                "Play video"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }

                    if (video.hasResumeProgress) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PaperElevated,
                            border = BorderStroke(0.75.dp, WarmSand),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { onPlay(0L) },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = "Start over",
                                    tint = EspressoInk,
                                )
                            }
                        }
                    }
                }

                // Quick Action Bar (Favorite, Playlist, Edit, Remove)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DetailActionTile(
                        icon = if (video.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = if (video.isFavorite) "Saved" else "Favorite",
                        tint = if (video.isFavorite) BurntOrangeBright else EspressoInk,
                        onClick = onToggleFavorite,
                        modifier = Modifier.weight(1f).testTag("detail_favorite_button"),
                    )
                    DetailActionTile(
                        icon = Icons.Rounded.CollectionsBookmark,
                        label = "Playlist",
                        onClick = { showPlaylistDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                    DetailActionTile(
                        icon = Icons.Rounded.Edit,
                        label = "Edit",
                        onClick = { showEditDialog = true },
                        modifier = Modifier.weight(1f).testTag("detail_edit_button"),
                    )
                    DetailActionTile(
                        icon = Icons.Rounded.DeleteOutline,
                        label = "Remove",
                        tint = TerracottaRose,
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Chapters & Bookmarks Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Chapters",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = EspressoInk,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                        TextButton(onClick = { showAddChapterDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = BurntOrangeBright, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add marker", color = BurntOrangeBright)
                        }
                    }

                    if (chapters.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PaperElevated,
                            border = BorderStroke(0.75.dp, WarmSand),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAddChapterDialog = true },
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = BurntOrangeBright, modifier = Modifier.size(18.dp))
                                Text(
                                    "No chapter markers yet. Tap to add a timestamp.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                                )
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(chapters, key = { it.id }) { chapter ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PaperElevated,
                                    border = BorderStroke(0.75.dp, WarmSand),
                                    modifier = Modifier
                                        .width(156.dp)
                                        .pressableScale { onPlay(chapter.timestampMs) },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = BurntOrangeContainer,
                                            ) {
                                                Text(
                                                    text = VideoFormatUtils.formatDuration(chapter.timestampMs),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = BurntOrangeBright,
                                                        fontSize = 10.sp,
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete chapter",
                                                tint = EspressoMuted,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { onDeleteChapter(chapter.id) },
                                            )
                                        }
                                        Text(
                                            text = chapter.title,
                                            style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Notes Card
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Notes",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = EspressoInk,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PaperElevated,
                        border = BorderStroke(0.75.dp, WarmSand),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showNotesDialog = true },
                    ) {
                        Text(
                            text = video.notes.ifBlank { "Tap to add playback notes or description..." },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (video.notes.isBlank()) EspressoMuted else EspressoInk,
                            ),
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                // Technical Specifications (Inset-Grouped Table)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "File information",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = EspressoInk,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PaperElevated,
                        border = BorderStroke(0.75.dp, WarmSand),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            SpecRow("Container", video.format)
                            HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 16.dp))
                            SpecRow("Resolution", if (video.width > 0) "${video.width} × ${video.height}" else "Detected on play")
                            HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 16.dp))
                            SpecRow("Video Codec", video.videoCodec ?: "Detected on play")
                            HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 16.dp))
                            SpecRow("Frame Rate", if (video.frameRate > 0f) "${"%.2f".format(video.frameRate)} fps" else "—")
                            HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 16.dp))
                            SpecRow("Bitrate", VideoFormatUtils.formatBitrate(video.bitrateBps))
                            HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 16.dp))
                            SpecRow("File Size", VideoFormatUtils.formatFileSize(video.fileSizeBytes))
                            HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 16.dp))
                            SpecRow("Audio Tracks", if (video.audioTrackCount > 0) "${video.audioTrackCount}" else "Detected on play")
                            HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 16.dp))
                            SpecRow("Subtitles", if (video.subtitleTrackCount > 0) "${video.subtitleTrackCount} embedded" else "None detected yet")
                            video.externalSubtitleName?.let {
                                HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 16.dp))
                                SpecRow("External Sub", it)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var title by remember { mutableStateOf(video.title) }
        var collection by remember { mutableStateOf(video.collection) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Edit Details", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurntOrange, unfocusedBorderColor = WarmHairline),
                    )
                    OutlinedTextField(
                        value = collection,
                        onValueChange = { collection = it },
                        label = { Text("Collection") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurntOrange, unfocusedBorderColor = WarmHairline),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateMeta(title, collection)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurntOrange,
                        contentColor = OnPosterPrimary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = EspressoMuted) }
            },
        )
    }

    if (showNotesDialog) {
        var notes by remember { mutableStateOf(video.notes) }
        AlertDialog(
            onDismissRequest = { showNotesDialog = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Notes", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes or description") },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurntOrange, unfocusedBorderColor = WarmHairline),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateNotes(notes)
                        showNotesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurntOrange,
                        contentColor = OnPosterPrimary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNotesDialog = false }) { Text("Cancel", color = EspressoMuted) }
            },
        )
    }

    if (showAddChapterDialog) {
        var chapterTitle by remember { mutableStateOf("") }
        var secInput by remember { mutableStateOf(((video.lastPositionMs / 1000L).coerceAtLeast(0L)).toString()) }
        AlertDialog(
            onDismissRequest = { showAddChapterDialog = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Add Chapter Marker", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = chapterTitle,
                        onValueChange = { chapterTitle = it },
                        label = { Text("Chapter Title") },
                        placeholder = { Text("Opening Scene") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurntOrange, unfocusedBorderColor = WarmHairline),
                    )
                    OutlinedTextField(
                        value = secInput,
                        onValueChange = { secInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Timestamp (seconds)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurntOrange, unfocusedBorderColor = WarmHairline),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ms = (secInput.toLongOrNull() ?: 0L) * 1000L
                        onAddChapter(chapterTitle.ifBlank { "Chapter" }, ms)
                        showAddChapterDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurntOrange,
                        contentColor = OnPosterPrimary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddChapterDialog = false }) { Text("Cancel", color = EspressoMuted) }
            },
        )
    }

    if (showPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showPlaylistDialog = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Add to Playlist", style = MaterialTheme.typography.titleLarge) },
            text = {
                if (playlists.isEmpty()) {
                    Text(
                        "Create a playlist in the Playlists tab first.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        playlists.forEach { pwv ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CreamSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddToPlaylist(pwv.playlist.id)
                                        showPlaylistDialog = false
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(pwv.playlist.name, style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                                    Text("${pwv.videos.size}", style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPlaylistDialog = false }) {
                    Text("Close", color = BurntOrange)
                }
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Remove from Library?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "This removes \"${video.title}\" and its watch history from Frames. Your original file is not deleted.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteVideo()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaRose),
                    shape = RoundedCornerShape(50),
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel", color = EspressoMuted) }
            },
        )
    }
}

@Composable
private fun DetailActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = EspressoInk,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PaperElevated,
        border = BorderStroke(0.75.dp, WarmSand),
        modifier = modifier
            .height(60.dp)
            .pressableScale(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall.copy(color = tint, fontSize = 11.5.sp))
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = EspressoInk),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
