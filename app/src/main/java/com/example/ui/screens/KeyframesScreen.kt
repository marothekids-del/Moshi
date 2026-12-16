package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.CubicBezierCanvas
import com.example.ui.components.DiamondKeyframeMarker
import com.example.ui.theme.*
import com.example.viewmodel.EditorViewModel

@Composable
fun KeyframesScreen(
    viewModel: EditorViewModel,
    projectId: String,
    layerId: String,
    onBack: () -> Unit
) {
    val composition by viewModel.composition.collectAsState()
    val currentPlayheadMs by viewModel.currentPlayheadMs.collectAsState()
    val currentComp = composition ?: PresetTemplates.nileDeltaComposition
    val layer = currentComp.findLayerById(layerId) ?: currentComp.tracks.firstOrNull()?.clips?.firstOrNull()

    var selectedProperty by remember { mutableStateOf(PropertyType.POSITION_Y) }
    var selectedEasingPreset by remember { mutableStateOf(EasingType.EASE_IN) }
    var currentBezier by remember { mutableStateOf(CubicBezier.EaseIn) }

    val keyframesForProp = layer?.keyframes?.get(selectedProperty) ?: emptyList()
    val activeKeyframe = keyframesForProp.minByOrNull { kotlin.math.abs(it.timeMs - currentPlayheadMs) }

    LaunchedEffect(activeKeyframe) {
        if (activeKeyframe != null) {
            currentBezier = activeKeyframe.bezier
            selectedEasingPreset = activeKeyframe.easingType
        }
    }

    // Progress in the current keyframe interval
    val startMs = keyframesForProp.firstOrNull()?.timeMs ?: 2000L
    val endMs = keyframesForProp.lastOrNull()?.timeMs ?: 4000L
    val playheadProgress = if (endMs > startMs) {
        ((currentPlayheadMs - startMs).toFloat() / (endMs - startMs)).coerceIn(0f, 1f)
    } else 0.5f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MoshiBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 30.dp)
            .testTag("keyframes_screen")
    ) {
        // Top Action Bar matching screenshot 05
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("keyframes_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.padding(start = 4.dp)) {
                    Text(
                        text = "Keyframes",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${layer?.type?.displayName ?: "Layer"} · \"${layer?.name ?: "Clip"}\"",
                        color = MoshiTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Step Previous Keyframe, Step Next Keyframe
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = {
                        val prev = keyframesForProp.filter { it.timeMs < currentPlayheadMs }.maxByOrNull { it.timeMs }
                        if (prev != null) viewModel.seekTo(prev.timeMs)
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous Keyframe",
                        tint = MoshiTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        val next = keyframesForProp.filter { it.timeMs > currentPlayheadMs }.minByOrNull { it.timeMs }
                        if (next != null) viewModel.seekTo(next.timeMs)
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Keyframe",
                        tint = MoshiTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // "Easing curve" Section matching screenshot 05
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Easing curve",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                // Formula display e.g. "cubic-bezier(.42, 0, 1, 1)"
                Text(
                    text = currentBezier.toDisplayString(),
                    color = MoshiTextSecondary,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Cubic Bezier Graph Canvas matching screenshot 05
            CubicBezierCanvas(
                bezier = currentBezier,
                playheadProgress = playheadProgress,
                onBezierChange = { newBezier ->
                    currentBezier = newBezier
                    selectedEasingPreset = EasingType.CUBIC_BEZIER
                    if (activeKeyframe != null) {
                        viewModel.updateKeyframe(selectedProperty, activeKeyframe.id, EasingType.CUBIC_BEZIER, newBezier)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Time labels below graph: "Start · 00:00:02:00", "Playhead", "End · 00:00:04:00"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format("Start · 00:00:%02d:00", (startMs / 1000).toInt()),
                    color = MoshiTextMuted,
                    fontSize = 11.sp
                )
                Text(
                    text = "Playhead",
                    color = MoshiAccentOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = String.format("End · 00:00:%02d:00", (endMs / 1000).toInt()),
                    color = MoshiTextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Easing Preset Buttons matching screenshot 05:
            // Linear, Ease in, Ease out
            // Ease in-out, Overshoot, Bounce
            val presets = listOf(
                EasingType.LINEAR,
                EasingType.EASE_IN,
                EasingType.EASE_OUT,
                EasingType.EASE_IN_OUT,
                EasingType.OVERSHOOT,
                EasingType.BOUNCE
            )

            for (row in presets.chunked(3)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (preset in row) {
                        val isSelected = selectedEasingPreset == preset
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MoshiPrimary.copy(alpha = 0.35f) else MoshiSurface)
                                .then(
                                    if (isSelected) Modifier.background(MoshiPrimary.copy(alpha = 0.25f))
                                    else Modifier
                                )
                                .clickable {
                                    selectedEasingPreset = preset
                                    val newBez = CubicBezier.fromPreset(preset)
                                    currentBezier = newBez
                                    if (activeKeyframe != null) {
                                        viewModel.updateKeyframe(selectedProperty, activeKeyframe.id, preset, newBez)
                                    }
                                }
                        ) {
                            Text(
                                text = preset.displayName,
                                color = if (isSelected) Color.White else MoshiTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // "Properties" Section matching screenshot 05
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Properties",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Time 0:00 – 4:00",
                    color = MoshiTextMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Position Row
            PropertyLaneRow(
                label = "Position",
                valueText = "960, 540",
                isSelected = selectedProperty == PropertyType.POSITION_Y || selectedProperty == PropertyType.POSITION_X,
                keyframeTimes = listOf(0L, 2000L, 4000L),
                currentPlayheadMs = currentPlayheadMs,
                onSelect = { selectedProperty = PropertyType.POSITION_Y },
                onAddKeyframe = {
                    val currentY = layer?.initialTransform?.positionY ?: 540f
                    viewModel.addKeyframeToSelectedLayer(PropertyType.POSITION_Y, currentY, selectedEasingPreset)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Scale Row
            PropertyLaneRow(
                label = "Scale",
                valueText = "100%",
                isSelected = selectedProperty == PropertyType.SCALE,
                keyframeTimes = listOf(2000L, 3500L),
                currentPlayheadMs = currentPlayheadMs,
                onSelect = { selectedProperty = PropertyType.SCALE },
                onAddKeyframe = {
                    val currentSc = layer?.initialTransform?.scaleX ?: 1f
                    viewModel.addKeyframeToSelectedLayer(PropertyType.SCALE, currentSc, selectedEasingPreset)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Rotation Row
            PropertyLaneRow(
                label = "Rotation",
                valueText = "0°",
                isSelected = selectedProperty == PropertyType.ROTATION,
                keyframeTimes = listOf(1000L, 3000L),
                currentPlayheadMs = currentPlayheadMs,
                onSelect = { selectedProperty = PropertyType.ROTATION },
                onAddKeyframe = {
                    val currentRot = layer?.initialTransform?.rotation ?: 0f
                    viewModel.addKeyframeToSelectedLayer(PropertyType.ROTATION, currentRot, selectedEasingPreset)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Opacity Row
            PropertyLaneRow(
                label = "Opacity",
                valueText = "100%",
                isSelected = selectedProperty == PropertyType.OPACITY,
                keyframeTimes = listOf(1500L, 2200L),
                currentPlayheadMs = currentPlayheadMs,
                onSelect = { selectedProperty = PropertyType.OPACITY },
                onAddKeyframe = {
                    val currentOp = layer?.initialTransform?.opacity ?: 1f
                    viewModel.addKeyframeToSelectedLayer(PropertyType.OPACITY, currentOp, selectedEasingPreset)
                }
            )
        }
    }
}

@Composable
private fun PropertyLaneRow(
    label: String,
    valueText: String,
    isSelected: Boolean,
    keyframeTimes: List<Long>,
    currentPlayheadMs: Long,
    onSelect: () -> Unit,
    onAddKeyframe: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) MoshiSurfaceElevated else MoshiSurface)
            .clickable { onSelect() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                color = if (isSelected) Color.White else MoshiTextSecondary,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.width(80.dp)
            )

            Text(
                text = valueText,
                color = MoshiTextMuted,
                fontSize = 12.sp,
                modifier = Modifier.width(70.dp)
            )

            // Diamond keyframe indicators along the timeline
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 12.dp)
            ) {
                for (time in keyframeTimes) {
                    DiamondKeyframeMarker(modifier = Modifier.size(12.dp))
                }
            }
        }

        // Add Keyframe Quick Button
        IconButton(
            onClick = onAddKeyframe,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Keyframe",
                tint = MoshiSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
