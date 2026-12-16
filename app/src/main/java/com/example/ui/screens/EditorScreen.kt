package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CompositionRenderer
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.EditorViewModel

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    projectId: String,
    onBack: () -> Unit,
    onOpenKeyframes: (layerId: String, property: PropertyType) -> Unit,
    onExportClick: () -> Unit
) {
    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    val composition by viewModel.composition.collectAsState()
    val currentPlayheadMs by viewModel.currentPlayheadMs.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val selectedLayerId by viewModel.selectedLayerId.collectAsState()
    val selectedProperty by viewModel.selectedPropertyType.collectAsState()
    val saveStatusMessage by viewModel.saveStatusMessage.collectAsState()

    val currentComp = composition ?: PresetTemplates.nileDeltaComposition
    val selectedLayer = currentComp.findLayerById(selectedLayerId ?: "")

    var showAddLayerDialog by remember { mutableStateOf(false) }

    // Timecode calculations: HH:MM:SS:FF
    val currentSeconds = currentPlayheadMs / 1000f
    val currentFrame = ((currentSeconds % 1f) * 30).toInt()
    val currentSecPart = currentSeconds.toInt()
    val currentTimecode = String.format(
        "00:00:%02d:%02d",
        currentSecPart,
        currentFrame
    )

    val totalSeconds = currentComp.durationMs / 1000f
    val totalTimecode = String.format(
        "00:00:%02d:00",
        totalSeconds.toInt()
    )

    val pixelsPerSecond = 55f
    val trackLabelWidth = 80f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MoshiBackground)
            .testTag("editor_screen")
    ) {
        // Top Bar matching screenshot 04
        EditorTopBar(
            projectName = currentComp.name,
            saveStatusText = saveStatusMessage,
            onBack = onBack,
            onUndo = { viewModel.undo() },
            onRedo = { viewModel.redo() },
            onSave = { viewModel.manualSave() },
            onExport = onExportClick
        )

        // 16:9 Interactive Composition Viewport matching screenshot 04
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(14.dp))
                .background(MoshiSurface)
                .testTag("editor_preview_viewport")
        ) {
            // Live Composition Canvas with direct gesture manipulation
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedLayerId, currentPlayheadMs) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            if (selectedLayer != null) {
                                val currentX = selectedLayer.initialTransform.positionX
                                val currentY = selectedLayer.initialTransform.positionY
                                viewModel.updateSelectedLayer {
                                    it.copy(
                                        initialTransform = it.initialTransform.copy(
                                            positionX = currentX + dragAmount.x * 2f,
                                            positionY = currentY + dragAmount.y * 2f
                                        )
                                    )
                                }
                            }
                        }
                    }
            ) {
                CompositionRenderer.renderCompositionToCanvas(
                    drawScope = this,
                    composition = currentComp,
                    currentTimeMs = currentPlayheadMs,
                    selectedLayerId = selectedLayerId
                )
            }

            // Top-left resolution badge: "16:9 · 1920x1080"
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${currentComp.aspectRatio} · ${currentComp.width}x${currentComp.height}",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Top-right preview quality badge: "Preview ½"
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Preview ½",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Transport Bar matching screenshot 04
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Timecode display: 00:00:09:24 / 00:00:12:00
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$currentTimecode / $totalTimecode",
                    color = MoshiTextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Transport Controls: Step Back, Play/Pause, Step Forward
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = { viewModel.stepFrameBackward() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Step Backward",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Large Purple Circular Play/Pause Button
                IconButton(
                    onClick = { viewModel.togglePlay() },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MoshiPrimary)
                        .testTag("editor_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.stepFrameForward() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Step Forward",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Quick Parameter Chips Row matching screenshot 04
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "Text layer" / Layer Name Chip
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MoshiSurfaceElevated)
                    .border(1.dp, MoshiSecondary, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = selectedLayer?.name ?: "Composition",
                    color = MoshiSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Property Chips: Position, Scale, Rotation, Opacity
            PropertyChip(
                label = "Position",
                isSelected = selectedProperty == PropertyType.POSITION_Y || selectedProperty == PropertyType.POSITION_X,
                onClick = {
                    selectedLayer?.let { onOpenKeyframes(it.id, PropertyType.POSITION_Y) }
                }
            )

            PropertyChip(
                label = "Scale",
                isSelected = selectedProperty == PropertyType.SCALE,
                onClick = {
                    selectedLayer?.let { onOpenKeyframes(it.id, PropertyType.SCALE) }
                }
            )

            PropertyChip(
                label = "Rotation",
                isSelected = selectedProperty == PropertyType.ROTATION,
                onClick = {
                    selectedLayer?.let { onOpenKeyframes(it.id, PropertyType.ROTATION) }
                }
            )

            PropertyChip(
                label = "Opacity",
                isSelected = selectedProperty == PropertyType.OPACITY,
                onClick = {
                    selectedLayer?.let { onOpenKeyframes(it.id, PropertyType.OPACITY) }
                }
            )

            // Add Layer Chip
            IconButton(
                onClick = { showAddLayerDialog = true },
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MoshiSurfaceLight)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Layer", tint = Color.White, modifier = Modifier.size(16.dp))
            }

            // Delete Layer Chip
            if (selectedLayer != null) {
                IconButton(
                    onClick = { viewModel.deleteSelectedLayer() },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3F1B25))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Layer", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Multi-Track Non-Linear Timeline matching screenshot 04
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MoshiSurface)
                .testTag("editor_timeline_box")
        ) {
            val horizontalScrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Timeline Time Ruler
                TimelineRuler(
                    totalDurationSeconds = totalSeconds,
                    pixelsPerSecond = pixelsPerSecond,
                    currentPlayheadMs = currentPlayheadMs,
                    trackLabelWidth = trackLabelWidth,
                    onSeek = { viewModel.seekTo(it) }
                )

                // Track Rows
                for (track in currentComp.tracks) {
                    TimelineTrackRow(
                        track = track,
                        pixelsPerSecond = pixelsPerSecond,
                        selectedLayerId = selectedLayerId,
                        onSelectLayer = { viewModel.selectLayer(it) },
                        onKeyframeClick = { layerId, prop ->
                            viewModel.selectLayer(layerId)
                            onOpenKeyframes(layerId, prop)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(60.dp))
            }

            // Vertical Orange Playhead Scrubber Line matching screenshot 04
            val playheadXDp = (trackLabelWidth + (currentPlayheadMs / 1000f) * pixelsPerSecond).dp

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .offset(x = playheadXDp)
                    .width(2.dp)
                    .background(MoshiAccentOrange)
            ) {
                // Playhead top handle (orange marker)
                Box(
                    modifier = Modifier
                        .offset(x = (-6).dp, y = 0.dp)
                        .size(width = 14.dp, height = 18.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MoshiAccentOrange)
                )
            }
        }
    }

    if (showAddLayerDialog) {
        AddLayerDialog(
            onDismiss = { showAddLayerDialog = false },
            onAdd = { name, type ->
                viewModel.addClipToTimeline(name, type)
                showAddLayerDialog = false
            }
        )
    }
}

@Composable
private fun PropertyChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) MoshiPrimary else MoshiSurfaceElevated)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else MoshiTextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AddLayerDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, type: LayerType) -> Unit
) {
    var layerName by remember { mutableStateOf("New Layer") }
    var layerType by remember { mutableStateOf(LayerType.TEXT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Layer", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = layerName,
                    onValueChange = { layerName = it },
                    label = { Text("Layer Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Text("Layer Type", color = MoshiTextSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (type in listOf(LayerType.TEXT, LayerType.SHAPE, LayerType.IMAGE, LayerType.AUDIO)) {
                        val isSelected = layerType == type
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MoshiPrimary else MoshiSurfaceElevated)
                                .clickable { layerType = type }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(type.displayName, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(layerName, layerType) },
                colors = ButtonDefaults.buttonColors(containerColor = MoshiPrimary)
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MoshiTextSecondary)
            }
        },
        containerColor = MoshiSurface
    )
}
