package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Calendar
import java.util.Locale

enum class LeagueTier(val code: String, val labelAz: String) {
    BRONZE("bronze", "Bürünc Liqa"),
    SILVER("silver", "Gümüş Liqa"),
    GOLD("gold", "Qızıl Liqa"),
    DIAMOND("diamond", "Almaz Liqa");

    companion object {
        fun forXp(weeklyXp: Int): LeagueTier = when {
            weeklyXp >= 3500 -> DIAMOND
            weeklyXp >= 1500 -> GOLD
            weeklyXp >= 500 -> SILVER
            else -> BRONZE
        }

        fun fromCode(code: String): LeagueTier = entries.firstOrNull { it.code == code } ?: BRONZE
    }
}

object PeriodKeys {
    fun currentWeekKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    fun currentMonthKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        return String.format(Locale.US, "%04d-%02d", year, month)
    }
}

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val email: String? = null,
    val avatarThumbBase64: String? = null,
    val uiLanguage: String = "az",
    val activeLearningLang: String = "en",
    val learningGoal: String = "daily",
    val dailyGoalMinutes: Int = 15,
    val totalXp: Int = 0,
    val weeklyXp: Int = 0,
    val monthlyXp: Int = 0,
    val streak: Int = 0,
    val streakFreezes: Int = 1,
    val lastStudyDate: String = "",
    val badges: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "userId" to userId,
        "displayName" to displayName.take(60).ifBlank { "Learner" },
        "email" to email?.take(160),
        "avatarThumbBase64" to avatarThumbBase64?.takeIf { it.isNotBlank() && it.length <= 120000 },
        "uiLanguage" to uiLanguage,
        "activeLearningLang" to activeLearningLang,
        "learningGoal" to learningGoal.take(80),
        "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(5, 180),
        "totalXp" to totalXp.coerceIn(0, 10_000_000),
        "weeklyXp" to weeklyXp.coerceIn(0, 1_000_000),
        "monthlyXp" to monthlyXp.coerceIn(0, 5_000_000),
        "streak" to streak.coerceIn(0, 10_000),
        "streakFreezes" to streakFreezes.coerceIn(0, 100),
        "lastStudyDate" to lastStudyDate.take(32),
        "badges" to badges.take(100),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class CloudLanguageProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val language: String = "en",
    val currentLevel: String = "A1",
    val highestUnlockedIndex: Int = 0,
    val placementCompleted: Boolean = false,
    val completedLessonIds: List<String> = emptyList(),
    val passedExamLevels: List<String> = emptyList(),
    val lastExamScore: Int = 0,
    val xp: Int = 0,
    val wordsLearned: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "userId" to userId,
        "language" to language,
        "currentLevel" to currentLevel,
        "highestUnlockedIndex" to highestUnlockedIndex.coerceIn(0, 5),
        "placementCompleted" to placementCompleted,
        "completedLessonIds" to completedLessonIds.take(500),
        "passedExamLevels" to passedExamLevels.take(6),
        "lastExamScore" to lastExamScore.coerceIn(0, 100),
        "xp" to xp.coerceIn(0, 10_000_000),
        "wordsLearned" to wordsLearned.coerceIn(0, 200_000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class CloudLeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val avatarThumbBase64: String? = null,
    val activeLanguage: String = "en",
    val weeklyXp: Int = 0,
    val monthlyXp: Int = 0,
    val totalXp: Int = 0,
    val streak: Int = 0,
    val leagueTier: String = "bronze",
    val weekKey: String = PeriodKeys.currentWeekKey(),
    val monthKey: String = PeriodKeys.currentMonthKey(),
    val rewardsClaimed: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "userId" to userId,
        "displayName" to displayName.take(60).ifBlank { "Learner" },
        "avatarThumbBase64" to avatarThumbBase64?.takeIf { it.isNotBlank() && it.length <= 120000 },
        "activeLanguage" to activeLanguage,
        "weeklyXp" to weeklyXp.coerceIn(0, 1_000_000),
        "monthlyXp" to monthlyXp.coerceIn(0, 5_000_000),
        "totalXp" to totalXp.coerceIn(0, 10_000_000),
        "streak" to streak.coerceIn(0, 10_000),
        "leagueTier" to leagueTier,
        "weekKey" to weekKey.take(16),
        "monthKey" to monthKey.take(16),
        "rewardsClaimed" to rewardsClaimed.take(50),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class AdminModuleDoc(
    @DocumentId val id: String = "",
    val moduleId: String = "",
    val language: String = "en",
    val cefrLevel: String = "A1",
    val category: String = "unit",
    val titleAz: String = "",
    val titleEn: String = "",
    val titleRu: String = "",
    val titleDe: String = "",
    val description: String = "",
    val version: Int = 1,
    val deleted: Boolean = false,
    val updatedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminVocabDoc(
    @DocumentId val id: String = "",
    val wordId: String = "",
    val language: String = "en",
    val cefrLevel: String = "A1",
    val topic: String = "general",
    val word: String = "",
    val ipa: String = "",
    val partOfSpeech: String = "noun",
    val translationAz: String = "",
    val translationEn: String = "",
    val translationRu: String = "",
    val translationDe: String = "",
    val exampleSentence: String = "",
    val exampleTranslationAz: String = "",
    val synonyms: String = "",
    val antonyms: String = "",
    val usageNote: String = "",
    val deleted: Boolean = false,
    val updatedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminVideoDoc(
    @DocumentId val id: String = "",
    val videoId: String = "",
    val language: String = "en",
    val cefrLevel: String = "A1",
    val topic: String = "general",
    val title: String = "",
    val youtubeId: String = "",
    val deleted: Boolean = false,
    val updatedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
