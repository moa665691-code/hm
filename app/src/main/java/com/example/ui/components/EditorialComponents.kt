package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.VideoEntity
import com.example.data.model.VideoFormatUtils
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeBright
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.CinemaCharcoal
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.FrostedEspresso
import com.example.ui.theme.FrostedEspressoBorder
import com.example.ui.theme.FrostedEspressoStrong
import com.example.ui.theme.FrostedIvoryBorder
import com.example.ui.theme.OnPosterPrimary
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.PosterPaletteA
import com.example.ui.theme.PosterPaletteB
import com.example.ui.theme.PosterPaletteC
import com.example.ui.theme.PosterPaletteD
import com.example.ui.theme.PosterPaletteE
import com.example.ui.theme.PosterPaletteF
import com.example.ui.theme.SageOlive
import com.example.ui.theme.WarmHairline
import com.example.ui.theme.WarmSand
import com.example.viewmodel.AppTab
import java.io.File
import kotlin.math.abs

private val POSTER_PALETTES = listOf(
    PosterPaletteA,
    PosterPaletteB,
    PosterPaletteC,
    PosterPaletteD,
    PosterPaletteE,
    PosterPaletteF,
)

/**
 * Tactile spring press micro-interaction (OpenDesign Redesign Skill: scale(0.975) on active press).
 */
fun Modifier.pressableScale(
    enabled: Boolean = true,
    targetScale: Float = 0.975f,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) targetScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pressScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
}

@Composable
fun FramesBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val pad = w * 0.03f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1C1F2E), Color(0xFF0D0E14)),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2, h - pad * 2),
            cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.14f),
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2, h - pad * 2),
            cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
            style = Stroke(width = w * 0.04f),
        )
        drawRoundRect(
            color = Color(0xFFF7F8F8).copy(alpha = 0.72f),
            topLeft = Offset(w * 0.21f, h * 0.21f),
            size = Size(w * 0.58f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.13f, w * 0.13f),
            style = Stroke(width = w * 0.05f),
        )
        val playPath = Path().apply {
            moveTo(w * 0.43f, h * 0.35f)
            lineTo(w * 0.67f, h * 0.5f)
            lineTo(w * 0.43f, h * 0.65f)
            close()
        }
        drawPath(playPath, color = Color(0xFF7170FF))
    }
}

@Composable
fun VideoPosterArt(
    video: VideoEntity,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    isHero: Boolean = false,
) {
    val palette = remember(video.uriString) {
        POSTER_PALETTES[abs(video.uriString.hashCode()) % POSTER_PALETTES.size]
    }
    val thumbPath = video.thumbnailPath
    var showFallback by remember(thumbPath) { mutableStateOf(thumbPath.isNullOrBlank()) }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(colors = listOf(palette.first, palette.second)),
        ),
    ) {
        if (!thumbPath.isNullOrBlank()) {
            val context = LocalContext.current
            val request = remember(thumbPath, isHero) {
                ImageRequest.Builder(context)
                    .data(File(thumbPath))
                    .size(if (isHero) 960 else 480, if (isHero) 540 else 270)
                    .crossfade(140)
                    .allowHardware(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = video.title,
                contentScale = contentScale,
                onError = { showFallback = true },
                onSuccess = { showFallback = false },
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (showFallback) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = OnPosterPrimary.copy(alpha = 0.34f),
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = video.format,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = OnPosterPrimary.copy(alpha = 0.56f),
                            letterSpacing = 1.4.sp,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * OpenDesign Linear-inspired docked translucent navigation bar with hairline top rule.
 */
@Composable
fun FloatingBottomNavBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember {
        listOf(
            Triple(AppTab.HOME, "Home", Pair(Icons.Rounded.Home, Icons.Outlined.Home)),
            Triple(AppTab.LIBRARY, "Library", Pair(Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary)),
            Triple(AppTab.PLAYLISTS, "Playlists", Pair(Icons.Rounded.CollectionsBookmark, Icons.Outlined.CollectionsBookmark)),
            Triple(AppTab.SETTINGS, "Settings", Pair(Icons.Rounded.Settings, Icons.Outlined.Settings)),
        )
    }

    Surface(
        color = FrostedEspressoStrong,
        modifier = modifier
            .fillMaxWidth()
            .testTag("floating_bottom_nav"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.75.dp)
                    .background(FrostedIvoryBorder),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { (tab, label, icons) ->
                    val isSelected = selectedTab == tab
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) BurntOrangeContainer else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "navPillBg",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) BurntOrangeBright else EspressoMuted,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "navIconTint",
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) EspressoInk else EspressoMuted,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "navLabelTint",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 4.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(48.dp)
                                .height(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(pillColor)
                                .let {
                                    if (isSelected) it.border(0.75.dp, BurntOrange.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    else it
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isSelected) icons.first else icons.second,
                                contentDescription = label,
                                tint = iconTint,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = textColor,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Runway × Linear 16:9 widescreen hero card with crisp telemetry and primary indigo CTA.
 */
@Composable
fun FeaturedVideoCard(
    video: VideoEntity,
    onPlayClick: () -> Unit,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PaperElevated,
        border = BorderStroke(0.75.dp, WarmSand),
        modifier = modifier
            .fillMaxWidth()
            .pressableScale(onClick = onDetailClick)
            .testTag("featured_card_${video.format.lowercase()}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            ) {
                VideoPosterArt(video = video, isHero = true, modifier = Modifier.fillMaxSize())

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.25f),
                                0.45f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.82f),
                            )
                        )
                )

                // Top-left crisp telemetry badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FrostedEspresso,
                    border = BorderStroke(0.75.dp, FrostedEspressoBorder),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                ) {
                    val label = buildList {
                        add(video.format)
                        if (video.height > 0) add(VideoFormatUtils.formatResolutionBadge(video.width, video.height))
                    }.joinToString(" · ")
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(color = OnPosterPrimary),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                // Centered translucent play trigger
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(FrostedEspresso)
                        .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                        .clickable(onClick = onPlayClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play ${video.title}",
                        tint = OnPosterPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }

                // Bottom-right duration telemetry
                if (video.durationMs > 0L) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = FrostedEspresso,
                        border = BorderStroke(0.5.dp, FrostedEspressoBorder),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                    ) {
                        val timeText = if (video.hasResumeProgress) {
                            "${VideoFormatUtils.formatDuration(video.durationMs - video.lastPositionMs)} left"
                        } else {
                            VideoFormatUtils.formatDuration(video.durationMs)
                        }
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.labelSmall.copy(color = OnPosterPrimary),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }

                // Clean progress bar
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

            // Metadata footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium.copy(color = EspressoInk),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val details = buildList {
                            add(video.collection)
                            video.fileSizeBytes.takeIf { it > 0L }?.let { add(VideoFormatUtils.formatFileSize(it)) }
                        }.joinToString(" · ")
                        Text(
                            text = details,
                            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (video.audioTrackCount > 1) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = EspressoMuted, modifier = Modifier.size(13.dp))
                        }
                        if (video.subtitleTrackCount > 0 || !video.externalSubtitleName.isNullOrBlank()) {
                            Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = EspressoMuted, modifier = Modifier.size(13.dp))
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BurntOrange,
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onPlayClick),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text(
                            text = if (video.hasResumeProgress) "Resume" else "Play",
                            style = MaterialTheme.typography.labelLarge.copy(color = OnPosterPrimary),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean 16:9 widescreen video thumbnail card for grids and horizontal carousels.
 */
@Composable
fun VideoThumbnailCard(
    video: VideoEntity,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressableScale(onClick = onClick)
            .testTag("poster_card"),
        shape = RoundedCornerShape(14.dp),
        color = PaperElevated,
        border = BorderStroke(0.75.dp, WarmSand),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)),
            ) {
                VideoPosterArt(video = video, modifier = Modifier.fillMaxSize())

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.55f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.72f),
                            )
                        )
                )

                // Top-left format badge (6dp micro radius)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FrostedEspresso,
                    border = BorderStroke(0.5.dp, FrostedEspressoBorder),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp),
                ) {
                    Text(
                        text = video.format,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = OnPosterPrimary,
                            fontSize = 9.5.sp,
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }

                // Top-right favorite toggle
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(36.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(FrostedEspresso)
                            .border(0.5.dp, FrostedEspressoBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (video.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (video.isFavorite) BurntOrangeBright else OnPosterPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                // Bottom-right duration badge
                if (video.durationMs > 0L) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = FrostedEspresso,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(7.dp),
                    ) {
                        Text(
                            text = VideoFormatUtils.formatDuration(video.durationMs),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = OnPosterPrimary,
                                fontSize = 9.5.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                }

                // Linear progress bar
                if (video.progressFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(video.progressFraction)
                                .height(2.5.dp)
                                .background(BurntOrangeBright),
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = EspressoInk,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                val subtitle = buildList {
                    if (video.height > 0) add(VideoFormatUtils.formatResolutionBadge(video.width, video.height))
                    if (video.fileSizeBytes > 0L) add(VideoFormatUtils.formatFileSize(video.fileSizeBytes))
                    if (isEmpty()) add(video.collection)
                }.joinToString(" · ")
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted, fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun VideoListRow(
    video: VideoEntity,
    onPlayClick: () -> Unit,
    onDetailClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressableScale(onClick = onDetailClick),
        shape = RoundedCornerShape(12.dp),
        color = PaperElevated,
        border = BorderStroke(0.75.dp, WarmSand),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(112.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onPlayClick),
            ) {
                VideoPosterArt(video = video, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(FrostedEspresso)
                        .border(0.5.dp, FrostedEspressoBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = OnPosterPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                if (video.progressFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(video.progressFraction)
                                .height(2.5.dp)
                                .background(BurntOrangeBright),
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = EspressoInk,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (video.format == "MKV") BurntOrangeContainer else CreamSurface,
                    ) {
                        Text(
                            text = video.format,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (video.format == "MKV") BurntOrangeBright else EspressoInk,
                                fontSize = 9.5.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    if (video.height > 0) {
                        Text(
                            text = VideoFormatUtils.formatResolutionBadge(video.width, video.height),
                            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                        )
                    }
                    if (video.durationMs > 0L) {
                        Text(
                            text = "· ${VideoFormatUtils.formatDuration(video.durationMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                        )
                    }
                }
                if (video.fileSizeBytes > 0L || video.videoCodec != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = listOfNotNull(
                            video.videoCodec,
                            video.fileSizeBytes.takeIf { it > 0 }?.let(VideoFormatUtils::formatFileSize),
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted, fontSize = 10.sp),
                        maxLines = 1,
                    )
                }
            }

            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    imageVector = if (video.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Toggle favorite",
                    tint = if (video.isFavorite) BurntOrangeBright else EspressoMuted,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
fun EditorialEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PaperElevated,
        border = BorderStroke(0.75.dp, WarmSand),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BurntOrangeContainer)
                    .border(0.75.dp, BurntOrange.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BurntOrangeBright,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(color = EspressoInk),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                textAlign = TextAlign.Center,
            )
            if (primaryActionLabel != null && onPrimaryAction != null) {
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onPrimaryAction,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurntOrange,
                        contentColor = OnPosterPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("empty_primary_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(primaryActionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
            if (secondaryActionLabel != null && onSecondaryAction != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSecondaryAction,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.75.dp, WarmHairline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EspressoInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("empty_secondary_button"),
                ) {
                    Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(secondaryActionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun AddStreamDialog(
    onDismiss: () -> Unit,
    onAddStream: (url: String, title: String, autoPlay: Boolean) -> Unit,
) {
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    val trimmed = url.trim()
    val isValid = trimmed.startsWith("http://") || trimmed.startsWith("https://")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperElevated,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Open stream URL",
                style = MaterialTheme.typography.headlineSmall.copy(color = EspressoInk),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Paste a direct MP4, MKV, WebM, HLS (.m3u8), or DASH (.mpd) link.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Stream URL") },
                    placeholder = { Text("https://example.com/video.mkv") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BurntOrangeBright,
                        unfocusedBorderColor = WarmHairline,
                        focusedLabelColor = BurntOrangeBright,
                        cursorColor = BurntOrangeBright,
                        focusedTextColor = EspressoInk,
                        unfocusedTextColor = EspressoInk,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_url_input"),
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BurntOrangeBright,
                        unfocusedBorderColor = WarmHairline,
                        focusedLabelColor = BurntOrangeBright,
                        cursorColor = BurntOrangeBright,
                        focusedTextColor = EspressoInk,
                        unfocusedTextColor = EspressoInk,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = SageOlive,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Hardware & FFmpeg decoding enabled",
                        style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAddStream(trimmed, title, true) },
                enabled = isValid,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BurntOrange,
                    contentColor = OnPosterPrimary,
                ),
                modifier = Modifier.testTag("confirm_stream_play_button"),
            ) {
                Text("Play now")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = EspressoMuted)
                }
                if (isValid) {
                    TextButton(onClick = { onAddStream(trimmed, title, false) }) {
                        Text("Save", color = EspressoInk)
                    }
                }
            }
        },
    )
}
