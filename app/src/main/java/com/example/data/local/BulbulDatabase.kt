package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        VocabEntity::class,
        DownloadedModuleEntity::class,
        LanguageProgressEntity::class,
        MemoryRecordEntity::class,
        MistakeEntity::class,
        PendingSyncEntity::class,
        SkillStatEntity::class,
        AssessmentResultEntity::class,
        SceneWatchEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class BulbulDatabase : RoomDatabase() {
    abstract fun dao(): BulbulDao

    companion object {
        @Volatile
        private var INSTANCE: BulbulDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE memory_records ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE memory_records ADD COLUMN isDifficult INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE memory_records ADD COLUMN exampleSentence TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `skill_stats` (
                        `id` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `skillKey` TEXT NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `totalCount` INTEGER NOT NULL,
                        `updatedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_skill_stats_language` ON `skill_stats` (`language`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `assessment_results` (
                        `id` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `cefrLevel` TEXT NOT NULL,
                        `kind` TEXT NOT NULL,
                        `scorePercent` INTEGER NOT NULL,
                        `passed` INTEGER NOT NULL,
                        `weakTopicsCsv` TEXT NOT NULL,
                        `completedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_assessment_results_language_cefrLevel` ON `assessment_results` (`language`, `cefrLevel`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `scene_watch_history` (
                        `id` TEXT NOT NULL,
                        `sceneId` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `chapterId` TEXT NOT NULL,
                        `watchCount` INTEGER NOT NULL,
                        `tasksCompleted` INTEGER NOT NULL,
                        `lastWatchedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_scene_watch_history_language_chapterId` ON `scene_watch_history` (`language`, `chapterId`)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE mistakes ADD COLUMN requiredStagesCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE mistakes ADD COLUMN masteredStagesCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): BulbulDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BulbulDatabase::class.java,
                    "bulbul_database.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
