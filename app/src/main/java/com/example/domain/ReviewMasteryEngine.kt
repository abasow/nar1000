package com.example.domain

import com.example.data.content.ExerciseItem
import com.example.data.content.ExerciseType
import com.example.data.local.MistakeEntity
import com.example.i18n.UiLanguage

/**
 * Interactive review mastery stages that every missed word must pass before graduating
 * from the Review ("Təkrarla") queue.
 */
enum class ReviewStage(val key: String) {
    VOCAB_MEANING("VOCAB_MEANING"), // Target word -> translation (Multiple choice)
    FIND_WORD("FIND_WORD"),         // Translation -> target word (Multiple choice)
    LISTENING("LISTENING"),         // Hear audio -> select meaning
    SPELLING("SPELLING"),           // Masked word spelling / sentence order
    DICTATION("DICTATION");         // Hear audio -> type target word/phrase

    fun label(ui: UiLanguage): String = when (this) {
        VOCAB_MEANING -> when (ui) {
            UiLanguage.AZ -> "Lüğət"
            UiLanguage.EN -> "Vocabulary"
            UiLanguage.RU -> "Словарь"
            UiLanguage.DE -> "Wortschatz"
            UiLanguage.TR -> "Sözlük"
            UiLanguage.FR -> "Vocabulaire"
            UiLanguage.ES -> "Vocabulario"
            UiLanguage.IT -> "Vocabolario"
        }
        FIND_WORD -> when (ui) {
            UiLanguage.AZ -> "Sözü tap"
            UiLanguage.EN -> "Find word"
            UiLanguage.RU -> "Найди слово"
            UiLanguage.DE -> "Wort finden"
            UiLanguage.TR -> "Kelimeyi bul"
            UiLanguage.FR -> "Trouver le mot"
            UiLanguage.ES -> "Encuentra"
            UiLanguage.IT -> "Trova la parola"
        }
        LISTENING -> when (ui) {
            UiLanguage.AZ -> "Dinlə və seç"
            UiLanguage.EN -> "Listen & pick"
            UiLanguage.RU -> "Слушай и выбери"
            UiLanguage.DE -> "Hören & wählen"
            UiLanguage.TR -> "Dinle ve seç"
            UiLanguage.FR -> "Écouter & choisir"
            UiLanguage.ES -> "Escucha y elige"
            UiLanguage.IT -> "Ascolta e scegli"
        }
        SPELLING -> when (ui) {
            UiLanguage.AZ -> "Yazılış"
            UiLanguage.EN -> "Spelling"
            UiLanguage.RU -> "Правописание"
            UiLanguage.DE -> "Schreibweise"
            UiLanguage.TR -> "Yazılış"
            UiLanguage.FR -> "Orthographe"
            UiLanguage.ES -> "Ortografía"
            UiLanguage.IT -> "Ortografia"
        }
        DICTATION -> when (ui) {
            UiLanguage.AZ -> "Dikte"
            UiLanguage.EN -> "Dictation"
            UiLanguage.RU -> "Диктант"
            UiLanguage.DE -> "Diktat"
            UiLanguage.TR -> "Dikte"
            UiLanguage.FR -> "Dictée"
            UiLanguage.ES -> "Dictado"
            UiLanguage.IT -> "Dettato"
        }
    }

    companion object {
        val FULL_WORD_STAGES: List<ReviewStage> = listOf(
            VOCAB_MEANING,
            FIND_WORD,
            LISTENING,
            SPELLING,
            DICTATION
        )

        val TEXT_ONLY_STAGES: List<ReviewStage> = listOf(
            VOCAB_MEANING,
            FIND_WORD,
            SPELLING
        )

        fun fromKey(raw: String): ReviewStage? =
            entries.firstOrNull { it.key.equals(raw.trim(), ignoreCase = true) }

        fun fromExerciseType(type: ExerciseType): ReviewStage = when (type) {
            ExerciseType.LISTENING_SELECT -> LISTENING
            ExerciseType.DICTATION -> DICTATION
            ExerciseType.SPELLING_INPUT,
            ExerciseType.SENTENCE_ORDER,
            ExerciseType.TRANSLATION_BUILD,
            ExerciseType.SHORT_WRITING -> SPELLING
            ExerciseType.GRAMMAR_FILL,
            ExerciseType.DIALOGUE_COMPLETION,
            ExerciseType.SITUATION_RESPONSE,
            ExerciseType.CORRECT_MISTAKE -> FIND_WORD
            else -> VOCAB_MEANING
        }
    }
}

/**
 * Multi-stage mastery tracker for the Review ("Təkrarla") queue.
 * A missed item only resolves after every required interactive stage has been answered correctly.
 */
object ReviewMasteryEngine {

    fun parseStageKeys(csv: String): LinkedHashSet<String> {
        val out = LinkedHashSet<String>()
        if (csv.isBlank()) return out
        csv.split(",").forEach { raw ->
            val st = ReviewStage.fromKey(raw)
            if (st != null) out.add(st.key)
        }
        return out
    }

    fun encodeStageKeys(keys: Collection<String>): String =
        keys.mapNotNull { ReviewStage.fromKey(it)?.key }.distinct().joinToString(",")

    fun requiredStages(mistake: MistakeEntity, hasAudio: Boolean = true): List<ReviewStage> {
        val parsed = parseStageKeys(mistake.requiredStagesCsv).mapNotNull { ReviewStage.fromKey(it) }
        if (parsed.isNotEmpty()) return parsed
        return if (hasAudio) ReviewStage.FULL_WORD_STAGES else ReviewStage.TEXT_ONLY_STAGES
    }

    fun masteredStageKeys(mistake: MistakeEntity): Set<String> = parseStageKeys(mistake.masteredStagesCsv)

    fun remainingStages(mistake: MistakeEntity, hasAudio: Boolean = true): List<ReviewStage> {
        val required = requiredStages(mistake, hasAudio)
        val mastered = masteredStageKeys(mistake)
        return required.filter { it.key !in mastered }
    }

    fun totalRemainingStageCount(mistakes: List<MistakeEntity>): Int =
        mistakes.sumOf { remainingStages(it, hasAudio = true).size.coerceAtLeast(1) }

    fun stagePrefixBadge(stage: ReviewStage, stageIndexOneBased: Int, stageTotal: Int, ui: UiLanguage): String =
        "[${stageIndexOneBased}/${stageTotal} • ${stage.label(ui)}]"

    /**
     * Evaluates one attempt against an item's MistakeEntity state.
     * Returns the updated MistakeEntity to persist (or null if no mistake record exists and the answer was correct).
     */
    fun applyAttempt(
        existing: MistakeEntity?,
        language: String,
        item: ExerciseItem,
        isCorrect: Boolean,
        userAnswer: String,
        promptText: String,
        explanationText: String
    ): MistakeEntity? {
        val mistakeId = "${language}_${item.itemId}"
        val hasAudio = item.audioText.isNotBlank()
        val defaultRequired = if (hasAudio) ReviewStage.FULL_WORD_STAGES else ReviewStage.TEXT_ONLY_STAGES
        val stageKey = item.reviewStageKey.takeIf { ReviewStage.fromKey(it) != null }
            ?: ReviewStage.fromExerciseType(item.type).key

        if (!isCorrect) {
            return if (existing != null && !existing.resolved && item.reviewStageKey.isNotBlank()) {
                // Missed during a multi-stage review: keep existing progress except clear this failed stage
                val req = requiredStages(existing, hasAudio).map { it.key }
                val mastered = parseStageKeys(existing.masteredStagesCsv).apply { remove(stageKey) }
                existing.copy(
                    questionText = existing.questionText.ifBlank { promptText },
                    userAnswer = userAnswer,
                    explanation = existing.explanation.ifBlank { explanationText },
                    resolved = false,
                    createdAtMs = System.currentTimeMillis(),
                    requiredStagesCsv = encodeStageKeys(req),
                    masteredStagesCsv = encodeStageKeys(mastered)
                )
            } else {
                // Missed in a normal lesson/game (or re-missed an already-resolved word): require all stages again
                val answerForRecord = if (item.targetText.isNotBlank() && item.targetText.length <= 48 && !item.targetText.contains("___")) {
                    item.correctAnswer
                } else {
                    item.correctAnswer
                }
                MistakeEntity(
                    id = mistakeId,
                    language = language,
                    itemId = item.itemId,
                    questionText = promptText,
                    userAnswer = userAnswer,
                    correctAnswer = answerForRecord,
                    explanation = explanationText,
                    resolved = false,
                    createdAtMs = System.currentTimeMillis(),
                    requiredStagesCsv = encodeStageKeys(defaultRequired.map { it.key }),
                    masteredStagesCsv = ""
                )
            }
        }

        // Answer is CORRECT
        if (existing == null || existing.resolved) {
            return null
        }

        val req = requiredStages(existing, hasAudio).map { it.key }
        val mastered = parseStageKeys(existing.masteredStagesCsv).apply {
            if (stageKey in req) add(stageKey)
        }
        val allMastered = req.all { it in mastered }
        return existing.copy(
            resolved = allMastered,
            requiredStagesCsv = encodeStageKeys(req),
            masteredStagesCsv = encodeStageKeys(mastered)
        )
    }
}
