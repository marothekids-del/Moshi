package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.example.export.ExportState
import com.example.export.VideoExportManager
import com.example.model.Composition
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ExportDialog(
    composition: Composition,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val exportManager = remember { VideoExportManager(context) }
    val exportState by exportManager.exportState.collectAsState()

    var selectedResolution by remember { mutableStateOf("1080p") }
    var selectedFps by remember { mutableIntStateOf(30) }
    var selectedFormat by remember { mutableStateOf("MP4") }

    val resolutions = listOf("720p", "1080p", "4K")
    val fpsOptions = listOf(24, 30, 60)
    val formatOptions = listOf("MP4", "GIF")

    Dialog(onDismissRequest = {
        if (exportState !is ExportState.Progress) onDismiss()
    }) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MoshiSurface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("export_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Export Composition",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            if (exportState is ExportState.Progress) {
                                exportManager.cancelExport()
                            }
                            onDismiss()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MoshiTextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (val state = exportState) {
                    is ExportState.Idle -> {
                        // Configuration Controls
                        Text("Export Resolution", color = MoshiTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (res in resolutions) {
                                val isSelected = selectedResolution == res
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) MoshiPrimary else MoshiSurfaceElevated)
                                        .clickable { selectedResolution = res }
                                        .padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = res,
                                        color = if (isSelected) Color.White else MoshiTextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Framerate", color = MoshiTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (fps in fpsOptions) {
                                val isSelected = selectedFps == fps
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) MoshiPrimary else MoshiSurfaceElevated)
                                        .clickable { selectedFps = fps }
                                        .padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "${fps} fps",
                                        color = if (isSelected) Color.White else MoshiTextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Format", color = MoshiTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (fmt in formatOptions) {
                                val isSelected = selectedFormat == fmt
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) MoshiPrimary else MoshiSurfaceElevated)
                                        .clickable { selectedFormat = fmt }
                                        .padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = fmt,
                                        color = if (isSelected) Color.White else MoshiTextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                val width = when (selectedResolution) {
                                    "720p" -> 1280
                                    "4K" -> 3840
                                    else -> 1920
                                }
                                val height = when (selectedResolution) {
                                    "720p" -> 720
                                    "4K" -> 2160
                                    else -> 1080
                                }
                                coroutineScope.launch {
                                    exportManager.exportComposition(
                                        composition = composition,
                                        targetWidth = width,
                                        targetHeight = height,
                                        fps = selectedFps,
                                        format = selectedFormat
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MoshiPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("start_export_button")
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Export", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    is ExportState.Progress -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { state.percent },
                                color = MoshiPrimary,
                                trackColor = MoshiSurfaceLight,
                                strokeWidth = 6.dp,
                                modifier = Modifier.size(72.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Rendering frame ${state.frame}/${state.totalFrames} (${(state.percent * 100).toInt()}%)",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Elapsed: ${String.format("%.1fs", state.currentSeconds)}",
                                color = MoshiTextMuted,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            OutlinedButton(
                                onClick = { exportManager.cancelExport() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancel Export")
                            }
                        }
                    }

                    is ExportState.Success -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success",
                                tint = MoshiAccentGreen,
                                modifier = Modifier.size(56.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Export Completed!",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "${state.resolution} · ${state.fps} fps · ${state.sizeFormatted}",
                                color = MoshiTextSecondary,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        shareVideoFile(context, state.file)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MoshiPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share", color = Color.White)
                                }

                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Done", color = Color.White)
                                }
                            }
                        }
                    }

                    is ExportState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Export Failed",
                                color = Color(0xFFEF4444),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.message,
                                color = MoshiTextMuted,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = MoshiSurfaceLight)
                            ) {
                                Text("Close", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shareVideoFile(context: Context, file: java.io.File) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (file.name.endsWith(".gif", ignoreCase = true)) "image/gif" else "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share MOSHI Motion Video"))
    } catch (e: Exception) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/*"
            putExtra(Intent.EXTRA_TEXT, "Exported motion graphics video: ${file.name}")
        }
        context.startActivity(Intent.createChooser(intent, "Share MOSHI Motion Video"))
    }
}
