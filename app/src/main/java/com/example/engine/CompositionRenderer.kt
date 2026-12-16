package com.example.engine

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.example.model.*
import kotlin.math.cos
import kotlin.math.sin

object CompositionRenderer {

    fun renderCompositionToCanvas(
        drawScope: DrawScope,
        composition: Composition,
        currentTimeMs: Long,
        selectedLayerId: String? = null
    ) {
        val compWidth = composition.width.toFloat()
        val compHeight = composition.height.toFloat()

        val canvasWidth = drawScope.size.width
        val canvasHeight = drawScope.size.height

        // Calculate scale to fit composition inside canvas preserving aspect ratio
        val scaleX = canvasWidth / compWidth
        val scaleY = canvasHeight / compHeight
        val fitScale = minOf(scaleX, scaleY)

        val offsetX = (canvasWidth - compWidth * fitScale) / 2f
        val offsetY = (canvasHeight - compHeight * fitScale) / 2f

        // Draw Composition Background
        drawScope.drawRect(
            color = Color(composition.backgroundColorHex),
            topLeft = Offset(offsetX, offsetY),
            size = Size(compWidth * fitScale, compHeight * fitScale)
        )

        // Draw grid / guidelines subtly
        val gridColor = Color(0x15FFFFFF)
        val stepX = (compWidth * fitScale) / 4f
        for (i in 1..3) {
            val gx = offsetX + i * stepX
            drawScope.drawLine(gridColor, Offset(gx, offsetY), Offset(gx, offsetY + compHeight * fitScale), 1f)
        }
        val stepY = (compHeight * fitScale) / 4f
        for (i in 1..3) {
            val gy = offsetY + i * stepY
            drawScope.drawLine(gridColor, Offset(offsetX, gy), Offset(offsetX + compWidth * fitScale, gy), 1f)
        }

        // Render each track and active clips
        for (track in composition.tracks) {
            if (track.isMuted) continue
            for (clip in track.clips) {
                if (!KeyframeInterpolator.isClipActive(clip, currentTimeMs)) continue

                val transform = KeyframeInterpolator.interpolateTransform(clip, currentTimeMs)
                if (transform.opacity <= 0.01f) continue

                // Map clip position from composition coordinates to canvas coordinates
                val cx = offsetX + transform.positionX * fitScale
                val cy = offsetY + transform.positionY * fitScale

                val isSelected = clip.id == selectedLayerId

                drawScope.rotate(transform.rotation, pivot = Offset(cx, cy)) {
                    scale(
                        scaleX = transform.scaleX * fitScale,
                        scaleY = transform.scaleY * fitScale,
                        pivot = Offset(cx, cy)
                    ) {
                        when (clip.type) {
                            LayerType.SHAPE -> renderShape(drawScope, clip.shapeData, cx, cy, transform.opacity)
                            LayerType.TEXT -> renderText(drawScope, clip.textData, cx, cy, transform.opacity)
                            LayerType.VIDEO -> renderVideoClip(drawScope, clip, cx, cy, transform.opacity)
                            LayerType.IMAGE -> renderImageClip(drawScope, clip, cx, cy, transform.opacity)
                            LayerType.AUDIO -> { /* Audio is audible, no visual in canvas */ }
                        }

                        if (isSelected) {
                            // Render selection outline & handles
                            drawSelectionBox(drawScope, cx, cy, clip)
                        }
                    }
                }
            }
        }
    }

    private fun renderShape(
        drawScope: DrawScope,
        shapeData: ShapeData?,
        cx: Float,
        cy: Float,
        opacity: Float
    ) {
        val shape = shapeData ?: ShapeData()
        val width = shape.width
        val height = shape.height
        val halfW = width / 2f
        val halfH = height / 2f

        val baseColor = Color(shape.fillColorHex).copy(alpha = Color(shape.fillColorHex).alpha * opacity)
        val endColor = shape.gradientEndColorHex?.let {
            Color(it).copy(alpha = Color(it).alpha * opacity)
        }

        val brush = if (endColor != null) {
            Brush.linearGradient(
                colors = listOf(baseColor, endColor),
                start = Offset(cx - halfW, cy - halfH),
                end = Offset(cx + halfW, cy + halfH)
            )
        } else {
            SolidColor(baseColor)
        }

        when (shape.shapeType) {
            ShapeType.RECTANGLE -> {
                drawScope.drawRect(
                    brush = brush,
                    topLeft = Offset(cx - halfW, cy - halfH),
                    size = Size(width, height)
                )
            }
            ShapeType.ROUNDED_RECT, ShapeType.GRADIENT_BAR -> {
                drawScope.drawRoundRect(
                    brush = brush,
                    topLeft = Offset(cx - halfW, cy - halfH),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(shape.cornerRadius, shape.cornerRadius)
                )
            }
            ShapeType.CIRCLE -> {
                val radius = minOf(width, height) / 2f
                drawScope.drawCircle(
                    brush = brush,
                    radius = radius,
                    center = Offset(cx, cy)
                )
            }
            ShapeType.BURST -> {
                // Multi-ring burst visual
                val radius = minOf(width, height) / 2f
                drawScope.drawCircle(
                    brush = brush,
                    radius = radius,
                    center = Offset(cx, cy)
                )
                drawScope.drawCircle(
                    color = Color.White.copy(alpha = 0.3f * opacity),
                    radius = radius * 0.7f,
                    center = Offset(cx, cy)
                )
                drawScope.drawCircle(
                    color = Color.White.copy(alpha = 0.6f * opacity),
                    radius = radius * 0.4f,
                    center = Offset(cx, cy)
                )
            }
            ShapeType.STAR -> {
                val path = Path().apply {
                    val outer = width / 2f
                    val inner = outer * 0.45f
                    for (i in 0 until 10) {
                        val r = if (i % 2 == 0) outer else inner
                        val angle = (i * 36 - 90) * (Math.PI / 180.0)
                        val x = cx + (r * cos(angle)).toFloat()
                        val y = cy + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawScope.drawPath(path, brush = brush)
            }
            ShapeType.ARROW -> {
                val path = Path().apply {
                    moveTo(cx - halfW, cy - halfH * 0.5f)
                    lineTo(cx + halfW * 0.2f, cy - halfH * 0.5f)
                    lineTo(cx + halfW * 0.2f, cy - halfH)
                    lineTo(cx + halfW, cy)
                    lineTo(cx + halfW * 0.2f, cy + halfH)
                    lineTo(cx + halfW * 0.2f, cy + halfH * 0.5f)
                    lineTo(cx - halfW, cy + halfH * 0.5f)
                    close()
                }
                drawScope.drawPath(path, brush = brush)
            }
            ShapeType.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(cx, cy - halfH)
                    lineTo(cx + halfW, cy + halfH)
                    lineTo(cx - halfW, cy + halfH)
                    close()
                }
                drawScope.drawPath(path, brush = brush)
            }
            ShapeType.WAVE_LINE -> {
                val path = Path().apply {
                    moveTo(cx - halfW, cy)
                    cubicTo(
                        cx - halfW * 0.5f, cy - halfH,
                        cx, cy + halfH,
                        cx + halfW * 0.5f, cy
                    )
                    lineTo(cx + halfW, cy)
                }
                drawScope.drawPath(
                    path,
                    brush = brush,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
                )
            }
        }
    }

    private fun renderText(
        drawScope: DrawScope,
        textData: TextData?,
        cx: Float,
        cy: Float,
        opacity: Float
    ) {
        val data = textData ?: return
        val textColor = Color(data.fontColorHex).copy(alpha = Color(data.fontColorHex).alpha * opacity)

        drawScope.drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                color = textColor.toArgb()
                textSize = data.fontSize
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = if (data.isBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            }

            // Draw shadow for cinematic feel
            val shadowPaint = Paint().apply {
                color = Color.Black.copy(alpha = 0.4f * opacity).toArgb()
                textSize = data.fontSize
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = paint.typeface
            }
            canvas.nativeCanvas.drawText(data.text, cx + 2f, cy + (data.fontSize / 3f) + 2f, shadowPaint)
            canvas.nativeCanvas.drawText(data.text, cx, cy + (data.fontSize / 3f), paint)

            data.subtitleText?.let { sub ->
                val subPaint = Paint().apply {
                    color = Color(0xFF22D3EE).copy(alpha = 0.9f * opacity).toArgb()
                    textSize = data.fontSize * 0.5f
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                }
                canvas.nativeCanvas.drawText(sub, cx, cy + data.fontSize + 12f, subPaint)
            }
        }
    }

    private fun renderVideoClip(
        drawScope: DrawScope,
        clip: MotionLayer,
        cx: Float,
        cy: Float,
        opacity: Float
    ) {
        // Video backdrop card with aerial motion graphic gradient
        val width = 800f
        val height = 450f
        val brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF1E3A4C).copy(alpha = 0.85f * opacity),
                Color(0xFF0F2634).copy(alpha = 0.95f * opacity)
            ),
            start = Offset(cx - width / 2f, cy - height / 2f),
            end = Offset(cx + width / 2f, cy + height / 2f)
        )
        drawScope.drawRoundRect(
            brush = brush,
            topLeft = Offset(cx - width / 2f, cy - height / 2f),
            size = Size(width, height),
            cornerRadius = CornerRadius(16f, 16f)
        )
    }

    private fun renderImageClip(
        drawScope: DrawScope,
        clip: MotionLayer,
        cx: Float,
        cy: Float,
        opacity: Float
    ) {
        val width = 400f
        val height = 300f
        drawScope.drawRoundRect(
            color = Color(0xFF2D2548).copy(alpha = opacity),
            topLeft = Offset(cx - width / 2f, cy - height / 2f),
            size = Size(width, height),
            cornerRadius = CornerRadius(12f, 12f)
        )
    }

    private fun drawSelectionBox(
        drawScope: DrawScope,
        cx: Float,
        cy: Float,
        clip: MotionLayer
    ) {
        val boxWidth = when (clip.type) {
            LayerType.TEXT -> 480f
            LayerType.SHAPE -> (clip.shapeData?.width ?: 300f) + 30f
            LayerType.VIDEO -> 820f
            else -> 320f
        }
        val boxHeight = when (clip.type) {
            LayerType.TEXT -> 100f
            LayerType.SHAPE -> (clip.shapeData?.height ?: 120f) + 30f
            LayerType.VIDEO -> 470f
            else -> 220f
        }

        val strokeColor = Color(0xFF22D3EE)
        drawScope.drawRoundRect(
            color = strokeColor,
            topLeft = Offset(cx - boxWidth / 2f, cy - boxHeight / 2f),
            size = Size(boxWidth, boxHeight),
            cornerRadius = CornerRadius(8f, 8f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
            )
        )

        // Corner handles
        val handleRadius = 6f
        val corners = listOf(
            Offset(cx - boxWidth / 2f, cy - boxHeight / 2f),
            Offset(cx + boxWidth / 2f, cy - boxHeight / 2f),
            Offset(cx - boxWidth / 2f, cy + boxHeight / 2f),
            Offset(cx + boxWidth / 2f, cy + boxHeight / 2f)
        )
        for (corner in corners) {
            drawScope.drawCircle(Color.White, handleRadius + 2f, corner)
            drawScope.drawCircle(strokeColor, handleRadius, corner)
        }
    }
}
