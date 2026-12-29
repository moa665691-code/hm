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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppPreferences
import com.example.data.model.DecoderMode
import com.example.data.model.SubtitleEdgeStyle
import com.example.data.model.SubtitleStylePrefs
import com.example.data.model.VideoFormatUtils
import com.example.ui.components.pressableScale
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeBright
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.BurntOrangeSoft
import com.example.ui.theme.CinemaCharcoal
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.FrostedEspressoStrong
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.OnPosterPrimary
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.TerracottaRose
import com.example.ui.theme.WarmHairline
import com.example.ui.theme.WarmSand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    totalVideos: Int,
    totalBytes: Long,
    onDecoderModeChange: (DecoderMode) -> Unit,
    onAutoPlayChange: (Boolean) -> Unit,
    onRememberSpeedChange: (Boolean) -> Unit,
    onResumeAutoChange: (Boolean) -> Unit,
    onSkipSecondsChange: (Int) -> Unit,
    onSubtitleStyleChange: (SubtitleStylePrefs) -> Unit,
    onOpenEqualizer: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    var showClearConfirm by remember { mutableStateOf(false) }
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
                            text = "Settings",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = EspressoInk,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                        Text(
                            text = "$totalVideos video${if (totalVideos == 1) "" else "s"} · ${VideoFormatUtils.formatFileSize(totalBytes)}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Decoder Engine Card (Media3 + FFmpeg)
            item {
                SettingsCard(title = "Decoding engine", icon = Icons.Rounded.Memory) {
                    DecoderMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onDecoderModeChange(mode) }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .testTag("decoder_mode_${mode.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = preferences.decoderMode == mode,
                                onClick = { onDecoderModeChange(mode) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = BurntOrangeBright,
                                    unselectedColor = EspressoMuted,
                                ),
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(mode.label, style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                                Text(mode.description, style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted))
                            }
                        }
                    }
                }
            }

            // Playback Controls Card
            item {
                SettingsCard(title = "Playback behavior") {
                    ToggleRow(
                        title = "Auto-play next video",
                        subtitle = "Advance automatically through library or playlist queue",
                        checked = preferences.autoPlayNext,
                        onCheckedChange = onAutoPlayChange,
                    )
                    HorizontalDivider(color = WarmSand)
                    ToggleRow(
                        title = "Resume where left off",
                        subtitle = "Seek to saved timestamp when reopening a video",
                        checked = preferences.resumeAutomatically,
                        onCheckedChange = onResumeAutoChange,
                    )
                    HorizontalDivider(color = WarmSand)
                    ToggleRow(
                        title = "Remember playback speed",
                        subtitle = "Keep last speed (${VideoFormatUtils.formatSpeed(preferences.defaultSpeed)}) across sessions",
                        checked = preferences.rememberSpeed,
                        onCheckedChange = onRememberSpeedChange,
                    )
                    HorizontalDivider(color = WarmSand)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Skip interval (${preferences.defaultSkipSeconds}s)",
                        style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 30).forEach { sec ->
                            val selected = preferences.defaultSkipSeconds == sec
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) BurntOrangeContainer else CreamSurface,
                                border = BorderStroke(0.75.dp, if (selected) BurntOrangeBright else WarmSand),
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSkipSecondsChange(sec) },
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                ) {
                                    Text(
                                        text = "${sec}s",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (selected) EspressoInk else EspressoMuted,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subtitle Appearance Card with live preview
            item {
                val sub = preferences.subtitleStyle
                SettingsCard(title = "Subtitle styling", icon = Icons.Rounded.Subtitles) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CinemaCharcoal)
                            .border(0.75.dp, WarmSand, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 14.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = sub.bgOpacity))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "Every frame tells a quiet story.",
                                fontSize = sub.fontSizeSp.sp,
                                color = Color(sub.colorArgb),
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Text size (${sub.fontSizeSp.toInt()} sp)",
                        style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                    )
                    Slider(
                        value = sub.fontSizeSp,
                        onValueChange = { onSubtitleStyleChange(sub.copy(fontSizeSp = it)) },
                        valueRange = 14f..32f,
                        colors = SliderDefaults.colors(
                            thumbColor = BurntOrangeBright,
                            activeTrackColor = BurntOrangeBright,
                            inactiveTrackColor = CreamSurface,
                        ),
                    )
                    Text(
                        "Background opacity (${(sub.bgOpacity * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                    )
                    Slider(
                        value = sub.bgOpacity,
                        onValueChange = { onSubtitleStyleChange(sub.copy(bgOpacity = it)) },
                        valueRange = 0f..0.95f,
                        colors = SliderDefaults.colors(
                            thumbColor = BurntOrangeBright,
                            activeTrackColor = BurntOrangeBright,
                            inactiveTrackColor = CreamSurface,
                        ),
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SubtitleEdgeStyle.entries.forEach { edge ->
                            val selected = sub.edgeStyle == edge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) BurntOrangeContainer else CreamSurface,
                                border = BorderStroke(0.75.dp, if (selected) BurntOrangeBright else WarmSand),
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSubtitleStyleChange(sub.copy(edgeStyle = edge)) },
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                ) {
                                    Text(
                                        edge.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (selected) EspressoInk else EspressoMuted,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Audio Equalizer launcher
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BurntOrangeContainer,
                    border = BorderStroke(0.75.dp, BurntOrangeSoft),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressableScale(onClick = onOpenEqualizer)
                        .testTag("settings_open_eq_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BurntOrange),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = OnPosterPrimary)
                            }
                            Column {
                                Text("7-band audio equalizer", style = MaterialTheme.typography.titleMedium.copy(color = EspressoInk))
                                Text("Bass boost & custom cinema presets", style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted))
                            }
                        }
                        Text("Open", style = MaterialTheme.typography.labelLarge.copy(color = BurntOrangeBright))
                    }
                }
            }

            // External Keyboard Shortcuts (Raycast-style physical keycaps)
            item {
                SettingsCard(title = "Keyboard shortcuts", icon = Icons.Rounded.Keyboard) {
                    ShortcutRow("Space / K", "Play / Pause")
                    ShortcutRow("← / →  or  J / L", "Seek backward / forward")
                    ShortcutRow("↑ / ↓", "Volume up / down")
                    ShortcutRow(", / .", "Previous / Next frame")
                    ShortcutRow("[ / ]", "Decrease / Increase speed")
                    ShortcutRow("A / B", "Set A–B repeat points")
                    ShortcutRow("C / M", "Toggle subtitles / Mute")
                    ShortcutRow("F / P", "Fullscreen / Picture-in-Picture")
                }
            }

            // Clear History
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PaperElevated,
                    border = BorderStroke(0.75.dp, WarmSand),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressableScale { showClearConfirm = true }
                        .testTag("clear_history_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = TerracottaRose)
                        Column {
                            Text("Clear playback history", style = MaterialTheme.typography.titleSmall.copy(color = TerracottaRose))
                            Text("Resets watch progress and play counts without deleting files", style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted))
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Clear history?", style = MaterialTheme.typography.headlineSmall.copy(color = EspressoInk)) },
            text = {
                Text(
                    "All resume positions and play counts will reset to zero. Your videos and playlists stay untouched.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TerracottaRose,
                        contentColor = OnPosterPrimary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel", color = EspressoMuted) }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PaperElevated,
        border = BorderStroke(0.75.dp, WarmSand),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = BurntOrangeBright, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(color = EspressoInk),
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnPosterPrimary,
                checkedTrackColor = BurntOrange,
                uncheckedThumbColor = EspressoMuted,
                uncheckedTrackColor = CreamSurface,
                uncheckedBorderColor = WarmHairline,
            ),
        )
    }
}

@Composable
private fun ShortcutRow(keys: String, action: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1F2129), Color(0xFF14151B)),
                    ),
                )
                .border(0.75.dp, WarmHairline, RoundedCornerShape(6.dp))
                .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
            Text(
                text = keys,
                style = MaterialTheme.typography.labelSmall.copy(color = EspressoInk),
            )
        }
        Text(
            text = action,
            style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
        )
    }
}
