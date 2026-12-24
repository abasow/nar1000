package com.example.data.content

import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage

internal object MediaCatalogData {
    private fun m(az: String, en: String, ru: String, de: String) =
        mapOf(UiLanguage.AZ to az, UiLanguage.EN to en, UiLanguage.RU to ru, UiLanguage.DE to de)

    private fun cue(
        sec: Int,
        text: String,
        az: String,
        en: String,
        ru: String,
        de: String
    ) = SubtitleCue(sec, text, az, en, ru, de)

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
        LearningLanguage.TR, LearningLanguage.ES, LearningLanguage.IT, LearningLanguage.EL,
        LearningLanguage.FR, LearningLanguage.AR ->
            ExtraLanguagesMediaData.videosForLanguage(lang)
        LearningLanguage.EN -> listOf(
            VideoLessonItem(
                id = "en_vid_a1_greet", language = lang, cefrLevel = CefrLevel.A1,
                title = "English Pronunciation & Greetings", youtubeId = "TNFKG0yvDx4", topic = "Pronunciation & Greetings",
                cues = listOf(
                    cue(0, "Hello! Nice to meet you. My name is Emma.", "Salam! Tanış olmağıma şadam. Mənim adım Emmadır.", "Hello! Nice to meet you. My name is Emma.", "Привет! Приятно познакомиться. Меня зовут Эмма.", "Hallo! Schön, dich kennenzulernen. Ich heiße Emma."),
                    cue(5, "Where are you from? I am from Baku.", "Haradansınız? Mən Bakıdanam.", "Where are you from? I am from Baku.", "Откуда вы? Я из Баку.", "Woher kommst du? Ich komme aus Baku.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("Nice to meet you", "/naɪs tə ˈmiːtʃu/", "'meet you' təbii axında /miːtʃu/ kimi birləşir.", "Link 'meet + you' smoothly as /miːtʃu/.", "Связывайте 'meet + you' как единый звук /miːtʃu/.", "'meet + you' wird weich verbunden."),
                    PronunciationFocusItem("Where are you from?", "/weər ɑː juː frɒm/", "'Where' sözündə dodaqları irəli uzadın, /w/ səsi verin.", "Round lips for /w/ in 'Where'.", "Округляйте губы на звуке /w/ в 'Where'.", "Lippen für /w/ in 'Where' runden.")
                ),
                quiz = listOf(
                    mcQuiz("evq_1", "en_vid_a1_greet", CefrLevel.A1, "greetings",
                        "Natiq haradan olduğunu deyir?", "Where is the speaker from?", "Откуда говорящий?", "Woher kommt der Sprecher?",
                        "From Baku", "I am from Baku", listOf("From Baku", "From Paris", "From Rome", "From Tokyo"),
                        "Dialoqda 'I am from Baku' işlədilib.", "Audio says 'I am from Baku'.")
                )
            ),
            VideoLessonItem(
                id = "en_vid_a2_cafe", language = lang, cefrLevel = CefrLevel.A2,
                title = "Short Vowels & Ordering at a Cafe", youtubeId = "R-TDsD9bfV8", topic = "Pronunciation & Travel",
                cues = listOf(
                    cue(0, "Excuse me, could I see the menu please?", "Bağışlayın, menyunu görə bilərəm?", "Excuse me, could I see the menu please?", "Извините, можно меню?", "Entschuldigung, die Speisekarte bitte?"),
                    cue(5, "I would like hot green tea and fresh bread.", "Mən isti yaşıl çay və təzə çörək istərdim.", "I'd like hot green tea and fresh bread.", "Я бы хотел горячий зелёный чай и свежий хлеб.", "Ich hätte gern heißen grünen Tee und frisches Brot."),
                    cue(10, "How much is the bill altogether?", "Hesab birlikdə neçəyə edir?", "How much is the bill altogether?", "Сколько всего по счёту?", "Wie hoch ist die Rechnung insgesamt?")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("could I see", "/kʊd aɪ siː/", "'could' sözündə 'l' səssizdir (/kʊd/).", "Silent 'l' in 'could' (/kʊd/).", "Буква 'l' в 'could' не читается.", "Stummes 'l' in 'could'."),
                    PronunciationFocusItem("fresh bread", "/freʃ bred/", "'ea' burda qısa /e/ kimi oxunur, /iː/ deyil.", "'bread' uses short /e/, not /iː/.", "'ea' в 'bread' читается как краткое /e/.", "Kurzes /e/ in 'bread'.")
                ),
                quiz = listOf(
                    mcQuiz("evq_2", "en_vid_a2_cafe", CefrLevel.A2, "travel",
                        "Qonaq nə sifariş edir?", "What does the guest order?", "Что заказывает гость?", "Was bestellt der Gast?",
                        "Hot green tea and fresh bread", "hot green tea and fresh bread", listOf("Hot green tea and fresh bread", "Iced latte and pie", "Tomato soup", "Orange juice"),
                        "Sifarişdə yaşıl çay və təzə çörək qeyd olunur.", "The guest ordered hot green tea and fresh bread.")
                )
            ),
            VideoLessonItem(
                id = "en_vid_b1_work", language = lang, cefrLevel = CefrLevel.B1,
                title = "Job Interview & Intonation Mastery", youtubeId = "HG68Ymazo18", topic = "Career & Work",
                cues = listOf(
                    cue(0, "Could you tell us about your biggest professional achievement?", "Ən böyük peşəkar uğurunuz barədə danışa bilərsiniz?", "Tell us about your biggest achievement.", "Расскажите о вашем главном достижении.", "Erzählen Sie von Ihrem größten Erfolg."),
                    cue(6, "Last year I led a five-person team and launched our mobile app on schedule.", "Keçən il beş nəfərlik komandaya rəhbərlik etdim və tətbiqi vaxtında buraxdıq.", "I led a five-person team and launched on time.", "Я руководил командой и запустил приложение вовремя.", "Ich leitete ein Team und startete die App pünktlich.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("achievement", "/əˈtʃiːvmənt/", "Vurğu 2-ci hecadadır: a-CHIEVE-ment.", "Stress the 2nd syllable: a-CHIEVE-ment.", "Ударение на второй слог: a-CHIEVE-ment.", "Betonung auf der 2. Silbe: a-CHIEVE-ment."),
                    PronunciationFocusItem("on schedule", "/ɒn ˈʃedjuːl/", "Amerikan: /ˈskedʒuːl/, Britaniya: /ˈʃedjuːl/.", "US /ˈskedʒuːl/ vs UK /ˈʃedjuːl/.", "US /ˈskedʒuːl/ или UK /ˈʃedjuːl/.", "US /ˈskedʒuːl/ oder UK /ˈʃedjuːl/.")
                ),
                quiz = listOf(
                    mcQuiz("evq_3", "en_vid_b1_work", CefrLevel.B1, "career",
                        "Namizədin komandasında neçə nəfər var idi?", "How large was the candidate's team?", "Сколько человек было в команде?", "Wie groß war das Team?",
                        "5 people", "five-person team", listOf("5 people", "2 people", "12 people", "20 people"),
                        "Dialoqda 'five-person team' deyilir.", "Audio mentions a five-person team.")
                )
            ),
            VideoLessonItem(
                id = "en_vid_b2_tech", language = lang, cefrLevel = CefrLevel.B2,
                title = "Connected Speech: Science & AI", youtubeId = "ad79nYk2keg", topic = "Technology & Science",
                cues = listOf(
                    cue(0, "Adaptive algorithms adjust exercise difficulty in real time.", "Adaptiv alqoritmlər tapşırıq çətinliyini real vaxtda tənzimləyir.", "Adaptive algorithms adjust difficulty in real time.", "Адаптивные алгоритмы подстраивают сложность.", "Adaptive Algorithmen passen die Schwierigkeit an."),
                    cue(6, "However, consistent daily practice remains essential for long-term fluency.", "Lakin uzunmüddətli sərbəstlik üçün gündəlik davamlı məşq əsasdır.", "Daily practice remains essential for fluency.", "Но регулярная практика всё равно важна.", "Dennoch bleibt tägliches Üben unverzichtbar.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("algorithms", "/ˈælɡərɪðəmz/", "Sondakı 'th' səsini yumşaq /ð/ kimi çıxarın.", "Voice /ð/ softly in 'rhythm/algorithms'.", "Произносите мягкий звонкий /ð/.", "Weiches stimmhaftes /ð/ sprechen.")
                ),
                quiz = listOf(
                    mcQuiz("evq_4", "en_vid_b2_tech", CefrLevel.B2, "technology",
                        "Sərbəst danışıq üçün əsas şərt nədir?", "What remains essential for long-term fluency?", "Что остаётся важным для беглости?", "Was bleibt für Sprachflüssigkeit wichtig?",
                        "Consistent daily practice", "consistent daily practice", listOf("Consistent daily practice", "Buying textbooks", "Sleeping 12 hours", "Skipping grammar"),
                        "'consistent daily practice' əsas şərt kimi vurğulanır.", "Consistent daily practice is highlighted.")
                )
            ),
            VideoLessonItem(
                id = "en_vid_c1_debate", language = lang, cefrLevel = CefrLevel.C1,
                title = "Public Speaking Rhythm & Emphasis", youtubeId = "eIho2S0ZahI", topic = "Academic & Rhetoric",
                cues = listOf(
                    cue(0, "Persuasive speakers anchor complex statistics in relatable human stories.", "Təsirli natiqlər mürəkkəb statistikanı real insan hekayələrinə bağlayırlar.", "Persuasive speakers connect stats to stories.", "Убедительные ораторы связывают цифры с историями.", "Gute Redner verbinden Zahlen mit Geschichten."),
                    cue(7, "Clarity of structure matters far more than overly ornate vocabulary.", "Strukturun aydınlığı həddən artıq bəzəkli sözlərdən daha önəmlidir.", "Clarity matters more than ornate vocabulary.", "Ясность структуры важнее вычурных слов.", "Klare Struktur zählt mehr als geschwollene Wörter.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("persuasive", "/pəˈsweɪsɪv/", "İlk heca zəif /pə/, əsas vurğu /ˈsweɪ/ üzərindədir.", "Unstressed schwa /pə/, primary stress /ˈsweɪ/.", "Безударный шва /pə/, ударение на /ˈsweɪ/.", "Unbetontes /pə/, Hauptbetonung /ˈsweɪ/.")
                ),
                quiz = listOf(
                    mcQuiz("evq_5", "en_vid_c1_debate", CefrLevel.C1, "academic",
                        "Natiqlikdə nə bəzəkli sözlərdən daha önəmlidir?", "What matters more than ornate vocabulary?", "Что важнее вычурной лексики?", "Was ist wichtiger als blumige Wörter?",
                        "Clarity of structure", "Clarity of structure", listOf("Clarity of structure", "Speaking very fast", "Loud background music", "Reading notes silently"),
                        "Struktur aydınlığı əsas faktor sayılır.", "Clarity of structure is emphasized.")
                )
            ),
            VideoLessonItem(
                id = "en_vid_c2_culture", language = lang, cefrLevel = CefrLevel.C2,
                title = "Literary Nuance & Cadence", youtubeId = "1i9kcBHX2Nw", topic = "Literature & Culture",
                cues = listOf(
                    cue(0, "Subtle shifts in register distinguish diplomatic tact from blunt criticism.", "Üslubdakı incə dəyişikliklər diplomatik nəzakəti sərt tənqiddən ayırır.", "Subtle shifts distinguish tact from bluntness.", "Тонкость регистра отличает такт от резкости.", "Feine Stilwechsel trennen Takt von Härte."),
                    cue(7, "Reading classic essays trains an ear for cadence, irony, and understatement.", "Klassik esselər oxumaq ritm, ironiya və üstüörtülü ifadə hissini inkişaf etdirir.", "Classic essays train your ear for cadence and irony.", "Чтение эссе развивает чувство ритма и иронии.", "Klassische Essays schulen das Gefühl für Ironie.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("subtle", "/ˈsʌtəl/", "'b' hərfi ümumiyyətlə oxunmur (/ˈsʌtəl/).", "Silent 'b' in 'subtle' (/ˈsʌtəl/).", "Буква 'b' в 'subtle' немая.", "Stummes 'b' in 'subtle'.")
                ),
                quiz = listOf(
                    mcQuiz("evq_6", "en_vid_c2_culture", CefrLevel.C2, "culture",
                        "Klassik esselər oxumaq nəyi inkişaf etdirir?", "What does reading classic essays train?", "Что развивает чтение классических эссе?", "Was schult das Lesen klassischer Essays?",
                        "Cadence, irony, and understatement", "cadence irony and understatement", listOf("Cadence, irony, and understatement", "Math calculation", "Typing speed", "Sports stamina"),
                        "Ritm, ironiya və üstüörtülü üslub hissi qeyd olunur.", "It trains an ear for cadence, irony, and understatement.")
                )
            )
        )

        LearningLanguage.RU -> listOf(
            VideoLessonItem(
                id = "ru_vid_a1_meet", language = lang, cefrLevel = CefrLevel.A1,
                title = "Произношение и знакомство", youtubeId = "KiI_QwckpD0", topic = "Pronunciation & Greetings",
                cues = listOf(
                    cue(0, "Здравствуйте! Меня зовут Тимур. Очень приятно!", "Salam! Mənim adım Timurdur. Çox şadam!", "Hello! My name is Timur. Nice to meet you!", "Здравствуйте! Меня зовут Тимур.", "Hallo! Ich heiße Timur."),
                    cue(5, "Как вас зовут и откуда вы приехали?", "Sizin adınız nədir və haradan gəlmisiniz?", "What is your name and where are you from?", "Как вас зовут и откуда вы?", "Wie heißen Sie und woher kommen Sie?")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("Здравствуйте", "[ˈzdrastvʊjtʲɪ]", "İlk 'в' oxunmur: z-drast-vuy-te.", "First 'в' is silent: zdrast-vuy-te.", "Первая буква «в» не произносится.", "Erstes 'в' ist stumm."),
                    PronunciationFocusItem("хорошо", "[xərɐˈʂo]", "Vurğusuz 'o' səsləri 'a' kimi səslənir: xa-ra-şo.", "Unstressed 'о' sounds like /a/: kha-ra-sho.", "Безударное «о» редуцируется в [а] (аканье).", "Unbetontes 'о' klingt wie 'a'.")
                ),
                quiz = listOf(
                    mcQuiz("rvq_1", "ru_vid_a1_meet", CefrLevel.A1, "greetings",
                        "Natiqin adı nədir?", "What is the speaker's name?", "Как зовут говорящего?", "Wie heißt der Sprecher?",
                        "Тимур", "Меня зовут Тимур", listOf("Тимур", "Антон", "Борис", "Иван"),
                        "'Меня зовут Тимур' deyilir.", "He introduces himself as Timur.")
                )
            ),
            VideoLessonItem(
                id = "ru_vid_a2_city", language = lang, cefrLevel = CefrLevel.A2,
                title = "В городе, метро и музее", youtubeId = "5Pj3G6bf0Qc", topic = "Travel & City",
                cues = listOf(
                    cue(0, "Подскажите, пожалуйста, как пройти к станции метро?", "Zəhmət olmasa deyin, metro stansiyasına necə gedim?", "How can I reach the metro station?", "Как пройти к станции метро?", "Wie komme ich zur U-Bahn?"),
                    cue(5, "Идите прямо двести метров, затем поверните налево.", "İki yüz metr düz gedin, sonra sola dönün.", "Go straight 200 meters, then turn left.", "Идите прямо двести метров, затем налево.", "Gehen Sie 200 Meter geradeaus, dann links.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("пожалуйста", "[pɐˈʐalʊjstə]", "Sözdəki 'уй' hissəsi qısalır: pa-JAL-stə.", "Shorten the middle syllable: pa-ZHAL-sta.", "Сочетание «уй» в быстрой речи редуцируется.", "Kurzes mittleres 'uj': pa-SCHAL-sta.")
                ),
                quiz = listOf(
                    mcQuiz("rvq_2", "ru_vid_a2_city", CefrLevel.A2, "travel",
                        "200 metr düz getdikdən sonra hara dönmək lazımdır?", "Which way should you turn after 200 meters?", "Куда повернуть через 200 метров?", "Wohin nach 200 Metern abbiegen?",
                        "Налево", "поверните налево", listOf("Налево", "Направо", "Назад", "Вниз"),
                        "'поверните налево' = sola dönün.", "It says turn left (налево).")
                )
            ),
            VideoLessonItem(
                id = "ru_vid_b1_cafe", language = lang, cefrLevel = CefrLevel.B1,
                title = "Разговор в ресторане и планы на выходные", youtubeId = "HbGVOxLOcQw", topic = "Daily Life",
                cues = listOf(
                    cue(0, "Мы забронировали столик у окна на семь часов вечера.", "Axşam saat yeddiyə pəncərə kənarında masa sifariş etmişik.", "We booked a window table for 7 PM.", "Мы забронировали столик у окна на семь вечера.", "Wir haben einen Fensterplatz für 19 Uhr reserviert."),
                    cue(6, "Что вы порекомендуете из национальной кухни?", "Milli mətbəxdən nə məsləhət görərdiniz?", "What national dish do you recommend?", "Что порекомендуете из национальной кухни?", "Was empfehlen Sie aus der Landesküche?")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("Что", "[ʂto]", "'Что' heç vaxt 'çto' deyil, həmişə 'şto' kimi oxunur.", "Pronounce 'ч' as 'ш' here: shto.", "Сочетание ЧТ произносится как ШТ ([што]).", "Hier spricht man 'ч' wie 'ш': schto.")
                ),
                quiz = listOf(
                    mcQuiz("rvq_3", "ru_vid_b1_cafe", CefrLevel.B1, "daily",
                        "Masa saat neçəyə bron edilib?", "What time was the table booked for?", "На какое время забронирован столик?", "Für wann ist der Tisch reserviert?",
                        "19:00 (на семь часов)", "на семь часов вечера", listOf("19:00 (на семь часов)", "17:00 (на пять часов)", "21:00 (на девять часов)", "12:00 (на двенадцать)"),
                        "'на семь часов вечера' deyilir.", "Booked for seven in the evening.")
                )
            ),
            VideoLessonItem(
                id = "ru_vid_b2_media", language = lang, cefrLevel = CefrLevel.B2,
                title = "Технологии, удалённая работа и образование", youtubeId = "9Q62DBS0hhI", topic = "Work & Tech",
                cues = listOf(
                    cue(0, "Гибкий график позволяет совмещать работу и изучение иностранных языков.", "Çevik qrafik işi və xarici dil öyrənməyi birləşdirməyə imkan verir.", "Flexible schedules let you combine work and language study.", "Гибкий график помогает совмещать работу и учёбу.", "Flexible Zeiten verbinden Arbeit und Lernen."),
                    cue(6, "Главный навык современности — умение учиться непрерывно.", "Müasir dövrün əsas bacarığı davamlı öyrənmə qabiliyyətidir.", "The key modern skill is continuous learning.", "Главный навык — учиться непрерывно.", "Die wichtigste Fähigkeit ist lebenslanges Lernen.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("учиться", "[ʊˈtɕit͡sːə]", "Sondakı '-ться' sərt uzun 'tsə' kimi birləşir.", "'-ться' blends into a crisp /-tsa/.", "Окончание «-ться» читается как твёрдое [цːа].", "Endung '-ться' wird hart [-tza] gesprochen.")
                ),
                quiz = listOf(
                    mcQuiz("rvq_4", "ru_vid_b2_media", CefrLevel.B2, "work",
                        "Müasir dövrün əsas bacarığı kimi nə göstərilir?", "What is named the key modern skill?", "Какой навык назван главным?", "Welche Fähigkeit wird genannt?",
                        "Учиться непрерывно", "умение учиться непрерывно", listOf("Учиться непрерывно", "Печатать одной рукой", "Смотреть телевизор", "Работать без отдыха"),
                        "Fasiləsiz öyrənmə qabiliyyəti vurğulanır.", "Continuous learning is highlighted.")
                )
            ),
            VideoLessonItem(
                id = "ru_vid_c1_lit", language = lang, cefrLevel = CefrLevel.C1,
                title = "Культура, литература и искусство речи", youtubeId = "4StFBMWxMBU", topic = "Culture & Literature",
                cues = listOf(
                    cue(0, "Классическая литература раскрывает тончайшие оттенки человеческих переживаний.", "Klassik ədəbiyyat insan hisslərinin ən incə çalarlarını açır.", "Classic literature reveals subtle emotional nuances.", "Классика раскрывает тонкие оттенки чувств.", "Klassische Literatur zeigt feine Gefühlsnuancen."),
                    cue(7, "Богатый синонимический ряд делает вашу речь выразительной и точной.", "Zəngin sinonim sırası nitqi ifadəli və dəqiq edir.", "Rich synonyms make speech expressive and precise.", "Богатые синонимы делают речь точной.", "Reiche Synonyme machen Sprache präzise.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("человеческих", "[tɕɪlɐˈvʲetɕɪskʲɪx]", "'г' və 'к' yumşaq saitdən əvvəl incəlir; vurğu 3-cü hecadadır.", "Primary stress on '-ве-' /vʲe/ with palatalized consonants.", "Ударение на слог -ве-, мягкие [в'] и [ч'].", "Hauptbetonung auf '-ве-' mit weichen Konsonanten.")
                ),
                quiz = listOf(
                    mcQuiz("rvq_5", "ru_vid_c1_lit", CefrLevel.C1, "culture",
                        "Nitqi daha ifadəli və dəqiq edən nədir?", "What makes speech expressive and precise?", "Что делает речь выразительной и точной?", "Was macht Sprache präzise?",
                        "Богатый синонимический ряд", "Богатый синонимический ряд", listOf("Богатый синонимический ряд", "Повтор одного слова", "Крики", "Быстрая пауза"),
                        "Zəngin sinonimlər qeyd olunur.", "Rich synonyms are emphasized.")
                )
            )
        )

        LearningLanguage.DE -> listOf(
            VideoLessonItem(
                id = "de_vid_a1_intro", language = lang, cefrLevel = CefrLevel.A1,
                title = "Aussprache & Sich vorstellen", youtubeId = "RuGmc662HDg", topic = "Pronunciation & Greetings",
                cues = listOf(
                    cue(0, "Guten Tag! Ich heiße Lukas und ich komme aus Hamburg.", "Hər vaxtınız xeyir! Mənim adım Lukasdır və Hamburqdanam.", "Hello! My name is Lukas and I am from Hamburg.", "Добрый день! Меня зовут Лукас, я из Гамбурга.", "Guten Tag! Ich heiße Lukas und komme aus Hamburg."),
                    cue(5, "Ich lerne jetzt drei Sprachen in meiner Freizeit.", "Asudə vaxtımda indi üç dil öyrənirəm.", "I am learning three languages in my free time.", "Сейчас я учу три языка в свободное время.", "Ich lerne drei Sprachen in meiner Freizeit.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("Ich heiße", "[ɪç ˈhaɪsə]", "'i' saitindən sonra 'ch' yumşaq /ç/ olur; 'ß' = uzun /s/.", "After 'i', 'ch' is soft /ç/; 'ei' reads /aɪ/.", "После «i» звук 'ch' мягкий; 'ei' как /ай/.", "'ch' nach 'i' ist Ich-Laut /ç/."),
                    PronunciationFocusItem("Sprachen", "[ˈʃpraːxən]", "'sp' sözün əvvəlində 'şp' kimi oxunur; 'a' sonrasında 'ch' qalındır.", "Initial 'sp' sounds like 'shp'; 'ch' after 'a' is deep /x/.", "'sp' в начале читается как 'шп'; 'ch' после 'a' твёрдое.", "Anlaut 'sp' -> /ʃp/; 'ch' nach 'a' -> Ach-Laut.")
                ),
                quiz = listOf(
                    mcQuiz("dvq_1", "de_vid_a1_intro", CefrLevel.A1, "greetings",
                        "Lukas hansı şəhərdəndir?", "Which city is Lukas from?", "Из какого города Лукас?", "Aus welcher Stadt kommt Lukas?",
                        "Hamburg", "ich komme aus Hamburg", listOf("Hamburg", "Wien", "Zürich", "Köln"),
                        "Lukas Hamburqdan olduğunu bildirir.", "Lukas says he is from Hamburg.")
                )
            ),
            VideoLessonItem(
                id = "de_vid_a2_train", language = lang, cefrLevel = CefrLevel.A2,
                title = "Alltag in Berlin: Bahnhof & Tickets", youtubeId = "4-eDoThe6qo", topic = "Travel & City",
                cues = listOf(
                    cue(0, "Entschuldigung, wann fährt der nächste Zug nach Köln ab?", "Bağışlayın, Kölnə növbəti qatar nə vaxt yola düşür?", "When does the next train to Cologne leave?", "Когда отправляется следующий поезд в Кёльн?", "Wann fährt der nächste Zug nach Köln ab?"),
                    cue(5, "Auf Gleis vier, genau in zehn Minuten.", "Dördüncü platformada, düz on dəqiqədən sonra.", "On platform four, in ten minutes.", "На четвёртом пути через десять минут.", "Auf Gleis vier in zehn Minuten.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("Entschuldigung", "[ɛntˈʃʊldɪɡʊŋ]", "Vurğu 'schul' üzərindədir; '-sch-' = 'ş'.", "Stress '-SCHUL-'; 'sch' is soft /ʃ/.", "Ударение на -schul-; 'sch' читается как [ш].", "Betonung auf '-schul-'; 'sch' ist /ʃ/.")
                ),
                quiz = listOf(
                    mcQuiz("dvq_2", "de_vid_a2_train", CefrLevel.A2, "travel",
                        "Qatar neçənci yoldan çıxır?", "Which track does the train leave from?", "С какого пути поезд?", "Von welchem Gleis fährt der Zug?",
                        "Gleis vier", "Auf Gleis vier", listOf("Gleis vier", "Gleis zwei", "Gleis eins", "Gleis neun"),
                        "'Gleis vier' = 4-cü yol.", "Platform 4 (Gleis vier).")
                )
            ),
            VideoLessonItem(
                id = "de_vid_b1_life", language = lang, cefrLevel = CefrLevel.B1,
                title = "Im Büro & Alltag (Alltagsgespräche)", youtubeId = "Lg5P2w_Ro1c", topic = "Work & Everyday",
                cues = listOf(
                    cue(0, "Können wir das Treffen auf Donnerstagvormittag verschieben?", "Görüşü cümə axşamı səhərə keçirə bilərikmi?", "Can we move the meeting to Thursday morning?", "Можем перенести встречу на четверг утро?", "Können wir das Treffen auf Donnerstag verschieben?"),
                    cue(6, "Sehr gern, um zehn Uhr passt es mir perfekt.", "Məmnuniyyətlə, saat on mənim üçün əla uyğundur.", "Gladly, ten o'clock works great for me.", "С удовольствием, в десять мне идеально.", "Sehr gern, um zehn Uhr passt es mir perfekt.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("verschieben", "[fɛɐ̯ˈʃiːbən]", "'v' səsi 'f' kimi, 'ie' isə uzun /iː/ kimi tələffüz olunur.", "Prefix 'ver-' sounds like /fɛɐ̯/; 'ie' is long /iː/.", "«v» читается как [ф], долгое [и] в «ie».", "'v' = /f/, langes /iː/ bei 'ie'.")
                ),
                quiz = listOf(
                    mcQuiz("dvq_3", "de_vid_b1_life", CefrLevel.B1, "work",
                        "Görüş saat neçəyə təyin olunur?", "What time does the meeting suit them?", "На какое время договорились?", "Für wie viel Uhr passt das Treffen?",
                        "10:00 Uhr", "um zehn Uhr", listOf("10:00 Uhr", "08:00 Uhr", "14:00 Uhr", "17:00 Uhr"),
                        "'um zehn Uhr' — saat 10:00.", "Ten o'clock works perfectly.")
                )
            ),
            VideoLessonItem(
                id = "de_vid_b2_eco", language = lang, cefrLevel = CefrLevel.B2,
                title = "Nachhaltige Städte & Mobilität in Deutschland", youtubeId = "mrHYPzK4jRU", topic = "Environment & Society",
                cues = listOf(
                    cue(0, "Viele Städte bauen sichere Fahrradwege und verbessern den Nahverkehr.", "Bir çox şəhərlər təhlükəsiz velosiped yolları salır və ictimai nəqliyyatı yaxşılaşdırır.", "Cities build safe bike lanes and improve transit.", "Города строят велодорожки и развивают транспорт.", "Städte bauen Radwege und verbessern den Nahverkehr."),
                    cue(6, "Dadurch sinkt nicht nur der Verkehrslärm, sondern auch der Energieverbrauch.", "Nəticədə təkcə səs-küy yox, enerji sərfiyyatı da azalır.", "That cuts both traffic noise and energy use.", "Это снижает и шум, и расход энергии.", "So sinken Verkehrslärm und Energieverbrauch.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("Fahrradwege", "[ˈfaːɐ̯ʁaːtˌveːɡə]", "İlk 'ah' uzun səslənir; 'rr' ikiqat tələffüz edilmir.", "Long open /aː/ in 'Fahr-'; 'h' simply lengthens vowel.", "Буква 'h' удлиняет гласную [аː].", "Dehnungs-h macht /aː/ lang.")
                ),
                quiz = listOf(
                    mcQuiz("dvq_4", "de_vid_b2_eco", CefrLevel.B2, "environment",
                        "Velosiped yollarının qurulması nəyi azaldır?", "What does expanding bike lanes reduce?", "Что снижает развитие велодорожек?", "Was senken sichere Radwege?",
                        "Lärm & Energieverbrauch", "Verkehrslärm und Energieverbrauch", listOf("Lärm & Energieverbrauch", "Wasserpreis", "Schulferien", "Reisedauer"),
                        "Səs-küy və enerji sərfiyyatının azalması qeyd olunur.", "Traffic noise and energy consumption drop.")
                )
            ),
            VideoLessonItem(
                id = "de_vid_c1_uni", language = lang, cefrLevel = CefrLevel.C1,
                title = "Wissenschaft, Forschung & Argumentation", youtubeId = "LkufozluseI", topic = "Academic & Science",
                cues = listOf(
                    cue(0, "Eine fundierte Argumentation stützt sich auf überprüfbare Empirie und klare Definitionen.", "Əsaslandırılmış arqumentasiya yoxlanıla bilən faktlara və aydın təriflərə söykənir.", "Sound arguments rely on verifiable evidence and clear terms.", "Аргументация опирается на факты и чёткие понятия.", "Fundierte Argumentation stützt sich auf Empirie."),
                    cue(7, "Gleichwohl müssen Gegenpositionen fair berücksichtigt und widerlegt werden.", "Eyni zamanda əks mövqelər də ədalətlə nəzərə alınmalı və təhlil edilməlidir.", "Counterarguments must also be fairly addressed.", "При этом важно учитывать и контраргументы.", "Gleichwohl müssen Gegenpositionen berücksichtigt werden.")
                ),
                pronunciationFocus = listOf(
                    PronunciationFocusItem("berücksichtigt", "[bəˈʁʏkzɪçtɪçt]", "'ü' dodaqları dairəvi tutub /i/ deyərək çıxarılır; '-ig' sonda /ç/ olur.", "Round lips for /ʏ/; final '-ig' softens to /ç/.", "Округлый [ü], а финальное '-ig' смягчается в [х'].", "Gerundetes /ʏ/; Auslaut '-ig' wie /ɪç/.")
                ),
                quiz = listOf(
                    mcQuiz("dvq_5", "de_vid_c1_uni", CefrLevel.C1, "academic",
                        "C1 akademik arqumentasiyasında nəyə yer verilməlidir?", "What else must be addressed fairly?", "Что нужно учитывать помимо фактов?", "Was muss berücksichtigt werden?",
                        "Gegenpositionen", "Gegenpositionen fair berücksichtigt", listOf("Gegenpositionen", "Emotionale Schimpfwörter", "Werbeslogans", "Private Gerüchte"),
                        "Əks mövqelərin nəzərə alınması qeyd olunur.", "Counterpositions must be considered.")
                )
            )
        )
    }

    fun listeningForLanguage(lang: LearningLanguage): List<ListeningLessonItem> = when (lang) {
        LearningLanguage.TR, LearningLanguage.ES, LearningLanguage.IT, LearningLanguage.EL,
        LearningLanguage.FR, LearningLanguage.AR ->
            ExtraLanguagesMediaData.listeningForLanguage(lang)
        LearningLanguage.EN -> listOf(
            ListeningLessonItem("en_l_a1_1", lang, CefrLevel.A1, "Morning Routine at Home",
                "I wake up at seven o'clock, drink a warm cup of tea, and walk to the bus stop.",
                "I drink a warm cup of tea",
                mcQuiz("enl_a1_1", "en_l_a1_1", CefrLevel.A1, "daily",
                    "Natiq saat neçədə oyanır?", "What time does the speaker wake up?", "Во сколько просыпается говорящий?", "Wann wacht der Sprecher auf?",
                    "7:00", "wake up at seven o'clock", listOf("7:00", "9:00", "6:00", "11:00"), "Audio 'seven o'clock' deyir.", "Audio states seven o'clock.")
            ),
            ListeningLessonItem("en_l_a1_2", lang, CefrLevel.A1, "At the Fruit Market",
                "Excuse me, how much are these red apples and fresh oranges? Five manats altogether.",
                "how much are these red apples",
                mcQuiz("enl_a1_2", "en_l_a1_2", CefrLevel.A1, "shopping",
                    "Meyvələrin ümumi qiyməti neçəyədir?", "What is the total price?", "Какова общая цена?", "Wie hoch ist der Gesamtpreis?",
                    "5 manats", "Five manats altogether", listOf("5 manats", "10 manats", "2 manats", "8 manats"), "'Five manats' deyilir.", "Audio says five manats.")
            ),
            ListeningLessonItem("en_l_a2_1", lang, CefrLevel.A2, "Airport Boarding Announcement",
                "Attention passengers on flight 402 to London. Boarding begins at gate twelve in fifteen minutes.",
                "Boarding begins at gate twelve",
                mcQuiz("enl_a2_1", "en_l_a2_1", CefrLevel.A2, "travel",
                    "Minik hansı qapıdan başlayır?", "Which gate does boarding begin at?", "У какого выхода посадка?", "An welchem Gate ist das Boarding?",
                    "Gate 12", "gate twelve", listOf("Gate 12", "Gate 4", "Gate 15", "Gate 20"), "Audio 'gate twelve' deyir.", "Audio specifies gate twelve.")
            ),
            ListeningLessonItem("en_l_a2_2", lang, CefrLevel.A2, "Booking a Doctor Appointment",
                "Good morning, clinic reception. Doctor Aliyev can see you on Thursday morning at ten thirty.",
                "Thursday morning at ten thirty",
                mcQuiz("enl_a2_2", "en_l_a2_2", CefrLevel.A2, "health",
                    "Həkim qəbulu hansı günə təyin olundu?", "Which day is the appointment?", "На какой день запись?", "An welchem Tag ist der Termin?",
                    "Thursday", "on Thursday morning", listOf("Thursday", "Monday", "Saturday", "Friday"), "Audio 'Thursday morning' deyir.", "Appointment is Thursday morning.")
            ),
            ListeningLessonItem("en_l_b1_1", lang, CefrLevel.B1, "Weekend Hiking Podcast",
                "Although light rain was forecast for Sunday, the mountain trail stayed dry and offered breathtaking views.",
                "the mountain trail stayed dry",
                mcQuiz("enl_b1_1", "en_l_b1_1", CefrLevel.B1, "nature",
                    "Dağ cığırı necə idi?", "What condition was the mountain trail in?", "В каком состоянии была тропа?", "Wie war der Bergpfad?",
                    "Dry", "stayed dry", listOf("Dry", "Flooded", "Icy", "Closed"), "Cığırın quru qaldığı qeyd edilir.", "The trail stayed dry.")
            ),
            ListeningLessonItem("en_l_b1_2", lang, CefrLevel.B1, "Library Orientation Guide",
                "Students may borrow up to six books for three weeks and renew them online before the due date.",
                "borrow up to six books",
                mcQuiz("enl_b1_2", "en_l_b1_2", CefrLevel.B1, "education",
                    "Tələbələr neçə həftəlik kitab götürə bilərlər?", "For how long can books be borrowed?", "На какой срок выдают книги?", "Wie lange darf man Bücher leihen?",
                    "3 weeks", "for three weeks", listOf("3 weeks", "1 day", "6 months", "1 week"), "'for three weeks' deyilir.", "Loan period is three weeks.")
            ),
            ListeningLessonItem("en_l_b2_1", lang, CefrLevel.B2, "Tech Innovation Briefing",
                "Remote collaboration tools boosted productivity by thirty percent, yet teams still value monthly in-person workshops.",
                "teams still value monthly workshops",
                mcQuiz("enl_b2_1", "en_l_b2_1", CefrLevel.B2, "work",
                    "Məhsuldarlıq neçə faiz artıb?", "By what percentage did productivity increase?", "На сколько процентов выросла продуктивность?", "Um wie viel Prozent stieg die Produktivität?",
                    "30%", "thirty percent", listOf("30%", "10%", "75%", "5%"), "'thirty percent' deyilir.", "Productivity rose by thirty percent.")
            ),
            ListeningLessonItem("en_l_c1_1", lang, CefrLevel.C1, "Urban Architecture Lecture",
                "Integrating passive solar ventilation into historic facades reduces cooling demand without compromising heritage aesthetics.",
                "reduces cooling demand",
                mcQuiz("enl_c1_1", "en_l_c1_1", CefrLevel.C1, "architecture",
                    "Passiv günəş ventilyasiyasının əsas faydası nədir?", "What is the benefit of passive ventilation?", "В чём польза пассивной вентиляции?", "Was bewirkt passive Belüftung?",
                    "Reduces cooling demand", "reduces cooling demand", listOf("Reduces cooling demand", "Doubles noise", "Hides windows", "Adds traffic"), "Soyutma tələbatını azaldır.", "It lowers cooling energy demand.")
            ),
            ListeningLessonItem("en_l_c2_1", lang, CefrLevel.C2, "Literary Criticism Roundtable",
                "Far from endorsing cynicism, the author employs ironic detachment to illuminate subtle moral ambiguities.",
                "illuminates subtle moral ambiguities",
                mcQuiz("enl_c2_1", "en_l_c2_1", CefrLevel.C2, "literature",
                    "Müəllif ironik məsafədən nə üçün istifadə edir?", "Why does the author use ironic detachment?", "Зачем автор использует иронию?", "Wozu nutzt der Autor ironische Distanz?",
                    "To illuminate moral ambiguities", "moral ambiguities", listOf("To illuminate moral ambiguities", "To promote cynicism", "To summarize history", "To shorten dialogue"), "Mənəvi qeyri-müəyyənlikləri işıqlandırmaq üçün.", "Used to highlight subtle moral ambiguity.")
            )
        )

        LearningLanguage.RU -> listOf(
            ListeningLessonItem("ru_l_a1_1", lang, CefrLevel.A1, "Мой день и завтрак",
                "Утром я завтракаю дома: ем свежий хлеб с сыром и пью горячий чёрный чай.",
                "пью горячий чёрный чай",
                mcQuiz("rul_a1_1", "ru_l_a1_1", CefrLevel.A1, "food",
                    "Natiq səhər nə içir?", "What does the speaker drink in the morning?", "Что говорящий пьёт утром?", "Was trinkt der Sprecher morgens?",
                    "Чёрный чай", "горячий чёрный чай", listOf("Чёрный чай", "Кофе с молоком", "Яблочный сок", "Минеральную воду"), "'горячий чёрный чай' deyilir.", "Black tea.")
            ),
            ListeningLessonItem("ru_l_a1_2", lang, CefrLevel.A1, "Покупка билета на автобус",
                "Здравствуйте, дайте, пожалуйста, один билет до центра. Автобус отходит через пять минут.",
                "один билет до центра",
                mcQuiz("rul_a1_2", "ru_l_a1_2", CefrLevel.A1, "travel",
                    "Avtobus neçə dəqiqəyə yola düşür?", "In how many minutes does the bus leave?", "Через сколько минут отходит автобус?", "In wie vielen Minuten fährt der Bus?",
                    "5 минут", "через пять минут", listOf("5 минут", "20 минут", "1 час", "15 минут"), "'через пять минут'.", "In five minutes.")
            ),
            ListeningLessonItem("ru_l_a2_1", lang, CefrLevel.A2, "Погода и планы на выходные",
                "В субботу будет солнечно и тепло, поэтому мы поедем в парк с друзьями.",
                "В субботу будет солнечно и тепло",
                mcQuiz("rul_a2_1", "ru_l_a2_1", CefrLevel.A2, "weather",
                    "Şənbə günü hava necə olacaq?", "How will the weather be on Saturday?", "Какая погода будет в субботу?", "Wie wird das Wetter?",
                    "Солнечно и тепло", "солнечно и тепло", listOf("Солнечно и тепло", "Снежно и холодно", "Дождливо", "Ветрено"), "'солнечно и тепло'.", "Sunny and warm.")
            ),
            ListeningLessonItem("ru_l_b1_1", lang, CefrLevel.B1, "Запись на языковой курс",
                "Занятия проходят три раза в неделю по вечерам, а разговорный клуб открыт по субботам.",
                "разговорный клуб открыт по субботам",
                mcQuiz("rul_b1_1", "ru_l_b1_1", CefrLevel.B1, "education",
                    "Danışıq klubu hansı gün açılır?", "Which day is the speaking club open?", "По каким дням разговорный клуб?", "Wann ist der Sprechklub geöffnet?",
                    "По субботам", "по субботам", listOf("По субботам", "По средам", "По понедельникам", "По пятницам"), "'по субботам' deyilir.", "On Saturdays.")
            ),
            ListeningLessonItem("ru_l_b2_1", lang, CefrLevel.B2, "Экология и городская среда",
                "Благодаря новым паркам качество воздуха заметно улучшилось, а жители стали чаще гулять пешком.",
                "качество воздуха заметно улучшилось",
                mcQuiz("rul_b2_1", "ru_l_b2_1", CefrLevel.B2, "environment",
                    "Yeni parkların nəticəsi nə oldu?", "What resulted from the new parks?", "Что улучшилось благодаря паркам?", "Was verbesserte sich durch Parks?",
                    "Качество воздуха улучшилось", "качество воздуха заметно улучшилось", listOf("Качество воздуха улучшилось", "Цены выросли", "Пробки усилились", "Магазины закрылись"), "Hava keyfiyyəti yaxşılaşdı.", "Air quality improved.")
            ),
            ListeningLessonItem("ru_l_c1_1", lang, CefrLevel.C1, "Экономический аналитический обзор",
                "Вопреки первоначальному прогнозу, малые инновационные предприятия продемонстрировали устойчивый экспортный рост.",
                "устойчивый экспортный рост",
                mcQuiz("rul_c1_1", "ru_l_c1_1", CefrLevel.C1, "economy",
                    "Kiçik innovativ şirkətlər nə nümayiş etdirdi?", "What did small innovative firms show?", "Что показали малые предприятия?", "Was zeigten die Unternehmen?",
                    "Устойчивый рост экспорта", "устойчивый экспортный рост", listOf("Устойчивый рост экспорта", "Резкий спад", "Полное закрытие", "Сокращение кадров"), "Davamlı ixrac artımı.", "Steady export growth.")
            ),
            ListeningLessonItem("ru_l_c2_1", lang, CefrLevel.C2, "Дискуссия об архитектуре слова",
                "Тонкое владение стилистикой позволяет передать нюанс мысли без излишнего многословия.",
                "без излишнего многословия",
                mcQuiz("rul_c2_1", "ru_l_c2_1", CefrLevel.C2, "rhetoric",
                    "Üslubiyyata incə bələdlik nəyə imkan verir?", "What does subtle mastery of style enable?", "Что даёт тонкое владение стилистикой?", "Was ermöglicht stilistische Feinheit?",
                    "Точность без многословия", "без излишнего многословия", listOf("Точность без многословия", "Длинные повторы", "Отказ от чтения", "Сухой шаблон"), "Uzunçuluq olmadan dəqiq məna ötürmək.", "Precision without verbosity.")
            )
        )

        LearningLanguage.DE -> listOf(
            ListeningLessonItem("de_l_a1_1", lang, CefrLevel.A1, "Im Café am Morgen",
                "Guten Morgen! Ich möchte bitte eine Tasse Kaffee und ein kleines Glas Orangensaft.",
                "eine Tasse Kaffee",
                mcQuiz("del_a1_1", "de_l_a1_1", CefrLevel.A1, "food",
                    "Müştəri nə sifariş edir?", "What does the customer order?", "Что заказывает клиент?", "Was bestellt der Gast?",
                    "Kaffee & Orangensaft", "Kaffee und ein kleines Glas Orangensaft", listOf("Kaffee & Orangensaft", "Suppe & Brot", "Tee & Kuchen", "Milch & Apfel"), "Kofe və portağal şirəsi.", "Coffee and orange juice.")
            ),
            ListeningLessonItem("de_l_a1_2", lang, CefrLevel.A1, "Wegbeschreibung zum Rathaus",
                "Gehen Sie hier geradeaus bis zur Ampel und dann biegen Sie bitte rechts ab.",
                "biegen Sie bitte rechts ab",
                mcQuiz("del_a1_2", "de_l_a1_2", CefrLevel.A1, "travel",
                    "İşıqforun yanında hara dönmək lazımdır?", "Which way should you turn at the traffic light?", "Куда повернуть у светофора?", "Wohin biegt man an der Ampel ab?",
                    "Rechts", "rechts ab", listOf("Rechts", "Links", "Zurück", "Nach oben"), "'rechts ab' = sağa dönün.", "Turn right.")
            ),
            ListeningLessonItem("de_l_a2_1", lang, CefrLevel.A2, "In der Bäckerei & Supermarkt",
                "Guten Tag, ich hätte gern zwei frische Brötchen und eine Flasche Mineralwasser.",
                "zwei frische Brötchen",
                mcQuiz("del_a2_1", "de_l_a2_1", CefrLevel.A2, "food",
                    "Alıcı neçə ədəd təzə çörək istəyir?", "How many rolls does the customer want?", "Сколько булочек хочет покупатель?", "Wie viele Brötchen?",
                    "2", "zwei frische Brötchen", listOf("2", "1", "4", "6"), "'zwei' = 2.", "Two fresh rolls.")
            ),
            ListeningLessonItem("de_l_b1_1", lang, CefrLevel.B1, "Arbeitsalltag im Team",
                "Obwohl wir gestern viel zu tun hatten, haben wir alle Aufgaben pünktlich vor fünf Uhr beendet.",
                "alle Aufgaben pünktlich beendet",
                mcQuiz("del_b1_1", "de_l_b1_1", CefrLevel.B1, "work",
                    "Tapşırıqlar saat neçədən əvvəl bitirildi?", "Before what hour were all tasks finished?", "До скольких завершили задачи?", "Vor welcher Uhrzeit war alles fertig?",
                    "Vor 5 Uhr", "vor fünf Uhr", listOf("Vor 5 Uhr", "Um 9 Uhr", "Nach 10 Uhr", "Am Sonntag"), "'vor fünf Uhr'.", "Before five o'clock.")
            ),
            ListeningLessonItem("de_l_b2_1", lang, CefrLevel.B2, "Digitales Lernen im Alltag",
                "Wer täglich zwanzig Minuten aktiv spricht und wiederholt, erzielt deutlich bessere Ergebnisse als beim passiven Lesen.",
                "zwanzig Minuten aktiv spricht",
                mcQuiz("del_b2_1", "de_l_b2_1", CefrLevel.B2, "education",
                    "Gündə neçə dəqiqə fəal danışıq tövsiyə edilir?", "How many minutes of active speaking are recommended daily?", "Сколько минут речи в день рекомендуется?", "Wie viele Minuten sprechen?",
                    "20 Minuten", "zwanzig Minuten", listOf("20 Minuten", "5 Minuten", "90 Minuten", "2 Stunden"), "'zwanzig Minuten' = 20 dəqiqə.", "20 minutes per day.")
            ),
            ListeningLessonItem("de_l_c1_1", lang, CefrLevel.C1, "Wissenschaftsmagazin: Klimaforschung",
                "Die jüngste Studie legt nahe, dass städtische Dachgärten die Sommertemperaturen messbar senken können.",
                "Sommertemperaturen messbar senken",
                mcQuiz("del_c1_1", "de_l_c1_1", CefrLevel.C1, "science",
                    "Dam bağları yay temperaturuna necə təsir edir?", "How do urban roof gardens affect summer temperatures?", "Как сады на крышах влияют на температуру?", "Wie wirken Dachgärten?",
                    "Sie senken sie messbar", "messbar senken", listOf("Sie senken sie messbar", "Sie erhöhen sie", "Keine Wirkung", "Nur im Winter"), "Yay istisini ölçülə bilən dərəcədə azaldır.", "They measurably lower summer heat.")
            ),
            ListeningLessonItem("de_l_c2_1", lang, CefrLevel.C2, "Kulturkommentar: Sprache im Wandel",
                "Sprachliche Präzision entsteht dort, wo Gedankenklarheit und stilistische Zurückhaltung einander ergänzen.",
                "Gedankenklarheit und Zurückhaltung",
                mcQuiz("del_c2_1", "de_l_c2_1", CefrLevel.C2, "culture",
                    "Dil dəqiqliyi nəyin birləşməsindən yaranır?", "What two qualities create linguistic precision?", "Что создаёт языковую точность?", "Was schafft sprachliche Präzision?",
                    "Klarheit & Zurückhaltung", "Gedankenklarheit und stilistische Zurückhaltung", listOf("Klarheit & Zurückhaltung", "Schnelle Wiederholung", "Laute Rhetorik", "Kurze Slogans"), "Fikir aydınlığı və üslubi təmkinlilik.", "Clarity of thought and stylistic restraint.")
            )
        )
    }
}
