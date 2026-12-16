package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun TimelineTrackRow(
    track: TimelineTrack,
    pixelsPerSecond: Float,
    selectedLayerId: String?,
    onSelectLayer: (String) -> Unit,
    onKeyframeClick: (layerId: String, property: PropertyType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Track Header on Left (e.g. "Video 1", "Title", "Subtitle", "Logo", "Shape", "Audio 1")
        Box(
            modifier = Modifier
                .width(80.dp)
                .fillMaxHeight()
                .padding(start = 12.dp, end = 6.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = track.name,
                color = MoshiTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Track Clips Lane
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(MoshiSurfaceElevated)
        ) {
            for (clip in track.clips) {
                val startSec = clip.startTimeMs / 1000f
                val durSec = clip.durationMs / 1000f

                val startXDp = (startSec * pixelsPerSecond).dp
                val widthDp = (durSec * pixelsPerSecond).dp

                val isSelected = clip.id == selectedLayerId

                val clipBgColor = when (clip.type) {
                    LayerType.VIDEO -> MoshiTrackVideo
                    LayerType.TEXT -> if (clip.textData?.isRtl == true) MoshiTrackSubtitle else MoshiTrackTitle
                    LayerType.SHAPE -> MoshiTrackShape
                    LayerType.AUDIO -> MoshiTrackAudio
                    LayerType.IMAGE -> MoshiTrackLogo
                }

                Box(
                    modifier = Modifier
                        .offset(x = startXDp)
                        .width(widthDp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(clipBgColor)
                        .then(
                            if (isSelected) Modifier.border(2.dp, MoshiSecondary, RoundedCornerShape(6.dp))
                            else Modifier
                        )
                        .clickable { onSelectLayer(clip.id) }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (clip.type == LayerType.AUDIO && clip.audioData != null) {
                        // Render waveform bars matching screenshot 04
                        WaveformCanvas(
                            waveformPoints = clip.audioData.waveformPoints,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Clip Name
                        Text(
                            text = clip.name,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Keyframe Diamond Markers matching screenshot 04 & 05
                    for ((propType, keyframes) in clip.keyframes) {
                        for (kf in keyframes) {
                            val kfOffsetSec = (kf.timeMs - clip.startTimeMs) / 1000f
                            val kfXDp = (kfOffsetSec * pixelsPerSecond).dp - 6.dp

                            if (kfOffsetSec >= 0 && kfOffsetSec <= durSec) {
                                DiamondKeyframeMarker(
                                    modifier = Modifier
                                        .offset(x = kfXDp)
                                        .size(12.dp)
                                        .clickable { onKeyframeClick(clip.id, propType) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiamondKeyframeMarker(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w / 2f, 0f)
            lineTo(w, h / 2f)
            lineTo(w / 2f, h)
            lineTo(0f, h / 2f)
            close()
        }
        drawPath(path, color = Color(0xFF22D3EE))
    }
}

@Composable
fun WaveformCanvas(
    waveformPoints: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = waveformPoints.size
        if (count == 0) return@Canvas

        val w = size.width
        val h = size.height
        val barWidth = 3.dp.toPx()
        val spacing = 2.dp.toPx()
        val totalBar = barWidth + spacing
        val maxBars = (w / totalBar).toInt().coerceAtMost(count)

        for (i in 0 until maxBars) {
            val point = waveformPoints[i % count]
            val barH = h * point * 0.8f
            val x = i * totalBar
            val y = (h - barH) / 2f

            drawLine(
                color = Color(0xFF22D3EE).copy(alpha = 0.85f),
                start = Offset(x, y),
                end = Offset(x, y + barH),
                strokeWidth = barWidth
            )
        }
    }
}
