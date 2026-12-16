package com.example.data

import android.content.Context
import com.example.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MoshiRepository(private val database: MoshiDatabase) {

    fun getProjectsFlow(): Flow<List<ProjectEntity>> = database.projectDao().getAllProjectsFlow()

    fun getTemplatesFlow(): Flow<List<TemplateEntity>> = database.templateDao().getAllTemplatesFlow()

    fun getAssetsFlow(category: String? = null): Flow<List<AssetEntity>> {
        return if (category == null || category == "All" || category.isBlank()) {
            database.assetDao().getAllAssetsFlow()
        } else {
            database.assetDao().getAssetsByCategoryFlow(category)
        }
    }

    suspend fun getProject(id: String): ProjectEntity? = database.projectDao().getProjectById(id)

    suspend fun saveProject(project: ProjectEntity) {
        database.projectDao().insertOrUpdate(project)
    }

    suspend fun deleteProject(id: String) {
        database.projectDao().deleteById(id)
    }

    suspend fun toggleTemplateFavorite(id: String, isFav: Boolean) {
        database.templateDao().setFavorite(id, isFav)
    }

    suspend fun toggleAssetFavorite(id: String, isFav: Boolean) {
        database.assetDao().setFavorite(id, isFav)
    }

    suspend fun addCustomAsset(asset: AssetEntity) {
        database.assetDao().insert(asset)
    }

    suspend fun createNewProject(
        name: String = "Untitled Motion",
        aspectRatio: String = "16:9",
        durationSeconds: Int = 12
    ): ProjectEntity {
        val width = if (aspectRatio == "9:16") 1080 else if (aspectRatio == "1:1") 1080 else 1920
        val height = if (aspectRatio == "9:16") 1920 else if (aspectRatio == "1:1") 1080 else 1080
        val comp = Composition(
            id = "comp_${System.currentTimeMillis()}",
            name = name,
            width = width,
            height = height,
            aspectRatio = aspectRatio,
            durationMs = durationSeconds * 1000L,
            tracks = listOf(
                TimelineTrack(
                    name = "Title",
                    type = LayerType.TEXT,
                    clips = listOf(
                        MotionLayer(
                            name = name.uppercase(),
                            type = LayerType.TEXT,
                            startTimeMs = 500L,
                            durationMs = (durationSeconds * 1000L) - 1000L,
                            textData = TextData(
                                text = name.uppercase(),
                                fontSize = 64f,
                                isBold = true
                            ),
                            initialTransform = Transform(positionX = width / 2f, positionY = height / 2f)
                        )
                    )
                ),
                TimelineTrack(
                    name = "Shape 1",
                    type = LayerType.SHAPE,
                    clips = listOf(
                        MotionLayer(
                            name = "Gradient Bar",
                            type = LayerType.SHAPE,
                            startTimeMs = 0L,
                            durationMs = durationSeconds * 1000L,
                            shapeData = ShapeData(
                                shapeType = ShapeType.GRADIENT_BAR,
                                fillColorHex = 0xFF7C5CFF,
                                gradientEndColorHex = 0xFF22D3EE,
                                width = 400f,
                                height = 12f
                            ),
                            initialTransform = Transform(positionX = width / 2f, positionY = (height / 2f) + 60f)
                        )
                    )
                )
            )
        )
        val entity = ProjectEntity(
            id = "proj_${System.currentTimeMillis()}",
            name = name,
            durationSeconds = durationSeconds,
            aspectRatio = aspectRatio,
            progressPercent = 0,
            lastEditedTimestamp = System.currentTimeMillis(),
            createdAtTimestamp = System.currentTimeMillis(),
            compositionJson = MoshiJsonHelper.toJson(comp),
            primaryColorHex = 0xFF7C5CFF,
            secondaryColorHex = 0xFF22D3EE
        )
        database.projectDao().insertOrUpdate(entity)
        return entity
    }

    suspend fun createProjectFromTemplate(template: TemplateEntity): ProjectEntity {
        val comp = MoshiJsonHelper.fromJson(template.compositionJson)
            ?: PresetTemplates.nileDeltaComposition
        val newComp = comp.copy(
            id = "comp_${System.currentTimeMillis()}",
            name = "${template.title} Copy"
        )
        val projectEntity = ProjectEntity(
            id = "proj_${System.currentTimeMillis()}",
            name = "${template.title} Copy",
            durationSeconds = template.durationSeconds,
            aspectRatio = template.aspectRatio,
            progressPercent = 0,
            lastEditedTimestamp = System.currentTimeMillis(),
            createdAtTimestamp = System.currentTimeMillis(),
            compositionJson = MoshiJsonHelper.toJson(newComp),
            primaryColorHex = template.primaryColorHex,
            secondaryColorHex = template.secondaryColorHex
        )
        database.projectDao().insertOrUpdate(projectEntity)
        return projectEntity
    }

    companion object {
        @Volatile
        private var INSTANCE: MoshiRepository? = null

        fun getInstance(context: Context): MoshiRepository {
            return INSTANCE ?: synchronized(this) {
                val db = MoshiDatabase.getDatabase(context)
                val repo = MoshiRepository(db)
                INSTANCE = repo
                repo
            }
        }
    }
}
