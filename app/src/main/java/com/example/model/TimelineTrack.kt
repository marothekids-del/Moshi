package com.example.model

data class TimelineTrack(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val type: LayerType,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val clips: List<MotionLayer> = emptyList()
)
