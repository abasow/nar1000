package com.example.domain

import com.example.data.content.CurriculumChapter
import com.example.data.content.GrammarAndMediaCatalog
import com.example.data.content.VideoLessonItem
import com.example.i18n.UiLanguage
import kotlin.math.abs

data class MatchedVideoResult(
    val video: VideoLessonItem,
    val matchedKeywords: List<String>,
    val score: Int
)

/**
 * Filmot-style verified contextual video matcher.
 * Matches chapters/lessons strictly within the same learning language against the verified
 * YouTube video catalog by subtitle vocabulary overlap, topic alignment, and CEFR proximity.
 * Returns null if no video reaches the relevance threshold so callers can render an honest
 * no-video state with an audio-dialogue fallback instead of showing an unrelated video.
 */
object LessonVideoMatcher {

    private const val MIN_RELEVANCE_SCORE = 18

    private val TOPIC_SYNONYMS: Map<String, Set<String>> = mapOf(
        "greet" to setOf("hello", "hi", "meet", "name", "introduce", "welcome", "hallo", "привет", "здравствуйте", "знакомство", "vorstellen"),
        "cafe" to setOf("cafe", "coffee", "tea", "food", "restaurant", "menu", "order", "bread", "dinner", "cooking", "ресторан", "столик", "кухня", "essen", "trinken"),
        "travel" to setOf("travel", "train", "airport", "hotel", "city", "metro", "directions", "ticket", "gleis", "bahnhof", "zug", "метро", "город", "дорога", "поезд"),
        "work" to setOf("work", "job", "office", "career", "interview", "meeting", "team", "project", "büro", "treffen", "arbeit", "работа", "график", "карьера", "бизнес"),
        "tech" to setOf("tech", "ai", "science", "algorithm", "digital", "internet", "app", "innovation", "cyber", "технологии", "наука", "forschung", "wissenschaft"),
        "eco" to setOf("environment", "climate", "city", "bike", "energy", "nature", "green", "nachhaltig", "fahrrad", "verkehr", "экология", "воздух", "климат"),
        "academic" to setOf("debate", "rhetoric", "argument", "speech", "research", "essay", "policy", "university", "wissenschaft", "empirie", "аргумент", "риторика", "исследование"),
        "culture" to setOf("culture", "literature", "book", "film", "art", "essay", "irony", "style", "литература", "культура", "синоним", "искусство", "kultur")
    )

    fun matchForChapter(chapter: CurriculumChapter): MatchedVideoResult? {
        val candidates = GrammarAndMediaCatalog.videosForLanguage(chapter.language)
        if (candidates.isEmpty()) return null

        val chapterTokens = buildSet {
            addAll(tokenize(chapter.topic))
            addAll(tokenize(chapter.title(UiLanguage.EN)))
            addAll(tokenize(chapter.title(UiLanguage.DE)))
            addAll(tokenize(chapter.title(UiLanguage.RU)))
            chapter.allTargetWords().take(24).forEach { addAll(tokenize(it)) }
        }

        val targetWordsLower = chapter.allTargetWords()
            .map { it.lowercase().trim() }
            .filter { it.length >= 3 }
            .distinct()

        var best: MatchedVideoResult? = null

        for (video in candidates) {
            var score = 0
            val matchedKw = mutableListOf<String>()

            // 1. Direct verified hint match
            if (chapter.videoLessonId != null && chapter.videoLessonId == video.id) {
                score += 30
            }

            // 2. CEFR level alignment
            val levelDiff = abs(chapter.cefrLevel.index - video.cefrLevel.index)
            score += when (levelDiff) {
                0 -> 14
                1 -> 6
                else -> -8
            }

            // 3. Direct vocabulary word matches inside verified subtitles & pronunciation focus
            val subtitleBlob = buildString {
                append(video.title.lowercase()).append(' ')
                append(video.topic.lowercase()).append(' ')
                video.cues.forEach { append(it.text.lowercase()).append(' ') }
                video.pronunciationFocus.forEach { append(it.phrase.lowercase()).append(' ') }
            }
            val videoTokens = tokenize(subtitleBlob)

            for (w in targetWordsLower) {
                if (w in videoTokens || (w.contains(' ') && subtitleBlob.contains(w))) {
                    score += 10
                    if (w !in matchedKw) matchedKw.add(w)
                }
            }

            // 4. Semantic topic cluster overlap
            for ((clusterName, synonyms) in TOPIC_SYNONYMS) {
                val chHits = chapterTokens.any { tok -> synonyms.any { syn -> tok.contains(syn) || syn.contains(tok) } }
                val vidHits = videoTokens.any { tok -> synonyms.any { syn -> tok.contains(syn) || syn.contains(tok) } }
                if (chHits && vidHits) {
                    score += 14
                    if (clusterName !in matchedKw) matchedKw.add(video.topic)
                }
            }

            if (score >= MIN_RELEVANCE_SCORE && (best == null || score > best.score)) {
                best = MatchedVideoResult(
                    video = video,
                    matchedKeywords = matchedKw.distinct().take(4),
                    score = score
                )
            }
        }
        return best
    }

    private fun tokenize(raw: String): Set<String> =
        raw.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 }
            .toSet()
}
