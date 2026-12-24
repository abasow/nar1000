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
    val mcqPromptMap: Map<UiLanguage, String> = emptyMap()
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
        if (lang in JsonCourseAssetsLoader.jsonBackedLanguages) {
            return JsonCourseAssetsLoader.loadCurriculumChapters(lang)
        }
        val reader = openCurriculumReader(lang) ?: return emptyList()
        return parseChaptersFromReader(lang, reader)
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
            val matchedAllowedMistakes = langMistakes.mapNotNull { m ->
                val matchedEx = allowedByItemId[m.itemId]
                if (matchedEx != null) {
                    toSpeedQuizExercise(
                        ex = matchedEx.copy(
                            id = "mistake_${matchedEx.id}",
                            promptMap = multiUi(
                                "Əvvəlki səhvini düzəlt:\n${matchedEx.prompt(UiLanguage.AZ)}",
                                "Fix your previous mistake:\n${matchedEx.prompt(UiLanguage.EN)}",
                                "Исправьте прошлую ошибку:\n${matchedEx.prompt(UiLanguage.RU)}",
                                "Korrigiere deinen Fehler:\n${matchedEx.prompt(UiLanguage.DE)}"
                            )
                        ),
                        sameLevelDistractorPool = allAllowedExercises.filter { it.cefrLevel == matchedEx.cefrLevel },
                        fallbackPool = allAllowedExercises
                    )
                } else {
                    null
                }
            }
            if (matchedAllowedMistakes.isNotEmpty()) {
                return matchedAllowedMistakes.distinctBy { it.itemId }.take(10)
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
