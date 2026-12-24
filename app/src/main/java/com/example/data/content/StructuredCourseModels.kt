package com.example.data.content

/**
 * Reusable structured full-course schema for A1–C2 multilingual courses
 * (Phase 1: Turkish; expandable to French, Spanish, Italian, etc.).
 * Every entry is authored and verified without bulk fabrication.
 */
data class StructuredVocabEntry(
    val word: String,
    val translationAz: String,
    val ipa: String,
    val emoji: String,
    val cefrLevel: String,
    val topicAz: String,
    val exampleSentence: String,
    val exampleAz: String
)

data class StructuredQuizItem(
    val promptAz: String,
    val targetText: String,
    val correctOption: String,
    val options: List<String>,
    val explanationAz: String
)

data class StructuredGrammarLesson(
    val id: String,
    val cefrLevel: String,
    val titleAz: String,
    val summaryAz: String,
    val formula: String,
    val breakdown: List<Pair<String, String>>,
    val examples: List<Triple<String, String, String>>,
    val drills: List<StructuredQuizItem>
)

data class StructuredDialogueLine(
    val speaker: String,
    val text: String,
    val translationAz: String
)

data class StructuredChapter(
    val id: String,
    val cefrLevel: String,
    val order: Int,
    val emoji: String,
    val titleAz: String,
    val objectiveAz: String,
    val grammarTipAz: String,
    val keyWords: List<String>,
    val dialogue: List<StructuredDialogueLine>,
    val quiz: List<StructuredQuizItem>
)

data class StructuredFullCourse(
    val courseId: String,
    val bcp47: String,
    val letters: List<AlphabetLetterInfo>,
    val rules: List<PhoneticRuleItem>,
    val vocabulary: List<StructuredVocabEntry>,
    val grammarLessons: List<StructuredGrammarLesson>,
    val chapters: List<StructuredChapter>,
    val phrases: List<StarterPhraseItem>
)
