package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MoshiRepository.getInstance(application)

    private val _composition = MutableStateFlow<Composition?>(null)
    val composition: StateFlow<Composition?> = _composition.asStateFlow()

    private val _currentPlayheadMs = MutableStateFlow(0L)
    val currentPlayheadMs: StateFlow<Long> = _currentPlayheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _selectedLayerId = MutableStateFlow<String?>(null)
    val selectedLayerId: StateFlow<String?> = _selectedLayerId.asStateFlow()

    private val _selectedPropertyType = MutableStateFlow(PropertyType.POSITION_Y)
    val selectedPropertyType: StateFlow<PropertyType> = _selectedPropertyType.asStateFlow()

    private val _saveStatusMessage = MutableStateFlow("Saved 2 min ago")
    val saveStatusMessage: StateFlow<String> = _saveStatusMessage.asStateFlow()

    private val undoStack = mutableListOf<Composition>()
    private val redoStack = mutableListOf<Composition>()

    private var playbackJob: Job? = null

    fun loadProject(projectId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val project = repository.getProject(projectId)
            if (project != null) {
                val comp = MoshiJsonHelper.fromJson(project.compositionJson)
                    ?: PresetTemplates.nileDeltaComposition
                _composition.value = comp
                _currentPlayheadMs.value = comp.currentPlayheadMs
                // Select first text layer if available
                val firstText = comp.tracks.flatMap { it.clips }.find { it.type == LayerType.TEXT }
                _selectedLayerId.value = firstText?.id ?: comp.tracks.firstOrNull()?.clips?.firstOrNull()?.id
            } else {
                _composition.value = PresetTemplates.nileDeltaComposition
                _currentPlayheadMs.value = 9800L
                _selectedLayerId.value = "clip_title_delta"
            }
        }
    }

    fun togglePlay() {
        if (_isPlaying.value) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        _isPlaying.value = true
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch(Dispatchers.Default) {
            val frameDelay = 33L // ~30 fps
            while (isActive && _isPlaying.value) {
                val comp = _composition.value ?: break
                val next = _currentPlayheadMs.value + frameDelay
                if (next >= comp.durationMs) {
                    _currentPlayheadMs.value = 0L
                } else {
                    _currentPlayheadMs.value = next
                }
                delay(frameDelay)
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        playbackJob?.cancel()
    }

    fun seekTo(timeMs: Long) {
        val maxDuration = _composition.value?.durationMs ?: 12000L
        _currentPlayheadMs.value = timeMs.coerceIn(0L, maxDuration)
    }

    fun stepFrameForward() {
        pause()
        val next = _currentPlayheadMs.value + 33L
        seekTo(next)
    }

    fun stepFrameBackward() {
        pause()
        val prev = _currentPlayheadMs.value - 33L
        seekTo(prev)
    }

    fun selectLayer(layerId: String?) {
        _selectedLayerId.value = layerId
    }

    fun selectProperty(prop: PropertyType) {
        _selectedPropertyType.value = prop
    }

    fun updateSelectedLayer(updater: (MotionLayer) -> MotionLayer) {
        val currentComp = _composition.value ?: return
        val currentLayerId = _selectedLayerId.value ?: return
        val layer = currentComp.findLayerById(currentLayerId) ?: return

        pushUndo(currentComp)
        val updated = updater(layer)
        val newComp = currentComp.updateLayer(updated)
        _composition.value = newComp
        autoSave(newComp)
    }

    fun addKeyframeToSelectedLayer(prop: PropertyType, value: Float, easing: EasingType = EasingType.EASE_IN) {
        updateSelectedLayer { layer ->
            val time = _currentPlayheadMs.value
            val currentList = layer.keyframes[prop] ?: emptyList()
            val existingIndex = currentList.indexOfFirst { it.timeMs == time }

            val newKf = Keyframe(
                timeMs = time,
                value = value,
                easingType = easing,
                bezier = CubicBezier.fromPreset(easing)
            )

            val newList = if (existingIndex >= 0) {
                currentList.toMutableList().apply { set(existingIndex, newKf) }
            } else {
                (currentList + newKf).sortedBy { it.timeMs }
            }

            val newKeyframes = layer.keyframes.toMutableMap().apply {
                put(prop, newList)
            }
            layer.copy(keyframes = newKeyframes)
        }
    }

    fun updateKeyframe(prop: PropertyType, keyframeId: String, newEasing: EasingType, newBezier: CubicBezier) {
        updateSelectedLayer { layer ->
            val currentList = layer.keyframes[prop] ?: emptyList()
            val newList = currentList.map { kf ->
                if (kf.id == keyframeId) {
                    kf.copy(easingType = newEasing, bezier = newBezier)
                } else {
                    kf
                }
            }
            val newKeyframes = layer.keyframes.toMutableMap().apply {
                put(prop, newList)
            }
            layer.copy(keyframes = newKeyframes)
        }
    }

    fun deleteKeyframe(prop: PropertyType, keyframeId: String) {
        updateSelectedLayer { layer ->
            val currentList = layer.keyframes[prop] ?: emptyList()
            val newList = currentList.filter { it.id != keyframeId }
            val newKeyframes = layer.keyframes.toMutableMap().apply {
                put(prop, newList)
            }
            layer.copy(keyframes = newKeyframes)
        }
    }

    fun addClipToTimeline(name: String, type: LayerType) {
        val comp = _composition.value ?: return
        pushUndo(comp)

        val newLayer = MotionLayer(
            name = name,
            type = type,
            startTimeMs = _currentPlayheadMs.value,
            durationMs = 4000L,
            initialTransform = Transform(positionX = comp.width / 2f, positionY = comp.height / 2f),
            textData = if (type == LayerType.TEXT) TextData(text = name, fontSize = 54f, isBold = true) else null,
            shapeData = if (type == LayerType.SHAPE) ShapeData(shapeType = ShapeType.ROUNDED_RECT) else null
        )

        val newComp = comp.addTrackWithLayer(name, newLayer)
        _composition.value = newComp
        _selectedLayerId.value = newLayer.id
        autoSave(newComp)
    }

    fun deleteSelectedLayer() {
        val comp = _composition.value ?: return
        val layerId = _selectedLayerId.value ?: return
        pushUndo(comp)
        val newComp = comp.deleteLayer(layerId)
        _composition.value = newComp
        _selectedLayerId.value = null
        autoSave(newComp)
    }

    private fun pushUndo(comp: Composition) {
        undoStack.add(comp)
        redoStack.clear()
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val current = _composition.value ?: return
            redoStack.add(current)
            val prev = undoStack.removeAt(undoStack.lastIndex)
            _composition.value = prev
            autoSave(prev)
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val current = _composition.value ?: return
            undoStack.add(current)
            val next = redoStack.removeAt(redoStack.lastIndex)
            _composition.value = next
            autoSave(next)
        }
    }

    private fun autoSave(comp: Composition) {
        viewModelScope.launch(Dispatchers.IO) {
            val json = MoshiJsonHelper.toJson(comp)
            val entity = ProjectEntity(
                id = comp.id,
                name = comp.name,
                durationSeconds = (comp.durationMs / 1000).toInt(),
                aspectRatio = comp.aspectRatio,
                progressPercent = ((comp.currentPlayheadMs.toFloat() / comp.durationMs) * 100).toInt().coerceIn(0, 100),
                lastEditedTimestamp = System.currentTimeMillis(),
                compositionJson = json
            )
            repository.saveProject(entity)
            _saveStatusMessage.value = "Saved just now"
        }
    }

    fun manualSave() {
        val comp = _composition.value ?: return
        autoSave(comp)
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
    }
}
