package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.VideoEntity
import com.example.data.model.AudioTrackOption
import com.example.data.model.DecoderMode
import com.example.data.model.SubtitleStylePrefs
import com.example.data.model.SubtitleTrackOption
import com.example.data.model.VideoFormatUtils
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeBright
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.IvorySubtle
import com.example.ui.theme.OnPosterPrimary
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.TerracottaRose
import com.example.ui.theme.WarmSand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TracksAndSubtitlesSheet(
    audioTracks: List<AudioTrackOption>,
    subtitleTracks: List<SubtitleTrackOption>,
    subtitlesDisabled: Boolean,
    externalSubName: String?,
    externalSubCueCount: Int,
    showExternalSubtitles: Boolean,
    subtitleOffsetMs: Long,
    subtitleStyle: SubtitleStylePrefs,
    onDismiss: () -> Unit,
    onSelectAudio: (AudioTrackOption) -> Unit,
    onSelectEmbeddedSub: (SubtitleTrackOption?) -> Unit,
    onLoadExternalSub: () -> Unit,
    onToggleExternalSub: (Boolean) -> Unit,
    onClearExternalSub: () -> Unit,
    onAdjustOffset: (Long) -> Unit,
    onResetOffset: () -> Unit,
    onSubtitleStyleChange: (SubtitleStylePrefs) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IvorySubtle,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Audio & subtitles",
                    style = MaterialTheme.typography.headlineMedium.copy(color = EspressoInk),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = EspressoInk)
                }
            }

            // Audio Tracks
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PaperElevated,
                border = BorderStroke(0.75.dp, WarmSand),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = BurntOrangeBright, modifier = Modifier.size(18.dp))
                        Text("Audio tracks (${audioTracks.size})", style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                    }
                    if (audioTracks.isEmpty()) {
                        Text("No separate audio tracks detected.", style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted))
                    } else {
                        audioTracks.forEach { track ->
                            TrackOptionRow(
                                label = track.label,
                                subtitle = "${track.sampleRateHz / 1000} kHz" + if (!track.isSupported) " • Try FFmpeg" else "",
                                selected = track.isSelected,
                                onClick = { onSelectAudio(track) },
                            )
                        }
                    }
                }
            }

            // Subtitles Section
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PaperElevated,
                border = BorderStroke(0.75.dp, WarmSand),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = BurntOrangeBright, modifier = Modifier.size(18.dp))
                            Text("Subtitles", style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                        }
                        TextButton(onClick = onLoadExternalSub, modifier = Modifier.testTag("load_external_sub_button")) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = BurntOrangeBright, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Import SRT/ASS/VTT", color = BurntOrangeBright)
                        }
                    }

                    TrackOptionRow(
                        label = "Off",
                        subtitle = "Hide subtitles",
                        selected = subtitlesDisabled && !showExternalSubtitles,
                        onClick = {
                            onToggleExternalSub(false)
                            onSelectEmbeddedSub(null)
                        },
                    )

                    if (!externalSubName.isNullOrBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                TrackOptionRow(
                                    label = externalSubName,
                                    subtitle = "External • $externalSubCueCount cues",
                                    selected = showExternalSubtitles,
                                    onClick = { onToggleExternalSub(true) },
                                )
                            }
                            IconButton(onClick = onClearExternalSub) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove external subtitle", tint = TerracottaRose)
                            }
                        }
                    }

                    subtitleTracks.forEach { sub ->
                        TrackOptionRow(
                            label = sub.label,
                            subtitle = "Embedded ${sub.format}",
                            selected = sub.isSelected && !subtitlesDisabled && !showExternalSubtitles,
                            onClick = {
                                onToggleExternalSub(false)
                                onSelectEmbeddedSub(sub)
                            },
                        )
                    }

                    HorizontalDivider(color = WarmSand, modifier = Modifier.padding(vertical = 4.dp))

                    // Real-time Subtitle Sync Offset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Subtitle Sync", style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                VideoFormatUtils.formatOffsetMs(subtitleOffsetMs),
                                style = MaterialTheme.typography.labelSmall.copy(color = BurntOrange, fontWeight = FontWeight.Bold),
                            )
                            if (subtitleOffsetMs != 0L) {
                                TextButton(onClick = onResetOffset) { Text("Reset", color = EspressoMuted) }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SyncStepButton("-500ms") { onAdjustOffset(-500L) }
                        SyncStepButton("-100ms") { onAdjustOffset(-100L) }
                        SyncStepButton("+100ms") { onAdjustOffset(+100L) }
                        SyncStepButton("+500ms") { onAdjustOffset(+500L) }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Text Size (${subtitleStyle.fontSizeSp.toInt()} sp)",
                        style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                    )
                    Slider(
                        value = subtitleStyle.fontSizeSp,
                        onValueChange = { onSubtitleStyleChange(subtitleStyle.copy(fontSizeSp = it)) },
                        valueRange = 14f..34f,
                        colors = SliderDefaults.colors(
                            thumbColor = BurntOrangeBright,
                            activeTrackColor = BurntOrangeBright,
                            inactiveTrackColor = CreamSurface,
                        ),
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Color", style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted))
                        listOf(0xFFFFFFFFL, 0xFFFFD60AL, 0xFF30D158L, 0xFF64D2FFL, 0xFFBF5AF2L).forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .clickable { onSubtitleStyleChange(subtitleStyle.copy(colorArgb = hex)) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (subtitleStyle.colorArgb == hex) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = EspressoInk, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackOptionRow(
    label: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) BurntOrangeContainer else CreamSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (selected) EspressoInk else EspressoInk,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
            )
        }
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = BurntOrangeBright)
        }
        }
    }
}

@Composable
private fun SyncStepButton(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = CreamSurface,
        modifier = Modifier
            .height(48.dp)
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = EspressoInk))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackSpeedSheet(
    currentSpeed: Float,
    onDismiss: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val presets = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IvorySubtle,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Playback speed",
                    style = MaterialTheme.typography.headlineMedium.copy(color = EspressoInk),
                )
                Text(
                    VideoFormatUtils.formatSpeed(currentSpeed),
                    style = MaterialTheme.typography.headlineSmall.copy(color = BurntOrangeBright),
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = { onSelectSpeed((currentSpeed - 0.1f).coerceAtLeast(0.25f)) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Slower", tint = EspressoInk)
                }
                Slider(
                    value = currentSpeed,
                    onValueChange = onSelectSpeed,
                    valueRange = 0.25f..3.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = BurntOrangeBright,
                        activeTrackColor = BurntOrangeBright,
                        inactiveTrackColor = CreamSurface,
                    ),
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onSelectSpeed((currentSpeed + 0.1f).coerceAtMost(3.0f)) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Faster", tint = EspressoInk)
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.chunked(3).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { spd ->
                            val selected = kotlin.math.abs(currentSpeed - spd) < 0.03f
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) BurntOrange else PaperElevated,
                                border = BorderStroke(0.75.dp, if (selected) BurntOrangeBright else WarmSand),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable { onSelectSpeed(spd) },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        VideoFormatUtils.formatSpeed(spd),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (selected) OnPosterPrimary else EspressoInk,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoInfoSheet(
    video: VideoEntity,
    videoWidth: Int,
    videoHeight: Int,
    frameRate: Float,
    bitrateBps: Long,
    videoCodec: String?,
    audioTracks: List<AudioTrackOption>,
    subtitleTracks: List<SubtitleTrackOption>,
    decoderMode: DecoderMode,
    onSwitchDecoder: (DecoderMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IvorySubtle,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Video information",
                style = MaterialTheme.typography.headlineMedium.copy(color = EspressoInk),
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PaperElevated,
                border = BorderStroke(0.75.dp, WarmSand),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoLine("Title", video.title)
                    InfoLine("Container", video.format)
                    InfoLine("Resolution", if (videoWidth > 0) "$videoWidth × $videoHeight" else "—")
                    InfoLine("Video Codec", videoCodec ?: video.videoCodec ?: "—")
                    InfoLine("Frame Rate", "${"%.2f".format(frameRate)} fps")
                    InfoLine("Bitrate", VideoFormatUtils.formatBitrate(if (bitrateBps > 0) bitrateBps else video.bitrateBps))
                    InfoLine("File Size", VideoFormatUtils.formatFileSize(video.fileSizeBytes))
                    InfoLine("Duration", VideoFormatUtils.formatDuration(video.durationMs))
                    InfoLine("Audio Tracks", "${audioTracks.size}")
                    InfoLine("Subtitles", "${subtitleTracks.size} embedded" + if (!video.externalSubtitleName.isNullOrBlank()) " + 1 ext" else "")
                }
            }
            Text("Active decoder engine", style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DecoderMode.entries.forEach { mode ->
                    TrackOptionRow(
                        label = mode.label,
                        subtitle = mode.description,
                        selected = mode == decoderMode,
                        onClick = { onSwitchDecoder(mode) },
                    )
                }
            }
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BurntOrange,
                    contentColor = OnPosterPrimary,
                ),
                modifier = Modifier.fillMaxWidth().height(46.dp),
            ) { Text("Done") }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted))
        Text(
            value,
            style = MaterialTheme.typography.labelSmall.copy(color = EspressoInk),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
