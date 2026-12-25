package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vocab_entries",
    indices = [
        Index(value = ["language", "cefrLevel"]),
        Index(value = ["language", "moduleId"]),
        Index(value = ["language", "word"])
    ]
)
data class VocabEntity(
    @PrimaryKey val id: String,
    val language: String,
    val moduleId: String,
    val word: String,
    val cefrLevel: String,
    val topic: String,
    val partOfSpeech: String,
    val ipa: String,
    val translationAz: String,
    val translationEn: String,
    val translationRu: String,
    val translationDe: String,
    val exampleSentence: String,
    val exampleTranslationAz: String,
    val synonyms: String,
    val antonyms: String,
    val forms: String,
    val usageNote: String
)

@Entity(tableName = "downloaded_modules")
data class DownloadedModuleEntity(
    @PrimaryKey val moduleId: String,
    val language: String,
    val cefrLevel: String,
    val category: String,
    val title: String,
    val assetPath: String,
    val wordCount: Int,
    val compressedBytes: Long,
    val installedBytes: Long,
    val status: String, // NOT_DOWNLOADED, DOWNLOADING, PAUSED, DOWNLOADED
    val progressPercent: Int = 0,
    val processedWords: Int = 0,
    val localVersion: Int = 1,
    val remoteVersion: Int = 1,
    val updatedAtMs: Long = 0L
)

@Entity(tableName = "language_progress")
data class LanguageProgressEntity(
    @PrimaryKey val language: String, // en, ru, de
    val currentLevel: String = "A1",
    val highestUnlockedIndex: Int = 0,
    val placementCompleted: Boolean = false,
    val completedLessonIdsCsv: String = "",
    val passedExamLevelsCsv: String = "",
    val lastExamScore: Int = 0,
    val xp: Int = 0,
    val wordsLearned: Int = 0,
    val updatedAtMs: Long = 0L
)

@Entity(
    tableName = "memory_records",
    indices = [Index(value = ["language", "strength"]), Index(value = ["language", "nextReviewAtMs"])]
)
data class MemoryRecordEntity(
    @PrimaryKey val id: String, // "${language}_${itemId}"
    val language: String,
    val itemId: String,
    val itemType: String, // "word" or "grammar"
    val displayTitle: String,
    val translationAz: String,
    val cefrLevel: String,
    val topic: String,
    val strength: Int, // 0..100
    val correctCount: Int,
    val wrongCount: Int,
    val streak: Int,
    val avgResponseMs: Long,
    val nextReviewAtMs: Long,
    val lastReviewedAtMs: Long,
    val isFavorite: Boolean = false,
    val isDifficult: Boolean = false,
    val exampleSentence: String = ""
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey val id: String,
    val language: String,
    val itemId: String,
    val questionText: String,
    val userAnswer: String,
    val correctAnswer: String,
    val explanation: String,
    val resolved: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    val requiredStagesCsv: String = "",
    val masteredStagesCsv: String = ""
)

@Entity(tableName = "pending_sync_events")
data class PendingSyncEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String, // "profile", "lang_progress", "memory", "mistake"
    val targetId: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "skill_stats",
    indices = [Index(value = ["language"])]
)
data class SkillStatEntity(
    @PrimaryKey val id: String, // "${language}_${skillKey}"
    val language: String, // en, de, ru
    val skillKey: String, // vocabulary, grammar, listening, reading, speaking, writing
    val correctCount: Int = 0,
    val totalCount: Int = 0,
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    val masteryPercent: Int
        get() = if (totalCount <= 0) 0 else ((correctCount * 100f) / totalCount).toInt().coerceIn(0, 100)
}

@Entity(
    tableName = "assessment_results",
    indices = [Index(value = ["language", "cefrLevel"])]
)
data class AssessmentResultEntity(
    @PrimaryKey val id: String, // e.g. "en_a1_cp1" or "en_a1_final"
    val language: String,
    val cefrLevel: String,
    val kind: String, // CHECKPOINT, FINAL_EXAM, CHAPTER_TEST
    val scorePercent: Int,
    val passed: Boolean,
    val weakTopicsCsv: String = "",
    val completedAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "scene_watch_history",
    indices = [Index(value = ["language", "chapterId"])]
)
data class SceneWatchEntity(
    @PrimaryKey val id: String, // "${language}_${sceneId}"
    val sceneId: String,
    val language: String,
    val chapterId: String = "",
    val watchCount: Int = 1,
    val tasksCompleted: Boolean = false,
    val lastWatchedAtMs: Long = System.currentTimeMillis()
)

data class TopicLevelCount(
    val topic: String,
    val cefrLevel: String,
    val wordCount: Int
)

data class CefrWordCount(
    val cefrLevel: String,
    val wordCount: Int
)

