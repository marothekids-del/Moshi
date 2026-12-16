package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.PresetTemplates
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProjectEntity::class,
        TemplateEntity::class,
        AssetEntity::class,
        ExportHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MoshiDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun templateDao(): TemplateDao
    abstract fun assetDao(): AssetDao
    abstract fun exportHistoryDao(): ExportHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: MoshiDatabase? = null

        fun getDatabase(context: Context): MoshiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MoshiDatabase::class.java,
                    "moshi_studio.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            prepopulate(getDatabase(context))
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun prepopulate(db: MoshiDatabase) {
            val now = System.currentTimeMillis()
            val twoHoursAgo = now - 2 * 3600 * 1000L
            val yesterday = now - 24 * 3600 * 1000L
            val fourDaysAgo = now - 4 * 24 * 3600 * 1000L
            val sixDaysAgo = now - 6 * 24 * 3600 * 1000L
            val eightDaysAgo = now - 8 * 24 * 3600 * 1000L
            val tenDaysAgo = now - 10 * 24 * 3600 * 1000L

            // Initial Projects from Screenshots
            val nileDeltaJson = MoshiJsonHelper.toJson(PresetTemplates.nileDeltaComposition)
            val neonPulseJson = MoshiJsonHelper.toJson(PresetTemplates.neonPulseComposition)

            val initialProjects = listOf(
                ProjectEntity(
                    id = "proj_nile_delta",
                    name = "Nile Delta Doc",
                    durationSeconds = 12,
                    aspectRatio = "16:9",
                    progressPercent = 62,
                    lastEditedTimestamp = twoHoursAgo,
                    createdAtTimestamp = twoHoursAgo - 7200000L,
                    compositionJson = nileDeltaJson,
                    primaryColorHex = 0xFF7C5CFF,
                    secondaryColorHex = 0xFF22D3EE
                ),
                ProjectEntity(
                    id = "proj_coffee_ad",
                    name = "Coffee Ad Cut",
                    durationSeconds = 30,
                    aspectRatio = "16:9",
                    progressPercent = 85,
                    lastEditedTimestamp = yesterday,
                    createdAtTimestamp = yesterday - 86400000L,
                    compositionJson = nileDeltaJson,
                    primaryColorHex = 0xFFFF6B4A,
                    secondaryColorHex = 0xFFFBBF24
                ),
                ProjectEntity(
                    id = "proj_channel_intro",
                    name = "Channel Intro v3",
                    durationSeconds = 8,
                    aspectRatio = "16:9",
                    progressPercent = 100,
                    lastEditedTimestamp = fourDaysAgo,
                    createdAtTimestamp = fourDaysAgo - 86400000L,
                    compositionJson = neonPulseJson,
                    primaryColorHex = 0xFF8B5CF6,
                    secondaryColorHex = 0xFFF59E0B
                ),
                ProjectEntity(
                    id = "proj_ramadan_ad",
                    name = "إعلان رمضان موشي",
                    durationSeconds = 45,
                    aspectRatio = "16:9",
                    progressPercent = 40,
                    lastEditedTimestamp = sixDaysAgo,
                    createdAtTimestamp = sixDaysAgo - 86400000L,
                    compositionJson = nileDeltaJson,
                    primaryColorHex = 0xFF059669,
                    secondaryColorHex = 0xFFEC4899
                ),
                ProjectEntity(
                    id = "proj_desert_doc",
                    name = "Desert Documentary Cut",
                    durationSeconds = 58,
                    aspectRatio = "16:9",
                    progressPercent = 50,
                    lastEditedTimestamp = eightDaysAgo,
                    createdAtTimestamp = eightDaysAgo - 86400000L,
                    compositionJson = nileDeltaJson,
                    primaryColorHex = 0xFFF97316,
                    secondaryColorHex = 0xFF3B82F6
                ),
                ProjectEntity(
                    id = "proj_kinetic_words",
                    name = "Kinetic Words Intro",
                    durationSeconds = 10,
                    aspectRatio = "1:1",
                    progressPercent = 90,
                    lastEditedTimestamp = tenDaysAgo,
                    createdAtTimestamp = tenDaysAgo - 86400000L,
                    compositionJson = neonPulseJson,
                    primaryColorHex = 0xFF10B981,
                    secondaryColorHex = 0xFFFBBF24
                )
            )

            for (project in initialProjects) {
                db.projectDao().insertOrUpdate(project)
            }

            // Initial Templates
            val templates = PresetTemplates.allTemplates.map { tmpl ->
                TemplateEntity(
                    id = tmpl.id,
                    title = tmpl.title,
                    category = tmpl.category,
                    durationSeconds = tmpl.durationSeconds,
                    aspectRatio = tmpl.aspectRatio,
                    isFavorite = tmpl.isFavorite,
                    primaryColorHex = tmpl.primaryColorHex,
                    secondaryColorHex = tmpl.secondaryColorHex,
                    compositionJson = MoshiJsonHelper.toJson(tmpl.sampleComposition)
                )
            }
            db.templateDao().insertAll(templates)

            // Initial Assets
            val assets = PresetTemplates.defaultAssets.map { asset ->
                AssetEntity(
                    id = asset.id,
                    name = asset.name,
                    category = asset.category.displayName,
                    shapeType = asset.shapeType?.name,
                    isFavorite = false,
                    previewPrimaryColorHex = asset.previewPrimaryColorHex,
                    previewSecondaryColorHex = asset.previewSecondaryColorHex
                )
            }
            db.assetDao().insertAll(assets)
        }
    }
}
