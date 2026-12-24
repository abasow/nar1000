package com.example.i18n

import com.example.data.content.SceneSourceType
import com.example.data.content.SceneSpeechSpeed

/**
 * Localizes lesson content, unit titles, sub-lesson titles, exercise prompts,
 * explanations, and scene metadata into ALL 8 supported UI languages:
 * AZ, EN, RU, DE, TR, FR, ES, IT.
 *
 * When a content map only has Azerbaijani strings (e.g. from the imported JSON
 * courses), this localizer ensures non-AZ UI languages see localized instructional
 * text instead of staying stuck in Azerbaijani.
 */
object ContentLocalizer {

    private data class Localized8(
        val az: String,
        val en: String,
        val ru: String,
        val de: String,
        val tr: String,
        val fr: String,
        val es: String,
        val it: String
    ) {
        fun get(ui: UiLanguage): String = when (ui) {
            UiLanguage.AZ -> az
            UiLanguage.EN -> en
            UiLanguage.RU -> ru
            UiLanguage.DE -> de
            UiLanguage.TR -> tr
            UiLanguage.FR -> fr
            UiLanguage.ES -> es
            UiLanguage.IT -> it
        }
    }

    private fun l8(
        az: String,
        en: String,
        ru: String,
        de: String,
        tr: String,
        fr: String,
        es: String,
        it: String
    ) = Localized8(az, en, ru, de, tr, fr, es, it)

    /**
     * Resolves a text from a localized map with proper fallback order:
     * - For AZ: AZ -> EN -> first non-blank
     * - For any other UI language: ui -> EN -> DE/RU -> AZ -> first non-blank
     */
    fun fallbackFromMap(map: Map<UiLanguage, String>, ui: UiLanguage): String {
        map[ui]?.takeIf { it.isNotBlank() }?.let { return it }
        if (ui == UiLanguage.AZ) {
            return map[UiLanguage.AZ]?.takeIf { it.isNotBlank() }
                ?: map[UiLanguage.EN]?.takeIf { it.isNotBlank() }
                ?: map.values.firstOrNull { it.isNotBlank() }.orEmpty()
        }
        return map[UiLanguage.EN]?.takeIf { it.isNotBlank() }
            ?: map[UiLanguage.AZ]?.takeIf { it.isNotBlank() }
            ?: map.values.firstOrNull { it.isNotBlank() }.orEmpty()
    }

    private val exactLessonTitles: Map<String, Localized8> = mapOf(
        "1. Lüğət və Əsas İfadələr" to l8(
            az = "1. Lüğət və Əsas İfadələr",
            en = "1. Vocabulary & Key Phrases",
            ru = "1. Словарь и основные фразы",
            de = "1. Wortschatz & Schlüsselphrasen",
            tr = "1. Kelime ve Temel İfadeler",
            fr = "1. Vocabulaire et phrases clés",
            es = "1. Vocabulario y frases clave",
            it = "1. Vocabolario e frasi chiave"
        ),
        "2. Qrammatika və Struktur" to l8(
            az = "2. Qrammatika və Struktur",
            en = "2. Grammar & Structure",
            ru = "2. Грамматика и структура",
            de = "2. Grammatik & Struktur",
            tr = "2. Dilbilgisi ve Yapı",
            fr = "2. Grammaire et structure",
            es = "2. Gramática y estructura",
            it = "2. Grammatica e struttura"
        ),
        "3. Tələffüz, Dinləmə və Oxu" to l8(
            az = "3. Tələffüz, Dinləmə və Oxu",
            en = "3. Pronunciation, Listening & Reading",
            ru = "3. Произношение, аудирование и чтение",
            de = "3. Aussprache, Hören & Lesen",
            tr = "3. Telaffuz, Dinleme ve Okuma",
            fr = "3. Prononciation, écoute et lecture",
            es = "3. Pronunciación, escucha y lectura",
            it = "3. Pronuncia, ascolto e lettura"
        ),
        "4. [KP] Danışıq Praktikası" to l8(
            az = "4. [KP] Danışıq Praktikası",
            en = "4. [SP] Speaking Practice",
            ru = "4. [УП] Разговорная практика",
            de = "4. [SP] Sprechpraxis",
            tr = "4. [KP] Konuşma Pratiği",
            fr = "4. [PO] Pratique orale",
            es = "4. [PO] Práctica oral",
            it = "4. [PO] Pratica orale"
        ),
        "5. [Sİ] Dialoq və Söhbət Məşqi" to l8(
            az = "5. [Sİ] Dialoq və Söhbət Məşqi",
            en = "5. [AI] Dialogue & Conversation Drill",
            ru = "5. [ИИ] Диалог и разговорный тренинг",
            de = "5. [KI] Dialog- & Gesprächstraining",
            tr = "5. [YZ] Diyalog ve Sohbet Pratiği",
            fr = "5. [IA] Dialogue et conversation",
            es = "5. [IA] Diálogo y conversación",
            it = "5. [IA] Dialogo e conversazione"
        ),
        "6. Kontekst və İfadələr" to l8(
            az = "6. Kontekst və İfadələr",
            en = "6. Context & Expressions",
            ru = "6. Контекст и выражения",
            de = "6. Kontext & Ausdrücke",
            tr = "6. Bağlam ve İfadeler",
            fr = "6. Contexte et expressions",
            es = "6. Contexto y expresiones",
            it = "6. Contesto ed espressioni"
        ),
        "7. Bölmə Sonu Yekun Testi" to l8(
            az = "7. Bölmə Sonu Yekun Testi",
            en = "7. Unit Final Test",
            ru = "7. Итоговый тест раздела",
            de = "7. Kapitel-Abschlusstest",
            tr = "7. Bölüm Sonu Final Testi",
            fr = "7. Test final de l'unité",
            es = "7. Examen final de la unidad",
            it = "7. Test finale dell'unità"
        )
    )

    fun localizeLessonTitle(rawTitle: String, ui: UiLanguage): String {
        if (ui == UiLanguage.AZ || rawTitle.isBlank()) return rawTitle
        val trimmed = rawTitle.trim()
        exactLessonTitles[trimmed]?.let { return it.get(ui) }
        return trimmed
    }

    private val unitSuffixRules: List<Pair<Regex, Localized8>> = listOf(
        Regex("salamlaşma|tanışlıq", RegexOption.IGNORE_CASE) to l8(
            "Salamlaşma və Tanışlıq", "Greetings & Introductions", "Приветствия и знакомство",
            "Begrüßung & Vorstellung", "Selamlaşma ve Tanışma", "Salutations et présentations",
            "Saludos y presentaciones", "Saluti e presentazioni"
        ),
        Regex("ailə|yaxınlar", RegexOption.IGNORE_CASE) to l8(
            "Ailə və Yaxınlar", "Family & Relatives", "Семья и близкие",
            "Familie & Angehörige", "Aile ve Yakınlar", "Famille et proches",
            "Familia y parientes", "Famiglia e parenti"
        ),
        Regex("saylar|rəqəmlər|günlər|saat", RegexOption.IGNORE_CASE) to l8(
            "Saylar, Günlər və Saat", "Numbers, Days & Time", "Числа, дни и время",
            "Zahlen, Tage & Uhrzeit", "Sayılar, Günler ve Saat", "Nombres, jours et heure",
            "Números, días y hora", "Numeri, giorni e ora"
        ),
        Regex("kafe|yemək sifarişi", RegexOption.IGNORE_CASE) to l8(
            "Kafe və Yemək Sifarişi", "Cafe & Ordering Food", "Кафе и заказ еды",
            "Café & Essen bestellen", "Kafe ve Yemek Siparişi", "Café et commandes",
            "Café y pedir comida", "Caffè e ordinazioni"
        ),
        Regex("restoran|mətbəx|ərzaq", RegexOption.IGNORE_CASE) to l8(
            "Restoran və Mətbəx", "Restaurant & Cuisine", "Ресторан и кухня",
            "Restaurant & Küche", "Restoran ve Mutfak", "Restaurant et cuisine",
            "Restaurante y cocina", "Ristorante e cucina"
        ),
        Regex("\\bev\\b|otaqlar|mənzil", RegexOption.IGNORE_CASE) to l8(
            "Ev və Otaqlar", "Home & Rooms", "Дом и комнаты",
            "Zuhause & Zimmer", "Ev ve Odalar", "Maison et pièces",
            "Casa y habitaciones", "Casa e stanze"
        ),
        Regex("şəhərdə|istiqamət|ünvan", RegexOption.IGNORE_CASE) to l8(
            "Şəhərdə İstiqamət", "City & Directions", "Город и направления",
            "Stadt & Wegbeschreibung", "Şehirde Yönler", "Ville et directions",
            "Ciudad y direcciones", "Città e indicazioni"
        ),
        Regex("gündəlik rejim|gündəlik həyat", RegexOption.IGNORE_CASE) to l8(
            "Gündəlik Rejim", "Daily Routine", "Распорядок дня",
            "Tagesablauf", "Günlük Rutin", "Routine quotidienne",
            "Rutina diaria", "Routine quotidiana"
        ),
        Regex("alış-veriş|geyim|paltar|mağaza", RegexOption.IGNORE_CASE) to l8(
            "Alış-veriş və Geyim", "Shopping & Clothing", "Покупки и одежда",
            "Einkaufen & Kleidung", "Alışveriş ve Giyim", "Shopping et vêtements",
            "Compras y ropa", "Shopping e abbigliamento"
        ),
        Regex("hava|fəsillər|iqlim", RegexOption.IGNORE_CASE) to l8(
            "Hava və Fəsillər", "Weather & Seasons", "Погода и сезоны",
            "Wetter & Jahreszeiten", "Hava ve Mevsimler", "Météo et saisons",
            "Clima y estaciones", "Meteo e stagioni"
        ),
        Regex("hobbi|idman|asudə", RegexOption.IGNORE_CASE) to l8(
            "Hobbilər və İdman", "Hobbies & Sports", "Хобби и спорт",
            "Hobbys & Sport", "Hobiler ve Spor", "Loisirs et sports",
            "Aficiones y deportes", "Hobby e sport"
        ),
        Regex("sağlam həyat", RegexOption.IGNORE_CASE) to l8(
            "Sağlam Həyat Tərzi", "Healthy Lifestyle", "Здоровый образ жизни",
            "Gesunder Lebensstil", "Sağlıklı Yaşam", "Mode de vie sain",
            "Estilo de vida saludable", "Stile di vita sano"
        ),
        Regex("sağlamlıq|həkim|xəstəxana", RegexOption.IGNORE_CASE) to l8(
            "Sağlamlıq və Həkim", "Health & Doctor", "Здоровье и врач",
            "Gesundheit & Arzt", "Sağlık ve Doktor", "Santé et médecin",
            "Salud y médico", "Salute e medico"
        ),
        Regex("səyahət problem", RegexOption.IGNORE_CASE) to l8(
            "Səyahət Problemləri", "Travel Issues", "Проблемы в поездке",
            "Reiseprobleme", "Seyahat Sorunları", "Problèmes de voyage",
            "Problemas de viaje", "Problemi di viaggio"
        ),
        Regex("səyahət|turizm|otel|hava limanı", RegexOption.IGNORE_CASE) to l8(
            "Səyahət", "Travel", "Путешествия",
            "Reisen", "Seyahat", "Voyage",
            "Viajes", "Viaggi"
        ),
        Regex("keçmiş|xatirə", RegexOption.IGNORE_CASE) to l8(
            "Keçmiş Xatirələr", "Past Memories", "Воспоминания о прошлом",
            "Erinnerungen", "Geçmiş Anılar", "Souvenirs du passé",
            "Recuerdos del pasado", "Ricordi del passato"
        ),
        Regex("gələcək|planlar", RegexOption.IGNORE_CASE) to l8(
            "Gələcək Planlar", "Future Plans", "Планы на будущее",
            "Zukunftspläne", "Gelecek Planlar", "Projets d'avenir",
            "Planes futuros", "Piani futuri"
        ),
        Regex("karyera|müsahibə", RegexOption.IGNORE_CASE) to l8(
            "Karyera və Müsahibə", "Career & Interview", "Карьера и собеседование",
            "Karriere & Bewerbungsgespräch", "Kariyer ve Mülakat", "Carrière et entretien",
            "Carrera y entrevista", "Carriera e colloquio"
        ),
        Regex("\\biş\\b|peşələr|ofis", RegexOption.IGNORE_CASE) to l8(
            "İş və Peşələr", "Work & Professions", "Работа и профессии",
            "Arbeit & Berufe", "İş ve Meslekler", "Travail et métiers",
            "Trabajo y profesiones", "Lavoro e professioni"
        ),
        Regex("təhsil|öyrənmə|universitet|məktəb", RegexOption.IGNORE_CASE) to l8(
            "Təhsil və Öyrənmə", "Education & Learning", "Образование и обучение",
            "Bildung & Lernen", "Eğitim ve Öğrenme", "Éducation et apprentissage",
            "Educación y aprendizaje", "Istruzione e apprendimento"
        ),
        Regex("müqayisə", RegexOption.IGNORE_CASE) to l8(
            "Müqayisələr", "Comparisons", "Сравнения",
            "Vergleiche", "Karşılaştırmalar", "Comparaisons",
            "Comparaciones", "Confronti"
        ),
        Regex("nəqliyyat|yolculuq|qatarda|avtobus", RegexOption.IGNORE_CASE) to l8(
            "Nəqliyyat və Yolculuq", "Transport & Journey", "Транспорт и дорога",
            "Verkehr & Reise", "Ulaşım ve Yolculuk", "Transport et trajet",
            "Transporte y viaje", "Trasporti e viaggio"
        ),
        Regex("telefon|mesaj|rabitə", RegexOption.IGNORE_CASE) to l8(
            "Telefon və Mesajlaşma", "Phone & Messaging", "Телефон и сообщения",
            "Telefon & Nachrichten", "Telefon ve Mesajlaşma", "Téléphone et messages",
            "Teléfono y mensajes", "Telefono e messaggi"
        ),
        Regex("təbiət|heyvanlar", RegexOption.IGNORE_CASE) to l8(
            "Təbiət və Heyvanlar", "Nature & Animals", "Природа и животные",
            "Natur & Tiere", "Doğa ve Hayvanlar", "Nature et animaux",
            "Naturaleza y animales", "Natura e animali"
        ),
        Regex("mədəniyyət|bayramlar|ənənə", RegexOption.IGNORE_CASE) to l8(
            "Mədəniyyət və Bayramlar", "Culture & Holidays", "Культура и праздники",
            "Kultur & Feste", "Kültür ve Bayramlar", "Culture et fêtes",
            "Cultura y fiestas", "Cultura e festività"
        ),
        Regex("duyğu|xarakter|hisslər", RegexOption.IGNORE_CASE) to l8(
            "Duyğular və Xarakter", "Emotions & Character", "Эмоции и характер",
            "Gefühle & Charakter", "Duygular ve Karakter", "Émotions et caractère",
            "Emociones y carácter", "Emozioni e carattere"
        ),
        Regex("təcrübə|hekayə", RegexOption.IGNORE_CASE) to l8(
            "Təcrübələr və Hekayələr", "Experiences & Stories", "Опыт и истории",
            "Erfahrungen & Geschichten", "Deneyimler ve Hikayeler", "Expériences et récits",
            "Experiencias e historias", "Esperienze e storie"
        ),
        Regex("şərt|hipotez|arzular", RegexOption.IGNORE_CASE) to l8(
            "Şərt Cümlələri", "Conditionals", "Условные предложения",
            "Bedingungssätze", "Koşul Cümleleri", "Conditionnels",
            "Condicionales", "Condizionali"
        ),
        Regex("texnologiya|internet|rəqəmsal", RegexOption.IGNORE_CASE) to l8(
            "Texnologiya və İnternet", "Technology & Internet", "Технологии и интернет",
            "Technologie & Internet", "Teknoloji ve İnternet", "Technologie et Internet",
            "Tecnología e Internet", "Tecnologia e Internet"
        ),
        Regex("xəbər|media|mətbuat", RegexOption.IGNORE_CASE) to l8(
            "Xəbərlər və Media", "News & Media", "Новости и медиа",
            "Nachrichten & Medien", "Haberler ve Medya", "Actualités et médias",
            "Noticias y medios", "Notizie e media"
        ),
        Regex("ətraf mühit|ekologiya", RegexOption.IGNORE_CASE) to l8(
            "Ətraf Mühit və İqlim", "Environment & Climate", "Экология и климат",
            "Umwelt & Klima", "Çevre ve İklim", "Environnement et climat",
            "Medio ambiente y clima", "Ambiente e clima"
        ),
        Regex("təklif|şikayət|razılaşma", RegexOption.IGNORE_CASE) to l8(
            "Təklif, Şikayət və Razılaşma", "Requests, Complaints & Agreement",
            "Предложения, жалобы и согласие", "Vorschläge, Beschwerden & Einigung",
            "Öneri, Şikayet ve Anlaşma", "Propositions, plaintes et accords",
            "Sugerencias, quejas y acuerdos", "Proposte, reclami e accordi"
        ),
        Regex("arqument|fikir|müzakirə", RegexOption.IGNORE_CASE) to l8(
            "Arqumentasiya və Fikir", "Arguments & Opinions", "Аргументация и мнения",
            "Argumentation & Meinungen", "Tartışma ve Görüş", "Argumentation et opinions",
            "Argumentación y opiniones", "Argomentazione e opinioni"
        ),
        Regex("iqtisadiyyat|maliyyə|biznes|bank", RegexOption.IGNORE_CASE) to l8(
            "İqtisadiyyat və Maliyyə", "Economy & Finance", "Экономика и финансы",
            "Wirtschaft & Finanzen", "Ekonomi ve Finans", "Économie et finance",
            "Economía y finanzas", "Economia e finanza"
        ),
        Regex("elm|süni intellekt|tədqiqat", RegexOption.IGNORE_CASE) to l8(
            "Elm və Süni İntellekt", "Science & AI", "Наука и ИИ",
            "Wissenschaft & KI", "Bilim ve Yapay Zeka", "Science et IA",
            "Ciencia e IA", "Scienza e IA"
        ),
        Regex("cəmiyyət|dəyərlər|sosial", RegexOption.IGNORE_CASE) to l8(
            "Cəmiyyət və Dəyərlər", "Society & Values", "Общество и ценности",
            "Gesellschaft & Werte", "Toplum ve Değerler", "Société et valeurs",
            "Sociedad y valores", "Società e valori"
        ),
        Regex("ədəbiyyat|incəsənət|kino|musiqi", RegexOption.IGNORE_CASE) to l8(
            "Ədəbiyyat və İncəsənət", "Literature & Arts", "Литература и искусство",
            "Literatur & Kunst", "Edebiyat ve Sanat", "Littérature et arts",
            "Literatura y arte", "Letteratura e arte"
        ),
        Regex("hüquq|vətəndaş|qanun|siyasət|diplomat", RegexOption.IGNORE_CASE) to l8(
            "Hüquq və Vətəndaşlıq", "Law & Civic Life", "Право и гражданство",
            "Recht & Gesellschaft", "Hukuk ve Vatandaşlık", "Droit et citoyenneté",
            "Derecho y ciudadanía", "Diritto e cittadinanza"
        ),
        Regex("rəhbərlik|liderlik|idarəetmə", RegexOption.IGNORE_CASE) to l8(
            "Liderlik və İdarəetmə", "Leadership & Management", "Лидерство и управление",
            "Führung & Management", "Liderlik ve Yönetim", "Leadership et gestion",
            "Liderazgo y gestión", "Leadership e gestione"
        ),
        Regex("tarix|fəlsəfə", RegexOption.IGNORE_CASE) to l8(
            "Tarix və Fəlsəfə", "History & Philosophy", "История и философия",
            "Geschichte & Philosophie", "Tarih ve Felsefe", "Histoire et philosophie",
            "Historia y filosofía", "Storia e filosofia"
        ),
        Regex("akademik|ritorika|əsər|idiom|məcazi|mədəni nüans", RegexOption.IGNORE_CASE) to l8(
            "Akademik və İfadəli Nitq", "Academic & Expressive Style", "Академическая и образная речь",
            "Akademischer & ausdrucksstarker Stil", "Akademik ve Etkili Anlatım",
            "Style académique et expressif", "Estilo académico y expresivo",
            "Stile accademico ed espressivo"
        ),
        Regex("məchul", RegexOption.IGNORE_CASE) to l8(
            "Məchul Növ", "Passive Voice", "Страдательный залог",
            "Passiv", "Edilgen Çatı", "Voix passive",
            "Voz pasiva", "Forma passiva"
        ),
        Regex("yoxlama|təkrar|yekun", RegexOption.IGNORE_CASE) to l8(
            "Yoxlama və Təkrar", "Review & Checkpoint", "Повторение и проверка",
            "Wiederholung & Test", "Tekrar ve Kontrol", "Révision et bilan",
            "Repaso y control", "Ripasso e verifica"
        )
    )

    private val unitPrefixRegex = Regex("^Bölmə\\s+(\\d+)\\s*:\\s*(.+)$", RegexOption.IGNORE_CASE)

    fun localizeUnitTitle(rawTitle: String, ui: UiLanguage): String {
        if (ui == UiLanguage.AZ || rawTitle.isBlank()) return rawTitle
        val trimmed = rawTitle.trim()
        val match = unitPrefixRegex.matchEntire(trimmed)
        val unitLabel = when (ui) {
            UiLanguage.AZ -> "Bölmə"
            UiLanguage.EN -> "Unit"
            UiLanguage.RU -> "Раздел"
            UiLanguage.DE -> "Kapitel"
            UiLanguage.TR -> "Bölüm"
            UiLanguage.FR -> "Unité"
            UiLanguage.ES -> "Unidad"
            UiLanguage.IT -> "Unità"
        }
        val num = match?.groupValues?.getOrNull(1)
        val suffix = (match?.groupValues?.getOrNull(2) ?: trimmed).trim()
        val translatedSuffix = unitSuffixRules.firstOrNull { (rx, _) -> rx.containsMatchIn(suffix) }
            ?.second?.get(ui)
            ?: suffix
        return if (num != null) "$unitLabel $num: $translatedSuffix" else translatedSuffix
    }

    private val promptExactMap: Map<String, Localized8> = mapOf(
        "Bu ifadənin düzgün tərcüməsini seçin:" to l8(
            "Bu ifadənin düzgün tərcüməsini seçin:",
            "Choose the correct translation of this phrase:",
            "Выберите правильный перевод этой фразы:",
            "Wähle die richtige Übersetzung dieses Ausdrucks:",
            "Bu ifadenin doğru çevirisini seçin:",
            "Choisissez la bonne traduction de cette phrase :",
            "Elige la traducción correcta de esta frase:",
            "Scegli la traduzione corretta di questa frase:"
        ),
        "Səsləndirməni dinləyin və düzgün mənanı seçin:" to l8(
            "Səsləndirməni dinləyin və düzgün mənanı seçin:",
            "Listen and choose the correct meaning:",
            "Прослушайте и выберите правильное значение:",
            "Höre zu und wähle die richtige Bedeutung:",
            "Dinleyin ve doğru anlamı seçin:",
            "Écoutez et choisissez le bon sens :",
            "Escucha y elige el significado correcto:",
            "Ascolta e scegli il significato corretto:"
        ),
        "Sözləri düzgün ardıcıllıqla düzün:" to l8(
            "Sözləri düzgün ardıcıllıqla düzün:",
            "Arrange the words in the correct order:",
            "Расставьте слова в правильном порядке:",
            "Ordne die Wörter in der richtigen Reihenfolge:",
            "Kelimeleri doğru sıraya dizin:",
            "Mettez les mots dans le bon ordre :",
            "Ordena las palabras correctamente:",
            "Metti le parole nell'ordine corretto:"
        ),
        "Sözləri düzgün sıraya düzün:" to l8(
            "Sözləri düzgün sıraya düzün:",
            "Put the words in the right order:",
            "Расставьте слова в правильном порядке:",
            "Bringe die Wörter in die richtige Reihenfolge:",
            "Kelimeleri doğru sıraya koyun:",
            "Rangez les mots dans le bon ordre :",
            "Pon las palabras en el orden correcto:",
            "Disponi le parole nell'ordine giusto:"
        ),
        "Bu sözün düzgün tərcüməsini tapın:" to l8(
            "Bu sözün düzgün tərcüməsini tapın:",
            "Find the correct translation of this word:",
            "Найдите правильный перевод этого слова:",
            "Finde die richtige Übersetzung dieses Wortes:",
            "Bu kelimenin doğru çevirisini bulun:",
            "Trouvez la bonne traduction de ce mot :",
            "Encuentra la traducción correcta de esta palabra:",
            "Trova la traduzione corretta di questa parola:"
        ),
        "Sözləri düzgün Azərbaycan qarşılıqları ilə cütləşdirin:" to l8(
            "Sözləri düzgün Azərbaycan qarşılıqları ilə cütləşdirin:",
            "Match each word with its correct meaning:",
            "Сопоставьте слова с их переводом:",
            "Ordne die Wörter ihrer Bedeutung zu:",
            "Kelimeleri doğru karşılıklarıyla eşleştirin:",
            "Associez chaque mot à sa traduction :",
            "Empareja cada palabra con su significado:",
            "Abbina ogni parola al suo significato:"
        ),
        "Sözləri tərcümələri ilə uyğunlaşdırın:" to l8(
            "Sözləri tərcümələri ilə uyğunlaşdırın:",
            "Match words with their translations:",
            "Сопоставьте слова с переводами:",
            "Ordne die Wörter den Übersetzungen zu:",
            "Kelimeleri çevirileriyle eşleştirin:",
            "Associez les mots à leurs traductions :",
            "Relaciona las palabras con sus traducciones:",
            "Collega le parole alle loro traduzioni:"
        ),
        "Sözləri kontekstə uyğun cütləşdirin:" to l8(
            "Sözləri kontekstə uyğun cütləşdirin:",
            "Match the words according to context:",
            "Сопоставьте слова по контексту:",
            "Ordne die Wörter passend zum Kontext zu:",
            "Kelimeleri bağlama göre eşleştirin:",
            "Associez les mots selon le contexte :",
            "Empareja las palabras según el contexto:",
            "Abbina le parole in base al contesto:"
        ),
        "Bölmənin əlavə sözlərini cütləşdirin:" to l8(
            "Bölmənin əlavə sözlərini cütləşdirin:",
            "Match the bonus vocabulary from this unit:",
            "Сопоставьте дополнительные слова раздела:",
            "Ordne den Zusatzwortschatz dieses Kapitels zu:",
            "Bölümün ek kelimelerini eşleştirin:",
            "Associez le vocabulaire complémentaire de l'unité :",
            "Empareja el vocabulario extra de la unidad:",
            "Abbina il vocabolario aggiuntivo dell'unità:"
        ),
        "Boşluğu düzgün sözlə doldurun:" to l8(
            "Boşluğu düzgün sözlə doldurun:",
            "Fill in the blank with the right word:",
            "Заполните пропуск подходящим словом:",
            "Setze das richtige Wort in die Lücke ein:",
            "Boşluğu doğru kelimeyle doldurun:",
            "Complétez le blanc avec le bon mot :",
            "Rellena el hueco con la palabra correcta:",
            "Riempi lo spazio con la parola corretta:"
        ),
        "Boşluğu tamamlayın:" to l8(
            "Boşluğu tamamlayın:",
            "Complete the blank:",
            "Заполните пропуск:",
            "Ergänze die Lücke:",
            "Boşluğu tamamlayın:",
            "Complétez le blanc :",
            "Completa el espacio:",
            "Completa lo spazio:"
        ),
        "Kontekstdə boşluğu doldurun:" to l8(
            "Kontekstdə boşluğu doldurun:",
            "Fill in the blank in context:",
            "Заполните пропуск по контексту:",
            "Ergänze die Lücke im Kontext:",
            "Bağlamda boşluğu doldurun:",
            "Complétez en contexte :",
            "Completa el espacio en contexto:",
            "Completa lo spazio nel contesto:"
        ),
        "Qrammatik qaydaya uyğun cümləni qurun:" to l8(
            "Qrammatik qaydaya uyğun cümləni qurun:",
            "Build the sentence using the grammar rule:",
            "Составьте предложение по правилу грамматики:",
            "Bilde den Satz nach der Grammatikregel:",
            "Dilbilgisi kuralına göre cümleyi kurun:",
            "Construisez la phrase selon la règle grammaticale :",
            "Construye la frase según la regla gramatical:",
            "Costruisci la frase secondo la regola grammaticale:"
        ),
        "Qrammatik cümləni qurun:" to l8(
            "Qrammatik cümləni qurun:",
            "Build the grammatical sentence:",
            "Соберите грамматически правильное предложение:",
            "Bilde den grammatikalisch richtigen Satz:",
            "Dilbilgisine uygun cümleyi kurun:",
            "Construisez la phrase grammaticale :",
            "Construye la oración gramatical:",
            "Costruisci la frase grammaticale:"
        ),
        "Cümləni tamamlayın:" to l8(
            "Cümləni tamamlayın:",
            "Complete the sentence:",
            "Закончите предложение:",
            "Vervollständige den Satz:",
            "Cümleyi tamamlayın:",
            "Complétez la phrase :",
            "Completa la oración:",
            "Completa la frase:"
        ),
        "Cümləni düzgün yığın:" to l8(
            "Cümləni düzgün yığın:",
            "Assemble the sentence correctly:",
            "Соберите предложение правильно:",
            "Setze den Satz richtig zusammen:",
            "Cümleyi doğru birleştirin:",
            "Assemblez la phrase correctement :",
            "Arma la oración correctamente:",
            "Componi la frase correttamente:"
        ),
        "Aşağıdakı cümlənin düzgün formasını seçin:" to l8(
            "Aşağıdakı cümlənin düzgün formasını seçin:",
            "Choose the correct form of the sentence below:",
            "Выберите правильную форму предложения:",
            "Wähle die richtige Form des Satzes:",
            "Aşağıdaki cümlenin doğru biçimini seçin:",
            "Choisissez la forme correcte de la phrase :",
            "Elige la forma correcta de la oración:",
            "Scegli la forma corretta della frase:"
        ),
        "Düzgün cümləni seçin:" to l8(
            "Düzgün cümləni seçin:",
            "Choose the correct sentence:",
            "Выберите правильное предложение:",
            "Wähle den richtigen Satz:",
            "Doğru cümleyi seçin:",
            "Choisissez la bonne phrase :",
            "Elige la oración correcta:",
            "Scegli la frase corretta:"
        ),
        "Uyğun sözü seçin:" to l8(
            "Uyğun sözü seçin:",
            "Choose the matching word:",
            "Выберите подходящее слово:",
            "Wähle das passende Wort:",
            "Uygun kelimeyi seçin:",
            "Choisissez le mot approprié :",
            "Elige la palabra adecuada:",
            "Scegli la parola adatta:"
        ),
        "Bu tərcümə cümlənin real mənasına uyğundurmu?" to l8(
            "Bu tərcümə cümlənin real mənasına uyğundurmu?",
            "Does this translation match the real meaning?",
            "Соответствует ли этот перевод реальному смыслу?",
            "Entspricht diese Übersetzung der echten Bedeutung?",
            "Bu çeviri cümlenin gerçek anlamına uyuyor mu?",
            "Cette traduction correspond-elle au sens réel ?",
            "¿Esta traducción coincide con el sentido real?",
            "Questa traduzione corrisponde al vero significato?"
        ),
        "Təsdiq doğrudurmu?" to l8(
            "Təsdiq doğrudurmu?",
            "Is this statement true?",
            "Верно ли это утверждение?",
            "Ist diese Aussage richtig?",
            "Bu ifade doğru mu?",
            "Cette affirmation est-elle vraie ?",
            "¿Es verdadera esta afirmación?",
            "Questa affermazione è vera?"
        ),
        "İfadəni dinləyin və düzgün tərcüməni seçin:" to l8(
            "İfadəni dinləyin və düzgün tərcüməni seçin:",
            "Listen to the phrase and choose the right meaning:",
            "Прослушайте фразу и выберите правильный перевод:",
            "Höre den Ausdruck und wähle die richtige Übersetzung:",
            "İfadeyi dinleyin ve doğru çeviriyi seçin:",
            "Écoutez la phrase et choisissez la bonne traduction :",
            "Escucha la frase y elige la traducción correcta:",
            "Ascolta la frase e scegli la traduzione corretta:"
        ),
        "Cümləni dinləyin və düzgün tərcüməsini seçin:" to l8(
            "Cümləni dinləyin və düzgün tərcüməsini seçin:",
            "Listen to the sentence and select its meaning:",
            "Прослушайте предложение и выберите его перевод:",
            "Höre den Satz und wähle seine Bedeutung:",
            "Cümleyi dinleyin ve doğru çevirisini seçin:",
            "Écoutez la phrase et sélectionnez sa traduction :",
            "Escucha la oración y elige su significado:",
            "Ascolta la frase e scegli il suo significato:"
        ),
        "Səsi dinləyin və eşitdiyiniz ifadəni yazın:" to l8(
            "Səsi dinləyin və eşitdiyiniz ifadəni yazın:",
            "Listen and type what you hear:",
            "Прослушайте и напишите услышанную фразу:",
            "Höre zu und schreibe, was du hörst:",
            "Dinleyin ve duyduğunuz ifadeyi yazın:",
            "Écoutez et écrivez ce que vous entendez :",
            "Escucha y escribe lo que oyes:",
            "Ascolta e scrivi ciò che senti:"
        ),
        "Bu sözü dinləyin və düzgün mənanı seçin:" to l8(
            "Bu sözü dinləyin və düzgün mənanı seçin:",
            "Listen to this word and pick the right meaning:",
            "Прослушайте слово и выберите правильное значение:",
            "Höre dieses Wort und wähle die Bedeutung:",
            "Bu kelimeyi dinleyin ve doğru anlamı seçin:",
            "Écoutez ce mot et choisissez le bon sens :",
            "Escucha esta palabra y elige el significado:",
            "Ascolta questa parola e scegli il significato:"
        ),
        "Eşitdiyiniz sözün mənasını seçin:" to l8(
            "Eşitdiyiniz sözün mənasını seçin:",
            "Select the meaning of the word you heard:",
            "Выберите значение услышанного слова:",
            "Wähle die Bedeutung des gehörten Wortes:",
            "Duyduğunuz kelimenin anlamını seçin:",
            "Sélectionnez le sens du mot entendu :",
            "Elige el significado de la palabra que oíste:",
            "Scegli il significato della parola sentita:"
        ),
        "Dinləyin və doğru qarşılığı tapın:" to l8(
            "Dinləyin və doğru qarşılığı tapın:",
            "Listen and find the right match:",
            "Прослушайте и найдите правильный вариант:",
            "Höre zu und finde die richtige Entsprechung:",
            "Dinleyin ve doğru karşılığı bulun:",
            "Écoutez et trouvez la bonne correspondance :",
            "Escucha y encuentra la equivalencia correcta:",
            "Ascolta e trova la corrispondenza giusta:"
        ),
        "Dinləyin və uyğun tərcüməni seçin:" to l8(
            "Dinləyin və uyğun tərcüməni seçin:",
            "Listen and select the matching translation:",
            "Прослушайте и выберите подходящий перевод:",
            "Höre zu und wähle die passende Übersetzung:",
            "Dinleyin ve uygun çeviriyi seçin:",
            "Écoutez et choisissez la traduction correspondante :",
            "Escucha y selecciona la traducción adecuada:",
            "Ascolta e seleziona la traduzione corrispondente:"
        ),
        "Mətnə əsasən bu ifadənin qarşılığı hansıdır?" to l8(
            "Mətnə əsasən bu ifadənin qarşılığı hansıdır?",
            "According to the text, what does this phrase mean?",
            "Что означает эта фраза по тексту?",
            "Was bedeutet dieser Ausdruck laut Text?",
            "Metne göre bu ifadenin karşılığı nedir?",
            "Selon le texte, que signifie cette expression ?",
            "Según el texto, ¿qué significa esta frase?",
            "Secondo il testo, cosa significa questa frase?"
        ),
        "Mikrofona toxunun və bu ifadəni ucadan tələffüz edin:" to l8(
            "Mikrofona toxunun və bu ifadəni ucadan tələffüz edin:",
            "Tap the mic and say this phrase aloud:",
            "Нажмите на микрофон и произнесите фразу вслух:",
            "Tippe auf das Mikrofon und sprich den Ausdruck laut aus:",
            "Mikrofona dokunun ve bu ifadeyi yüksek sesle söyleyin:",
            "Appuyez sur le micro et prononcez cette phrase :",
            "Toca el micrófono y di esta frase en voz alta:",
            "Tocca il microfono e pronuncia la frase ad alta voce:"
        ),
        "Bu cümləni aydın şəkildə deyin:" to l8(
            "Bu cümləni aydın şəkildə deyin:",
            "Say this sentence clearly:",
            "Произнесите это предложение чётко:",
            "Sprich diesen Satz deutlich aus:",
            "Bu cümleyi net bir şekilde söyleyin:",
            "Prononcez cette phrase clairement :",
            "Di esta oración con claridad:",
            "Pronuncia questa frase chiaramente:"
        ),
        "İfadəni ucadan səsləndirin:" to l8(
            "İfadəni ucadan səsləndirin:",
            "Read the phrase aloud:",
            "Произнесите фразу вслух:",
            "Lies den Ausdruck laut vor:",
            "İfadeyi yüksek sesle okuyun:",
            "Lisez l'expression à voix haute :",
            "Lee la frase en voz alta:",
            "Leggi l'espressione ad alta voce:"
        ),
        "Bu nümunəni təkrarlayın:" to l8(
            "Bu nümunəni təkrarlayın:",
            "Repeat this example:",
            "Повторите этот пример:",
            "Wiederhole dieses Beispiel:",
            "Bu örneği tekrarlayın:",
            "Répétez cet exemple :",
            "Repite este ejemplo:",
            "Ripeti questo esempio:"
        ),
        "Son danışıq tapşırığı — ucadan oxuyun:" to l8(
            "Son danışıq tapşırığı — ucadan oxuyun:",
            "Final speaking task — read aloud:",
            "Последнее устное задание — прочитайте вслух:",
            "Letzte Sprechaufgabe — laut vorlesen:",
            "Son konuşma görevi — yüksek sesle okuyun:",
            "Dernier exercice oral — lisez à voix haute :",
            "Última tarea oral — lee en voz alta:",
            "Ultimo esercizio orale — leggi ad alta voce:"
        ),
        "Yekun şifahi tapşırıq — ifadəni ucadan səsləndirin:" to l8(
            "Yekun şifahi tapşırıq — ifadəni ucadan səsləndirin:",
            "Final speaking check — say the phrase aloud:",
            "Итоговое устное задание — произнесите фразу:",
            "Abschluss-Sprechübung — sprich den Satz laut aus:",
            "Final sözlü görev — ifadeyi yüksek sesle söyleyin:",
            "Contrôle oral final — dites la phrase à voix haute :",
            "Prueba oral final — di la frase en voz alta:",
            "Verifica orale finale — di' la frase ad alta voce:"
        ),
        "Danışıq cümləsini ardıcıllıqla düzün:" to l8(
            "Danışıq cümləsini ardıcıllıqla düzün:",
            "Put the speaking sentence in order:",
            "Расставьте слова в разговорной фразе:",
            "Ordne den Sprechsatz in richtiger Reihenfolge:",
            "Konuşma cümlesini sıraya dizin:",
            "Mettez la phrase parlée dans l'ordre :",
            "Ordena la oración hablada:",
            "Metti in ordine la frase parlata:"
        ),
        "Danışıq cümləsini yığın:" to l8(
            "Danışıq cümləsini yığın:",
            "Build the spoken sentence:",
            "Соберите разговорную фразу:",
            "Setze den gesprochenen Satz zusammen:",
            "Konuşma cümlesini oluşturun:",
            "Construisez la phrase parlée :",
            "Construye la frase hablada:",
            "Costruisci la frase parlata:"
        ),
        "Növbəti cümləni ucadan oxuyun:" to l8(
            "Növbəti cümləni ucadan oxuyun:",
            "Read the next sentence aloud:",
            "Прочитайте следующее предложение вслух:",
            "Lies den nächsten Satz laut vor:",
            "Sıradaki cümleyi yüksek sesle okuyun:",
            "Lisez la phrase suivante à voix haute :",
            "Lee la siguiente oración en voz alta:",
            "Leggi ad alta voce la frase seguente:"
        ),
        "Söhbəti təbii şəkildə davam etdirən cavabı seçin:" to l8(
            "Söhbəti təbii şəkildə davam etdirən cavabı seçin:",
            "Choose the most natural reply:",
            "Выберите наиболее естественный ответ:",
            "Wähle die natürlichste Antwort:",
            "Sohbeti doğal sürdüren yanıtı seçin:",
            "Choisissez la réponse la plus naturelle :",
            "Elige la respuesta más natural:",
            "Scegli la risposta più naturale:"
        ),
        "Söhbəti davam etdirmək üçün uyğun cümləni seçin:" to l8(
            "Söhbəti davam etdirmək üçün uyğun cümləni seçin:",
            "Pick a suitable line to continue the dialogue:",
            "Выберите фразу, чтобы продолжить диалог:",
            "Wähle einen passenden Satz für den Dialog:",
            "Sohbeti sürdürmek için uygun cümleyi seçin:",
            "Choisissez une phrase pour poursuivre le dialogue :",
            "Elige una frase para continuar el diálogo:",
            "Scegli una frase per continuare il dialogo:"
        ),
        "Dialoqu tamamlayın:" to l8(
            "Dialoqu tamamlayın:",
            "Complete the dialogue:",
            "Дополните диалог:",
            "Vervollständige den Dialog:",
            "Diyaloğu tamamlayın:",
            "Complétez le dialogue :",
            "Completa el diálogo:",
            "Completa il dialogo:"
        ),
        "Dialoq cavabını ucadan səsləndirin:" to l8(
            "Dialoq cavabını ucadan səsləndirin:",
            "Say the dialogue reply aloud:",
            "Произнесите реплику вслух:",
            "Sprich die Dialogantwort laut aus:",
            "Diyalog yanıtını yüksek sesle söyleyin:",
            "Prononcez la réplique à voix haute :",
            "Di la respuesta del diálogo en voz alta:",
            "Pronuncia ad alta voce la battuta del dialogo:"
        ),
        "Rol oyununda bu cümləni səsləndirin:" to l8(
            "Rol oyununda bu cümləni səsləndirin:",
            "Say this line in the roleplay:",
            "Произнесите эту реплику в ролевой игре:",
            "Sprich diesen Satz im Rollenspiel:",
            "Rol yapma sırasında bu cümleyi söyleyin:",
            "Dites cette phrase dans le jeu de rôle :",
            "Di esta línea en el juego de roles:",
            "Pronuncia questa frase nel gioco di ruolo:"
        ),
        "Bu ifadənin təbii Azərbaycan qarşılığını seçin:" to l8(
            "Bu ifadənin təbii Azərbaycan qarşılığını seçin:",
            "Choose the most natural meaning of this phrase:",
            "Выберите наиболее естественное значение фразы:",
            "Wähle die natürlichste Bedeutung:",
            "Bu ifadenin en doğal karşılığını seçin:",
            "Choisissez le sens le plus naturel :",
            "Elige el significado más natural:",
            "Scegli il significato più naturale:"
        )
    )

    private val rxWordMeaning1 = Regex("^«([^»]+)»\\s+sözünün\\s+([^\\s]+)\\s+qarşılığı\\s+hansıdır\\??$")
    private val rxWordMeaning2 = Regex("^«([^»]+)»\\s+sözünün\\s+(?:düzgün\\s+mənası\\s+nədir|qarşılığı\\s+hansıdır)\\??$")
    private val rxSentenceTrans = Regex("^«([^»]+)»\\s+cümləsinin\\s+tərcüməsi\\s+hansıdır\\??$")
    private val rxTrueFalseWord = Regex("^«([^»]+)»\\s+sözü(?:nün\\s+tərcüməsi)?\\s+«([^»]+)»\\s+(?:deməkdirmi|kimidirmi)\\??$")
    private val rxWhenUsed = Regex("^«([^»]+)»\\s+ifadəsi\\s+nə\\s+zaman\\s+işlənir\\??$")
    private val rxReadingMatch = Regex("^Mətni\\s+oxuyun\\.\\s*«([^»]+)»\\s+mənasını\\s+verən\\s+cümlə\\s+hansıdır\\??$")
    private val rxReadingIdea = Regex("^Mətnə\\s+əsasən\\s+«([^»]+)»\\s+fikrini\\s+ifadə\\s+edən\\s+cümlə\\s+hansıdır\\??$")
    private val rxWriteInLang = Regex("^Bu\\s+cümləni\\s+.+\\s+dilinə\\s+yazın:?$")
    private val rxListenWriteLang = Regex("^Dinlədiyiniz\\s+.+\\s+cümləsini\\s+yazın:?$")
    private val rxCorrectLangSentence = Regex("^Düzgün\\s+yazılmış\\s+.+\\s+cümləsini\\s+seçin:?$")
    private val rxDialogueBestLang = Regex("^Dialoqda\\s+ən\\s+uyğun\\s+.+\\s+cavabını\\s+seçin:?$")
    private val rxTopicPrefix = Regex("^Mövzu:\\s*(.+?)\\.\\s*Söhbətə\\s+bu\\s+ifadə\\s+ilə\\s+cavab\\s+verin:?$")
    private val rxConverseTopic = Regex("^«([^»]+)»\\s+mövzusunda\\s+real\\s+söhbət\\s+edin.*:?$")

    fun localizeExercisePrompt(rawPrompt: String, ui: UiLanguage): String {
        if (ui == UiLanguage.AZ || rawPrompt.isBlank()) return rawPrompt
        return rawPrompt.split("\n\n").joinToString("\n\n") { part ->
            localizePromptLine(part.trim(), ui)
        }
    }

    private fun localizePromptLine(line: String, ui: UiLanguage): String {
        promptExactMap[line]?.let { return it.get(ui) }

        rxWordMeaning1.matchEntire(line)?.let { m ->
            val w = m.groupValues[1]
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Which option matches «$w»?"
                UiLanguage.RU -> "Какой вариант соответствует слову «$w»?"
                UiLanguage.DE -> "Welche Option passt zu «$w»?"
                UiLanguage.TR -> "«$w» sözcüğünün karşılığı hangisidir?"
                UiLanguage.FR -> "Quelle option correspond à « $w » ?"
                UiLanguage.ES -> "¿Qué opción corresponde a «$w»?"
                UiLanguage.IT -> "Quale opzione corrisponde a «$w»?"
            }
        }
        rxWordMeaning2.matchEntire(line)?.let { m ->
            val w = m.groupValues[1]
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "What does «$w» mean?"
                UiLanguage.RU -> "Что означает «$w»?"
                UiLanguage.DE -> "Was bedeutet «$w»?"
                UiLanguage.TR -> "«$w» ne anlama gelir?"
                UiLanguage.FR -> "Que signifie « $w » ?"
                UiLanguage.ES -> "¿Qué significa «$w»?"
                UiLanguage.IT -> "Cosa significa «$w»?"
            }
        }
        rxSentenceTrans.matchEntire(line)?.let { m ->
            val s = m.groupValues[1]
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Choose the translation of «$s»:"
                UiLanguage.RU -> "Выберите перевод «$s»:"
                UiLanguage.DE -> "Wähle die Übersetzung von «$s»:"
                UiLanguage.TR -> "«$s» cümlesinin çevirisi hangisidir?"
                UiLanguage.FR -> "Choisissez la traduction de « $s » :"
                UiLanguage.ES -> "Elige la traducción de «$s»:"
                UiLanguage.IT -> "Scegli la traduzione di «$s»:"
            }
        }
        rxTrueFalseWord.matchEntire(line)?.let { m ->
            val a = m.groupValues[1]
            val b = m.groupValues[2]
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Does «$a» mean «$b»?"
                UiLanguage.RU -> "Означает ли «$a» — «$b»?"
                UiLanguage.DE -> "Bedeutet «$a» — «$b»?"
                UiLanguage.TR -> "«$a» kelimesi «$b» demek midir?"
                UiLanguage.FR -> "« $a » signifie-t-il « $b » ?"
                UiLanguage.ES -> "¿«$a» significa «$b»?"
                UiLanguage.IT -> "«$a» significa «$b»?"
            }
        }
        rxWhenUsed.matchEntire(line)?.let { m ->
            val p = m.groupValues[1]
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "When is «$p» used?"
                UiLanguage.RU -> "Когда используется «$p»?"
                UiLanguage.DE -> "Wann wird «$p» verwendet?"
                UiLanguage.TR -> "«$p» ifadesi ne zaman kullanılır?"
                UiLanguage.FR -> "Quand utilise-t-on « $p » ?"
                UiLanguage.ES -> "¿Cuándo se usa «$p»?"
                UiLanguage.IT -> "Quando si usa «$p»?"
            }
        }
        rxReadingMatch.matchEntire(line)?.let { m ->
            val p = m.groupValues[1]
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Read the text. Which sentence means «$p»?"
                UiLanguage.RU -> "Прочитайте текст. Какое предложение означает «$p»?"
                UiLanguage.DE -> "Lies den Text. Welcher Satz bedeutet «$p»?"
                UiLanguage.TR -> "Metni okuyun. «$p» anlamına gelen cümle hangisidir?"
                UiLanguage.FR -> "Lisez le texte. Quelle phrase signifie « $p » ?"
                UiLanguage.ES -> "Lee el texto. ¿Qué oración significa «$p»?"
                UiLanguage.IT -> "Leggi il testo. Quale frase significa «$p»?"
            }
        }
        rxReadingIdea.matchEntire(line)?.let { m ->
            val p = m.groupValues[1]
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Based on the text, which sentence expresses «$p»?"
                UiLanguage.RU -> "По тексту, какое предложение выражает мысль «$p»?"
                UiLanguage.DE -> "Welcher Satz drückt laut Text «$p» aus?"
                UiLanguage.TR -> "Metne göre «$p» fikrini ifade eden cümle hangisidir?"
                UiLanguage.FR -> "D'après le texte, quelle phrase exprime « $p » ?"
                UiLanguage.ES -> "Según el texto, ¿qué frase expresa «$p»?"
                UiLanguage.IT -> "Secondo il testo, quale frase esprime «$p»?"
            }
        }
        if (rxWriteInLang.matches(line)) {
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Write this sentence in the target language:"
                UiLanguage.RU -> "Напишите это предложение на изучаемом языке:"
                UiLanguage.DE -> "Schreibe diesen Satz in der Zielsprache:"
                UiLanguage.TR -> "Bu cümleyi hedef dilde yazın:"
                UiLanguage.FR -> "Écrivez cette phrase dans la langue cible :"
                UiLanguage.ES -> "Escribe esta oración en el idioma meta:"
                UiLanguage.IT -> "Scrivi questa frase nella lingua studiata:"
            }
        }
        if (rxListenWriteLang.matches(line)) {
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Type the sentence you heard:"
                UiLanguage.RU -> "Напишите услышанное предложение:"
                UiLanguage.DE -> "Schreibe den gehörten Satz:"
                UiLanguage.TR -> "Duyduğunuz cümleyi yazın:"
                UiLanguage.FR -> "Écrivez la phrase entendue :"
                UiLanguage.ES -> "Escribe la oración que escuchaste:"
                UiLanguage.IT -> "Scrivi la frase che hai ascoltato:"
            }
        }
        if (rxCorrectLangSentence.matches(line)) {
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Choose the correctly written sentence:"
                UiLanguage.RU -> "Выберите правильно написанное предложение:"
                UiLanguage.DE -> "Wähle den korrekt geschriebenen Satz:"
                UiLanguage.TR -> "Doğru yazılmış cümleyi seçin:"
                UiLanguage.FR -> "Choisissez la phrase correctement écrite :"
                UiLanguage.ES -> "Elige la oración bien escrita:"
                UiLanguage.IT -> "Scegli la frase scritta correttamente:"
            }
        }
        if (rxDialogueBestLang.matches(line)) {
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Choose the best reply in the dialogue:"
                UiLanguage.RU -> "Выберите лучший ответ в диалоге:"
                UiLanguage.DE -> "Wähle die beste Antwort im Dialog:"
                UiLanguage.TR -> "Diyalogda en uygun yanıtı seçin:"
                UiLanguage.FR -> "Choisissez la meilleure réponse du dialogue :"
                UiLanguage.ES -> "Elige la mejor respuesta en el diálogo:"
                UiLanguage.IT -> "Scegli la migliore risposta nel dialogo:"
            }
        }
        rxTopicPrefix.matchEntire(line)?.let { m ->
            val locTopic = localizeUnitTitle(m.groupValues[1], ui)
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Topic: $locTopic. Reply using this phrase:"
                UiLanguage.RU -> "Тема: $locTopic. Ответьте этой фразой:"
                UiLanguage.DE -> "Thema: $locTopic. Antworte mit diesem Satz:"
                UiLanguage.TR -> "Konu: $locTopic. Bu ifadeyle yanıt verin:"
                UiLanguage.FR -> "Thème : $locTopic. Répondez avec cette phrase :"
                UiLanguage.ES -> "Tema: $locTopic. Responde con esta frase:"
                UiLanguage.IT -> "Argomento: $locTopic. Rispondi con questa frase:"
            }
        }
        rxConverseTopic.matchEntire(line)?.let { m ->
            val locTopic = localizeUnitTitle(m.groupValues[1], ui)
            return when (ui) {
                UiLanguage.AZ -> line
                UiLanguage.EN -> "Practice a real conversation about «$locTopic»:"
                UiLanguage.RU -> "Попрактикуйте реальный диалог на тему «$locTopic»:"
                UiLanguage.DE -> "Übe ein echtes Gespräch über «$locTopic»:"
                UiLanguage.TR -> "«$locTopic» hakkında gerçek bir sohbet yapın:"
                UiLanguage.FR -> "Pratiquez une vraie conversation sur « $locTopic » :"
                UiLanguage.ES -> "Practica una conversación real sobre «$locTopic»:"
                UiLanguage.IT -> "Pratica una conversazione reale su «$locTopic»:"
            }
        }
        return line
    }

    private val explanationPrefixes: List<Pair<String, Localized8>> = listOf(
        "Dinlədiyiniz ifadə:" to l8(
            "Dinlədiyiniz ifadə:", "You heard:", "Вы услышали:", "Du hast gehört:",
            "Duyduğunuz ifade:", "Vous avez entendu :", "Escuchaste:", "Hai ascoltato:"
        ),
        "Dinlədiyiniz cümlə:" to l8(
            "Dinlədiyiniz cümlə:", "Sentence heard:", "Услышанное предложение:", "Gehörter Satz:",
            "Duyduğunuz cümle:", "Phrase entendue :", "Oración escuchada:", "Frase ascoltata:"
        ),
        "Tam cümlə:" to l8(
            "Tam cümlə:", "Full sentence:", "Полное предложение:", "Vollständiger Satz:",
            "Tam cümle:", "Phrase complète :", "Oración completa:", "Frase completa:"
        ),
        "Düzgün cümlə:" to l8(
            "Düzgün cümlə:", "Correct sentence:", "Правильное предложение:", "Richtiger Satz:",
            "Doğru cümle:", "Phrase correcte :", "Oración correcta:", "Frase corretta:"
        ),
        "Düzgün quruluş:" to l8(
            "Düzgün quruluş:", "Correct structure:", "Правильная структура:", "Richtige Struktur:",
            "Doğru yapı:", "Structure correcte :", "Estructura correcta:", "Struttura corretta:"
        ),
        "Düzgün forma:" to l8(
            "Düzgün forma:", "Correct form:", "Правильная форма:", "Richtige Form:",
            "Doğru biçim:", "Forme correcte :", "Forma correcta:", "Forma corretta:"
        ),
        "Düzgün yazılış:" to l8(
            "Düzgün yazılış:", "Correct spelling:", "Правильное написание:", "Richtige Schreibweise:",
            "Doğru yazım:", "Orthographe correcte :", "Ortografía correcta:", "Grafia corretta:"
        ),
        "Yazılışı:" to l8(
            "Yazılışı:", "Spelling:", "Написание:", "Schreibweise:",
            "Yazılışı:", "Orthographe :", "Escritura:", "Scrittura:"
        ),
        "Təbii cavab:" to l8(
            "Təbii cavab:", "Natural reply:", "Естественный ответ:", "Natürliche Antwort:",
            "Doğal yanıt:", "Réponse naturelle :", "Respuesta natural:", "Risposta naturale:"
        ),
        "Uyğun cavab:" to l8(
            "Uyğun cavab:", "Suitable reply:", "Подходящий ответ:", "Passende Antwort:",
            "Uygun yanıt:", "Réponse adaptée :", "Respuesta adecuada:", "Risposta adatta:"
        ),
        "Nümunə:" to l8(
            "Nümunə:", "Example:", "Пример:", "Beispiel:",
            "Örnek:", "Exemple :", "Ejemplo:", "Esempio:"
        ),
        "Bəli," to l8(
            "Bəli,", "Yes,", "Да,", "Ja,", "Evet,", "Oui,", "Sí,", "Sì,"
        )
    )

    fun localizeExplanation(rawExplanation: String, ui: UiLanguage): String {
        if (ui == UiLanguage.AZ || rawExplanation.isBlank()) return rawExplanation
        var out = rawExplanation
        for ((azPrefix, loc) in explanationPrefixes) {
            if (out.startsWith(azPrefix)) {
                out = loc.get(ui) + out.removePrefix(azPrefix)
            }
            out = out.replace(" $azPrefix", " ${loc.get(ui)}")
        }
        return out
    }

    fun localizeSceneSourceType(type: SceneSourceType, ui: UiLanguage): String = when (type) {
        SceneSourceType.FILM -> l8(
            "Film səhnəsi", "Movie scene", "Сцена из фильма", "Filmszene",
            "Film sahnesi", "Scène de film", "Escena de película", "Scena di film"
        )
        SceneSourceType.SERIES -> l8(
            "Serial səhnəsi", "Series scene", "Сцена из сериала", "Serienszene",
            "Dizi sahnesi", "Scène de série", "Escena de serie", "Scena di serie"
        )
        SceneSourceType.ANIMATION -> l8(
            "Cizgi film səhnəsi", "Animation scene", "Сцена из мультфильма", "Animationsszene",
            "Animasyon sahnesi", "Scène d'animation", "Escena animada", "Scena d'animazione"
        )
        SceneSourceType.REAL_DIALOGUE -> l8(
            "Real dialoq", "Real dialogue", "Реальный диалог", "Echter Dialog",
            "Gerçek diyalog", "Dialogue réel", "Diálogo real", "Dialogo reale"
        )
    }.get(ui)

    fun localizeSceneSpeed(speed: SceneSpeechSpeed, ui: UiLanguage): String = when (speed) {
        SceneSpeechSpeed.SLOW -> l8(
            "Yavaş & aydın", "Slow & clear", "Медленно и чётко", "Langsam & klar",
            "Yavaş ve net", "Lent et clair", "Lento y claro", "Lento e chiaro"
        )
        SceneSpeechSpeed.MEDIUM -> l8(
            "Orta sürət", "Medium speed", "Средний темп", "Mittleres Tempo",
            "Orta hız", "Vitesse moyenne", "Velocidad media", "Velocità media"
        )
        SceneSpeechSpeed.NATIVE -> l8(
            "Təbii sürət", "Native speed", "Естественный темп", "Natürliches Tempo",
            "Doğal hız", "Vitesse naturelle", "Velocidad nativa", "Velocità naturale"
        )
    }.get(ui)
}
