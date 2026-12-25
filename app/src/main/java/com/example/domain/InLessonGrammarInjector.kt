package com.example.domain

import com.example.data.content.CurriculumChapter
import com.example.data.content.CurriculumLesson
import com.example.data.content.ExerciseItem
import com.example.data.content.ExerciseType
import com.example.data.content.GrammarCatalogData
import com.example.data.content.SubLessonKind
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage

/**
 * Injects real, CEFR-level-matched grammar questions (e.g. `am / is / are`, `do / does`,
 * `a / an / the`, `there is / are`, `have / has`, `in / on / at`, `was / were`, plurals,
 * `sein / haben`, `ser / estar`, `être / avoir`, `essere / avere`, `ο / η / το`,
 * Turkish harmony/cases, Russian gender/cases, Arabic nominal sentences) directly INSIDE
 * chapter lessons — not tucked away only in a separate Hub button!
 */
object InLessonGrammarInjector {

    private fun m(az: String, en: String, ru: String = en, de: String = en): Map<UiLanguage, String> = mapOf(
        UiLanguage.AZ to az,
        UiLanguage.EN to en,
        UiLanguage.RU to ru,
        UiLanguage.DE to de
    )

    private fun gq(
        id: String,
        cefr: CefrLevel,
        promptAz: String,
        promptEn: String,
        sentenceWithBlank: String,
        options: List<String>,
        correct: String,
        explAz: String,
        explEn: String,
        audio: String = sentenceWithBlank.replace("___", correct)
    ): ExerciseItem = ExerciseItem(
        id = id,
        type = ExerciseType.GRAMMAR_FILL,
        itemId = id,
        promptMap = m(promptAz, promptEn),
        targetText = sentenceWithBlank,
        audioText = audio,
        options = options,
        correctAnswer = correct,
        explanationMap = m(explAz, explEn),
        topic = "grammar",
        cefrLevel = cefr.code
    )

    /**
     * Enriches chapters once during load (cached in [CurriculumCatalog]).
     * Every lesson that lacks a real grammar-blank question receives 1–2 genuine grammar drills
     * matched to the chapter's CEFR level and learning language.
     */
    fun injectIntoChapters(
        lang: LearningLanguage,
        chapters: List<CurriculumChapter>
    ): List<CurriculumChapter> {
        if (chapters.isEmpty()) return chapters

        // Combine curated core drills + existing GrammarCatalogData drills (all 9 languages!)
        val catalogDrillsByLevel: Map<CefrLevel, List<ExerciseItem>> = runCatching {
            GrammarCatalogData.forLanguage(lang)
                .flatMap { rule ->
                    rule.drills.map { d ->
                        val normalizedSentence = extractSentenceBlank(d)
                        d.copy(
                            targetText = normalizedSentence,
                            cefrLevel = rule.cefrLevel.code
                        )
                    }
                }
                .filter { it.options.size >= 3 && it.correctAnswer.isNotBlank() && it.targetText.isNotBlank() }
                .groupBy { runCatching { CefrLevel.valueOf(it.cefrLevel) }.getOrDefault(CefrLevel.A1) }
        }.getOrDefault(emptyMap())

        val coreDrillsByLevel = coreGrammarBank(lang)
        val mergedByLevel = CefrLevel.entries.associateWith { lvl ->
            val combined = (coreDrillsByLevel[lvl].orEmpty() + catalogDrillsByLevel[lvl].orEmpty())
                .distinctBy { "${it.prompt(UiLanguage.AZ)}|${it.correctAnswer}" }
            if (combined.isNotEmpty()) combined
            else (coreDrillsByLevel[CefrLevel.A1].orEmpty() + catalogDrillsByLevel[CefrLevel.A1].orEmpty())
        }

        val cursors = mutableMapOf<CefrLevel, Int>()

        return chapters.map { ch ->
            val pool = mergedByLevel[ch.cefrLevel].orEmpty()
            if (pool.isEmpty()) return@map ch

            val updatedLessons = ch.lessons.mapIndexed { sIdx, lesson ->
                // Skip pure AI dialogue roleplay; enrich regular practice & test lessons!
                if (lesson.subLessonKind == SubLessonKind.AI_CHAT_SI || lesson.exercises.isEmpty()) {
                    return@mapIndexed lesson
                }

                // Count existing genuine grammar questions (contain "___" blank or grammar tag)
                val existingRealGrammar = lesson.exercises.count { ex ->
                    ex.topic == "grammar" || (ex.type == ExerciseType.GRAMMAR_FILL && ex.targetText.contains("___"))
                }

                // Inject into chapter grammar / core / test sub-lessons so users regularly get am/is/are, etc.
                val shouldInject = when {
                    existingRealGrammar >= 2 -> false
                    lesson.subLessonKind == SubLessonKind.CHAPTER_TEST -> true
                    sIdx % 2 == 0 -> true
                    lesson.exercises.any { it.type == ExerciseType.GRAMMAR_FILL } -> true
                    else -> false
                }
                if (!shouldInject) return@mapIndexed lesson

                val howMany = if (lesson.subLessonKind == SubLessonKind.CHAPTER_TEST) 2 else 1
                val injected = (0 until howMany).map { k ->
                    val idx = cursors.getOrDefault(ch.cefrLevel, 0)
                    cursors[ch.cefrLevel] = idx + 1
                    val base = pool[idx % pool.size]
                    val shuffledOpts = base.options.distinct().shuffled()
                    base.copy(
                        id = "${lesson.id}_gram_$k",
                        itemId = "${ch.id}_gram_${base.id}",
                        options = shuffledOpts,
                        // Don't play full audio before user picks the missing grammar word!
                        audioText = "",
                        cefrLevel = ch.cefrLevel.code
                    )
                }

                // Replace weak vocab-only GRAMMAR_FILL rows if present, otherwise place naturally mid-lesson
                val cleanedExercises = lesson.exercises.filterNot { ex ->
                    ex.type == ExerciseType.GRAMMAR_FILL &&
                        !ex.targetText.contains("___") &&
                        ex.topic != "grammar"
                }.toMutableList()

                val insertAt = (cleanedExercises.size / 2).coerceIn(0, cleanedExercises.size)
                cleanedExercises.addAll(insertAt, injected)

                lesson.copy(exercises = cleanedExercises)
            }
            ch.copy(lessons = updatedLessons)
        }
    }

    private fun extractSentenceBlank(d: ExerciseItem): String {
        if (d.targetText.contains("___")) return d.targetText
        val pAz = d.prompt(UiLanguage.AZ)
        if (pAz.contains("___")) {
            return pAz.substringAfter(": ").trim().ifBlank { pAz }
        }
        return d.targetText
    }

    /**
     * Rich curated A1–B1 grammar drills covering core high-frequency rules in EVERY language
     * (especially `am / is / are`, `do / does`, `a / an / the`, `have / has`, `in / on / at`,
     * `there is / are`, `was / were`, plurals, and equivalents for DE, RU, TR, ES, IT, FR, EL, AR).
     */
    private fun coreGrammarBank(lang: LearningLanguage): Map<CefrLevel, List<ExerciseItem>> = when (lang) {
        LearningLanguage.EN -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_en_a1_1", CefrLevel.A1, "Düzgün 'to be' formasını seç:", "Choose the correct form of 'to be':",
                    "I ___ a student from Baku.", listOf("am", "is", "are", "be"), "am",
                    "'I' əvəzliyi ilə həmişə 'am' işlənir.", "Always use 'am' with 'I'."),
                gq("cg_en_a1_2", CefrLevel.A1, "Düzgün 'to be' formasını seç:", "Choose the correct form of 'to be':",
                    "She ___ my best friend.", listOf("is", "am", "are", "be"), "is",
                    "'he / she / it' ilə 'is' işlənir.", "Use 'is' with singular he/she/it."),
                gq("cg_en_a1_3", CefrLevel.A1, "Düzgün 'to be' formasını seç:", "Choose the correct form of 'to be':",
                    "We ___ ready to go now.", listOf("are", "is", "am", "was"), "are",
                    "'you / we / they' ilə 'are' işlənir.", "Use 'are' with plural subjects."),
                gq("cg_en_a1_4", CefrLevel.A1, "Sual qur (am / is / are):", "Complete the question:",
                    "___ they at school today?", listOf("Are", "Is", "Am", "Do"), "Are",
                    "'they' cəm olduğu üçün sual 'Are' ilə başlayır.", "Start plural 'to be' questions with 'Are'."),
                gq("cg_en_a1_5", CefrLevel.A1, "Düzgün artiklı seç (a / an):", "Choose the correct article:",
                    "I eat ___ apple every morning.", listOf("an", "a", "the", "some"), "an",
                    "'apple' sait səslə başladığı üçün 'an' işlənir.", "Use 'an' before vowel sounds."),
                gq("cg_en_a1_6", CefrLevel.A1, "Düzgün artiklı seç (a / an):", "Choose the correct article:",
                    "He has ___ new car.", listOf("a", "an", "are", "am"), "a",
                    "'new' samit səslə başladığı üçün 'a' işlənir.", "Use 'a' before consonant sounds."),
                gq("cg_en_a1_7", CefrLevel.A1, "Do yoxsa Does?", "Choose 'do' or 'does':",
                    "___ she like coffee?", listOf("Does", "Do", "Is", "Are"), "Does",
                    "'he / she / it' ilə Present Simple sualında 'Does' işlənir.", "Use 'Does' with he/she/it."),
                gq("cg_en_a1_8", CefrLevel.A1, "Do yoxsa Does?", "Choose 'do' or 'does':",
                    "___ you live near the park?", listOf("Do", "Does", "Are", "Is"), "Do",
                    "'I / you / we / they' ilə 'Do' işlənir.", "Use 'Do' with you/we/they."),
                gq("cg_en_a1_9", CefrLevel.A1, "There is yoxsa There are?", "Choose 'There is' or 'There are':",
                    "___ two books on the desk.", listOf("There are", "There is", "Is there", "It is"), "There are",
                    "Cəm isimlə ('two books') 'There are' işlənir.", "Use 'There are' with plural nouns."),
                gq("cg_en_a1_10", CefrLevel.A1, "Have yoxsa Has?", "Choose 'have' or 'has':",
                    "My sister ___ a big dog.", listOf("has", "have", "is", "are"), "has",
                    "'my sister' (she) üçün 'has' işlənir.", "Use 'has' with 3rd person singular."),
                gq("cg_en_a1_11", CefrLevel.A1, "Zaman önlüyünü seç (in / on / at):", "Choose the preposition:",
                    "Our lesson starts ___ 9 o'clock.", listOf("at", "in", "on", "to"), "at",
                    "Dəqiq saatlardan əvvəl 'at' işlənir.", "Use 'at' for clock times."),
                gq("cg_en_a1_12", CefrLevel.A1, "Zaman önlüyünü seç (in / on / at):", "Choose the preposition:",
                    "We meet ___ Monday morning.", listOf("on", "at", "in", "by"), "on",
                    "Həftənin günləri ilə 'on' işlənir.", "Use 'on' with days of the week."),
                gq("cg_en_a1_13", CefrLevel.A1, "Düzgün 'to be' inkarını seç:", "Choose the negative form:",
                    "It ___ cold today, it is warm.", listOf("isn't", "aren't", "don't", "doesn't"), "isn't",
                    "'It' ilə inkar forması 'isn't' (is not) olur.", "Negative of 'is' is 'isn't'."),
                gq("cg_en_a1_14", CefrLevel.A1, "Bu / bunlar (this / these):", "Choose 'this' or 'these':",
                    "___ shoes are very comfortable.", listOf("These", "This", "That", "It"), "These",
                    "'shoes' cəm olduğu üçün yaxında 'These' işlənir.", "Use 'These' for nearby plural nouns.")
            ),
            CefrLevel.A2 to listOf(
                gq("cg_en_a2_1", CefrLevel.A2, "Keçmiş zaman (was / were):", "Choose 'was' or 'were':",
                    "We ___ at the cinema last night.", listOf("were", "was", "are", "been"), "were",
                    "'we / you / they' ilə keçmişdə 'were' işlənir.", "Past of 'are' is 'were'."),
                gq("cg_en_a2_2", CefrLevel.A2, "Keçmiş zaman (was / were):", "Choose 'was' or 'were':",
                    "She ___ very tired yesterday.", listOf("was", "were", "is", "has"), "was",
                    "'he / she / it / I' ilə keçmişdə 'was' işlənir.", "Past of 'is/am' is 'was'."),
                gq("cg_en_a2_3", CefrLevel.A2, "Müqayisə dərəcəsi:", "Choose the comparative form:",
                    "Summer is ___ than winter.", listOf("hotter", "more hot", "hottest", "hot"), "hotter",
                    "Təkhecalı sifətlərdə '-er' artırılır: hot -> hotter.", "Short adjectives add -er."),
                gq("cg_en_a2_4", CefrLevel.A2, "Present Continuous:", "Complete with the continuous form:",
                    "Look! It ___ right now.", listOf("is raining", "rains", "rain", "rained"), "is raining",
                    "Hal-hazırda davam edən hərəkət: am/is/are + V-ing.", "Use is + V-ing for actions happening now."),
                gq("cg_en_a2_5", CefrLevel.A2, "Keçmiş zaman (did / didn't):", "Complete the past question:",
                    "___ you see the film yesterday?", listOf("Did", "Do", "Does", "Were"), "Did",
                    "Keçmiş sadə zamanda sual 'Did' ilə qurulur.", "Past Simple questions use 'Did'."),
                gq("cg_en_a2_6", CefrLevel.A2, "Sayılan / sayılmayan:", "Choose 'much' or 'many':",
                    "How ___ sugar do you want?", listOf("much", "many", "few", "are"), "much",
                    "'sugar' sayılmayan isimdir -> 'How much'.", "Use 'much' with uncountable nouns.")
            ),
            CefrLevel.B1 to listOf(
                gq("cg_en_b1_1", CefrLevel.B1, "Present Perfect (have / has):", "Choose the correct auxiliary:",
                    "She ___ lived in London for three years.", listOf("has", "have", "is", "was"), "has",
                    "'she' + Present Perfect = 'has + V3'.", "Use 'has' with he/she/it in Present Perfect."),
                gq("cg_en_b1_2", CefrLevel.B1, "Since yoxsa For?", "Choose 'since' or 'for':",
                    "I have known him ___ 2020.", listOf("since", "for", "from", "during"), "since",
                    "Başlanğıc tarix göstəriləndə 'since' işlənir.", "Use 'since' with a specific starting point."),
                gq("cg_en_b1_3", CefrLevel.B1, "Şərt cümləsi (1st Conditional):", "Choose the right verb form:",
                    "If it rains tomorrow, we ___ at home.", listOf("will stay", "stayed", "staying", "would"), "will stay",
                    "If + Present Simple -> will + V1.", "First conditional uses 'will' in the main clause.")
            )
        )

        LearningLanguage.DE -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_de_a1_1", CefrLevel.A1, "'sein' felinin düzgün formasını seç:", "Choose the form of 'sein':",
                    "Ich ___ aus Aserbaidschan.", listOf("bin", "bist", "ist", "sind"), "bin",
                    "'ich' ilə 'sein' feli 'bin' olur.", "With 'ich' use 'bin'."),
                gq("cg_de_a1_2", CefrLevel.A1, "'sein' felinin düzgün formasını seç:", "Choose the form of 'sein':",
                    "Wir ___ heute zu Hause.", listOf("sind", "ist", "bin", "seid"), "sind",
                    "'wir / sie / Sie' ilə 'sind' işlənir.", "With 'wir' use 'sind'."),
                gq("cg_de_a1_3", CefrLevel.A1, "'haben' felinin düzgün formasını seç:", "Choose the form of 'haben':",
                    "Du ___ ein schönes Buch.", listOf("hast", "habe", "hat", "haben"), "hast",
                    "'du' ilə 'haben' feli 'hast' olur.", "With 'du' use 'hast'."),
                gq("cg_de_a1_4", CefrLevel.A1, "Müəyyən artiklı seç (der / die / das):", "Choose the article:",
                    "___ Buch liegt auf dem Tisch.", listOf("Das", "Der", "Die", "Den"), "Das",
                    "'Buch' orta cinsdir -> 'das Buch'.", "'Buch' is neuter -> 'das'."),
                gq("cg_de_a1_5", CefrLevel.A1, "Müəyyən artiklı seç (der / die / das):", "Choose the article:",
                    "___ Frau arbeitet hier.", listOf("Die", "Der", "Das", "Dem"), "Die",
                    "'Frau' qadın cinsidir -> 'die Frau'.", "'Frau' is feminine -> 'die'."),
                gq("cg_de_a1_6", CefrLevel.A1, "İnkar artiklı (kein / keine):", "Choose 'kein' or 'keine':",
                    "Ich habe ___ Zeit.", listOf("keine", "kein", "nicht", "keinen"), "keine",
                    "'Zeit' qadın cinsidir -> 'keine Zeit'.", "'Zeit' is feminine -> 'keine'.")
            )
        )

        LearningLanguage.RU -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_ru_a1_1", CefrLevel.A1, "Düzgün əvəzliyi seç (он / она / оно):", "Choose the pronoun:",
                    "Это моя книга. ___ очень интересная.", listOf("Она", "Он", "Оно", "Они"), "Она",
                    "'книга' qadın cinsidir -> 'она'.", "'книга' is feminine -> 'она'."),
                gq("cg_ru_a1_2", CefrLevel.A1, "Düzgün yiyəlik əvəzliyini seç (мой / моя / моё):", "Choose the possessive:",
                    "Это ___ телефон.", listOf("мой", "моя", "моё", "мои"), "мой",
                    "'телефон' kişi cinsidir -> 'мой'.", "'телефон' is masculine -> 'мой'."),
                gq("cg_ru_a1_3", CefrLevel.A1, "Düzgün fel formasını seç:", "Choose the verb form:",
                    "Я ___ в Баку.", listOf("живу", "живёшь", "живёт", "живём"), "живу",
                    "'я' ilə 1-ci şəxs tək sonluğu '-у': 'живу'.", "With 'я' use 'живу'."),
                gq("cg_ru_a1_4", CefrLevel.A1, "Düzgün hal formasını seç:", "Choose the case form:",
                    "Я пью ___ каждое утро.", listOf("воду", "вода", "воды", "водой"), "воду",
                    "Təsirlik hal (что?): 'вода' -> 'воду'.", "Accusative singular: 'воду'.")
            )
        )

        LearningLanguage.TR -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_tr_a1_1", CefrLevel.A1, "Sait ahənginə görə cəm şəkilçisi:", "Choose plural suffix:",
                    "Evde iki ___ var.", listOf("kedi", "kediler", "kedilar", "kediyi"), "kedi",
                    "Say ('iki') gələndə türkcədə cəm şəkilçisi artırılmır: 'iki kedi'.", "No plural suffix after numerals in Turkish."),
                gq("cg_tr_a1_2", CefrLevel.A1, "Düzgün yerlik halı (-da / -de / -ta / -te):", "Choose locative suffix:",
                    "Çocuklar ___ oynuyor.", listOf("parkta", "parkda", "parkte", "parka"), "parkta",
                    "'k' kar samit olduğu üçün 'fıstıkçı şahap' qaydasına görə '-ta'.", "Voiceless 'k' + back vowel 'a' -> '-ta'."),
                gq("cg_tr_a1_3", CefrLevel.A1, "Düzgün şəxs şəkilçisi:", "Choose personal ending:",
                    "Ben bugün çok ___.", listOf("mutluyum", "mutlusun", "mutluyuz", "mutlular"), "mutluyum",
                    "'Ben' əvəzliyi ilə '-(y)um' şəkilçisi işlənir.", "First person singular uses '-(y)um'."),
                gq("cg_tr_a1_4", CefrLevel.A1, "Düzgün sual hissəciyi (mı / mi / mu / mü):", "Choose question particle:",
                    "Kahve içiyor ___?", listOf("musun", "misin", "mısın", "müsün"), "musun",
                    "'o' yuvarlaq qalın sait olduğundan 'musun' işlənir.", "Vowel harmony with 'o' -> 'musun'.")
            )
        )

        LearningLanguage.ES -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_es_a1_1", CefrLevel.A1, "Ser yoxsa Estar?", "Choose 'ser' or 'estar':",
                    "Yo ___ de Azerbaiyán.", listOf("soy", "estoy", "es", "son"), "soy",
                    "Mənşə və milliyyət üçün 'ser' işlənir: 'Yo soy'.", "Use 'ser' for origin."),
                gq("cg_es_a1_2", CefrLevel.A1, "Ser yoxsa Estar?", "Choose 'ser' or 'estar':",
                    "¿Dónde ___ el baño?", listOf("está", "es", "son", "están"), "está",
                    "Yer/məkan bildirmək üçün 'estar' işlənir.", "Use 'estar' for location."),
                gq("cg_es_a1_3", CefrLevel.A1, "Düzgün artiklı seç (el / la / los / las):", "Choose the article:",
                    "___ agua está fría.", listOf("El", "La", "Los", "Las"), "El",
                    "Vurğulu 'a' ilə başlasa da tək halda 'el agua' deyilir.", "Stressed initial 'a' takes 'el' in singular."),
                gq("cg_es_a1_4", CefrLevel.A1, "'tener' felinin düzgün forması:", "Choose form of 'tener':",
                    "Nosotros ___ dos hermanos.", listOf("tenemos", "tengo", "tiene", "tienen"), "tenemos",
                    "'nosotros' ilə 'tenemos' işlənir.", "With 'nosotros' use 'tenemos'.")
            )
        )

        LearningLanguage.IT -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_it_a1_1", CefrLevel.A1, "'essere' felinin düzgün forması:", "Choose form of 'essere':",
                    "Io ___ felice oggi.", listOf("sono", "sei", "è", "siamo"), "sono",
                    "'io' ilə 'essere' = 'sono'.", "With 'io' use 'sono'."),
                gq("cg_it_a1_2", CefrLevel.A1, "'avere' felinin düzgün forması:", "Choose form of 'avere':",
                    "Tu ___ un fratello?", listOf("hai", "ho", "ha", "avete"), "hai",
                    "'tu' ilə 'avere' = 'hai'.", "With 'tu' use 'hai'."),
                gq("cg_it_a1_3", CefrLevel.A1, "Müəyyən artiklı seç (il / la / lo / l'):", "Choose the article:",
                    "___ casa è grande.", listOf("La", "Il", "Lo", "Le"), "La",
                    "'casa' qadın cinsidir -> 'la casa'.", "'casa' is feminine singular -> 'la'.")
            )
        )

        LearningLanguage.FR -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_fr_a1_1", CefrLevel.A1, "'être' yoxsa 'avoir'?", "Choose 'être' or 'avoir':",
                    "Je ___ vingt ans.", listOf("ai", "suis", "est", "as"), "ai",
                    "Yaş bildirərkən fransızca 'avoir' işlənir: J'ai vingt ans.", "Age uses 'avoir' in French."),
                gq("cg_fr_a1_2", CefrLevel.A1, "'être' felinin düzgün forması:", "Choose form of 'être':",
                    "Nous ___ étudiants.", listOf("sommes", "êtes", "suis", "sont"), "sommes",
                    "'nous' ilə 'être' = 'sommes'.", "With 'nous' use 'sommes'."),
                gq("cg_fr_a1_3", CefrLevel.A1, "Düzgün artiklı seç (le / la / les):", "Choose the article:",
                    "J'aime ___ musique.", listOf("la", "le", "les", "un"), "la",
                    "'musique' qadın cinsidir -> 'la musique'.", "'musique' is feminine -> 'la'."),
                gq("cg_fr_a1_4", CefrLevel.A1, "'aller' felinin düzgün forması:", "Choose form of 'aller':",
                    "Tu ___ à l'école ?", listOf("vas", "vais", "va", "allez"), "vas",
                    "'tu' ilə 'aller' = 'vas'.", "With 'tu' use 'vas'.")
            )
        )

        LearningLanguage.EL -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_el_a1_1", CefrLevel.A1, "'είμαι' felinin düzgün forması:", "Choose form of 'είμαι':",
                    "Εγώ ___ από το Μπακού.", listOf("είμαι", "είσαι", "είναι", "είμαστε"), "είμαι",
                    "'εγώ' (mən) ilə 'είμαι' işlənir.", "With 'εγώ' use 'είμαι'."),
                gq("cg_el_a1_2", CefrLevel.A1, "Düzgün artiklı seç (ο / η / το):", "Choose the article:",
                    "___ καφές είναι ζεστός.", listOf("Ο", "Η", "Το", "Οι"), "Ο",
                    "'καφές' kişi cinsidir -> 'ο καφές'.", "'καφές' is masculine -> 'ο'."),
                gq("cg_el_a1_3", CefrLevel.A1, "Düzgün artiklı seç (ο / η / το):", "Choose the article:",
                    "___ πόλη είναι μεγάλη.", listOf("Η", "Ο", "Το", "Τα"), "Η",
                    "'πόλη' qadın cinsidir -> 'η πόλη'.", "'πόλη' is feminine -> 'η'.")
            )
        )

        LearningLanguage.AR -> mapOf(
            CefrLevel.A1 to listOf(
                gq("cg_ar_a1_1", CefrLevel.A1, "Düzgün şəxs əvəzliyini seç:", "Choose the pronoun:",
                    "___ طَالِبَةٌ (qadın tələbə).", listOf("هِيَ", "هُوَ", "أَنَا", "نَحْنُ"), "هِيَ",
                    "Qadın cinsi (3-cü şəxs tək) üçün 'هِيَ' işlənir.", "Feminine singular 3rd person is 'هِيَ'."),
                gq("cg_ar_a1_2", CefrLevel.A1, "Düzgün işarə əvəzliyini seç (هَذَا / هَذِهِ):", "Choose demonstrative:",
                    "___ كِتَابٌ جَدِيدٌ.", listOf("هَذَا", "هَذِهِ", "هَؤُلَاءِ", "نَحْنُ"), "هَذَا",
                    "'كِتَابٌ' kişi cinsidir -> 'هَذَا'.", "Masculine singular noun takes 'هَذَا'."),
                gq("cg_ar_a1_3", CefrLevel.A1, "Düzgün işarə əvəzliyini seç (هَذَا / هَذِهِ):", "Choose demonstrative:",
                    "___ سَيَّارَةٌ جَمِيلَةٌ.", listOf("هَذِهِ", "هَذَا", "هُوَ", "أَنْتَ"), "هَذِهِ",
                    "'ة' ilə bitən qadın cinsi isim -> 'هَذِهِ'.", "Feminine noun ending in 'ة' takes 'هَذِهِ'.")
            )
        )
    }
}
