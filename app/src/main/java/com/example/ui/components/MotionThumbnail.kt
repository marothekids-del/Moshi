package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MoshiSurfaceElevated

/**
 * Procedural motion graphics thumbnail canvas matching the visual style in MOSHI UI screenshots.
 */
@Composable
fun MotionThumbnail(
    primaryColorHex: Long = 0xFF7C5CFF,
    secondaryColorHex: Long = 0xFF22D3EE,
    durationText: String? = null,
    aspectRatioText: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MoshiSurfaceElevated)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Background subtle gradient
            val bgBrush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF131024),
                    Color(0xFF1B1733)
                ),
                start = Offset.Zero,
                end = Offset(w, h)
            )
            drawRect(bgBrush)

            val primary = Color(primaryColorHex)
            val secondary = Color(secondaryColorHex)

            // Dynamic geometric compositions matching screenshots 01, 02, 03:
            // 1. Slanted bar / capsule
            drawRoundRect(
                color = primary,
                topLeft = Offset(w * 0.15f, h * 0.25f),
                size = Size(w * 0.55f, h * 0.12f),
                cornerRadius = CornerRadius(h * 0.06f, h * 0.06f)
            )

            // 2. Large circular element
            drawCircle(
                color = secondary.copy(alpha = 0.85f),
                radius = h * 0.28f,
                center = Offset(w * 0.65f, h * 0.55f)
            )

            // 3. Orbital ring
            drawCircle(
                color = secondary,
                radius = h * 0.32f,
                center = Offset(w * 0.35f, h * 0.58f),
                style = Stroke(width = 4.dp.toPx())
            )

            // 4. Overlapping accent sphere
            drawCircle(
                color = primary.copy(alpha = 0.9f),
                radius = h * 0.22f,
                center = Offset(w * 0.38f, h * 0.58f)
            )

            // 5. Lower white/teal title bars
            drawRoundRect(
                color = Color.White.copy(alpha = 0.8f),
                topLeft = Offset(w * 0.15f, h * 0.82f),
                size = Size(w * 0.45f, 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawRoundRect(
                color = secondary.copy(alpha = 0.6f),
                topLeft = Offset(w * 0.15f, h * 0.88f),
                size = Size(w * 0.3f, 3.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }

        // Top badges: Duration & Aspect Ratio
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (durationText != null) {
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = durationText,
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }
            if (aspectRatioText != null) {
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = aspectRatioText,
                        color = Color(0xFF22D3EE),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
