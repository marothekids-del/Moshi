package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MoshiSurface

@Composable
fun TimelineRuler(
    totalDurationSeconds: Float,
    pixelsPerSecond: Float,
    currentPlayheadMs: Long,
    trackLabelWidth: Float,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalWidthDp = ((totalDurationSeconds * pixelsPerSecond) + trackLabelWidth).dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .background(MoshiSurface)
            .pointerInput(totalDurationSeconds, pixelsPerSecond, trackLabelWidth) {
                detectTapGestures { offset ->
                    val timelineX = offset.x - trackLabelWidth
                    if (timelineX >= 0) {
                        val seconds = timelineX / pixelsPerSecond
                        val seekMs = (seconds * 1000L).toLong()
                        onSeek(seekMs)
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val h = size.height

            // Time ruler marks every 2 seconds
            val maxSeconds = totalDurationSeconds.toInt() + 1
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor("#8E88A8")
                textSize = 10.dp.toPx()
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
            }

            for (sec in 0..maxSeconds step 2) {
                val x = trackLabelWidth + sec * pixelsPerSecond
                if (x > size.width) break

                // Major tick
                drawLine(
                    color = Color(0xFF4C446E),
                    start = Offset(x, h - 8.dp.toPx()),
                    end = Offset(x, h),
                    strokeWidth = 1.5.dp.toPx()
                )

                // Time label e.g. "0:00", "0:02", "0:04"
                val timeStr = String.format("%d:%02d", sec / 60, sec % 60)
                drawContext.canvas.nativeCanvas.drawText(
                    timeStr,
                    x,
                    h - 12.dp.toPx(),
                    textPaint
                )

                // Minor tick at sec + 1
                val minorX = trackLabelWidth + (sec + 1) * pixelsPerSecond
                if (minorX <= size.width) {
                    drawLine(
                        color = Color(0xFF383254),
                        start = Offset(minorX, h - 4.dp.toPx()),
                        end = Offset(minorX, h),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
        }
    }
}
