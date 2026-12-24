package com.example.domain

import com.example.data.local.MemoryRecordEntity
import com.example.i18n.UiLanguage
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class MemoryBand(val minScore: Int, val maxScore: Int) {
    VERY_WEAK(0, 19),
    WEAK(20, 39),
    DEVELOPING(40, 59),
    GOOD(60, 79),
    STRONG(80, 94),
    MASTERED(95, 100);

    fun label(ui: UiLanguage): String = when (this) {
        VERY_WEAK -> when (ui) {
            UiLanguage.AZ -> "Çox zəif"
            UiLanguage.EN -> "Very Weak"
            UiLanguage.RU -> "Очень слабо"
            UiLanguage.DE -> "Sehr schwach"
            UiLanguage.TR -> "Çok zayıf"
            UiLanguage.FR -> "Très faible"
            UiLanguage.ES -> "Muy débil"
            UiLanguage.IT -> "Molto debole"
        }
        WEAK -> when (ui) {
            UiLanguage.AZ -> "Zəif"
            UiLanguage.EN -> "Weak"
            UiLanguage.RU -> "Слабо"
            UiLanguage.DE -> "Schwach"
            UiLanguage.TR -> "Zayıf"
            UiLanguage.FR -> "Faible"
            UiLanguage.ES -> "Débil"
            UiLanguage.IT -> "Debole"
        }
        DEVELOPING -> when (ui) {
            UiLanguage.AZ -> "İnkişaf edən"
            UiLanguage.EN -> "Developing"
            UiLanguage.RU -> "Развивается"
            UiLanguage.DE -> "Im Aufbau"
            UiLanguage.TR -> "Gelişiyor"
            UiLanguage.FR -> "En progrès"
            UiLanguage.ES -> "En progreso"
            UiLanguage.IT -> "In sviluppo"
        }
        GOOD -> when (ui) {
            UiLanguage.AZ -> "Yaxşı"
            UiLanguage.EN -> "Good"
            UiLanguage.RU -> "Хорошо"
            UiLanguage.DE -> "Gut"
            UiLanguage.TR -> "İyi"
            UiLanguage.FR -> "Bien"
            UiLanguage.ES -> "Bien"
            UiLanguage.IT -> "Bene"
        }
        STRONG -> when (ui) {
            UiLanguage.AZ -> "Güclü"
            UiLanguage.EN -> "Strong"
            UiLanguage.RU -> "Сильно"
            UiLanguage.DE -> "Stark"
            UiLanguage.TR -> "Güçlü"
            UiLanguage.FR -> "Fort"
            UiLanguage.ES -> "Fuerte"
            UiLanguage.IT -> "Forte"
        }
        MASTERED -> when (ui) {
            UiLanguage.AZ -> "Mənimsənilmiş"
            UiLanguage.EN -> "Mastered"
            UiLanguage.RU -> "Освоено"
            UiLanguage.DE -> "Gemeistert"
            UiLanguage.TR -> "Öğrenildi"
            UiLanguage.FR -> "Maîtrisé"
            UiLanguage.ES -> "Dominado"
            UiLanguage.IT -> "Padroneggiato"
        }
    }

    companion object {
        fun fromStrength(strength: Int): MemoryBand {
            val s = strength.coerceIn(0, 100)
            return entries.firstOrNull { s in it.minScore..it.maxScore } ?: DEVELOPING
        }
    }
}

enum class TaskDifficultyWeight(val factor: Float) {
    MULTIPLE_CHOICE(1.0f),
    AUDIO_RECOGNITION(1.15f),
    CONTEXT_SENTENCE(1.2f),
    BIDIRECTIONAL(1.25f),
    SPEAKING(1.3f),
    SPELLING(1.35f)
}

enum class FlashcardRating {
    AGAIN,
    HARD,
    GOOD,
    EASY
}

data class MemoryAnalytics(
    val totalTracked: Int = 0,
    val dueNow: Int = 0,
    val averageStrength: Int = 0,
    val weakCount: Int = 0,
    val masteredCount: Int = 0,
    val bandCounts: Map<MemoryBand, Int> = emptyMap()
)

object MemoryStrengthEngine {
    private const val DAY_MS = 86_400_000L
    private const val HOUR_MS = 3_600_000L

    /**
     * Multi-factor 0..100 calculation taking into account:
     * - Time decay since last review
     * - Correct vs wrong answer (never drops straight to 0 on a single mistake)
     * - Response speed bonus
     * - Task type cognitive difficulty weight
     * - Consecutive streak bonus
     */
    fun recordAttempt(
        existing: MemoryRecordEntity?,
        language: String,
        itemId: String,
        itemType: String,
        displayTitle: String,
        translationAz: String,
        cefrLevel: String,
        topic: String,
        isCorrect: Boolean,
        responseMs: Long,
        taskWeight: TaskDifficultyWeight,
        nowMs: Long = System.currentTimeMillis()
    ): MemoryRecordEntity {
        val prevDecayed = existing?.let { effectiveStrength(it, nowMs) } ?: 18
        val clampedResponse = responseMs.coerceIn(400L, 30_000L)

        val newStreak = if (isCorrect) (existing?.streak ?: 0) + 1 else 0
        val newCorrect = (existing?.correctCount ?: 0) + if (isCorrect) 1 else 0
        val newWrong = (existing?.wrongCount ?: 0) + if (!isCorrect) 1 else 0
        val totalAttempts = newCorrect + newWrong
        val newAvgMs = if (existing == null || totalAttempts <= 1) {
            clampedResponse
        } else {
            ((existing.avgResponseMs * (totalAttempts - 1)) + clampedResponse) / totalAttempts
        }

        val nextStrength = if (isCorrect) {
            val speedBonus = when {
                clampedResponse <= 2_200L -> 7f
                clampedResponse <= 5_000L -> 4f
                clampedResponse <= 9_000L -> 2f
                else -> 0f
            }
            val streakBonus = min(10f, newStreak * 1.8f)
            val baseGain = (14f * taskWeight.factor) + speedBonus + streakBonus
            val diminishing = if (prevDecayed >= 80) 0.55f else if (prevDecayed >= 60) 0.8f else 1.0f
            (prevDecayed + (baseGain * diminishing)).roundToInt().coerceIn(5, 100)
        } else {
            // Single mistake reduces strength proportionally without wiping all progress
            val penalty = if (prevDecayed > 70) 16 else if (prevDecayed > 40) 13 else 9
            max(4, prevDecayed - penalty)
        }

        val intervalMs = computeNextIntervalMs(nextStrength, isCorrect, newStreak)

        return MemoryRecordEntity(
            id = "${language}_${itemId}",
            language = language,
            itemId = itemId,
            itemType = itemType,
            displayTitle = displayTitle.ifBlank { existing?.displayTitle ?: itemId },
            translationAz = translationAz.ifBlank { existing?.translationAz ?: "" },
            cefrLevel = cefrLevel.ifBlank { existing?.cefrLevel ?: "A1" },
            topic = topic.ifBlank { existing?.topic ?: "general" },
            strength = nextStrength,
            correctCount = newCorrect,
            wrongCount = newWrong,
            streak = newStreak,
            avgResponseMs = newAvgMs,
            nextReviewAtMs = nowMs + intervalMs,
            lastReviewedAtMs = nowMs
        )
    }

    fun applyFlashcardRating(
        record: MemoryRecordEntity,
        rating: FlashcardRating,
        nowMs: Long = System.currentTimeMillis()
    ): MemoryRecordEntity {
        val current = effectiveStrength(record, nowMs)
        val (newStrength, newStreak, nextIntervalMs, correctInc, wrongInc) = when (rating) {
            FlashcardRating.AGAIN -> Tuple5(max(5, current - 18), 0, 10 * 60_000L, 0, 1)
            FlashcardRating.HARD -> Tuple5(min(100, current + 4), max(1, record.streak), 6 * HOUR_MS, 1, 0)
            FlashcardRating.GOOD -> Tuple5(
                min(100, current + 14),
                record.streak + 1,
                computeNextIntervalMs(min(100, current + 14), true, record.streak + 1),
                1,
                0
            )
            FlashcardRating.EASY -> Tuple5(
                min(100, current + 22),
                record.streak + 2,
                computeNextIntervalMs(min(100, current + 22), true, record.streak + 2) * 2L,
                1,
                0
            )
        }
        return record.copy(
            strength = newStrength,
            correctCount = record.correctCount + correctInc,
            wrongCount = record.wrongCount + wrongInc,
            streak = newStreak,
            nextReviewAtMs = nowMs + nextIntervalMs,
            lastReviewedAtMs = nowMs
        )
    }

    /**
     * Gentle forgetting-curve decay over elapsed days without review.
     */
    fun effectiveStrength(record: MemoryRecordEntity, nowMs: Long = System.currentTimeMillis()): Int {
        if (record.lastReviewedAtMs <= 0L) return record.strength
        val daysElapsed = ((nowMs - record.lastReviewedAtMs).coerceAtLeast(0L)).toDouble() / DAY_MS
        if (daysElapsed < 1.0) return record.strength
        val stabilityDays = 4.0 + (record.streak * 3.5) + (record.strength * 0.15)
        val retention = exp(-daysElapsed / stabilityDays)
        return (record.strength * (0.45 + 0.55 * retention)).roundToInt().coerceIn(5, 100)
    }

    private fun computeNextIntervalMs(strength: Int, isCorrect: Boolean, streak: Int): Long {
        if (!isCorrect) return 15 * 60_000L // 15 min quick re-queue
        return when {
            strength >= 95 -> (14L + streak.coerceAtMost(14)) * DAY_MS
            strength >= 80 -> 7L * DAY_MS
            strength >= 60 -> 3L * DAY_MS
            strength >= 40 -> 1L * DAY_MS
            else -> 6 * HOUR_MS
        }
    }

    fun computeAnalytics(records: List<MemoryRecordEntity>, nowMs: Long = System.currentTimeMillis()): MemoryAnalytics {
        if (records.isEmpty()) return MemoryAnalytics()
        val effective = records.map { effectiveStrength(it, nowMs) }
        val bands = MemoryBand.entries.associateWith { 0 }.toMutableMap()
        effective.forEach { score ->
            val band = MemoryBand.fromStrength(score)
            bands[band] = (bands[band] ?: 0) + 1
        }
        return MemoryAnalytics(
            totalTracked = records.size,
            dueNow = records.count { it.nextReviewAtMs <= nowMs },
            averageStrength = effective.average().roundToInt().coerceIn(0, 100),
            weakCount = effective.count { it < 40 },
            masteredCount = effective.count { it >= 95 },
            bandCounts = bands
        )
    }

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
