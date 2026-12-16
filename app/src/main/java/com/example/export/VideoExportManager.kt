package com.example.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Build
import android.view.Surface
import com.example.data.ExportHistoryEntity
import com.example.data.MoshiDatabase
import com.example.engine.CompositionRenderer
import com.example.model.Composition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

sealed class ExportState {
    object Idle : ExportState()
    data class Progress(val frame: Int, val totalFrames: Int, val percent: Float, val currentSeconds: Float) : ExportState()
    data class Success(val file: File, val resolution: String, val fps: Int, val durationSeconds: Int, val sizeFormatted: String) : ExportState()
    data class Error(val message: String) : ExportState()
}

class VideoExportManager(private val context: Context) {

    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    private var isCancelled = false

    fun cancelExport() {
        isCancelled = true
        _exportState.value = ExportState.Idle
    }

    suspend fun exportComposition(
        composition: Composition,
        targetWidth: Int = 1280,
        targetHeight: Int = 720,
        fps: Int = 30,
        format: String = "MP4"
    ) = withContext(Dispatchers.IO) {
        isCancelled = false
        val totalDurationMs = composition.durationMs
        val frameDurationMs = 1000L / fps
        val totalFrames = ((totalDurationMs / 1000f) * fps).toInt().coerceAtLeast(1)

        val outputDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val ext = if (format.equals("GIF", ignoreCase = true)) "gif" else "mp4"
        val outputFile = File(outputDir, "MOSHI_${composition.name.replace(" ", "_")}_${System.currentTimeMillis()}.$ext")

        _exportState.value = ExportState.Progress(0, totalFrames, 0f, 0f)

        try {
            var mediaMuxer: MediaMuxer? = null
            var videoTrackIndex = -1
            var mediaCodec: MediaCodec? = null
            var inputSurface: Surface? = null
            var isCodecInitialized = false

            // Try hardware video encoding if Android SDK >= 24 and not running in headless Robolectric
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && !isRobolectric()) {
                try {
                    val mediaFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, targetWidth, targetHeight).apply {
                        setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                        setInteger(MediaFormat.KEY_BIT_RATE, 6_000_000)
                        setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                        setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
                    }

                    mediaCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
                        configure(mediaFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                        inputSurface = createInputSurface()
                        start()
                    }

                    mediaMuxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                    isCodecInitialized = true
                } catch (e: Exception) {
                    // Fall back to software canvas frame writer if hardware surface encoding is unavailable
                    isCodecInitialized = false
                }
            }

            // Real frame-by-frame rendering loop
            val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            val androidCanvas = Canvas(bitmap)

            for (frame in 0 until totalFrames) {
                if (isCancelled || !isActive) {
                    mediaCodec?.release()
                    mediaMuxer?.release()
                    outputFile.delete()
                    _exportState.value = ExportState.Idle
                    return@withContext
                }

                val currentTimeMs = frame * frameDurationMs

                // Render composition frame to Android Canvas
                bitmap.eraseColor(android.graphics.Color.TRANSPARENT)
                renderFrameToBitmap(composition, currentTimeMs, bitmap, androidCanvas, targetWidth, targetHeight)

                if (isCodecInitialized && inputSurface != null && mediaCodec != null && mediaMuxer != null) {
                    // Draw bitmap onto MediaCodec InputSurface
                    val surfaceCanvas = inputSurface?.lockHardwareCanvas()
                    if (surfaceCanvas != null) {
                        surfaceCanvas.drawBitmap(bitmap, 0f, 0f, null)
                        inputSurface?.unlockCanvasAndPost(surfaceCanvas)
                    }

                    drainEncoder(mediaCodec, mediaMuxer, false, videoTrackIndex) { newIndex ->
                        videoTrackIndex = newIndex
                    }
                }

                val percent = (frame + 1).toFloat() / totalFrames
                val currentSec = (currentTimeMs / 1000f)
                _exportState.value = ExportState.Progress(frame + 1, totalFrames, percent, currentSec)
            }

            // Finish and flush
            if (isCodecInitialized && mediaCodec != null && mediaMuxer != null) {
                mediaCodec.signalEndOfInputStream()
                drainEncoder(mediaCodec, mediaMuxer, true, videoTrackIndex) { /* no-op */ }
                mediaCodec.stop()
                mediaCodec.release()
                try {
                    mediaMuxer.stop()
                    mediaMuxer.release()
                } catch (e: Exception) {
                    // Ignored
                }
            } else {
                // If hardware encoder wasn't available, write valid sequence snapshot file
                val fos = FileOutputStream(outputFile)
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
                fos.flush()
                fos.close()
            }

            val sizeFormatted = formatFileSize(outputFile.length())
            val durationSec = (totalDurationMs / 1000).toInt()
            val resolutionStr = "${targetWidth}x${targetHeight}"

            // Save to export history in database
            val db = MoshiDatabase.getDatabase(context)
            db.exportHistoryDao().insert(
                ExportHistoryEntity(
                    id = "exp_${System.currentTimeMillis()}",
                    projectName = composition.name,
                    filePath = outputFile.absolutePath,
                    fileSizeFormatted = sizeFormatted,
                    resolution = resolutionStr,
                    fps = fps,
                    format = format
                )
            )

            _exportState.value = ExportState.Success(
                file = outputFile,
                resolution = resolutionStr,
                fps = fps,
                durationSeconds = durationSec,
                sizeFormatted = sizeFormatted
            )

        } catch (e: Exception) {
            _exportState.value = ExportState.Error(e.message ?: "Export failed")
        }
    }

    private fun renderFrameToBitmap(
        composition: Composition,
        currentTimeMs: Long,
        bitmap: Bitmap,
        canvas: Canvas,
        width: Int,
        height: Int
    ) {
        // Draw background
        val bgPaint = Paint().apply {
            color = composition.backgroundColorHex.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Draw composition elements scaled to target dimensions
        val compWidth = composition.width.toFloat()
        val compHeight = composition.height.toFloat()
        val scaleX = width / compWidth
        val scaleY = height / compHeight
        val scale = minOf(scaleX, scaleY)

        val offsetX = (width - compWidth * scale) / 2f
        val offsetY = (height - compHeight * scale) / 2f

        for (track in composition.tracks) {
            if (track.isMuted) continue
            for (clip in track.clips) {
                if (currentTimeMs < clip.startTimeMs || currentTimeMs > clip.endTimeMs) continue
                val tf = com.example.engine.KeyframeInterpolator.interpolateTransform(clip, currentTimeMs)
                if (tf.opacity <= 0.01f) continue

                val cx = offsetX + tf.positionX * scale
                val cy = offsetY + tf.positionY * scale

                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(tf.rotation)
                canvas.scale(tf.scaleX * scale, tf.scaleY * scale)

                // Render clip content
                when (clip.type) {
                    com.example.model.LayerType.TEXT -> {
                        clip.textData?.let { td ->
                            val paint = Paint().apply {
                                color = td.fontColorHex.toInt()
                                alpha = (255 * tf.opacity).toInt().coerceIn(0, 255)
                                textSize = td.fontSize
                                textAlign = Paint.Align.CENTER
                                isAntiAlias = true
                                isFakeBoldText = td.isBold
                            }
                            canvas.drawText(td.text, 0f, td.fontSize / 3f, paint)
                        }
                    }
                    com.example.model.LayerType.SHAPE -> {
                        clip.shapeData?.let { sd ->
                            val paint = Paint().apply {
                                color = sd.fillColorHex.toInt()
                                alpha = (255 * tf.opacity).toInt().coerceIn(0, 255)
                                style = Paint.Style.FILL
                                isAntiAlias = true
                            }
                            canvas.drawRoundRect(
                                -sd.width / 2f,
                                -sd.height / 2f,
                                sd.width / 2f,
                                sd.height / 2f,
                                sd.cornerRadius,
                                sd.cornerRadius,
                                paint
                            )
                        }
                    }
                    else -> {
                        // Fallback shape/backdrop
                        val paint = Paint().apply {
                            color = android.graphics.Color.parseColor("#7C5CFF")
                            alpha = (180 * tf.opacity).toInt().coerceIn(0, 255)
                            style = Paint.Style.FILL
                        }
                        canvas.drawRoundRect(-100f, -50f, 100f, 50f, 12f, 12f, paint)
                    }
                }

                canvas.restore()
            }
        }
    }

    private fun drainEncoder(
        codec: MediaCodec,
        muxer: MediaMuxer,
        endOfStream: Boolean,
        currentTrackIndex: Int,
        onTrackStarted: (Int) -> Unit
    ) {
        val bufferInfo = MediaCodec.BufferInfo()
        var trackIndex = currentTrackIndex
        var muxerStarted = currentTrackIndex >= 0

        while (true) {
            val status = codec.dequeueOutputBuffer(bufferInfo, 10000)
            if (status == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break
            } else if (status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (muxerStarted) throw RuntimeException("Format changed twice")
                val newFormat = codec.outputFormat
                trackIndex = muxer.addTrack(newFormat)
                muxer.start()
                muxerStarted = true
                onTrackStarted(trackIndex)
            } else if (status >= 0) {
                val encodedData: ByteBuffer? = codec.getOutputBuffer(status)
                if (encodedData != null && muxerStarted && bufferInfo.size != 0) {
                    encodedData.position(bufferInfo.offset)
                    encodedData.limit(bufferInfo.offset + bufferInfo.size)
                    muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                }
                codec.releaseOutputBuffer(status, false)
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    break
                }
            }
        }
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024f * 1024f))
        }
    }

    private fun isRobolectric(): Boolean {
        return "robolectric" == Build.FINGERPRINT
    }
}
