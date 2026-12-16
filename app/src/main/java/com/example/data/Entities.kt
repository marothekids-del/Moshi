package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val durationSeconds: Int,
    val aspectRatio: String = "16:9",
    val progressPercent: Int = 0,
    val lastEditedTimestamp: Long = System.currentTimeMillis(),
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val compositionJson: String,
    val primaryColorHex: Long = 0xFF7C5CFF,
    val secondaryColorHex: Long = 0xFF22D3EE
)

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val durationSeconds: Int,
    val aspectRatio: String = "16:9",
    val isFavorite: Boolean = false,
    val primaryColorHex: Long = 0xFF7C5CFF,
    val secondaryColorHex: Long = 0xFF22D3EE,
    val compositionJson: String
)

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val shapeType: String? = null,
    val isFavorite: Boolean = false,
    val previewPrimaryColorHex: Long = 0xFF7C5CFF,
    val previewSecondaryColorHex: Long = 0xFF22D3EE,
    val customUri: String? = null
)

@Entity(tableName = "export_history")
data class ExportHistoryEntity(
    @PrimaryKey val id: String,
    val projectName: String,
    val filePath: String,
    val fileSizeFormatted: String,
    val resolution: String,
    val fps: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val format: String = "MP4"
)
