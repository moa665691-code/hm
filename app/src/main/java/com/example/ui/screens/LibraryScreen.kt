package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.VideoEntity
import com.example.data.model.LibraryFilter
import com.example.data.model.LibrarySort
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.VideoListRow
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
import com.example.ui.theme.WarmSand
import kotlin.math.roundToInt

@Composable
fun LibraryScreen(
    videos: List<VideoEntity>,
    searchQuery: String,
    sort: LibrarySort,
    filter: LibraryFilter,
    isGridView: Boolean,
    isImporting: Boolean,
    isScanning: Boolean,
    onSearchChange: (String) -> Unit,
    onSortChange: (LibrarySort) -> Unit,
    onFilterChange: (LibraryFilter) -> Unit,
    onToggleView: () -> Unit,
    onScanClick: () -> Unit,
    onImportClick: () -> Unit,
    onAddStreamClick: () -> Unit,
    onPlayVideo: (VideoEntity) -> Unit,
    onOpenDetail: (VideoEntity) -> Unit,
    onToggleFavorite: (VideoEntity) -> Unit,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
    listState: LazyListState = rememberLazyListState(),
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    // Smooth collapsible search + filter subheader + top header on scroll
    var headerHeightPx by remember { mutableFloatStateOf(0f) }
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(videos.isEmpty(), searchQuery) {
        if (videos.isEmpty() || searchQuery.isNotEmpty()) {
            headerOffsetPx = 0f
        }
    }

    val nestedScrollConnection = remember(videos.isEmpty()) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (videos.isEmpty() || headerHeightPx <= 0f) return Offset.Zero
                val delta = available.y
                val newOffset = (headerOffsetPx + delta).coerceIn(-headerHeightPx, 0f)
                val consumed = newOffset - headerOffsetPx
                headerOffsetPx = newOffset
                return Offset(0f, consumed)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryCanvas)
            .nestedScroll(nestedScrollConnection),
    ) {
        // Collapsible Header + Search + Filter Bar (slides smoothly out on scroll down, back on scroll up)
        Surface(
            color = FrostedEspressoStrong,
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val offsetInt = headerOffsetPx.roundToInt()
                    val visibleHeight = (placeable.height + offsetInt).coerceAtLeast(0)
                    layout(placeable.width, visibleHeight) {
                        placeable.placeRelative(0, offsetInt)
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { headerHeightPx = it.height.toFloat() }
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = EspressoInk,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "${videos.size} video${if (videos.size == 1) "" else "s"} • ${sort.label}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onScanClick,
                            enabled = !isScanning,
                            modifier = Modifier.testTag("library_scan_button"),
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
                        IconButton(onClick = onToggleView, modifier = Modifier.testTag("library_view_toggle")) {
                            Icon(
                                imageVector = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                                contentDescription = "Toggle grid or list view",
                                tint = EspressoInk,
                            )
                        }
                        Box {
                            IconButton(onClick = { sortMenuExpanded = true }, modifier = Modifier.testTag("library_sort_button")) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = "Sort videos",
                                    tint = EspressoInk,
                                )
                            }
                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false },
                                containerColor = PaperElevated,
                            ) {
                                LibrarySort.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.label,
                                                color = if (sort == option) BurntOrange else EspressoInk,
                                                fontWeight = if (sort == option) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        },
                                        onClick = {
                                            onSortChange(option)
                                            sortMenuExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onAddStreamClick, modifier = Modifier.testTag("library_stream_button")) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = "Add stream URL",
                                tint = EspressoInk,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(start = 2.dp, end = 4.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(BurntOrange)
                                .clickable(onClick = onImportClick)
                                .testTag("library_import_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isImporting) {
                                CircularProgressIndicator(
                                    color = CinemaCharcoal,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Import local videos",
                                    tint = CinemaCharcoal,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Search input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search title, MKV, HEVC, folder...", color = EspressoMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = EspressoMuted) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = EspressoMuted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PaperElevated,
                        unfocusedContainerColor = CreamSurface,
                        focusedBorderColor = BurntOrange,
                        unfocusedBorderColor = WarmSand,
                        cursorColor = BurntOrange,
                        focusedTextColor = EspressoInk,
                        unfocusedTextColor = EspressoInk,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("library_search_input"),
                )

                // Filter pills
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = LibraryFilter.entries,
                        key = { it.name },
                        contentType = { "filter_chip" },
                    ) { f ->
                        val selected = filter == f
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) BurntOrangeContainer else PaperElevated,
                            border = BorderStroke(1.dp, if (selected) BurntOrange else WarmSand),
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { onFilterChange(f) }
                                .testTag("filter_chip_${f.name.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            ) {
                                Text(
                                    text = f.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) BurntOrange else EspressoInk,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (videos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                EditorialEmptyState(
                    icon = Icons.Rounded.VideoLibrary,
                    title = if (searchQuery.isNotBlank() || filter != LibraryFilter.ALL) "No matching videos" else "No videos imported yet",
                    description = if (searchQuery.isNotBlank() || filter != LibraryFilter.ALL) {
                        "Try clearing your search query or switching to the All filter."
                    } else {
                        "Scan your device video folders automatically, import files, or open a stream URL. Supports MKV, MP4, MOV, WebM, and AVI."
                    },
                    primaryActionLabel = "Scan Folders",
                    onPrimaryAction = onScanClick,
                    secondaryActionLabel = "Import Files",
                    onSecondaryAction = onImportClick,
                )
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(minSize = 152.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    items = videos,
                    key = { it.uriString },
                    contentType = { "video_grid_card" },
                ) { video ->
                    VideoThumbnailCard(
                        video = video,
                        onClick = { onOpenDetail(video) },
                        onFavoriteToggle = { onToggleFavorite(video) },
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    items = videos,
                    key = { it.uriString },
                    contentType = { "video_list_row" },
                ) { video ->
                    VideoListRow(
                        video = video,
                        onPlayClick = { onPlayVideo(video) },
                        onDetailClick = { onOpenDetail(video) },
                        onFavoriteToggle = { onToggleFavorite(video) },
                    )
                }
            }
        }
    }
}
