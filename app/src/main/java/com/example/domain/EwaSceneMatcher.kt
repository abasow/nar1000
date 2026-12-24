package com.example.domain

import com.example.data.content.CurriculumChapter
import com.example.data.content.CurriculumLesson
import com.example.data.content.MovieSceneCatalog
import com.example.data.content.MovieSceneItem
import com.example.data.content.SceneSpeechSpeed
import com.example.data.local.SceneWatchEntity
import com.example.i18n.CefrLevel
import kotlin.math.abs

data class MatchedSceneResult(
    val scene: MovieSceneItem,
    val matchedWords: List<String>,
    val score: Int,
    val watchCount: Int,
    val tasksCompleted: Boolean
)

/**
 * EWA-Model Intelligent Movie & Series Scene Matcher.
 *
 * Strictly enforces:
 * 1. Exact learning language isolation (EN / DE / RU).
 * 2. MANDATORY spoken-dialogue word/phrase match: a scene is ONLY returned if at least
 *    one real target word or expression from the user's current lesson/chapter actually
 *    appears in the scene's spoken subtitle cues. Loose topic similarity alone is rejected.
 * 3. CEFR complexity, speech speed, and grammar alignment scoring.
 * 4. Anti-repeat rotation using persisted Room watch history so alternative scenes surface
 *    instead of repeating the same clip.
 */
object EwaSceneMatcher {

    private val STOP_WORDS: Set<String> = setOf(
        // EN
        "the", "and", "for", "with", "that", "this", "are", "you", "not", "but", "have", "from",
        "was", "were", "can", "will", "all", "one", "two", "your", "our", "his", "her", "she", "they",
        "its", "into", "about", "what", "when", "how", "who", "yes", "too", "out", "now", "just",
        // DE
        "der", "die", "das", "und", "ist", "ein", "eine", "einen", "einem", "mit", "für", "von",
        "ich", "wir", "sie", "ihr", "und", "aber", "oder", "nicht", "auch", "noch", "schon", "sehr",
        "aus", "bei", "nach", "auf", "zur", "zum", "dem", "den", "des", "wie", "was", "wer", "sind",
        // RU
        "что", "это", "как", "или", "для", "при", "его", "она", "они", "мы", "вы", "вам", "вас",
        "все", "всё", "уже", "ещё", "тоже", "очень", "есть", "был", "была", "быть", "наш", "мой",
        "тут", "там", "где", "кто", "без", "над", "под", "про", "при", "так", "вот"
    )

    fun matchScenesForChapter(
        chapter: CurriculumChapter,
        watchHistory: List<SceneWatchEntity> = emptyList(),
        maxResults: Int = 3
    ): List<MatchedSceneResult> {
        val targetPhrases = extractTargetPhrasesFromChapter(chapter)
        return matchScenesInternal(
            candidates = MovieSceneCatalog.scenesForLanguage(chapter.language),
            cefrLevel = chapter.cefrLevel,
            topic = chapter.topic,
            grammarHint = chapter.grammarRuleId.orEmpty(),
            targetPhrases = targetPhrases,
            watchHistory = watchHistory,
            maxResults = maxResults
        )
    }

    fun matchScenesForLesson(
        lesson: CurriculumLesson,
        watchHistory: List<SceneWatchEntity> = emptyList(),
        maxResults: Int = 3
    ): List<MatchedSceneResult> {
        val targetPhrases = buildSet {
            lesson.briefing?.vocabulary?.forEach { add(it.word) }
            lesson.exercises.forEach { ex ->
                if (ex.audioText.isNotBlank() && ex.audioText.length <= 48) add(ex.audioText)
                if (ex.correctAnswer.isNotBlank() && !ex.correctAnswer.contains('=') && ex.correctAnswer.length <= 42) {
                    add(ex.correctAnswer)
                }
            }
        }
        return matchScenesInternal(
            candidates = MovieSceneCatalog.scenesForLanguage(lesson.language),
            cefrLevel = lesson.cefrLevel,
            topic = lesson.topic,
            grammarHint = lesson.grammarRuleId.orEmpty(),
            targetPhrases = targetPhrases,
            watchHistory = watchHistory,
            maxResults = maxResults
        )
    }

    private fun extractTargetPhrasesFromChapter(chapter: CurriculumChapter): Set<String> = buildSet {
        chapter.allTargetWords().forEach { add(it) }
        chapter.lessons.forEach { sl ->
            sl.briefing?.vocabulary?.forEach { add(it.word) }
            sl.exercises.forEach { ex ->
                if (ex.audioText.isNotBlank() && ex.audioText.length <= 48) add(ex.audioText)
                if (ex.correctAnswer.isNotBlank() && !ex.correctAnswer.contains('=') && ex.correctAnswer.length <= 42) {
                    add(ex.correctAnswer)
                }
            }
        }
    }

    private fun matchScenesInternal(
        candidates: List<MovieSceneItem>,
        cefrLevel: CefrLevel,
        topic: String,
        grammarHint: String,
        targetPhrases: Set<String>,
        watchHistory: List<SceneWatchEntity>,
        maxResults: Int
    ): List<MatchedSceneResult> {
        if (candidates.isEmpty() || targetPhrases.isEmpty()) return emptyList()

        val watchBySceneId = watchHistory.associateBy { it.sceneId }

        val lessonTokens = targetPhrases
            .flatMap { tokenize(it) }
            .filter { it.length >= 3 && it !in STOP_WORDS }
            .distinct()

        val lessonMultiWordPhrases = targetPhrases
            .map { normalizePhrase(it) }
            .filter { it.contains(' ') && it.length >= 6 }
            .distinct()

        val results = mutableListOf<MatchedSceneResult>()

        for (scene in candidates) {
            // Build spoken dialogue corpus ONLY from actual heard subtitle cues
            val spokenCorpus = scene.cues.joinToString(" ") { normalizePhrase(it.text) }
            val spokenTokens = tokenize(spokenCorpus).toSet()
            val sceneExprs = scene.targetExpressions.map { normalizePhrase(it) }

            val matchedWords = mutableListOf<String>()

            // 1. Exact multi-word phrase spoken in the scene cues
            for (phrase in lessonMultiWordPhrases) {
                if (spokenCorpus.contains(phrase)) {
                    if (phrase !in matchedWords) matchedWords.add(phrase)
                }
            }

            // 2. Spoken target word match (exact token or morphological stem >= 4 chars)
            for (tok in lessonTokens) {
                val exactHit = tok in spokenTokens
                val stemHit = !exactHit && tok.length >= 5 && spokenTokens.any { s ->
                    s.length >= 5 && (s.startsWith(tok.take(5)) || tok.startsWith(s.take(5)))
                }
                if (exactHit || stemHit) {
                    if (tok !in matchedWords) matchedWords.add(tok)
                }
            }

            // 3. Also check targetExpressions that are genuinely spoken inside the cues
            for (expr in sceneExprs) {
                if (!spokenCorpus.contains(expr)) continue
                val exprTokens = tokenize(expr).filter { it.length >= 3 && it !in STOP_WORDS }
                if (exprTokens.any { it in lessonTokens } && expr !in matchedWords) {
                    matchedWords.add(expr)
                }
            }

            // STRICT RULE: Never recommend a scene unless at least 1 real target word/expression
            // from the lesson is ACTUALLY SPOKEN in the scene's dialogue!
            if (matchedWords.isEmpty()) continue

            var score = matchedWords.size.coerceAtMost(8) * 18

            // CEFR proximity alignment
            val levelDiff = abs(cefrLevel.index - scene.cefrLevel.index)
            score += when (levelDiff) {
                0 -> 20
                1 -> 10
                2 -> -6
                else -> -18
            }

            // Speech speed & complexity suitability for CEFR level
            val speedFit = when {
                cefrLevel.index <= 1 && scene.speechSpeed == SceneSpeechSpeed.SLOW -> 10
                cefrLevel.index <= 2 && scene.speechSpeed == SceneSpeechSpeed.MEDIUM -> 8
                cefrLevel.index >= 3 && scene.speechSpeed == SceneSpeechSpeed.NATIVE -> 10
                else -> 0
            }
            score += speedFit

            val expectedComplexity = (cefrLevel.index + 1).coerceIn(1, 5)
            score += (6 - abs(expectedComplexity - scene.dialogueComplexity) * 3)

            // Grammar & topic boost (only additive AFTER spoken word match passed!)
            val topicNorm = topic.lowercase()
            if (scene.topic.lowercase().contains(topicNorm) || topicNorm.contains(scene.topic.lowercase())) {
                score += 12
            }
            val gramNorm = grammarHint.lowercase()
            if (gramNorm.isNotBlank() && scene.grammarTags.any { gramNorm.contains(it.lowercase()) }) {
                score += 10
            }

            // Anti-repeat rotation: keep all genuine spoken-word matches eligible,
            // and use watch history to rank unwatched scenes ahead of previously watched ones.
            val watch = watchBySceneId[scene.id]
            val watchCount = watch?.watchCount ?: 0

            results.add(
                MatchedSceneResult(
                    scene = scene,
                    matchedWords = matchedWords.distinct().take(6),
                    score = score.coerceAtLeast(1),
                    watchCount = watchCount,
                    tasksCompleted = watch?.tasksCompleted == true
                )
            )
        }

        return results
            .sortedWith(
                compareByDescending<MatchedSceneResult> { it.watchCount == 0 }
                    .thenBy { it.watchCount }
                    .thenByDescending { it.score }
            )
            .take(maxResults)
    }

    private fun normalizePhrase(raw: String): String =
        raw.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s'-]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun tokenize(raw: String): List<String> =
        normalizePhrase(raw)
            .split(Regex("[\\s'-]+"))
            .filter { it.isNotBlank() }
}
