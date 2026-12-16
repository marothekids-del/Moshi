package com.example.model

enum class PropertyType(val displayName: String) {
    POSITION_X("Position X"),
    POSITION_Y("Position Y"),
    SCALE("Scale"),
    ROTATION("Rotation"),
    OPACITY("Opacity")
}

enum class EasingType(val displayName: String) {
    LINEAR("Linear"),
    EASE_IN("Ease in"),
    EASE_OUT("Ease out"),
    EASE_IN_OUT("Ease in-out"),
    OVERSHOOT("Overshoot"),
    BOUNCE("Bounce"),
    CUBIC_BEZIER("Cubic bezier")
}

data class Keyframe(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timeMs: Long,
    val value: Float,
    val easingType: EasingType = EasingType.EASE_IN,
    val bezier: CubicBezier = CubicBezier.EaseIn
)
