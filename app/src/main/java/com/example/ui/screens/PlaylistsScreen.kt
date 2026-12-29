package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlaylistEntity
import com.example.data.local.VideoEntity
import com.example.data.model.RepeatMode
import com.example.data.model.VideoFormatUtils
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.VideoPosterArt
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.CinemaCharcoal
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.FrostedEspressoStrong
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.OchreContainer
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.TerracottaRose
import com.example.ui.theme.WarmHairline
import com.example.ui.theme.WarmSand
import com.example.viewmodel.PlaylistWithVideos

private val PLAYLIST_ACCENTS = listOf(
    BurntOrange,
    SageContainer,
    OchreContainer,
    SlateContainer,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    playlists: List<PlaylistWithVideos>,
    allVideos: List<VideoEntity>,
    selectedPlaylistId: Long?,
    repeatMode: RepeatMode,
    onSelectPlaylist: (Long) -> Unit,
    onClosePlaylist: () -> Unit,
    onCreatePlaylist: (name: String, description: String, accentIndex: Int) -> Unit,
    onRenamePlaylist: (PlaylistEntity, String, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onAddVideoToPlaylist: (playlistId: Long, videoUri: String) -> Unit,
    onRemoveVideoFromPlaylist: (playlistId: Long, videoUri: String) -> Unit,
    onMoveVideo: (playlistId: Long, list: List<VideoEntity>, from: Int, to: Int) -> Unit,
    onPlayPlaylist: (PlaylistWithVideos, shuffle: Boolean) -> Unit,
    onPlayVideoInPlaylist: (VideoEntity, List<VideoEntity>) -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val active = playlists.firstOrNull { it.playlist.id == selectedPlaylistId }
    var showCreateDialog by remember { mutableStateOf(false) }

    if (active != null) {
        PlaylistDetailContent(
            playlistWithVideos = active,
            allVideos = allVideos,
            repeatMode = repeatMode,
            onBack = onClosePlaylist,
            onPlayAll = { onPlayPlaylist(active, false) },
            onShuffle = { onPlayPlaylist(active, true) },
            onCycleRepeat = onCycleRepeat,
            onPlayVideo = { v -> onPlayVideoInPlaylist(v, active.videos) },
            onAddVideo = { uri -> onAddVideoToPlaylist(active.playlist.id, uri) },
            onRemoveVideo = { uri -> onRemoveVideoFromPlaylist(active.playlist.id, uri) },
            onMoveVideo = { from, to -> onMoveVideo(active.playlist.id, active.videos, from, to) },
            onRename = { name, desc -> onRenamePlaylist(active.playlist, name, desc) },
            onDelete = { onDeletePlaylist(active.playlist.id) },
            modifier = modifier,
        )
        return
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = IvoryCanvas,
        topBar = {
            TopAppBar(
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IvoryCanvas,
                    scrolledContainerColor = FrostedEspressoStrong,
                ),
                title = {
                    Column {
                        Text(
                            text = "Playlists",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = EspressoInk,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "${playlists.size} curated reel${if (playlists.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BurntOrange)
                            .clickable { showCreateDialog = true }
                            .testTag("create_playlist_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Create playlist",
                            tint = CinemaCharcoal,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (playlists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                EditorialEmptyState(
                    icon = Icons.Rounded.CollectionsBookmark,
                    title = "Curate your film nights",
                    description = "Group favorite MKVs, series episodes, or reference clips into ordered playlists with shuffle and repeat modes.",
                    primaryActionLabel = "New Playlist",
                    onPrimaryAction = { showCreateDialog = true },
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(
                    items = playlists,
                    key = { _, p -> p.playlist.id },
                    contentType = { _, _ -> "playlist_card" },
                ) { _, pwv ->
                    val accent = PLAYLIST_ACCENTS[pwv.playlist.accentIndex % PLAYLIST_ACCENTS.size]
                    val iconTint = if (accent == BurntOrange) CinemaCharcoal else EspressoInk
                    val totalMs = pwv.videos.sumOf { it.durationMs }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PaperElevated,
                        border = BorderStroke(0.75.dp, WarmSand),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPlaylist(pwv.playlist.id) }
                            .testTag("playlist_card_${pwv.playlist.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (pwv.videos.isNotEmpty()) {
                                    VideoPosterArt(video = pwv.videos.first(), modifier = Modifier.fillMaxSize())
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CollectionsBookmark,
                                        contentDescription = null,
                                        tint = iconTint,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pwv.playlist.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = EspressoInk,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (pwv.playlist.description.isNotBlank()) {
                                    Text(
                                        text = pwv.playlist.description,
                                        style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${pwv.videos.size} video${if (pwv.videos.size == 1) "" else "s"}" +
                                        if (totalMs > 0) " • ${VideoFormatUtils.formatDurationCompact(totalMs)}" else "",
                                    style = MaterialTheme.typography.labelSmall.copy(color = BurntOrange),
                                )
                            }
                            IconButton(
                                onClick = { onPlayPlaylist(pwv, false) },
                                enabled = pwv.videos.isNotEmpty(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (pwv.videos.isNotEmpty()) BurntOrange else CreamSurface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Play playlist",
                                        tint = if (pwv.videos.isNotEmpty()) CinemaCharcoal else EspressoMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        PlaylistEditorDialog(
            title = "New Playlist",
            initialName = "",
            initialDescription = "",
            showAccentPicker = true,
            onDismiss = { showCreateDialog = false },
            onSave = { name, desc, accent ->
                onCreatePlaylist(name, desc, accent)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun PlaylistDetailContent(
    playlistWithVideos: PlaylistWithVideos,
    allVideos: List<VideoEntity>,
    repeatMode: RepeatMode,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onPlayVideo: (VideoEntity) -> Unit,
    onAddVideo: (String) -> Unit,
    onRemoveVideo: (String) -> Unit,
    onMoveVideo: (from: Int, to: Int) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    var showAddVideosDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryCanvas),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = EspressoInk)
            }
            Text(
                text = playlistWithVideos.playlist.name,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PlayfairDisplayFamily,
                    color = EspressoInk,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { showRenameDialog = true }) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit playlist", tint = EspressoInk)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete playlist", tint = TerracottaRose)
            }
        }

        // Action row: Play All, Shuffle, Repeat, Add Video
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onPlayAll,
                enabled = playlistWithVideos.videos.isNotEmpty(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BurntOrange,
                    contentColor = CinemaCharcoal,
                ),
                modifier = Modifier.height(48.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Play All")
            }
            OutlinedButton(
                onClick = onShuffle,
                enabled = playlistWithVideos.videos.isNotEmpty(),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, WarmHairline),
                modifier = Modifier.height(48.dp),
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = EspressoInk, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Shuffle", color = EspressoInk)
            }
            IconButton(onClick = onCycleRepeat) {
                Icon(
                    imageVector = if (repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Repeat: ${repeatMode.label}",
                    tint = if (repeatMode == RepeatMode.OFF) EspressoMuted else BurntOrange,
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { showAddVideosDialog = true }) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(BurntOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add videos", tint = CinemaCharcoal)
                }
            }
        }

        if (playlistWithVideos.videos.isEmpty()) {
            Box(modifier = Modifier.padding(20.dp)) {
                EditorialEmptyState(
                    icon = Icons.Rounded.CollectionsBookmark,
                    title = "Playlist is empty",
                    description = "Add videos from your library and arrange them in any screening order.",
                    primaryActionLabel = "Add Videos",
                    onPrimaryAction = { showAddVideosDialog = true },
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(playlistWithVideos.videos, key = { _, v -> v.uriString }) { idx, video ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PaperElevated,
                        border = BorderStroke(1.dp, WarmSand),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayVideo(video) },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(color = BurntOrange),
                                modifier = Modifier.width(18.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            ) {
                                VideoPosterArt(video = video, modifier = Modifier.fillMaxSize())
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = video.title,
                                    style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${video.format} • ${VideoFormatUtils.formatDuration(video.durationMs)}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                                )
                            }
                            if (idx > 0) {
                                IconButton(onClick = { onMoveVideo(idx, idx - 1) }) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", tint = EspressoMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < playlistWithVideos.videos.lastIndex) {
                                IconButton(onClick = { onMoveVideo(idx, idx + 1) }) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", tint = EspressoMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                            IconButton(onClick = { onRemoveVideo(video.uriString) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = TerracottaRose, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        PlaylistEditorDialog(
            title = "Edit Playlist",
            initialName = playlistWithVideos.playlist.name,
            initialDescription = playlistWithVideos.playlist.description,
            showAccentPicker = false,
            onDismiss = { showRenameDialog = false },
            onSave = { name, desc, _ ->
                onRename(name, desc)
                showRenameDialog = false
            },
        )
    }

    if (showAddVideosDialog) {
        val existingUris = playlistWithVideos.videos.map { it.uriString }.toSet()
        val available = allVideos.filter { it.uriString !in existingUris }
        AlertDialog(
            onDismissRequest = { showAddVideosDialog = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(26.dp),
            title = { Text("Add Videos", style = MaterialTheme.typography.headlineMedium) },
            text = {
                if (available.isEmpty()) {
                    Text(
                        "All videos in your library are already in this playlist.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(available) { _, v ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CreamSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddVideo(v.uriString)
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = v.title,
                                        style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = BurntOrange)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddVideosDialog = false }) { Text("Done", color = EspressoInk) }
            },
        )
    }
}

@Composable
private fun PlaylistEditorDialog(
    title: String,
    initialName: String,
    initialDescription: String,
    showAccentPicker: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, desc: String, accentIndex: Int) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var desc by remember { mutableStateOf(initialDescription) }
    var accent by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperElevated,
        shape = RoundedCornerShape(26.dp),
        title = { Text(title, style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist Name") },
                    placeholder = { Text("Weekend Cinema") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurntOrange, unfocusedBorderColor = WarmHairline),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurntOrange, unfocusedBorderColor = WarmHairline),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (showAccentPicker) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PLAYLIST_ACCENTS.forEachIndexed { idx, color ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { accent = idx }
                                    .let {
                                        if (accent == idx) it.padding(3.dp).clip(CircleShape).background(Color.Transparent) else it
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (accent == idx) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(PaperElevated),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, desc, accent) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BurntOrange,
                    contentColor = CinemaCharcoal,
                ),
                shape = RoundedCornerShape(50),
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = EspressoMuted) }
        },
    )
}
