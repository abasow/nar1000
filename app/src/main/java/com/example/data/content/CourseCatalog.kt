package com.example.data.content

import androidx.compose.ui.graphics.Color
import com.example.i18n.LearningLanguage

enum class CourseAvailability {
    /** Full 175-chapter / 12,000-word curriculum + full alphabet, rules, grammar & media. */
    FULL_COURSE,
    /** Complete structured A1–C2 course (alphabet, official rules, grammar, chapters, dialogues, vocabulary, phrases & quizzes). */
    STRUCTURED_FULL,
    /** Verified authentic alphabet, official reading rules, core starter words & everyday phrases. */
    STARTER_READY,
    /** Listed in catalog; authentic content will be researched & added without fabricated data. */
    COMING_SOON
}

data class CourseCatalogEntry(
    val id: String,
    val titleAz: String,
    val flagEmoji: String,
    val bcp47: String,
    val accentEmoji: String,
    val topColor: Color,
    val bottomColor: Color,
    val availability: CourseAvailability,
    val fullLanguage: LearningLanguage? = null
)

data class StarterWordItem(
    val word: String,
    val translationAz: String,
    val ipa: String,
    val emoji: String,
    val categoryAz: String
)

data class StarterPhraseItem(
    val phrase: String,
    val translationAz: String,
    val ipa: String,
    val emoji: String,
    val noteAz: String
)

data class StarterCoursePack(
    val courseId: String,
    val bcp47: String,
    val letters: List<AlphabetLetterInfo>,
    val rules: List<PhoneticRuleItem>,
    val words: List<StarterWordItem>,
    val phrases: List<StarterPhraseItem>
)

/**
 * Full multilingual course catalog mirroring the 34 courses shown in the user's reference
 * screenshots (IMG_2986-2991), with exact two-tone banner colors.
 */
object CourseCatalog {

    val allCourses: List<CourseCatalogEntry> = listOf(
        // Active / Full Courses
        CourseCatalogEntry(
            id = "en_gb",
            titleAz = "İngilis dili (Britaniya)",
            flagEmoji = "🇬🇧",
            bcp47 = "en-GB",
            accentEmoji = "💂",
            topColor = Color(0xFFB91C1C),
            bottomColor = Color(0xFFDC3E36),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.EN
        ),
        CourseCatalogEntry(
            id = "en_us",
            titleAz = "İngilis dili (Amerika)",
            flagEmoji = "🇺🇸",
            bcp47 = "en-US",
            accentEmoji = "🗽",
            topColor = Color(0xFF1A438A),
            bottomColor = Color(0xFF3E6CB5),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.EN
        ),
        CourseCatalogEntry(
            id = "de",
            titleAz = "Alman dili",
            flagEmoji = "🇩🇪",
            bcp47 = "de-DE",
            accentEmoji = "🥨",
            topColor = Color(0xFFECA800),
            bottomColor = Color(0xFFF6C21A),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.DE
        ),
        CourseCatalogEntry(
            id = "ru",
            titleAz = "Rus dili",
            flagEmoji = "🇷🇺",
            bcp47 = "ru-RU",
            accentEmoji = "🪆",
            topColor = Color(0xFF9F311B),
            bottomColor = Color(0xFFC94426),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.RU
        ),

        // Full JSON-backed A1–C2 Courses (integrated from newly added assets)
        CourseCatalogEntry(
            id = "tr",
            titleAz = "Türk dili",
            flagEmoji = "🇹🇷",
            bcp47 = "tr-TR",
            accentEmoji = "🕌",
            topColor = Color(0xFFB83E10),
            bottomColor = Color(0xFFE0591C),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.TR
        ),
        CourseCatalogEntry(
            id = "fr",
            titleAz = "Fransız dili",
            flagEmoji = "🇫🇷",
            bcp47 = "fr-FR",
            accentEmoji = "🗼",
            topColor = Color(0xFF1A408E),
            bottomColor = Color(0xFF325DA9),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.FR
        ),
        CourseCatalogEntry(
            id = "es_es",
            titleAz = "İspan dili (İspaniya)",
            flagEmoji = "🇪🇸",
            bcp47 = "es-ES",
            accentEmoji = "💃",
            topColor = Color(0xFF8E4DB8),
            bottomColor = Color(0xFFAB6FD3),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.ES
        ),
        CourseCatalogEntry(
            id = "it",
            titleAz = "İtalyan dili",
            flagEmoji = "🇮🇹",
            bcp47 = "it-IT",
            accentEmoji = "🛶",
            topColor = Color(0xFFC23F14),
            bottomColor = Color(0xFFE55B24),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.IT
        ),
        CourseCatalogEntry(
            id = "el",
            titleAz = "Yunan dili",
            flagEmoji = "🇬🇷",
            bcp47 = "el-GR",
            accentEmoji = "🏺",
            topColor = Color(0xFF1D62A6),
            bottomColor = Color(0xFF3A8DDE),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.EL
        ),

        // Planned Multilingual Catalog (honestly marked as coming soon — zero fabricated data)
        CourseCatalogEntry("es_mx", "İspan dili (Meksika)", "🇲🇽", "es-MX", "🎸", Color(0xFFC46210), Color(0xFFE07A1C), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("pt_pt", "Portuqal dili (Portuqaliya)", "🇵🇹", "pt-PT", "⛵", Color(0xFF8A1818), Color(0xFFB52B28), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("pt_br", "Portuqal dili (Braziliya)", "🇧🇷", "pt-BR", "🌴", Color(0xFF5D9915), Color(0xFF7CB725), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("bg", "Bolqar dili", "🇧🇬", "bg-BG", "🌹", Color(0xFF73967C), Color(0xFF91B199), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("cs", "Çex dili", "🇨🇿", "cs-CZ", "🏰", Color(0xFFA82C4A), Color(0xFFCA4463), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("zh_cn", "Çin dili (sadələşdirilmiş)", "🇨🇳", "zh-CN", "🐼", Color(0xFF0A660A), Color(0xFF218821), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("zh_tw", "Çin dili (ənənəvi)", "🇹🇼", "zh-TW", "🏮", Color(0xFFD68D18), Color(0xFFEDAA2B), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("da", "Danimarka dili", "🇩🇰", "da-DK", "🧜‍♀️", Color(0xFF0090E0), Color(0xFF43BAFA), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("fi", "Fin dili", "🇫🇮", "fi-FI", "🦌", Color(0xFF3E6F9E), Color(0xFF6394BE), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("hi", "Hindi dili", "🇮🇳", "hi-IN", "🐘", Color(0xFFAA5C91), Color(0xFFC87BB0), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("nl", "Holland dili", "🇳🇱", "nl-NL", "🌷", Color(0xFFD97810), Color(0xFFF59B23), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("id", "İndonez dili", "🇮🇩", "id-ID", "🛕", Color(0xFF6A4CAF), Color(0xFF8C6FD0), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("sv", "İsveç dili", "🇸🇪", "sv-SE", "🫎", Color(0xFFE5A400), Color(0xFFF8CA18), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("he", "İvrit dili", "🇮🇱", "he-IL", "📜", Color(0xFF1968C8), Color(0xFF3D8EEB), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("ca", "Katalan dili", "🏴", "ca-ES", "🏛️", Color(0xFFC9301A), Color(0xFFE84F32), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("ko", "Koreya dili", "🇰🇷", "ko-KR", "🏯", Color(0xFF282E94), Color(0xFF4952BC), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("hu", "Macar dili", "🇭🇺", "hu-HU", "🏛️", Color(0xFF0F8A24), Color(0xFF28AA3D), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("nb", "Norveç dili (Bokmal)", "🇳🇴", "nb-NO", "⛰️", Color(0xFF6B429E), Color(0xFF8B62BF), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("pl", "Polyak dili", "🇵🇱", "pl-PL", "🦅", Color(0xFFC13E68), Color(0xFFDE5F88), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("ro", "Rumın dili", "🇷🇴", "ro-RO", "🐑", Color(0xFF448320), Color(0xFF62A434), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("sk", "Slovak dili", "🇸🇰", "sk-SK", "🏔️", Color(0xFF0F5E42), Color(0xFF1F805D), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("th", "Tay dili", "🇹🇭", "th-TH", "🪷", Color(0xFFE0A200), Color(0xFFF6C21A), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("uk", "Ukrayna dili", "🇺🇦", "uk-UA", "🌻", Color(0xFF0A66C2), Color(0xFF268AE8), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("hr", "Xorvat dili", "🇭🇷", "hr-HR", "🏖️", Color(0xFFBA5381), Color(0xFFD6759E), CourseAvailability.COMING_SOON),
        CourseCatalogEntry("ja", "Yapon dili", "🇯🇵", "ja-JP", "⛩️", Color(0xFFB31C1C), Color(0xFFD93E3E), CourseAvailability.COMING_SOON),
        CourseCatalogEntry(
            id = "ar",
            titleAz = "Ərəb dili",
            flagEmoji = "🇸🇦",
            bcp47 = "ar-SA",
            accentEmoji = "🐪",
            topColor = Color(0xFFCF932A),
            bottomColor = Color(0xFFEAB249),
            availability = CourseAvailability.FULL_COURSE,
            fullLanguage = LearningLanguage.AR
        )
    )

    fun starterPackFor(courseId: String): StarterCoursePack? =
        StarterCoursesData.packs[courseId]

    fun structuredCourseFor(courseId: String): StructuredFullCourse? =
        TurkishFullCourseData.forCourseId(courseId)

    fun activeFullCourseFor(lang: LearningLanguage): CourseCatalogEntry = when (lang) {
        LearningLanguage.EN -> allCourses.first { it.id == "en_gb" }
        LearningLanguage.DE -> allCourses.first { it.id == "de" }
        LearningLanguage.RU -> allCourses.first { it.id == "ru" }
        LearningLanguage.TR -> allCourses.first { it.id == "tr" }
        LearningLanguage.ES -> allCourses.first { it.id == "es_es" }
        LearningLanguage.IT -> allCourses.first { it.id == "it" }
        LearningLanguage.EL -> allCourses.first { it.id == "el" }
        LearningLanguage.FR -> allCourses.first { it.id == "fr" }
        LearningLanguage.AR -> allCourses.first { it.id == "ar" }
    }
}
