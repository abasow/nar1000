package com.example.data.content

import android.content.Context
import android.content.res.AssetManager
import android.util.Log
import com.example.data.local.VocabEntity
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads the newly added JSON language assets:
 * - `curriculum_{el,es,it,tr}.json.txt` -> [CurriculumChapter] list (60 units, 420 lessons, 2,220 exercises each)
 * - `vocab_{el,es,it,tr}.json.txt`      -> [VocabEntity] list (deduplicated per target word)
 * - `grammar_modules.json.txt`           -> [GrammarRuleLesson] list (12 modules per language across all 7 languages)
 * - `video_lessons.json.txt`             -> count/metadata verification (currently EN/RU/DE only)
 */
object JsonCourseAssetsLoader {
    private const val TAG = "JsonCourseAssetsLoader"

    @Volatile
    private var appAssets: AssetManager? = null

    private val grammarCache = ConcurrentHashMap<LearningLanguage, List<GrammarRuleLesson>>()
    private val vocabCache = ConcurrentHashMap<LearningLanguage, List<VocabEntity>>()

    val jsonBackedLanguages: Set<LearningLanguage> = emptySet()

    fun init(context: Context) {
        appAssets = context.applicationContext.assets
    }

    private fun readAssetText(assetName: String): String? {
        appAssets?.let { am ->
            runCatching { am.open(assetName).bufferedReader(Charsets.UTF_8).use { it.readText() } }
                .getOrNull()
                ?.let { return it }
        }
        val candidates = listOf(
            File("src/main/assets/$assetName"),
            File("app/src/main/assets/$assetName")
        )
        for (file in candidates) {
            if (file.exists()) {
                return runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
            }
        }
        Log.w(TAG, "Asset not found: $assetName")
        return null
    }

    private fun azMap(text: String): Map<UiLanguage, String> = mapOf(UiLanguage.AZ to text)

    private fun mapSubLessonKind(raw: String): SubLessonKind = when (raw.uppercase()) {
        "VOCABULARY" -> SubLessonKind.VOCABULARY
        "VOCAB_CONTEXT", "VOCAB_IN_CONTEXT" -> SubLessonKind.VOCAB_IN_CONTEXT
        "GRAMMAR" -> SubLessonKind.GRAMMAR
        "GRAMMAR_PRACTICE" -> SubLessonKind.GRAMMAR_PRACTICE
        "READING" -> SubLessonKind.READING
        "LISTENING" -> SubLessonKind.LISTENING
        "PRONUNCIATION" -> SubLessonKind.PRONUNCIATION
        "WRITING" -> SubLessonKind.WRITING
        "DIALOGUE" -> SubLessonKind.DIALOGUE
        "SPEAKING_KP", "SPEAKING" -> SubLessonKind.SPEAKING_KP
        "AI_ROLEPLAY", "AI_CHAT_SI" -> SubLessonKind.AI_CHAT_SI
        "REVIEW" -> SubLessonKind.REVIEW
        "FLUENCY" -> SubLessonKind.FLUENCY
        "CHAPTER_TEST" -> SubLessonKind.CHAPTER_TEST
        else -> SubLessonKind.VOCABULARY
    }

    private fun mapExerciseType(raw: String, hasOptions: Boolean): ExerciseType = when (raw.uppercase()) {
        "MULTIPLE_CHOICE" -> ExerciseType.MULTIPLE_CHOICE
        "LISTENING", "LISTENING_SELECT" -> ExerciseType.LISTENING_SELECT
        "WORD_BANK", "SENTENCE_ORDER" -> ExerciseType.SENTENCE_ORDER
        "MATCH_PAIRS", "WORD_MATCHING" -> ExerciseType.WORD_MATCHING
        "FILL_BLANK", "GRAMMAR_FILL" -> ExerciseType.GRAMMAR_FILL
        "ERROR_CORRECTION", "CORRECT_MISTAKE" -> ExerciseType.CORRECT_MISTAKE
        "TRUE_FALSE" -> ExerciseType.TRUE_FALSE
        "READING_COMPREHENSION" -> ExerciseType.READING_COMPREHENSION
        "DICTATION" -> ExerciseType.DICTATION
        "SPEAKING", "SPEAKING_REPEAT" -> ExerciseType.SPEAKING_REPEAT
        "DIALOGUE_COMPLETION" -> ExerciseType.DIALOGUE_COMPLETION
        "AI_CONVERSATION" -> if (hasOptions) ExerciseType.DIALOGUE_COMPLETION else ExerciseType.SITUATION_RESPONSE
        "SHORT_WRITING", "SPELLING_INPUT" -> ExerciseType.SPELLING_INPUT
        "TRANSLATION_BUILD" -> ExerciseType.TRANSLATION_BUILD
        "SITUATION_RESPONSE" -> ExerciseType.SITUATION_RESPONSE
        else -> ExerciseType.MULTIPLE_CHOICE
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i, "").trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }

    private fun defaultAiStarter(lang: LearningLanguage): String = when (lang) {
        LearningLanguage.TR -> "Merhaba! Bugünkü konuyu birlikte Türkçe pratik edelim. Nasıl başlamak istersin?"
        LearningLanguage.ES -> "¡Hola! Practiquemos español juntos sobre este tema. ¿Cómo te gustaría empezar?"
        LearningLanguage.IT -> "Ciao! Pratichiamo insieme l'italiano su questo argomento. Come vuoi iniziare?"
        LearningLanguage.EL -> "Γεια σου! Ας εξασκήσουμε μαζί τα ελληνικά σε αυτό το θέμα. Πώς θέλεις να ξεκινήσουμε;"
        LearningLanguage.EN -> "Hello! Let's practice today's topic together."
        LearningLanguage.RU -> "Привет! Давай вместе попрактикуем сегодняшнюю тему."
        LearningLanguage.DE -> "Hallo! Lass uns das heutige Thema gemeinsam üben."
        LearningLanguage.FR -> "Bonjour ! Pratiquons ensemble le sujet d'aujourd'hui en français. Comment veux-tu commencer ?"
        LearningLanguage.AR -> "مَرْحَبًا! لِنَتَدَرَّبْ مَعًا عَلَى مَوْضُوعِ الْيَوْمِ بِاللُّغَةِ الْعَرَبِيَّةِ. كَيْفَ تُرِيدُ أَنْ نَبْدَأَ؟"
    }

    fun loadCurriculumChapters(lang: LearningLanguage): List<CurriculumChapter> {
        if (lang !in jsonBackedLanguages) return emptyList()
        val raw = readAssetText("curriculum_${lang.code}.json.txt") ?: return emptyList()
        return runCatching {
            val root = JSONObject(raw)
            val unitsArr = root.optJSONArray("units") ?: return emptyList()
            val lessonsArr = root.optJSONArray("lessons") ?: JSONArray()
            val grammarByUnit = loadGrammarRules(lang).associateBy { it.id }

            // Group lessons by unitId
            val lessonsByUnit = mutableMapOf<String, MutableList<JSONObject>>()
            for (i in 0 until lessonsArr.length()) {
                val obj = lessonsArr.optJSONObject(i) ?: continue
                val unitId = obj.optString("unitId")
                lessonsByUnit.getOrPut(unitId) { mutableListOf() }.add(obj)
            }

            // Load vocab to enrich chapter briefings
            val vocabByUnit = loadVocabForLanguage(lang).groupBy { it.moduleId }

            var globalLessonOrder = 0
            val chapters = mutableListOf<CurriculumChapter>()
            for (i in 0 until unitsArr.length()) {
                val u = unitsArr.optJSONObject(i) ?: continue
                val unitId = u.optString("id")
                val cefr = CefrLevel.fromCode(u.optString("cefrLevel", "A1"))
                val orderIndex = u.optInt("orderIndex", i + 1)
                val titleAz = u.optString("titleAz").ifBlank { "${cefr.code} #$orderIndex" }
                val subtitleAz = u.optString("subtitleAz")
                val grammarSummary = u.optString("grammarSummaryAz")
                val tags = jsonArrayToStrings(u.optJSONArray("topicTags"))
                val primaryTopic = tags.firstOrNull().orEmpty().ifBlank { titleAz }
                val linkedGrammarId = grammarByUnit[unitId]?.id

                val rawLessons = lessonsByUnit[unitId].orEmpty().sortedBy { it.optInt("orderIndex", 0) }
                val unitVocab = vocabByUnit[unitId].orEmpty()
                val briefingVocab = unitVocab.take(8).map { v ->
                    BriefingVocabItem(
                        word = v.word,
                        ipa = v.ipa,
                        translationAz = v.translationAz,
                        grammarTag = v.partOfSpeech
                    )
                }

                val parsedLessons = rawLessons.mapIndexed { idx, lObj ->
                    val lessonId = lObj.optString("id", "${unitId}_l${idx + 1}")
                    val kind = mapSubLessonKind(lObj.optString("lessonType"))
                    val lessonTitle = lObj.optString("titleAz").ifBlank { kind.name }
                    val xp = lObj.optInt("xpReward", 15)
                    val exArr = lObj.optJSONArray("exercises") ?: JSONArray()
                    val exercises = mutableListOf<ExerciseItem>()

                    for (j in 0 until exArr.length()) {
                        val eObj = exArr.optJSONObject(j) ?: continue
                        val rawType = eObj.optString("type")
                        val rawOptions = jsonArrayToStrings(eObj.optJSONArray("options"))
                        val rawPairs = jsonArrayToStrings(eObj.optJSONArray("pairs"))
                        val type = mapExerciseType(rawType, rawOptions.isNotEmpty())
                        val exId = eObj.optString("id", "${lessonId}_e${j + 1}")
                        val promptAz = eObj.optString("promptAz")
                        val contextText = eObj.optString("contextText")
                        val fullPrompt = if (contextText.isNotBlank() && !promptAz.contains(contextText)) {
                            "$contextText\n\n$promptAz"
                        } else {
                            promptAz
                        }
                        val targetText = eObj.optString("targetText")
                        val rawCorrect = eObj.optString("correctAnswer")
                        val explAz = eObj.optString("explanationAz")

                        val finalOptions: List<String>
                        val finalCorrect: String
                        when (type) {
                            ExerciseType.WORD_MATCHING -> {
                                val normalizedPairs = rawPairs.map { pair ->
                                    pair.replace("||", "=")
                                }.filter { it.contains("=") }
                                finalOptions = normalizedPairs
                                finalCorrect = normalizedPairs.firstOrNull() ?: rawCorrect.replace("||", "=")
                            }
                            ExerciseType.SENTENCE_ORDER -> {
                                finalOptions = rawOptions.ifEmpty {
                                    targetText.split(Regex("\\s+")).filter { it.isNotBlank() }
                                }
                                finalCorrect = rawCorrect.ifBlank { finalOptions.joinToString(" ") }
                            }
                            else -> {
                                finalCorrect = rawCorrect.ifBlank { targetText }
                                finalOptions = if (rawOptions.isEmpty()) {
                                    emptyList()
                                } else if (finalCorrect in rawOptions) {
                                    rawOptions
                                } else {
                                    (listOf(finalCorrect) + rawOptions).distinct()
                                }
                            }
                        }

                        val audioTarget = when (type) {
                            ExerciseType.LISTENING_SELECT, ExerciseType.DICTATION, ExerciseType.SPEAKING_REPEAT -> targetText.ifBlank { finalCorrect }
                            else -> targetText.ifBlank { finalCorrect }
                        }

                        exercises.add(
                            ExerciseItem(
                                id = exId,
                                type = type,
                                itemId = exId,
                                promptMap = azMap(fullPrompt),
                                targetText = targetText,
                                audioText = audioTarget,
                                options = finalOptions,
                                correctAnswer = finalCorrect,
                                explanationMap = azMap(explAz),
                                topic = primaryTopic,
                                cefrLevel = cefr.code,
                                mcqOptions = if (type != ExerciseType.SENTENCE_ORDER && type != ExerciseType.WORD_MATCHING) finalOptions else emptyList(),
                                mcqPromptMap = azMap(fullPrompt)
                            )
                        )
                    }

                    val briefing = if (idx == 0 && (briefingVocab.isNotEmpty() || grammarSummary.isNotBlank())) {
                        LessonBriefing(
                            objectiveMap = azMap(subtitleAz.ifBlank { titleAz }),
                            grammarNoteAz = grammarSummary,
                            readingText = unitVocab.firstOrNull()?.exampleSentence.orEmpty(),
                            readingTranslationAz = unitVocab.firstOrNull()?.exampleTranslationAz.orEmpty(),
                            vocabulary = briefingVocab
                        )
                    } else null

                    CurriculumLesson(
                        id = lessonId,
                        language = lang,
                        cefrLevel = cefr,
                        orderIndex = globalLessonOrder++,
                        titleMap = azMap(lessonTitle),
                        topic = primaryTopic,
                        xpReward = xp,
                        exercises = exercises,
                        grammarRuleId = if (kind == SubLessonKind.GRAMMAR || kind == SubLessonKind.GRAMMAR_PRACTICE) linkedGrammarId else null,
                        videoLessonId = null,
                        chapterId = unitId,
                        chapterNumber = orderIndex,
                        subLessonIndex = idx + 1,
                        subLessonKind = kind,
                        briefing = briefing
                    )
                }

                chapters.add(
                    CurriculumChapter(
                        id = unitId,
                        language = lang,
                        cefrLevel = cefr,
                        chapterNumber = orderIndex,
                        topic = primaryTopic,
                        titleMap = azMap(titleAz),
                        aiScenario = RoleplayScenario(
                            id = "${unitId}_si",
                            titleMap = azMap(titleAz),
                            starterLine = mapOf(lang to defaultAiStarter(lang)),
                            level = cefr
                        ),
                        grammarRuleId = linkedGrammarId,
                        videoLessonId = null,
                        lessons = parsedLessons
                    )
                )
            }
            chapters
        }.onFailure {
            Log.e(TAG, "Failed parsing curriculum_${lang.code}.json.txt", it)
        }.getOrDefault(emptyList())
    }

    fun loadVocabForLanguage(lang: LearningLanguage): List<VocabEntity> {
        if (lang !in jsonBackedLanguages) return emptyList()
        vocabCache[lang]?.let { return it }
        val raw = readAssetText("vocab_${lang.code}.json.txt") ?: return emptyList()
        val parsed = runCatching {
            val root = JSONObject(raw)
            val arr = root.optJSONArray("vocabulary") ?: return emptyList()
            val seenWords = HashSet<String>(arr.length())
            val out = ArrayList<VocabEntity>(arr.length())

            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val word = obj.optString("wordTarget").trim()
                if (id.isBlank() || word.isBlank()) continue

                // Deduplicate duplicate entries like Spanish 'mercado' and 'teatro'
                val dedupeKey = word.lowercase()
                if (!seenWords.add(dedupeKey)) continue

                val cefr = CefrLevel.fromCode(obj.optString("cefrLevel", "A1")).code
                val topic = obj.optString("topicAz").ifBlank { "Gündəlik" }
                val pos = obj.optString("partOfSpeech").ifBlank { "isim" }
                val ipa = obj.optString("ipa")
                val trAz = obj.optString("translationAz")
                val exTarget = obj.optString("exampleTarget")
                val exAz = obj.optString("exampleAz")
                val note = obj.optString("grammarNote")
                val syns = jsonArrayToStrings(obj.optJSONArray("synonyms")).joinToString(", ")
                val ants = jsonArrayToStrings(obj.optJSONArray("antonyms")).joinToString(", ")
                val linkedUnit = obj.optString("linkedUnitId").ifBlank { "${lang.code}_${cefr.lowercase()}_json" }

                out.add(
                    VocabEntity(
                        id = id,
                        language = lang.code,
                        moduleId = linkedUnit,
                        word = word,
                        cefrLevel = cefr,
                        topic = topic,
                        partOfSpeech = pos,
                        ipa = ipa,
                        translationAz = trAz,
                        translationEn = "",
                        translationRu = "",
                        translationDe = "",
                        exampleSentence = exTarget,
                        exampleTranslationAz = exAz,
                        synonyms = syns,
                        antonyms = ants,
                        forms = "",
                        usageNote = note
                    )
                )
            }
            out
        }.onFailure {
            Log.e(TAG, "Failed parsing vocab_${lang.code}.json.txt", it)
        }.getOrDefault(emptyList())

        if (parsed.isNotEmpty()) {
            vocabCache[lang] = parsed
        }
        return parsed
    }

    fun loadGrammarRules(lang: LearningLanguage): List<GrammarRuleLesson> {
        grammarCache[lang]?.let { return it }
        val raw = readAssetText("grammar_modules.json.txt") ?: return emptyList()
        val parsed = runCatching {
            val root = JSONObject(raw)
            val modules = root.optJSONArray("modules") ?: return emptyList()
            val out = mutableListOf<GrammarRuleLesson>()
            for (i in 0 until modules.length()) {
                val m = modules.optJSONObject(i) ?: continue
                if (!m.optString("languageCode").equals(lang.code, ignoreCase = true)) continue
                val unitId = m.optString("unitId", "${lang.code}_gm_$i")
                val cefr = CefrLevel.fromCode(m.optString("cefrLevel", "A1"))
                val titleAz = m.optString("titleAz")
                val overviewAz = m.optString("overviewAz")

                val sectionsArr = m.optJSONArray("sections") ?: JSONArray()
                val formulaParts = mutableListOf<String>()
                val breakdown = mutableListOf<Pair<String, String>>()
                for (s in 0 until sectionsArr.length()) {
                    val sec = sectionsArr.optJSONObject(s) ?: continue
                    val heading = sec.optString("headingAz")
                    val expl = sec.optString("explanationAz")
                    if (heading.isNotBlank() && expl.isNotBlank()) {
                        breakdown.add(heading to expl)
                    }
                    val headers = jsonArrayToStrings(sec.optJSONArray("tableHeaders"))
                    if (headers.isNotEmpty() && formulaParts.isEmpty()) {
                        formulaParts.add(headers.joinToString(" | "))
                    }
                    val rows = sec.optJSONArray("tableRows")
                    if (rows != null) {
                        for (r in 0 until rows.length()) {
                            val rowVals = jsonArrayToStrings(rows.optJSONArray(r))
                            if (rowVals.size >= 2) {
                                breakdown.add(rowVals[0] to rowVals.drop(1).joinToString(" · "))
                            }
                        }
                    }
                }

                val sentArr = m.optJSONArray("analyzedSentences") ?: JSONArray()
                val examples = mutableListOf<Pair<String, String>>()
                for (s in 0 until sentArr.length()) {
                    val sObj = sentArr.optJSONObject(s) ?: continue
                    val target = sObj.optString("targetText")
                    val trans = sObj.optString("translationAz")
                    val note = sObj.optString("breakdownAz")
                    if (target.isNotBlank()) {
                        val combined = if (note.isNotBlank()) "$trans ($note)" else trans
                        examples.add(target to combined)
                    }
                }

                val drillsArr = m.optJSONArray("drills") ?: JSONArray()
                val drills = mutableListOf<ExerciseItem>()
                for (d in 0 until drillsArr.length()) {
                    val dObj = drillsArr.optJSONObject(d) ?: continue
                    val dId = dObj.optString("id", "${unitId}_d${d + 1}")
                    val promptAz = dObj.optString("promptAz")
                    val sentenceTarget = dObj.optString("sentenceTarget")
                    val fullPrompt = if (sentenceTarget.isNotBlank()) "$promptAz\n$sentenceTarget" else promptAz
                    val opts = jsonArrayToStrings(dObj.optJSONArray("options"))
                    val ans = dObj.optString("correctAnswer")
                    val explAz = dObj.optString("explanationAz")
                    drills.add(
                        ExerciseItem(
                            id = dId,
                            type = ExerciseType.GRAMMAR_FILL,
                            itemId = unitId,
                            promptMap = azMap(fullPrompt),
                            targetText = sentenceTarget.replace("___", ans).ifBlank { ans },
                            audioText = sentenceTarget.replace("___", ans).ifBlank { ans },
                            options = if (ans in opts) opts else (listOf(ans) + opts).distinct(),
                            correctAnswer = ans,
                            explanationMap = azMap(explAz),
                            topic = "grammar",
                            cefrLevel = cefr.code
                        )
                    )
                }

                out.add(
                    GrammarRuleLesson(
                        id = unitId,
                        language = lang,
                        cefrLevel = cefr,
                        titleMap = azMap(titleAz),
                        summaryMap = azMap(overviewAz),
                        formula = formulaParts.firstOrNull().orEmpty(),
                        breakdownTable = breakdown.take(18),
                        examples = examples,
                        drills = drills
                    )
                )
            }
            out
        }.onFailure {
            Log.e(TAG, "Failed parsing grammar_modules.json.txt for ${lang.code}", it)
        }.getOrDefault(emptyList())

        if (parsed.isNotEmpty()) {
            grammarCache[lang] = parsed
        }
        return parsed
    }

    fun expectedVocabCount(lang: LearningLanguage): Int = when (lang) {
        LearningLanguage.EN, LearningLanguage.RU, LearningLanguage.DE -> 7000
        LearningLanguage.EL -> 8510
        LearningLanguage.ES -> 12000
        LearningLanguage.IT -> 12000
        LearningLanguage.TR -> 11109
        LearningLanguage.FR -> 12000
        LearningLanguage.AR -> 11339
    }

    fun totalPackVocabCount(lang: LearningLanguage): Int = when (lang) {
        LearningLanguage.EN, LearningLanguage.RU, LearningLanguage.DE -> 12000
        LearningLanguage.EL -> 8510
        LearningLanguage.ES -> 12000
        LearningLanguage.IT -> 12000
        LearningLanguage.TR -> 11109
        LearningLanguage.FR -> 12000
        LearningLanguage.AR -> 11339
    }
}
