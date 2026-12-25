package com.example.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.content.CurriculumCatalog
import com.example.data.content.CurriculumChapter
import com.example.domain.MeaningFormatter
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage

data class VocabSubCategoryUi(
    val id: String,
    val title: String,
    val emoji: String,
    val cefrLevel: CefrLevel,
    val chapterTopic: String,
    val words: List<TopicStudyItem>,
    val parentColor: Color
)

data class VocabCategoryGroupUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val dbTopicFallback: String,
    val subCategories: List<VocabSubCategoryUi>
) {
    val totalWords: Int get() = subCategories.sumOf { it.words.size }
}

private data class CategoryBlueprint(
    val id: String,
    val titleAz: String,
    val titleEn: String,
    val titleRu: String,
    val titleDe: String,
    val subtitleAz: String,
    val subtitleEn: String,
    val emoji: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val dbTopicFallback: String,
    val topicSlugs: List<String>
) {
    fun title(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> titleAz
        UiLanguage.TR -> titleAz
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
 * Beginner-first Category -> Sub-Category ("Altbölmə") hierarchy for the Vocabulary ("Sözlər") tab.
 * Starts with simple, high-frequency everyday topics (People & Family, Greetings, Home, Food, Body,
 * Clothing, Time & Numbers...) and pulls words directly from the clean audited curriculum chapters
 * so every sub-category is 100% topic-accurate across all 9 learning languages.
 */
object VocabSubCategoryCatalog {

    private val blueprints: List<CategoryBlueprint> = listOf(
        CategoryBlueprint(
            id = "people_family",
            titleAz = "İnsanlar & ailə",
            titleEn = "People & Family",
            titleRu = "Люди и семья",
            titleDe = "Menschen & Familie",
            subtitleAz = "Ailə, görünüş, dostluq və xarakter",
            subtitleEn = "Family, appearance, friendship & character",
            emoji = "👨‍👩‍👧",
            icon = Icons.Default.FamilyRestroom,
            startColor = Color(0xFFF6C65B),
            endColor = Color(0xFFE79B3B),
            dbTopicFallback = "Culture & Society",
            topicSlugs = listOf("family", "family_rel", "appearance", "childhood", "relationships", "biography")
        ),
        CategoryBlueprint(
            id = "greetings_comm",
            titleAz = "Salamlaşma & ünsiyyət",
            titleEn = "Greetings & Basics",
            titleRu = "Приветствия и общение",
            titleDe = "Begrüßung & Kommunikation",
            subtitleAz = "Salamlaşma, nəzakət, telefon və dialoq",
            subtitleEn = "Greetings, politeness, phone & dialogue",
            emoji = "👋",
            icon = Icons.Default.ChatBubbleOutline,
            startColor = Color(0xFFF29BB2),
            endColor = Color(0xFFD96D8C),
            dbTopicFallback = "Communication",
            topicSlugs = listOf("greetings", "politeness", "communication", "phone", "phone_email", "spelling", "opinions", "formal_email")
        ),
        CategoryBlueprint(
            id = "food_drinks",
            titleAz = "Yemək & içkilər",
            titleEn = "Food & Drinks",
            titleRu = "Еда и напитки",
            titleDe = "Essen & Trinken",
            subtitleAz = "Kafe, restoran, market və yemək hazırlamaq",
            subtitleEn = "Cafe, restaurant, market & cooking",
            emoji = "🍎",
            icon = Icons.Default.Restaurant,
            startColor = Color(0xFFF79D78),
            endColor = Color(0xFFE36B4C),
            dbTopicFallback = "Food & Dining",
            topicSlugs = listOf("restaurant", "cafe", "supermarket", "hospitality", "invitations", "cooking")
        ),
        CategoryBlueprint(
            id = "home_objects",
            titleAz = "Ev & gündəlik əşyalar",
            titleEn = "Home & Objects",
            titleRu = "Дом и вещи",
            titleDe = "Zuhause & Gegenstände",
            subtitleAz = "Otaqlar, əşyalar, ev işləri və mənzil",
            subtitleEn = "Rooms, belongings, chores & housing",
            emoji = "🏠",
            icon = Icons.Default.Home,
            startColor = Color(0xFFA99CF6),
            endColor = Color(0xFF7B6CE0),
            dbTopicFallback = "Daily Life",
            topicSlugs = listOf("home", "objects", "belongings", "chores", "housing")
        ),
        CategoryBlueprint(
            id = "body_health",
            titleAz = "Bədən & sağlamlıq",
            titleEn = "Body & Health",
            titleRu = "Тело и здоровье",
            titleDe = "Körper & Gesundheit",
            subtitleAz = "Bədən üzvləri, həkim, aptek və sağlamlıq",
            subtitleEn = "Body parts, doctor, pharmacy & wellness",
            emoji = "💚",
            icon = Icons.Default.MedicalServices,
            startColor = Color(0xFF56C9A5),
            endColor = Color(0xFF2EA37E),
            dbTopicFallback = "Health & Body",
            topicSlugs = listOf("health", "health_body", "doctor", "healthy_life", "stress_mind", "healthcare", "emergencies")
        ),
        CategoryBlueprint(
            id = "clothes_shopping",
            titleAz = "Dəb, geyim & bazarlıq",
            titleEn = "Fashion & Shopping",
            titleRu = "Одежда и покупки",
            titleDe = "Mode & Einkaufen",
            subtitleAz = "Alış-veriş, geyimlər, qiymətlər və üslub",
            subtitleEn = "Shopping, clothes, prices & style",
            emoji = "👕",
            icon = Icons.Default.Checkroom,
            startColor = Color(0xFFD395E8),
            endColor = Color(0xFFA864C4),
            dbTopicFallback = "Daily Life",
            topicSlugs = listOf("shopping", "clothes_style", "online_shop", "consumerism")
        ),
        CategoryBlueprint(
            id = "time_numbers",
            titleAz = "Saylar, vaxt & rutin",
            titleEn = "Numbers, Time & Daily Routine",
            titleRu = "Числа, время и режим",
            titleDe = "Zahlen, Zeit & Alltag",
            subtitleAz = "Yaş, saat, günlər, aylar və planlar",
            subtitleEn = "Age, clock, days, months & plans",
            emoji = "⏰",
            icon = Icons.Default.Schedule,
            startColor = Color(0xFFF3BA6B),
            endColor = Color(0xFFD89036),
            dbTopicFallback = "Daily Life",
            topicSlugs = listOf("personal_info", "time", "dates", "morning", "routines", "plans", "appointments", "future_plans", "weather_plans")
        ),
        CategoryBlueprint(
            id = "city_travel",
            titleAz = "Şəhər, səyahət & nəqliyyat",
            titleEn = "City, Travel & Transport",
            titleRu = "Город и путешествия",
            titleDe = "Stadt & Reisen",
            subtitleAz = "Ölkələr, istiqamətlər, aeroport və otel",
            subtitleEn = "Countries, directions, airport & hotel",
            emoji = "🧭",
            icon = Icons.Default.DirectionsBus,
            startColor = Color(0xFF75B5F5),
            endColor = Color(0xFF4285DC),
            dbTopicFallback = "Travel & City",
            topicSlugs = listOf("countries", "city", "city_village", "directions", "travel", "airport", "hotel", "travel_stories", "urban_planning")
        ),
        CategoryBlueprint(
            id = "nature_animals",
            titleAz = "Təbiət, heyvanlar & hava",
            titleEn = "Nature, Animals & Weather",
            titleRu = "Природа, животные и погода",
            titleDe = "Natur, Tiere & Wetter",
            subtitleAz = "Hava durumu, heyvanlar, ekologiya və kosmos",
            subtitleEn = "Weather, animals, ecology & space",
            emoji = "🌿",
            icon = Icons.Default.Eco,
            startColor = Color(0xFF68CEB8),
            endColor = Color(0xFF39A68E),
            dbTopicFallback = "Nature & Environment",
            topicSlugs = listOf("weather", "nature_animals", "environment", "sustainability", "climate_policy", "space_science")
        ),
        CategoryBlueprint(
            id = "education_science",
            titleAz = "Təhsil, dillər & elm",
            titleEn = "Education & Science",
            titleRu = "Образование и наука",
            titleDe = "Bildung & Wissenschaft",
            subtitleAz = "Məktəb, universitet, dillər və texnologiya",
            subtitleEn = "School, university, languages & tech",
            emoji = "🎓",
            icon = Icons.Default.School,
            startColor = Color(0xFF9EA5F5),
            endColor = Color(0xFF6B73D9),
            dbTopicFallback = "Education & Mind",
            topicSlugs = listOf("languages", "study", "education", "education_sys", "technology", "science_tech", "cybersecurity", "ai_future")
        ),
        CategoryBlueprint(
            id = "work_career",
            titleAz = "İş, peşələr & biznes",
            titleEn = "Work & Career",
            titleRu = "Работа и карьера",
            titleDe = "Arbeit & Karriere",
            subtitleAz = "Ofis, peşələr, müsahibə, bank və maliyyə",
            subtitleEn = "Office, jobs, interview, banking & finance",
            emoji = "💼",
            icon = Icons.Default.BusinessCenter,
            startColor = Color(0xFF7CAEE6),
            endColor = Color(0xFF4F81BE),
            dbTopicFallback = "Work & Career",
            topicSlugs = listOf("workplace", "jobs", "work_daily", "career_goals", "job_interview", "work_balance", "banking", "management", "entrepreneurship")
        ),
        CategoryBlueprint(
            id = "culture_sport",
            titleAz = "Mədəniyyət, idman & əyləncə",
            titleEn = "Culture, Sports & Fun",
            titleRu = "Культура, спорт и досуг",
            titleDe = "Kultur, Sport & Freizeit",
            subtitleAz = "Bayramlar, idman, hobbilər, kino və incəsənət",
            subtitleEn = "Holidays, sports, hobbies, cinema & art",
            emoji = "🎨",
            icon = Icons.Default.Palette,
            startColor = Color(0xFFED9E8A),
            endColor = Color(0xFFD06C56),
            dbTopicFallback = "Culture & Society",
            topicSlugs = listOf("celebrations", "hobbies", "sports", "entertainment", "hobbies_sport", "cinema_music", "holidays", "art_design", "literature", "media_news", "social_media", "architecture")
        )
    )

    fun buildCategories(
        learningLanguage: LearningLanguage,
        uiLanguage: UiLanguage,
        selectedCefr: String
    ): List<VocabCategoryGroupUi> {
        val allChapters = CurriculumCatalog.getChaptersForLanguage(learningLanguage)
        val byTopic = allChapters.groupBy { it.topic.trim().lowercase() }

        return blueprints.mapNotNull { bp ->
            val subs = mutableListOf<VocabSubCategoryUi>()
            val seenSubTitles = mutableSetOf<String>()
            for (slug in bp.topicSlugs) {
                val matching = byTopic[slug].orEmpty()
                    .filter { selectedCefr == "ALL" || it.cefrLevel.code == selectedCefr }
                    .sortedBy { it.cefrLevel.ordinal * 100 + it.chapterNumber }

                for (ch in matching) {
                    val items = extractCleanWords(ch, learningLanguage)
                    if (items.isEmpty()) continue
                    val subTitle = shortSubTitle(ch, uiLanguage)
                    val dedupKey = "${ch.cefrLevel.code}_${subTitle.lowercase()}"
                    if (!seenSubTitles.add(dedupKey)) continue
                    val meta = TopicCatalogMeta.forChapter(ch.topic, ch.title(UiLanguage.AZ))
                    subs.add(
                        VocabSubCategoryUi(
                            id = "${bp.id}_${ch.id}",
                            title = subTitle,
                            emoji = meta.emoji,
                            cefrLevel = ch.cefrLevel,
                            chapterTopic = ch.topic,
                            words = items,
                            parentColor = bp.startColor
                        )
                    )
                }
            }
            // Sort strictly beginner-first (A1 -> A2 -> B1 -> B2 -> C1 -> C2)
            val orderedSubs = subs.sortedBy { it.cefrLevel.ordinal }
            if (orderedSubs.isEmpty()) null
            else VocabCategoryGroupUi(
                id = bp.id,
                title = bp.title(uiLanguage),
                subtitle = bp.subtitle(uiLanguage),
                emoji = bp.emoji,
                icon = bp.icon,
                startColor = bp.startColor,
                endColor = bp.endColor,
                dbTopicFallback = bp.dbTopicFallback,
                subCategories = orderedSubs
            )
        }
    }

    private fun shortSubTitle(ch: CurriculumChapter, ui: UiLanguage): String {
        val raw = ch.title(ui)
            .substringBefore(" və ")
            .substringBefore(" — ")
            .substringBefore(":")
            .trim()
        return raw.ifBlank { ch.title(ui) }
    }

    private fun extractCleanWords(
        ch: CurriculumChapter,
        learningLanguage: LearningLanguage
    ): List<TopicStudyItem> {
        val vocabLesson = ch.lessons.firstOrNull {
            it.briefing?.vocabulary?.isNotEmpty() == true
        } ?: return emptyList()

        return vocabLesson.briefing?.vocabulary.orEmpty()
            .filter { it.word.isNotBlank() && it.translationAz.isNotBlank() }
            .distinctBy { it.word.trim().lowercase() }
            .mapIndexed { idx, v ->
                TopicStudyItem(
                    id = "${learningLanguage.code}_${ch.id}_v$idx",
                    targetText = v.word.trim(),
                    translationAz = v.translationAz.trim(),
                    ipa = v.ipa.trim(),
                    partOfSpeech = v.grammarTag.trim().substringAfterLast(" "),
                    cefrLevel = ch.cefrLevel.code,
                    topic = ch.topic,
                    translationEn = v.translationEn.trim(),
                    translationRu = v.translationRu.trim(),
                    translationDe = v.translationDe.trim()
                )
            }
    }
}
