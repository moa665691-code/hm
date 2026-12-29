package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EqPresetEntity
import com.example.data.model.EqualizerState
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeBright
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.EspressoMuted
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.IvorySubtle
import com.example.ui.theme.OnPosterPrimary
import com.example.ui.theme.PaperElevated
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.TerracottaRose
import com.example.ui.theme.WarmHairline
import com.example.ui.theme.WarmSand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerBottomSheet(
    eqState: EqualizerState,
    presets: List<EqPresetEntity>,
    onDismiss: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onBandChange: (index: Int, db: Float) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onVolumeBoostChange: (Int) -> Unit,
    onSelectPreset: (EqPresetEntity) -> Unit,
    onSaveCustomPreset: (String) -> Unit,
    onDeleteCustomPreset: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSaveDialog by remember { mutableStateOf(false) }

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
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = BurntOrangeBright)
                    Column {
                        Text(
                            "7-band equalizer",
                            style = MaterialTheme.typography.headlineMedium.copy(color = EspressoInk),
                        )
                        Text(
                            text = if (eqState.hardwareEqAvailable) {
                                "Preset: ${eqState.activePresetName}"
                            } else {
                                "Visual curve active (audiofx limited on device)"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(color = EspressoMuted),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = eqState.isEnabled,
                        onCheckedChange = onToggleEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPosterPrimary,
                            checkedTrackColor = BurntOrange,
                            uncheckedThumbColor = EspressoMuted,
                            uncheckedTrackColor = CreamSurface,
                        ),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = EspressoInk)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Smooth EQ curve preview Canvas
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = com.example.ui.theme.CinemaCharcoal,
                border = BorderStroke(0.75.dp, WarmSand),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                ) {
                    val midY = size.height / 2f
                    // Zero dB guide line
                    drawLine(
                        color = Color.White.copy(alpha = 0.16f),
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 1.dp.toPx(),
                    )
                    val points = eqState.bandsDb.mapIndexed { idx, db ->
                        val x = size.width * (idx.toFloat() / (eqState.bandsDb.size - 1).coerceAtLeast(1))
                        val norm = (db / 12f).coerceIn(-1f, 1f)
                        val y = midY - norm * (size.height * 0.44f)
                        Offset(x, y)
                    }
                    val linePath = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points.first().x, points.first().y)
                            for (i in 0 until points.lastIndex) {
                                val c1 = Offset((points[i].x + points[i + 1].x) / 2f, points[i].y)
                                val c2 = Offset((points[i].x + points[i + 1].x) / 2f, points[i + 1].y)
                                cubicTo(c1.x, c1.y, c2.x, c2.y, points[i + 1].x, points[i + 1].y)
                            }
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        if (points.isNotEmpty()) {
                            lineTo(points.last().x, size.height)
                            lineTo(points.first().x, size.height)
                            close()
                        }
                    }
                    drawPath(
                        fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(BurntOrangeBright.copy(alpha = if (eqState.isEnabled) 0.42f else 0.12f), Color.Transparent),
                        ),
                    )
                    drawPath(
                        linePath,
                        color = if (eqState.isEnabled) BurntOrangeBright else EspressoMuted.copy(alpha = 0.4f),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                    points.forEach { pt ->
                        drawCircle(
                            color = OnPosterPrimary,
                            radius = 3.5.dp.toPx(),
                            center = pt,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Preset chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp),
            ) {
                items(presets, key = { it.id }) { preset ->
                    val selected = eqState.activePresetId == preset.id
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) BurntOrange else PaperElevated,
                        border = BorderStroke(0.75.dp, if (selected) BurntOrangeBright else WarmSand),
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectPreset(preset) }
                            .testTag("eq_preset_${preset.name.lowercase().replace(' ', '_')}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 13.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) OnPosterPrimary else EspressoInk,
                                ),
                            )
                            if (!preset.isBuiltIn) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Delete preset",
                                    tint = if (selected) OnPosterPrimary else TerracottaRose,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { onDeleteCustomPreset(preset.id) },
                                )
                            }
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BurntOrangeContainer,
                        border = BorderStroke(0.75.dp, BurntOrange.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showSaveDialog = true }
                            .testTag("eq_save_preset_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 13.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = BurntOrangeBright, modifier = Modifier.size(16.dp))
                            Text("Save", style = MaterialTheme.typography.labelLarge.copy(color = EspressoInk))
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 7 Band Sliders
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PaperElevated,
                border = BorderStroke(0.75.dp, WarmSand),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    EqualizerState.BAND_LABELS.forEachIndexed { idx, freqLabel ->
                        val gain = eqState.bandsDb.getOrElse(idx) { 0f }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = freqLabel,
                                style = MaterialTheme.typography.labelSmall.copy(color = EspressoInk),
                                modifier = Modifier.width(46.dp),
                            )
                            Slider(
                                value = gain,
                                onValueChange = { onBandChange(idx, it) },
                                valueRange = -12f..12f,
                                enabled = eqState.isEnabled,
                                colors = SliderDefaults.colors(
                                    thumbColor = BurntOrange,
                                    activeTrackColor = BurntOrange,
                                    inactiveTrackColor = CreamSurface,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${if (gain > 0f) "+" else ""}${"%.1f".format(gain)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (gain != 0f) BurntOrange else EspressoMuted,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                ),
                                modifier = Modifier.width(38.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Bass Boost card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PaperElevated,
                border = BorderStroke(1.dp, WarmSand),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Bass Boost", style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                        Text(
                            "${(eqState.bassBoostStrength / 10)}%",
                            style = MaterialTheme.typography.labelSmall.copy(color = BurntOrange),
                        )
                    }
                    Slider(
                        value = eqState.bassBoostStrength.toFloat(),
                        onValueChange = { onBassBoostChange(it.toInt()) },
                        valueRange = 0f..1000f,
                        enabled = eqState.isEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = EspressoInk,
                            activeTrackColor = EspressoInk,
                            inactiveTrackColor = CreamSurface,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Volume Boost card (100%–200% via LoudnessEnhancer)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PaperElevated,
                border = BorderStroke(1.dp, WarmSand),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Volume Boost", style = MaterialTheme.typography.titleSmall.copy(color = EspressoInk))
                            Text(
                                "Amplify quiet audio above 100%",
                                style = MaterialTheme.typography.bodySmall.copy(color = EspressoMuted),
                            )
                        }
                        Text(
                            "${eqState.volumeBoostPercent}%",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (eqState.volumeBoostPercent > 100) BurntOrange else EspressoMuted,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Slider(
                        value = eqState.volumeBoostPercent.toFloat(),
                        onValueChange = { onVolumeBoostChange(it.toInt()) },
                        valueRange = 100f..200f,
                        colors = SliderDefaults.colors(
                            thumbColor = BurntOrange,
                            activeTrackColor = BurntOrange,
                            inactiveTrackColor = CreamSurface,
                        ),
                        modifier = Modifier.testTag("eq_volume_boost_slider"),
                    )
                }
            }
        }
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(26.dp),
            title = { Text("Save EQ Preset", style = MaterialTheme.typography.headlineMedium) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Preset name") },
                    placeholder = { Text("Warm Headphones") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurntOrange, unfocusedBorderColor = WarmHairline),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCustomPreset(name)
                        showSaveDialog = false
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurntOrange,
                        contentColor = OnPosterPrimary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel", color = EspressoMuted) }
            },
        )
    }
}
