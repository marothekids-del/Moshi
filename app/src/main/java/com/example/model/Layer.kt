package com.example.model

enum class LayerType(val displayName: String) {
    VIDEO("Video"),
    TEXT("Text"),
    SHAPE("Shape"),
    IMAGE("Image"),
    AUDIO("Audio")
}

enum class ShapeType(val displayName: String) {
    RECTANGLE("Rectangle"),
    ROUNDED_RECT("Rounded Rectangle"),
    CIRCLE("Circle"),
    TRIANGLE("Triangle"),
    STAR("Star"),
    ARROW("Arrow"),
    GRADIENT_BAR("Gradient Bar"),
    WAVE_LINE("Wave Line"),
    BURST("Circle Burst")
}

data class Transform(
    val positionX: Float = 0f, // Normalized offset or pixel offset (e.g. 960f center for 1920)
    val positionY: Float = 0f, // 540f center for 1080
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotation: Float = 0f, // in degrees
    val opacity: Float = 1f, // 0.0f - 1.0f
    val anchorX: Float = 0.5f,
    val anchorY: Float = 0.5f
)

data class TextData(
    val text: String,
    val fontSize: Float = 48f,
    val fontColorHex: Long = 0xFFFFFFFF,
    val strokeColorHex: Long = 0x00000000,
    val strokeWidth: Float = 0f,
    val isRtl: Boolean = false,
    val fontFamilyName: String = "Inter",
    val isBold: Boolean = true,
    val subtitleText: String? = null
)

data class ShapeData(
    val shapeType: ShapeType = ShapeType.ROUNDED_RECT,
    val fillColorHex: Long = 0xFF7C5CFF,
    val strokeColorHex: Long = 0x00000000,
    val strokeWidth: Float = 0f,
    val cornerRadius: Float = 12f,
    val gradientEndColorHex: Long? = null,
    val width: Float = 300f,
    val height: Float = 120f
)

data class MediaData(
    val uriOrName: String,
    val label: String,
    val isVideo: Boolean = false,
    val durationMs: Long = 10000L,
    val width: Float = 1920f,
    val height: Float = 1080f
)

data class AudioData(
    val trackName: String,
    val volume: Float = 1.0f,
    val waveformPoints: List<Float> = emptyList() // Normalized amplitude points [0..1]
)

data class MotionLayer(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val type: LayerType,
    val startTimeMs: Long = 0L,
    val durationMs: Long = 4000L,
    val initialTransform: Transform = Transform(),
    val keyframes: Map<PropertyType, List<Keyframe>> = emptyMap(),
    val textData: TextData? = null,
    val shapeData: ShapeData? = null,
    val mediaData: MediaData? = null,
    val audioData: AudioData? = null,
    val isLocked: Boolean = false,
    val isVisible: Boolean = true
) {
    val endTimeMs: Long get() = startTimeMs + durationMs

    fun hasKeyframesFor(prop: PropertyType): Boolean {
        return keyframes[prop]?.isNotEmpty() == true
    }
}
