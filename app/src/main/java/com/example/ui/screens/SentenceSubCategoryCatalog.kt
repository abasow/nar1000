package com.example.ui.screens

import androidx.compose.ui.graphics.Color
import com.example.data.content.CurriculumCatalog
import com.example.data.content.CurriculumChapter
import com.example.data.content.ExerciseType
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage

data class SentenceSubCategoryUi(
    val id: String,
    val title: String,
    val emoji: String,
    val cefrLevel: CefrLevel,
    val chapterTopic: String,
    val sentences: List<TopicStudyItem>,
    val parentColor: Color
)

data class SentenceCategoryGroupUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val startColor: Color,
    val endColor: Color,
    val subCategories: List<SentenceSubCategoryUi>
) {
    val totalSentences: Int get() = subCategories.sumOf { it.sentences.size }
}

private data class SentenceBlueprint(
    val id: String,
    val titleAz: String,
    val titleEn: String,
    val titleRu: String,
    val titleDe: String,
    val subtitleAz: String,
    val subtitleEn: String,
    val emoji: String,
    val startColor: Color,
    val endColor: Color,
    val topicSlugs: List<String>
) {
    fun title(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ, UiLanguage.TR -> titleAz
        UiLanguage.RU -> titleRu
        UiLanguage.DE -> titleDe
        else -> titleEn
    }
    fun subtitle(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ, UiLanguage.TR -> subtitleAz
        else -> subtitleEn
    }
}

/**
 * Beginner-first Category -> Sub-Category hierarchy for the Sentences ("Cümlələr") tab.
 * Designed around everyday communicative situations (Simple sentences, General chat,
 * Emergencies, Making friends, Education, Jobs, Travel, Airport, Hotel, Restaurant,
 * Shopping, Free time, Health, Communication, Time & Weather).
 *
 * Extracts ONLY clean, natural target-language sentences with genuine translations —
 * filtering out blanks (`___`), mistake markers (`❌`), meta tags (`Topic:`), and single words.
 */
object SentenceSubCategoryCatalog {

    private val blueprints: List<SentenceBlueprint> = listOf(
        SentenceBlueprint(
            id = "simple_sentences",
            titleAz = "Sadə cümlələr",
            titleEn = "Simple Sentences",
            titleRu = "Простые фразы",
            titleDe = "Einfache Sätze",
            subtitleAz = "Salamlaşma, təşəkkür, üzr və qısa cavablar",
            subtitleEn = "Greetings, thanks, apologies & quick replies",
            emoji = "👋",
            startColor = Color(0xFFF6C65B),
            endColor = Color(0xFFE59D3C),
            topicSlugs = listOf("greetings", "politeness", "personal_info")
        ),
        SentenceBlueprint(
            id = "general_chat",
            titleAz = "Ümumi söhbət",
            titleEn = "Everyday Conversation",
            titleRu = "Общая беседа",
            titleDe = "Alltagsgespräch",
            subtitleAz = "Fikirlər, dillər və sual-cavab",
            subtitleEn = "Opinions, languages & understanding",
            emoji = "💬",
            startColor = Color(0xFFA99CF6),
            endColor = Color(0xFF7B6CE0),
            topicSlugs = listOf("communication", "opinions", "languages", "social_media")
        ),
        SentenceBlueprint(
            id = "emergencies",
            titleAz = "Fövqəladə hallar",
            titleEn = "Emergencies",
            titleRu = "Экстренные ситуации",
            titleDe = "Notfälle",
            subtitleAz = "Kömək çağırışı və təcili vəziyyətlər",
            subtitleEn = "Asking for help & urgent situations",
            emoji = "🚨",
            startColor = Color(0xFFF29BB2),
            endColor = Color(0xFFD96D8C),
            topicSlugs = listOf("emergencies", "healthcare")
        ),
        SentenceBlueprint(
            id = "making_friends",
            titleAz = "Dostlaşma & ailə",
            titleEn = "Friends & Family",
            titleRu = "Дружба и семья",
            titleDe = "Freunde & Familie",
            subtitleAz = "Tanışlıq, ailə, görünüş və dəvətlər",
            subtitleEn = "Introductions, family, traits & invites",
            emoji = "🤝",
            startColor = Color(0xFF56C9A5),
            endColor = Color(0xFF2EA37E),
            topicSlugs = listOf("family", "family_rel", "appearance", "relationships", "childhood", "biography", "invitations")
        ),
        SentenceBlueprint(
            id = "education",
            titleAz = "Təhsil",
            titleEn = "Education",
            titleRu = "Образование",
            titleDe = "Bildung",
            subtitleAz = "Məktəb, tələbə həyatı və öyrənmə",
            subtitleEn = "School, student life & study",
            emoji = "🎓",
            startColor = Color(0xFF9EA5F5),
            endColor = Color(0xFF6B73D9),
            topicSlugs = listOf("study", "education", "education_sys", "science_tech", "technology", "ai_future", "cybersecurity")
        ),
        SentenceBlueprint(
            id = "jobs_work",
            titleAz = "Peşələr & iş",
            titleEn = "Jobs & Workplace",
            titleRu = "Профессии и работа",
            titleDe = "Berufe & Arbeit",
            subtitleAz = "İş yerində, müsahibə, bank və biznes",
            subtitleEn = "At work, interviews, banking & business",
            emoji = "💼",
            startColor = Color(0xFFF3BA6B),
            endColor = Color(0xFFD89036),
            topicSlugs = listOf("jobs", "workplace", "work_daily", "career_goals", "job_interview", "work_balance", "banking", "management", "entrepreneurship")
        ),
        SentenceBlueprint(
            id = "travel_directions",
            titleAz = "Səyahət",
            titleEn = "Travel & Directions",
            titleRu = "Путешествия",
            titleDe = "Reisen & Orientierung",
            subtitleAz = "İstiqamət soruşmaq, şəhər və ölkələr",
            subtitleEn = "Directions, city life & countries",
            emoji = "🧭",
            startColor = Color(0xFF75B5F5),
            endColor = Color(0xFF4285DC),
            topicSlugs = listOf("directions", "city", "city_village", "countries", "travel", "travel_stories", "urban_planning")
        ),
        SentenceBlueprint(
            id = "airport_transport",
            titleAz = "Təyyarə & nəqliyyat",
            titleEn = "Airport & Transport",
            titleRu = "Аэропорт и транспорт",
            titleDe = "Flughafen & Verkehr",
            subtitleAz = "Qeydiyyat, pasport yoxlama və uçuş",
            subtitleEn = "Check-in, passport control & transit",
            emoji = "✈️",
            startColor = Color(0xFFD395E8),
            endColor = Color(0xFFA864C4),
            topicSlugs = listOf("airport")
        ),
        SentenceBlueprint(
            id = "hotel_home",
            titleAz = "Mehmanxana & ev",
            titleEn = "Hotel & Home",
            titleRu = "Отель и дом",
            titleDe = "Hotel & Wohnen",
            subtitleAz = "Otaq rezervasiyası, mənzil və əşyalar",
            subtitleEn = "Booking rooms, housing & daily chores",
            emoji = "🏨",
            startColor = Color(0xFF68CEB8),
            endColor = Color(0xFF39A68E),
            topicSlugs = listOf("hotel", "home", "housing", "chores", "objects", "belongings")
        ),
        SentenceBlueprint(
            id = "restaurant_food",
            titleAz = "Restoran & yemək",
            titleEn = "Restaurant & Food",
            titleRu = "Ресторан и еда",
            titleDe = "Restaurant & Essen",
            subtitleAz = "Masa rezervasiyası, sifariş və kafe",
            subtitleEn = "Booking tables, ordering & cooking",
            emoji = "🍽️",
            startColor = Color(0xFFF79D78),
            endColor = Color(0xFFE36B4C),
            topicSlugs = listOf("restaurant", "cafe", "hospitality", "cooking")
        ),
        SentenceBlueprint(
            id = "shopping_clothes",
            titleAz = "Bazarlıq & geyim",
            titleEn = "Shopping & Style",
            titleRu = "Покупки и одежда",
            titleDe = "Einkaufen & Mode",
            subtitleAz = "Supermarket, paltar və onlayn alış-veriş",
            subtitleEn = "Supermarket, clothes & prices",
            emoji = "🛍️",
            startColor = Color(0xFFED96CB),
            endColor = Color(0xFFCA5EA2),
            topicSlugs = listOf("supermarket", "shopping", "clothes_style", "online_shop", "consumerism")
        ),
        SentenceBlueprint(
            id = "free_time",
            titleAz = "Boş vaxt & əyləncə",
            titleEn = "Free Time & Culture",
            titleRu = "Свободное время",
            titleDe = "Freizeit & Kultur",
            subtitleAz = "Hobbi, idman, kino, musiqi və bayramlar",
            subtitleEn = "Hobbies, sports, cinema & holidays",
            emoji = "🎭",
            startColor = Color(0xFF5DC4B3),
            endColor = Color(0xFF319686),
            topicSlugs = listOf("hobbies", "sports", "hobbies_sport", "entertainment", "cinema_music", "celebrations", "holidays", "art_design", "literature", "architecture")
        ),
        SentenceBlueprint(
            id = "health",
            titleAz = "Sağlamlıq",
            titleEn = "Health",
            titleRu = "Здоровье",
            titleDe = "Gesundheit",
            subtitleAz = "Həkimdə, sağlam həyat və stres",
            subtitleEn = "At the doctor, wellness & stress",
            emoji = "🩺",
            startColor = Color(0xFF9EA5F5),
            endColor = Color(0xFF6B73D9),
            topicSlugs = listOf("health", "health_body", "doctor", "healthy_life", "stress_mind")
        ),
        SentenceBlueprint(
            id = "communication",
            titleAz = "Kommunikasiya",
            titleEn = "Communication",
            titleRu = "Связь",
            titleDe = "Kommunikation",
            subtitleAz = "Telefon, hərfləmə, e-poçt və xəbərlər",
            subtitleEn = "Phone calls, spelling, email & news",
            emoji = "📱",
            startColor = Color(0xFFF3BA6B),
            endColor = Color(0xFFD89036),
            topicSlugs = listOf("phone", "phone_email", "spelling", "formal_email", "media_news")
        ),
        SentenceBlueprint(
            id = "time_weather",
            titleAz = "Vaxt & hava",
            titleEn = "Time & Weather",
            titleRu = "Время и погода",
            titleDe = "Zeit & Wetter",
            subtitleAz = "Saat, təqvim, gündəlik planlar və hava",
            subtitleEn = "Clock, calendar, routines & weather",
            emoji = "🌤️",
            startColor = Color(0xFF7CAEE6),
            endColor = Color(0xFF4F81BE),
            topicSlugs = listOf("time", "dates", "morning", "routines", "plans", "appointments", "future_plans", "weather", "weather_plans", "nature_animals", "environment", "sustainability", "climate_policy", "space_science")
        )
    )

    fun buildCategories(
        learningLanguage: LearningLanguage,
        uiLanguage: UiLanguage,
        selectedCefr: String
    ): List<SentenceCategoryGroupUi> {
        val allChapters = CurriculumCatalog.getChaptersForLanguage(learningLanguage)
        val byTopic = allChapters.groupBy { it.topic.trim().lowercase() }

        return blueprints.mapNotNull { bp ->
            val subs = mutableListOf<SentenceSubCategoryUi>()
            val seenSubTitles = mutableSetOf<String>()

            for (slug in bp.topicSlugs) {
                val matching = byTopic[slug].orEmpty()
                    .filter { selectedCefr == "ALL" || it.cefrLevel.code == selectedCefr }
                    .sortedBy { it.cefrLevel.ordinal * 100 + it.chapterNumber }

                for (ch in matching) {
                    val sentences = extractCleanSentences(ch, uiLanguage)
                    if (sentences.isEmpty()) continue
                    val title = shortSubTitle(ch, uiLanguage)
                    val dedupKey = "${ch.cefrLevel.code}_${title.lowercase()}"
                    if (!seenSubTitles.add(dedupKey)) continue
                    val meta = TopicCatalogMeta.forChapter(ch.topic, ch.title(UiLanguage.AZ))
                    subs.add(
                        SentenceSubCategoryUi(
                            id = "${bp.id}_${ch.id}",
                            title = title,
                            emoji = meta.emoji,
                            cefrLevel = ch.cefrLevel,
                            chapterTopic = ch.topic,
                            sentences = sentences,
                            parentColor = bp.startColor
                        )
                    )
                }
            }

            val orderedSubs = subs.sortedBy { it.cefrLevel.ordinal }
            if (orderedSubs.isEmpty()) null
            else SentenceCategoryGroupUi(
                id = bp.id,
                title = bp.title(uiLanguage),
                subtitle = bp.subtitle(uiLanguage),
                emoji = bp.emoji,
                startColor = bp.startColor,
                endColor = bp.endColor,
                subCategories = orderedSubs
            )
        }
    }

    private fun shortSubTitle(ch: CurriculumChapter, ui: UiLanguage): String {
        val raw = ch.title(ui)
            .substringBefore(" — ")
            .substringBefore(":")
            .trim()
        return raw.ifBlank { ch.title(ui) }
    }

    private fun extractCleanSentences(
        ch: CurriculumChapter,
        uiLanguage: UiLanguage
    ): List<TopicStudyItem> {
        val out = mutableListOf<TopicStudyItem>()
        val seen = mutableSetOf<String>()

        ch.lessons.forEach { lesson ->
            lesson.exercises.forEach { ex ->
                // Skip pure grammar blanks / mistake pairs / meta reading passages so Sentences tab is 100% real phrases
                if (ex.type == ExerciseType.GRAMMAR_FILL ||
                    ex.type == ExerciseType.CORRECT_MISTAKE ||
                    ex.type == ExerciseType.READING_COMPREHENSION ||
                    ex.type == ExerciseType.WORD_MATCHING
                ) return@forEach

                val rawText = ex.audioText.trim()
                if (rawText.length < 7 || !rawText.contains(" ")) return@forEach
                if (rawText.contains("___") || rawText.contains("❌") || rawText.startsWith("Topic:")) return@forEach
                val norm = rawText.lowercase().trimEnd('.', '!', '?')
                if (!seen.add(norm)) return@forEach

                // Clean explanation down to a neat readable translation without filler prefixes
                val rawExpl = ex.explanation(uiLanguage).trim()
                val cleanTrans = cleanExplanation(rawExpl, rawText)
                if (cleanTrans.isBlank()) return@forEach

                out.add(
                    TopicStudyItem(
                        id = "${ch.id}_sent_${ex.id}",
                        targetText = rawText,
                        translationAz = cleanTrans,
                        cefrLevel = ch.cefrLevel.code,
                        topic = ch.topic
                    )
                )
            }
        }
        return out.take(18)
    }

    private fun cleanExplanation(expl: String, target: String): String {
        var s = expl
            .removePrefix("Nümunə cavab:")
            .removePrefix("Sample answer:")
            .removePrefix("Düzgün yazılış:")
            .removePrefix("Correct spelling:")
            .removePrefix("Doğru qarşılıq:")
            .removePrefix("Correct:")
            .removePrefix("Düzgün cavab:")
            .trim()
        // If format is "target (/ipa/) — translation", extract the clean translation
        if (s.contains(" — ")) {
            val after = s.substringAfter(" — ").trim()
            if (after.isNotBlank()) s = after
        } else if (s.startsWith(target, ignoreCase = true) && s.length > target.length + 3) {
            val rest = s.substring(target.length).trim().trimStart('—', '-', ':', '•').trim()
            if (rest.isNotBlank()) s = rest
        }
        return s.take(140)
    }
}
