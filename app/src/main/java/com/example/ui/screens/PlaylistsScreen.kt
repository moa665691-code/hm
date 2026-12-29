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
import com.example.ui.components.pressableScale
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeBright
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.FrostedEspressoStrong
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.OchreContainer
import com.example.ui.theme.OnPosterPrimary
import com.example.ui.theme.PaperElevated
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
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                        Text(
                            text = "${playlists.size} playlist${if (playlists.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BurntOrange)
                            .clickable { showCreateDialog = true }
                            .testTag("create_playlist_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Create playlist",
                            tint = OnPosterPrimary,
                            modifier = Modifier.size(19.dp),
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
                    title = "No playlists yet",
                    description = "Group MKVs, series episodes, or reference clips into ordered queues with shuffle and repeat.",
                    primaryActionLabel = "New playlist",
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
                    val totalMs = pwv.videos.sumOf { it.durationMs }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PaperElevated,
                        border = BorderStroke(0.75.dp, WarmSand),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressableScale { onSelectPlaylist(pwv.playlist.id) }
                            .testTag("playlist_card_${pwv.playlist.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (pwv.videos.isNotEmpty()) {
                                    VideoPosterArt(video = pwv.videos.first(), modifier = Modifier.fillMaxSize())
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CollectionsBookmark,
                                        contentDescription = null,
                                        tint = OnPosterPrimary,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pwv.playlist.name,
                                    style = MaterialTheme.typography.titleMedium.copy(color = EspressoInk),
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
                                        if (totalMs > 0) " · ${VideoFormatUtils.formatDurationCompact(totalMs)}" else "",
                                    style = MaterialTheme.typography.labelSmall.copy(color = BurntOrangeBright),
                                )
                            }
                            IconButton(
                                onClick = { onPlayPlaylist(pwv, false) },
                                enabled = pwv.videos.isNotEmpty(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (pwv.videos.isNotEmpty()) BurntOrange else CreamSurface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Play playlist",
                                        tint = if (pwv.videos.isNotEmpty()) OnPosterPrimary else EspressoMuted,
                                        modifier = Modifier.size(20.dp),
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
            title = "New playlist",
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
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = EspressoInk)
            }
            Text(
                text = playlistWithVideos.playlist.name,
                style = MaterialTheme.typography.headlineMedium.copy(color = EspressoInk),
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
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onPlayAll,
                enabled = playlistWithVideos.videos.isNotEmpty(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BurntOrange,
                    contentColor = OnPosterPrimary,
                ),
                modifier = Modifier.height(42.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Play all")
            }
            OutlinedButton(
                onClick = onShuffle,
                enabled = playlistWithVideos.videos.isNotEmpty(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.75.dp, WarmHairline),
                modifier = Modifier.height(42.dp),
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = EspressoInk, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("Shuffle", color = EspressoInk)
            }
            IconButton(onClick = onCycleRepeat) {
                Icon(
                    imageVector = if (repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Repeat: ${repeatMode.label}",
                    tint = if (repeatMode == RepeatMode.OFF) EspressoMuted else BurntOrangeBright,
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { showAddVideosDialog = true }) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BurntOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add videos", tint = OnPosterPrimary)
                }
            }
        }

        if (playlistWithVideos.videos.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                EditorialEmptyState(
                    icon = Icons.Rounded.CollectionsBookmark,
                    title = "Playlist is empty",
                    description = "Add videos from your library and reorder them as needed.",
                    primaryActionLabel = "Add videos",
                    onPrimaryAction = { showAddVideosDialog = true },
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(playlistWithVideos.videos, key = { _, v -> v.uriString }) { idx, video ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PaperElevated,
                        border = BorderStroke(0.75.dp, WarmSand),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressableScale { onPlayVideo(video) },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(color = BurntOrangeBright),
                                modifier = Modifier.width(18.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .width(76.dp)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp)),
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
                                    text = "${video.format} · ${VideoFormatUtils.formatDuration(video.durationMs)}",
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
            title = "Edit playlist",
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
            shape = RoundedCornerShape(20.dp),
            title = { Text("Add videos", style = MaterialTheme.typography.headlineSmall.copy(color = EspressoInk)) },
            text = {
                if (available.isEmpty()) {
                    Text(
                        "Every video in your library is already in this playlist.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(available) { _, v ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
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
                                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = BurntOrangeBright)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddVideosDialog = false }) { Text("Done", color = BurntOrangeBright) }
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
        shape = RoundedCornerShape(20.dp),
        title = { Text(title, style = MaterialTheme.typography.headlineSmall.copy(color = EspressoInk)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist name") },
                    placeholder = { Text("Weekend Cinema") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BurntOrangeBright,
                        unfocusedBorderColor = WarmHairline,
                        focusedLabelColor = BurntOrangeBright,
                        focusedTextColor = EspressoInk,
                        unfocusedTextColor = EspressoInk,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BurntOrangeBright,
                        unfocusedBorderColor = WarmHairline,
                        focusedLabelColor = BurntOrangeBright,
                        focusedTextColor = EspressoInk,
                        unfocusedTextColor = EspressoInk,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (showAccentPicker) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PLAYLIST_ACCENTS.forEachIndexed { idx, color ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { accent = idx },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (accent == idx) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(OnPosterPrimary),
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
                    contentColor = OnPosterPrimary,
                ),
                shape = RoundedCornerShape(10.dp),
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = EspressoMuted) }
        },
    )
}
