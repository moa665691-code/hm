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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.WarmSand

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
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryCanvas),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = PlayfairDisplayFamily,
                        color = EspressoInk,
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
                            color = EspressoInk,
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
                Surface(
                    shape = CircleShape,
                    color = BurntOrange,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp)
                        .clickable(onClick = onImportClick)
                        .testTag("library_import_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isImporting) {
                            CircularProgressIndicator(
                                color = com.example.ui.theme.CinemaCharcoal,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Import local videos",
                                tint = com.example.ui.theme.CinemaCharcoal,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search title, MKV, HEVC, collection...", color = EspressoMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = EspressoMuted) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = EspressoMuted)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PaperElevated,
                unfocusedContainerColor = CreamSurface,
                focusedBorderColor = BurntOrange,
                unfocusedBorderColor = WarmSand,
                cursorColor = BurntOrange,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .testTag("library_search_input"),
        )

        // Filter pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(LibraryFilter.entries) { f ->
                val selected = filter == f
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) EspressoInk else PaperElevated,
                    border = BorderStroke(1.dp, if (selected) EspressoInk else WarmSand),
                    modifier = Modifier
                        .height(48.dp)
                        .padding(vertical = 4.dp)
                        .clickable { onFilterChange(f) }
                        .testTag("filter_chip_${f.name.lowercase()}"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text(
                            text = f.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) PaperElevated else EspressoInk,
                            ),
                        )
                    }
                }
            }
        }

        if (videos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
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
                columns = GridCells.Adaptive(minSize = 166.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 128.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(videos, key = { it.uriString }) { video ->
                    VideoThumbnailCard(
                        video = video,
                        onClick = { onOpenDetail(video) },
                        onFavoriteToggle = { onToggleFavorite(video) },
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(Modifier.height(12.dp))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(videos, key = { it.uriString }) { video ->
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
