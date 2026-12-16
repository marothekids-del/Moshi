package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.model.CubicBezier
import com.example.ui.theme.MoshiAccentOrange
import com.example.ui.theme.MoshiSurface

@Composable
fun CubicBezierCanvas(
    bezier: CubicBezier,
    playheadProgress: Float = 0.5f,
    onBezierChange: (CubicBezier) -> Unit,
    modifier: Modifier = Modifier
) {
    var p1x by remember(bezier) { mutableFloatStateOf(bezier.x1) }
    var p1y by remember(bezier) { mutableFloatStateOf(bezier.y1) }
    var p2x by remember(bezier) { mutableFloatStateOf(bezier.x2) }
    var p2y by remember(bezier) { mutableFloatStateOf(bezier.y2) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MoshiSurface)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .pointerInput(bezier) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val w = size.width
                        val h = size.height

                        // Check which handle is closer to drag
                        val touchX = (change.position.x / w).coerceIn(0f, 1f)
                        val touchY = 1f - (change.position.y / h)

                        val d1 = kotlin.math.hypot(touchX - p1x, touchY - p1y)
                        val d2 = kotlin.math.hypot(touchX - p2x, touchY - p2y)

                        if (d1 < d2) {
                            p1x = touchX
                            p1y = touchY
                        } else {
                            p2x = touchX
                            p2y = touchY
                        }

                        onBezierChange(CubicBezier(p1x, p1y, p2x, p2y))
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // 1. Grid Lines matching screenshot 05
            val gridColor = Color(0xFF26203D)
            val gridCols = 4
            val gridRows = 4

            for (i in 0..gridCols) {
                val x = i * (w / gridCols)
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), 1.dp.toPx())
            }
            for (j in 0..gridRows) {
                val y = j * (h / gridRows)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), 1.dp.toPx())
            }

            // Map [0..1] curve coordinates to canvas pixels
            // (0,0) is bottom-left, (1,1) is top-right
            val startPx = Offset(0f, h)
            val endPx = Offset(w, 0f)

            val cp1Px = Offset(p1x * w, h - p1y * h)
            val cp2Px = Offset(p2x * w, h - p2y * h)

            // Control point guide lines
            drawLine(Color(0x5522D3EE), startPx, cp1Px, 1.5.dp.toPx())
            drawLine(Color(0x5522D3EE), endPx, cp2Px, 1.5.dp.toPx())

            // 2. Smooth Bezier Curve matching screenshot 05 (lavender/purple #B4A2FF)
            val curvePath = Path().apply {
                moveTo(startPx.x, startPx.y)
                cubicTo(cp1Px.x, cp1Px.y, cp2Px.x, cp2Px.y, endPx.x, endPx.y)
            }
            drawPath(
                path = curvePath,
                color = Color(0xFFB4A2FF),
                style = Stroke(width = 4.dp.toPx())
            )

            // 3. Vertical Orange Playhead Line matching screenshot 05
            val playheadX = (playheadProgress.coerceIn(0f, 1f)) * w
            drawLine(
                color = MoshiAccentOrange,
                start = Offset(playheadX, 0f),
                end = Offset(playheadX, h),
                strokeWidth = 2.dp.toPx()
            )

            // 4. Cyan Control Points at start and end handles
            drawCircle(Color(0xFF22D3EE), 7.dp.toPx(), startPx)
            drawCircle(Color.White, 3.dp.toPx(), startPx)

            drawCircle(Color(0xFF22D3EE), 7.dp.toPx(), endPx)
            drawCircle(Color.White, 3.dp.toPx(), endPx)

            drawCircle(Color(0xFF22D3EE), 6.dp.toPx(), cp1Px)
            drawCircle(Color(0xFF22D3EE), 6.dp.toPx(), cp2Px)
        }
    }
}
