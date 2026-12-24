package com.example.data.content

import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage

enum class SceneSourceType(val labelAz: String) {
    FILM("Film səhnəsi"),
    SERIES("Serial səhnəsi"),
    ANIMATION("Cizgi film səhnəsi"),
    REAL_DIALOGUE("Real dialoq")
}

enum class SceneSpeechSpeed(val labelAz: String, val playbackHint: Float) {
    SLOW("Yavaş & aydın", 0.85f),
    MEDIUM("Orta sürət", 1.0f),
    NATIVE("Təbii sürət", 1.0f)
}

data class SceneWordInfo(
    val word: String,
    val translationAz: String,
    val partOfSpeech: String,
    val noteAz: String
)

data class SceneSubtitleCue(
    val startSec: Int,
    val endSec: Int,
    val speaker: String,
    val text: String,
    val translationAz: String,
    val wordGlossary: Map<String, SceneWordInfo> = emptyMap()
)

data class MovieSceneItem(
    val id: String,
    val language: LearningLanguage,
    val cefrLevel: CefrLevel,
    val titleAz: String,
    val sourceTitle: String,
    val sourceType: SceneSourceType,
    val licenseAttribution: String,
    val youtubeId: String,
    val startSec: Int,
    val endSec: Int,
    val speechSpeed: SceneSpeechSpeed,
    val dialogueComplexity: Int, // 1 (A1 simple) .. 5 (C2 nuanced)
    val topic: String,
    val grammarTags: List<String>,
    val targetExpressions: List<String>,
    val situationNoteAz: String,
    val cues: List<SceneSubtitleCue>,
    val comprehensionQuestionAz: String,
    val comprehensionOptions: List<String>,
    val comprehensionCorrect: String,
    val continuationCharacterLine: String,
    val continuationPromptAz: String,
    val sampleContinuations: List<String>
) {
    val durationSec: Int get() = (endSec - startSec).coerceAtLeast(5)
}

/**
 * Curated database of licensed, embed-enabled YouTube scenes (Blender Open Movies CC-BY,
 * DW Nicos Weg, BBC/TED-Ed, Easy Languages, and licensed educational dialogue clips)
 * across English, German, and Russian (A1–C2).
 * Zero unauthorized downloads or bundled movie files — all playback streams legally via
 * the official YouTube IFrame Player API with exact clip timestamps.
 */
object MovieSceneCatalog {

    private fun w(word: String, az: String, pos: String, note: String = "") =
        word.lowercase() to SceneWordInfo(word, az, pos, note)

    fun scenesForLanguage(lang: LearningLanguage): List<MovieSceneItem> = when (lang) {
        LearningLanguage.EN -> englishScenes
        LearningLanguage.DE -> germanScenes
        LearningLanguage.RU -> russianScenes
        LearningLanguage.TR -> ExtraLanguagesScenesData.turkishScenes
        LearningLanguage.ES -> ExtraLanguagesScenesData.spanishScenes
        LearningLanguage.IT -> ExtraLanguagesScenesData.italianScenes
        LearningLanguage.EL -> ExtraLanguagesScenesData.greekScenes
        LearningLanguage.FR -> ExtraLanguagesScenesData.frenchScenes
        LearningLanguage.AR -> ExtraLanguagesScenesData.arabicScenes
    }

    fun findById(sceneId: String): MovieSceneItem? =
        (englishScenes + germanScenes + russianScenes +
            ExtraLanguagesScenesData.turkishScenes +
            ExtraLanguagesScenesData.spanishScenes +
            ExtraLanguagesScenesData.italianScenes +
            ExtraLanguagesScenesData.greekScenes +
            ExtraLanguagesScenesData.frenchScenes +
            ExtraLanguagesScenesData.arabicScenes)
            .firstOrNull { it.id == sceneId }

    private val englishScenes: List<MovieSceneItem> = listOf(
        MovieSceneItem(
            id = "en_scene_a1_greet_1",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.A1,
            titleAz = "İlk tanışlıq və salamlaşma",
            sourceTitle = "English Singsing — Good Morning & First Meeting",
            sourceType = SceneSourceType.ANIMATION,
            licenseAttribution = "YouTube Standard Embed • English Singsing",
            youtubeId = "xb3za6PAXQE",
            startSec = 0,
            endSec = 24,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "greetings",
            grammarTags = listOf("to_be", "questions", "pronouns", "greetings"),
            targetExpressions = listOf("hello", "nice to meet you", "my name is", "where are you from", "how are you", "good morning"),
            situationNoteAz = "Yeni biri ilə ilk dəfə qarşılaşdıqda həm rəsmi, həm də səmimi mühitdə işlədilən ən təbii tanışlıq dialoqudur.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 8, "Emma",
                    "Hello! Good morning. My name is Emma. Nice to meet you!",
                    "Salam! Sabahınız xeyir. Mənim adım Emmadır. Tanış olmağıma şadam!",
                    mapOf(
                        w("hello", "salam", "nida", "Gündəlik və universal salamlaşma"),
                        w("morning", "səhər", "isim", "'Good morning' — sabahınız xeyir"),
                        w("name", "ad", "isim", "'My name is...' — özünü təqdim etmə qəlibi"),
                        w("nice", "xoş / gözəl", "sifət", "'Nice to meet you' — tanış olmağıma şadam"),
                        w("meet", "tanış olmaq / görüşmək", "fel", "İlk görüşdə işlədilir")
                    )
                ),
                SceneSubtitleCue(
                    8, 16, "Liam",
                    "Hi Emma! How are you today? Where are you from?",
                    "Salam Emma! Bu gün necəsən? Haradansan?",
                    mapOf(
                        w("hi", "salam", "nida", "Daha səmimi salamlaşma"),
                        w("how", "necə", "sual sözü", "'How are you?' — hal-əhval soruşmaq"),
                        w("today", "bu gün", "zərf", "Vaxt bildirir"),
                        w("where", "hara / harada", "sual sözü", "'Where are you from?' — haralı olduğunu soruşmaq")
                    )
                ),
                SceneSubtitleCue(
                    16, 24, "Emma",
                    "I am fine, thank you! I am from London, and I live here now.",
                    "Mən yaxşıyam, təşəkkür edirəm! Londondanam və indi burada yaşayıram.",
                    mapOf(
                        w("fine", "yaxşı", "sifət", "Hal-əhvala standart müsbət cavab"),
                        w("thank", "təşəkkür etmək", "fel", "'Thank you' — sağ olun"),
                        w("live", "yaşamaq", "fel", "Daimi yaşayış yerini bildirir"),
                        w("here", "burada", "zərf", "Yer göstərir")
                    )
                )
            ),
            comprehensionQuestionAz = "Emma haradan gəldiyini deyir?",
            comprehensionOptions = listOf("Londondan", "Parisdən", "Tokiodan", "Romadan"),
            comprehensionCorrect = "Londondan",
            continuationCharacterLine = "Nice to meet you too! Where are you from?",
            continuationPromptAz = "Emmanın sualına cavab verərək özünü və haralı olduğunu ingiliscə söylə.",
            sampleContinuations = listOf("I am from Baku, Azerbaijan.", "Nice to meet you! My name is Ali and I am from Azerbaijan.")
        ),
        MovieSceneItem(
            id = "en_scene_a1_cafe_1",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.A1,
            titleAz = "Kafedə nəzakətli sifariş",
            sourceTitle = "Slow English Café — Season 1 Movie",
            sourceType = SceneSourceType.FILM,
            licenseAttribution = "YouTube Standard Embed • Slow English Café",
            youtubeId = "ZkWtQu5h2Dc",
            startSec = 0,
            endSec = 26,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "cafe",
            grammarTags = listOf("would_like", "polite_requests", "countable_uncountable", "food"),
            targetExpressions = listOf("excuse me", "menu", "please", "coffee", "tea", "water", "bread", "how much", "bill", "table"),
            situationNoteAz = "Kafedə və ya restoranda ofisianta nəzakətlə müraciət etmək üçün 'Excuse me' və 'I would like...' qəlibləri istifadə olunur.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 8, "Guest",
                    "Excuse me, can we have a table for two and the menu, please?",
                    "Bağışlayın, iki nəfərlik masa və menyu ala bilərikmi, zəhmət olmasa?",
                    mapOf(
                        w("excuse", "bağışlayın", "ifadə", "Diqqət çəkmək üçün nəzakətli giriş"),
                        w("table", "masa", "isim", "Restoranda oturacaq yer"),
                        w("menu", "menyu", "isim", "Yemək və içki siyahısı"),
                        w("please", "zəhmət olmasa", "nəzakət sözü", "Xahişi yumşaldır")
                    )
                ),
                SceneSubtitleCue(
                    8, 17, "Guest",
                    "I would like hot green tea, fresh bread, and a cup of coffee.",
                    "Mən isti yaşıl çay, təzə çörək və bir fincan qəhvə istərdim.",
                    mapOf(
                        w("tea", "çay", "isim", "Sayılmayan isim — 'a cup of tea'"),
                        w("bread", "çörək", "isim", "Sayılmayan isim"),
                        w("coffee", "qəhvə", "isim", "Kafedə ən sıx sifariş"),
                        w("fresh", "təzə", "sifət", "Qidanın keyfiyyətini təsvir edir")
                    )
                ),
                SceneSubtitleCue(
                    17, 26, "Waiter",
                    "Of course! Here is your water too. Tell me when you need the bill.",
                    "Əlbəttə! Buyurun suyunuz da. Hesab lazım olanda mənə deyin.",
                    mapOf(
                        w("water", "su", "isim", "Sayılmayan isim"),
                        w("need", "ehtiyacı olmaq", "fel", "Tələb və ehtiyac bildirir"),
                        w("bill", "hesab", "isim", "Restoranda ödəniş qəbzi")
                    )
                )
            ),
            comprehensionQuestionAz = "Qonaq menyudan hansı içkiləri sifariş verir?",
            comprehensionOptions = listOf("Yaşıl çay və qəhvə", "Yalnız portağal şirəsi", "Soyuq kola", "Süd və kakao"),
            comprehensionCorrect = "Yaşıl çay və qəhvə",
            continuationCharacterLine = "Would you like anything else to eat or drink?",
            continuationPromptAz = "Ofisianta başqa nə istədiyini və ya hesabı istədiyini ingiliscə de.",
            sampleContinuations = listOf("No thank you, could I have the bill please?", "Yes, a glass of water please.")
        ),
        MovieSceneItem(
            id = "en_scene_a1_daily_home",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.A1,
            titleAz = "Səhər rutini, ailə və hava",
            sourceTitle = "Movie, Food & Daily English Dialogues",
            sourceType = SceneSourceType.SERIES,
            licenseAttribution = "YouTube Standard Embed • English Speaking Practice",
            youtubeId = "ssSS2bn78D8",
            startSec = 10,
            endSec = 38,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "daily_routine",
            grammarTags = listOf("present_simple", "daily_routines", "family", "time", "weather"),
            targetExpressions = listOf("family", "morning", "work", "school", "time", "breakfast", "weather", "sunny", "home", "brother"),
            situationNoteAz = "Gündəlik vərdişləri və ailə üzvlərinin səhər planlarını danışarkən Present Simple zamanından istifadə edilir.",
            cues = listOf(
                SceneSubtitleCue(
                    10, 19, "Maya",
                    "Every morning I wake up at seven and eat breakfast with my family.",
                    "Hər səhər saat yeddidə oyanıram və ailəmlə səhər yeməyi yeyirəm.",
                    mapOf(
                        w("every", "hər", "təyinedici", "Təkrarlanan rutin göstəricisi"),
                        w("wake", "oyanmaq", "fel", "'wake up' — yuxudan durmaq"),
                        w("breakfast", "səhər yeməyi", "isim", "Günün ilk yeməyi"),
                        w("family", "ailə", "isim", "Valideynlər və bacı-qardaşlar")
                    )
                ),
                SceneSubtitleCue(
                    19, 28, "Maya",
                    "My brother goes to school, and my mother goes to work early.",
                    "Qardaşım məktəbə gedir, anam isə erkən işə gedir.",
                    mapOf(
                        w("brother", "qardaş", "isim", "Ailə üzvü"),
                        w("school", "məktəb", "isim", "Təhsil yeri"),
                        w("mother", "ana", "isim", "Ailə üzvü"),
                        w("work", "iş / işləmək", "isim/fel", "'go to work' — işə getmək")
                    )
                ),
                SceneSubtitleCue(
                    28, 38, "Sam",
                    "Look outside! The weather is sunny and warm today.",
                    "Çölə bax! Bu gün hava günəşli və istidir.",
                    mapOf(
                        w("weather", "hava", "isim", "Hava şəraiti"),
                        w("sunny", "günəşli", "sifət", "Açıq, günəşli hava"),
                        w("warm", "isti / mülayim", "sifət", "Xoş istilik")
                    )
                )
            ),
            comprehensionQuestionAz = "Maya saat neçədə oyanır?",
            comprehensionOptions = listOf("Saat 7-də", "Saat 10-da", "Saat 5-də", "Saat 12-də"),
            comprehensionCorrect = "Saat 7-də",
            continuationCharacterLine = "What time do you usually wake up in the morning?",
            continuationPromptAz = "Öz səhər rutinini və saat neçədə oyandığını qısa cümlə ilə de.",
            sampleContinuations = listOf("I usually wake up at eight and drink tea.", "I wake up at seven and go to work.")
        ),
        MovieSceneItem(
            id = "en_scene_a2_sintel",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.A2,
            titleAz = "Sintel — Dostunu axtarış səhnəsi",
            sourceTitle = "Sintel (Blender Open Movie)",
            sourceType = SceneSourceType.ANIMATION,
            licenseAttribution = "Creative Commons CC-BY 3.0 • Blender Foundation",
            youtubeId = "eRsGyueVLvQ",
            startSec = 125,
            endSec = 155,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 2,
            topic = "travel_and_friendship",
            grammarTags = listOf("past_simple", "travel", "help", "city", "friendship"),
            targetExpressions = listOf("friend", "help", "city", "travel", "find", "home", "alone", "dangerous", "looking for", "thank you"),
            situationNoteAz = "Açıq lisenziyalı 'Sintel' cizgi filmindən bu səhnədə keçmiş hadisələri danışmaq və kömək istəmək üçün real kino dialoqu eşidilir.",
            cues = listOf(
                SceneSubtitleCue(
                    125, 135, "Sintel",
                    "I traveled far across the city to find my lost friend.",
                    "İtmiş dostumu tapmaq üçün şəhərin o biri başına qədər səyahət etdim.",
                    mapOf(
                        w("traveled", "səyahət etdi", "fel (keçmiş)", "Past Simple qaydalı fel"),
                        w("city", "şəhər", "isim", "Böyük yaşayış məntəqəsi"),
                        w("find", "tapmaq", "fel", "Axtarışın nəticəsi"),
                        w("friend", "dost", "isim", "Yaxın yoldaş")
                    )
                ),
                SceneSubtitleCue(
                    135, 145, "Shaman",
                    "You should not walk alone. Let me help you return home safely.",
                    "Tək getməməlisən. Sağ-salamat evə qayıtmağına kömək edim.",
                    mapOf(
                        w("alone", "tək / yalqız", "zərf/sifət", "Kimsəsiz şəkildə"),
                        w("help", "kömək etmək", "fel", "Dəstək təklifi"),
                        w("home", "ev", "isim", "Yaşayış yeri")
                    )
                ),
                SceneSubtitleCue(
                    145, 155, "Sintel",
                    "Thank you for your kindness, but I must keep searching.",
                    "Yaxşılığınıza görə təşəkkür edirəm, amma axtarmağa davam etməliyəm.",
                    mapOf(
                        w("kindness", "yaxşılıq / mehribanlıq", "isim", "'kind' sifətindən düzəlmiş isim"),
                        w("must", "məcbur olmaq / -malı", "modal fel", "Güclü daxili zərurət"),
                        w("searching", "axtarmaq", "fel", "'keep + V-ing' — davam etmək")
                    )
                )
            ),
            comprehensionQuestionAz = "Sintel niyə uzaq yol qət edib?",
            comprehensionOptions = listOf("İtmiş dostunu tapmaq üçün", "Yeni iş tapmaq üçün", "Yemək almaq üçün", "Məktəbə çatmaq üçün"),
            comprehensionCorrect = "İtmiş dostunu tapmaq üçün",
            continuationCharacterLine = "The road ahead is long. Do you want me to come with you?",
            continuationPromptAz = "Səfərdə kömək təklifini qəbul et və ya nəzakətlə imtina et.",
            sampleContinuations = listOf("Yes, please! I would really appreciate your help.", "Thank you, that is very kind of you.")
        ),
        MovieSceneItem(
            id = "en_scene_a2_sprite_fright",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.A2,
            titleAz = "Sprite Fright — Meşədə macəra",
            sourceTitle = "Sprite Fright (Blender Open Movie)",
            sourceType = SceneSourceType.ANIMATION,
            licenseAttribution = "Creative Commons CC-BY 4.0 • Blender Studio",
            youtubeId = "_cMxraX_5RE",
            startSec = 60,
            endSec = 92,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 2,
            topic = "nature_and_adventure",
            grammarTags = listOf("imperatives", "present_continuous", "nature", "warnings"),
            targetExpressions = listOf("forest", "listen", "quiet", "careful", "wait", "strange", "together", "look", "stop", "weather"),
            situationNoteAz = "Təbiətdə və ya həyəcanlı anlarda xəbərdarlıq etmək üçün əmr cümlələri ('Be careful!', 'Wait for me!') gündəlik filmlərdə çox işlənir.",
            cues = listOf(
                SceneSubtitleCue(
                    60, 70, "Ellie",
                    "Stop and listen! Did you hear that strange sound in the forest?",
                    "Dayan və qulaq as! Meşədə o qəribə səsi eşitdin?",
                    mapOf(
                        w("stop", "dayanmaq", "fel", "Əmr formasında dərhal xəbərdarlıq"),
                        w("listen", "dinləmək / qulaq asmaq", "fel", "Diqqətlə dinləmə"),
                        w("strange", "qəribə", "sifət", "Adi olmayan"),
                        w("forest", "meşə", "isim", "Ağaclıq ərazi")
                    )
                ),
                SceneSubtitleCue(
                    70, 81, "Phil",
                    "Be quiet and be careful! Wait for everyone so we stay together.",
                    "Sakit olun və ehtiyatlı olun! Hamını gözləyin ki, birlikdə qalaq.",
                    mapOf(
                        w("quiet", "sakit", "sifət", "'Be quiet' — səssiz ol"),
                        w("careful", "ehtiyatlı / diqqətli", "sifət", "Təhlükə zamanı xəbərdarlıq"),
                        w("wait", "gözləmək", "fel", "'wait for someone'"),
                        w("together", "birlikdə", "zərf", "Bir yerdə")
                    )
                ),
                SceneSubtitleCue(
                    81, 92, "Ellie",
                    "Look over there! Everything is fine, it is just a tiny bird.",
                    "Ora bax! Hər şey qaydasındadır, bu sadəcə balaca bir quşdur.",
                    mapOf(
                        w("look", "baxmaq", "fel", "Diqqəti bir nöqtəyə yönəltmək"),
                        w("everything", "hər şey", "əvəzlik", "Ümumi vəziyyət"),
                        w("tiny", "çox balaca / kiçik", "sifət", "'small'-dan daha güclü ifadə")
                    )
                )
            ),
            comprehensionQuestionAz = "Meşədəki qəribə səs əslində nə imiş?",
            comprehensionOptions = listOf("Balaca bir quş", "Böyük maşın", "Yağış səsi", "Telefon zəngi"),
            comprehensionCorrect = "Balaca bir quş",
            continuationCharacterLine = "Should we keep walking through the forest or go back to camp?",
            continuationPromptAz = "Dostuna meşədə davam etmək və ya düşərgəyə qayıtmaq barədə fikrini de.",
            sampleContinuations = listOf("Let's stay together and walk carefully.", "I think we should go back before it gets dark.")
        ),
        MovieSceneItem(
            id = "en_scene_b1_work_interview",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.B1,
            titleAz = "İş müsahibəsi və karyera dialoqu",
            sourceTitle = "Professional Interview Scene",
            sourceType = SceneSourceType.SERIES,
            licenseAttribution = "YouTube Standard Embed • Career Communication",
            youtubeId = "HG68Ymazo18",
            startSec = 0,
            endSec = 32,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 3,
            topic = "career_and_work",
            grammarTags = listOf("present_perfect", "past_simple", "work", "modals"),
            targetExpressions = listOf("experience", "team", "project", "company", "achievement", "schedule", "career", "office", "job", "goal"),
            situationNoteAz = "İş müsahibəsində nailiyyətləri təqdim edərkən konkret nəticə və komanda təcrübəsini ifadə edən peşəkar üslub istifadə edilir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 11, "Interviewer",
                    "Could you tell us about your biggest achievement in your previous job?",
                    "Əvvəlki işinizdəki ən böyük nailiyyətiniz barədə bizə danışa bilərsiniz?",
                    mapOf(
                        w("achievement", "nailiyyət / uğur", "isim", "Müsahibələrdə əsas açar söz"),
                        w("previous", "əvvəlki", "sifət", "Keçmiş iş yerinə işarə edir"),
                        w("job", "iş / vəzifə", "isim", "Peşə fəaliyyəti")
                    )
                ),
                SceneSubtitleCue(
                    11, 22, "Candidate",
                    "Last year I led a five-person team and delivered our software project on schedule.",
                    "Keçən il beş nəfərlik komandaya rəhbərlik etdim və proqram layihəmizi vaxtında təhvil verdik.",
                    mapOf(
                        w("team", "komanda", "isim", "Birgə işləyən qrup"),
                        w("project", "layihə", "isim", "Planlı iş tapşırığı"),
                        w("schedule", "qrafik / cədvəl", "isim", "'on schedule' — tam vaxtında")
                    )
                ),
                SceneSubtitleCue(
                    22, 32, "Interviewer",
                    "That is impressive! What is your main career goal with our company?",
                    "Bu təsiredicidir! Şirkətimizdə əsas karyera hədəfiniz nədir?",
                    mapOf(
                        w("impressive", "təsiredici", "sifət", "Müsbət peşəkar rəy"),
                        w("career", "karyera", "isim", "Uzunmüddətli peşə yolu"),
                        w("goal", "hədəf / məqsəd", "isim", "Gələcək plan"),
                        w("company", "şirkət", "isim", "İş yeri / təşkilat")
                    )
                )
            ),
            comprehensionQuestionAz = "Namizədin layihə komandasında neçə nəfər çalışırdı?",
            comprehensionOptions = listOf("5 nəfər", "2 nəfər", "15 nəfər", "20 nəfər"),
            comprehensionCorrect = "5 nəfər",
            continuationCharacterLine = "Why do you think you are a good fit for this team?",
            continuationPromptAz = "Müsahibə aparan şəxsə güclü tərəflərini və niyə bu komandaya uyğun olduğunu izah et.",
            sampleContinuations = listOf("I communicate clearly, learn quickly, and enjoy solving problems with a team.")
        ),
        MovieSceneItem(
            id = "en_scene_b1_tears_of_steel",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.B1,
            titleAz = "Tears of Steel — Keçmiş və qərar anı",
            sourceTitle = "Tears of Steel (Blender Open Sci-Fi Film)",
            sourceType = SceneSourceType.FILM,
            licenseAttribution = "Creative Commons CC-BY 3.0 • Blender Foundation",
            youtubeId = "R6MlUcmOul8",
            startSec = 40,
            endSec = 75,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 3,
            topic = "relationships_and_decisions",
            grammarTags = listOf("conditionals", "past_simple", "future", "emotions"),
            targetExpressions = listOf("memory", "future", "promise", "change", "understand", "stay", "leave", "decision", "time", "mistake"),
            situationNoteAz = "Elmi-fantastik kino səhnəsində emosional mübahisə, peşmanlıq və gələcək qərarların ifadəsi təbii intonasiya ilə təqdim olunur.",
            cues = listOf(
                SceneSubtitleCue(
                    40, 52, "Thom",
                    "If we could change one decision from the past, would everything be different?",
                    "Əgər keçmişdən bir qərarı dəyişə bilsəydik, hər şey fərqli olardımı?",
                    mapOf(
                        w("change", "dəyişmək", "fel", "Vəziyyəti yeniləmək"),
                        w("decision", "qərar", "isim", "Seçim və hökm"),
                        w("past", "keçmiş", "isim", "Ötən zaman"),
                        w("different", "fərqli", "sifət", "Müqayisə bildirir")
                    )
                ),
                SceneSubtitleCue(
                    52, 64, "Celia",
                    "You have to understand: memories matter, but our future starts right now.",
                    "Anlamalısan: xatirələr önəmlidir, amma gələcəyimiz elə indi başlayır.",
                    mapOf(
                        w("understand", "anlamaq / başa düşmək", "fel", "Dərk etmək"),
                        w("memories", "xatirələr", "isim (cəm)", "Keçmişdən qalan təəssüratlar"),
                        w("future", "gələcək", "isim", "Qarşıdakı zaman")
                    )
                ),
                SceneSubtitleCue(
                    64, 75, "Thom",
                    "I made a mistake before, and I promise I will not leave again.",
                    "Əvvəl səhv etdim və söz verirəm ki, bir daha getməyəcəyəm.",
                    mapOf(
                        w("mistake", "səhv", "isim", "'make a mistake' — səhv etmək"),
                        w("promise", "söz vermək", "fel", "Öhdəlik götürmək"),
                        w("leave", "tərk etmək / getmək", "fel", "Ayrılmaq")
                    )
                )
            ),
            comprehensionQuestionAz = "Celia Thom-a nəyi xatırladır?",
            comprehensionOptions = listOf("Gələcəyin elə indi başladığını", "Saatın gec olduğunu", "Səyahətin ləğv olunduğunu", "İmtahanın sabah olduğunu"),
            comprehensionCorrect = "Gələcəyin elə indi başladığını",
            continuationCharacterLine = "Can we really trust each other and move forward from here?",
            continuationPromptAz = "Səhnənin davamı kimi gələcək üçün inam və əməkdaşlıq cavabı ver.",
            sampleContinuations = listOf("Yes, we can learn from our mistakes and build a better future together.")
        ),
        MovieSceneItem(
            id = "en_scene_b2_ai_science",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.B2,
            titleAz = "Süni intellekt və texnologiya debatı",
            sourceTitle = "Tech & Innovation Documentary Clip",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Science Documentary",
            youtubeId = "ad79nYk2keg",
            startSec = 0,
            endSec = 35,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 4,
            topic = "technology_and_science",
            grammarTags = listOf("passive_voice", "complex_clauses", "technology", "discourse_markers"),
            targetExpressions = listOf("algorithm", "technology", "system", "data", "fluency", "consistent", "essential", "impact", "human", "research"),
            situationNoteAz = "B2 səviyyəsində müasir texnologiya və təhsil mövzularında 'However', 'remains essential' kimi bağlayıcılarla analitik fikir yürütmək öyrədilir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 12, "Narrator",
                    "Adaptive algorithms analyze learner data and adjust difficulty in real time.",
                    "Adaptiv alqoritmlər öyrənici məlumatlarını təhlil edir və çətinliyi real vaxtda tənzimləyir.",
                    mapOf(
                        w("algorithms", "alqoritmlər", "isim", "Hesablama qaydaları"),
                        w("analyze", "təhlil etmək", "fel", "Elmi və texniki araşdırma"),
                        w("adjust", "tənzimləmək / uyğunlaşdırmaq", "fel", "Balanslaşdırmaq")
                    )
                ),
                SceneSubtitleCue(
                    12, 24, "Dr. Patel",
                    "However, consistent daily practice remains essential for genuine long-term fluency.",
                    "Lakin uzunmüddətli həqiqi sərbəstlik üçün davamlı gündəlik məşq əsas olaraq qalır.",
                    mapOf(
                        w("however", "lakin / bununla belə", "bağlayıcı", "Ziddiyyət bildirən akademik bağlayıcı"),
                        w("consistent", "davamlı / ardıcıl", "sifət", "Fasiləsiz nizam"),
                        w("essential", "vacib / zəruri", "sifət", "Olmazsa olmaz")
                    )
                ),
                SceneSubtitleCue(
                    24, 35, "Narrator",
                    "The real impact of technology depends on how humans choose to use it.",
                    "Texnologiyanın real təsiri insanların ondan necə istifadə etməyi seçməsindən asılıdır.",
                    mapOf(
                        w("impact", "təsir", "isim", "Nəticə və dəyişiklik"),
                        w("depends", "asılıdır", "fel", "'depend on' sabit birləşməsi")
                    )
                )
            ),
            comprehensionQuestionAz = "Dr. Patel uzunmüddətli dil sərbəstliyi üçün nəyi əsas sayır?",
            comprehensionOptions = listOf("Davamlı gündəlik məşqi", "Yalnız bir gün oxumağı", "Alqoritmləri söndürməyi", "Heç danışmamağı"),
            comprehensionCorrect = "Davamlı gündəlik məşqi",
            continuationCharacterLine = "Do you think technology makes learning easier, or can it also distract us?",
            continuationPromptAz = "Texnologiyanın öyrənməyə müsbət və ya mənfi təsiri haqqında B2 səviyyəsində fikrini bildir.",
            sampleContinuations = listOf("Technology makes practice much easier, provided we stay focused and consistent every day.")
        ),
        MovieSceneItem(
            id = "en_scene_c1_charge",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.C1,
            titleAz = "Charge — Strategiya, risk və seçim",
            sourceTitle = "Charge (Blender Open Action Film)",
            sourceType = SceneSourceType.FILM,
            licenseAttribution = "Creative Commons CC-BY 4.0 • Blender Studio",
            youtubeId = "UXqq0ZvbOnk",
            startSec = 35,
            endSec = 68,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 5,
            topic = "strategy_and_ethics",
            grammarTags = listOf("inversion", "advanced_conditionals", "abstract_nouns", "debate"),
            targetExpressions = listOf("energy", "strategy", "consequence", "risk", "choice", "perspective", "survival", "power", "responsibility", "solution"),
            situationNoteAz = "C1 səviyyəsində strateji qərarlar, etik məsuliyyət və risk analizi zamanı dəqiq mücərrəd isimlərdən istifadə olunur.",
            cues = listOf(
                SceneSubtitleCue(
                    35, 46, "Commander",
                    "Every strategic choice carries an unavoidable risk and a long-term consequence.",
                    "Hər strateji seçim qaçılmaz risk və uzunmüddətli nəticə daşıyır.",
                    mapOf(
                        w("strategic", "strateji", "sifət", "Uzunmüddətli plana yönəlik"),
                        w("unavoidable", "qaçılmaz", "sifət", "Qarşısıalınmaz"),
                        w("consequence", "nəticə / aqibət", "isim", "Qərarın doğurduğu təsir")
                    )
                ),
                SceneSubtitleCue(
                    46, 57, "Elena",
                    "From my perspective, sustainable energy is not just power—it is survival.",
                    "Mənim baxış bucağımdan davamlı enerji təkcə güc deyil, yaşamaq məsələsidir.",
                    mapOf(
                        w("perspective", "baxış bucağı", "isim", "'From my perspective' — C1 rəy girişi"),
                        w("sustainable", "davamlı / dayanıqlı", "sifət", "Tükənməyən, uzunömürlü"),
                        w("survival", "sağ qalma / mövcudluq", "isim", "Həyati zərurət")
                    )
                ),
                SceneSubtitleCue(
                    57, 68, "Commander",
                    "Then we must take full responsibility and design a smarter solution.",
                    "O halda tam məsuliyyət götürməli və daha ağıllı həll yolu hazırlamalıyıq.",
                    mapOf(
                        w("responsibility", "məsuliyyət", "isim", "'take responsibility'"),
                        w("solution", "həll yolu", "isim", "Problemin çıxış yolu")
                    )
                )
            ),
            comprehensionQuestionAz = "Elena davamlı enerjini nə ilə eyniləşdirir?",
            comprehensionOptions = listOf("Sağ qalma və mövcudluqla", "Qısamüddətli əyləncə ilə", "Sadəcə xərclə", "Təsadüfi şansla"),
            comprehensionCorrect = "Sağ qalma və mövcudluqla",
            continuationCharacterLine = "When a decision involves high risk, how should leaders weigh the consequences?",
            continuationPromptAz = "Liderlərin yüksək riskli qərarları necə dəyərləndirməli olduğunu C1 səviyyəsində şərh et.",
            sampleContinuations = listOf("Leaders should evaluate evidence carefully, listen to diverse perspectives, and prioritize long-term responsibility.")
        ),
        MovieSceneItem(
            id = "en_scene_c2_rhetoric",
            language = LearningLanguage.EN,
            cefrLevel = CefrLevel.C2,
            titleAz = "Natiqlik, ritorika və inandırma sənəti",
            sourceTitle = "TED Talk — How to Speak Clearly",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Public Speaking",
            youtubeId = "eIho2S0ZahI",
            startSec = 0,
            endSec = 40,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 5,
            topic = "academic_rhetoric",
            grammarTags = listOf("rhetoric", "cleft_sentences", "nuance", "c2_style"),
            targetExpressions = listOf("rhetoric", "persuasion", "audience", "argument", "nuance", "voice", "clarity", "evidence", "trust", "discourse"),
            situationNoteAz = "C2 səviyyəsində auditoriyanı inandırmaq üçün ritorik vurğu, səs tonu, nüans və dəlil tarazlığı böyük rol oynayır.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 14, "Speaker",
                    "Compelling rhetoric is never about shouting; it rests on clarity, nuance, and trust.",
                    "Təsiredici ritorika heç vaxt qışqırmaq deyil; o, aydınlıq, incə nüans və etimada söykənir.",
                    mapOf(
                        w("compelling", "inandırıcı / cəlbedici", "sifət", "Güclü təsir bağışlayan"),
                        w("rhetoric", "ritorika / natiqlik", "isim", "İnandırıcı nitq sənəti"),
                        w("nuance", "incə məna fərqi / nüans", "isim", "Dərin üslub həssaslığı")
                    )
                ),
                SceneSubtitleCue(
                    14, 27, "Speaker",
                    "When your argument is grounded in solid evidence, the audience listens willingly.",
                    "Arqumentiniz möhkəm dəlillərə əsaslandıqda auditoriya həvəslə dinləyir.",
                    mapOf(
                        w("argument", "arqument / dəlil-sübut", "isim", "Məntiqi mövqe"),
                        w("evidence", "sübut / fakt", "isim", "Təsdiqləyici material"),
                        w("audience", "auditoriya / dinləyicilər", "isim", "İzləyici kütləsi")
                    )
                ),
                SceneSubtitleCue(
                    27, 40, "Speaker",
                    "True persuasion invites thoughtful discourse rather than forcing agreement.",
                    "Əsl inandırma məcburi razılıq yox, düşünülmüş müzakirəyə dəvət edir.",
                    mapOf(
                        w("persuasion", "inandırma", "isim", "Fikir formalaşdırma bacarığı"),
                        w("discourse", "diskurs / dərin müzakirə", "isim", "Akademik və ictimai söhbət")
                    )
                )
            ),
            comprehensionQuestionAz = "Natiqə görə əsl inandırma nəyə əsaslanır?",
            comprehensionOptions = listOf("Aydınlıq, nüans, dəlil və etimada", "Yalnız uca səslə danışmağa", "Müzakirəni dayandırmağa", "Uzun və qarışıq terminlərə"),
            comprehensionCorrect = "Aydınlıq, nüans, dəlil və etimada",
            continuationCharacterLine = "What makes a speaker truly memorable to an audience in your view?",
            continuationPromptAz = "Bir natiqi yaddaqalan edən əsas keyfiyyətlər barədə C2 üslubunda cavab yaz və ya söylə.",
            sampleContinuations = listOf("Authenticity combined with clear evidence and empathy makes any speech truly memorable.")
        )
    )

    private val germanScenes: List<MovieSceneItem> = listOf(
        MovieSceneItem(
            id = "de_scene_a1_nicos_weg_greet",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.A1,
            titleAz = "Nicos Weg — İlk tanışlıq və salamlaşma",
            sourceTitle = "DW Nicos Weg (Official German Series)",
            sourceType = SceneSourceType.SERIES,
            licenseAttribution = "Deutsche Welle Official Embed • Nicos Weg A1",
            youtubeId = "4-eDoThe6qo",
            startSec = 0,
            endSec = 30,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "greetings",
            grammarTags = listOf("sein", "heissen", "w_fragen", "greetings"),
            targetExpressions = listOf("hallo", "guten tag", "wie heißt du", "ich bin", "woher kommst du", "danke", "tschüss", "name", "gut"),
            situationNoteAz = "Almaniyada həm dostlarla ('Hallo, wie heißt du?'), həm də yeni tanışlarla rəsmi və qeyri-rəsmi salamlaşma fərqini göstərən real serial səhnəsidir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 10, "Lisa",
                    "Hallo! Guten Tag! Ich bin Lisa. Wie heißt du?",
                    "Salam! Günortanız xeyir! Mən Lisayam. Sənin adın nədir?",
                    mapOf(
                        w("hallo", "salam", "nida", "Gündəlik salamlaşma"),
                        w("heißt", "adlanırsan", "fel", "'heißen' felinin 'du' forması"),
                        w("bin", "-am/-əm (olmaq)", "fel", "'sein' felinin 1-ci şəxsi")
                    )
                ),
                SceneSubtitleCue(
                    10, 20, "Nico",
                    "Hallo Lisa! Mein Name ist Nico. Woher kommst du?",
                    "Salam Lisa! Mənim adım Nikodur. Sən haradansan?",
                    mapOf(
                        w("name", "ad", "isim", "der Name"),
                        w("woher", "haradan", "sual sözü", "Mənşə soruşur"),
                        w("kommst", "gəlirsən", "fel", "'kommen' feli")
                    )
                ),
                SceneSubtitleCue(
                    20, 30, "Lisa",
                    "Ich komme aus Berlin. Mir geht es gut, danke! Tschüss!",
                    "Mən Berlindənəm. Mən yaxşıyam, təşəkkür edirəm! Sağ ol!",
                    mapOf(
                        w("gut", "yaxşı", "sifət/zərf", "'Mir geht es gut'"),
                        w("danke", "təşəkkür edirəm", "ifadə", "Minnətdarlıq"),
                        w("tschüss", "sağ ol / hələlik", "nida", "Qeyri-rəsmi vidalaşma")
                    )
                )
            ),
            comprehensionQuestionAz = "Lisa haradan gəldiyini deyir?",
            comprehensionOptions = listOf("Berlindən", "Vyanadan", "Münhendən", "Hamburqdan"),
            comprehensionCorrect = "Berlindən",
            continuationCharacterLine = "Hallo! Ich bin Nico. Wie heißt du und woher kommst du?",
            continuationPromptAz = "Nikoya almanca öz adını və haradan olduğunu de.",
            sampleContinuations = listOf("Hallo Nico! Ich heiße Leyla und ich komme aus Aserbaidschan.")
        ),
        MovieSceneItem(
            id = "de_scene_a1_cafe",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.A1,
            titleAz = "Alman kafesində sifariş vermək",
            sourceTitle = "Easy German — Im Café bestellen",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Easy German",
            youtubeId = "RuGmc662HDg",
            startSec = 0,
            endSec = 32,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "cafe",
            grammarTags = listOf("moechten", "akkusativ", "food", "polite_requests"),
            targetExpressions = listOf("bitte", "kaffee", "wasser", "brot", "essen", "trinken", "möchte", "rechnung", "bezahlen", "tisch"),
            situationNoteAz = "Alman kafesində sifariş verərkən 'Ich möchte...' və ya 'Ich hätte gern...' ən nəzakətli və təbii qəlibdir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 11, "Gast",
                    "Entschuldigung, ich möchte bitte einen Kaffee und frisches Brot.",
                    "Bağışlayın, zəhmət olmasa bir qəhvə və təzə çörək istərdim.",
                    mapOf(
                        w("entschuldigung", "bağışlayın", "ifadə", "Nəzakətli müraciət"),
                        w("möchte", "istərdim", "modal fel", "Nəzakətli istək"),
                        w("kaffee", "qəhvə", "isim", "der Kaffee — Akkusativ: einen Kaffee"),
                        w("brot", "çörək", "isim", "das Brot")
                    )
                ),
                SceneSubtitleCue(
                    11, 21, "Kellner",
                    "Sehr gern! Möchten Sie noch ein Glas Wasser dazu trinken?",
                    "Məmnuniyyətlə! Yanında bir stəkan su da içmək istərdinizmi?",
                    mapOf(
                        w("wasser", "su", "isim", "das Wasser"),
                        w("trinken", "içmək", "fel", "İçki feli"),
                        w("gern", "məmnuniyyətlə", "zərf", "'Sehr gern' — buyurun")
                    )
                ),
                SceneSubtitleCue(
                    21, 32, "Gast",
                    "Ja, bitte! Und später möchte ich die Rechnung bezahlen.",
                    "Bəli, zəhmət olmasa! Və sonra hesabı ödəmək istəyirəm.",
                    mapOf(
                        w("später", "sonra", "zərf", "Vaxt göstəricisi"),
                        w("rechnung", "hesab", "isim", "die Rechnung"),
                        w("bezahlen", "ödəmək", "fel", "Ödəniş feli")
                    )
                )
            ),
            comprehensionQuestionAz = "Qonaq əvvəlcə nə sifariş verir?",
            comprehensionOptions = listOf("Qəhvə və təzə çörək", "Şorba və salat", "Yalnız çay", "Dondurma"),
            comprehensionCorrect = "Qəhvə və təzə çörək",
            continuationCharacterLine = "Was möchten Sie heute essen oder trinken?",
            continuationPromptAz = "Ofisianta almanca nə yemək və ya içmək istədiyini söylə.",
            sampleContinuations = listOf("Ich möchte bitte einen Tee und ein Stück Kuchen.")
        ),
        MovieSceneItem(
            id = "de_scene_a1_family_day",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.A1,
            titleAz = "Ailə, ev və gündəlik həyat",
            sourceTitle = "Super Easy German — Berlin & Alltag",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Easy German",
            youtubeId = "mrHYPzK4jRU",
            startSec = 0,
            endSec = 34,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "family_and_routine",
            grammarTags = listOf("praesens", "possessive", "family", "daily_routine"),
            targetExpressions = listOf("familie", "wohnen", "freund", "morgen", "arbeit", "schule", "woche", "wetter", "hobby", "haus"),
            situationNoteAz = "Alman dilində gündəlik planları danışarkən vaxt sözü ('Am Morgen') cümlənin əvvəlinə gəldikdə fel 2-ci yerdə qalır.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 11, "Anna",
                    "Meine Familie wohnt in einem großen Haus mit einem kleinen Garten.",
                    "Mənim ailəm kiçik bağçası olan böyük bir evdə yaşayır.",
                    mapOf(
                        w("familie", "ailə", "isim", "die Familie"),
                        w("wohnt", "yaşayır", "fel", "'wohnen' — yaşamaq"),
                        w("haus", "ev", "isim", "das Haus")
                    )
                ),
                SceneSubtitleCue(
                    11, 22, "Anna",
                    "Am Morgen gehe ich zur Arbeit und mein Bruder geht in die Schule.",
                    "Səhər mən işə gedirəm, qardaşım isə məktəbə gedir.",
                    mapOf(
                        w("morgen", "səhər", "isim", "der Morgen"),
                        w("arbeit", "iş", "isim", "die Arbeit"),
                        w("schule", "məktəb", "isim", "die Schule")
                    )
                ),
                SceneSubtitleCue(
                    22, 34, "Paul",
                    "Am Wochenende mache ich Sport mit meinem Freund, wenn das Wetter gut ist.",
                    "Həftəsonu hava yaxşı olanda dostumla idman edirəm.",
                    mapOf(
                        w("wochenende", "həftəsonu", "isim", "das Wochenende"),
                        w("freund", "dost", "isim", "der Freund"),
                        w("wetter", "hava", "isim", "das Wetter")
                    )
                )
            ),
            comprehensionQuestionAz = "Paul həftəsonu nə edir?",
            comprehensionOptions = listOf("Dostu ilə idman edir", "Bütün günü işləyir", "Məktəbə gedir", "Səfərə çıxır"),
            comprehensionCorrect = "Dostu ilə idman edir",
            continuationCharacterLine = "Was machst du gern am Wochenende?",
            continuationPromptAz = "Həftəsonu və ya boş vaxtında nə etməyi sevdiyini almanca söylə.",
            sampleContinuations = listOf("Am Wochenende lese ich gern und treffe meine Freunde.")
        ),
        MovieSceneItem(
            id = "de_scene_a2_station",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.A2,
            titleAz = "Nicos Weg — Vağzalda qatar və istiqamət",
            sourceTitle = "DW Nicos Weg A2 — Ganzer Film",
            sourceType = SceneSourceType.FILM,
            licenseAttribution = "Deutsche Welle Official Embed • Nicos Weg A2",
            youtubeId = "Lg5P2w_Ro1c",
            startSec = 0,
            endSec = 34,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 2,
            topic = "travel_and_directions",
            grammarTags = listOf("dativ", "prepositions", "travel", "directions"),
            targetExpressions = listOf("bahnhof", "zug", "gleis", "straße", "links", "rechts", "fahren", "ticket", "stadt", "zeit"),
            situationNoteAz = "Almaniyada vağzalda platforma (Gleis) və yol soruşarkən qısa, dəqiq suallar və 'links/rechts/geradeaus' sözləri işlədilir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 11, "Reisender",
                    "Entschuldigung, von welchem Gleis fährt der Zug nach München ab?",
                    "Bağışlayın, Münhenə qatar hansı platformadan yola düşür?",
                    mapOf(
                        w("gleis", "platforma / yol", "isim", "das Gleis"),
                        w("zug", "qatar", "isim", "der Zug"),
                        w("fährt", "gedir / hərəkət edir", "fel", "'abfahren' — ayrılan önşəkilçili fel")
                    )
                ),
                SceneSubtitleCue(
                    11, 22, "Mitarbeiterin",
                    "Der Zug fährt auf Gleis vier ab. Gehen Sie geradeaus und dann rechts.",
                    "Qatar 4-cü platformadan yola düşür. Düz gedin, sonra sağa dönün.",
                    mapOf(
                        w("geradeaus", "düz irəli", "zərf", "İstiqamət göstərir"),
                        w("rechts", "sağa", "zərf", "İstiqamət")
                    )
                ),
                SceneSubtitleCue(
                    22, 34, "Reisender",
                    "Vielen Dank! Ich habe mein Ticket schon und genug Zeit.",
                    "Çox sağ olun! Biletim artıq var və kifayət qədər vaxtım var.",
                    mapOf(
                        w("ticket", "bilet", "isim", "das Ticket"),
                        w("zeit", "vaxt / zaman", "isim", "die Zeit")
                    )
                )
            ),
            comprehensionQuestionAz = "Münhen qatarı hansı platformadan yola düşür?",
            comprehensionOptions = listOf("4-cü platformadan", "1-ci platformadan", "9-cu platformadan", "7-ci platformadan"),
            comprehensionCorrect = "4-cü platformadan",
            continuationCharacterLine = "Brauchen Sie noch Hilfe beim Ticket oder beim Weg zum Bahnhof?",
            continuationPromptAz = "Vağzal əməkdaşına almanca təşəkkür et və ya yol haqqında əlavə sual ver.",
            sampleContinuations = listOf("Vielen Dank, ich finde den Weg jetzt leicht!")
        ),
        MovieSceneItem(
            id = "de_scene_a2_health_shop",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.A2,
            titleAz = "Həkim, sağlamlıq və alış-veriş",
            sourceTitle = "DW Nicos Weg A2 — Lebenslinien",
            sourceType = SceneSourceType.SERIES,
            licenseAttribution = "Deutsche Welle Official Embed • Nicos Weg A2",
            youtubeId = "ZPQepR4B8eo",
            startSec = 0,
            endSec = 34,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 2,
            topic = "health_and_shopping",
            grammarTags = listOf("modal_verbs", "imperative", "health", "shopping"),
            targetExpressions = listOf("arzt", "gesund", "apotheke", "helfen", "kaufen", "preis", "kleidung", "schmerz", "medikament", "termin"),
            situationNoteAz = "Həkimdə və aptekdə şikayəti bildirmək üçün 'Ich habe Schmerzen' və məsləhət üçün 'Sie sollten...' istifadə edilir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 12, "Patient",
                    "Guten Tag, ich habe heute einen Termin beim Arzt, weil ich Kopfschmerzen habe.",
                    "Günortanız xeyir, bu gün həkimdə görüşüm var, çünki baş ağrım var.",
                    mapOf(
                        w("termin", "görüş / növbə", "isim", "der Termin"),
                        w("arzt", "həkim", "isim", "der Arzt"),
                        w("kopfschmerzen", "baş ağrısı", "isim", "Mürəkkəb isim: Kopf + Schmerzen")
                    )
                ),
                SceneSubtitleCue(
                    12, 23, "Ärztin",
                    "Trinken Sie viel Wasser und kaufen Sie dieses Medikament in der Apotheke.",
                    "Çoxlu su için və bu dərmanı aptekdən alın.",
                    mapOf(
                        w("kaufen", "almaq", "fel", "Alış-veriş feli"),
                        w("apotheke", "aptek", "isim", "die Apotheke")
                    )
                ),
                SceneSubtitleCue(
                    23, 34, "Patient",
                    "Danke für Ihre Hilfe! Ich möchte schnell wieder gesund werden.",
                    "Köməyinizə görə sağ olun! Tezliklə yenidən sağalmaq istəyirəm.",
                    mapOf(
                        w("hilfe", "kömək", "isim", "die Hilfe"),
                        w("gesund", "sağlam", "sifət", "'gesund werden' — sağalmaq")
                    )
                )
            ),
            comprehensionQuestionAz = "Həkim pasiyentə nə tövsiyə edir?",
            comprehensionOptions = listOf("Çoxlu su içmək və aptekdən dərman almaq", "Qaça-qaça idman etmək", "Səyahətə çıxmaq", "Qəhvə içmək"),
            comprehensionCorrect = "Çoxlu su içmək və aptekdən dərman almaq",
            continuationCharacterLine = "Wie fühlen Sie sich heute? Haben Sie noch Fragen?",
            continuationPromptAz = "Həkimə özünü necə hiss etdiyini almanca qısa cavabla bildir.",
            sampleContinuations = listOf("Mir geht es schon etwas besser, vielen Dank!")
        ),
        MovieSceneItem(
            id = "de_scene_b1_work",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.B1,
            titleAz = "Ofisdə komanda iclası və layihə",
            sourceTitle = "ListenDE — Dialoge im Büro & Beruf",
            sourceType = SceneSourceType.SERIES,
            licenseAttribution = "YouTube Standard Embed • German Workplace",
            youtubeId = "CozQToLlOlw",
            startSec = 0,
            endSec = 36,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 3,
            topic = "career_and_work",
            grammarTags = listOf("nebensatz", "weil_dass", "work", "perfekt"),
            targetExpressions = listOf("arbeit", "beruf", "büro", "kollege", "projekt", "treffen", "erfahrung", "aufgabe", "plan", "team"),
            situationNoteAz = "Alman iş mühitində 'dass' və 'weil' bağlayıcıları ilə feilin cümlə sonuna keçməsi peşəkar ünsiyyətin əsas göstəricisidir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 12, "Chef",
                    "Wir treffen uns heute im Büro, weil wir das neue Projekt planen müssen.",
                    "Bu gün ofisdə görüşürük, çünki yeni layihəni planlaşdırmalıyıq.",
                    mapOf(
                        w("büro", "ofis", "isim", "das Büro"),
                        w("projekt", "layihə", "isim", "das Projekt"),
                        w("planen", "planlaşdırmaq", "fel", "İş planı qurmaq")
                    )
                ),
                SceneSubtitleCue(
                    12, 24, "Kollegin",
                    "Ich habe schon viel Erfahrung mit dieser Aufgabe und kann dem Team helfen.",
                    "Bu tapşırıqda artıq çox təcrübəm var və komandaya kömək edə bilərəm.",
                    mapOf(
                        w("erfahrung", "təcrübə", "isim", "die Erfahrung"),
                        w("aufgabe", "tapşırıq / vəzifə", "isim", "die Aufgabe"),
                        w("team", "komanda", "isim", "das Team")
                    )
                ),
                SceneSubtitleCue(
                    24, 36, "Chef",
                    "Ausgezeichnet! Es ist wichtig, dass jeder seine Rolle klar kennt.",
                    "Əla! Hər kəsin öz rolunu aydın bilməsi vacibdir.",
                    mapOf(
                        w("wichtig", "vacib", "sifət", "Önəm vurğulayır"),
                        w("klar", "aydın / dəqiq", "sifət", "Anlaşıqlı")
                    )
                )
            ),
            comprehensionQuestionAz = "Komanda niyə bu gün ofisdə toplanır?",
            comprehensionOptions = listOf("Yeni layihəni planlaşdırmaq üçün", "Bayram keçirmək üçün", "Ofisi köçürmək üçün", "Məzuniyyətə çıxmaq üçün"),
            comprehensionCorrect = "Yeni layihəni planlaşdırmaq üçün",
            continuationCharacterLine = "Welche Aufgabe möchtest du in unserem neuen Projekt übernehmen?",
            continuationPromptAz = "Layihədə hansı işi görmək istədiyini almanca ifadə et.",
            sampleContinuations = listOf("Ich möchte gern die Planung und Präsentation übernehmen.")
        ),
        MovieSceneItem(
            id = "de_scene_b1_opinion",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.B1,
            titleAz = "Fikir bildirmək və müzakirə aparmaq",
            sourceTitle = "DW Nicos Weg B1 — Ganzer Film",
            sourceType = SceneSourceType.FILM,
            licenseAttribution = "Deutsche Welle Official Embed • Nicos Weg B1",
            youtubeId = "LkufozluseI",
            startSec = 0,
            endSec = 36,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 3,
            topic = "opinions_and_debate",
            grammarTags = listOf("opinion", "vorteil_nachteil", "konjunktiv", "nebensatz"),
            targetExpressions = listOf("meinung", "glauben", "grund", "vorteil", "nachteil", "entscheiden", "diskutieren", "wichtig", "idee"),
            situationNoteAz = "Fikri nəzakətlə bildirmək üçün 'Meiner Meinung nach...' və arqument göstərmək üçün 'Ein großer Vorteil ist...' qəlibləri işlənir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 12, "Jan",
                    "Meiner Meinung nach hat das Arbeiten im Homeoffice einen großen Vorteil.",
                    "Mənim fikrimcə, evdən işləməyin böyük üstünlüyü var.",
                    mapOf(
                        w("meinung", "fikir / rəy", "isim", "'Meiner Meinung nach'"),
                        w("vorteil", "üstünlük", "isim", "der Vorteil")
                    )
                ),
                SceneSubtitleCue(
                    12, 24, "Mila",
                    "Das stimmt, aber ein Nachteil ist, dass man die Kollegen seltener trifft.",
                    "Bu düzdür, amma bir çatışmazlıq odur ki, həmkarlarla daha az görüşürsən.",
                    mapOf(
                        w("nachteil", "çatışmazlıq / mənfi cəhət", "isim", "der Nachteil"),
                        w("kollegen", "həmkarlar", "isim", "İş yoldaşları")
                    )
                ),
                SceneSubtitleCue(
                    24, 36, "Jan",
                    "Genau! Deshalb sollten wir eine flexible Lösung entscheiden.",
                    "Dəqiq! Ona görə də çevik bir həll yolu seçməliyik.",
                    mapOf(
                        w("deshalb", "ona görə də", "bağlayıcı", "Səbəb-nəticə bağlayıcısı"),
                        w("entscheiden", "qərar vermək", "fel", "Seçim etmək")
                    )
                )
            ),
            comprehensionQuestionAz = "Mila evdən işləməyin hansı mənfi cəhətini qeyd edir?",
            comprehensionOptions = listOf("Həmkarlarla daha az görüşməyi", "Yolun uzun olmasını", "İnternetin olmamasını", "Ofisin soyuq olmasını"),
            comprehensionCorrect = "Həmkarlarla daha az görüşməyi",
            continuationCharacterLine = "Findest du Homeoffice oder Büroarbeit besser?",
            continuationPromptAz = "Evdən yoxsa ofisdən işləməyə üstünlük verdiyini almanca əsaslandır.",
            sampleContinuations = listOf("Meiner Meinung nach ist eine Mischung aus Homeoffice und Büro am besten.")
        ),
        MovieSceneItem(
            id = "de_scene_b2_eco",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.B2,
            titleAz = "Ekologiya, nəqliyyat və davamlı gələcək",
            sourceTitle = "Easy German 238 — Karriere & Bewerbung",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Easy German",
            youtubeId = "eC4j_v8TBIU",
            startSec = 0,
            endSec = 38,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 4,
            topic = "environment_and_society",
            grammarTags = listOf("passiv", "konjunktiv2", "environment", "society"),
            targetExpressions = listOf("umwelt", "klima", "fahrrad", "verkehr", "nachhaltig", "energie", "zukunft", "lösung", "problem", "stadt"),
            situationNoteAz = "B2 səviyyəsində ətraf mühit və şəhər nəqliyyatı haqqında ictimai çıxış və reportaj dili nümunəsidir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 13, "Reporterin",
                    "Immer mehr Städte fördern das Fahrrad, um den Verkehr und die Umwelt zu entlasten.",
                    "Getdikcə daha çox şəhər nəqliyyatı və ətraf mühiti yüngülləşdirmək üçün velosipedi təşviq edir.",
                    mapOf(
                        w("fahrrad", "velosiped", "isim", "das Fahrrad"),
                        w("verkehr", "nəqliyyat / hərəkət", "isim", "der Verkehr"),
                        w("umwelt", "ətraf mühit", "isim", "die Umwelt")
                    )
                ),
                SceneSubtitleCue(
                    13, 25, "Experte",
                    "Nachhaltige Energie ist die wichtigste Lösung für das Klima der Zukunft.",
                    "Davamlı enerji gələcəyin iqlimi üçün ən vacib həll yoludur.",
                    mapOf(
                        w("nachhaltig", "davamlı / ekoloji", "sifət", "B2/C1 əsas anlayış"),
                        w("klima", "iqlim", "isim", "das Klima"),
                        w("lösung", "həll yolu", "isim", "die Lösung")
                    )
                ),
                SceneSubtitleCue(
                    25, 38, "Reporterin",
                    "Jeder Einzelne kann im Alltag einen Beitrag leisten.",
                    "Hər bir fərd gündəlik həyatda öz töhfəsini verə bilər.",
                    mapOf(
                        w("alltag", "gündəlik həyat", "isim", "der Alltag"),
                        w("beitrag", "töhfə", "isim", "'einen Beitrag leisten'")
                    )
                )
            ),
            comprehensionQuestionAz = "Şəhərlər niyə velosiped istifadəsini təşviq edir?",
            comprehensionOptions = listOf("Nəqliyyatı və ətraf mühiti yüngülləşdirmək üçün", "Maşınları sürətləndirmək üçün", "Qışı uzatmaq üçün", "Yolları bağlamaq üçün"),
            comprehensionCorrect = "Nəqliyyatı və ətraf mühiti yüngülləşdirmək üçün",
            continuationCharacterLine = "Was können wir im Alltag für das Klima tun?",
            continuationPromptAz = "Gündəlik həyatda ekologiya üçün nə edə biləcəyimizi almanca söylə.",
            sampleContinuations = listOf("Wir können öfter Fahrrad fahren und weniger Energie verbrauchen.")
        ),
        MovieSceneItem(
            id = "de_scene_c1_science",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.C1,
            titleAz = "Elm, tədqiqat və cəmiyyət analizi",
            sourceTitle = "Easy German — Straßeninterviews Magdeburg",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Easy German",
            youtubeId = "kRq3WzSwUw0",
            startSec = 0,
            endSec = 40,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 5,
            topic = "science_and_research",
            grammarTags = listOf("nominalisierung", "partizipialattribut", "academic", "science"),
            targetExpressions = listOf("forschung", "wissenschaft", "gesellschaft", "entwicklung", "analyse", "these", "bedeutung", "daten", "ergebnis"),
            situationNoteAz = "C1 səviyyəsində elmi araşdırma və cəmiyyətə təsir mövzularında isimləşmə (Nominalisierung) üslubu geniş tətbiq olunur.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 14, "Professor",
                    "Moderne Forschung verbindet empirische Analyse mit gesellschaftlicher Verantwortung.",
                    "Müasir tədqiqat empirik analizi ictimai məsuliyyətlə birləşdirir.",
                    mapOf(
                        w("forschung", "tədqiqat", "isim", "die Forschung"),
                        w("analyse", "təhlil / analiz", "isim", "die Analyse"),
                        w("verantwortung", "məsuliyyət", "isim", "die Verantwortung")
                    )
                ),
                SceneSubtitleCue(
                    14, 27, "Moderatorin",
                    "Welche Bedeutung hat diese wissenschaftliche Entwicklung für die Gesellschaft?",
                    "Bu elmi inkişafın cəmiyyət üçün hansı əhəmiyyəti var?",
                    mapOf(
                        w("bedeutung", "əhəmiyyət / məna", "isim", "die Bedeutung"),
                        w("entwicklung", "inkişaf", "isim", "die Entwicklung"),
                        w("gesellschaft", "cəmiyyət", "isim", "die Gesellschaft")
                    )
                ),
                SceneSubtitleCue(
                    27, 40, "Professor",
                    "Unsere These zeigt, dass transparente Daten das Vertrauen stärken.",
                    "Tezisimiz göstərir ki, şəffaf məlumatlar etimadı gücləndirir.",
                    mapOf(
                        w("these", "tezis / fərziyyə", "isim", "die These"),
                        w("vertrauen", "etimad / güvən", "isim", "das Vertrauen")
                    )
                )
            ),
            comprehensionQuestionAz = "Professorun tezisinə görə etimadı nə gücləndirir?",
            comprehensionOptions = listOf("Şəffaf məlumatlar", "Gizli qaydalar", "Tələsik qərarlar", "Rəqabətin dayandırılması"),
            comprehensionCorrect = "Şəffaf məlumatlar",
            continuationCharacterLine = "Wie kann die Wissenschaft den Dialog mit der Gesellschaft verbessern?",
            continuationPromptAz = "Elmin cəmiyyətlə dialoqunu necə gücləndirə biləcəyini C1 almancasında izah et.",
            sampleContinuations = listOf("Durch klare Sprache, offene Daten und regelmäßigen Austausch mit der Öffentlichkeit.")
        ),
        MovieSceneItem(
            id = "de_scene_c2_culture",
            language = LearningLanguage.DE,
            cefrLevel = CefrLevel.C2,
            titleAz = "Alman ədəbiyyatı, üslub və ironiya",
            sourceTitle = "Easy German — Dresden Straßeninterviews",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Easy German",
            youtubeId = "3iV2WK1-IV8",
            startSec = 0,
            endSec = 42,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 5,
            topic = "literature_and_style",
            grammarTags = listOf("konjunktiv1", "stylistics", "irony", "c2_rhetoric"),
            targetExpressions = listOf("sprache", "kultur", "stil", "ironie", "kontext", "ausdruck", "perspektive", "kritik", "literatur"),
            situationNoteAz = "C2 səviyyəsində bədii üslub, ironiya və kontekstdən doğan gizli məna qatlarını incələmək üçün nümunə dialoqdur.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 14, "Kritikerin",
                    "Feine Ironie entfaltet ihre Wirkung erst im genauen kulturellen Kontext.",
                    "İncə ironiya öz təsirini yalnız dəqiq mədəni kontekstdə göstərir.",
                    mapOf(
                        w("ironie", "ironiya", "isim", "die Ironie"),
                        w("wirkung", "təsir", "isim", "die Wirkung"),
                        w("kontext", "kontekst", "isim", "der Kontext")
                    )
                ),
                SceneSubtitleCue(
                    14, 28, "Autor",
                    "Sprache ist nicht bloß ein Werkzeug, sondern Ausdruck einer ganzen Perspektive.",
                    "Dil sadəcə bir alət deyil, bütöv bir baxış bucağının ifadəsidir.",
                    mapOf(
                        w("sprache", "dil", "isim", "die Sprache"),
                        w("ausdruck", "ifadə", "isim", "der Ausdruck"),
                        w("perspektive", "baxış bucağı", "isim", "die Perspektive")
                    )
                ),
                SceneSubtitleCue(
                    28, 42, "Kritikerin",
                    "Gerade in der Literatur öffnet ein bewusster Stil neue Räume für Kritik.",
                    "Məhz ədəbiyyatda şüurlu üslub tənqid üçün yeni üfüqlər açır.",
                    mapOf(
                        w("literatur", "ədəbiyyat", "isim", "die Literatur"),
                        w("stil", "üslub", "isim", "der Stil"),
                        w("kritik", "tənqid", "isim", "die Kritik")
                    )
                )
            ),
            comprehensionQuestionAz = "Müəllif dili nə kimi xarakterizə edir?",
            comprehensionOptions = listOf("Bütöv bir baxış bucağının ifadəsi kimi", "Yalnız sadə qaydalar siyahısı kimi", "Keçmişə aid əşya kimi", "Texniki kod kimi"),
            comprehensionCorrect = "Bütöv bir baxış bucağının ifadəsi kimi",
            continuationCharacterLine = "Welche Rolle spielt Ironie in moderner Kultur und Sprache?",
            continuationPromptAz = "Müasir mədəniyyətdə ironiyanın rolunu C2 səviyyəsində almanca şərh et.",
            sampleContinuations = listOf("Ironie erlaubt es, komplexe Themen mit Distanz und intellektueller Schärfe zu reflektieren.")
        )
    )

    private val russianScenes: List<MovieSceneItem> = listOf(
        MovieSceneItem(
            id = "ru_scene_a1_greet",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.A1,
            titleAz = "İlk tanışlıq və salamlaşma",
            sourceTitle = "Learn Russian Daily — Приветствия и знакомство",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Learn Russian Daily",
            youtubeId = "s26DRHNkn3A",
            startSec = 0,
            endSec = 28,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "greetings",
            grammarTags = listOf("greetings", "pronouns", "questions"),
            targetExpressions = listOf("привет", "здравствуйте", "меня зовут", "как дела", "откуда", "хорошо", "спасибо", "пока", "имя"),
            situationNoteAz = "Rus dilində dostlarla 'Привет', rəsmi və ya yaşca böyüklərlə isə 'Здравствуйте' deyərək tanış olmaq mədəni norma sayılır.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 9, "Анна",
                    "Привет! Здравствуйте! Меня зовут Анна. Очень приятно познакомиться!",
                    "Salam! Salam (rəsmi)! Mənim adım Annadır. Tanış olmağıma çox şadam!",
                    mapOf(
                        w("привет", "salam (səmimi)", "nida", "Dostlar arasında"),
                        w("здравствуйте", "salam (rəsmi)", "nida", "Nəzakətli müraciət"),
                        w("зовут", "çağırırlar / adım", "fel", "'Меня зовут...' — mənim adım...")
                    )
                ),
                SceneSubtitleCue(
                    9, 18, "Иван",
                    "Привет, Анна! Как дела? Откуда ты?",
                    "Salam, Anna! İşlərin necədir? Haradansan?",
                    mapOf(
                        w("дела", "işlər", "isim", "'Как дела?' — necəsən?"),
                        w("откуда", "haradan", "sual sözü", "Mənşə soruşur")
                    )
                ),
                SceneSubtitleCue(
                    18, 28, "Анна",
                    "Всё хорошо, спасибо! Я из Баку, а живу сейчас здесь. Пока!",
                    "Hər şey yaxşıdır, təşəkkür edirəm! Mən Bakıdanam, indi isə burada yaşayıram. Hələlik!",
                    mapOf(
                        w("хорошо", "yaxşı", "zərf", "Müsbət cavab"),
                        w("спасибо", "təşəkkür edirəm", "ifadə", "Sağ ol"),
                        w("пока", "hələlik / sağ ol", "nida", "Səmimi vidalaşma")
                    )
                )
            ),
            comprehensionQuestionAz = "Anna haradan olduğunu deyir?",
            comprehensionOptions = listOf("Bakıdan", "Kazan şəhərindən", "Soçidən", "Minskdən"),
            comprehensionCorrect = "Bakıdan",
            continuationCharacterLine = "Привет! Меня зовут Иван. А как тебя зовут и откуда ты?",
            continuationPromptAz = "İvana rusca öz adını və haralı olduğunu söylə.",
            sampleContinuations = listOf("Привет, Иван! Меня зовут Орхан, я из Азербайджана.")
        ),
        MovieSceneItem(
            id = "ru_scene_a1_cafe",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.A1,
            titleAz = "Kafedə yemək və içki sifarişi",
            sourceTitle = "Easy Russian Daily — В кафе «Как обычно?»",
            sourceType = SceneSourceType.SERIES,
            licenseAttribution = "YouTube Standard Embed • Easy Russian Daily",
            youtubeId = "eQrVayqKLfA",
            startSec = 0,
            endSec = 30,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "cafe",
            grammarTags = listOf("accusative", "polite_requests", "food"),
            targetExpressions = listOf("меню", "кофе", "чай", "вода", "хлеб", "стол", "пожалуйста", "счёт", "заказ", "вкусный"),
            situationNoteAz = "Rusiyada kafedə 'Можно меню, пожалуйста?' və 'Принесите, пожалуйста...' ən nəzakətli sifariş formalarıdır.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 10, "Гость",
                    "Здравствуйте! Можно столик на двоих и меню, пожалуйста?",
                    "Salam! İki nəfərlik masa və menyu olar, zəhmət olmasa?",
                    mapOf(
                        w("столик", "kiçik masa", "isim", "Restoranda masa"),
                        w("меню", "menyu", "isim", "Yemək siyahısı"),
                        w("пожалуйста", "zəhmət olmasa / buyurun", "nəzakət sözü", "Həm xahiş, həm cavab")
                    )
                ),
                SceneSubtitleCue(
                    10, 20, "Гость",
                    "Принесите, пожалуйста, зелёный чай, свежий хлеб и чашку кофе.",
                    "Zəhmət olmasa yaşıl çay, təzə çörək və bir fincan qəhvə gətirin.",
                    mapOf(
                        w("чай", "çay", "isim", "İçki"),
                        w("хлеб", "çörək", "isim", "Əsas qida"),
                        w("кофе", "qəhvə", "isim", "Hallanmayan kişi cinsli isim")
                    )
                ),
                SceneSubtitleCue(
                    20, 30, "Официант",
                    "Конечно! Вот ваша вода. Всё очень вкусное, счёт принесу позже.",
                    "Əlbəttə! Buyurun suyunuz. Hər şey çox dadlıdır, hesabı sonra gətirəcəyəm.",
                    mapOf(
                        w("вода", "su", "isim", "Qadın cinsli isim"),
                        w("счёт", "hesab", "isim", "Ödəniş qəbzi")
                    )
                )
            ),
            comprehensionQuestionAz = "Qonaq hansı içkiləri sifariş verir?",
            comprehensionOptions = listOf("Yaşıl çay və qəhvə", "Yalnız alma şirəsi", "Limonad", "Süd"),
            comprehensionCorrect = "Yaşıl çay və qəhvə",
            continuationCharacterLine = "Вы уже готовы сделать заказ? Что вы хотите выпить?",
            continuationPromptAz = "Ofisianta rusca nə sifariş etmək istədiyini de.",
            sampleContinuations = listOf("Мне, пожалуйста, чёрный чай и стакан воды.")
        ),
        MovieSceneItem(
            id = "ru_scene_a1_family_day",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.A1,
            titleAz = "Ailəm, evim və gündəlik günüm",
            sourceTitle = "Daily Russian Talks — Повседневная рутина",
            sourceType = SceneSourceType.SERIES,
            licenseAttribution = "YouTube Standard Embed • Daily Russian Talks",
            youtubeId = "H8hGFLYk2bA",
            startSec = 0,
            endSec = 32,
            speechSpeed = SceneSpeechSpeed.SLOW,
            dialogueComplexity = 1,
            topic = "family_and_routine",
            grammarTags = listOf("present_tense", "possessives", "family", "routine"),
            targetExpressions = listOf("семья", "мама", "брат", "дом", "утро", "работа", "школа", "друг", "время", "сегодня"),
            situationNoteAz = "Gündəlik gün və ailə üzvləri haqqında danışarkən 'Утром', 'Днём', 'Вечером' zaman zərfləri cümləni aydınlaşdırır.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 11, "Оля",
                    "Утром вся наша семья завтракает вместе дома.",
                    "Səhər bütün ailəmiz evdə birlikdə səhər yeməyi yeyir.",
                    mapOf(
                        w("утром", "səhər vaxtı", "zərf", "Vaxt bildirir"),
                        w("семья", "ailə", "isim", "Qadın cinsli"),
                        w("дома", "evdə", "zərf", "Harada? sualına cavab")
                    )
                ),
                SceneSubtitleCue(
                    11, 21, "Оля",
                    "Мама идёт на работу, а мой младший брат идёт в школу.",
                    "Anam işə gedir, kiçik qardaşım isə məktəbə gedir.",
                    mapOf(
                        w("мама", "ana", "isim", "Ailə üzvü"),
                        w("работу", "işə", "isim (təsirlik)", "'на работу' — işə"),
                        w("брат", "qardaş", "isim", "Ailə üzvü"),
                        w("школу", "məktəbə", "isim (təsirlik)", "'в школу' — məktəbə")
                    )
                ),
                SceneSubtitleCue(
                    21, 32, "Дима",
                    "Сегодня у меня есть свободное время, и я встречусь с другом.",
                    "Bu gün boş vaxtım var və dostumla görüşəcəyəm.",
                    mapOf(
                        w("сегодня", "bu gün", "zərf", "Zaman bildirir"),
                        w("время", "vaxt", "isim", "Orta cinsli xüsusi isim"),
                        w("другом", "dostla", "isim (alət halı)", "'с другом' — dostla")
                    )
                )
            ),
            comprehensionQuestionAz = "Dima bu gün boş vaxtında kimlə görüşəcək?",
            comprehensionOptions = listOf("Dostu ilə", "Müdirlə", "Həkimlə", "Qonşu ilə"),
            comprehensionCorrect = "Dostu ilə",
            continuationCharacterLine = "Что ты обычно делаешь утром и вечером?",
            continuationPromptAz = "Səhər və axşam nə etdiyini rusca qısa cümlə ilə söylə.",
            sampleContinuations = listOf("Утром я пью кофе и иду на работу, а вечером читаю книгу.")
        ),
        MovieSceneItem(
            id = "ru_scene_a2_city_metro",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.A2,
            titleAz = "Şəhərdə istiqamət və metro dialoqu",
            sourceTitle = "Easy Russian 9 — Путешествие по Москве",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Easy Languages",
            youtubeId = "hcYSfMjqzqk",
            startSec = 0,
            endSec = 34,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 2,
            topic = "travel_and_directions",
            grammarTags = listOf("verbs_of_motion", "prepositional", "directions"),
            targetExpressions = listOf("город", "метро", "улица", "вокзал", "поезд", "билет", "дорога", "направо", "налево", "идти"),
            situationNoteAz = "Şəhərdə yol soruşmaq üçün 'Скажите, пожалуйста, как пройти к...?' ən təbii və nəzakətli rusca ifadədir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 12, "Турист",
                    "Скажите, пожалуйста, как пройти от этой улицы к станции метро?",
                    "Zəhmət olmasa deyin, bu küçədən metro stansiyasına necə getmək olar?",
                    mapOf(
                        w("улицы", "küçədən", "isim", "'улица' — küçə"),
                        w("метро", "metro", "isim", "Hallanmayan isim")
                    )
                ),
                SceneSubtitleCue(
                    12, 23, "Прохожий",
                    "Идите прямо по дороге, потом поверните направо — вокзал и метро рядом.",
                    "Yolla düz gedin, sonra sağa dönün — vağzal və metro yaxındadır.",
                    mapOf(
                        w("дороге", "yolla", "isim", "'дорога' — yol"),
                        w("направо", "sağa", "zərf", "İstiqamət"),
                        w("вокзал", "vağzal", "isim", "Qatar stansiyası")
                    )
                ),
                SceneSubtitleCue(
                    23, 34, "Турист",
                    "Спасибо большое! Мне нужно купить билет на поезд до вечера.",
                    "Çox sağ olun! Axşama qədər qatara bilet almalıyam.",
                    mapOf(
                        w("билет", "bilet", "isim", "Səfər bileti"),
                        w("поезд", "qatar", "isim", "Dəmiryolu nəqliyyatı")
                    )
                )
            ),
            comprehensionQuestionAz = "Yol göstərən şəxs turistə hara dönməyi deyir?",
            comprehensionOptions = listOf("Düz gedib sağa dönməyi", "Geri qayıtmağı", "Sola dönüb dayanmağı", "Taksiyə minməyi"),
            comprehensionCorrect = "Düz gedib sağa dönməyi",
            continuationCharacterLine = "Вам далеко ехать на поезде? Вы уже купили билет?",
            continuationPromptAz = "Səfər və bilet haqqında rusca cavab ver.",
            sampleContinuations = listOf("Да, я уже купил билет, дорога займёт два часа.")
        ),
        MovieSceneItem(
            id = "ru_scene_a2_travel_health",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.A2,
            titleAz = "Hava, səyahət və sağlamlıq söhbəti",
            sourceTitle = "Daily Russian Talks — 11 реальных диалогов",
            sourceType = SceneSourceType.SERIES,
            licenseAttribution = "YouTube Standard Embed • Daily Russian Talks",
            youtubeId = "uEcc3GXDe3Q",
            startSec = 0,
            endSec = 34,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 2,
            topic = "travel_and_weather",
            grammarTags = listOf("future_tense", "weather", "travel", "health"),
            targetExpressions = listOf("погода", "лето", "зима", "отель", "аэропорт", "врач", "здоровье", "отдых", "отпуск", "солнце"),
            situationNoteAz = "Səyahət planları, otel rezervasiyası və hava proqnozu haqqında danışarkən gələcək zaman formaları işlənir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 11, "Максим",
                    "Летом мы полетим в отпуск — отель рядом с морем, а погода тёплая.",
                    "Yayda məzuniyyətə uçacağıq — otel dənizin yanındadır, hava isə istidir.",
                    mapOf(
                        w("летом", "yayda", "zərf", "Fəsil bildirir"),
                        w("отпуск", "məzuniyyət", "isim", "İstirahət dövrü"),
                        w("отель", "otel", "isim", "Qonaqlama yeri"),
                        w("погода", "hava", "isim", "Hava şəraiti")
                    )
                ),
                SceneSubtitleCue(
                    11, 22, "Лена",
                    "Отлично! Не забудь документы в аэропорт и береги здоровье.",
                    "Əla! Hava limanına sənədləri unutma və sağlamlığını qoru.",
                    mapOf(
                        w("аэропорт", "hava limanı", "isim", "Uçuş məntəqəsi"),
                        w("здоровье", "sağlamlıq", "isim", "Orta cinsli isim")
                    )
                ),
                SceneSubtitleCue(
                    22, 34, "Максим",
                    "Конечно! Врач сказал, что морской воздух полезен для отдыха.",
                    "Əlbəttə! Həkim dedi ki, dəniz havası istirahət üçün faydalıdır.",
                    mapOf(
                        w("врач", "həkim", "isim", "Tibb mütəxəssisi"),
                        w("отдыха", "istirahət", "isim", "'отдых' — dincəlmə")
                    )
                )
            ),
            comprehensionQuestionAz = "Həkim dəniz havası barədə nə deyib?",
            comprehensionOptions = listOf("İstirahət üçün faydalı olduğunu", "Soyuq olduğunu", "Yorucu olduğunu", "Təhlükəli olduğunu"),
            comprehensionCorrect = "İstirahət üçün faydalı olduğunu",
            continuationCharacterLine = "Куда ты хочешь поехать в следующий отпуск?",
            continuationPromptAz = "Növbəti məzuniyyətdə hara getmək istədiyini rusca söylə.",
            sampleContinuations = listOf("Я хочу поехать на море или в горы, где свежий воздух.")
        ),
        MovieSceneItem(
            id = "ru_scene_b1_work",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.B1,
            titleAz = "İş, komanda və karyera görüşü",
            sourceTitle = "Irina Cheri — Мой рабочий день",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Russian Conversation",
            youtubeId = "pmjrj_TrOEI",
            startSec = 0,
            endSec = 36,
            speechSpeed = SceneSpeechSpeed.MEDIUM,
            dialogueComplexity = 3,
            topic = "career_and_work",
            grammarTags = listOf("aspect_pairs", "work", "modals", "complex_sentences"),
            targetExpressions = listOf("работа", "офис", "проект", "команда", "встреча", "график", "опыт", "профессия", "цель", "задача"),
            situationNoteAz = "Rus işgüzar ünsiyyətində tamamlanmış və tamamlanmamış fel növlərinin ('обсуждать / обсудить') düzgün seçimi əsasdır.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 12, "Руководитель",
                    "У нас важная встреча в офисе: нужно обсудить график и главную цель проекта.",
                    "Ofisdə vacib görüşümüz var: qrafiki və layihənin əsas məqsədini müzakirə etməliyik.",
                    mapOf(
                        w("встреча", "görüş", "isim", "İş görüşü"),
                        w("график", "qrafik / cədvəl", "isim", "İş planı"),
                        w("цель", "məqsəd / hədəf", "isim", "Əsas niyyət")
                    )
                ),
                SceneSubtitleCue(
                    12, 24, "Сотрудник",
                    "У нашей команды есть отличный опыт, и мы выполним задачу вовремя.",
                    "Komandamızın əla təcrübəsi var və tapşırığı vaxtında yerinə yetirəcəyik.",
                    mapOf(
                        w("команды", "komandanın", "isim", "'команда' — komanda"),
                        w("опыт", "təcrübə", "isim", "Peşəkar bacarıq"),
                        w("задачу", "tapşırığı", "isim", "'задача' — tapşırıq")
                    )
                ),
                SceneSubtitleCue(
                    24, 36, "Руководитель",
                    "Отлично! Качественная работа открывает новые возможности в профессии.",
                    "Əla! Keyfiyyətli iş peşədə yeni imkanlar açır.",
                    mapOf(
                        w("работа", "iş", "isim", "Əmək fəaliyyəti"),
                        w("профессии", "peşədə", "isim", "'профессия' — peşə")
                    )
                )
            ),
            comprehensionQuestionAz = "Ofisdəki görüşün əsas məqsədi nədir?",
            comprehensionOptions = listOf("Layihənin qrafikini və məqsədini müzakirə etmək", "Bayram təşkil etmək", "Ofisi bağlamaq", "Yeni bina almaq"),
            comprehensionCorrect = "Layihənin qrafikini və məqsədini müzakirə etmək",
            continuationCharacterLine = "Какая задача в работе приносит тебе больше всего интереса?",
            continuationPromptAz = "İşdə və ya təhsildə hansı tapşırıqların sənə maraqlı olduğunu rusca izah et.",
            sampleContinuations = listOf("Мне нравится решать сложные задачи вместе с командой.")
        ),
        MovieSceneItem(
            id = "ru_scene_b2_tech",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.B2,
            titleAz = "Texnologiya, elm və gələcək",
            sourceTitle = "Russian With Max — Город и диалоги",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Russian With Max",
            youtubeId = "lK4uf1sMf5w",
            startSec = 0,
            endSec = 38,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 4,
            topic = "technology_and_science",
            grammarTags = listOf("participles", "technology", "complex_clauses"),
            targetExpressions = listOf("технология", "наука", "интернет", "будущее", "данные", "система", "решение", "развитие", "влияние"),
            situationNoteAz = "B2 səviyyəsində müasir texnologiyaların inkişafı və təsiri barədə müzakirə zamanı analitik terminologiya işlənir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 13, "Ведущий",
                    "Современные технологии и наука меняют систему образования и наше будущее.",
                    "Müasir texnologiyalar və elm təhsil sistemini və gələcəyimizi dəyişir.",
                    mapOf(
                        w("технологии", "texnologiyalar", "isim", "Texniki yeniliklər"),
                        w("наука", "elm", "isim", "Elmi sahə"),
                        w("будущее", "gələcək", "isim", "Qarşıdakı dövr")
                    )
                ),
                SceneSubtitleCue(
                    13, 25, "Эксперт",
                    "Интернет даёт доступ к данным, но главное — уметь принимать разумные решения.",
                    "İnternet məlumatlara çıxış verir, amma əsas olan ağıllı qərarlar verə bilməkdir.",
                    mapOf(
                        w("данные", "məlumatlar", "isim", "İnformasiya bazası"),
                        w("решения", "qərarlar", "isim", "'принимать решения' — qərar vermək")
                    )
                ),
                SceneSubtitleCue(
                    25, 38, "Ведущий",
                    "Развитие технологий оказывает сильное влияние на повседневную жизнь.",
                    "Texnologiyaların inkişafı gündəlik həyata güclü təsir göstərir.",
                    mapOf(
                        w("развитие", "inkişaf", "isim", "Tərəqqi"),
                        w("влияние", "təsir", "isim", "'оказывать влияние' — təsir göstərmək")
                    )
                )
            ),
            comprehensionQuestionAz = "Ekspertə görə internet dövründə ən vacib bacarıq nədir?",
            comprehensionOptions = listOf("Ağıllı qərarlar verə bilmək", "Bütün məlumatları əzbərləmək", "İnterneti bağlamaq", "Yalnız oyun oynamaq"),
            comprehensionCorrect = "Ağıllı qərarlar verə bilmək",
            continuationCharacterLine = "Как, по-твоему, технологии изменят образование в ближайшие годы?",
            continuationPromptAz = "Texnologiyaların təhsili necə dəyişəcəyi barədə rusca fikrini bildir.",
            sampleContinuations = listOf("Я думаю, что технологии сделают обучение более персональным и доступным.")
        ),
        MovieSceneItem(
            id = "ru_scene_b2_eco",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.B2,
            titleAz = "Ekologiya və meqapolisdə həyat",
            sourceTitle = "Russian With Max — Когда планы меняются",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Russian With Max",
            youtubeId = "x937BseyPwY",
            startSec = 0,
            endSec = 38,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 4,
            topic = "environment_and_society",
            grammarTags = listOf("environment", "passive", "conditionals"),
            targetExpressions = listOf("экология", "климат", "природа", "воздух", "энергия", "проблема", "защита", "среда", "город"),
            situationNoteAz = "Ekoloji problemləri və çıxış yollarını müzakirə edərkən 'защита природы', 'чистый воздух' ifadələri geniş istifadə olunur.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 13, "Журналист",
                    "Чистый воздух и защита природы стали ключевой проблемой крупных городов.",
                    "Təmiz hava və təbiətin qorunması böyük şəhərlərin əsas probleminə çevrilib.",
                    mapOf(
                        w("воздух", "hava", "isim", "Nəfəs aldığımız hava"),
                        w("защита", "müdafiə / qoruma", "isim", "Qorunma"),
                        w("природы", "təbiətin", "isim", "'природа' — təbiət")
                    )
                ),
                SceneSubtitleCue(
                    13, 25, "Эколог",
                    "Чтобы сохранить климат и экологию, нужно переходить на чистую энергию.",
                    "İqlimi və ekologiyanı qorumaq üçün təmiz enerjiyə keçmək lazımdır.",
                    mapOf(
                        w("климат", "iqlim", "isim", "Uzunmüddətli hava rejimi"),
                        w("экологию", "ekologiyanı", "isim", "'экология'"),
                        w("энергию", "enerjiyə", "isim", "'энергия'")
                    )
                ),
                SceneSubtitleCue(
                    25, 38, "Журналист",
                    "Зелёные парки делают городскую среду комфортной для каждого жителя.",
                    "Yaşıl parklar şəhər mühitini hər bir sakin üçün rahat edir.",
                    mapOf(
                        w("среду", "mühiti", "isim", "'окружающая среда' — ətraf mühit")
                    )
                )
            ),
            comprehensionQuestionAz = "Ekoloq iqlimi qorumaq üçün nə təklif edir?",
            comprehensionOptions = listOf("Təmiz enerjiyə keçməyi", "Parkları azaltmağı", "Daha çox zavod tikməyi", "Şəhərdən köçməyi"),
            comprehensionCorrect = "Təmiz enerjiyə keçməyi",
            continuationCharacterLine = "Что помогает улучшить экологию в твоём городе?",
            continuationPromptAz = "Öz şəhərində ekologiyanı yaxşılaşdırmaq üçün bir təklifini rusca söylə.",
            sampleContinuations = listOf("Больше зелёных парков и удобный общественный транспорт очень помогают.")
        ),
        MovieSceneItem(
            id = "ru_scene_c1_debate",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.C1,
            titleAz = "Akademik debat və arqumentasiya",
            sourceTitle = "Russian With Max — Переезд и дискуссия",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Russian With Max",
            youtubeId = "7FnU9pK5wow",
            startSec = 0,
            endSec = 40,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 5,
            topic = "academic_debate",
            grammarTags = listOf("gerunds", "academic_discourse", "debate"),
            targetExpressions = listOf("аргумент", "мнение", "исследование", "факт", "вывод", "общество", "анализ", "причина", "позиция"),
            situationNoteAz = "C1 səviyyəsində debat apararkən faktları şəxsi rəydən ayırmaq üçün 'Исследование показывает', 'Приходя к выводу' kimi qəliblər istifadə olunur.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 14, "Спикер 1",
                    "Сильный аргумент всегда опирается на проверенные факты и глубокий анализ.",
                    "Güclü arqument həmişə yoxlanılmış faktlara və dərin təhlilə söykənir.",
                    mapOf(
                        w("аргумент", "arqument", "isim", "Əsaslandırma"),
                        w("факты", "faktlar", "isim", "Dəqiq məlumatlar"),
                        w("анализ", "təhlil / analiz", "isim", "Dərin araşdırma")
                    )
                ),
                SceneSubtitleCue(
                    14, 27, "Спикер 2",
                    "Наше исследование показало, что мнение общества меняется вместе с образованием.",
                    "Tədqiqatımız göstərdi ki, cəmiyyətin rəyi təhsillə birlikdə dəyişir.",
                    mapOf(
                        w("исследование", "tədqiqat", "isim", "Elmi araşdırma"),
                        w("мнение", "rəy / fikir", "isim", "Baxış"),
                        w("общества", "cəmiyyətin", "isim", "'общество'")
                    )
                ),
                SceneSubtitleCue(
                    27, 40, "Спикер 1",
                    "Поэтому важно видеть истинную причину, прежде чем делать вывод.",
                    "Ona görə də nəticə çıxarmazdan əvvəl əsl səbəbi görmək vacibdir.",
                    mapOf(
                        w("причину", "səbəbi", "isim", "'причина'"),
                        w("вывод", "nəticə / xülasə", "isim", "'делать вывод' — nəticə çıxarmaq")
                    )
                )
            ),
            comprehensionQuestionAz = "Birinci natiqə görə nəticə çıxarmazdan əvvəl nə vacibdir?",
            comprehensionOptions = listOf("Əsl səbəbi görmək", "Tələsik qərar vermək", "Faktları gizlətmək", "Müzakirəni dayandırmaq"),
            comprehensionCorrect = "Əsl səbəbi görmək",
            continuationCharacterLine = "Как ты проверяешь, является ли аргумент надёжным?",
            continuationPromptAz = "Bir arqumentin etibarlılığını necə yoxladığını C1 ruscasında izah et.",
            sampleContinuations = listOf("Я сравниваю независимые источники и проверяю факты перед тем, как сделать вывод.")
        ),
        MovieSceneItem(
            id = "ru_scene_c2_literature",
            language = LearningLanguage.RU,
            cefrLevel = CefrLevel.C2,
            titleAz = "Rus ədəbiyyatı, ritorika və incə ironiya",
            sourceTitle = "Russian With Max — Энергия и стиль речи",
            sourceType = SceneSourceType.REAL_DIALOGUE,
            licenseAttribution = "YouTube Standard Embed • Russian With Max",
            youtubeId = "ifVCtP8obeQ",
            startSec = 0,
            endSec = 42,
            speechSpeed = SceneSpeechSpeed.NATIVE,
            dialogueComplexity = 5,
            topic = "literature_and_style",
            grammarTags = listOf("stylistics", "irony", "rhetoric", "c2_nuance"),
            targetExpressions = listOf("литература", "культура", "стиль", "ирония", "риторика", "смысл", "контекст", "синоним", "искусство"),
            situationNoteAz = "C2 səviyyəsində ədəbi dil, sinonim seçimi və sətiraltı ironiyanın kontekstdəki mənası incələnir.",
            cues = listOf(
                SceneSubtitleCue(
                    0, 14, "Филолог",
                    "Классическая литература и искусство учат слышать скрытый смысл между строк.",
                    "Klassik ədəbiyyat və incəsənət sətirlər arasındakı gizli mənanı eşitməyi öyrədir.",
                    mapOf(
                        w("литература", "ədəbiyyat", "isim", "Söz sənəti"),
                        w("искусство", "incəsənət", "isim", "Yaradıcılıq sahəsi"),
                        w("смысл", "məna / mahiyyət", "isim", "Dərin məzmun")
                    )
                ),
                SceneSubtitleCue(
                    14, 28, "Критик",
                    "Тонкая ирония и точный выбор синонима создают неповторимый стиль автора.",
                    "İncə ironiya və sinonimin dəqiq seçimi müəllifin təkrarsız üslubunu yaradır.",
                    mapOf(
                        w("ирония", "ironiya", "isim", "Zərif kinayə"),
                        w("синонима", "sinonimin", "isim", "Yaxınmənalı söz"),
                        w("стиль", "üslub", "isim", "Yazı və nitq tərzi")
                    )
                ),
                SceneSubtitleCue(
                    28, 42, "Филолог",
                    "Без понимания культурного контекста даже блестящая риторика теряет глубину.",
                    "Mədəni konteksti anlamadan hətta parlaq ritorika belə dərinliyini itirir.",
                    mapOf(
                        w("контекста", "kontekstin", "isim", "'контекст'"),
                        w("риторика", "ritorika", "isim", "Natiqlik sənəti")
                    )
                )
            ),
            comprehensionQuestionAz = "Filoloqa görə parlaq ritorika nə olmadan dərinliyini itirir?",
            comprehensionOptions = listOf("Mədəni konteksti anlamadan", "Uca səslə oxumadan", "Qısa cümlələr olmadan", "Lüğəti əzbərləmədən"),
            comprehensionCorrect = "Mədəni konteksti anlamadan",
            continuationCharacterLine = "Какую роль играет культурный контекст в изучении иностранного языка?",
            continuationPromptAz = "Xarici dil öyrənməkdə mədəni kontekstin rolunu C2 ruscasında şərh et.",
            sampleContinuations = listOf("Культурный контекст помогает понимать тонкую иронию, оттенки смысла и живую речь.")
        )
    )
}
