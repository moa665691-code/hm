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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.BurntOrangeSoft
import com.example.ui.theme.CinemaCharcoal
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.FrostedEspressoStrong
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.TerracottaRose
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
                            text = "Studio Settings",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = EspressoInk,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "$totalVideos videos indexed • ${VideoFormatUtils.formatFileSize(totalBytes)}",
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
            SettingsCard(title = "Decoding Engine", icon = Icons.Rounded.Memory) {
                DecoderMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onDecoderModeChange(mode) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("decoder_mode_${mode.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = preferences.decoderMode == mode,
                            onClick = { onDecoderModeChange(mode) },
                            colors = RadioButtonDefaults.colors(selectedColor = BurntOrange),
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
            SettingsCard(title = "Playback Behavior") {
                ToggleRow(
                    title = "Auto-play next video",
                    subtitle = "Advance automatically through library or playlist queue",
                    checked = preferences.autoPlayNext,
                    onCheckedChange = onAutoPlayChange,
                )
                HorizontalDivider(color = WarmSand)
                ToggleRow(
                    title = "Resume where left off",
                    subtitle = "Automatically seek to saved position on open",
                    checked = preferences.resumeAutomatically,
                    onCheckedChange = onResumeAutoChange,
                )
                HorizontalDivider(color = WarmSand)
                ToggleRow(
                    title = "Remember playback speed",
                    subtitle = "Keep last used speed (${VideoFormatUtils.formatSpeed(preferences.defaultSpeed)}) across sessions",
                    checked = preferences.rememberSpeed,
                    onCheckedChange = onRememberSpeedChange,
                )
                HorizontalDivider(color = WarmSand)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Skip Interval (${preferences.defaultSkipSeconds}s)",
                    style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 30).forEach { sec ->
                        val selected = preferences.defaultSkipSeconds == sec
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) BurntOrangeContainer else CreamSurface,
                            border = BorderStroke(1.dp, if (selected) BurntOrange else WarmSand),
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { onSkipSecondsChange(sec) },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            ) {
                                Text(
                                    text = "${sec}s",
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

        // Subtitle Appearance Card with live preview
        item {
            val sub = preferences.subtitleStyle
            SettingsCard(title = "Subtitle Styling", icon = Icons.Rounded.Subtitles) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CinemaCharcoal),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 14.dp)
                            .clip(RoundedCornerShape(8.dp))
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
                    "Text Size (${sub.fontSizeSp.toInt()} sp)",
                    style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                )
                Slider(
                    value = sub.fontSizeSp,
                    onValueChange = { onSubtitleStyleChange(sub.copy(fontSizeSp = it)) },
                    valueRange = 14f..32f,
                    colors = SliderDefaults.colors(thumbColor = BurntOrange, activeTrackColor = BurntOrange),
                )
                Text(
                    "Background Opacity (${(sub.bgOpacity * 100).toInt()}%)",
                    style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                )
                Slider(
                    value = sub.bgOpacity,
                    onValueChange = { onSubtitleStyleChange(sub.copy(bgOpacity = it)) },
                    valueRange = 0f..0.95f,
                    colors = SliderDefaults.colors(thumbColor = BurntOrange, activeTrackColor = BurntOrange),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SubtitleEdgeStyle.entries.forEach { edge ->
                        val selected = sub.edgeStyle == edge
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) BurntOrangeContainer else CreamSurface,
                            modifier = Modifier
                                .height(48.dp)
                                .padding(vertical = 4.dp)
                                .clickable { onSubtitleStyleChange(sub.copy(edgeStyle = edge)) },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            ) {
                                Text(
                                    edge.label,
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

        // Audio Equalizer launcher
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BurntOrangeContainer,
                border = BorderStroke(1.dp, BurntOrangeSoft),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenEqualizer)
                    .testTag("settings_open_eq_button"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BurntOrange),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = CinemaCharcoal)
                        }
                        Column {
                            Text("7-Band Audio Equalizer", style = MaterialTheme.typography.titleMedium.copy(color = EspressoInk))
                            Text("Bass boost & custom cinema presets", style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted))
                        }
                    }
                    Text("Open", style = MaterialTheme.typography.labelLarge.copy(color = BurntOrange))
                }
            }
        }

        // External Keyboard Shortcuts reference card
        item {
            SettingsCard(title = "Keyboard Shortcuts", icon = Icons.Rounded.Keyboard) {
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
                shape = RoundedCornerShape(22.dp),
                color = PaperElevated,
                border = BorderStroke(1.dp, WarmSand),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showClearConfirm = true }
                    .testTag("clear_history_button"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = TerracottaRose)
                    Column {
                        Text("Clear Playback History", style = MaterialTheme.typography.titleSmall.copy(color = TerracottaRose))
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
            shape = RoundedCornerShape(26.dp),
            title = { Text("Clear History?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "All resume positions and play counts will be reset to zero. Your imported videos and playlists stay untouched.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = EspressoMuted),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaRose),
                    shape = RoundedCornerShape(50),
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
        shape = RoundedCornerShape(26.dp),
        color = PaperElevated,
        border = BorderStroke(1.dp, WarmSand),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = BurntOrange, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(color = EspressoInk, fontWeight = FontWeight.Bold),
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
                checkedThumbColor = CinemaCharcoal,
                checkedTrackColor = BurntOrange,
            ),
        )
    }
}

@Composable
private fun ShortcutRow(keys: String, action: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CreamSurface,
        ) {
            Text(
                text = keys,
                style = MaterialTheme.typography.labelSmall.copy(color = EspressoInk),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Text(
            text = action,
            style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
        )
    }
}
