package com.example.model

/**
 * Cubic Bezier easing curve representation.
 * Supports standard CSS-compatible cubic-bezier(x1, y1, x2, y2).
 */
data class CubicBezier(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float
) {
    companion object {
        val Linear = CubicBezier(0.0f, 0.0f, 1.0f, 1.0f)
        val EaseIn = CubicBezier(0.42f, 0.0f, 1.0f, 1.0f)
        val EaseOut = CubicBezier(0.0f, 0.0f, 0.58f, 1.0f)
        val EaseInOut = CubicBezier(0.42f, 0.0f, 0.58f, 1.0f)
        val Overshoot = CubicBezier(0.34f, 1.56f, 0.64f, 1.0f)
        val Bounce = CubicBezier(0.175f, 0.885f, 0.32f, 1.275f)

        fun fromPreset(type: EasingType): CubicBezier = when (type) {
            EasingType.LINEAR -> Linear
            EasingType.EASE_IN -> EaseIn
            EasingType.EASE_OUT -> EaseOut
            EasingType.EASE_IN_OUT -> EaseInOut
            EasingType.OVERSHOOT -> Overshoot
            EasingType.BOUNCE -> Bounce
            EasingType.CUBIC_BEZIER -> EaseIn
        }
    }

    /**
     * Evaluates easing value for progress t in [0..1]
     */
    fun evaluate(progress: Float): Float {
        if (this == Linear) return progress
        val clampedT = progress.coerceIn(0f, 1f)

        // Newton-Raphson approximation for parameter t given x(t) = clampedT
        var currentT = clampedT
        for (i in 0 until 6) {
            val currentX = sampleCurveX(currentT) - clampedT
            if (kotlin.math.abs(currentX) < 1e-4f) break
            val dX = sampleCurveDerivativeX(currentT)
            if (kotlin.math.abs(dX) < 1e-5f) break
            currentT -= currentX / dX
        }
        currentT = currentT.coerceIn(0f, 1f)
        return sampleCurveY(currentT)
    }

    private fun sampleCurveX(t: Float): Float {
        // ((1-3x2+3x1)*t + (3x2-6x1))*t + 3x1)*t
        return ((1f - 3f * x2 + 3f * x1) * t + (3f * x2 - 6f * x1)) * t * t + 3f * x1 * t
    }

    private fun sampleCurveY(t: Float): Float {
        return ((1f - 3f * y2 + 3f * y1) * t + (3f * y2 - 6f * y1)) * t * t + 3f * y1 * t
    }

    private fun sampleCurveDerivativeX(t: Float): Float {
        return (3f * (1f - 3f * x2 + 3f * x1) * t + 2f * (3f * x2 - 6f * x1)) * t + 3f * x1
    }

    fun toDisplayString(): String {
        return "cubic-bezier(${formatFloat(x1)}, ${formatFloat(y1)}, ${formatFloat(x2)}, ${formatFloat(y2)})"
    }

    private fun formatFloat(v: Float): String {
        return if (v == v.toInt().toFloat()) "${v.toInt()}" else String.format(java.util.Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')
    }
}
