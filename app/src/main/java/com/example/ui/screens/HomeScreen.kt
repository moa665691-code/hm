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
import com.example.ui.components.pressableScale
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeBright
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.FrostedEspressoStrong
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.OnPosterPrimary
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
                                fontWeight = FontWeight.SemiBold,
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
                                color = BurntOrangeBright,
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
                            contentDescription = "Open stream URL",
                            tint = EspressoInk,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BurntOrange)
                            .clickable(onClick = onImportClick)
                            .testTag("home_import_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Import videos",
                            tint = OnPosterPrimary,
                            modifier = Modifier.size(19.dp),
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
                    .padding(horizontal = 28.dp)
                    .padding(bottom = 92.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(PaperElevated)
                            .border(0.75.dp, WarmSand, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = BurntOrangeBright,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Your library is empty",
                        style = MaterialTheme.typography.headlineMedium.copy(color = EspressoInk),
                    )
                    Text(
                        text = "Scan your device folders, import local files, or paste a stream URL to start watching.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onScanClick,
                        enabled = !isScanning,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurntOrange,
                            contentColor = OnPosterPrimary,
                        ),
                        modifier = Modifier
                            .height(46.dp)
                            .testTag("empty_scan_button"),
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                color = OnPosterPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isScanning) "Scanning folders..." else "Scan device folders",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    OutlinedButton(
                        onClick = onImportClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.75.dp, WarmHairline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EspressoInk),
                        modifier = Modifier
                            .height(46.dp)
                            .testTag("empty_primary_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Import files", style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(
                        onClick = onAddStreamClick,
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("empty_secondary_button"),
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = EspressoMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open stream URL", style = MaterialTheme.typography.labelLarge.copy(color = EspressoMuted))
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
                verticalArrangement = Arrangement.spacedBy(24.dp),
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
                                    text = if (heroVideo.hasResumeProgress) "Continue watching" else "Up next",
                                    style = MaterialTheme.typography.titleLarge.copy(color = EspressoInk),
                                )
                                Text(
                                    text = "View library",
                                    style = MaterialTheme.typography.labelLarge.copy(color = BurntOrangeBright),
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
                                        shape = RoundedCornerShape(12.dp),
                                        color = PaperElevated,
                                        border = BorderStroke(0.75.dp, WarmSand),
                                        modifier = Modifier.pressableScale(onClick = onViewAllLibrary),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(BurntOrangeContainer),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Folder,
                                                    contentDescription = null,
                                                    tint = BurntOrangeBright,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = folderName,
                                                    style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk),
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

                // Horizontal Quick-Access Carousel: Recently Added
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
                                    text = "Recently added",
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
                                        modifier = Modifier.width(214.dp),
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
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = BurntOrangeBright,
                                    modifier = Modifier.size(17.dp),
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
                                        modifier = Modifier.width(214.dp),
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
                            shape = RoundedCornerShape(14.dp),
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
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(SlateContainer),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CollectionsBookmark,
                                                    contentDescription = null,
                                                    tint = SlateInk,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(pwv.playlist.name, style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                                                Text(
                                                    "${pwv.videos.size} video${if (pwv.videos.size == 1) "" else "s"}",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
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
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(BurntOrangeContainer),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Folder,
                                                    contentDescription = null,
                                                    tint = BurntOrangeBright,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(name, style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                                                val totalDur = vids.sumOf { it.durationMs }
                                                Text(
                                                    "${vids.size} video${if (vids.size == 1) "" else "s"}" +
                                                        if (totalDur > 0L) " · ${VideoFormatUtils.formatDurationCompact(totalDur)}" else "",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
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
