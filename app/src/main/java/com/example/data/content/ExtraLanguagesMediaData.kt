package com.example.data.content

import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage

/**
 * Curated A1–C2 video/audio lessons and listening & dictation drills for
 * Turkish, Spanish, Italian, and Greek so all 7 languages share equal media parity with EN/RU/DE.
 */
internal object ExtraLanguagesMediaData {
    private fun m(az: String, en: String, ru: String, de: String) =
        mapOf(UiLanguage.AZ to az, UiLanguage.EN to en, UiLanguage.RU to ru, UiLanguage.DE to de)

    private fun cue(sec: Int, text: String, az: String, en: String, ru: String, de: String) =
        SubtitleCue(sec, text, az, en, ru, de)

    private fun mcQuiz(
        id: String,
        itemId: String,
        cefr: CefrLevel,
        topic: String,
        pAz: String,
        pEn: String,
        pRu: String,
        pDe: String,
        answer: String,
        audio: String,
        options: List<String>,
        explAz: String,
        explEn: String
    ) = ExerciseItem(
        id = id,
        type = ExerciseType.LISTENING_SELECT,
        itemId = itemId,
        promptMap = m(pAz, pEn, pRu, pDe),
        targetText = answer,
        audioText = audio,
        options = options,
        correctAnswer = answer,
        explanationMap = m(explAz, explEn, explEn, explEn),
        topic = topic,
        cefrLevel = cefr.code
    )

    fun videosForLanguage(lang: LearningLanguage): List<VideoLessonItem> = when (lang) {
        LearningLanguage.TR -> listOf(
            VideoLessonItem("tr_vid_a1_greet", lang, CefrLevel.A1, "Türkçe Selamlaşma ve Telaffuz", "", "Greetings",
                listOf(
                    cue(0, "Merhaba! Benim adım Emre, memnun oldum.", "Salam! Mənim adım Əmrədir, şadam.", "Hello! My name is Emre, nice to meet you.", "Привет! Меня зовут Эмре, приятно познакомиться.", "Hallo! Ich heiße Emre, freut mich."),
                    cue(5, "Bugün hava çok güzel, değil mi?", "Bu gün hava çox gözəldir, elə deyilmi?", "The weather is very nice today, isn't it?", "Сегодня отличная погода, правда?", "Das Wetter ist heute sehr schön, oder?")
                ),
                listOf(PronunciationFocusItem("ğ (yumuşak g)", "/ː/", "'ğ' səsini tələffüz etmək əvəzinə əvvəlki saiti uzadın.", "Lengthen the preceding vowel instead of pronouncing 'ğ'.", "Удлиняйте предыдущую гласную вместо 'ğ'.", "Den vorherigen Vokal dehnen.")),
                listOf(mcQuiz("trvq_1", "tr_vid_a1_greet", CefrLevel.A1, "greetings",
                    "Danışanın adı nədir?", "What is the speaker's name?", "Как зовут говорящего?", "Wie heißt der Sprecher?",
                    "Emre", "Benim adım Emre", listOf("Emre", "Ali", "Kerem", "Deniz"), "'Benim adım Emre' deyilir.", "Audio says 'Benim adım Emre'."))
            ),
            VideoLessonItem("tr_vid_a2_cafe", lang, CefrLevel.A2, "Kafede Sipariş ve Nazik İfadeler", "", "Food & Cafe",
                listOf(
                    cue(0, "Bir fincan Türk kahvesi ve bir bardak su alabilir miyim?", "Bir fincan türk qəhvəsi və bir stəkan su ala bilərəmmi?", "Could I get a cup of Turkish coffee and water?", "Можно чашку турецкого кофе и воды?", "Einen türkischen Kaffee und Wasser, bitte?"),
                    cue(6, "Teşekkür ederim, ellerinize sağlık.", "Təşəkkür edirəm, əllərinizə sağlıq.", "Thank you, well made!", "Спасибо, очень вкусно!", "Danke, sehr lecker!")
                ),
                listOf(PronunciationFocusItem("alabilir miyim?", "/aɫabiˈliɾ mijim/", "Sual hissəciyi 'miyim' ayrı yazılsa da axıcı oxunur.", "Read 'miyim' smoothly linked to the verb.", "Читайте 'miyim' плавно.", "'miyim' flüssig verbinden.")),
                listOf(mcQuiz("trvq_2", "tr_vid_a2_cafe", CefrLevel.A2, "food",
                    "Müştəri nə sifariş edir?", "What does the guest order?", "Что заказывает гость?", "Was bestellt der Gast?",
                    "Türk kahvesi ve su", "Türk kahvesi ve bir bardak su", listOf("Türk kahvesi ve su", "Çay ve pasta", "Ayran", "Limonata"), "Türk qəhvəsi və su istəyir.", "Coffee and water."))
            ),
            VideoLessonItem("tr_vid_b1_work", lang, CefrLevel.B1, "İş Görüşmesinde Kendini Tanıtma", "", "Career & Work",
                listOf(cue(0, "Beş kişilik ekiple projeyi zamanında tamamladık.", "Beş nəfərlik komanda ilə layihəni vaxtında tamamladıq.", "We finished the project on time with a team of five.", "Мы завершили проект вовремя с командой из пяти человек.", "Wir haben das Projekt pünktlich abgeschlossen.")),
                listOf(PronunciationFocusItem("tamamladık", "/tamamɫaˈdɯk/", "Arxa sait ahənginə (-dık) diqqət edin.", "Keep back vowel harmony (-dık).", "Соблюдайте гармонию гласных (-dık).", "Vokalharmonie (-dık) beachten.")),
                listOf(mcQuiz("trvq_3", "tr_vid_b1_work", CefrLevel.B1, "career",
                    "Layihə nə vaxt tamamlanıb?", "When was the project finished?", "Когда завершён проект?", "Wann wurde das Projekt beendet?",
                    "Zamanında", "zamanında tamamladık", listOf("Zamanında", "Bir ay geç", "Yarın", "İptal edildi"), "'zamanında' = vaxtında.", "On time."))
            ),
            VideoLessonItem("tr_vid_b2_tech", lang, CefrLevel.B2, "Dijital Öğrenme ve Alışkanlıklar", "", "Technology",
                listOf(cue(0, "Düzenli tekrar uzun vadede kalıcı öğrenme sağlar.", "Müntəzəm təkrar uzun müddətdə qalıcı öyrənmə təmin edir.", "Regular review ensures lasting learning.", "Регулярное повторение даёт устойчивые знания.", "Regelmäßiges Wiederholen sichert Lernerfolg.")),
                emptyList(),
                listOf(mcQuiz("trvq_4", "tr_vid_b2_tech", CefrLevel.B2, "technology",
                    "Qalıcı öyrənməni nə təmin edir?", "What ensures lasting learning?", "Что обеспечивает прочные знания?", "Was sichert nachhaltiges Lernen?",
                    "Düzenli tekrar", "Düzenli tekrar", listOf("Düzenli tekrar", "Hızlı geçiş", "Sadece izlemek", "Ara vermek"), "'Düzenli tekrar'.", "Regular review."))
            ),
            VideoLessonItem("tr_vid_c1_media", lang, CefrLevel.C1, "Akademik Sunum ve Argümantasyon", "", "Academic Style",
                listOf(cue(0, "Güvenilir kanıtlar tartışmanın kalitesini doğrudan belirler.", "Etibarlı dəlillər müzakirənin keyfiyyətini birbaşa müəyyən edir.", "Reliable evidence directly shapes debate quality.", "Надёжные факты определяют качество дискуссии.", "Verlässliche Belege bestimmen die Debattenqualität.")),
                emptyList(),
                listOf(mcQuiz("trvq_5", "tr_vid_c1_media", CefrLevel.C1, "academic",
                    "Müzakirənin keyfiyyətini nə müəyyən edir?", "What determines debate quality?", "Что определяет качество дискуссии?", "Was bestimmt die Qualität?",
                    "Güvenilir kanıtlar", "Güvenilir kanıtlar", listOf("Güvenilir kanıtlar", "Yüksek ses", "Kısa slogan", "Tahminler"), "Etibarlı dəlillər.", "Reliable evidence."))
            ),
            VideoLessonItem("tr_vid_c2_style", lang, CefrLevel.C2, "Türkçede Üslup ve İnce Nüans", "", "Rhetoric",
                listOf(cue(0, "Üslup ustalığı, en az sözcükle en derin anlamı aktarabilmektir.", "Üslub ustalığı ən az sözlə ən dərin mənanı ötürə bilməkdir.", "Mastery of style means expressing deep meaning with few words.", "Мастерство стиля — выразить глубокий смысл минимумом слов.", "Stilistik bedeutet Tiefe mit wenigen Worten.")),
                emptyList(),
                listOf(mcQuiz("trvq_6", "tr_vid_c2_style", CefrLevel.C2, "rhetoric",
                    "Üslub ustalığı nədir?", "What is mastery of style?", "Что такое мастерство стиля?", "Was ist Stilistik?",
                    "Az sözle derin anlam", "en az sözcükle en derin anlamı", listOf("Az sözle derin anlam", "Uzun tekrarlar", "Karmaşık cümleler", "Hızlı konuşma"), "Az sözlə dərin məna.", "Deep meaning with few words."))
            )
        )

        LearningLanguage.ES -> listOf(
            VideoLessonItem("es_vid_a1_greet", lang, CefrLevel.A1, "Saludos y Pronunciación en Español", "", "Greetings",
                listOf(
                    cue(0, "¡Hola! ¿Cómo estás? Me llamo Lucía.", "Salam! Necəsən? Mənim adım Lusiyadır.", "Hello! How are you? My name is Lucía.", "Привет! Как дела? Меня зовут Лусия.", "Hallo! Wie geht's? Ich heiße Lucía."),
                    cue(5, "Mucho gusto, soy de Madrid.", "Tanış olmağıma şadam, Madriddənəm.", "Nice to meet you, I am from Madrid.", "Приятно познакомиться, я из Мадрида.", "Freut mich, ich komme aus Madrid.")
                ),
                listOf(PronunciationFocusItem("llamo", "/ˈʝamo/", "'ll' hərfləri bir çox ölkədə /ʝ/ və ya /ʎ/ kimi oxunur.", "Pronounce 'll' softly as /ʝ/ or /ʎ/.", "Читается мягко как /ʝ/ или /ʎ/.", "'ll' weich als /ʝ/ aussprechen.")),
                listOf(mcQuiz("esvq_1", "es_vid_a1_greet", CefrLevel.A1, "greetings",
                    "Lusiya haradandır?", "Where is Lucía from?", "Откуда Лусия?", "Woher kommt Lucía?",
                    "Madrid", "soy de Madrid", listOf("Madrid", "Sevilla", "Lima", "Roma"), "'soy de Madrid'.", "From Madrid."))
            ),
            VideoLessonItem("es_vid_a2_cafe", lang, CefrLevel.A2, "En la Cafetería Española", "", "Food & Cafe",
                listOf(cue(0, "Quisiera un café con leche y una tostada con tomate.", "Südlü qəhvə və pomidorlu tost istərdim.", "I would like a coffee with milk and tomato toast.", "Я бы хотел кофе с молоком и тост с томатами.", "Ich hätte gern Milchkaffee und Toast.")),
                emptyList(),
                listOf(mcQuiz("esvq_2", "es_vid_a2_cafe", CefrLevel.A2, "food",
                    "Müştəri nə sifariş edir?", "What is ordered?", "Что заказали?", "Was wird bestellt?",
                    "Café con leche y tostada", "un café con leche y una tostada", listOf("Café con leche y tostada", "Té verde", "Helado", "Sopa"), "Südlü qəhvə və tost.", "Coffee and toast."))
            ),
            VideoLessonItem("es_vid_b1_work", lang, CefrLevel.B1, "Entrevista de Trabajo en Español", "", "Career & Work",
                listOf(cue(0, "Trabajé en un proyecto internacional durante dos años.", "İki il beynəlxalq layihədə çalışdım.", "I worked on an international project for two years.", "Я два года работал в международном проекте.", "Ich arbeitete zwei Jahre in einem Projekt.")),
                emptyList(),
                listOf(mcQuiz("esvq_3", "es_vid_b1_work", CefrLevel.B1, "career",
                    "Layihə neçə il davam edib?", "How long was the project?", "Сколько длился проект?", "Wie lange dauerte es?",
                    "Dos años", "durante dos años", listOf("Dos años", "Cinco años", "Un mes", "Seis meses"), "'dos años' = 2 il.", "Two years."))
            ),
            VideoLessonItem("es_vid_b2_tech", lang, CefrLevel.B2, "Tecnología y Práctica Diaria", "", "Technology",
                listOf(cue(0, "Aunque la tecnología ayuda, la constancia diaria es indispensable.", "Texnologiya kömək etsə də, gündəlik davamlılıq əvəzolunmazdır.", "Although tech helps, daily consistency is indispensable.", "Хотя технологии помогают, регулярность незаменима.", "Obwohl Technik hilft, zählt Beständigkeit.")),
                emptyList(),
                listOf(mcQuiz("esvq_4", "es_vid_b2_tech", CefrLevel.B2, "technology",
                    "Əvəzolunmaz olan nədir?", "What is indispensable?", "Что незаменимо?", "Was ist unverzichtbar?",
                    "La constancia diaria", "constancia diaria", listOf("La constancia diaria", "Dormir más", "Comprar apps", "Leer una vez"), "Gündəlik davamlılıq.", "Daily consistency."))
            ),
            VideoLessonItem("es_vid_c1_media", lang, CefrLevel.C1, "Argumentación Formal", "", "Academic Style",
                listOf(cue(0, "La solidez de un argumento depende de los datos verificables.", "Arqumentin gücü yoxlanıla bilən faktlardan asılıdır.", "An argument's strength depends on verifiable data.", "Сила аргумента зависит от проверяемых данных.", "Stärke hängt von überprüfbaren Daten ab.")),
                emptyList(),
                listOf(mcQuiz("esvq_5", "es_vid_c1_media", CefrLevel.C1, "academic",
                    "Arqumentin gücü nədən asılıdır?", "What does it depend on?", "От чего зависит?", "Wovon hängt es ab?",
                    "Datos verificables", "datos verificables", listOf("Datos verificables", "Rumores", "Volumen", "Prisa"), "Yoxlanıla bilən faktlardan.", "Verifiable data."))
            ),
            VideoLessonItem("es_vid_c2_style", lang, CefrLevel.C2, "Matices Estilísticos en Español", "", "Rhetoric",
                listOf(cue(0, "Dominar los matices permite expresar ideas complejas con elegancia.", "Nüanslara bələdlik mürəkkəb fikirləri zərif ifadə etməyə imkan verir.", "Mastering nuance lets you express complex ideas elegantly.", "Владение нюансами позволяет изящно выражать мысли.", "Nuancen ermöglichen eleganten Ausdruck.")),
                emptyList(),
                listOf(mcQuiz("esvq_6", "es_vid_c2_style", CefrLevel.C2, "rhetoric",
                    "Nüanslara bələdlik nəyə imkan verir?", "What does nuance enable?", "Что дают нюансы?", "Was ermöglichen Nuancen?",
                    "Expresar ideas con elegancia", "ideas complejas con elegancia", listOf("Expresar ideas con elegancia", "Hablar rápido", "Evitar libros", "Usar jerga"), "Fikirləri zərif ifadə etmək.", "Elegant expression."))
            )
        )

        LearningLanguage.IT -> listOf(
            VideoLessonItem("it_vid_a1_greet", lang, CefrLevel.A1, "Saluti e Pronuncia Italiana", "", "Greetings",
                listOf(
                    cue(0, "Ciao! Buongiorno, mi chiamo Giulia.", "Salam! Sabahınız xeyir, mənim adım Culiyadır.", "Hi! Good morning, my name is Giulia.", "Привет! Доброе утро, меня зовут Джулия.", "Hallo! Guten Morgen, ich heiße Giulia."),
                    cue(5, "Piacere di conoscerti!", "Tanış olmağıma şadam!", "Nice to meet you!", "Приятно познакомиться!", "Schön dich kennenzulernen!")
                ),
                listOf(PronunciationFocusItem("chiamo", "/ˈkjaːmo/", "'ch' həmişə sərt /k/ kimi oxunur.", "Pronounce 'ch' as hard /k/.", "'ch' всегда читается как /k/.", "'ch' hart wie /k/.")),
                listOf(mcQuiz("itvq_1", "it_vid_a1_greet", CefrLevel.A1, "greetings",
                    "Danışanın adı nədir?", "What is her name?", "Как её зовут?", "Wie heißt sie?",
                    "Giulia", "mi chiamo Giulia", listOf("Giulia", "Elena", "Sofia", "Chiara"), "'mi chiamo Giulia'.", "Her name is Giulia."))
            ),
            VideoLessonItem("it_vid_a2_cafe", lang, CefrLevel.A2, "Al Bar: Caffè e Cornetto", "", "Food & Cafe",
                listOf(cue(0, "Vorrei un cappuccino caldo e un cornetto alla crema.", "İsti kapuçino və kremli kruasan istərdim.", "I would like a hot cappuccino and cream croissant.", "Капучино и круассан с кремом, пожалуйста.", "Einen Cappuccino und ein Hörnchen, bitte.")),
                emptyList(),
                listOf(mcQuiz("itvq_2", "it_vid_a2_cafe", CefrLevel.A2, "food",
                    "Müştəri nə sifariş edir?", "What does the customer order?", "Что заказывают?", "Was wird bestellt?",
                    "Cappuccino e cornetto", "un cappuccino caldo e un cornetto", listOf("Cappuccino e cornetto", "Acqua e pane", "Tè freddo", "Pizza"), "Kapuçino və kruasan.", "Cappuccino and croissant."))
            ),
            VideoLessonItem("it_vid_b1_work", lang, CefrLevel.B1, "Lavoro e Collaborazione", "", "Career & Work",
                listOf(cue(0, "Abbiamo consegnato il nuovo progetto prima della scadenza.", "Yeni layihəni son tarixdən əvvəl təhvil verdik.", "We delivered the new project ahead of deadline.", "Мы сдали проект раньше срока.", "Wir lieferten vor der Frist.")),
                emptyList(),
                listOf(mcQuiz("itvq_3", "it_vid_b1_work", CefrLevel.B1, "career",
                    "Layihə nə vaxt təhvil verilib?", "When was it delivered?", "Когда сдали проект?", "Wann geliefert?",
                    "Prima della scadenza", "prima della scadenza", listOf("Prima della scadenza", "Un anno dopo", "Mai", "Ieri sera"), "Son tarixdən əvvəl.", "Ahead of deadline."))
            ),
            VideoLessonItem("it_vid_b2_tech", lang, CefrLevel.B2, "Tecnologia e Metodo di Studio", "", "Technology",
                listOf(cue(0, "La costanza quotidiana è più efficace dello studio occasionale.", "Gündəlik davamlılıq təsadüfi dərsdən daha təsirlidir.", "Daily consistency beats occasional study.", "Регулярность эффективнее случайной учёбы.", "Tägliches Üben wirkt besser.")),
                emptyList(),
                listOf(mcQuiz("itvq_4", "it_vid_b2_tech", CefrLevel.B2, "technology",
                    "Nə daha təsirlidir?", "What is more effective?", "Что эффективнее?", "Was wirkt besser?",
                    "La costanza quotidiana", "costanza quotidiana", listOf("La costanza quotidiana", "Studio casuale", "Solo ascolto", "Pausa lunga"), "Gündəlik davamlılıq.", "Daily consistency."))
            ),
            VideoLessonItem("it_vid_c1_media", lang, CefrLevel.C1, "Retorica e Chiarezza", "", "Academic Style",
                listOf(cue(0, "La forza di un discorso deriva dalla chiarezza degli esempi.", "Çıxışın gücü nümunələrin aydınlığından qaynaqlanır.", "A speech's strength comes from clear examples.", "Сила речи — в ясности примеров.", "Stärke entsteht durch klare Beispiele.")),
                emptyList(),
                listOf(mcQuiz("itvq_5", "it_vid_c1_media", CefrLevel.C1, "academic",
                    "Çıxışın gücü nədəndir?", "Where does strength come from?", "В чём сила речи?", "Woraus entsteht Stärke?",
                    "Chiarezza degli esempi", "chiarezza degli esempi", listOf("Chiarezza degli esempi", "Tono alto", "Parole rare", "Velocità"), "Nümunələrin aydınlığından.", "Clear examples."))
            ),
            VideoLessonItem("it_vid_c2_style", lang, CefrLevel.C2, "Stile e Sfumature Culturali", "", "Rhetoric",
                listOf(cue(0, "L'eleganza espressiva unisce precisione lessicale e sensibilità culturale.", "İfadə zərifliyi leksik dəqiqliklə mədəni həssaslığı birləşdirir.", "Expressive elegance joins lexical precision and cultural sensitivity.", "Элегантность сочетает точность и культурный такт.", "Eleganz verbindet Präzision und Takt.")),
                emptyList(),
                listOf(mcQuiz("itvq_6", "it_vid_c2_style", CefrLevel.C2, "rhetoric",
                    "İfadə zərifliyi nəyi birləşdirir?", "What does it unite?", "Что соединяет?", "Was verbindet es?",
                    "Precisione e sensibilità", "precisione lessicale e sensibilità", listOf("Precisione e sensibilità", "Urla e fretta", "Silenzio", "Slang"), "Leksik dəqiqlik və mədəni həssaslıq.", "Precision and sensitivity."))
            )
        )

        LearningLanguage.EL -> listOf(
            VideoLessonItem("el_vid_a1_greet", lang, CefrLevel.A1, "Ελληνικοί Χαιρετισμοί & Προφορά", "", "Greetings",
                listOf(
                    cue(0, "Καλημέρα! Με λένε Ελένη, χαίρω πολύ.", "Sabahınız xeyir! Mənim adım Elenidir, şadam.", "Good morning! My name is Eleni, nice to meet you.", "Доброе утро! Меня зовут Элени.", "Guten Morgen! Ich heiße Eleni."),
                    cue(5, "Πώς είσαι σήμερα;", "Bu gün necəsən?", "How are you today?", "Как ты сегодня?", "Wie geht es dir heute?")
                ),
                listOf(PronunciationFocusItem("ευ / αυ", "/ef/ • /ev/", "Kar samitdən əvvəl /ef, af/, cingilli və saitdən əvvəl /ev, av/ oxunur.", "Pronounce as /ef/ before voiceless, /ev/ before voiced sounds.", "Перед глухими /ef/, перед звонкими /ev/.", "Vor stimmlos /ef/, sonst /ev/.")),
                listOf(mcQuiz("elvq_1", "el_vid_a1_greet", CefrLevel.A1, "greetings",
                    "Danışanın adı nədir?", "What is her name?", "Как её зовут?", "Wie heißt sie?",
                    "Ελένη", "Με λένε Ελένη", listOf("Ελένη", "Μαρία", "Σοφία", "Άννα"), "'Με λένε Ελένη'.", "Her name is Eleni."))
            ),
            VideoLessonItem("el_vid_a2_cafe", lang, CefrLevel.A2, "Παραγγελία στο Καφενείο", "", "Food & Cafe",
                listOf(cue(0, "Θα ήθελα έναν καφέ και ένα ποτήρι νερό, παρακαλώ.", "Bir qəhvə və bir stəkan su istərdim, zəhmət olmasa.", "I would like a coffee and a glass of water.", "Кофе и стакан воды, пожалуйста.", "Einen Kaffee und Wasser, bitte.")),
                emptyList(),
                listOf(mcQuiz("elvq_2", "el_vid_a2_cafe", CefrLevel.A2, "food",
                    "Müştəri nə sifariş edir?", "What is ordered?", "Что заказали?", "Was bestellt der Gast?",
                    "Καφέ και νερό", "καφέ και ένα ποτήρι νερό", listOf("Καφέ και νερό", "Τσάι", "Σούπα", "Χυμό"), "Qəhvə və su.", "Coffee and water."))
            ),
            VideoLessonItem("el_vid_b1_work", lang, CefrLevel.B1, "Συνέντευξη Εργασίας", "", "Career & Work",
                listOf(cue(0, "Η ομάδα μας ολοκλήρωσε το έργο μία εβδομάδα νωρίτερα.", "Komandamız layihəni bir həftə tez tamamladı.", "Our team finished the project a week early.", "Наша команда завершила проект на неделю раньше.", "Das Team war eine Woche früher fertig.")),
                emptyList(),
                listOf(mcQuiz("elvq_3", "el_vid_b1_work", CefrLevel.B1, "career",
                    "Layihə nə vaxt tamamlanıb?", "When was it finished?", "Когда завершён?", "Wann fertig?",
                    "Μία εβδομάδα νωρίτερα", "μία εβδομάδα νωρίτερα", listOf("Μία εβδομάδα νωρίτερα", "Ένα μήνα αργότερα", "Χθες", "Αύριο"), "Bir həftə tez.", "A week early."))
            ),
            VideoLessonItem("el_vid_b2_tech", lang, CefrLevel.B2, "Τεχνολογία & Μάθηση", "", "Technology",
                listOf(cue(0, "Η καθημερινή εξάσκηση χτίζει αυτοπεποίθηση στην ομιλία.", "Gündəlik məşq danışıqda özünəinam yaradır.", "Daily practice builds confidence in speaking.", "Ежедневная практика даёт уверенность в речи.", "Tägliches Üben stärkt das Selbstvertrauen.")),
                emptyList(),
                listOf(mcQuiz("elvq_4", "el_vid_b2_tech", CefrLevel.B2, "technology",
                    "Gündəlik məşq nə yaradır?", "What does daily practice build?", "Что даёт практика?", "Was stärkt tägliches Üben?",
                    "Αυτοπεποίθηση", "χτίζει αυτοπεποίθηση", listOf("Αυτοπεποίθηση", "Κόπωση", "Λάθη", "Σιωπή"), "Özünəinam.", "Confidence."))
            ),
            VideoLessonItem("el_vid_c1_media", lang, CefrLevel.C1, "Ρητορική και Επιχειρήματα", "", "Academic Style",
                listOf(cue(0, "Η σαφήνεια των επιχειρημάτων ενισχύει την αξιοπιστία του ομιλητή.", "Arqumentlərin aydınlığı natiqin etibarlılığını gücləndirir.", "Clear arguments reinforce a speaker's credibility.", "Ясность аргументов усиливает доверие.", "Klare Argumente stärken die Glaubwürdigkeit.")),
                emptyList(),
                listOf(mcQuiz("elvq_5", "el_vid_c1_media", CefrLevel.C1, "academic",
                    "Natiqin etibarlılığını nə gücləndirir?", "What boosts credibility?", "Что усиливает доверие?", "Was stärkt Glaubwürdigkeit?",
                    "Σαφήνεια επιχειρημάτων", "σαφήνεια των επιχειρημάτων", listOf("Σαφήνεια επιχειρημάτων", "Φωνές", "Βιασύνη", "Ασάφεια"), "Arqumentlərin aydınlığı.", "Clear arguments."))
            ),
            VideoLessonItem("el_vid_c2_style", lang, CefrLevel.C2, "Ύφος και Πολιτισμικές Αποχρώσεις", "", "Rhetoric",
                listOf(cue(0, "Η γλωσσική ωριμότητα φαίνεται στην ακρίβεια και στη σεμνότητα του λόγου.", "Dil yetkinliyi nitqin dəqiqliyi və təmkinliyində görünür.", "Linguistic maturity shines through precision and restraint.", "Зрелость речи проявляется в точности и сдержанности.", "Sprachreife zeigt sich in Präzision.")),
                emptyList(),
                listOf(mcQuiz("elvq_6", "el_vid_c2_style", CefrLevel.C2, "rhetoric",
                    "Dil yetkinliyi nədə görünür?", "Where does maturity show?", "В чём проявляется зрелость?", "Woran zeigt sich Reife?",
                    "Ακρίβεια και σεμνότητα", "ακρίβεια και στη σεμνότητα", listOf("Ακρίβεια και σεμνότητα", "Μακρολογία", "Φασαρία", "Πρόχειρος λόγος"), "Dəqiqlik və təmkinlilik.", "Precision and restraint."))
            )
        )

        else -> emptyList()
    }

    fun listeningForLanguage(lang: LearningLanguage): List<ListeningLessonItem> = when (lang) {
        LearningLanguage.TR -> listOf(
            ListeningLessonItem("tr_l_a1_1", lang, CefrLevel.A1, "Sabah Kahvaltısı",
                "Günaydın! Bugün kahvaltıda çay, peynir ve taze ekmek var.", "çay, peynir ve taze ekmek",
                mcQuiz("trl_a1_1", "tr_l_a1_1", CefrLevel.A1, "food", "Səhər yeməyində nə var?", "What is for breakfast?", "Что на завтрак?", "Was gibt es zum Frühstück?", "Çay, peynir, ekmek", "çay, peynir ve taze ekmek", listOf("Çay, peynir, ekmek", "Çorba", "Pilav", "Pasta"), "Çay, pendir və təzə çörək.", "Tea, cheese, bread.")),
            ListeningLessonItem("tr_l_a2_1", lang, CefrLevel.A2, "Hava Durumu",
                "Yarın İstanbul'da hava güneşli ve ılık olacak.", "hava güneşli ve ılık",
                mcQuiz("trl_a2_1", "tr_l_a2_1", CefrLevel.A2, "weather", "Sabah hava necə olacaq?", "How will the weather be?", "Какая будет погода?", "Wie wird das Wetter?", "Güneşli ve ılık", "güneşli ve ılık", listOf("Güneşli ve ılık", "Karlı", "Fırtınalı", "Yağmurlu"), "Günəşli və mülayim.", "Sunny and mild.")),
            ListeningLessonItem("tr_l_b1_1", lang, CefrLevel.B1, "Hafta Sonu Planı",
                "Cumartesi günü arkadaşlarla sahilde yürüyüş yapmayı planlıyoruz.", "sahilde yürüyüş yapmayı planlıyoruz",
                mcQuiz("trl_b1_1", "tr_l_b1_1", CefrLevel.B1, "hobbies", "Şənbə planı nədir?", "What is the plan?", "Какой план?", "Was ist geplant?", "Sahilde yürüyüş", "sahilde yürüyüş", listOf("Sahilde yürüyüş", "Alışveriş", "Sınav", "Temizlik"), "Sahildə gəzinti.", "Walk by the coast.")),
            ListeningLessonItem("tr_l_b2_1", lang, CefrLevel.B2, "Uzaktan Çalışma",
                "Esnek çalışma saatleri çalışanların motivasyonunu belirgin biçimde artırdı.", "motivasyonunu belirgin biçimde artırdı",
                mcQuiz("trl_b2_1", "tr_l_b2_1", CefrLevel.B2, "work", "Çevik saatlar nəyi artırıb?", "What did flexible hours increase?", "Что выросло?", "Was stieg?", "Motivasyonu", "motivasyonunu artırdı", listOf("Motivasyonu", "Gecikmeyi", "Masrafları", "Stresi"), "Motivasiyanı artırdı.", "Increased motivation.")),
            ListeningLessonItem("tr_l_c1_1", lang, CefrLevel.C1, "Bilim ve Çevre",
                "Yeni rapor, yenilenebilir enerji yatırımlarının hızla büyüdüğünü ortaya koyuyor.", "yenilenebilir enerji yatırımları",
                mcQuiz("trl_c1_1", "tr_l_c1_1", CefrLevel.C1, "science", "Nə sürətlə artır?", "What is growing rapidly?", "Что быстро растёт?", "Was wächst schnell?", "Yenilenebilir enerji yatırımları", "yenilenebilir enerji yatırımları", listOf("Yenilenebilir enerji yatırımları", "Kömür tüketimi", "Trafik", "Gürültü"), "Bərpaolunan enerji sərmayələri.", "Renewable energy investments.")),
            ListeningLessonItem("tr_l_c2_1", lang, CefrLevel.C2, "Kültür ve Dil",
                "İnce bir üslup, düşünceyi abartıya kaçmadan berrak bir biçimde yansıtır.", "abartıya kaçmadan berrak",
                mcQuiz("trl_c2_1", "tr_l_c2_1", CefrLevel.C2, "culture", "İncə üslub düşüncəni necə əks etdirir?", "How does fine style reflect thought?", "Как стиль передаёт мысль?", "Wie zeigt Stil Gedanken?", "Abartısız ve berrak", "abartıya kaçmadan berrak", listOf("Abartısız ve berrak", "Karmaşık", "Gürültülü", "Eksik"), "Şişirtmədən və aydın.", "Clearly without exaggeration."))
        )

        LearningLanguage.ES -> listOf(
            ListeningLessonItem("es_l_a1_1", lang, CefrLevel.A1, "Por la Mañana",
                "Buenos días, normalmente desayuno tostadas y jugo de naranja.", "desayuno tostadas y jugo de naranja",
                mcQuiz("esl_a1_1", "es_l_a1_1", CefrLevel.A1, "food", "Səhər yeməyində nə var?", "What is for breakfast?", "Что на завтрак?", "Was zum Frühstück?", "Tostadas y jugo", "tostadas y jugo de naranja", listOf("Tostadas y jugo", "Arroz", "Pescado", "Sopa"), "Tost və portağal şirəsi.", "Toast and orange juice.")),
            ListeningLessonItem("es_l_a2_1", lang, CefrLevel.A2, "El Tiempo en Madrid",
                "El domingo hará sol y la temperatura será muy agradable.", "hará sol y temperatura agradable",
                mcQuiz("esl_a2_1", "es_l_a2_1", CefrLevel.A2, "weather", "Bazar günü hava necə olacaq?", "How will Sunday be?", "Какое воскресенье?", "Wie wird Sonntag?", "Soleado y agradable", "hará sol", listOf("Soleado y agradable", "Nublado", "Frío", "Nevado"), "Günəşli və xoş.", "Sunny and pleasant.")),
            ListeningLessonItem("es_l_b1_1", lang, CefrLevel.B1, "Club de Conversación",
                "El club de español se reúne cada jueves a las seis de la tarde.", "cada jueves a las seis",
                mcQuiz("esl_b1_1", "es_l_b1_1", CefrLevel.B1, "education", "Klub nə vaxt toplanır?", "When does it meet?", "Когда встречи?", "Wann trifft man sich?", "Jueves a las seis", "cada jueves a las seis", listOf("Jueves a las seis", "Lunes", "Domingo", "Viernes"), "Cümə axşamı saat 6-da.", "Thursdays at 6 PM.")),
            ListeningLessonItem("es_l_b2_1", lang, CefrLevel.B2, "Ciudad Verde",
                "Los nuevos parques urbanos han mejorado notablemente la calidad del aire.", "han mejorado la calidad del aire",
                mcQuiz("esl_b2_1", "es_l_b2_1", CefrLevel.B2, "environment", "Yeni parklar nəyi yaxşılaşdırıb?", "What improved?", "Что улучшилось?", "Was verbesserte sich?", "La calidad del aire", "calidad del aire", listOf("La calidad del aire", "El tráfico", "Los precios", "El ruido"), "Havanın keyfiyyətini.", "Air quality.")),
            ListeningLessonItem("es_l_c1_1", lang, CefrLevel.C1, "Informe Económico",
                "Las pequeñas empresas innovadoras registraron un crecimiento sostenido este trimestre.", "crecimiento sostenido",
                mcQuiz("esl_c1_1", "es_l_c1_1", CefrLevel.C1, "economy", "Şirkətlər nə qeydə alıb?", "What did firms record?", "Что зафиксировали?", "Was wurde erzielt?", "Crecimiento sostenido", "crecimiento sostenido", listOf("Crecimiento sostenido", "Caída", "Cierre", "Pausa"), "Davamlı artım.", "Sustained growth.")),
            ListeningLessonItem("es_l_c2_1", lang, CefrLevel.C2, "Retórica y Estilo",
                "La precisión léxica permite transmitir matices sutiles sin caer en la verbosidad.", "sin caer en la verbosidad",
                mcQuiz("esl_c2_1", "es_l_c2_1", CefrLevel.C2, "rhetoric", "Leksik dəqiqlik nəyə imkan verir?", "What does lexical precision allow?", "Что даёт точность?", "Was ermöglicht Präzision?", "Transmitir matices", "matices sutiles", listOf("Transmitir matices", "Repetir todo", "Confundir", "Gritar"), "İncə nüansları ötürmək.", "Convey subtle nuance."))
        )

        LearningLanguage.IT -> listOf(
            ListeningLessonItem("it_l_a1_1", lang, CefrLevel.A1, "La Colazione",
                "Ogni mattina prendo un cappuccino caldo e una brioche fresca.", "un cappuccino caldo e una brioche",
                mcQuiz("itl_a1_1", "it_l_a1_1", CefrLevel.A1, "food", "Hər səhər nə içir/yeyir?", "What each morning?", "Что утром?", "Was morgens?", "Cappuccino e brioche", "cappuccino caldo e una brioche", listOf("Cappuccino e brioche", "Pasta", "Minestra", "Gelato"), "Kapuçino və brioş.", "Cappuccino and brioche.")),
            ListeningLessonItem("it_l_a2_1", lang, CefrLevel.A2, "Previsioni Meteo",
                "Sabato ci sarà il sole e andremo al parco con gli amici.", "ci sarà il sole",
                mcQuiz("itl_a2_1", "it_l_a2_1", CefrLevel.A2, "weather", "Şənbə günü hava necə olacaq?", "Saturday weather?", "Погода в субботу?", "Wetter am Samstag?", "Soleggiato", "ci sarà il sole", listOf("Soleggiato", "Piovoso", "Nevoso", "Ventoso"), "Günəşli.", "Sunny.")),
            ListeningLessonItem("it_l_b1_1", lang, CefrLevel.B1, "Corso Serale",
                "Le lezioni si svolgono tre volte a settimana dalle diciotto alle venti.", "tre volte a settimana",
                mcQuiz("itl_b1_1", "it_l_b1_1", CefrLevel.B1, "education", "Dərslər həftədə neçə dəfədir?", "How often per week?", "Сколько раз в неделю?", "Wie oft pro Woche?", "Tre volte", "tre volte a settimana", listOf("Tre volte", "Una volta", "Ogni giorno", "Cinque volte"), "Həftədə 3 dəfə.", "Three times a week.")),
            ListeningLessonItem("it_l_b2_1", lang, CefrLevel.B2, "Ambiente Urbano",
                "Grazie alle piste ciclabili, il traffico in centro è diminuito sensibilmente.", "il traffico è diminuito",
                mcQuiz("itl_b2_1", "it_l_b2_1", CefrLevel.B2, "environment", "Velosiped yolları nəticəsində nə azaldı?", "What decreased?", "Что снизилось?", "Was nahm ab?", "Il traffico", "traffico è diminuito", listOf("Il traffico", "I parchi", "La sicurezza", "Il turismo"), "Tıxac azaldı.", "Traffic decreased.")),
            ListeningLessonItem("it_l_c1_1", lang, CefrLevel.C1, "Analisi Economica",
                "Le startup locali hanno dimostrato una notevole capacità di adattamento.", "notevole capacità di adattamento",
                mcQuiz("itl_c1_1", "it_l_c1_1", CefrLevel.C1, "economy", "Startaplar nə nümayiş etdirdi?", "What did startups show?", "Что показали стартапы?", "Was zeigten Startups?", "Capacità di adattamento", "capacità di adattamento", listOf("Capacità di adattamento", "Chiusura", "Ritardo", "Spreco"), "Uyğunlaşma qabiliyyəti.", "Adaptability.")),
            ListeningLessonItem("it_l_c2_1", lang, CefrLevel.C2, "Stile e Chiarezza",
                "La sobria eleganza del linguaggio valorizza l'essenza dell'argomento.", "sobria eleganza del linguaggio",
                mcQuiz("itl_c2_1", "it_l_c2_1", CefrLevel.C2, "rhetoric", "Dilin təmkinli zərifliyi nəyi dəyərləndirir?", "What does restraint elevate?", "Что подчёркивает элегантность?", "Was betont Eleganz?", "L'essenza dell'argomento", "essenza dell'argomento", listOf("L'essenza dell'argomento", "Il rumore", "La fretta", "La ripetizione"), "Arqumentin mahiyyətini.", "Core of the argument."))
        )

        LearningLanguage.EL -> listOf(
            ListeningLessonItem("el_l_a1_1", lang, CefrLevel.A1, "Πρωινό",
                "Καλημέρα! Το πρωί πίνω τσάι και τρώω ψωμί με τυρί.", "πίνω τσάι και τρώω ψωμί",
                mcQuiz("ell_a1_1", "el_l_a1_1", CefrLevel.A1, "food", "Səhər nə içir?", "What does he drink?", "Что пьёт?", "Was trinkt er?", "Τσάι", "πίνω τσάι", listOf("Τσάι", "Χυμό", "Γάλα", "Σόδα"), "Çay içir.", "Tea.")),
            ListeningLessonItem("el_l_a2_1", lang, CefrLevel.A2, "Ο Καιρός",
                "Αύριο θα έχει ήλιο και ζέστη σε όλη την πόλη.", "θα έχει ήλιο και ζέστη",
                mcQuiz("ell_a2_1", "el_l_a2_1", CefrLevel.A2, "weather", "Sabah hava necə olacaq?", "Tomorrow's weather?", "Погода завтра?", "Wetter morgen?", "Ήλιος και ζέστη", "ήλιο και ζέστη", listOf("Ήλιος και ζέστη", "Βροχή", "Χιόνι", "Άνεμος"), "Günəşli və isti.", "Sunny and warm.")),
            ListeningLessonItem("el_l_b1_1", lang, CefrLevel.B1, "Λέσχη Ανάγνωσης",
                "Η ομάδα συναντιέται κάθε Παρασκευή στις επτά το απόγευμα.", "κάθε Παρασκευή στις επτά",
                mcQuiz("ell_b1_1", "el_l_b1_1", CefrLevel.B1, "education", "Qrup nə vaxt görüşür?", "When do they meet?", "Когда встреча?", "Wann Treffen?", "Παρασκευή στις επτά", "Παρασκευή στις επτά", listOf("Παρασκευή στις επτά", "Δευτέρα", "Κυριακή", "Τετάρτη"), "Cümə günü saat 7-də.", "Friday at 7 PM.")),
            ListeningLessonItem("el_l_b2_1", lang, CefrLevel.B2, "Αστικά Πάρκα",
                "Τα νέα πάρκα βελτίωσαν αισθητά την ποιότητα ζωής των κατοίκων.", "ποιότητα ζωής των κατοίκων",
                mcQuiz("ell_b2_1", "el_l_b2_1", CefrLevel.B2, "environment", "Yeni parklar nəyi yaxşılaşdırıb?", "What improved?", "Что улучшилось?", "Was verbesserte sich?", "Ποιότητα ζωής", "ποιότητα ζωής", listOf("Ποιότητα ζωής", "Κίνηση", "Τιμές", "Θόρυβος"), "Həyat keyfiyyətini.", "Quality of life.")),
            ListeningLessonItem("el_l_c1_1", lang, CefrLevel.C1, "Οικονομική Επισκόπηση",
                "Οι επενδύσεις στην πράσινη ενέργεια σημείωσαν σημαντική άνοδο φέτος.", "σημαντική άνοδο φέτος",
                mcQuiz("ell_c1_1", "el_l_c1_1", CefrLevel.C1, "economy", "Yaşıl enerjiyə sərmayə nə etdi?", "What did investments do?", "Что сделали инвестиции?", "Was geschah?", "Σημαντική άνοδος", "σημαντική άνοδο", listOf("Σημαντική άνοδος", "Πτώση", "Στασιμότητα", "Διακοπή"), "Əhəmiyyətli artım.", "Significant rise.")),
            ListeningLessonItem("el_l_c2_1", lang, CefrLevel.C2, "Ύφος και Λόγος",
                "Η ακρίβεια της διατύπωσης αποκαλύπτει το βάθος της σκέψης.", "το βάθος της σκέψης",
                mcQuiz("ell_c2_1", "el_l_c2_1", CefrLevel.C2, "rhetoric", "İfadə dəqiqliyi nəyi göstərir?", "What does precision reveal?", "Что раскрывает точность?", "Was zeigt Präzision?", "Το βάθος της σκέψης", "βάθος της σκέψης", listOf("Το βάθος της σκέψης", "Τη βιασύνη", "Τη σύγχυση", "Τον θόρυβο"), "Düşüncənin dərinliyini.", "Depth of thought."))
        )

        else -> emptyList()
    }
}
