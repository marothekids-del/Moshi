package com.example.model

data class Composition(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "Untitled Composition",
    val width: Int = 1920,
    val height: Int = 1080,
    val aspectRatio: String = "16:9",
    val fps: Int = 30,
    val durationMs: Long = 12000L,
    val currentPlayheadMs: Long = 9800L,
    val tracks: List<TimelineTrack> = emptyList(),
    val backgroundColorHex: Long = 0xFF0D0B14,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalSeconds: Float get() = durationMs / 1000f

    fun findLayerById(layerId: String): MotionLayer? {
        for (track in tracks) {
            val clip = track.clips.find { it.id == layerId }
            if (clip != null) return clip
        }
        return null
    }

    fun findTrackForLayer(layerId: String): TimelineTrack? {
        return tracks.find { track -> track.clips.any { it.id == layerId } }
    }

    fun updateLayer(updatedLayer: MotionLayer): Composition {
        val newTracks = tracks.map { track ->
            if (track.clips.any { it.id == updatedLayer.id }) {
                track.copy(clips = track.clips.map { if (it.id == updatedLayer.id) updatedLayer else it })
            } else {
                track
            }
        }
        return copy(tracks = newTracks, updatedAt = System.currentTimeMillis())
    }

    fun addTrackWithLayer(trackName: String, layer: MotionLayer): Composition {
        val newTrack = TimelineTrack(
            name = trackName,
            type = layer.type,
            clips = listOf(layer)
        )
        return copy(tracks = tracks + newTrack, updatedAt = System.currentTimeMillis())
    }

    fun deleteLayer(layerId: String): Composition {
        val newTracks = tracks.mapNotNull { track ->
            val remaining = track.clips.filter { it.id != layerId }
            if (remaining.isEmpty()) null else track.copy(clips = remaining)
        }
        return copy(tracks = newTracks, updatedAt = System.currentTimeMillis())
    }
}
