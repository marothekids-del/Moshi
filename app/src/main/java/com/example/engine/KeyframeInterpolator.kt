package com.example.engine

import com.example.model.*

object KeyframeInterpolator {

    fun interpolateProperty(
        keyframes: List<Keyframe>?,
        currentTimeMs: Long,
        defaultValue: Float
    ): Float {
        if (keyframes.isNullOrEmpty()) return defaultValue
        if (keyframes.size == 1) return keyframes[0].value

        val sorted = keyframes.sortedBy { it.timeMs }
        if (currentTimeMs <= sorted.first().timeMs) {
            return sorted.first().value
        }
        if (currentTimeMs >= sorted.last().timeMs) {
            return sorted.last().value
        }

        // Find boundary keyframes
        for (i in 0 until sorted.size - 1) {
            val k1 = sorted[i]
            val k2 = sorted[i + 1]
            if (currentTimeMs in k1.timeMs..k2.timeMs) {
                val span = (k2.timeMs - k1.timeMs).toFloat()
                if (span <= 0f) return k1.value
                val rawProgress = ((currentTimeMs - k1.timeMs) / span).coerceIn(0f, 1f)
                val easedProgress = k1.bezier.evaluate(rawProgress)
                return k1.value + (k2.value - k1.value) * easedProgress
            }
        }

        return defaultValue
    }

    fun interpolateTransform(layer: MotionLayer, currentTimeMs: Long): Transform {
        val base = layer.initialTransform
        val kfs = layer.keyframes

        val posX = interpolateProperty(kfs[PropertyType.POSITION_X], currentTimeMs, base.positionX)
        val posY = interpolateProperty(kfs[PropertyType.POSITION_Y], currentTimeMs, base.positionY)
        val scale = interpolateProperty(kfs[PropertyType.SCALE], currentTimeMs, base.scaleX)
        val rot = interpolateProperty(kfs[PropertyType.ROTATION], currentTimeMs, base.rotation)
        val op = interpolateProperty(kfs[PropertyType.OPACITY], currentTimeMs, base.opacity).coerceIn(0f, 1f)

        return Transform(
            positionX = posX,
            positionY = posY,
            scaleX = scale,
            scaleY = scale,
            rotation = rot,
            opacity = op,
            anchorX = base.anchorX,
            anchorY = base.anchorY
        )
    }

    /**
     * Checks if a clip is active at currentTimeMs
     */
    fun isClipActive(layer: MotionLayer, currentTimeMs: Long): Boolean {
        return layer.isVisible && currentTimeMs >= layer.startTimeMs && currentTimeMs <= layer.endTimeMs
    }
}
