package com.example.domain

import com.example.data.content.MovieSceneCatalog
import com.example.data.content.MovieSceneItem
import com.example.data.content.SceneSubtitleCue

data class SceneChoiceTask(
    val stepTitleAz: String,
    val promptAz: String,
    val audioLine: String?,
    val displaySentence: String?,
    val options: List<String>,
    val correctOption: String,
    val explanationAz: String
)

data class SceneSentenceBuildTask(
    val stepTitleAz: String,
    val promptAz: String,
    val audioLine: String,
    val translationHintAz: String,
    val orderedTokens: List<String>,
    val shuffledTokens: List<String>,
    val explanationAz: String
)

data class SceneRepeatTask(
    val stepTitleAz: String,
    val promptAz: String,
    val speaker: String,
    val targetLine: String,
    val translationAz: String
)

data class SceneContinueTask(
    val stepTitleAz: String,
    val promptAz: String,
    val characterLine: String,
    val sampleContinuations: List<String>
)

/**
 * Complete 7-Step Automatic Post-Scene Task Bundle (EWA Model):
 * 1. Hear & select spoken expression
 * 2. Fill missing word in scene cue
 * 3. Select correct Azerbaijani translation
 * 4. Build heard sentence from tiles
 * 5. Scene dialogue comprehension question
 * 6. Repeat character's line into real microphone + Gemini AI evaluation
 * 7. Give your own reply to continue the dialogue + Gemini AI in-character reply
 */
data class SceneTaskBundle(
    val scene: MovieSceneItem,
    val step1ListenExpression: SceneChoiceTask,
    val step2FillBlank: SceneChoiceTask,
    val step3Translation: SceneChoiceTask,
    val step4BuildSentence: SceneSentenceBuildTask,
    val step5Comprehension: SceneChoiceTask,
    val step6RepeatLine: SceneRepeatTask,
    val step7ContinueDialogue: SceneContinueTask
)

object EwaSceneExerciseBuilder {

    fun buildForScene(scene: MovieSceneItem): SceneTaskBundle {
        val allSameLang = MovieSceneCatalog.scenesForLanguage(scene.language)
        val otherScenes = allSameLang.filter { it.id != scene.id }

        val cues = scene.cues
        val cue0 = cues.first()
        val cue1 = cues.getOrNull(1) ?: cue0
        val cue2 = cues.getOrNull(2) ?: cue1
        val cueLast = cues.last()

        // Step 1: Hear a real spoken expression from the scene & pick which expression was spoken
        val spokenTargetExpr = pickSpokenExpression(scene, cue0)
        val exprDistractors = otherScenes
            .flatMap { it.targetExpressions }
            .filter { !it.equals(spokenTargetExpr, ignoreCase = true) }
            .distinct()
            .take(3)
            .ifEmpty { listOf("...", "---", "***") }
        val step1Options = deterministicShuffle(
            (listOf(spokenTargetExpr) + exprDistractors).distinct().take(4),
            scene.id.hashCode() + 11
        )
        val step1 = SceneChoiceTask(
            stepTitleAz = "1/7 • Eşidilən ifadəni seç",
            promptAz = "Səhnədən olan cümləni dinləyin və daxilində işlənən əsas ifadəni seçin:",
            audioLine = cue0.text,
            displaySentence = null,
            options = step1Options,
            correctOption = spokenTargetExpr,
            explanationAz = "Səhnədə eşidilən cümlə: «${cue0.text}» (${cue0.translationAz})"
        )

        // Step 2: Fill missing word in a real cue from the scene
        val (blankedSentence, missingWord) = buildBlankedCue(cue1)
        val wordDistractors = collectWordDistractors(missingWord, scene, otherScenes)
        val step2Options = deterministicShuffle(
            (listOf(missingWord) + wordDistractors).distinct().take(4),
            scene.id.hashCode() + 23
        )
        val step2 = SceneChoiceTask(
            stepTitleAz = "2/7 • Buraxılmış sözü tamamla",
            promptAz = "Səhnə dialoqundakı boşluğa uyğun sözü seçin:",
            audioLine = cue1.text,
            displaySentence = blankedSentence,
            options = step2Options,
            correctOption = missingWord,
            explanationAz = "Düzgün cümlə: «${cue1.text}» — ${cue1.translationAz}"
        )

        // Step 3: Pick correct Azerbaijani translation of a scene cue
        val trDistractors = otherScenes
            .flatMap { it.cues }
            .map { it.translationAz }
            .filter { !it.equals(cue2.translationAz, ignoreCase = true) && it.isNotBlank() }
            .distinct()
            .take(3)
        val step3Options = deterministicShuffle(
            (listOf(cue2.translationAz) + trDistractors).distinct().take(4),
            scene.id.hashCode() + 37
        )
        val step3 = SceneChoiceTask(
            stepTitleAz = "3/7 • Düzgün tərcüməni tap",
            promptAz = "Səhnədəki bu cümlənin Azərbaycan dilinə düzgün tərcüməsi hansıdır?",
            audioLine = cue2.text,
            displaySentence = cue2.text,
            options = step3Options,
            correctOption = cue2.translationAz,
            explanationAz = "Kontekst: ${scene.situationNoteAz}"
        )

        // Step 4: Build heard sentence from word tiles (pick shortest clear cue <= 9 words or first clause)
        val buildCue = cues.minByOrNull { splitBuildTokens(it.text).size } ?: cue0
        val cleanBuildSentence = selectBuildableClause(buildCue.text)
        val orderedTokens = splitBuildTokens(cleanBuildSentence)
        val shuffledTokens = ensureDifferentOrder(
            orderedTokens,
            scene.id.hashCode() + 53
        )
        val step4 = SceneSentenceBuildTask(
            stepTitleAz = "4/7 • Eşitdiyin cümləni qur",
            promptAz = "Səsi dinləyin və sözləri düzgün ardıcıllıqla düzərək cümləni qurun:",
            audioLine = cleanBuildSentence,
            translationHintAz = buildCue.translationAz,
            orderedTokens = orderedTokens,
            shuffledTokens = shuffledTokens,
            explanationAz = "Tam cümlə: «$cleanBuildSentence»"
        )

        // Step 5: Scene dialogue comprehension question
        val step5 = SceneChoiceTask(
            stepTitleAz = "5/7 • Dialoqu anlama sualı",
            promptAz = scene.comprehensionQuestionAz,
            audioLine = null,
            displaySentence = "${scene.sourceTitle} • ${scene.titleAz}",
            options = scene.comprehensionOptions,
            correctOption = scene.comprehensionCorrect,
            explanationAz = scene.situationNoteAz
        )

        // Step 6: Repeat character's spoken line into real microphone + AI evaluation
        val repeatCue = cues.firstOrNull { it.text.length in 14..75 } ?: cueLast
        val step6 = SceneRepeatTask(
            stepTitleAz = "6/7 • Personajı mikrofona təkrarla",
            promptAz = "Personajın cümləsini diqqətlə dinləyin, sonra mikrofona basıb təbii intonasiya ilə təkrarlayın:",
            speaker = repeatCue.speaker,
            targetLine = repeatCue.text,
            translationAz = repeatCue.translationAz
        )

        // Step 7: Continue the scene dialogue with your own spoken or written answer + AI character reply
        val step7 = SceneContinueTask(
            stepTitleAz = "7/7 • Dialoqu öz cavabınla davam etdir",
            promptAz = scene.continuationPromptAz,
            characterLine = scene.continuationCharacterLine,
            sampleContinuations = scene.sampleContinuations
        )

        return SceneTaskBundle(
            scene = scene,
            step1ListenExpression = step1,
            step2FillBlank = step2,
            step3Translation = step3,
            step4BuildSentence = step4,
            step5Comprehension = step5,
            step6RepeatLine = step6,
            step7ContinueDialogue = step7
        )
    }

    private fun pickSpokenExpression(scene: MovieSceneItem, cue: SceneSubtitleCue): String {
        val lowerCue = cue.text.lowercase()
        scene.targetExpressions.firstOrNull { expr ->
            lowerCue.contains(expr.lowercase())
        }?.let { return it }
        val allLower = scene.cues.joinToString(" ") { it.text.lowercase() }
        scene.targetExpressions.firstOrNull { expr ->
            allLower.contains(expr.lowercase())
        }?.let { return it }
        return scene.targetExpressions.firstOrNull() ?: cue.text.split(" ").take(3).joinToString(" ")
    }

    private fun buildBlankedCue(cue: SceneSubtitleCue): Pair<String, String> {
        val rawWords = cue.text.split(Regex("\\s+")).filter { it.isNotBlank() }
        // Prefer a glossary word present in the cue
        val glossaryKeys = cue.wordGlossary.keys
        val candidateIdx = rawWords.indexOfFirst { token ->
            val cleaned = token.trim('.', ',', '?', '!', '"', '\'', '«', '»', ';', ':').lowercase()
            cleaned in glossaryKeys && cleaned.length >= 3
        }.takeIf { it >= 0 }
            ?: rawWords.indexOfFirst { token ->
                token.trim('.', ',', '?', '!', '"', '\'', '«', '»', ';', ':').length >= 4
            }.takeIf { it >= 0 }
            ?: (rawWords.size / 2).coerceIn(0, (rawWords.size - 1).coerceAtLeast(0))

        val originalToken = rawWords.getOrElse(candidateIdx) { "word" }
        val leadingPunct = originalToken.takeWhile { !it.isLetterOrDigit() }
        val trailingPunct = originalToken.takeLastWhile { !it.isLetterOrDigit() }
        val coreWord = originalToken.removePrefix(leadingPunct).removeSuffix(trailingPunct).ifBlank { originalToken }

        val blanked = rawWords.mapIndexed { idx, w ->
            if (idx == candidateIdx) "${leadingPunct}______${trailingPunct}" else w
        }.joinToString(" ")
        return blanked to coreWord
    }

    private fun collectWordDistractors(
        correctWord: String,
        scene: MovieSceneItem,
        otherScenes: List<MovieSceneItem>
    ): List<String> {
        val pool = LinkedHashSet<String>()
        scene.cues.flatMap { it.wordGlossary.values.map { g -> g.word } }.forEach { pool.add(it) }
        otherScenes.flatMap { s -> s.cues.flatMap { it.wordGlossary.values.map { g -> g.word } } }
            .forEach { pool.add(it) }
        return pool
            .filter { !it.equals(correctWord, ignoreCase = true) && it.length >= 2 }
            .take(3)
    }

    private fun selectBuildableClause(fullText: String): String {
        val tokens = splitBuildTokens(fullText)
        if (tokens.size <= 9) return fullText.trim()
        val firstClause = fullText.split(Regex("(?<=[.!?])\\s+")).firstOrNull()?.trim().orEmpty()
        val clauseTokens = splitBuildTokens(firstClause)
        return if (clauseTokens.size in 3..9) firstClause else tokens.take(8).joinToString(" ")
    }

    private fun splitBuildTokens(sentence: String): List<String> =
        sentence.trim()
            .split(Regex("\\s+"))
            .map { it.trim(',', ';', ':') }
            .filter { it.isNotBlank() }

    private fun <T> deterministicShuffle(items: List<T>, seed: Int): List<T> {
        if (items.size <= 1) return items
        val list = items.toMutableList()
        var s = seed
        for (i in list.lastIndex downTo 1) {
            s = s * 1103515245 + 12345
            val j = ((s ushr 16) and 0x7FFF) % (i + 1)
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
        }
        return list
    }

    private fun ensureDifferentOrder(ordered: List<String>, seed: Int): List<String> {
        if (ordered.size <= 1) return ordered
        val shuffled = deterministicShuffle(ordered, seed)
        return if (shuffled == ordered) ordered.reversed() else shuffled
    }
}
