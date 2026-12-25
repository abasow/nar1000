package com.example.data.content

import android.content.Context
import android.content.res.AssetManager
import android.util.Log
import com.example.data.local.LanguageProgressEntity
import com.example.data.local.MemoryRecordEntity
import com.example.data.local.MistakeEntity
import com.example.data.local.VocabEntity
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.GZIPInputStream

enum class ExerciseType {
    MULTIPLE_CHOICE,
    LISTENING_SELECT,
    SENTENCE_ORDER,
    SPELLING_INPUT,
    GRAMMAR_FILL,
    SPEAKING_REPEAT,
    WORD_MATCHING,
    TRUE_FALSE,
    CORRECT_MISTAKE,
    READING_COMPREHENSION,
    DICTATION,
    DIALOGUE_COMPLETION,
    SHORT_WRITING,
    TRANSLATION_BUILD,
    SITUATION_RESPONSE
}

enum class SubLessonKind {
    VOCABULARY,
    VOCAB_IN_CONTEXT,
    GRAMMAR,
    GRAMMAR_PRACTICE,
    LISTENING,
    READING,
    PRONUNCIATION,
    WRITING,
    DIALOGUE,
    SPEAKING_KP,
    AI_CHAT_SI,
    REVIEW,
    FLUENCY,
    CHAPTER_TEST;

    companion object {
        fun fromCode(raw: String): SubLessonKind =
            entries.firstOrNull { it.name == raw } ?: VOCABULARY
    }
}

data class BriefingVocabItem(
    val word: String,
    val ipa: String,
    val translationAz: String,
    val grammarTag: String,
    val translationEn: String = "",
    val translationRu: String = "",
    val translationDe: String = ""
) {
    fun translation(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> translationAz
        UiLanguage.EN -> translationEn.ifBlank { translationAz }
        UiLanguage.RU -> translationRu.ifBlank { translationEn.ifBlank { translationAz } }
        UiLanguage.DE -> translationDe.ifBlank { translationEn.ifBlank { translationAz } }
        UiLanguage.TR -> translationAz.ifBlank { translationEn }
        UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> translationEn.ifBlank { translationAz }
    }
}

data class LessonBriefing(
    val objectiveMap: Map<UiLanguage, String>,
    val grammarNoteAz: String,
    val readingText: String,
    val readingTranslationAz: String,
    val vocabulary: List<BriefingVocabItem>
) {
    fun objective(ui: UiLanguage): String {
        objectiveMap[ui]?.takeIf { it.isNotBlank() }?.let { return it }
        if (ui != UiLanguage.AZ) {
            objectiveMap[UiLanguage.EN]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return com.example.i18n.ContentLocalizer.fallbackFromMap(objectiveMap, ui)
    }
}

data class ExerciseItem(
    val id: String,
    val type: ExerciseType,
    val itemId: String,
    val promptMap: Map<UiLanguage, String>,
    val targetText: String,
    val audioText: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationMap: Map<UiLanguage, String>,
    val topic: String,
    val cefrLevel: String,
    val mcqOptions: List<String> = emptyList(),
    val mcqPromptMap: Map<UiLanguage, String> = emptyMap(),
    val reviewStageKey: String = ""
) {
    fun prompt(ui: UiLanguage): String {
        promptMap[ui]?.takeIf { it.isNotBlank() }?.let { return it }
        if (ui != UiLanguage.AZ) {
            promptMap[UiLanguage.EN]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        val raw = com.example.i18n.ContentLocalizer.fallbackFromMap(promptMap, ui)
        return com.example.i18n.ContentLocalizer.localizeExercisePrompt(raw, ui)
    }

    fun explanation(ui: UiLanguage): String {
        explanationMap[ui]?.takeIf { it.isNotBlank() }?.let { return it }
        if (ui != UiLanguage.AZ) {
            explanationMap[UiLanguage.EN]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        val raw = com.example.i18n.ContentLocalizer.fallbackFromMap(explanationMap, ui)
        return com.example.i18n.ContentLocalizer.localizeExplanation(raw, ui)
    }

    fun skillKey(): String = when (type) {
        ExerciseType.GRAMMAR_FILL, ExerciseType.CORRECT_MISTAKE, ExerciseType.SENTENCE_ORDER -> "grammar"
        ExerciseType.LISTENING_SELECT, ExerciseType.DICTATION -> "listening"
        ExerciseType.READING_COMPREHENSION, ExerciseType.DIALOGUE_COMPLETION, ExerciseType.SITUATION_RESPONSE -> "reading"
        ExerciseType.SPEAKING_REPEAT -> "speaking"
        ExerciseType.SPELLING_INPUT, ExerciseType.SHORT_WRITING, ExerciseType.TRANSLATION_BUILD -> "writing"
        ExerciseType.MULTIPLE_CHOICE, ExerciseType.WORD_MATCHING, ExerciseType.TRUE_FALSE -> "vocabulary"
    }
}

data class CurriculumLesson(
    val id: String,
    val language: LearningLanguage,
    val cefrLevel: CefrLevel,
    val orderIndex: Int,
    val titleMap: Map<UiLanguage, String>,
    val topic: String,
    val xpReward: Int,
    val exercises: List<ExerciseItem>,
    val grammarRuleId: String? = null,
    val videoLessonId: String? = null,
    val chapterId: String = "",
    val chapterNumber: Int = 1,
    val subLessonIndex: Int = 1,
    val subLessonKind: SubLessonKind = SubLessonKind.VOCABULARY,
    val briefing: LessonBriefing? = null
) {
    fun title(ui: UiLanguage): String {
        titleMap[ui]?.takeIf { it.isNotBlank() }?.let { return it }
        if (ui != UiLanguage.AZ) {
            titleMap[UiLanguage.EN]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        val raw = com.example.i18n.ContentLocalizer.fallbackFromMap(titleMap, ui)
        return com.example.i18n.ContentLocalizer.localizeLessonTitle(raw, ui)
    }
}

data class CurriculumChapter(
    val id: String,
    val language: LearningLanguage,
    val cefrLevel: CefrLevel,
    val chapterNumber: Int,
    val topic: String,
    val titleMap: Map<UiLanguage, String>,
    val aiScenario: RoleplayScenario,
    val grammarRuleId: String? = null,
    val videoLessonId: String? = null,
    val lessons: List<CurriculumLesson>
) {
    fun title(ui: UiLanguage): String {
        titleMap[ui]?.takeIf { it.isNotBlank() }?.let { return it }
        if (ui != UiLanguage.AZ) {
            titleMap[UiLanguage.EN]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        val raw = com.example.i18n.ContentLocalizer.fallbackFromMap(titleMap, ui)
        return com.example.i18n.ContentLocalizer.localizeUnitTitle(raw, ui)
    }

    val chapterTestLesson: CurriculumLesson?
        get() = lessons.firstOrNull { it.subLessonKind == SubLessonKind.CHAPTER_TEST }

    fun completedSubLessonsCount(completedIds: Set<String>): Int =
        lessons.count { it.id in completedIds }

    fun isCompleted(completedIds: Set<String>): Boolean {
        val testId = chapterTestLesson?.id
        if (testId != null && testId in completedIds) return true
        return lessons.isNotEmpty() && lessons.all { it.id in completedIds }
    }

    fun allTargetWords(): List<String> = buildList {
        lessons.forEach { sl ->
            sl.briefing?.vocabulary?.forEach { add(it.word) }
            sl.exercises.forEach { ex ->
                if (ex.audioText.isNotBlank() && ex.audioText.length <= 42) add(ex.audioText)
            }
        }
    }.distinct()
}

data class CheckpointInfo(
    val id: String,
    val checkpointNumber: Int,
    val startChapter: Int,
    val endChapter: Int,
    val cefrLevel: CefrLevel
)

data class QuizScopeInfo(
    val effectiveCefr: CefrLevel,
    val frontierUnitNumber: Int,
    val totalUnitsInLevel: Int,
    val allowedLessons: List<CurriculumLesson>,
    val isAllLevelLessonsCompleted: Boolean
)

object CurriculumCatalog {

    const val CEFR_ADVANCEMENT_EXAM_QUESTION_COUNT = 50
    const val CEFR_ADVANCEMENT_EXAM_PASS_PERCENT = 75
    const val CHAPTER_TEST_PASS_PERCENT = 70
    const val CHECKPOINT_CHAPTER_INTERVAL = 5
    const val CHECKPOINT_QUESTION_COUNT = 12
    const val CHECKPOINT_PASS_PERCENT = 70

    @Volatile
    private var appAssets: AssetManager? = null

    private val chaptersCache = ConcurrentHashMap<LearningLanguage, List<CurriculumChapter>>()

    fun init(context: Context) {
        appAssets = context.applicationContext.assets
        JsonCourseAssetsLoader.init(context)
    }

    private fun multiUi(az: String, en: String, ru: String, de: String): Map<UiLanguage, String> =
        mapOf(UiLanguage.AZ to az, UiLanguage.EN to en, UiLanguage.RU to ru, UiLanguage.DE to de)

    /**
     * Opens a curriculum TSV stream handling both:
     * - Android APK runtime where AAPT2 strips `.gz` and stores uncompressed `curriculum/<lang>_curriculum.tsv`
     * - Raw gzipped `curriculum/<lang>_curriculum.tsv.gz` (or JVM unit test files on disk)
     */
    internal fun openBufferedReaderForStream(rawStream: InputStream): BufferedReader {
        val bis = BufferedInputStream(rawStream)
        bis.mark(4)
        val b0 = bis.read()
        val b1 = bis.read()
        bis.reset()
        val decoded = if (b0 == 0x1f && b1 == 0x8b) GZIPInputStream(bis) else bis
        return BufferedReader(InputStreamReader(decoded, Charsets.UTF_8))
    }

    private fun openCurriculumReader(lang: LearningLanguage): BufferedReader? {
        val plainPath = "curriculum/${lang.code}_curriculum.tsv"
        val gzPath = "curriculum/${lang.code}_curriculum.tsv.gz"

        appAssets?.let { am ->
            for (candidate in listOf(plainPath, gzPath)) {
                val stream = runCatching { am.open(candidate) }.getOrNull()
                if (stream != null) {
                    return openBufferedReaderForStream(stream)
                }
            }
        }

        val fileCandidates = listOf(
            File("src/main/assets/$gzPath"),
            File("app/src/main/assets/$gzPath"),
            File("src/main/assets/$plainPath"),
            File("app/src/main/assets/$plainPath")
        )
        for (f in fileCandidates) {
            if (f.exists()) {
                return openBufferedReaderForStream(f.inputStream())
            }
        }
        Log.e("CurriculumCatalog", "Could not locate curriculum asset for ${lang.code} (tried $plainPath and $gzPath)")
        return null
    }

    private class MutableChapterBuilder(
        val id: String,
        val language: LearningLanguage,
        val cefr: CefrLevel,
        val chapterNum: Int,
        val topic: String,
        val titleMap: Map<UiLanguage, String>,
        val aiScenario: RoleplayScenario,
        val grammarRuleId: String?,
        val videoLessonId: String?,
        val subLessons: MutableList<MutableSubLessonBuilder> = mutableListOf()
    )

    private class MutableSubLessonBuilder(
        val lessonId: String,
        val chapterId: String,
        val cefr: CefrLevel,
        val chapterNum: Int,
        val subIdx: Int,
        val kind: SubLessonKind,
        val titleMap: Map<UiLanguage, String>,
        val xpReward: Int,
        var briefing: LessonBriefing? = null,
        val exercises: MutableList<ExerciseItem> = mutableListOf()
    )

    private fun loadChaptersFromAsset(lang: LearningLanguage): List<CurriculumChapter> {
        val raw = if (lang in JsonCourseAssetsLoader.jsonBackedLanguages) {
            JsonCourseAssetsLoader.loadCurriculumChapters(lang)
        } else {
            val reader = openCurriculumReader(lang) ?: return emptyList()
            parseChaptersFromReader(lang, reader)
        }
        return prioritizeFamilyChapterEarly(raw)
    }

    /**
     * Moves the Family & Relationships chapter (typically A1 ch32) into A1 Chapter 2
     * (right after Greetings 1) across all 9 languages, and ensures its core vocabulary
     * and vocabulary exercises actually teach essential family words (family, mother, father,
     * sister, brother, child, son, daughter, parents, grandfather, grandmother, husband, wife, friend).
     * Original chapter IDs and lesson IDs are preserved so saved user progress remains valid,
     * while display chapter numbers and chapter-test number references are renumbered cleanly.
     */
    private fun prioritizeFamilyChapterEarly(chapters: List<CurriculumChapter>): List<CurriculumChapter> {
        if (chapters.isEmpty()) return chapters
        val a1 = chapters.filter { it.cefrLevel == CefrLevel.A1 }.toMutableList()
        val familyIdx = a1.indexOfFirst { it.topic.equals("family", ignoreCase = true) }
        if (familyIdx < 0) return chapters

        val rawFamily = a1.removeAt(familyIdx)
        val coreVocab = coreFamilyBriefingVocab(rawFamily.language)
        val enrichedLessons = rawFamily.lessons.map { lesson ->
            when (lesson.subLessonKind) {
                SubLessonKind.VOCABULARY -> {
                    val updatedBriefing = lesson.briefing?.copy(vocabulary = coreVocab)
                        ?: LessonBriefing(
                            objectiveMap = mapOf(
                                UiLanguage.AZ to "Ailə və münasibətlər: əsas sözlər və ifadələr",
                                UiLanguage.EN to "Family & relationships: core words and phrases",
                                UiLanguage.RU to "Семья и отношения: основные слова и фразы",
                                UiLanguage.DE to "Familie & Beziehungen: Grundwörter und Ausdrücke"
                            ),
                            grammarNoteAz = "Mənim / sənin / onun ifadələri ilə ailə üzvlərini tanıtma.",
                            readingText = "",
                            readingTranslationAz = "",
                            vocabulary = coreVocab
                        )
                    lesson.copy(
                        briefing = updatedBriefing,
                        exercises = buildCoreFamilyExercises(rawFamily.language, coreVocab, rawFamily.id)
                    )
                }
                else -> lesson
            }
        }
        val familyChapter = rawFamily.copy(
            titleMap = mapOf(
                UiLanguage.AZ to "Ailə, münasibətlər və yaxınlar",
                UiLanguage.EN to "Family, Relationships & Loved Ones",
                UiLanguage.RU to "Семья, отношения и близкие",
                UiLanguage.DE to "Familie, Beziehungen & Angehörige",
                UiLanguage.TR to "Aile, ilişkiler ve yakınlar",
                UiLanguage.FR to "Famille, relations et proches",
                UiLanguage.ES to "Familia, relaciones y seres queridos",
                UiLanguage.IT to "Famiglia, relazioni e cari"
            ),
            lessons = enrichedLessons
        )
        a1.add(1.coerceAtMost(a1.size), familyChapter)

        val byLevel = LinkedHashMap<CefrLevel, List<CurriculumChapter>>()
        for (lvl in CefrLevel.entries) {
            byLevel[lvl] = if (lvl == CefrLevel.A1) a1 else chapters.filter { it.cefrLevel == lvl }
        }

        var globalOrder = 0
        val result = ArrayList<CurriculumChapter>(chapters.size)
        for ((_, levelChapters) in byLevel) {
            levelChapters.forEachIndexed { idx, ch ->
                val oldNum = ch.chapterNumber
                val newNum = idx + 1
                val numRegex = if (oldNum != newNum) Regex("(?<!\\d)$oldNum(?!\\d)") else null
                val renumberedLessons = ch.lessons.map { lesson ->
                    val updatedTitle = if (numRegex != null && lesson.subLessonKind == SubLessonKind.CHAPTER_TEST) {
                        lesson.titleMap.mapValues { (_, v) -> numRegex.replace(v, newNum.toString()) }
                    } else lesson.titleMap
                    val updatedBriefing = if (numRegex != null && lesson.subLessonKind == SubLessonKind.CHAPTER_TEST) {
                        lesson.briefing?.copy(
                            objectiveMap = lesson.briefing.objectiveMap.mapValues { (_, v) ->
                                numRegex.replace(v, newNum.toString())
                            }
                        )
                    } else lesson.briefing
                    val updatedExercises = if (numRegex != null && lesson.subLessonKind == SubLessonKind.CHAPTER_TEST) {
                        lesson.exercises.map { ex ->
                            ex.copy(
                                promptMap = ex.promptMap.mapValues { (_, v) ->
                                    numRegex.replace(v, newNum.toString())
                                }
                            )
                        }
                    } else lesson.exercises
                    lesson.copy(
                        orderIndex = globalOrder++,
                        chapterNumber = newNum,
                        titleMap = updatedTitle,
                        briefing = updatedBriefing,
                        exercises = updatedExercises
                    )
                }
                result.add(
                    ch.copy(
                        chapterNumber = newNum,
                        lessons = renumberedLessons
                    )
                )
            }
        }
        return result
    }

    private fun coreFamilyBriefingVocab(lang: LearningLanguage): List<BriefingVocabItem> {
        data class FamRow(val az: String, val en: String, val ru: String, val de: String)
        val rows = listOf(
            FamRow("ailə", "family", "семья", "Familie"),
            FamRow("ana", "mother", "мать", "Mutter"),
            FamRow("ata", "father", "отец", "Vater"),
            FamRow("bacı", "sister", "сестра", "Schwester"),
            FamRow("qardaş", "brother", "брат", "Bruder"),
            FamRow("övlad / uşaq", "child", "ребёнок", "Kind"),
            FamRow("oğul", "son", "сын", "Sohn"),
            FamRow("qız (övlad)", "daughter", "дочь", "Tochter"),
            FamRow("valideynlər", "parents", "родители", "Eltern"),
            FamRow("baba", "grandfather", "дедушка", "Großvater"),
            FamRow("nənə", "grandmother", "бабушка", "Großmutter"),
            FamRow("ər", "husband", "муж", "Ehemann"),
            FamRow("arvad", "wife", "жена", "Ehefrau"),
            FamRow("dost", "friend", "друг", "Freund")
        )
        val targets: List<Pair<String, String>> = when (lang.code) {
            "en" -> listOf(
                "family" to "/ˈfæməli/", "mother" to "/ˈmʌðər/", "father" to "/ˈfɑːðər/",
                "sister" to "/ˈsɪstər/", "brother" to "/ˈbrʌðər/", "child" to "/tʃaɪld/",
                "son" to "/sʌn/", "daughter" to "/ˈdɔːtər/", "parents" to "/ˈpɛərənts/",
                "grandfather" to "/ˈɡrænfɑːðər/", "grandmother" to "/ˈɡrænmʌðər/",
                "husband" to "/ˈhʌzbənd/", "wife" to "/waɪf/", "friend" to "/frɛnd/"
            )
            "ru" -> listOf(
                "семья" to "/sʲɪˈmʲja/", "мать" to "/matʲ/", "отец" to "/ɐˈtʲets/",
                "сестра" to "/sʲɪˈstra/", "брат" to "/brat/", "ребёнок" to "/rʲɪˈbʲɵnək/",
                "сын" to "/sɨn/", "дочь" to "/dotɕ/", "родители" to "/rɐˈdʲitʲɪlʲɪ/",
                "дедушка" to "/ˈdʲedʊʂkə/", "бабушка" to "/ˈbabʊʂkə/",
                "муж" to "/muʂ/", "жена" to "/ʐɨˈna/", "друг" to "/druk/"
            )
            "de" -> listOf(
                "Familie" to "/faˈmiːli̯ə/", "Mutter" to "/ˈmʊtɐ/", "Vater" to "/ˈfaːtɐ/",
                "Schwester" to "/ˈʃvɛstɐ/", "Bruder" to "/ˈbʁuːdɐ/", "Kind" to "/kɪnt/",
                "Sohn" to "/zoːn/", "Tochter" to "/ˈtɔxtɐ/", "Eltern" to "/ˈɛltɐn/",
                "Großvater" to "/ˈɡʁoːsˌfaːtɐ/", "Großmutter" to "/ˈɡʁoːsˌmʊtɐ/",
                "Ehemann" to "/ˈeːəˌman/", "Ehefrau" to "/ˈeːəˌfʁaʊ̯/", "Freund" to "/fʁɔɪ̯nt/"
            )
            "tr" -> listOf(
                "aile" to "/a.iˈle/", "anne" to "/anˈne/", "baba" to "/baˈba/",
                "kız kardeş" to "/kɯz kaɾˈdeʃ/", "erkek kardeş" to "/eɾˈcec kaɾˈdeʃ/", "çocuk" to "/tʃoˈdʒuk/",
                "oğul" to "/oˈuɫ/", "kız" to "/kɯz/", "ebeveynler" to "/ebevejnˈleɾ/",
                "dede" to "/deˈde/", "nine" to "/niˈne/",
                "koca" to "/koˈdʒa/", "eş" to "/eʃ/", "arkadaş" to "/aɾkaˈdaʃ/"
            )
            "es" -> listOf(
                "familia" to "/faˈmilja/", "madre" to "/ˈmaðɾe/", "padre" to "/ˈpaðɾe/",
                "hermana" to "/eɾˈmana/", "hermano" to "/eɾˈmano/", "niño" to "/ˈniɲo/",
                "hijo" to "/ˈixo/", "hija" to "/ˈixa/", "padres" to "/ˈpaðɾes/",
                "abuelo" to "/aˈβwelo/", "abuela" to "/aˈβwela/",
                "esposo" to "/esˈposo/", "esposa" to "/esˈposa/", "amigo" to "/aˈmiɣo/"
            )
            "fr" -> listOf(
                "famille" to "/fa.mij/", "mère" to "/mɛʁ/", "père" to "/pɛʁ/",
                "sœur" to "/sœʁ/", "frère" to "/fʁɛʁ/", "enfant" to "/ɑ̃.fɑ̃/",
                "fils" to "/fis/", "fille" to "/fij/", "parents" to "/pa.ʁɑ̃/",
                "grand-père" to "/ɡʁɑ̃.pɛʁ/", "grand-mère" to "/ɡʁɑ̃.mɛʁ/",
                "mari" to "/ma.ʁi/", "femme" to "/fam/", "ami" to "/a.mi/"
            )
            "it" -> listOf(
                "famiglia" to "/faˈmiʎʎa/", "madre" to "/ˈmadre/", "padre" to "/ˈpadre/",
                "sorella" to "/soˈrɛlla/", "fratello" to "/fraˈtɛllo/", "bambino" to "/bamˈbino/",
                "figlio" to "/ˈfiʎʎo/", "figlia" to "/ˈfiʎʎa/", "genitori" to "/dʒeniˈtori/",
                "nonno" to "/ˈnɔnno/", "nonna" to "/ˈnɔnna/",
                "marito" to "/maˈrito/", "moglie" to "/ˈmoʎʎe/", "amico" to "/aˈmiko/"
            )
            "el" -> listOf(
                "οικογένεια" to "/ikoˈʝenia/", "μητέρα" to "/miˈtera/", "πατέρας" to "/paˈteras/",
                "αδελφή" to "/aðelˈfi/", "αδελφός" to "/aðelˈfos/", "παιδί" to "/peˈði/",
                "γιος" to "/ʝos/", "κόρη" to "/ˈkori/", "γονείς" to "/ɣoˈnis/",
                "παππούς" to "/paˈpus/", "γιαγιά" to "/ʝaˈʝa/",
                "σύζυγος" to "/ˈsiziɣos/", "γυναίκα" to "/ʝiˈneka/", "φίλος" to "/ˈfilos/"
            )
            "ar" -> listOf(
                "عائلة" to "/ˈʕaːʔila/", "أم" to "/ʔumm/", "أب" to "/ʔab/",
                "أخت" to "/ʔuxt/", "أخ" to "/ʔax/", "طفل" to "/tˤifl/",
                "ابن" to "/ʔibn/", "ابنة" to "/ʔibna/", "والدان" to "/waːliˈdaːn/",
                "جد" to "/dʒadd/", "جدة" to "/ˈdʒadda/",
                "زوج" to "/zawdʒ/", "زوجة" to "/ˈzawdʒa/", "صديق" to "/sˤaˈdiːq/"
            )
            else -> rows.map { it.en to "" }
        }
        return rows.mapIndexed { idx, row ->
            val (word, ipa) = targets[idx]
            BriefingVocabItem(
                word = word,
                ipa = ipa,
                translationAz = row.az,
                grammarTag = "A1 noun",
                translationEn = row.en,
                translationRu = row.ru,
                translationDe = row.de
            )
        }
    }

    private fun buildCoreFamilyExercises(
        lang: LearningLanguage,
        vocab: List<BriefingVocabItem>,
        chapterId: String
    ): List<ExerciseItem> {
        val core = vocab.take(8)
        return core.mapIndexed { idx, item ->
            val distractors = vocab.filter { it.word != item.word }.map { it.word }.shuffled().take(3)
            val opts = (listOf(item.word) + distractors).distinct().shuffled()
            val exType = if (idx % 3 == 1) ExerciseType.LISTENING_SELECT else ExerciseType.MULTIPLE_CHOICE
            val promptMap = if (exType == ExerciseType.LISTENING_SELECT) {
                mapOf(
                    UiLanguage.AZ to "Səsi dinlə və düzgün sözü seç:",
                    UiLanguage.EN to "Listen and choose the matching word:",
                    UiLanguage.RU to "Прослушайте и выберите подходящее слово:",
                    UiLanguage.DE to "Höre zu und wähle das passende Wort:"
                )
            } else {
                mapOf(
                    UiLanguage.AZ to "\"${item.translationAz}\" sözünün qarşılığını seç:",
                    UiLanguage.EN to "Choose the match for \"${item.translationEn}\":",
                    UiLanguage.RU to "Выберите перевод для «${item.translationRu}»:",
                    UiLanguage.DE to "Wähle die Entsprechung für „${item.translationDe}“:"
                )
            }
            ExerciseItem(
                id = "${chapterId}_s1_fam_q$idx",
                type = exType,
                itemId = "${lang.code}_${item.word.lowercase()}",
                promptMap = promptMap,
                targetText = item.word,
                audioText = item.word,
                options = opts,
                correctAnswer = item.word,
                explanationMap = mapOf(
                    UiLanguage.AZ to "${item.word} — ${item.translationAz}",
                    UiLanguage.EN to "${item.word} — ${item.translationEn}",
                    UiLanguage.RU to "${item.word} — ${item.translationRu}",
                    UiLanguage.DE to "${item.word} — ${item.translationDe}"
                ),
                topic = "family",
                cefrLevel = "A1",
                mcqOptions = opts
            )
        }
    }

    internal fun parseChaptersFromReader(lang: LearningLanguage, bufferedReader: BufferedReader): List<CurriculumChapter> {
        val chaptersOrdered = mutableListOf<MutableChapterBuilder>()
        val chaptersById = HashMap<String, MutableChapterBuilder>(256)
        val subLessonsById = HashMap<String, MutableSubLessonBuilder>(2048)

        bufferedReader.use { reader ->
            reader.lineSequence().forEach { rawLine ->
                if (rawLine.isEmpty()) return@forEach
                val cols = rawLine.split('\t')
                when (cols.firstOrNull()) {
                    "CH" -> {
                        if (cols.size < 16) return@forEach
                        val chId = cols[1]
                        val cefr = CefrLevel.fromCode(cols[2])
                        val chNum = cols[3].toIntOrNull() ?: 1
                        val topic = cols[4]
                        val titleMap = multiUi(cols[5], cols[6], cols[7], cols[8])
                        val aiTitleMap = multiUi(cols[9], cols[10], cols[11], cols[12])
                        val aiStarter = cols[13]
                        val grammarId = cols[14].takeIf { it.isNotBlank() }
                        val videoId = cols[15].takeIf { it.isNotBlank() }
                        val scenario = RoleplayScenario(
                            id = "${chId}_si",
                            titleMap = aiTitleMap,
                            starterLine = mapOf(lang to aiStarter),
                            level = cefr
                        )
                        val builder = MutableChapterBuilder(
                            id = chId,
                            language = lang,
                            cefr = cefr,
                            chapterNum = chNum,
                            topic = topic,
                            titleMap = titleMap,
                            aiScenario = scenario,
                            grammarRuleId = grammarId,
                            videoLessonId = videoId
                        )
                        chaptersOrdered.add(builder)
                        chaptersById[chId] = builder
                    }

                    "SL" -> {
                        if (cols.size < 12) return@forEach
                        val lessonId = cols[1]
                        val chId = cols[2]
                        val cefr = CefrLevel.fromCode(cols[3])
                        val chNum = cols[4].toIntOrNull() ?: 1
                        val subIdx = cols[5].toIntOrNull() ?: 1
                        val kind = SubLessonKind.fromCode(cols[6])
                        val titleMap = multiUi(cols[7], cols[8], cols[9], cols[10])
                        val xp = cols[11].toIntOrNull() ?: 18
                        val sl = MutableSubLessonBuilder(
                            lessonId = lessonId,
                            chapterId = chId,
                            cefr = cefr,
                            chapterNum = chNum,
                            subIdx = subIdx,
                            kind = kind,
                            titleMap = titleMap,
                            xpReward = xp
                        )
                        chaptersById[chId]?.subLessons?.add(sl)
                        subLessonsById[lessonId] = sl
                    }

                    "LB" -> {
                        if (cols.size < 10) return@forEach
                        val lessonId = cols[1]
                        val targetSl = subLessonsById[lessonId] ?: return@forEach
                        val objMap = multiUi(cols[2], cols[3], cols[4], cols[5])
                        val gramAz = cols[6]
                        val readingTxt = cols[7]
                        val readingAz = cols[8]
                        val vocabItems = cols[9]
                            .split('|')
                            .filter { it.isNotBlank() }
                            .mapNotNull { entry ->
                                val parts = entry.split('~')
                                if (parts.size >= 3) {
                                    BriefingVocabItem(
                                        word = parts[0],
                                        ipa = parts[1],
                                        translationAz = parts[2],
                                        grammarTag = parts.getOrElse(3) { "" }
                                    )
                                } else null
                            }
                        targetSl.briefing = LessonBriefing(
                            objectiveMap = objMap,
                            grammarNoteAz = gramAz,
                            readingText = readingTxt,
                            readingTranslationAz = readingAz,
                            vocabulary = vocabItems
                        )
                    }

                    "EX" -> {
                        if (cols.size < 24) return@forEach
                        val lessonId = cols[1]
                        val targetSl = subLessonsById[lessonId] ?: return@forEach
                        val exId = cols[2]
                        val type = runCatching { ExerciseType.valueOf(cols[3]) }
                            .getOrDefault(ExerciseType.MULTIPLE_CHOICE)
                        val itemId = cols[4]
                        val promptMap = multiUi(cols[5], cols[6], cols[7], cols[8])
                        val targetText = cols[9]
                        val audioText = cols[10]
                        val rawOptions = cols[11].split('|').filter { it.isNotBlank() }
                        val correctAnswer = cols[12]
                        val explMap = multiUi(cols[13], cols[14], cols[15], cols[16])
                        val topic = cols[17]
                        val cefrCode = cols[18]
                        val mcqOpts = cols[19].split('|').filter { it.isNotBlank() }
                        val mcqPrompt = multiUi(cols[20], cols[21], cols[22], cols[23])

                        val finalOptions = when (type) {
                            ExerciseType.SENTENCE_ORDER, ExerciseType.WORD_MATCHING -> rawOptions
                            else -> if (correctAnswer in rawOptions) rawOptions else (listOf(correctAnswer) + rawOptions).distinct()
                        }

                        targetSl.exercises.add(
                            ExerciseItem(
                                id = exId,
                                type = type,
                                itemId = itemId,
                                promptMap = promptMap,
                                targetText = targetText,
                                audioText = audioText,
                                options = finalOptions,
                                correctAnswer = correctAnswer,
                                explanationMap = explMap,
                                topic = topic,
                                cefrLevel = cefrCode,
                                mcqOptions = mcqOpts.ifEmpty { finalOptions },
                                mcqPromptMap = mcqPrompt
                            )
                        )
                    }
                }
            }
        }

        var globalOrder = 0
        return chaptersOrdered.map { ch ->
            val lessons = ch.subLessons.map { sl ->
                val curOrder = globalOrder++
                CurriculumLesson(
                    id = sl.lessonId,
                    language = ch.language,
                    cefrLevel = sl.cefr,
                    orderIndex = curOrder,
                    titleMap = sl.titleMap,
                    topic = ch.topic,
                    xpReward = sl.xpReward,
                    exercises = sl.exercises.toList(),
                    grammarRuleId = if (sl.kind == SubLessonKind.GRAMMAR || sl.kind == SubLessonKind.GRAMMAR_PRACTICE) ch.grammarRuleId else null,
                    videoLessonId = if (sl.subIdx == 1) ch.videoLessonId else null,
                    chapterId = ch.id,
                    chapterNumber = ch.chapterNum,
                    subLessonIndex = sl.subIdx,
                    subLessonKind = sl.kind,
                    briefing = sl.briefing
                )
            }
            CurriculumChapter(
                id = ch.id,
                language = ch.language,
                cefrLevel = ch.cefr,
                chapterNumber = ch.chapterNum,
                topic = ch.topic,
                titleMap = ch.titleMap,
                aiScenario = ch.aiScenario,
                grammarRuleId = ch.grammarRuleId,
                videoLessonId = ch.videoLessonId,
                lessons = lessons
            )
        }
    }

    fun getChaptersForLanguage(lang: LearningLanguage): List<CurriculumChapter> {
        chaptersCache[lang]?.takeIf { it.isNotEmpty() }?.let { return it }
        synchronized(this) {
            chaptersCache[lang]?.takeIf { it.isNotEmpty() }?.let { return it }
            val loaded = runCatching { loadChaptersFromAsset(lang) }
                .map { raw -> com.example.domain.InLessonGrammarInjector.injectIntoChapters(lang, raw) }
                .onFailure { Log.e("CurriculumCatalog", "Error loading curriculum for ${lang.code}", it) }
                .getOrDefault(emptyList())
            if (loaded.isNotEmpty()) {
                chaptersCache[lang] = loaded
            }
            return loaded
        }
    }

    fun getChaptersForLevel(lang: LearningLanguage, cefr: CefrLevel): List<CurriculumChapter> =
        getChaptersForLanguage(lang).filter { it.cefrLevel == cefr }

    fun getLessonsForLanguage(lang: LearningLanguage): List<CurriculumLesson> =
        getChaptersForLanguage(lang).flatMap { it.lessons }

    fun getCheckpointsForLevel(lang: LearningLanguage, cefr: CefrLevel): List<CheckpointInfo> {
        val total = getChaptersForLevel(lang, cefr).size
        val result = mutableListOf<CheckpointInfo>()
        var cpNum = 1
        var start = 1
        while (start <= total) {
            val end = (start + CHECKPOINT_CHAPTER_INTERVAL - 1).coerceAtMost(total)
            result.add(
                CheckpointInfo(
                    id = "${lang.code}_${cefr.code.lowercase()}_cp$cpNum",
                    checkpointNumber = cpNum,
                    startChapter = start,
                    endChapter = end,
                    cefrLevel = cefr
                )
            )
            cpNum++
            start = end + 1
        }
        return result
    }

    fun buildCheckpointQuiz(
        lang: LearningLanguage,
        cefr: CefrLevel,
        checkpointNumber: Int,
        @Suppress("UNUSED_PARAMETER") uiLang: UiLanguage = UiLanguage.AZ
    ): List<ExerciseItem> {
        val startCh = (checkpointNumber - 1) * CHECKPOINT_CHAPTER_INTERVAL + 1
        val endCh = startCh + CHECKPOINT_CHAPTER_INTERVAL - 1
        val targetChapters = getChaptersForLevel(lang, cefr)
            .filter { it.chapterNumber in startCh..endCh }
        if (targetChapters.isEmpty()) return emptyList()

        val allPool = targetChapters.flatMap { ch -> ch.lessons.flatMap { it.exercises } }
        val picked = mutableListOf<ExerciseItem>()
        val usedIds = HashSet<String>()

        // Pick evenly across chapters in the checkpoint block
        var round = 0
        while (picked.size < CHECKPOINT_QUESTION_COUNT && round < 10) {
            var added = false
            for (ch in targetChapters) {
                if (picked.size >= CHECKPOINT_QUESTION_COUNT) break
                val chEx = ch.lessons
                    .sortedByDescending { it.subLessonKind == SubLessonKind.CHAPTER_TEST || it.subLessonKind == SubLessonKind.GRAMMAR }
                    .flatMap { it.exercises }
                    .filter { it.id !in usedIds }
                val cand = chEx.getOrNull(round) ?: chEx.firstOrNull()
                if (cand != null) {
                    usedIds.add(cand.id)
                    picked.add(cand)
                    added = true
                }
            }
            if (!added) break
            round++
        }

        return picked.shuffled().take(CHECKPOINT_QUESTION_COUNT).mapIndexed { idx, ex ->
            toSpeedQuizExercise(
                ex = ex.copy(id = "cp_${lang.code}_${cefr.code}_${checkpointNumber}_q${idx + 1}"),
                sameLevelDistractorPool = allPool,
                fallbackPool = allPool
            )
        }
    }

    fun buildWeakTopicsDrill(
        lang: LearningLanguage,
        cefr: CefrLevel,
        weakTopics: List<String>,
        @Suppress("UNUSED_PARAMETER") uiLang: UiLanguage = UiLanguage.AZ
    ): List<ExerciseItem> {
        val levelChapters = getChaptersForLevel(lang, cefr)
        val allPool = levelChapters.flatMap { ch -> ch.lessons.flatMap { it.exercises } }
        if (allPool.isEmpty()) return emptyList()
        val topicSet = weakTopics.map { it.lowercase().trim() }.filter { it.isNotBlank() }.toSet()
        val matching = allPool.filter { it.topic.lowercase() in topicSet }
            .ifEmpty { allPool }
            .distinctBy { it.itemId }
            .shuffled()
            .take(10)
        return matching.mapIndexed { idx, ex ->
            toSpeedQuizExercise(
                ex = ex.copy(id = "weak_${lang.code}_${cefr.code}_q${idx + 1}"),
                sameLevelDistractorPool = allPool,
                fallbackPool = allPool
            )
        }
    }

    fun buildPlacementQuestions(lang: LearningLanguage): List<ExerciseItem> {
        val chaptersByLevel = getChaptersForLanguage(lang).groupBy { it.cefrLevel }
        val result = mutableListOf<ExerciseItem>()
        CefrLevel.entries.forEach { lvl ->
            val levelChapters = chaptersByLevel[lvl].orEmpty()
            val levelPool = levelChapters.flatMap { ch ->
                ch.lessons.filter { it.subLessonKind == SubLessonKind.VOCABULARY || it.subLessonKind == SubLessonKind.GRAMMAR }
                    .flatMap { it.exercises }
            }
            val pickCount = if (lvl.index <= 3) 2 else 1
            val picked = levelPool.take(pickCount).mapIndexed { idx, ex ->
                toSpeedQuizExercise(
                    ex = ex.copy(id = "${lang.code}_place_${lvl.code}_$idx"),
                    sameLevelDistractorPool = levelPool,
                    fallbackPool = levelPool
                )
            }
            result.addAll(picked)
        }
        return result.take(10)
    }

    fun evaluatePlacementLevel(correctCount: Int, total: Int): CefrLevel {
        val ratio = if (total <= 0) 0f else correctCount.toFloat() / total.toFloat()
        return when {
            ratio >= 0.90f -> CefrLevel.C2
            ratio >= 0.78f -> CefrLevel.C1
            ratio >= 0.65f -> CefrLevel.B2
            ratio >= 0.48f -> CefrLevel.B1
            ratio >= 0.28f -> CefrLevel.A2
            else -> CefrLevel.A1
        }
    }

    fun computeCurrentScope(
        lang: LearningLanguage,
        selectedCefr: CefrLevel,
        progress: LanguageProgressEntity
    ): QuizScopeInfo {
        val maxUnlocked = CefrLevel.fromIndex(progress.highestUnlockedIndex)
        val effectiveCefr = if (selectedCefr.index > maxUnlocked.index) maxUnlocked else selectedCefr
        val completedIds = progress.completedLessonIdsCsv
            .split(",")
            .filter { it.isNotBlank() }
            .toSet()

        val allChapters = getChaptersForLanguage(lang)
        val levelChapters = allChapters.filter { it.cefrLevel == effectiveCefr }
        val totalChapters = levelChapters.size.coerceAtLeast(1)

        val (frontierIdx, allCompleted) = if (effectiveCefr.index < maxUnlocked.index) {
            levelChapters.lastIndex.coerceAtLeast(0) to true
        } else {
            val firstUncompleted = levelChapters.indexOfFirst { !it.isCompleted(completedIds) }
            if (firstUncompleted == -1) {
                levelChapters.lastIndex.coerceAtLeast(0) to levelChapters.isNotEmpty()
            } else {
                firstUncompleted to false
            }
        }

        val allowedCurrentChapters = if (levelChapters.isEmpty()) {
            emptyList()
        } else {
            levelChapters.subList(0, frontierIdx + 1)
        }
        val priorChapters = allChapters.filter { it.cefrLevel.index < effectiveCefr.index }

        val allowedLessons = (priorChapters + allowedCurrentChapters).flatMap { it.lessons }

        return QuizScopeInfo(
            effectiveCefr = effectiveCefr,
            frontierUnitNumber = (frontierIdx + 1).coerceAtLeast(1),
            totalUnitsInLevel = totalChapters,
            allowedLessons = allowedLessons,
            isAllLevelLessonsCompleted = allCompleted
        )
    }

    private fun toSpeedQuizExercise(
        ex: ExerciseItem,
        sameLevelDistractorPool: List<ExerciseItem>,
        fallbackPool: List<ExerciseItem>
    ): ExerciseItem {
        val needsConversion = ex.type == ExerciseType.SPELLING_INPUT ||
            ex.type == ExerciseType.SENTENCE_ORDER ||
            ex.type == ExerciseType.SPEAKING_REPEAT ||
            ex.type == ExerciseType.WORD_MATCHING ||
            ex.type == ExerciseType.DICTATION ||
            ex.type == ExerciseType.SHORT_WRITING

        val resolvedCorrect = if (ex.type == ExerciseType.WORD_MATCHING && ex.correctAnswer.contains('=')) {
            ex.correctAnswer.substringBefore('=').trim()
        } else {
            ex.correctAnswer.trim()
        }

        val rawChoices = ex.mcqOptions.ifEmpty {
            if (ex.type != ExerciseType.SENTENCE_ORDER && ex.type != ExerciseType.WORD_MATCHING) {
                ex.options
            } else {
                listOf(resolvedCorrect)
            }
        }

        val seenLower = HashSet<String>()
        val distinctChoices = mutableListOf<String>()
        fun addUnique(raw: String) {
            val cleaned = raw.trim()
            if (cleaned.isEmpty()) return
            val key = cleaned.lowercase(java.util.Locale.ROOT)
            if (seenLower.add(key)) distinctChoices.add(cleaned)
        }

        // Always keep resolvedCorrect with exact spelling inside choices
        if (resolvedCorrect.isNotEmpty()) addUnique(resolvedCorrect)
        rawChoices.forEach { if (!it.contains('=')) addUnique(it) }

        if (ex.type != ExerciseType.TRUE_FALSE && distinctChoices.size < 4) {
            val isSentence = resolvedCorrect.count { it == ' ' } >= 3
            val candidates = (sameLevelDistractorPool + fallbackPool)
                .map { it.correctAnswer.trim() }
                .filter { cand ->
                    cand.isNotEmpty() &&
                        !cand.contains('=') &&
                        !cand.equals(resolvedCorrect, ignoreCase = true) &&
                        ((cand.count { it == ' ' } >= 3) == isSentence)
                }
            for (cand in candidates) {
                if (distinctChoices.size >= 4) break
                addUnique(cand)
            }
            if (distinctChoices.size < 4) {
                (sameLevelDistractorPool + fallbackPool)
                    .map { it.correctAnswer.trim() }
                    .filter { it.isNotEmpty() && !it.contains('=') }
                    .forEach { cand ->
                        if (distinctChoices.size >= 4) return@forEach
                        addUnique(cand)
                    }
            }
        }

        val resolvedType = if (needsConversion) ExerciseType.MULTIPLE_CHOICE else ex.type
        val resolvedPromptMap = when {
            needsConversion && ex.mcqPromptMap.isNotEmpty() -> ex.mcqPromptMap
            needsConversion && ex.type == ExerciseType.SPELLING_INPUT -> UiLanguage.entries.associateWith { ui ->
                when (ui) {
                    UiLanguage.AZ -> "Düzgün yazılışı olan variantı seç:"
                    UiLanguage.EN -> "Choose the correctly spelled option:"
                    UiLanguage.RU -> "Выберите правильный вариант написания:"
                    UiLanguage.DE -> "Wähle die richtig geschriebene Option:"
                    UiLanguage.TR -> "Doğru yazılmış seçeneği seç:"
                    UiLanguage.FR -> "Choisissez la bonne orthographe :"
                    UiLanguage.ES -> "Elige la opción bien escrita:"
                    UiLanguage.IT -> "Scegli l'opzione scritta correttamente:"
                }
            }
            needsConversion && ex.type == ExerciseType.DICTATION -> UiLanguage.entries.associateWith { ui ->
                com.example.i18n.UiLocalizer.promptListenSelect(ui)
            }
            needsConversion -> UiLanguage.entries.associateWith { ui ->
                when (ui) {
                    UiLanguage.AZ -> "Uyğun düzgün cavabı seç:"
                    UiLanguage.EN -> "Choose the best matching answer:"
                    UiLanguage.RU -> "Выберите подходящий ответ:"
                    UiLanguage.DE -> "Wähle die passende Antwort:"
                    UiLanguage.TR -> "En uygun cevabı seç:"
                    UiLanguage.FR -> "Choisissez la bonne réponse :"
                    UiLanguage.ES -> "Elige la respuesta correcta:"
                    UiLanguage.IT -> "Scegli la risposta corretta:"
                }
            }
            else -> ex.promptMap
        }
        val finalOptions = if (ex.type == ExerciseType.TRUE_FALSE) {
            distinctChoices
        } else {
            distinctChoices.take(4).toMutableList().also { list ->
                if (list.none { it.equals(resolvedCorrect, ignoreCase = true) } && resolvedCorrect.isNotEmpty()) {
                    if (list.size >= 4) list[0] = resolvedCorrect else list.add(resolvedCorrect)
                }
            }.shuffled()
        }

        return ex.copy(
            type = resolvedType,
            promptMap = resolvedPromptMap,
            correctAnswer = resolvedCorrect,
            options = finalOptions,
            audioText = if (ex.type == ExerciseType.LISTENING_SELECT || ex.type == ExerciseType.DICTATION) ex.audioText else ""
        )
    }

    /**
     * Builds the comprehensive 50-question CEFR Advancement Exam spanning ALL chapters of [cefr].
     * Balances Vocabulary, Grammar, Listening, Reading, Dialogue & Error Correction across every chapter.
     */
    fun buildCefrAdvancementExam(
        lang: LearningLanguage,
        cefr: CefrLevel,
        @Suppress("UNUSED_PARAMETER") uiLang: UiLanguage = UiLanguage.AZ
    ): List<ExerciseItem> {
        val levelChapters = getChaptersForLevel(lang, cefr)
        if (levelChapters.isEmpty()) return emptyList()

        val allLevelExercises = levelChapters.flatMap { ch ->
            ch.lessons.flatMap { it.exercises }
        }
        if (allLevelExercises.isEmpty()) return emptyList()

        val chapterQueues = levelChapters.map { ch ->
            val testEx = ch.lessons.filter { it.subLessonKind == SubLessonKind.CHAPTER_TEST }.flatMap { it.exercises }.shuffled()
            val gramEx = ch.lessons.filter { it.subLessonKind == SubLessonKind.GRAMMAR || it.subLessonKind == SubLessonKind.GRAMMAR_PRACTICE }.flatMap { it.exercises }.shuffled()
            val readEx = ch.lessons.filter { it.subLessonKind == SubLessonKind.READING || it.subLessonKind == SubLessonKind.DIALOGUE }.flatMap { it.exercises }.shuffled()
            val listEx = ch.lessons.filter { it.subLessonKind == SubLessonKind.LISTENING }.flatMap { it.exercises }.shuffled()
            val vocabEx = ch.lessons.filter { it.subLessonKind == SubLessonKind.VOCABULARY || it.subLessonKind == SubLessonKind.VOCAB_IN_CONTEXT }.flatMap { it.exercises }.shuffled()
            val fluEx = ch.lessons.filter { it.subLessonKind == SubLessonKind.FLUENCY || it.subLessonKind == SubLessonKind.WRITING }.flatMap { it.exercises }.shuffled()
            ArrayDeque((testEx + gramEx + readEx + listEx + vocabEx + fluEx).distinctBy { it.id })
        }

        val picked = mutableListOf<ExerciseItem>()
        val usedSignatures = HashSet<String>(64)
        val usedIds = HashSet<String>(64)

        var progressMade = true
        while (picked.size < CEFR_ADVANCEMENT_EXAM_QUESTION_COUNT && progressMade) {
            progressMade = false
            for (q in chapterQueues) {
                if (picked.size >= CEFR_ADVANCEMENT_EXAM_QUESTION_COUNT) break
                while (q.isNotEmpty()) {
                    val candidate = q.removeFirst()
                    val sig = "${candidate.correctAnswer.lowercase()}::${candidate.prompt(UiLanguage.EN)}"
                    if (candidate.id !in usedIds && sig !in usedSignatures) {
                        usedIds.add(candidate.id)
                        usedSignatures.add(sig)
                        picked.add(candidate)
                        progressMade = true
                        break
                    }
                }
            }
        }

        if (picked.size < CEFR_ADVANCEMENT_EXAM_QUESTION_COUNT) {
            for (ex in allLevelExercises.shuffled()) {
                if (picked.size >= CEFR_ADVANCEMENT_EXAM_QUESTION_COUNT) break
                if (ex.id !in usedIds) {
                    usedIds.add(ex.id)
                    picked.add(ex)
                }
            }
        }

        return picked
            .shuffled()
            .take(CEFR_ADVANCEMENT_EXAM_QUESTION_COUNT)
            .mapIndexed { idx, ex ->
                toSpeedQuizExercise(
                    ex = ex.copy(id = "cefr_exam_${lang.code}_${cefr.code}_q${idx + 1}"),
                    sameLevelDistractorPool = allLevelExercises,
                    fallbackPool = allLevelExercises
                )
            }
    }

    fun buildScopedQuiz(
        lang: LearningLanguage,
        uiLang: UiLanguage,
        mode: String, // "quick", "daily", "vocab", "mistakes", "adaptive", "exam"
        selectedCefr: CefrLevel,
        progress: LanguageProgressEntity,
        memoryRecords: List<MemoryRecordEntity>,
        openMistakes: List<MistakeEntity>
    ): List<ExerciseItem> {
        val scope = computeCurrentScope(lang, selectedCefr, progress)

        if (mode == "exam") {
            return buildCefrAdvancementExam(lang, scope.effectiveCefr, uiLang)
        }

        val allowedLessons = scope.allowedLessons
        val currentLevelLessons = allowedLessons.filter { it.cefrLevel == scope.effectiveCefr }
        val priorLevelLessons = allowedLessons.filter { it.cefrLevel.index < scope.effectiveCefr.index }

        val currentExercises = currentLevelLessons.flatMap { it.exercises }
        val priorExercises = priorLevelLessons.flatMap { it.exercises }
        val allAllowedExercises = currentExercises + priorExercises
        if (allAllowedExercises.isEmpty()) return emptyList()

        val count = when (mode) {
            "quick" -> 6
            else -> 10
        }

        val memoryByItemId = memoryRecords
            .filter { it.language == lang.code }
            .associateBy { it.itemId }
        val langMistakes = openMistakes.filter { it.language == lang.code }
        val mistakeItemIds = langMistakes.map { it.itemId }.toSet()

        if (mode == "mistakes") {
            val allowedByItemId = allAllowedExercises.associateBy { it.itemId }
            val byRound = linkedMapOf<com.example.domain.ReviewStage, MutableList<ExerciseItem>>()
            com.example.domain.ReviewStage.FULL_WORD_STAGES.forEach { byRound[it] = mutableListOf() }

            langMistakes.filter { !it.resolved }.forEachIndexed { idx, m ->
                val matchedEx = allowedByItemId[m.itemId]
                val rawTarget = matchedEx?.targetText?.takeIf {
                    it.isNotBlank() && !it.contains("___") && it.length <= 42
                } ?: matchedEx?.correctAnswer?.takeIf {
                    it.isNotBlank() && !it.contains("___") && it.length <= 42
                } ?: m.correctAnswer
                val hasAudio = (matchedEx?.audioText?.isNotBlank() == true) || rawTarget.isNotBlank()
                val reqStages = com.example.domain.ReviewMasteryEngine.requiredStages(m, hasAudio)
                val remStages = com.example.domain.ReviewMasteryEngine.remainingStages(m, hasAudio)
                val distractorSource = matchedEx?.let { ex ->
                    allAllowedExercises.filter { it.cefrLevel == ex.cefrLevel }.ifEmpty { allAllowedExercises }
                } ?: allAllowedExercises
                val transPool = distractorSource
                    .map { it.correctAnswer.trim() }
                    .filter { it.isNotBlank() && !it.equals(m.correctAnswer, ignoreCase = true) }
                    .distinct()
                val targetPool = distractorSource
                    .map { it.targetText.trim() }
                    .filter { it.isNotBlank() && it.length <= 42 && !it.contains("___") && !it.equals(rawTarget, ignoreCase = true) }
                    .distinct()

                val isWordLike = matchedEx != null &&
                    rawTarget.isNotBlank() &&
                    rawTarget.split(Regex("\\s+")).size <= 5 &&
                    !rawTarget.equals(m.correctAnswer, ignoreCase = true)
                val audioForWord = matchedEx?.audioText?.takeIf { it.isNotBlank() } ?: rawTarget

                remStages.forEach { stage ->
                    val stageIdx = reqStages.indexOf(stage) + 1
                    val totalStages = reqStages.size
                    val baseId = "mistake_${m.itemId}_${stage.key}_$idx"
                    val ex = when (stage) {
                        com.example.domain.ReviewStage.VOCAB_MEANING -> {
                            if (matchedEx != null) {
                                val base = toSpeedQuizExercise(
                                    ex = matchedEx,
                                    sameLevelDistractorPool = distractorSource,
                                    fallbackPool = allAllowedExercises
                                )
                                base.copy(
                                    id = baseId,
                                    itemId = m.itemId,
                                    promptMap = UiLanguage.entries.associateWith { ui ->
                                        "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${base.prompt(ui)}"
                                    },
                                    reviewStageKey = stage.key
                                )
                            } else {
                                val opts = (listOf(m.correctAnswer) + transPool.shuffled().take(3)).distinct().shuffled()
                                ExerciseItem(
                                    id = baseId,
                                    type = ExerciseType.MULTIPLE_CHOICE,
                                    itemId = m.itemId,
                                    promptMap = UiLanguage.entries.associateWith { ui ->
                                        "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${m.questionText.ifBlank { m.correctAnswer }}"
                                    },
                                    targetText = m.correctAnswer,
                                    audioText = audioForWord,
                                    options = opts,
                                    correctAnswer = m.correctAnswer,
                                    explanationMap = UiLanguage.entries.associateWith { m.explanation.ifBlank { m.correctAnswer } },
                                    topic = "review",
                                    cefrLevel = scope.effectiveCefr.code,
                                    reviewStageKey = stage.key
                                )
                            }
                        }
                        com.example.domain.ReviewStage.FIND_WORD -> {
                            if (isWordLike) {
                                val opts = (listOf(rawTarget) + targetPool.shuffled().take(3)).distinct().shuffled()
                                ExerciseItem(
                                    id = baseId,
                                    type = ExerciseType.MULTIPLE_CHOICE,
                                    itemId = m.itemId,
                                    promptMap = UiLanguage.entries.associateWith { ui ->
                                        "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${com.example.i18n.UiLocalizer.promptChooseWord(m.correctAnswer, ui)}"
                                    },
                                    targetText = m.correctAnswer,
                                    audioText = audioForWord,
                                    options = opts,
                                    correctAnswer = rawTarget,
                                    explanationMap = UiLanguage.entries.associateWith { "$rawTarget — ${m.correctAnswer}" },
                                    topic = matchedEx?.topic ?: "review",
                                    cefrLevel = matchedEx?.cefrLevel ?: scope.effectiveCefr.code,
                                    reviewStageKey = stage.key
                                )
                            } else {
                                val opts = (listOf(m.correctAnswer) + transPool.shuffled().take(3)).distinct().shuffled()
                                ExerciseItem(
                                    id = baseId,
                                    type = ExerciseType.MULTIPLE_CHOICE,
                                    itemId = m.itemId,
                                    promptMap = UiLanguage.entries.associateWith { ui ->
                                        "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${matchedEx?.prompt(ui) ?: m.questionText}"
                                    },
                                    targetText = rawTarget,
                                    audioText = audioForWord,
                                    options = opts,
                                    correctAnswer = m.correctAnswer,
                                    explanationMap = UiLanguage.entries.associateWith { m.explanation.ifBlank { m.correctAnswer } },
                                    topic = matchedEx?.topic ?: "review",
                                    cefrLevel = matchedEx?.cefrLevel ?: scope.effectiveCefr.code,
                                    reviewStageKey = stage.key
                                )
                            }
                        }
                        com.example.domain.ReviewStage.LISTENING -> {
                            val opts = (listOf(m.correctAnswer) + transPool.shuffled().take(3)).distinct().shuffled()
                            ExerciseItem(
                                id = baseId,
                                type = ExerciseType.LISTENING_SELECT,
                                itemId = m.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${com.example.i18n.UiLocalizer.promptListenSelect(ui)}"
                                },
                                targetText = rawTarget,
                                audioText = audioForWord,
                                options = opts,
                                correctAnswer = m.correctAnswer,
                                explanationMap = UiLanguage.entries.associateWith { m.explanation.ifBlank { "$rawTarget — ${m.correctAnswer}" } },
                                topic = matchedEx?.topic ?: "review",
                                cefrLevel = matchedEx?.cefrLevel ?: scope.effectiveCefr.code,
                                reviewStageKey = stage.key
                            )
                        }
                        com.example.domain.ReviewStage.SPELLING -> {
                            val words = rawTarget.split(Regex("\\s+")).filter { it.isNotBlank() }
                            if (words.size >= 3) {
                                ExerciseItem(
                                    id = baseId,
                                    type = ExerciseType.SENTENCE_ORDER,
                                    itemId = m.itemId,
                                    promptMap = UiLanguage.entries.associateWith { ui ->
                                        "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${m.questionText.ifBlank { m.correctAnswer }}"
                                    },
                                    targetText = m.correctAnswer,
                                    audioText = audioForWord,
                                    options = words.shuffled(),
                                    correctAnswer = words.joinToString(" "),
                                    explanationMap = UiLanguage.entries.associateWith { m.explanation.ifBlank { rawTarget } },
                                    topic = matchedEx?.topic ?: "review",
                                    cefrLevel = matchedEx?.cefrLevel ?: scope.effectiveCefr.code,
                                    reviewStageKey = stage.key
                                )
                            } else {
                                val targetToSpell = if (rawTarget.isNotBlank()) rawTarget else m.correctAnswer
                                val masked = buildString {
                                    targetToSpell.forEachIndexed { cIdx, ch ->
                                        if (!ch.isLetter() || cIdx == 0 || cIdx == targetToSpell.lastIndex) append(ch)
                                        else if (cIdx % 2 == 1) append('_')
                                        else append(ch)
                                    }
                                }
                                ExerciseItem(
                                    id = baseId,
                                    type = ExerciseType.SPELLING_INPUT,
                                    itemId = m.itemId,
                                    promptMap = UiLanguage.entries.associateWith { ui ->
                                        "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${com.example.i18n.UiLocalizer.promptCompleteWord(masked, m.correctAnswer, ui)}"
                                    },
                                    targetText = masked,
                                    audioText = audioForWord,
                                    options = emptyList(),
                                    correctAnswer = targetToSpell,
                                    explanationMap = UiLanguage.entries.associateWith { m.explanation.ifBlank { "$targetToSpell — ${m.correctAnswer}" } },
                                    topic = matchedEx?.topic ?: "review",
                                    cefrLevel = matchedEx?.cefrLevel ?: scope.effectiveCefr.code,
                                    reviewStageKey = stage.key
                                )
                            }
                        }
                        com.example.domain.ReviewStage.DICTATION -> {
                            val targetToType = if (rawTarget.isNotBlank()) rawTarget else m.correctAnswer
                            ExerciseItem(
                                id = baseId,
                                type = ExerciseType.DICTATION,
                                itemId = m.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${com.example.i18n.UiLocalizer.promptListenWrite(m.correctAnswer, ui)}"
                                },
                                targetText = "",
                                audioText = audioForWord,
                                options = emptyList(),
                                correctAnswer = targetToType,
                                explanationMap = UiLanguage.entries.associateWith { m.explanation.ifBlank { "$targetToType — ${m.correctAnswer}" } },
                                topic = matchedEx?.topic ?: "review",
                                cefrLevel = matchedEx?.cefrLevel ?: scope.effectiveCefr.code,
                                reviewStageKey = stage.key
                            )
                        }
                    }
                    byRound[stage]?.add(ex)
                }
            }

            val interleaved = byRound.values.flatten()
            if (interleaved.isNotEmpty()) {
                return interleaved.take(25)
            }
            val weakest = allAllowedExercises
                .distinctBy { it.itemId }
                .sortedBy { memoryByItemId[it.itemId]?.strength ?: 45 }
                .take(count)
            return weakest.map { ex ->
                toSpeedQuizExercise(
                    ex = ex,
                    sameLevelDistractorPool = allAllowedExercises.filter { it.cefrLevel == ex.cefrLevel },
                    fallbackPool = allAllowedExercises
                )
            }
        }

        val frontierChapterLessons = currentLevelLessons.filter { it.chapterNumber == scope.frontierUnitNumber }
        val frontierExercises = frontierChapterLessons.flatMap { it.exercises }
        val earlierCurrentExercises = currentLevelLessons
            .filter { it.chapterNumber < scope.frontierUnitNumber }
            .flatMap { it.exercises }

        val speedQuizFriendlyTypes = setOf(
            ExerciseType.MULTIPLE_CHOICE,
            ExerciseType.GRAMMAR_FILL,
            ExerciseType.CORRECT_MISTAKE,
            ExerciseType.READING_COMPREHENSION,
            ExerciseType.DIALOGUE_COMPLETION,
            ExerciseType.SITUATION_RESPONSE,
            ExerciseType.TRUE_FALSE,
            ExerciseType.LISTENING_SELECT
        )
        fun preferQuizReady(list: List<ExerciseItem>): List<ExerciseItem> {
            val filtered = list.filter { it.type != ExerciseType.SHORT_WRITING }
            val ready = filtered.filter { it.type in speedQuizFriendlyTypes || it.mcqOptions.size >= 2 }
            return ready.ifEmpty { filtered }.ifEmpty { list }
        }

        val chosenRaw: List<ExerciseItem> = when (mode) {
            "adaptive" -> {
                preferQuizReady(allAllowedExercises)
                    .sortedWith(
                        compareByDescending<ExerciseItem> { it.itemId in mistakeItemIds }
                            .thenBy { memoryByItemId[it.itemId]?.strength ?: 35 }
                            .thenByDescending { it.cefrLevel == scope.effectiveCefr.code }
                    )
                    .distinctBy { it.itemId }
                    .take(count)
            }

            "vocab" -> {
                val vocabCurrent = preferQuizReady(currentExercises.filter { it.type != ExerciseType.GRAMMAR_FILL })
                val vocabPrior = preferQuizReady(priorExercises.filter { it.type != ExerciseType.GRAMMAR_FILL })
                val combined = (vocabCurrent.shuffled() + vocabPrior.shuffled())
                    .ifEmpty { preferQuizReady(allAllowedExercises).shuffled() }
                combined.distinctBy { it.itemId }.take(count)
            }

            "quick" -> {
                val fromFrontier = preferQuizReady(frontierExercises).shuffled().distinctBy { it.itemId }.take(3)
                val fromEarlier = preferQuizReady(earlierCurrentExercises + priorExercises).shuffled()
                (fromFrontier + fromEarlier).distinctBy { it.itemId }.take(count)
            }

            else -> { // "daily"
                val fromFrontier = preferQuizReady(frontierExercises).shuffled().distinctBy { it.itemId }.take(4)
                val fromCurrentEarlier = preferQuizReady(earlierCurrentExercises).shuffled().distinctBy { it.itemId }.take(4)
                val fromAll = preferQuizReady(allAllowedExercises).shuffled()
                (fromFrontier + fromCurrentEarlier + fromAll).distinctBy { it.itemId }.take(count)
            }
        }

        return chosenRaw.mapIndexed { idx, ex ->
            toSpeedQuizExercise(
                ex = ex.copy(id = "scoped_${mode}_${scope.effectiveCefr.code}_$idx"),
                sameLevelDistractorPool = allAllowedExercises.filter { it.cefrLevel == ex.cefrLevel },
                fallbackPool = allAllowedExercises
            )
        }
    }

    fun buildDynamicQuiz(
        lang: LearningLanguage,
        uiLang: UiLanguage,
        mode: String,
        targetCefr: CefrLevel,
        vocabPool: List<VocabEntity>,
        openMistakes: List<MistakeEntity>
    ): List<ExerciseItem> {
        val cleanVocabPool = vocabPool.filter { v ->
            if (v.language != lang.code) return@filter false
            val w = v.word.trim()
            if (w.isBlank()) return@filter false
            val scriptOk = when (lang) {
                LearningLanguage.RU -> w.any { it in '\u0400'..'\u04FF' } && !w.any { it in 'A'..'Z' || it in 'a'..'z' }
                LearningLanguage.EL -> w.any { it in '\u0370'..'\u03FF' || it in '\u1F00'..'\u1FFF' }
                LearningLanguage.AR -> w.any { it in '\u0600'..'\u06FF' } && !w.any { it in 'A'..'Z' || it in 'a'..'z' || it in '\u0400'..'\u04FF' }
                LearningLanguage.EN,
                LearningLanguage.DE,
                LearningLanguage.TR,
                LearningLanguage.ES,
                LearningLanguage.IT,
                LearningLanguage.FR -> !w.any { it in '\u0400'..'\u04FF' || it in '\u0600'..'\u06FF' }
            }
            if (!scriptOk) return@filter false
            val trans = when (uiLang) {
                UiLanguage.AZ, UiLanguage.TR -> v.translationAz
                UiLanguage.EN, UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> v.translationEn.ifBlank { v.translationAz }
                UiLanguage.RU -> v.translationRu.ifBlank { v.translationAz }
                UiLanguage.DE -> v.translationDe.ifBlank { v.translationAz }
            }.trim()
            if (trans.isBlank() || trans.equals(w, ignoreCase = true)) return@filter false
            if (uiLang == UiLanguage.AZ && v.translationAz.equals(v.translationEn, ignoreCase = true)) {
                return@filter false
            }
            true
        }
        val scopedProgress = LanguageProgressEntity(
            language = lang.code,
            currentLevel = targetCefr.code,
            highestUnlockedIndex = targetCefr.index,
            placementCompleted = true
        )
        val scoped = buildScopedQuiz(
            lang = lang,
            uiLang = uiLang,
            mode = mode,
            selectedCefr = targetCefr,
            progress = scopedProgress,
            memoryRecords = emptyList(),
            openMistakes = openMistakes
        )
        if (scoped.isNotEmpty() || cleanVocabPool.size < 4) return scoped
        return cleanVocabPool.shuffled().take(8).mapIndexed { idx, v ->
            val trans: (UiLanguage) -> String = { ui ->
                when (ui) {
                    UiLanguage.AZ, UiLanguage.TR -> v.translationAz
                    UiLanguage.EN, UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> v.translationEn.ifBlank { v.translationAz }
                    UiLanguage.RU -> v.translationRu.ifBlank { v.translationAz }
                    UiLanguage.DE -> v.translationDe.ifBlank { v.translationAz }
                }
            }
            val distractors = cleanVocabPool
                .filter { it.id != v.id && !it.word.equals(v.word, ignoreCase = true) }
                .shuffled()
                .map { it.word }
                .distinct()
                .take(3)
            val opts = (listOf(v.word) + distractors).distinct().shuffled()
            ExerciseItem(
                id = "dyn_${lang.code}_${mode}_$idx",
                type = ExerciseType.MULTIPLE_CHOICE,
                itemId = v.id,
                promptMap = UiLanguage.entries.associateWith { ui ->
                    com.example.i18n.UiLocalizer.promptChooseWord(trans(ui), ui)
                },
                targetText = trans(uiLang),
                audioText = "",
                options = opts,
                correctAnswer = v.word,
                explanationMap = UiLanguage.entries.associateWith { ui -> "${v.word} — ${trans(ui)}" },
                topic = v.topic,
                cefrLevel = v.cefrLevel
            )
        }
    }
}
