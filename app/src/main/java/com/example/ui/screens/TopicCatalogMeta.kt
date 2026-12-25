package com.example.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.i18n.UiLanguage
import com.example.i18n.UiLocalizer
import com.example.ui.theme.TopicAmber
import com.example.ui.theme.TopicBlush
import com.example.ui.theme.TopicCoral
import com.example.ui.theme.TopicGold
import com.example.ui.theme.TopicLavender
import com.example.ui.theme.TopicMint
import com.example.ui.theme.TopicOrchid
import com.example.ui.theme.TopicPeriwinkle
import com.example.ui.theme.TopicSeafoam
import com.example.ui.theme.TopicSky

data class TopicVisualMeta(
    val dbTopic: String,
    val titleAz: String,
    val subtitleAz: String,
    val emoji: String,
    val cardColor: Color,
    val icon: ImageVector
) {
    fun title(ui: UiLanguage): String = UiLocalizer.topicTitle(dbTopic, titleAz, ui)
    fun subtitle(ui: UiLanguage): String = UiLocalizer.topicSubtitle(dbTopic, ui)
}

object TopicCatalogMeta {
    val topics: List<TopicVisualMeta> = listOf(
        TopicVisualMeta("Daily Life", "Gündəlik həyat", "İnsanlar, ev & vərdişlər", "🏠", TopicGold, Icons.Default.Home),
        TopicVisualMeta("Food & Dining", "Yemək & içkilər", "Mətbəx, restoran & bazarlıq", "🍎", TopicCoral, Icons.Default.Restaurant),
        TopicVisualMeta("Travel & City", "Səyahət & şəhər", "Nəqliyyat, yol & yerlər", "🧭", TopicSky, Icons.Default.DirectionsBus),
        TopicVisualMeta("Work & Career", "İş & karyera", "Peşələr, ofis & biznes", "💼", TopicPeriwinkle, Icons.Default.BusinessCenter),
        TopicVisualMeta("Education & Mind", "Təhsil & düşüncə", "Məktəb, kitab & elm", "🎓", TopicLavender, Icons.Default.School),
        TopicVisualMeta("Health & Body", "Sağlamlıq & bədən", "Həkim, bədən & idman", "💚", TopicMint, Icons.Default.MedicalServices),
        TopicVisualMeta("Nature & Environment", "Təbiət & ətraf mühit", "Heyvanlar, bitkilər & hava", "🌿", TopicSeafoam, Icons.Default.Eco),
        TopicVisualMeta("Communication", "Rabitə & ünsiyyət", "Dialoq, media & mesajlar", "💬", TopicBlush, Icons.Default.ChatBubbleOutline),
        TopicVisualMeta("Culture & Society", "Mədəniyyət & cəmiyyət", "İncəsənət, tarix & insanlar", "🎭", TopicOrchid, Icons.Default.Groups),
        TopicVisualMeta("Technology & Science", "Texnologiya & elm", "Sistemlər, alətlər & kəşflər", "🔬", TopicAmber, Icons.Default.Biotech)
    )

    private val byDbTopic = topics.associateBy { it.dbTopic }

    fun forTopic(dbTopic: String): TopicVisualMeta =
        byDbTopic[dbTopic] ?: byDbTopic[mapChapterTopicToDbTopic(dbTopic)] ?: TopicVisualMeta(
            dbTopic = dbTopic,
            titleAz = dbTopic,
            subtitleAz = "Söz ehtiyatı",
            emoji = "📚",
            cardColor = TopicSky,
            icon = Icons.AutoMirrored.Filled.MenuBook
        )

    private val topicAliasesByCanonical: Map<String, List<String>> = mapOf(
        "Daily Life" to listOf(
            "Daily Life", "Daily", "Home", "Shopping", "Time", "Numbers", "Colors", "Personal", "Connectors", "Adjectives", "Verbs", "Schedule", "Mastery",
            "Gündəlik", "Ümumi lüğət", "Ev", "Ev və gündəlik həyat", "Geyim", "Alış-veriş", "Zaman", "Zərf və zaman", "Vaxt və miqdar", "Say", "Saylar", "Rənglər",
            "Gündəlik feillər", "Feillər", "Sifət", "Sifətlər", "Təsvir və keyfiyyət", "Hərəkət", "Bağlayıcı", "Bağlayıcılar", "İdiomlar", "Rəsmi"
        ),
        "Food & Dining" to listOf(
            "Food & Dining", "Food", "Qida", "Yemək və içkilər"
        ),
        "Travel & City" to listOf(
            "Travel & City", "Travel", "City", "Səyahət", "Şəhər", "Səyahət və nəqliyyat", "Coğrafiya"
        ),
        "Work & Career" to listOf(
            "Work & Career", "Work", "Career", "Economy", "Law",
            "İş", "İqtisadiyyat", "İqtisadiyyat və biznes", "Hüquq", "Hüquq və siyasət"
        ),
        "Education & Mind" to listOf(
            "Education & Mind", "Education", "Academic", "Thinking", "Philosophy",
            "Təhsil", "Təhsil və dil", "Akademik", "Psixologiya", "Qrammatika", "Dilçilik", "Fəlsəfə"
        ),
        "Health & Body" to listOf(
            "Health & Body", "Health", "Body", "Sağlamlıq", "Tibb və sağlamlıq", "İdman", "İdman və oyun"
        ),
        "Nature & Environment" to listOf(
            "Nature & Environment", "Nature", "Environment", "Animals", "Weather",
            "Təbiət", "Təbiət və heyvanlar", "Heyvan", "Hava"
        ),
        "Communication" to listOf(
            "Communication", "Greetings", "Media", "Opinion", "Rhetoric",
            "Ünsiyyət", "Dilçilik", "İdiomlar", "Rəsmi"
        ),
        "Culture & Society" to listOf(
            "Culture & Society", "Culture", "Society", "Literature", "Family", "People", "Emotions",
            "Mədəniyyət", "Cəmiyyət", "Tarix", "Ədəbiyyat", "Ədəbi", "İncəsənət və musiqi",
            "Ailə", "Ailə və cəmiyyət", "İnsanlar", "Duyğu", "Duyğular", "Duyğular və xarakter", "Xarakter"
        ),
        "Technology & Science" to listOf(
            "Technology & Science", "Technology", "Science", "Texnologiya", "Elm", "Elm və texnologiya"
        )
    )

    private val rawToCanonicalTopic: Map<String, String> = buildMap {
        topicAliasesByCanonical.forEach { (canonical, aliases) ->
            put(canonical.lowercase(), canonical)
            aliases.forEach { alias ->
                putIfAbsent(alias.lowercase(), canonical)
            }
        }
    }

    /** Maps any raw DB pack topic (EN, AZ, or mixed across the 9 languages) to one of the 10 canonical topics. */
    fun canonicalTopicForRaw(rawDbTopic: String): String {
        val key = rawDbTopic.trim().lowercase()
        return rawToCanonicalTopic[key] ?: mapChapterTopicToDbTopic(rawDbTopic)
    }

    /** Returns all raw DB topic names across the 9 language packs corresponding to a canonical topic. */
    fun dbTopicAliasesFor(canonicalOrRawTopic: String): List<String> {
        val canonical = canonicalTopicForRaw(canonicalOrRawTopic)
        return topicAliasesByCanonical[canonical] ?: listOf(canonicalOrRawTopic)
    }

    /**
     * Returns strictly matching raw DB topic aliases for enriching a specific curriculum chapter hub.
     * Returns emptyList() when a chapter is generic/review/grammar-only so unrelated alphabetical words
     * (like "Daily Life" / "Ümumi lüğət" / "Gündəlik") are NEVER dumped into a chapter.
     */
    fun strictDbTopicAliasesForChapter(chapterTopic: String): List<String> {
        val t = chapterTopic.trim().lowercase()
        return when {
            t in setOf("greetings", "politeness", "communication", "phone", "phone_email", "formal_email", "appointments") ->
                listOf("Communication", "Ünsiyyət", "Greetings")
            t in setOf("family", "family_rel", "relationships", "childhood") ->
                listOf("Family", "Ailə", "Ailə və cəmiyyət")
            t in setOf("food", "cafe", "restaurant", "supermarket", "cooking", "hospitality", "invitations", "healthy_life") ->
                listOf("Food & Dining", "Food", "Qida", "Yemək və içkilər")
            t in setOf("weather", "weather_plans", "climate_policy", "climate_econ", "environment", "sustainability") ->
                listOf("Nature & Environment", "Nature", "Environment", "Weather", "Hava", "Təbiət", "Təbiət və heyvanlar")
            t == "nature_animals" ->
                listOf("Nature & Environment", "Nature", "Animals", "Təbiət", "Təbiət və heyvanlar", "Heyvan")
            t in setOf("travel", "airport", "hotel", "directions", "city", "city_village", "travel_stories", "countries", "urban_planning") ->
                listOf("Travel & City", "Travel", "City", "Səyahət", "Şəhər", "Səyahət və nəqliyyat", "Coğrafiya")
            t in setOf("health", "health_body", "doctor", "healthcare", "stress_mind", "bioethics", "emergencies") ->
                listOf("Health & Body", "Health", "Body", "Sağlamlıq", "Tibb və sağlamlıq")
            t in setOf("sports", "hobbies", "hobbies_sport") ->
                listOf("İdman", "İdman və oyun")
            t in setOf("home", "housing", "chores") ->
                listOf("Home", "Ev", "Ev və gündəlik həyat")
            t in setOf("clothes_style", "shopping", "online_shop", "consumerism") ->
                listOf("Shopping", "Geyim", "Alış-veriş")
            t in setOf("time", "dates") ->
                listOf("Time", "Zaman", "Vaxt və miqdar", "Schedule")
            t in setOf("jobs", "workplace", "work_daily", "work_balance", "career_goals", "job_interview", "management", "entrepreneurship", "innovation", "venture_strat", "executive_comm", "executive_board", "negotiation_b2", "banking", "economics", "macroeconomics", "economic_policy") ->
                listOf("Work & Career", "Work", "Career", "İş", "Economy", "İqtisadiyyat", "İqtisadiyyat və biznes")
            t in setOf("law_rules", "law_justice", "legal_analysis", "legal_rhetoric", "public_policy", "geopolitics") ->
                listOf("Law", "Hüquq", "Hüquq və siyasət")
            t in setOf("study", "languages", "education", "education_sys", "education_future", "academic_research", "essay_writing", "spelling", "translation_craft") ->
                listOf("Education & Mind", "Education", "Academic", "Təhsil", "Təhsil və dil", "Akademik", "Dilçilik")
            t in setOf("psychology", "cognitive_sci", "neuroscience") ->
                listOf("Psixologiya", "Thinking", "Education & Mind")
            t in setOf("technology", "science_tech", "ai_future", "ai_society", "ethics_tech", "ethics_ai_c2", "cybersecurity", "space_science", "scientific_pub") ->
                listOf("Technology & Science", "Technology", "Science", "Texnologiya", "Elm", "Elm və texnologiya")
            t in setOf("celebrations", "holidays", "culture_shock", "culture_identity", "cultural_allusion", "community", "sociology", "demographics", "art_design", "art_aesthetics", "architecture", "cinema_music", "entertainment", "literature", "literature_crit", "lit_style", "creative_writing", "historiography", "globalization", "biography") ->
                listOf("Culture & Society", "Culture", "Society", "Literature", "Mədəniyyət", "Cəmiyyət", "Tarix", "Ədəbiyyat", "Ədəbi", "İncəsənət və musiqi")
            t in setOf("media_news", "social_media", "media_literacy", "media_discourse", "media_commentary", "journalism") ->
                listOf("Media", "Communication", "Ünsiyyət")
            t in setOf("opinions", "persuasion", "rhetoric", "rhetorical_mastery", "spontaneous_debate", "negotiation", "conflict_res", "cross_negotiation", "presentations", "conference_talk", "pragmatics", "nuance_register", "stylistic_nuance", "dialect_variation", "idioms_b2", "advanced_idioms", "subtle_humor", "critical_review", "formal_reports") ->
                listOf("Rhetoric", "Opinion", "Communication", "Ünsiyyət", "İdiomlar", "Rəsmi")
            t in setOf("philosophy_life", "philosophy_lang", "philosophical_arg") ->
                listOf("Philosophy", "Fəlsəfə")
            t == "appearance" ->
                listOf("Duyğu", "Duyğular", "Duyğular və xarakter", "Xarakter", "People", "İnsanlar")
            else -> emptyList()
        }
    }

    fun mapChapterTopicToDbTopic(chapterTopic: String): String {
        val t = chapterTopic.trim().lowercase()
        if (byDbTopic.containsKey(chapterTopic)) return chapterTopic
        rawToCanonicalTopic[t]?.let { return it }
        return when {
            listOf("food", "drink", "dining", "cafe", "coffee", "restaurant", "recipe", "cooking", "kitchen", "supermarket", "meal", "table", "hospitality", "yemək", "qida", "mətbəx", "kafe", "restoran", "resept").any { t.contains(it) } -> "Food & Dining"
            listOf("health", "body", "doctor", "medical", "pharmacy", "sleep", "stress", "medicine", "bio", "clinic", "sağlam", "bədən", "həkim", "aptek", "tibb", "yuxu").any { t.contains(it) } -> "Health & Body"
            listOf("travel", "city", "airport", "hotel", "transport", "direction", "country", "countries", "geography", "tourism", "place", "holiday", "town", "village", "urban", "səyahət", "şəhər", "aeroport", "otel", "nəqliyyat", "ölkə", "istiqamət", "yol").any { t.contains(it) } -> "Travel & City"
            listOf("work", "career", "job", "office", "business", "finance", "economy", "econom", "market", "interview", "cv", "startup", "leader", "project", "money", "bank", "law", "legal", "contract", "diploma", "management", "iş", "peşə", "karyera", "ofis", "biznes", "maliyyə", "iqtisadi", "müsahibə").any { t.contains(it) } -> "Work & Career"
            listOf("edu", "school", "study", "learn", "university", "language", "academic", "research", "writing", "essay", "grammar", "spell", "book", "read", "cognitive", "neuro", "psych", "təhsil", "məktəb", "universitet", "öyrən", "dil", "tədqiqat", "esse", "qrammatika", "hərfləmə").any { t.contains(it) } -> "Education & Mind"
            listOf("nature", "animal", "weather", "climate", "env", "green", "recycl", "energy", "eco", "season", "forest", "space", "təbiət", "heyvan", "hava", "iqlim", "ətraf", "yaşıl", "enerji", "təkrar emal").any { t.contains(it) } -> "Nature & Environment"
            listOf("greet", "intro", "commun", "phone", "call", "email", "mail", "message", "invit", "apolog", "politeness", "polite", "debate", "argument", "rhetoric", "media", "news", "journal", "social_media", "conflict", "opinion", "pragmat", "dialect", "idiom", "salam", "ünsiyyət", "telefon", "mesaj", "dəvət", "üzr", "debat", "nəzakət", "dialoq", "xəbər", "ritorika").any { t.contains(it) } -> "Communication"
            listOf("cultur", "art", "music", "film", "movie", "cinema", "lit", "history", "tradit", "celebrat", "festival", "hobby", "sport", "leisure", "society", "social", "ethic", "value", "philo", "religion", "fashion", "design", "architect", "humor", "satire", "mədəni", "incəsənət", "musiqi", "kino", "film", "ədəbi", "tarix", "bayram", "hobbi", "idman", "cəmiyyət", "etika", "fəlsəfə", "memar").any { t.contains(it) } -> "Culture & Society"
            listOf("tech", "sci", "internet", "digital", "cyber", "ai_", "_ai", "robot", "automat", "invent", "engineer", "comput", "texnologiya", "elm", "internet", "rəqəmsal", "kiber", "süni intellekt", "ixtira").any { t.contains(it) } -> "Technology & Science"
            else -> "Daily Life"
        }
    }

    /**
     * Returns an exact, chapter-specific vector icon, emoji, and cohesive pastel card color
     * covering ALL 175 curriculum chapters so every lesson & sentence card matches the Dictionary ("Lüğət") aesthetic.
     */
    fun forChapter(chapterTopic: String, chapterTitleAz: String): TopicVisualMeta {
        val t = "${chapterTopic.trim()} ${chapterTitleAz.trim()}".lowercase()
        val mapped = mapChapterTopicToDbTopic(t)
        val base = forTopic(mapped)
        val triple: Triple<String, ImageVector, Color> = when {
            listOf("greet", "salam", "tanıt", "necə").any { t.contains(it) } ->
                Triple("👋", Icons.Default.WavingHand, TopicGold)
            listOf("politeness", "üzr", "nəzakət", "xahiş").any { t.contains(it) } ->
                Triple("🤝", Icons.Default.Handshake, TopicBlush)
            listOf("country", "countries", "ölkə", "milliyyət", "global", "qlobal").any { t.contains(it) } ->
                Triple("🌍", Icons.Default.Public, TopicSky)
            listOf("phone", "call", "telefon", "zəng", "mesaj", "mail").any { t.contains(it) } ->
                Triple("📱", Icons.Default.PhoneAndroid, TopicPeriwinkle)
            listOf("spell", "hərflə", "yazı", "essay", "esse", "report", "hesabat").any { t.contains(it) } ->
                Triple("✍️", Icons.Default.Edit, TopicLavender)
            listOf("personal_info", "yaş", "100-ə", "sayma", "rəqəm", "number").any { t.contains(it) } ->
                Triple("🔢", Icons.Default.Pin, TopicAmber)
            listOf("date", "month", "calendar", "aylar", "tarix").any { t.contains(it) } ->
                Triple("📅", Icons.Default.CalendarMonth, TopicAmber)
            listOf("time", "clock", "saat", "cədvəl", "zaman").any { t.contains(it) } ->
                Triple("⏰", Icons.Default.Schedule, TopicGold)
            listOf("supermarket", "shop", "market", "alış", "qiymət", "store").any { t.contains(it) } ->
                Triple("🛒", Icons.Default.ShoppingCart, TopicCoral)
            listOf("consumer", "istehlak", "reklam").any { t.contains(it) } ->
                Triple("🛍️", Icons.Default.ShoppingBag, TopicCoral)
            listOf("restaurant", "cafe", "coffee", "kafe", "restoran", "sifariş", "masa", "dəvət", "qonaq", "recipe", "resept", "yemək").any { t.contains(it) } ->
                Triple("🍽️", Icons.Default.Restaurant, TopicCoral)
            listOf("airport", "flight", "travel", "aeroport", "hava limanı", "bilet", "səyahət", "nəqliyyat").any { t.contains(it) } ->
                Triple("✈️", Icons.Default.Flight, TopicSky)
            listOf("hotel", "otel", "bron").any { t.contains(it) } ->
                Triple("🏨", Icons.Default.Hotel, TopicSeafoam)
            listOf("direction", "istiqamət", "yol soruş").any { t.contains(it) } ->
                Triple("🧭", Icons.Default.Explore, TopicSky)
            listOf("city", "town", "urban", "şəhər", "kənd", "memar").any { t.contains(it) } ->
                Triple("🏙️", Icons.Default.LocationCity, TopicSky)
            listOf("home", "room", "house", "mənzil", "ev ", "otaq", "mebel").any { t.contains(it) } ->
                Triple("🏠", Icons.Default.Home, TopicGold)
            listOf("cloth", "geyim", "ölçü", "üslub", "fashion").any { t.contains(it) } ->
                Triple("👕", Icons.Default.Checkroom, TopicBlush)
            listOf("appearance", "görünüş", "xarakter").any { t.contains(it) } ->
                Triple("🙂", Icons.Default.Face, TopicBlush)
            listOf("family", "ailə", "uşaq", "dost", "münasibət").any { t.contains(it) } ->
                Triple("👨‍👩‍👧", Icons.Default.FamilyRestroom, TopicBlush)
            listOf("community", "könüllü", "sosial layihə", "cəmiyyət").any { t.contains(it) } ->
                Triple("🤲", Icons.Default.VolunteerActivism, TopicMint)
            listOf("celebrat", "bayram", "ənənə", "ad günü", "özəl gün").any { t.contains(it) } ->
                Triple("🎉", Icons.Default.Celebration, TopicOrchid)
            listOf("emergenc", "fövqəladə", "yardım").any { t.contains(it) } ->
                Triple("🚨", Icons.Default.Warning, TopicCoral)
            listOf("weather", "hava ", "iqlim", "temperatur", "enerji", "təkrar emal").any { t.contains(it) } ->
                Triple("🌤️", Icons.Default.WbSunny, TopicSeafoam)
            listOf("nature", "animal", "təbiət", "heyvan").any { t.contains(it) } ->
                Triple("🌿", Icons.Default.Eco, TopicSeafoam)
            listOf("health", "doctor", "sağlam", "bədən", "həkim", "aptek", "tibb", "yuxu", "stress").any { t.contains(it) } ->
                Triple("🩺", Icons.Default.MedicalServices, TopicMint)
            listOf("psych", "cognitive", "neuro", "psixologiya", "yaddaş", "qərarvermə", "vərdiş", "düşüncə").any { t.contains(it) } ->
                Triple("🧠", Icons.Default.Psychology, TopicLavender)
            listOf("sport", "idman", "hobbi", "asudə").any { t.contains(it) } ->
                Triple("⚽", Icons.Default.SportsSoccer, TopicMint)
            listOf("cinema", "movie", "film", "kino", "musiqi", "music").any { t.contains(it) } ->
                Triple("🎬", Icons.Default.Movie, TopicOrchid)
            listOf("biograph", "hekayə", "kitab", "ədəbi", "roman", "oxu").any { t.contains(it) } ->
                Triple("📖", Icons.Default.AutoStories, TopicOrchid)
            listOf("art_design", "art_aesthetics", "incəsənət", "dizayn").any { t.contains(it) } ->
                Triple("🎨", Icons.Default.Palette, TopicOrchid)
            listOf("job", "work", "office", "iş ", "peşə", "ofis", "müsahibə", "karyera", "cv").any { t.contains(it) } ->
                Triple("💼", Icons.Default.BusinessCenter, TopicPeriwinkle)
            listOf("management", "idarə", "komanda", "layihə", "strateg", "invest").any { t.contains(it) } ->
                Triple("👥", Icons.Default.Groups, TopicPeriwinkle)
            listOf("money", "bank", "finance", "iqtisad", "büdcə", "maliyyə", "bazar", "biznes", "startap", "demograph", "miqrasiya").any { t.contains(it) } ->
                Triple("📊", Icons.Default.BarChart, TopicPeriwinkle)
            listOf("law", "legal", "hüquq", "məhkəmə", "siyasət", "dövlət", "diplomat", "philo", "fəlsəfə", "etika", "dəyər").any { t.contains(it) } ->
                Triple("⚖️", Icons.Default.Gavel, TopicLavender)
            listOf("tech", "ai_", "_ai", "cyber", "texnologiya", "internet", "kiber", "süni intellekt", "rəqəmsal").any { t.contains(it) } ->
                Triple("💻", Icons.Default.Computer, TopicAmber)
            listOf("space", "kosmos", "elm", "ixtira").any { t.contains(it) } ->
                Triple("🔬", Icons.Default.Biotech, TopicAmber)
            listOf("future", "plan", "gələcək", "arzu").any { t.contains(it) } ->
                Triple("🚀", Icons.Default.RocketLaunch, TopicSky)
            listOf("present", "conference", "təqdimat", "konfrans", "çıxış").any { t.contains(it) } ->
                Triple("🎤", Icons.Default.Mic, TopicLavender)
            listOf("rhetor", "persua", "opinion", "debat", "arqument", "fikir", "inandır", "danışıqlar").any { t.contains(it) } ->
                Triple("🗣️", Icons.Default.RecordVoiceOver, TopicBlush)
            listOf("dialect", "tərcümə", "dilçilik", "bilingual").any { t.contains(it) } ->
                Triple("🌐", Icons.Default.Translate, TopicLavender)
            listOf("idiom", "commun", "üzr", "izah", "dialoq", "ünsiyyət", "praqmat").any { t.contains(it) } ->
                Triple("💬", Icons.Default.ChatBubbleOutline, TopicBlush)
            listOf("humor", "satire", "yumor", "ironiya", "sarkazm").any { t.contains(it) } ->
                Triple("😄", Icons.Default.Mood, TopicOrchid)
            listOf("review", "rəy", "icmal", "tənqid").any { t.contains(it) } ->
                Triple("⭐", Icons.Default.Star, TopicAmber)
            listOf("study", "edu", "school", "öyrən", "dil", "məktəb", "universitet", "təhsil", "tədqiqat").any { t.contains(it) } ->
                Triple("🎓", Icons.Default.School, TopicLavender)
            listOf("object", "əşya", "itmiş").any { t.contains(it) } ->
                Triple("🎒", Icons.Default.Backpack, TopicGold)
            listOf("media", "news", "xəbər", "jurnalist", "sosial şəbəkə", "recent_events", "son hadisə").any { t.contains(it) } ->
                Triple("📰", Icons.Default.Newspaper, TopicBlush)
            listOf("routine", "rutin", "səhər", "həftə sonu").any { t.contains(it) } ->
                Triple("☀️", Icons.Default.WbSunny, TopicGold)
            listOf("history", "tarix", "keçmiş", "xatirə", "dünən", "culture_shock", "mədəni kimlik", "irs", "mədəniyyət").any { t.contains(it) } ->
                Triple("🏛️", Icons.Default.History, TopicOrchid)
            listOf("exam", "yekun", "təkrar", "imtahan", "ustalıq").any { t.contains(it) } ->
                Triple("🏆", Icons.Default.EmojiEvents, TopicAmber)
            else -> Triple(base.emoji, base.icon, base.cardColor)
        }
        return base.copy(emoji = triple.first, icon = triple.second, cardColor = triple.third)
    }

    fun cefrTitle(code: String, ui: UiLanguage): String = UiLocalizer.cefrTitle(code, ui)

    fun cefrTitleAz(code: String): String = UiLocalizer.cefrTitle(code, UiLanguage.AZ)
}

enum class TopicGameMode(
    val id: String,
    val titleAz: String,
    val accentColor: Color,
    val isCoreEight: Boolean = true
) {
    FLASHCARDS("flashcards", "Lüğət", Color(0xFF3B8EEA)),
    CHOOSE_WORD("choose_word", "Sözü seç", Color(0xFF34D399)),
    LISTEN_SELECT("listen_select", "Dinlə & seç", Color(0xFF60A5FA)),
    FIND_VISUAL("find_visual", "Şəkli tap", Color(0xFFF59E0B)),
    MATCH_PAIRS("match_pairs", "Sözləri uyğunlaşdır", Color(0xFF2DD4BF)),
    COMPLETE_WORD("complete_word", "Sözü tamamla", Color(0xFFF97316)),
    LISTEN_WRITE("listen_write", "Dinlə & yaz", Color(0xFFA78BFA)),
    MIXED_GAME("mixed_game", "Qarışıq oyun", Color(0xFFF7B924)),
    CROSSWORD("crossword", "Krossvord", Color(0xFF14B8A6), isCoreEight = false),
    GRAMMAR("grammar", "Qrammatika", Color(0xFF8B5CF6), isCoreEight = false),
    VIDEO_SCENE("video_scene", "Film & Video", Color(0xFF10B981), isCoreEight = false);

    fun title(ui: UiLanguage): String = UiLocalizer.gameModeTitle(id, ui)

    companion object {
        val coreEight: List<TopicGameMode> = entries.filter { it.isCoreEight }
    }
}

data class TopicGameSession(
    val sessionKey: String,
    val titleAz: String,
    val subtitleAz: String,
    val topicMeta: TopicVisualMeta,
    val cefrLevel: String,
    val words: List<TopicStudyItem>,
    val isSentences: Boolean = false,
    val chapter: com.example.data.content.CurriculumChapter? = null,
    val grammarRule: com.example.data.content.GrammarRuleLesson? = null,
    val matchedMovieScenes: List<com.example.domain.MatchedSceneResult> = emptyList(),
    val chapterAiLesson: com.example.data.content.CurriculumLesson? = null,
    val chapterTestLesson: com.example.data.content.CurriculumLesson? = null
) {
    fun displayTitle(ui: UiLanguage): String = when {
        chapter != null -> chapter.title(ui)
        sessionKey.startsWith("topic_") -> topicMeta.title(ui)
        else -> titleAz
    }

    fun displaySubtitle(ui: UiLanguage): String {
        val l = UiLocalizer.labels(ui)
        val unitWord = if (isSentences) l.sentenceSingular else l.wordSingular
        val lvl = if (cefrLevel == "ALL") l.allLevels else cefrLevel
        return if (chapter != null) {
            "${l.chapter} ${chapter.chapterNumber} • $cefrLevel • ${words.size} $unitWord"
        } else {
            "$lvl • ${words.size} $unitWord"
        }
    }
}

data class TopicStudyItem(
    val id: String,
    val targetText: String,
    val translationAz: String,
    val ipa: String = "",
    val partOfSpeech: String = "",
    val exampleSentence: String = "",
    val exampleTranslationAz: String = "",
    val cefrLevel: String = "A1",
    val topic: String = "Daily Life",
    val translationEn: String = "",
    val translationRu: String = "",
    val translationDe: String = "",
    val forms: String = ""
) {
    fun rawTranslation(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> translationAz
        UiLanguage.EN -> translationEn.ifBlank { translationAz }
        UiLanguage.RU -> translationRu.ifBlank { translationEn.ifBlank { translationAz } }
        UiLanguage.DE -> translationDe.ifBlank { translationEn.ifBlank { translationAz } }
        UiLanguage.TR -> translationAz.ifBlank { translationEn }
        UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> translationEn.ifBlank { translationAz }
    }

    fun translation(ui: UiLanguage): String =
        com.example.domain.MeaningFormatter.primaryMeaning(rawTranslation(ui))

    fun secondaryMeaningNote(
        learningLanguage: com.example.i18n.LearningLanguage,
        ui: UiLanguage
    ): String? = com.example.domain.MeaningFormatter.format(
        rawTranslation = rawTranslation(ui),
        targetWord = targetText,
        learningLanguage = learningLanguage,
        uiLanguage = ui
    ).secondaryNote
}
