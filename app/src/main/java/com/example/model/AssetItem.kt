package com.example.model

enum class AssetCategory(val displayName: String) {
    SHAPES("Shapes"),
    GRAPHICS("Graphics"),
    AUDIO("SFX & Audio"),
    EFFECTS("Overlays & FX"),
    LOWER_THIRDS("Lower Thirds"),
    STICKERS("Stickers")
}

data class AssetItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val category: AssetCategory,
    val shapeType: ShapeType? = null,
    val isFavorite: Boolean = false,
    val previewPrimaryColorHex: Long = 0xFF7C5CFF,
    val previewSecondaryColorHex: Long = 0xFF22D3EE,
    val description: String = ""
)
