package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.VideoEntity
import com.example.data.model.VideoFormatUtils
import com.example.ui.components.FeaturedVideoCard
import com.example.ui.components.FramesBrandMark
import com.example.ui.components.VideoThumbnailCard
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.CinemaCharcoal
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.FrostedEspressoStrong
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.SlateInk
import com.example.ui.theme.WarmHairline
import com.example.ui.theme.WarmSand
import com.example.viewmodel.PlaylistWithVideos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    allVideos: List<VideoEntity>,
    recentlyPlayed: List<VideoEntity>,
    favorites: List<VideoEntity>,
    playlists: List<PlaylistWithVideos>,
    isScanning: Boolean,
    onScanClick: () -> Unit,
    onImportClick: () -> Unit,
    onAddStreamClick: () -> Unit,
    onOpenEqualizerClick: () -> Unit,
    onPlayVideo: (VideoEntity) -> Unit,
    onOpenDetail: (VideoEntity) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onViewAllLibrary: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val heroVideo = remember(allVideos) {
        allVideos.filter { it.hasResumeProgress }
            .maxByOrNull { it.lastPlayedAt }
            ?: allVideos.maxByOrNull { it.dateAdded }
    }
    val recentVideos = remember(recentlyPlayed, allVideos, heroVideo) {
        (recentlyPlayed + allVideos.sortedByDescending { maxOf(it.lastPlayedAt, it.dateAdded) })
            .distinctBy { it.uriString }
            .filter { it.uriString != heroVideo?.uriString }
            .take(12)
    }
    val collectionsList = remember(allVideos) {
        allVideos.groupBy { it.collection }
            .entries
            .sortedByDescending { it.value.size }
            .toList()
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FramesBrandMark(size = 30.dp)
                        Text(
                            text = "Frames",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = EspressoInk,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onScanClick,
                        enabled = !isScanning,
                        modifier = Modifier.testTag("home_scan_button"),
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                color = BurntOrange,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Scan device folders",
                                tint = EspressoInk,
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenEqualizerClick,
                        modifier = Modifier.testTag("home_eq_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Equalizer",
                            tint = EspressoInk,
                        )
                    }

                    IconButton(
                        onClick = onAddStreamClick,
                        modifier = Modifier.testTag("home_stream_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = "Open Stream URL",
                            tint = EspressoInk,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BurntOrange)
                            .clickable(onClick = onImportClick)
                            .testTag("home_import_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Import videos",
                            tint = CinemaCharcoal,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (allVideos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 96.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(PaperElevated)
                            .border(1.dp, WarmSand, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = BurntOrange,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "No videos yet",
                        style = MaterialTheme.typography.headlineMedium.copy(color = EspressoInk),
                    )
                    Text(
                        text = "Scan your device video folders automatically, import files, or open a stream URL.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onScanClick,
                        enabled = !isScanning,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurntOrange,
                            contentColor = CinemaCharcoal,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("empty_scan_button"),
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                color = CinemaCharcoal,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isScanning) "Scanning Folders..." else "Scan Device Folders",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    OutlinedButton(
                        onClick = onImportClick,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, WarmHairline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EspressoInk),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("empty_primary_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Import Files", style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(
                        onClick = onAddStreamClick,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("empty_secondary_button"),
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = EspressoMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Stream URL", style = MaterialTheme.typography.labelLarge.copy(color = EspressoMuted))
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                if (heroVideo != null) {
                    item(key = "hero_section", contentType = "hero") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (heroVideo.hasResumeProgress) "Continue Watching" else "Up Next",
                                    style = MaterialTheme.typography.titleLarge.copy(color = EspressoInk),
                                )
                                Text(
                                    text = "See All",
                                    style = MaterialTheme.typography.labelLarge.copy(color = BurntOrange),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onViewAllLibrary)
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            FeaturedVideoCard(
                                video = heroVideo,
                                onPlayClick = { onPlayVideo(heroVideo) },
                                onDetailClick = { onOpenDetail(heroVideo) },
                            )
                        }
                    }
                }

                // Quick Folder Chips
                if (collectionsList.size > 1) {
                    item(key = "folder_chips", contentType = "folder_chips") {
                        Column {
                            Text(
                                text = "Folders",
                                style = MaterialTheme.typography.titleLarge.copy(color = EspressoInk),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(
                                    items = collectionsList,
                                    key = { "chip_${it.key}" },
                                    contentType = { "folder_chip" },
                                ) { (folderName, vids) ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = PaperElevated,
                                        border = BorderStroke(0.75.dp, WarmSand),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(onClick = onViewAllLibrary),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(BurntOrangeContainer),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Folder,
                                                    contentDescription = null,
                                                    tint = BurntOrange,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = folderName,
                                                    style = MaterialTheme.typography.labelLarge.copy(color = EspressoInk),
                                                )
                                                Text(
                                                    text = "${vids.size} video${if (vids.size == 1) "" else "s"}",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Horizontal Quick-Access Carousel: Recent Videos
                if (recentVideos.isNotEmpty()) {
                    item(key = "recent_carousel", contentType = "carousel") {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Recently Added",
                                    style = MaterialTheme.typography.titleLarge.copy(color = EspressoInk),
                                )
                                Text(
                                    text = "${allVideos.size} total",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(
                                    items = recentVideos,
                                    key = { "recent_${it.uriString}" },
                                    contentType = { "thumb_card" },
                                ) { video ->
                                    VideoThumbnailCard(
                                        video = video,
                                        onClick = { onOpenDetail(video) },
                                        onFavoriteToggle = { onToggleFavorite(video) },
                                        modifier = Modifier.width(216.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Horizontal Quick-Access Carousel: Favorites
                if (favorites.isNotEmpty()) {
                    item(key = "favorites_carousel", contentType = "carousel") {
                        Column {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = BurntOrange,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Favorites",
                                    style = MaterialTheme.typography.titleLarge.copy(color = EspressoInk),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(
                                    items = favorites,
                                    key = { "fav_${it.uriString}" },
                                    contentType = { "thumb_card" },
                                ) { video ->
                                    VideoThumbnailCard(
                                        video = video,
                                        onClick = { onOpenDetail(video) },
                                        onFavoriteToggle = { onToggleFavorite(video) },
                                        modifier = Modifier.width(216.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Playlists or Collections List Card
                item(key = "collections_list", contentType = "grouped_list") {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = if (playlists.isNotEmpty()) "Playlists" else "Collections",
                            style = MaterialTheme.typography.titleLarge.copy(color = EspressoInk),
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = PaperElevated,
                            border = BorderStroke(0.75.dp, WarmSand),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column {
                                if (playlists.isNotEmpty()) {
                                    playlists.forEachIndexed { idx, pwv ->
                                        if (idx > 0) HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 62.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenPlaylist(pwv.playlist.id) }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(SlateContainer),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CollectionsBookmark,
                                                    contentDescription = null,
                                                    tint = SlateInk,
                                                    modifier = Modifier.size(19.dp),
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(pwv.playlist.name, style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                                                Text(
                                                    "${pwv.videos.size} video${if (pwv.videos.size == 1) "" else "s"}",
                                                    style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                                                )
                                            }
                                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = EspressoMuted)
                                        }
                                    }
                                } else {
                                    collectionsList.forEachIndexed { idx, (name, vids) ->
                                        if (idx > 0) HorizontalDivider(color = WarmSand, modifier = Modifier.padding(start = 62.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(onClick = onViewAllLibrary)
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(BurntOrangeContainer),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Folder,
                                                    contentDescription = null,
                                                    tint = BurntOrange,
                                                    modifier = Modifier.size(19.dp),
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(name, style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                                                val totalDur = vids.sumOf { it.durationMs }
                                                Text(
                                                    "${vids.size} video${if (vids.size == 1) "" else "s"}" +
                                                        if (totalDur > 0L) " • ${VideoFormatUtils.formatDurationCompact(totalDur)}" else "",
                                                    style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                                                )
                                            }
                                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = EspressoMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
