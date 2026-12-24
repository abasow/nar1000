package com.example.i18n

/**
 * Centralized 8-language UI localization engine (AZ, EN, RU, DE, TR, FR, ES, IT).
 * Guarantees that every topic name, CEFR level label, interactive hub mode, exercise prompt,
 * course tab, offline manager chip, league tier, and shared UI label adapts dynamically
 * to the user's selected [UiLanguage].
 */
data class CommonUiLabels(
    val alphabet: String,
    val rules: String,
    val lessons: String,
    val words: String,
    val wordSingular: String,
    val sentences: String,
    val sentenceSingular: String,
    val practice: String,
    val courses: String,
    val addCourse: String,
    val selectLevels: String,
    val all: String,
    val allLevels: String,
    val allLevelsMixed: String,
    val allLevelsOpen: String,
    val levels: String,
    val chapters: String,
    val chapter: String,
    val start: String,
    val close: String,
    val open: String,
    val back: String,
    val continueBtn: String,
    val complete: String,
    val completed: String,
    val nextWord: String,
    val previous: String,
    val options: String,
    val addFavorite: String,
    val listen: String,
    val listenNormal: String,
    val listenSlow: String,
    val pronounce: String,
    val pronunciationScore: String,
    val grammarNotes: String,
    val grammarExplanation: String,
    val grammarFormula: String,
    val explanation: String,
    val structure: String,
    val exampleSentences: String,
    val startGrammarPractice: String,
    val fullCourse: String,
    val fullA1C2: String,
    val starterReady: String,
    val comingSoon: String,
    val active: String,
    val searchWordsHint: String,
    val backToTopics: String,
    val learningGames8: String,
    val games8Short: String,
    val pickGame: String,
    val lessonModes: String,
    val aiDialogue: String,
    val chapterTest: String,
    val extraSkillDrills: String,
    val drillBadge: String,
    val readingBadge: String,
    val speakingBadge: String,
    val writingBadge: String,
    val lessonBadge: String,
    val grammarSentenceDrill: String,
    val tasksShort: String,
    val matchMismatch: String,
    val pairsFound: String,
    val allPairsFound: String,
    val wrongAttempts: String,
    val pickLetterHint: String,
    val installFullVocab: String,
    val installingFullVocab: String,
    val dueForReview: String,
    val favorites: String,
    val difficult: String,
    val offlineNoneDownloaded: String,
    val offlineDownloadedSummary: String,
    val offlinePacksWord: String,
    val interactiveSubtitles: String,
    val chunkedAudio: String,
    val subtitlesHiddenHint: String,
    val matchingMovieScenes: String,
    val matchedWordsLabel: String,
    val watch: String,
    val openScene: String,
    val exampleWords: String,
    val group: String,
    val globalLeagueOptional: String,
    val guestLeagueDesc: String,
    val skillAnalytics: String,
    val completedSummary: String,
    val subLessonsShort: String,
    val memoryWordsShort: String,
    val aiChatSummaryTitle: String,
    val mistakesAndCorrections: String,
    val newWordsLabel: String,
    val recommendationLabel: String,
    val contextualReading: String,
    val vocabularyComplete: String,
    val matchingComplete: String,
    val noGrammarRuleAdded: String,
    val noSceneFound: String,
    val notEnoughWords: String,
    val checkpointLabel: String,
    val subDual: String,
    val subOriginalOnly: String,
    val subHidden: String,
    val skillVocabulary: String,
    val skillGrammar: String,
    val skillListening: String,
    val skillReading: String,
    val skillSpeaking: String,
    val skillWriting: String,
    val searchPlaceholder: String,
    val openWordLabel: String,
    val openBadge: String
)

object UiLocalizer {

    fun labels(ui: UiLanguage): CommonUiLabels = when (ui) {
        UiLanguage.AZ -> CommonUiLabels(
            alphabet = "Əlifba",
            rules = "Qaydalar",
            lessons = "Dərslər",
            words = "sözlər",
            wordSingular = "söz",
            sentences = "Cümlələr",
            sentenceSingular = "cümlə",
            practice = "Məşq",
            courses = "Kurslar",
            addCourse = "Kurs əlavə et",
            selectLevels = "Səviyyələri seç",
            all = "Hamısı",
            allLevels = "Bütün səviyyələr",
            allLevelsMixed = "Bütün səviyyələr (Qarışıq)",
            allLevelsOpen = "Hamısı açıq",
            levels = "Səviyyələr",
            chapters = "Bölmələr",
            chapter = "Bölmə",
            start = "Başla",
            close = "Bağla",
            open = "Aç",
            back = "Geri",
            continueBtn = "Davam et",
            complete = "Tamamla",
            completed = "Tamamlandı",
            nextWord = "Növbəti söz",
            previous = "Əvvəlki",
            options = "Seçimlər",
            addFavorite = "Sevimlilərə əlavə et",
            listen = "Dinlə",
            listenNormal = "Normal dinlə",
            listenSlow = "Yavaş dinlə",
            pronounce = "Tələffüz et",
            pronunciationScore = "Tələffüz balı",
            grammarNotes = "Qrammatika Qeydləri:",
            grammarExplanation = "Qrammatika İzahı",
            grammarFormula = "QAYDA FORMULU",
            explanation = "İzah",
            structure = "Struktur",
            exampleSentences = "Nümunə cümlələr",
            startGrammarPractice = "Qrammatika məşqinə başla",
            fullCourse = "Tam kurs",
            fullA1C2 = "Tam A1–C2",
            starterReady = "Başlanğıc hazır",
            comingSoon = "Tezliklə",
            active = "Aktiv",
            searchWordsHint = "Bütün sözlərdə axtar",
            backToTopics = "Mövzu kartlarına qayıt",
            learningGames8 = "8 öyrənmə oyunu",
            games8Short = "8 oyun",
            pickGame = "Oyun seç",
            lessonModes = "Dərs rejimləri",
            aiDialogue = "AI Dialoq",
            chapterTest = "Bölmə Testi",
            extraSkillDrills = "Əlavə bacarıq məşqləri",
            drillBadge = "MƏŞQ",
            readingBadge = "OXUMA",
            speakingBadge = "KP",
            writingBadge = "YAZMA",
            lessonBadge = "DƏRS",
            grammarSentenceDrill = "Cümlə & Qrammatika məşqi",
            tasksShort = "tapşırıq",
            matchMismatch = "Uyğun gəlmədi, yenidən cəhd et",
            pairsFound = "cüt tapıldı",
            allPairsFound = "Əla! Bütün cütləri tapdın!",
            wrongAttempts = "Səhv cəhd",
            pickLetterHint = "Hərfi seçin və 8 öyrənmə oyunu ilə sözləri məşq edin",
            installFullVocab = "Tam 12 000 sözlük bazanı yüklə",
            installingFullVocab = "12 000 söz quraşdırılır...",
            dueForReview = "Təkrar vaxtı",
            favorites = "Sevimlilər",
            difficult = "Çətin",
            offlineNoneDownloaded = "Hələ heç bir səviyyə və ya bölmə oflayn yüklənməyib.",
            offlineDownloadedSummary = "Yüklənib",
            offlinePacksWord = "paket",
            interactiveSubtitles = "İnteraktiv alt yazılar",
            chunkedAudio = "Hissə-hissə",
            subtitlesHiddenHint = "Subtitrlər gizlədilib — dinləmə bacarığınızı yoxlayın.",
            matchingMovieScenes = "Hazırkı dərsinizə uyğun film səhnələri",
            matchedWordsLabel = "Eşidilən sözlər",
            watch = "İzlə",
            openScene = "Səhnəni aç",
            exampleWords = "Nümunə sözlər",
            group = "Qrup",
            globalLeagueOptional = "Qlobal Liqa (istəyə bağlı)",
            guestLeagueDesc = "Qonaq rejimində bütün mükafatlar açıqdır. Qlobal sıralamada görünmək üçün Google ilə daxil ola bilərsiniz.",
            skillAnalytics = "Bacarıq Analitikası",
            completedSummary = "Tamamlanmış",
            subLessonsShort = "alt-dərs",
            memoryWordsShort = "yaddaş sözü",
            aiChatSummaryTitle = "AI Söhbət Yekun Hesabatı",
            mistakesAndCorrections = "Səhvlər və Düzəlişlər:",
            newWordsLabel = "Yeni Sözlər:",
            recommendationLabel = "Tövsiyə",
            contextualReading = "Kontekstdə Oxuma və Dinləmə",
            vocabularyComplete = "Lüğət tamamlandı!",
            matchingComplete = "Uyğunlaşdırma bitdi",
            noGrammarRuleAdded = "Bu bölmə üçün qrammatika qaydası əlavə edilməyib.",
            noSceneFound = "Bu bölmə üçün uyğun film səhnəsi tapılmadı.",
            notEnoughWords = "Bu mövzuda hələ kifayət qədər söz yoxdur.",
            checkpointLabel = "Yoxlama Məntəqəsi",
            subDual = "Orijinal + Tərcümə",
            subOriginalOnly = "Yalnız Orijinal",
            subHidden = "Gizli",
            skillVocabulary = "Lüğət",
            skillGrammar = "Qrammatika",
            skillListening = "Dinləmə",
            skillReading = "Oxuma",
            skillSpeaking = "Danışıq",
            skillWriting = "Yazı",
            searchPlaceholder = "Axtar...",
            openWordLabel = "Açıq",
            openBadge = "AÇ"
        )

        UiLanguage.EN -> CommonUiLabels(
            alphabet = "Alphabet",
            rules = "Rules",
            lessons = "Lessons",
            words = "words",
            wordSingular = "word",
            sentences = "Sentences",
            sentenceSingular = "sentence",
            practice = "Practice",
            courses = "Courses",
            addCourse = "Add course",
            selectLevels = "Select levels",
            all = "All",
            allLevels = "All levels",
            allLevelsMixed = "All levels (Mixed)",
            allLevelsOpen = "All unlocked",
            levels = "Levels",
            chapters = "Chapters",
            chapter = "Chapter",
            start = "Start",
            close = "Close",
            open = "Open",
            back = "Back",
            continueBtn = "Continue",
            complete = "Finish",
            completed = "Completed",
            nextWord = "Next word",
            previous = "Previous",
            options = "Options",
            addFavorite = "Add to favorites",
            listen = "Listen",
            listenNormal = "Listen normally",
            listenSlow = "Listen slowly",
            pronounce = "Speak",
            pronunciationScore = "Pronunciation score",
            grammarNotes = "Grammar notes:",
            grammarExplanation = "Grammar explanation",
            grammarFormula = "RULE FORMULA",
            explanation = "Explanation",
            structure = "Structure",
            exampleSentences = "Example sentences",
            startGrammarPractice = "Start grammar practice",
            fullCourse = "Full course",
            fullA1C2 = "Full A1–C2",
            starterReady = "Starter ready",
            comingSoon = "Coming soon",
            active = "Active",
            searchWordsHint = "Search all words",
            backToTopics = "Back to topic cards",
            learningGames8 = "8 learning games",
            games8Short = "8 games",
            pickGame = "Choose game",
            lessonModes = "Lesson modes",
            aiDialogue = "AI Dialogue",
            chapterTest = "Chapter Test",
            extraSkillDrills = "Extra skill drills",
            drillBadge = "DRILL",
            readingBadge = "READ",
            speakingBadge = "SPEAK",
            writingBadge = "WRITE",
            lessonBadge = "LESSON",
            grammarSentenceDrill = "Sentence & Grammar drill",
            tasksShort = "tasks",
            matchMismatch = "No match, try again",
            pairsFound = "pairs matched",
            allPairsFound = "Great! All pairs matched!",
            wrongAttempts = "Mistakes",
            pickLetterHint = "Pick a letter and practice words with 8 learning games",
            installFullVocab = "Download full 12,000-word pack",
            installingFullVocab = "Installing 12,000 words...",
            dueForReview = "Due now",
            favorites = "Favorites",
            difficult = "Difficult",
            offlineNoneDownloaded = "No level or chapter downloaded offline yet.",
            offlineDownloadedSummary = "Downloaded",
            offlinePacksWord = "packs",
            interactiveSubtitles = "Interactive subtitles",
            chunkedAudio = "Chunked",
            subtitlesHiddenHint = "Subtitles hidden — test your listening skills.",
            matchingMovieScenes = "Movie scenes matching your current lesson",
            matchedWordsLabel = "Target words heard",
            watch = "Watch",
            openScene = "Open scene",
            exampleWords = "Example words",
            group = "Group",
            globalLeagueOptional = "Global League (optional)",
            guestLeagueDesc = "All rewards are unlocked in guest mode. Sign in with Google to appear on the global leaderboard.",
            skillAnalytics = "Skill Analytics",
            completedSummary = "Completed",
            subLessonsShort = "sub-lessons",
            memoryWordsShort = "memory words",
            aiChatSummaryTitle = "AI Chat Summary",
            mistakesAndCorrections = "Mistakes & Corrections:",
            newWordsLabel = "New Words:",
            recommendationLabel = "Recommendation",
            contextualReading = "Contextual Reading & Listening",
            vocabularyComplete = "Vocabulary completed!",
            matchingComplete = "Matching complete",
            noGrammarRuleAdded = "No grammar rule attached to this chapter yet.",
            noSceneFound = "No matching movie scene found for this chapter.",
            notEnoughWords = "Not enough words in this topic yet.",
            checkpointLabel = "Checkpoint",
            subDual = "Original + Translation",
            subOriginalOnly = "Original only",
            subHidden = "Hidden",
            skillVocabulary = "Vocabulary",
            skillGrammar = "Grammar",
            skillListening = "Listening",
            skillReading = "Reading",
            skillSpeaking = "Speaking",
            skillWriting = "Writing",
            searchPlaceholder = "Search...",
            openWordLabel = "Open",
            openBadge = "OPEN"
        )

        UiLanguage.RU -> CommonUiLabels(
            alphabet = "Алфавит",
            rules = "Правила",
            lessons = "Уроки",
            words = "слов",
            wordSingular = "слово",
            sentences = "Фразы",
            sentenceSingular = "фраза",
            practice = "Практика",
            courses = "Курсы",
            addCourse = "Добавить курс",
            selectLevels = "Выбрать уровни",
            all = "Все",
            allLevels = "Все уровни",
            allLevelsMixed = "Все уровни (Смешанные)",
            allLevelsOpen = "Все открыты",
            levels = "Уровни",
            chapters = "Разделы",
            chapter = "Раздел",
            start = "Начать",
            close = "Закрыть",
            open = "Открыть",
            back = "Назад",
            continueBtn = "Продолжить",
            complete = "Завершить",
            completed = "Завершено",
            nextWord = "Следующее слово",
            previous = "Назад",
            options = "Варианты",
            addFavorite = "В избранное",
            listen = "Слушать",
            listenNormal = "Обычная скорость",
            listenSlow = "Медленно",
            pronounce = "Произнести",
            pronunciationScore = "Оценка произношения",
            grammarNotes = "Заметки по грамматике:",
            grammarExplanation = "Объяснение грамматики",
            grammarFormula = "ФОРМУЛА ПРАВИЛА",
            explanation = "Пояснение",
            structure = "Структура",
            exampleSentences = "Примеры предложений",
            startGrammarPractice = "Начать практику грамматики",
            fullCourse = "Полный курс",
            fullA1C2 = "Полный A1–C2",
            starterReady = "Старт готов",
            comingSoon = "Скоро",
            active = "Активен",
            searchWordsHint = "Поиск по всем словам",
            backToTopics = "Назад к темам",
            learningGames8 = "8 учебных игр",
            games8Short = "8 игр",
            pickGame = "Выбрать игру",
            lessonModes = "Режимы урока",
            aiDialogue = "ИИ Диалог",
            chapterTest = "Тест раздела",
            extraSkillDrills = "Доп. упражнения",
            drillBadge = "ПРАКТИКА",
            readingBadge = "ЧТЕНИЕ",
            speakingBadge = "РЕЧЬ",
            writingBadge = "ПИСЬМО",
            lessonBadge = "УРОК",
            grammarSentenceDrill = "Предложения и грамматика",
            tasksShort = "заданий",
            matchMismatch = "Не совпало, попробуйте ещё",
            pairsFound = "пар найдено",
            allPairsFound = "Отлично! Все пары найдены!",
            wrongAttempts = "Ошибки",
            pickLetterHint = "Выберите букву и тренируйте слова в 8 играх",
            installFullVocab = "Скачать полный словарь (12 000 слов)",
            installingFullVocab = "Установка 12 000 слов...",
            dueForReview = "Повторить сейчас",
            favorites = "Избранное",
            difficult = "Сложные",
            offlineNoneDownloaded = "Пока ни один уровень или раздел не скачан офлайн.",
            offlineDownloadedSummary = "Скачано",
            offlinePacksWord = "пакетов",
            interactiveSubtitles = "Интерактивные субтитры",
            chunkedAudio = "По частям",
            subtitlesHiddenHint = "Субтитры скрыты — проверьте восприятие на слух.",
            matchingMovieScenes = "Сцены из фильмов к вашему уроку",
            matchedWordsLabel = "Слова из сцены",
            watch = "Смотреть",
            openScene = "Открыть сцену",
            exampleWords = "Примеры слов",
            group = "Группа",
            globalLeagueOptional = "Глобальная лига (по желанию)",
            guestLeagueDesc = "В гостевом режиме все награды доступны. Войдите через Google для глобального рейтинга.",
            skillAnalytics = "Аналитика навыков",
            completedSummary = "Завершено",
            subLessonsShort = "под-уроков",
            memoryWordsShort = "слов в памяти",
            aiChatSummaryTitle = "Итог ИИ-диалога",
            mistakesAndCorrections = "Ошибки и исправления:",
            newWordsLabel = "Новые слова:",
            recommendationLabel = "Рекомендация",
            contextualReading = "Чтение и аудирование в контексте",
            vocabularyComplete = "Словарь завершён!",
            matchingComplete = "Сопоставление завершено",
            noGrammarRuleAdded = "Для этого раздела правило ещё не добавлено.",
            noSceneFound = "Подходящая сцена не найдена.",
            notEnoughWords = "В этой теме пока недостаточно слов.",
            checkpointLabel = "Контрольная точка",
            subDual = "Оригинал + Перевод",
            subOriginalOnly = "Только оригинал",
            subHidden = "Скрыты",
            skillVocabulary = "Словарь",
            skillGrammar = "Грамматика",
            skillListening = "Аудирование",
            skillReading = "Чтение",
            skillSpeaking = "Говорение",
            skillWriting = "Письмо",
            searchPlaceholder = "Поиск...",
            openWordLabel = "Открыт",
            openBadge = "ОТКРЫТЬ"
        )

        UiLanguage.DE -> CommonUiLabels(
            alphabet = "Alphabet",
            rules = "Regeln",
            lessons = "Lektionen",
            words = "Wörter",
            wordSingular = "Wort",
            sentences = "Sätze",
            sentenceSingular = "Satz",
            practice = "Üben",
            courses = "Kurse",
            addCourse = "Kurs hinzufügen",
            selectLevels = "Stufen wählen",
            all = "Alle",
            allLevels = "Alle Stufen",
            allLevelsMixed = "Alle Stufen (Gemischt)",
            allLevelsOpen = "Alle offen",
            levels = "Stufen",
            chapters = "Kapitel",
            chapter = "Kapitel",
            start = "Starten",
            close = "Schließen",
            open = "Öffnen",
            back = "Zurück",
            continueBtn = "Weiter",
            complete = "Abschließen",
            completed = "Abgeschlossen",
            nextWord = "Nächstes Wort",
            previous = "Zurück",
            options = "Optionen",
            addFavorite = "Zu Favoriten",
            listen = "Anhören",
            listenNormal = "Normal anhören",
            listenSlow = "Langsam anhören",
            pronounce = "Sprechen",
            pronunciationScore = "Aussprache",
            grammarNotes = "Grammatiknotizen:",
            grammarExplanation = "Grammatikerklärung",
            grammarFormula = "REGELFORMEL",
            explanation = "Erklärung",
            structure = "Struktur",
            exampleSentences = "Beispielsätze",
            startGrammarPractice = "Grammatikübung starten",
            fullCourse = "Vollkurs",
            fullA1C2 = "Voll A1–C2",
            starterReady = "Starter bereit",
            comingSoon = "Bald",
            active = "Aktiv",
            searchWordsHint = "Alle Wörter durchsuchen",
            backToTopics = "Zurück zu Themen",
            learningGames8 = "8 Lernspiele",
            games8Short = "8 Spiele",
            pickGame = "Spiel wählen",
            lessonModes = "Lernmodi",
            aiDialogue = "KI-Dialog",
            chapterTest = "Kapiteltest",
            extraSkillDrills = "Zusatzübungen",
            drillBadge = "ÜBUNG",
            readingBadge = "LESEN",
            speakingBadge = "SPRECHEN",
            writingBadge = "SCHREIBEN",
            lessonBadge = "LEKTION",
            grammarSentenceDrill = "Satz- & Grammatikübung",
            tasksShort = "Aufgaben",
            matchMismatch = "Passt nicht, noch einmal",
            pairsFound = "Paare gefunden",
            allPairsFound = "Super! Alle Paare gefunden!",
            wrongAttempts = "Fehlversuche",
            pickLetterHint = "Wähle einen Buchstaben für 8 Lernspiele",
            installFullVocab = "Alle 12.000 Wörter laden",
            installingFullVocab = "12.000 Wörter werden installiert...",
            dueForReview = "Fällig",
            favorites = "Favoriten",
            difficult = "Schwer",
            offlineNoneDownloaded = "Noch keine Stufe oder kein Kapitel offline geladen.",
            offlineDownloadedSummary = "Geladen",
            offlinePacksWord = "Pakete",
            interactiveSubtitles = "Interaktive Untertitel",
            chunkedAudio = "Stückweise",
            subtitlesHiddenHint = "Untertitel ausgeblendet — Hörverständnis testen.",
            matchingMovieScenes = "Passende Filmszenen zur Lektion",
            matchedWordsLabel = "Gehörte Wörter",
            watch = "Ansehen",
            openScene = "Szene öffnen",
            exampleWords = "Beispielwörter",
            group = "Gruppe",
            globalLeagueOptional = "Globale Liga (optional)",
            guestLeagueDesc = "Im Gastmodus sind alle Belohnungen offen. Melde dich mit Google für die Bestenliste an.",
            skillAnalytics = "Fähigkeitsanalyse",
            completedSummary = "Abgeschlossen",
            subLessonsShort = "Unterlektionen",
            memoryWordsShort = "Speicherwörter",
            aiChatSummaryTitle = "KI-Gesprächszusammenfassung",
            mistakesAndCorrections = "Fehler & Korrekturen:",
            newWordsLabel = "Neue Wörter:",
            recommendationLabel = "Empfehlung",
            contextualReading = "Lesen & Hören im Kontext",
            vocabularyComplete = "Wortschatz abgeschlossen!",
            matchingComplete = "Zuordnung abgeschlossen",
            noGrammarRuleAdded = "Für dieses Kapitel gibt es noch keine Grammatikregel.",
            noSceneFound = "Keine passende Filmszene gefunden.",
            notEnoughWords = "Noch nicht genügend Wörter in diesem Thema.",
            checkpointLabel = "Kontrollpunkt",
            subDual = "Original + Übersetzung",
            subOriginalOnly = "Nur Original",
            subHidden = "Ausgeblendet",
            skillVocabulary = "Wortschatz",
            skillGrammar = "Grammatik",
            skillListening = "Hören",
            skillReading = "Lesen",
            skillSpeaking = "Sprechen",
            skillWriting = "Schreiben",
            searchPlaceholder = "Suchen...",
            openWordLabel = "Offen",
            openBadge = "ÖFFNEN"
        )

        UiLanguage.TR -> CommonUiLabels(
            alphabet = "Alfabe",
            rules = "Kurallar",
            lessons = "Dersler",
            words = "kelime",
            wordSingular = "kelime",
            sentences = "Cümleler",
            sentenceSingular = "cümle",
            practice = "Alıştırma",
            courses = "Kurslar",
            addCourse = "Kurs ekle",
            selectLevels = "Seviye seç",
            all = "Tümü",
            allLevels = "Tüm seviyeler",
            allLevelsMixed = "Tüm seviyeler (Karışık)",
            allLevelsOpen = "Tümü açık",
            levels = "Seviyeler",
            chapters = "Bölümler",
            chapter = "Bölüm",
            start = "Başla",
            close = "Kapat",
            open = "Aç",
            back = "Geri",
            continueBtn = "Devam et",
            complete = "Tamamla",
            completed = "Tamamlandı",
            nextWord = "Sonraki kelime",
            previous = "Önceki",
            options = "Seçenekler",
            addFavorite = "Favorilere ekle",
            listen = "Dinle",
            listenNormal = "Normal dinle",
            listenSlow = "Yavaş dinle",
            pronounce = "Konuş",
            pronunciationScore = "Telaffuz puanı",
            grammarNotes = "Dilbilgisi Notları:",
            grammarExplanation = "Dilbilgisi Açıklaması",
            grammarFormula = "KURAL FORMÜLÜ",
            explanation = "Açıklama",
            structure = "Yapı",
            exampleSentences = "Örnek cümleler",
            startGrammarPractice = "Dilbilgisi alıştırmasına başla",
            fullCourse = "Tam kurs",
            fullA1C2 = "Tam A1–C2",
            starterReady = "Başlangıç hazır",
            comingSoon = "Yakında",
            active = "Aktif",
            searchWordsHint = "Tüm kelimelerde ara",
            backToTopics = "Konu kartlarına dön",
            learningGames8 = "8 öğrenme oyunu",
            games8Short = "8 oyun",
            pickGame = "Oyun seç",
            lessonModes = "Ders modları",
            aiDialogue = "YZ Diyalog",
            chapterTest = "Bölüm Testi",
            extraSkillDrills = "Ek beceri alıştırmaları",
            drillBadge = "PRATİK",
            readingBadge = "OKUMA",
            speakingBadge = "KONUŞMA",
            writingBadge = "YAZMA",
            lessonBadge = "DERS",
            grammarSentenceDrill = "Cümle & Dilbilgisi alıştırması",
            tasksShort = "görev",
            matchMismatch = "Eşleşmedi, tekrar dene",
            pairsFound = "çift bulundu",
            allPairsFound = "Harika! Tüm çiftler bulundu!",
            wrongAttempts = "Hatalı deneme",
            pickLetterHint = "Bir harf seç ve 8 öğrenme oyunu ile çalış",
            installFullVocab = "Tam 12.000 kelimelik paketi indir",
            installingFullVocab = "12.000 kelime kuruluyor...",
            dueForReview = "Tekrar zamanı",
            favorites = "Favoriler",
            difficult = "Zor",
            offlineNoneDownloaded = "Henüz çevrimdışı seviye veya bölüm indirilmedi.",
            offlineDownloadedSummary = "İndirildi",
            offlinePacksWord = "paket",
            interactiveSubtitles = "Etkileşimli altyazılar",
            chunkedAudio = "Parçalı",
            subtitlesHiddenHint = "Altyazılar gizlendi — dinleme becerini test et.",
            matchingMovieScenes = "Mevcut dersine uygun film sahneleri",
            matchedWordsLabel = "Duyulan kelimeler",
            watch = "İzle",
            openScene = "Sahneyi aç",
            exampleWords = "Örnek kelimeler",
            group = "Grup",
            globalLeagueOptional = "Küresel Lig (isteğe bağlı)",
            guestLeagueDesc = "Misafir modunda tüm ödüller açık. Küresel sıralama için Google ile giriş yapabilirsiniz.",
            skillAnalytics = "Beceri Analitiği",
            completedSummary = "Tamamlanan",
            subLessonsShort = "alt ders",
            memoryWordsShort = "hafıza kelimesi",
            aiChatSummaryTitle = "YZ Sohbet Özeti",
            mistakesAndCorrections = "Hatalar ve Düzeltmeler:",
            newWordsLabel = "Yeni Kelimeler:",
            recommendationLabel = "Öneri",
            contextualReading = "Bağlamda Okuma ve Dinleme",
            vocabularyComplete = "Kelime çalışması tamamlandı!",
            matchingComplete = "Eşleştirme tamamlandı",
            noGrammarRuleAdded = "Bu bölüm için henüz dilbilgisi kuralı eklenmedi.",
            noSceneFound = "Bu bölüm için uygun film sahnesi bulunamadı.",
            notEnoughWords = "Bu konuda henüz yeterli kelime yok.",
            checkpointLabel = "Kontrol Noktası",
            subDual = "Orijinal + Çeviri",
            subOriginalOnly = "Sadece Orijinal",
            subHidden = "Gizli",
            skillVocabulary = "Kelime",
            skillGrammar = "Dilbilgisi",
            skillListening = "Dinleme",
            skillReading = "Okuma",
            skillSpeaking = "Konuşma",
            skillWriting = "Yazma",
            searchPlaceholder = "Ara...",
            openWordLabel = "Açık",
            openBadge = "AÇ"
        )

        UiLanguage.FR -> CommonUiLabels(
            alphabet = "Alphabet",
            rules = "Règles",
            lessons = "Leçons",
            words = "mots",
            wordSingular = "mot",
            sentences = "Phrases",
            sentenceSingular = "phrase",
            practice = "Pratique",
            courses = "Cours",
            addCourse = "Ajouter un cours",
            selectLevels = "Choisir les niveaux",
            all = "Tous",
            allLevels = "Tous les niveaux",
            allLevelsMixed = "Tous les niveaux (Mixte)",
            allLevelsOpen = "Tous ouverts",
            levels = "Niveaux",
            chapters = "Chapitres",
            chapter = "Chapitre",
            start = "Commencer",
            close = "Fermer",
            open = "Ouvrir",
            back = "Retour",
            continueBtn = "Continuer",
            complete = "Terminer",
            completed = "Terminé",
            nextWord = "Mot suivant",
            previous = "Précédent",
            options = "Options",
            addFavorite = "Ajouter aux favoris",
            listen = "Écouter",
            listenNormal = "Écoute normale",
            listenSlow = "Écoute lente",
            pronounce = "Parler",
            pronunciationScore = "Score de prononciation",
            grammarNotes = "Notes de grammaire :",
            grammarExplanation = "Explication grammaticale",
            grammarFormula = "FORMULE DE RÈGLE",
            explanation = "Explication",
            structure = "Structure",
            exampleSentences = "Exemples de phrases",
            startGrammarPractice = "Lancer la pratique grammaticale",
            fullCourse = "Cours complet",
            fullA1C2 = "Complet A1–C2",
            starterReady = "Début prêt",
            comingSoon = "Bientôt",
            active = "Actif",
            searchWordsHint = "Chercher tous les mots",
            backToTopics = "Retour aux thèmes",
            learningGames8 = "8 jeux d'apprentissage",
            games8Short = "8 jeux",
            pickGame = "Choisir un jeu",
            lessonModes = "Modes de leçon",
            aiDialogue = "Dialogue IA",
            chapterTest = "Test du chapitre",
            extraSkillDrills = "Exercices bonus",
            drillBadge = "EXERCICE",
            readingBadge = "LECTURE",
            speakingBadge = "ORAL",
            writingBadge = "ÉCRIT",
            lessonBadge = "LEÇON",
            grammarSentenceDrill = "Phrases & Grammaire",
            tasksShort = "exercices",
            matchMismatch = "Incorrect, réessayez",
            pairsFound = "paires trouvées",
            allPairsFound = "Bravo ! Toutes les paires trouvées !",
            wrongAttempts = "Erreurs",
            pickLetterHint = "Choisissez une lettre et pratiquez avec 8 jeux",
            installFullVocab = "Télécharger les 12 000 mots",
            installingFullVocab = "Installation des 12 000 mots...",
            dueForReview = "À réviser",
            favorites = "Favoris",
            difficult = "Difficile",
            offlineNoneDownloaded = "Aucun niveau ni chapitre téléchargé hors ligne.",
            offlineDownloadedSummary = "Téléchargé",
            offlinePacksWord = "paquets",
            interactiveSubtitles = "Sous-titres interactifs",
            chunkedAudio = "Par segments",
            subtitlesHiddenHint = "Sous-titres masqués — testez votre écoute.",
            matchingMovieScenes = "Scènes de film liées à votre leçon",
            matchedWordsLabel = "Mots entendus",
            watch = "Regarder",
            openScene = "Ouvrir la scène",
            exampleWords = "Mots d'exemple",
            group = "Groupe",
            globalLeagueOptional = "Ligue mondiale (optionnel)",
            guestLeagueDesc = "Toutes les récompenses sont ouvertes en mode invité. Connectez-vous avec Google pour le classement.",
            skillAnalytics = "Analyse des compétences",
            completedSummary = "Terminés",
            subLessonsShort = "sous-leçons",
            memoryWordsShort = "mots mémorisés",
            aiChatSummaryTitle = "Résumé du dialogue IA",
            mistakesAndCorrections = "Erreurs et corrections :",
            newWordsLabel = "Nouveaux mots :",
            recommendationLabel = "Recommandation",
            contextualReading = "Lecture et écoute en contexte",
            vocabularyComplete = "Vocabulaire terminé !",
            matchingComplete = "Association terminée",
            noGrammarRuleAdded = "Aucune règle de grammaire pour ce chapitre.",
            noSceneFound = "Aucune scène trouvée pour ce chapitre.",
            notEnoughWords = "Pas encore assez de mots dans ce thème.",
            checkpointLabel = "Point de contrôle",
            subDual = "Original + Traduction",
            subOriginalOnly = "Original seul",
            subHidden = "Masqué",
            skillVocabulary = "Vocabulaire",
            skillGrammar = "Grammaire",
            skillListening = "Écoute",
            skillReading = "Lecture",
            skillSpeaking = "Expression orale",
            skillWriting = "Écriture",
            searchPlaceholder = "Rechercher...",
            openWordLabel = "Ouvert",
            openBadge = "OUVRIR"
        )

        UiLanguage.ES -> CommonUiLabels(
            alphabet = "Alfabeto",
            rules = "Reglas",
            lessons = "Lecciones",
            words = "palabras",
            wordSingular = "palabra",
            sentences = "Frases",
            sentenceSingular = "frase",
            practice = "Práctica",
            courses = "Cursos",
            addCourse = "Añadir curso",
            selectLevels = "Elegir niveles",
            all = "Todos",
            allLevels = "Todos los niveles",
            allLevelsMixed = "Todos los niveles (Mixto)",
            allLevelsOpen = "Todos abiertos",
            levels = "Niveles",
            chapters = "Capítulos",
            chapter = "Capítulo",
            start = "Empezar",
            close = "Cerrar",
            open = "Abrir",
            back = "Atrás",
            continueBtn = "Continuar",
            complete = "Finalizar",
            completed = "Completado",
            nextWord = "Siguiente palabra",
            previous = "Anterior",
            options = "Opciones",
            addFavorite = "Añadir a favoritos",
            listen = "Escuchar",
            listenNormal = "Escucha normal",
            listenSlow = "Escucha lenta",
            pronounce = "Hablar",
            pronunciationScore = "Puntuación de pronunciación",
            grammarNotes = "Notas de gramática:",
            grammarExplanation = "Explicación gramatical",
            grammarFormula = "FÓRMULA DE REGLA",
            explanation = "Explicación",
            structure = "Estructura",
            exampleSentences = "Oraciones de ejemplo",
            startGrammarPractice = "Iniciar práctica de gramática",
            fullCourse = "Curso completo",
            fullA1C2 = "Completo A1–C2",
            starterReady = "Inicio listo",
            comingSoon = "Próximamente",
            active = "Activo",
            searchWordsHint = "Buscar todas las palabras",
            backToTopics = "Volver a temas",
            learningGames8 = "8 juegos de aprendizaje",
            games8Short = "8 juegos",
            pickGame = "Elegir juego",
            lessonModes = "Modos de lección",
            aiDialogue = "Diálogo IA",
            chapterTest = "Prueba del capítulo",
            extraSkillDrills = "Ejercicios extra",
            drillBadge = "PRÁCTICA",
            readingBadge = "LECTURA",
            speakingBadge = "HABLA",
            writingBadge = "ESCRITURA",
            lessonBadge = "LECCIÓN",
            grammarSentenceDrill = "Frases y Gramática",
            tasksShort = "tareas",
            matchMismatch = "No coincide, inténtalo de nuevo",
            pairsFound = "pares encontrados",
            allPairsFound = "¡Genial! ¡Todos los pares encontrados!",
            wrongAttempts = "Errores",
            pickLetterHint = "Elige una letra y practica con 8 juegos",
            installFullVocab = "Descargar las 12.000 palabras",
            installingFullVocab = "Instalando 12.000 palabras...",
            dueForReview = "Para repasar",
            favorites = "Favoritos",
            difficult = "Difícil",
            offlineNoneDownloaded = "Aún no hay niveles ni capítulos descargados.",
            offlineDownloadedSummary = "Descargado",
            offlinePacksWord = "paquetes",
            interactiveSubtitles = "Subtítulos interactivos",
            chunkedAudio = "Por partes",
            subtitlesHiddenHint = "Subtítulos ocultos — prueba tu oído.",
            matchingMovieScenes = "Escenas de película para tu lección",
            matchedWordsLabel = "Palabras escuchadas",
            watch = "Ver",
            openScene = "Abrir escena",
            exampleWords = "Palabras de ejemplo",
            group = "Grupo",
            globalLeagueOptional = "Liga global (opcional)",
            guestLeagueDesc = "Todas las recompensas están abiertas en modo invitado. Inicia sesión con Google para el ranking.",
            skillAnalytics = "Análisis de habilidades",
            completedSummary = "Completados",
            subLessonsShort = "sub-lecciones",
            memoryWordsShort = "palabras en memoria",
            aiChatSummaryTitle = "Resumen del chat IA",
            mistakesAndCorrections = "Errores y correcciones:",
            newWordsLabel = "Palabras nuevas:",
            recommendationLabel = "Recomendación",
            contextualReading = "Lectura y escucha en contexto",
            vocabularyComplete = "¡Vocabulario completado!",
            matchingComplete = "Emparejamiento terminado",
            noGrammarRuleAdded = "Aún no hay regla de gramática para este capítulo.",
            noSceneFound = "No se encontró escena para este capítulo.",
            notEnoughWords = "Aún no hay suficientes palabras en este tema.",
            checkpointLabel = "Punto de control",
            subDual = "Original + Traducción",
            subOriginalOnly = "Solo original",
            subHidden = "Ocultos",
            skillVocabulary = "Vocabulario",
            skillGrammar = "Gramática",
            skillListening = "Escucha",
            skillReading = "Lectura",
            skillSpeaking = "Habla",
            skillWriting = "Escritura",
            searchPlaceholder = "Buscar...",
            openWordLabel = "Abierto",
            openBadge = "ABRIR"
        )

        UiLanguage.IT -> CommonUiLabels(
            alphabet = "Alfabeto",
            rules = "Regole",
            lessons = "Lezioni",
            words = "parole",
            wordSingular = "parola",
            sentences = "Frasi",
            sentenceSingular = "frase",
            practice = "Pratica",
            courses = "Corsi",
            addCourse = "Aggiungi corso",
            selectLevels = "Scegli livelli",
            all = "Tutti",
            allLevels = "Tutti i livelli",
            allLevelsMixed = "Tutti i livelli (Misto)",
            allLevelsOpen = "Tutti aperti",
            levels = "Livelli",
            chapters = "Capitoli",
            chapter = "Capitolo",
            start = "Inizia",
            close = "Chiudi",
            open = "Apri",
            back = "Indietro",
            continueBtn = "Continua",
            complete = "Completa",
            completed = "Completato",
            nextWord = "Parola successiva",
            previous = "Precedente",
            options = "Opzioni",
            addFavorite = "Aggiungi ai preferiti",
            listen = "Ascolta",
            listenNormal = "Ascolto normale",
            listenSlow = "Ascolto lento",
            pronounce = "Parla",
            pronunciationScore = "Punteggio pronuncia",
            grammarNotes = "Note di grammatica:",
            grammarExplanation = "Spiegazione grammaticale",
            grammarFormula = "FORMULA REGOLA",
            explanation = "Spiegazione",
            structure = "Struttura",
            exampleSentences = "Frasi di esempio",
            startGrammarPractice = "Avvia pratica grammaticale",
            fullCourse = "Corso completo",
            fullA1C2 = "Completo A1–C2",
            starterReady = "Base pronta",
            comingSoon = "Presto",
            active = "Attivo",
            searchWordsHint = "Cerca tutte le parole",
            backToTopics = "Torna agli argomenti",
            learningGames8 = "8 giochi di apprendimento",
            games8Short = "8 giochi",
            pickGame = "Scegli gioco",
            lessonModes = "Modalità lezione",
            aiDialogue = "Dialogo IA",
            chapterTest = "Test del capitolo",
            extraSkillDrills = "Esercizi extra",
            drillBadge = "PRATICA",
            readingBadge = "LETTURA",
            speakingBadge = "PARLATO",
            writingBadge = "SCRITTURA",
            lessonBadge = "LEZIONE",
            grammarSentenceDrill = "Frasi e Grammatica",
            tasksShort = "esercizi",
            matchMismatch = "Non corrisponde, riprova",
            pairsFound = "coppie trovate",
            allPairsFound = "Ottimo! Tutte le coppie trovate!",
            wrongAttempts = "Errori",
            pickLetterHint = "Scegli una lettera e allenati con 8 giochi",
            installFullVocab = "Scarica tutte le 12.000 parole",
            installingFullVocab = "Installazione di 12.000 parole...",
            dueForReview = "Da ripassare",
            favorites = "Preferiti",
            difficult = "Difficile",
            offlineNoneDownloaded = "Nessun livello o capitolo scaricato offline.",
            offlineDownloadedSummary = "Scaricato",
            offlinePacksWord = "pacchetti",
            interactiveSubtitles = "Sottotitoli interattivi",
            chunkedAudio = "A tratti",
            subtitlesHiddenHint = "Sottotitoli nascosti — allena l'ascolto.",
            matchingMovieScenes = "Scene di film per la tua lezione",
            matchedWordsLabel = "Parole ascoltate",
            watch = "Guarda",
            openScene = "Apri scena",
            exampleWords = "Parole di esempio",
            group = "Gruppo",
            globalLeagueOptional = "Lega globale (opzionale)",
            guestLeagueDesc = "Tutte le ricompense sono aperte in modalità ospite. Accedi con Google per la classifica.",
            skillAnalytics = "Analisi abilità",
            completedSummary = "Completati",
            subLessonsShort = "sotto-lezioni",
            memoryWordsShort = "parole in memoria",
            aiChatSummaryTitle = "Riepilogo chat IA",
            mistakesAndCorrections = "Errori e correzioni:",
            newWordsLabel = "Nuove parole:",
            recommendationLabel = "Consiglio",
            contextualReading = "Lettura e ascolto nel contesto",
            vocabularyComplete = "Vocabolario completato!",
            matchingComplete = "Abbinamento completato",
            noGrammarRuleAdded = "Nessuna regola grammaticale per questo capitolo.",
            noSceneFound = "Nessuna scena trovata per questo capitolo.",
            notEnoughWords = "Non ci sono ancora abbastanza parole.",
            checkpointLabel = "Punto di controllo",
            subDual = "Originale + Traduzione",
            subOriginalOnly = "Solo originale",
            subHidden = "Nascosti",
            skillVocabulary = "Vocabolario",
            skillGrammar = "Grammatica",
            skillListening = "Ascolto",
            skillReading = "Lettura",
            skillSpeaking = "Parlato",
            skillWriting = "Scrittura",
            searchPlaceholder = "Cerca...",
            openWordLabel = "Aperto",
            openBadge = "APRI"
        )
    }

    fun topicTitle(dbTopic: String, fallback: String, ui: UiLanguage): String = when (dbTopic) {
        "Daily Life" -> when (ui) {
            UiLanguage.AZ -> "Gündəlik həyat"
            UiLanguage.EN -> "Daily Life"
            UiLanguage.RU -> "Повседневная жизнь"
            UiLanguage.DE -> "Alltag"
            UiLanguage.TR -> "Günlük Hayat"
            UiLanguage.FR -> "Vie quotidienne"
            UiLanguage.ES -> "Vida diaria"
            UiLanguage.IT -> "Vita quotidiana"
        }
        "Food & Dining" -> when (ui) {
            UiLanguage.AZ -> "Yemək & içkilər"
            UiLanguage.EN -> "Food & Dining"
            UiLanguage.RU -> "Еда и напитки"
            UiLanguage.DE -> "Essen & Trinken"
            UiLanguage.TR -> "Yemek & İçecekler"
            UiLanguage.FR -> "Cuisine & Boissons"
            UiLanguage.ES -> "Comida y bebida"
            UiLanguage.IT -> "Cibo e bevande"
        }
        "Travel & City" -> when (ui) {
            UiLanguage.AZ -> "Səyahət & şəhər"
            UiLanguage.EN -> "Travel & City"
            UiLanguage.RU -> "Путешествия и город"
            UiLanguage.DE -> "Reisen & Stadt"
            UiLanguage.TR -> "Seyahat & Şehir"
            UiLanguage.FR -> "Voyage & Ville"
            UiLanguage.ES -> "Viajes y ciudad"
            UiLanguage.IT -> "Viaggi e città"
        }
        "Work & Career" -> when (ui) {
            UiLanguage.AZ -> "İş & karyera"
            UiLanguage.EN -> "Work & Career"
            UiLanguage.RU -> "Работа и карьера"
            UiLanguage.DE -> "Arbeit & Karriere"
            UiLanguage.TR -> "İş & Kariyer"
            UiLanguage.FR -> "Travail & Carrière"
            UiLanguage.ES -> "Trabajo y carrera"
            UiLanguage.IT -> "Lavoro e carriera"
        }
        "Education & Mind" -> when (ui) {
            UiLanguage.AZ -> "Təhsil & düşüncə"
            UiLanguage.EN -> "Education & Mind"
            UiLanguage.RU -> "Образование и ум"
            UiLanguage.DE -> "Bildung & Wissen"
            UiLanguage.TR -> "Eğitim & Düşünce"
            UiLanguage.FR -> "Éducation & Esprit"
            UiLanguage.ES -> "Educación y mente"
            UiLanguage.IT -> "Istruzione e mente"
        }
        "Health & Body" -> when (ui) {
            UiLanguage.AZ -> "Sağlamlıq & bədən"
            UiLanguage.EN -> "Health & Body"
            UiLanguage.RU -> "Здоровье и тело"
            UiLanguage.DE -> "Gesundheit & Körper"
            UiLanguage.TR -> "Sağlık & Vücut"
            UiLanguage.FR -> "Santé & Corps"
            UiLanguage.ES -> "Salud y cuerpo"
            UiLanguage.IT -> "Salute e corpo"
        }
        "Nature & Environment" -> when (ui) {
            UiLanguage.AZ -> "Təbiət & ətraf mühit"
            UiLanguage.EN -> "Nature & Environment"
            UiLanguage.RU -> "Природа и экология"
            UiLanguage.DE -> "Natur & Umwelt"
            UiLanguage.TR -> "Doğa & Çevre"
            UiLanguage.FR -> "Nature & Environnement"
            UiLanguage.ES -> "Naturaleza y entorno"
            UiLanguage.IT -> "Natura e ambiente"
        }
        "Communication" -> when (ui) {
            UiLanguage.AZ -> "Rabitə & ünsiyyət"
            UiLanguage.EN -> "Communication"
            UiLanguage.RU -> "Общение и связь"
            UiLanguage.DE -> "Kommunikation"
            UiLanguage.TR -> "İletişim"
            UiLanguage.FR -> "Communication"
            UiLanguage.ES -> "Comunicación"
            UiLanguage.IT -> "Comunicazione"
        }
        "Culture & Society" -> when (ui) {
            UiLanguage.AZ -> "Mədəniyyət & cəmiyyət"
            UiLanguage.EN -> "Culture & Society"
            UiLanguage.RU -> "Культура и общество"
            UiLanguage.DE -> "Kultur & Gesellschaft"
            UiLanguage.TR -> "Kültür & Toplum"
            UiLanguage.FR -> "Culture & Société"
            UiLanguage.ES -> "Cultura y sociedad"
            UiLanguage.IT -> "Cultura e società"
        }
        "Technology & Science" -> when (ui) {
            UiLanguage.AZ -> "Texnologiya & elm"
            UiLanguage.EN -> "Technology & Science"
            UiLanguage.RU -> "Технологии и наука"
            UiLanguage.DE -> "Technik & Wissenschaft"
            UiLanguage.TR -> "Teknoloji & Bilim"
            UiLanguage.FR -> "Technologie & Science"
            UiLanguage.ES -> "Tecnología y ciencia"
            UiLanguage.IT -> "Tecnologia e scienza"
        }
        else -> fallback
    }

    fun topicSubtitle(dbTopic: String, ui: UiLanguage): String = when (dbTopic) {
        "Daily Life" -> when (ui) {
            UiLanguage.AZ -> "İnsanlar, ev & vərdişlər"
            UiLanguage.EN -> "People, home & habits"
            UiLanguage.RU -> "Люди, дом и привычки"
            UiLanguage.DE -> "Menschen, Zuhause & Alltag"
            UiLanguage.TR -> "İnsanlar, ev & alışkanlıklar"
            UiLanguage.FR -> "Personnes, maison & habitudes"
            UiLanguage.ES -> "Personas, hogar y hábitos"
            UiLanguage.IT -> "Persone, casa e abitudini"
        }
        "Food & Dining" -> when (ui) {
            UiLanguage.AZ -> "Mətbəx, restoran & bazarlıq"
            UiLanguage.EN -> "Kitchen, dining & groceries"
            UiLanguage.RU -> "Кухня, ресторан и покупки"
            UiLanguage.DE -> "Küche, Restaurant & Einkauf"
            UiLanguage.TR -> "Mutfak, restoran & alışveriş"
            UiLanguage.FR -> "Cuisine, restaurant & courses"
            UiLanguage.ES -> "Cocina, restaurante y compras"
            UiLanguage.IT -> "Cucina, ristorante e spesa"
        }
        "Travel & City" -> when (ui) {
            UiLanguage.AZ -> "Nəqliyyat, yol & yerlər"
            UiLanguage.EN -> "Transport, routes & places"
            UiLanguage.RU -> "Транспорт, дороги и места"
            UiLanguage.DE -> "Verkehr, Wege & Orte"
            UiLanguage.TR -> "Ulaşım, yollar & yerler"
            UiLanguage.FR -> "Transport, trajets & lieux"
            UiLanguage.ES -> "Transporte, rutas y lugares"
            UiLanguage.IT -> "Trasporti, percorsi e luoghi"
        }
        "Work & Career" -> when (ui) {
            UiLanguage.AZ -> "Peşələr, ofis & biznes"
            UiLanguage.EN -> "Jobs, office & business"
            UiLanguage.RU -> "Профессии, офис и бизнес"
            UiLanguage.DE -> "Berufe, Büro & Business"
            UiLanguage.TR -> "Meslekler, ofis & iş"
            UiLanguage.FR -> "Métiers, bureau & affaires"
            UiLanguage.ES -> "Trabajos, oficina y negocios"
            UiLanguage.IT -> "Lavori, ufficio e business"
        }
        "Education & Mind" -> when (ui) {
            UiLanguage.AZ -> "Məktəb, kitab & elm"
            UiLanguage.EN -> "School, books & learning"
            UiLanguage.RU -> "Школа, книги и учёба"
            UiLanguage.DE -> "Schule, Bücher & Lernen"
            UiLanguage.TR -> "Okul, kitap & öğrenme"
            UiLanguage.FR -> "École, livres & études"
            UiLanguage.ES -> "Escuela, libros y estudio"
            UiLanguage.IT -> "Scuola, libri e studio"
        }
        "Health & Body" -> when (ui) {
            UiLanguage.AZ -> "Həkim, bədən & idman"
            UiLanguage.EN -> "Doctor, body & fitness"
            UiLanguage.RU -> "Врач, тело и спорт"
            UiLanguage.DE -> "Arzt, Körper & Sport"
            UiLanguage.TR -> "Doktor, vücut & spor"
            UiLanguage.FR -> "Médecin, corps & sport"
            UiLanguage.ES -> "Médico, cuerpo y deporte"
            UiLanguage.IT -> "Medico, corpo e sport"
        }
        "Nature & Environment" -> when (ui) {
            UiLanguage.AZ -> "Heyvanlar, bitkilər & hava"
            UiLanguage.EN -> "Animals, plants & weather"
            UiLanguage.RU -> "Животные, растения и погода"
            UiLanguage.DE -> "Tiere, Pflanzen & Wetter"
            UiLanguage.TR -> "Hayvanlar, bitkiler & hava"
            UiLanguage.FR -> "Animaux, plantes & météo"
            UiLanguage.ES -> "Animales, plantas y clima"
            UiLanguage.IT -> "Animali, piante e meteo"
        }
        "Communication" -> when (ui) {
            UiLanguage.AZ -> "Dialoq, media & mesajlar"
            UiLanguage.EN -> "Dialogue, media & messages"
            UiLanguage.RU -> "Диалог, медиа и сообщения"
            UiLanguage.DE -> "Dialog, Medien & Nachrichten"
            UiLanguage.TR -> "Diyalog, medya & mesajlar"
            UiLanguage.FR -> "Dialogue, médias & messages"
            UiLanguage.ES -> "Diálogo, medios y mensajes"
            UiLanguage.IT -> "Dialogo, media e messaggi"
        }
        "Culture & Society" -> when (ui) {
            UiLanguage.AZ -> "İncəsənət, tarix & insanlar"
            UiLanguage.EN -> "Art, history & society"
            UiLanguage.RU -> "Искусство, история и общество"
            UiLanguage.DE -> "Kunst, Geschichte & Gesellschaft"
            UiLanguage.TR -> "Sanat, tarih & toplum"
            UiLanguage.FR -> "Art, histoire & société"
            UiLanguage.ES -> "Arte, historia y sociedad"
            UiLanguage.IT -> "Arte, storia e società"
        }
        "Technology & Science" -> when (ui) {
            UiLanguage.AZ -> "Sistemlər, alətlər & kəşflər"
            UiLanguage.EN -> "Systems, tools & discoveries"
            UiLanguage.RU -> "Системы, инструменты и наука"
            UiLanguage.DE -> "Systeme, Tools & Forschung"
            UiLanguage.TR -> "Sistemler, araçlar & keşifler"
            UiLanguage.FR -> "Systèmes, outils & découvertes"
            UiLanguage.ES -> "Sistemas, herramientas y ciencia"
            UiLanguage.IT -> "Sistemi, strumenti e scoperte"
        }
        else -> when (ui) {
            UiLanguage.AZ -> "Söz ehtiyatı"
            UiLanguage.EN -> "Vocabulary"
            UiLanguage.RU -> "Словарный запас"
            UiLanguage.DE -> "Wortschatz"
            UiLanguage.TR -> "Kelime hazinesi"
            UiLanguage.FR -> "Vocabulaire"
            UiLanguage.ES -> "Vocabulario"
            UiLanguage.IT -> "Vocabolario"
        }
    }

    fun cefrTitle(code: String, ui: UiLanguage): String = when (code) {
        "A1" -> when (ui) {
            UiLanguage.AZ -> "Başlanğıc 1"
            UiLanguage.EN -> "Beginner 1"
            UiLanguage.RU -> "Начальный 1"
            UiLanguage.DE -> "Anfänger 1"
            UiLanguage.TR -> "Başlangıç 1"
            UiLanguage.FR -> "Débutant 1"
            UiLanguage.ES -> "Principiante 1"
            UiLanguage.IT -> "Principiante 1"
        }
        "A2" -> when (ui) {
            UiLanguage.AZ -> "Başlanğıc 2"
            UiLanguage.EN -> "Elementary 2"
            UiLanguage.RU -> "Начальный 2"
            UiLanguage.DE -> "Grundstufe 2"
            UiLanguage.TR -> "Temel 2"
            UiLanguage.FR -> "Élémentaire 2"
            UiLanguage.ES -> "Básico 2"
            UiLanguage.IT -> "Elementare 2"
        }
        "B1" -> when (ui) {
            UiLanguage.AZ -> "Orta 1"
            UiLanguage.EN -> "Intermediate 1"
            UiLanguage.RU -> "Средний 1"
            UiLanguage.DE -> "Mittelstufe 1"
            UiLanguage.TR -> "Orta 1"
            UiLanguage.FR -> "Intermédiaire 1"
            UiLanguage.ES -> "Intermedio 1"
            UiLanguage.IT -> "Intermedio 1"
        }
        "B2" -> when (ui) {
            UiLanguage.AZ -> "Orta 2"
            UiLanguage.EN -> "Upper-Int 2"
            UiLanguage.RU -> "Средний 2"
            UiLanguage.DE -> "Mittelstufe 2"
            UiLanguage.TR -> "Orta Üstü 2"
            UiLanguage.FR -> "Avancé 1"
            UiLanguage.ES -> "Intermedio Alto"
            UiLanguage.IT -> "Intermedio Alto"
        }
        "C1" -> when (ui) {
            UiLanguage.AZ -> "Yüksək 1"
            UiLanguage.EN -> "Advanced 1"
            UiLanguage.RU -> "Продвинутый"
            UiLanguage.DE -> "Fortgeschritten"
            UiLanguage.TR -> "İleri 1"
            UiLanguage.FR -> "Confirmé"
            UiLanguage.ES -> "Avanzado"
            UiLanguage.IT -> "Avanzato"
        }
        "C2" -> when (ui) {
            UiLanguage.AZ -> "Ekspert"
            UiLanguage.EN -> "Mastery"
            UiLanguage.RU -> "Свободный"
            UiLanguage.DE -> "Meisterschaft"
            UiLanguage.TR -> "Uzman"
            UiLanguage.FR -> "Maîtrise"
            UiLanguage.ES -> "Maestría"
            UiLanguage.IT -> "Padronanza"
        }
        else -> code
    }

    fun gameModeTitle(modeId: String, ui: UiLanguage): String = when (modeId) {
        "flashcards" -> labels(ui).skillVocabulary
        "choose_word" -> when (ui) {
            UiLanguage.AZ -> "Sözü seç"
            UiLanguage.EN -> "Pick the word"
            UiLanguage.RU -> "Выбери слово"
            UiLanguage.DE -> "Wort wählen"
            UiLanguage.TR -> "Kelimeyi seç"
            UiLanguage.FR -> "Choisir le mot"
            UiLanguage.ES -> "Elegir palabra"
            UiLanguage.IT -> "Scegli parola"
        }
        "listen_select" -> when (ui) {
            UiLanguage.AZ -> "Dinlə & seç"
            UiLanguage.EN -> "Listen & pick"
            UiLanguage.RU -> "Слушай и выбери"
            UiLanguage.DE -> "Hören & wählen"
            UiLanguage.TR -> "Dinle & seç"
            UiLanguage.FR -> "Écouter & choisir"
            UiLanguage.ES -> "Escucha y elige"
            UiLanguage.IT -> "Ascolta e scegli"
        }
        "find_visual" -> when (ui) {
            UiLanguage.AZ -> "Şəkli tap"
            UiLanguage.EN -> "Find visual"
            UiLanguage.RU -> "Найди образ"
            UiLanguage.DE -> "Bild finden"
            UiLanguage.TR -> "Görseli bul"
            UiLanguage.FR -> "Trouver l'image"
            UiLanguage.ES -> "Buscar imagen"
            UiLanguage.IT -> "Trova immagine"
        }
        "match_pairs" -> when (ui) {
            UiLanguage.AZ -> "Sözləri uyğunlaşdır"
            UiLanguage.EN -> "Match pairs"
            UiLanguage.RU -> "Сопоставь пары"
            UiLanguage.DE -> "Paare zuordnen"
            UiLanguage.TR -> "Eşleştir"
            UiLanguage.FR -> "Associer les paires"
            UiLanguage.ES -> "Emparejar"
            UiLanguage.IT -> "Abbina coppie"
        }
        "complete_word" -> when (ui) {
            UiLanguage.AZ -> "Sözü tamamla"
            UiLanguage.EN -> "Complete word"
            UiLanguage.RU -> "Дополни слово"
            UiLanguage.DE -> "Wort ergänzen"
            UiLanguage.TR -> "Kelimeyi tamamla"
            UiLanguage.FR -> "Compléter le mot"
            UiLanguage.ES -> "Completar palabra"
            UiLanguage.IT -> "Completa parola"
        }
        "listen_write" -> when (ui) {
            UiLanguage.AZ -> "Dinlə & yaz"
            UiLanguage.EN -> "Listen & write"
            UiLanguage.RU -> "Слушай и пиши"
            UiLanguage.DE -> "Hören & schreiben"
            UiLanguage.TR -> "Dinle & yaz"
            UiLanguage.FR -> "Écouter & écrire"
            UiLanguage.ES -> "Escucha y escribe"
            UiLanguage.IT -> "Ascolta e scrivi"
        }
        "mixed_game" -> when (ui) {
            UiLanguage.AZ -> "Qarışıq oyun"
            UiLanguage.EN -> "Mixed quiz"
            UiLanguage.RU -> "Смешанная игра"
            UiLanguage.DE -> "Gemischtes Spiel"
            UiLanguage.TR -> "Karışık oyun"
            UiLanguage.FR -> "Jeu mixte"
            UiLanguage.ES -> "Juego mixto"
            UiLanguage.IT -> "Gioco misto"
        }
        "crossword" -> when (ui) {
            UiLanguage.AZ -> "Krossvord"
            UiLanguage.EN -> "Crossword"
            UiLanguage.RU -> "Кроссворд"
            UiLanguage.DE -> "Kreuzworträtsel"
            UiLanguage.TR -> "Bulmaca"
            UiLanguage.FR -> "Mots croisés"
            UiLanguage.ES -> "Crucigrama"
            UiLanguage.IT -> "Cruciverba"
        }
        "grammar" -> labels(ui).skillGrammar
        "video_scene" -> when (ui) {
            UiLanguage.AZ -> "Film & Video"
            UiLanguage.EN -> "Movie & Video"
            UiLanguage.RU -> "Фильмы и видео"
            UiLanguage.DE -> "Film & Video"
            UiLanguage.TR -> "Film & Video"
            UiLanguage.FR -> "Film & Vidéo"
            UiLanguage.ES -> "Cine y Vídeo"
            UiLanguage.IT -> "Film & Video"
        }
        else -> modeId
    }

    fun hubReviewMistakesLabel(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Təkrarla"
        UiLanguage.EN -> "Review"
        UiLanguage.RU -> "Повторить"
        UiLanguage.DE -> "Wiederholen"
        UiLanguage.TR -> "Tekrarla"
        UiLanguage.FR -> "Réviser"
        UiLanguage.ES -> "Repasar"
        UiLanguage.IT -> "Ripassa"
    }

    fun hubNoMistakesLabel(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Səhv yoxdur"
        UiLanguage.EN -> "No mistakes"
        UiLanguage.RU -> "Ошибок нет"
        UiLanguage.DE -> "Keine Fehler"
        UiLanguage.TR -> "Hata yok"
        UiLanguage.FR -> "Aucune erreur"
        UiLanguage.ES -> "Sin errores"
        UiLanguage.IT -> "Nessun errore"
    }

    fun hubWordsCountLabel(count: Int, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "$count söz"
        UiLanguage.EN -> if (count == 1) "1 word" else "$count words"
        UiLanguage.RU -> "$count слов"
        UiLanguage.DE -> if (count == 1) "1 Wort" else "$count Wörter"
        UiLanguage.TR -> "$count kelime"
        UiLanguage.FR -> if (count == 1) "1 mot" else "$count mots"
        UiLanguage.ES -> if (count == 1) "1 palabra" else "$count palabras"
        UiLanguage.IT -> if (count == 1) "1 parola" else "$count parole"
    }

    fun hubQuickQuizLabel(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Sürətli quiz"
        UiLanguage.EN -> "Quick quiz"
        UiLanguage.RU -> "Быстрый квиз"
        UiLanguage.DE -> "Schnell-Quiz"
        UiLanguage.TR -> "Hızlı quiz"
        UiLanguage.FR -> "Quiz rapide"
        UiLanguage.ES -> "Quiz rápido"
        UiLanguage.IT -> "Quiz rapido"
    }

    fun hubQuestionsCountLabel(count: Int, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "$count sual"
        UiLanguage.EN -> "$count Qs"
        UiLanguage.RU -> "$count вопр."
        UiLanguage.DE -> "$count Fr."
        UiLanguage.TR -> "$count soru"
        UiLanguage.FR -> "$count Q"
        UiLanguage.ES -> "$count preg."
        UiLanguage.IT -> "$count dom."
    }

    fun leagueTitle(code: String, ui: UiLanguage): String = when (code.lowercase()) {
        "bronze" -> when (ui) {
            UiLanguage.AZ -> "Bürünc Liqa"
            UiLanguage.EN -> "Bronze League"
            UiLanguage.RU -> "Бронзовая лига"
            UiLanguage.DE -> "Bronze-Liga"
            UiLanguage.TR -> "Bronz Lig"
            UiLanguage.FR -> "Ligue Bronze"
            UiLanguage.ES -> "Liga Bronce"
            UiLanguage.IT -> "Lega Bronzo"
        }
        "silver" -> when (ui) {
            UiLanguage.AZ -> "Gümüş Liqa"
            UiLanguage.EN -> "Silver League"
            UiLanguage.RU -> "Серебряная лига"
            UiLanguage.DE -> "Silber-Liga"
            UiLanguage.TR -> "Gümüş Lig"
            UiLanguage.FR -> "Ligue Argent"
            UiLanguage.ES -> "Liga Plata"
            UiLanguage.IT -> "Lega Argento"
        }
        "gold" -> when (ui) {
            UiLanguage.AZ -> "Qızıl Liqa"
            UiLanguage.EN -> "Gold League"
            UiLanguage.RU -> "Золотая лига"
            UiLanguage.DE -> "Gold-Liga"
            UiLanguage.TR -> "Altın Lig"
            UiLanguage.FR -> "Ligue Or"
            UiLanguage.ES -> "Liga Oro"
            UiLanguage.IT -> "Lega Oro"
        }
        "diamond" -> when (ui) {
            UiLanguage.AZ -> "Almaz Liqa"
            UiLanguage.EN -> "Diamond League"
            UiLanguage.RU -> "Алмазная лига"
            UiLanguage.DE -> "Diamant-Liga"
            UiLanguage.TR -> "Elmas Lig"
            UiLanguage.FR -> "Ligue Diamant"
            UiLanguage.ES -> "Liga Diamante"
            UiLanguage.IT -> "Lega Diamante"
        }
        else -> code
    }

    fun sceneSourceLabel(name: String, ui: UiLanguage): String = when (name) {
        "FILM" -> when (ui) {
            UiLanguage.AZ -> "Film səhnəsi"
            UiLanguage.EN -> "Movie scene"
            UiLanguage.RU -> "Сцена из фильма"
            UiLanguage.DE -> "Filmszene"
            UiLanguage.TR -> "Film sahnesi"
            UiLanguage.FR -> "Scène de film"
            UiLanguage.ES -> "Escena de película"
            UiLanguage.IT -> "Scena di film"
        }
        "SERIES" -> when (ui) {
            UiLanguage.AZ -> "Serial səhnəsi"
            UiLanguage.EN -> "TV series"
            UiLanguage.RU -> "Сериал"
            UiLanguage.DE -> "Serie"
            UiLanguage.TR -> "Dizi sahnesi"
            UiLanguage.FR -> "Série TV"
            UiLanguage.ES -> "Serie de TV"
            UiLanguage.IT -> "Serie TV"
        }
        "ANIMATION" -> when (ui) {
            UiLanguage.AZ -> "Cizgi film səhnəsi"
            UiLanguage.EN -> "Animation"
            UiLanguage.RU -> "Анимация"
            UiLanguage.DE -> "Animation"
            UiLanguage.TR -> "Animasyon"
            UiLanguage.FR -> "Animation"
            UiLanguage.ES -> "Animación"
            UiLanguage.IT -> "Animazione"
        }
        "REAL_DIALOGUE" -> when (ui) {
            UiLanguage.AZ -> "Real dialoq"
            UiLanguage.EN -> "Real dialogue"
            UiLanguage.RU -> "Живой диалог"
            UiLanguage.DE -> "Echter Dialog"
            UiLanguage.TR -> "Gerçek diyalog"
            UiLanguage.FR -> "Dialogue réel"
            UiLanguage.ES -> "Diálogo real"
            UiLanguage.IT -> "Dialogo reale"
        }
        else -> name
    }

    fun sceneSpeedLabel(name: String, ui: UiLanguage): String = when (name) {
        "SLOW" -> when (ui) {
            UiLanguage.AZ -> "Yavaş & aydın"
            UiLanguage.EN -> "Slow & clear"
            UiLanguage.RU -> "Медленно и чётко"
            UiLanguage.DE -> "Langsam & klar"
            UiLanguage.TR -> "Yavaş ve net"
            UiLanguage.FR -> "Lent et clair"
            UiLanguage.ES -> "Lento y claro"
            UiLanguage.IT -> "Lento e chiaro"
        }
        "MEDIUM" -> when (ui) {
            UiLanguage.AZ -> "Orta sürət"
            UiLanguage.EN -> "Medium speed"
            UiLanguage.RU -> "Средний темп"
            UiLanguage.DE -> "Mittleres Tempo"
            UiLanguage.TR -> "Orta hız"
            UiLanguage.FR -> "Vitesse moyenne"
            UiLanguage.ES -> "Velocidad media"
            UiLanguage.IT -> "Velocità media"
        }
        "NATIVE" -> when (ui) {
            UiLanguage.AZ -> "Təbii sürət"
            UiLanguage.EN -> "Native speed"
            UiLanguage.RU -> "Естественный темп"
            UiLanguage.DE -> "Natürliches Tempo"
            UiLanguage.TR -> "Doğal hız"
            UiLanguage.FR -> "Vitesse naturelle"
            UiLanguage.ES -> "Velocidad natural"
            UiLanguage.IT -> "Velocità naturale"
        }
        else -> name
    }

    fun skillLabel(key: String, ui: UiLanguage): String {
        val l = labels(ui)
        return when (key) {
            "vocabulary" -> l.skillVocabulary
            "grammar" -> l.skillGrammar
            "listening" -> l.skillListening
            "reading" -> l.skillReading
            "speaking" -> l.skillSpeaking
            "writing" -> l.skillWriting
            else -> key
        }
    }

    fun promptChooseWord(translation: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "\"$translation\" qarşılığını seçin:"
        UiLanguage.EN -> "Select the match for \"$translation\":"
        UiLanguage.RU -> "Выберите перевод для «$translation»:"
        UiLanguage.DE -> "Wähle die Übersetzung für „$translation“:"
        UiLanguage.TR -> "\"$translation\" karşılığını seçin:"
        UiLanguage.FR -> "Choisissez la traduction de « $translation » :"
        UiLanguage.ES -> "Elige la traducción de \"$translation\":"
        UiLanguage.IT -> "Scegli la traduzione di \"$translation\":"
    }

    fun promptListenSelect(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Dinləyin və düzgün mənanı seçin:"
        UiLanguage.EN -> "Listen and pick the correct meaning:"
        UiLanguage.RU -> "Прослушайте и выберите верное значение:"
        UiLanguage.DE -> "Hör zu und wähle die richtige Bedeutung:"
        UiLanguage.TR -> "Dinleyin ve doğru anlamı seçin:"
        UiLanguage.FR -> "Écoutez et choisissez le bon sens :"
        UiLanguage.ES -> "Escucha y elige el significado correcto:"
        UiLanguage.IT -> "Ascolta e scegli il significato corretto:"
    }

    fun promptFindVisual(emoji: String, topicTitle: String, word: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "$emoji $topicTitle: \"$word\" nə deməkdir?"
        UiLanguage.EN -> "$emoji $topicTitle: What does \"$word\" mean?"
        UiLanguage.RU -> "$emoji $topicTitle: Что значит «$word»?"
        UiLanguage.DE -> "$emoji $topicTitle: Was bedeutet „$word“?"
        UiLanguage.TR -> "$emoji $topicTitle: \"$word\" ne demek?"
        UiLanguage.FR -> "$emoji $topicTitle : Que signifie « $word » ?"
        UiLanguage.ES -> "$emoji $topicTitle: ¿Qué significa \"$word\"?"
        UiLanguage.IT -> "$emoji $topicTitle: Cosa significa \"$word\"?"
    }

    fun promptCompleteWord(masked: String, translation: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Sözü tamamlayın ($masked) — \"$translation\""
        UiLanguage.EN -> "Complete the word ($masked) — \"$translation\""
        UiLanguage.RU -> "Дополните слово ($masked) — «$translation»"
        UiLanguage.DE -> "Ergänze das Wort ($masked) — „$translation“"
        UiLanguage.TR -> "Kelimeyi tamamlayın ($masked) — \"$translation\""
        UiLanguage.FR -> "Complétez le mot ($masked) — « $translation »"
        UiLanguage.ES -> "Completa la palabra ($masked) — \"$translation\""
        UiLanguage.IT -> "Completa la parola ($masked) — \"$translation\""
    }

    fun promptCompleteWordShort(masked: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Sözü tamamlayın: $masked"
        UiLanguage.EN -> "Complete the word: $masked"
        UiLanguage.RU -> "Дополните слово: $masked"
        UiLanguage.DE -> "Ergänze das Wort: $masked"
        UiLanguage.TR -> "Kelimeyi tamamlayın: $masked"
        UiLanguage.FR -> "Complétez le mot : $masked"
        UiLanguage.ES -> "Completa la palabra: $masked"
        UiLanguage.IT -> "Completa la parola: $masked"
    }

    fun promptListenWrite(translation: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Dinləyin və eşitdiyinizi yazın ($translation)"
        UiLanguage.EN -> "Listen and write what you hear ($translation)"
        UiLanguage.RU -> "Прослушайте и напишите услышанное ($translation)"
        UiLanguage.DE -> "Hör zu und schreibe, was du hörst ($translation)"
        UiLanguage.TR -> "Dinleyin ve duyduğunuzu yazın ($translation)"
        UiLanguage.FR -> "Écoutez et écrivez ce que vous entendez ($translation)"
        UiLanguage.ES -> "Escucha y escribe lo que oyes ($translation)"
        UiLanguage.IT -> "Ascolta e scrivi ciò che senti ($translation)"
    }

    fun promptMeaningOf(word: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "\"$word\" sözünün mənası:"
        UiLanguage.EN -> "Meaning of \"$word\":"
        UiLanguage.RU -> "Значение слова «$word»:"
        UiLanguage.DE -> "Bedeutung von „$word“:"
        UiLanguage.TR -> "\"$word\" kelimesinin anlamı:"
        UiLanguage.FR -> "Sens de « $word » :"
        UiLanguage.ES -> "Significado de \"$word\":"
        UiLanguage.IT -> "Significato di \"$word\":"
    }

    fun allUiMap(value: String): Map<UiLanguage, String> =
        UiLanguage.entries.associateWith { value }

    fun localizePartOfSpeech(raw: String, ui: UiLanguage): String {
        val key = raw.trim().lowercase()
        return when (key) {
            "isim", "noun" -> when (ui) {
                UiLanguage.AZ -> "isim"
                UiLanguage.EN -> "noun"
                UiLanguage.RU -> "сущ."
                UiLanguage.DE -> "Nomen"
                UiLanguage.TR -> "isim"
                UiLanguage.FR -> "nom"
                UiLanguage.ES -> "sust."
                UiLanguage.IT -> "sost."
            }
            "fel", "verb" -> when (ui) {
                UiLanguage.AZ -> "fel"
                UiLanguage.EN -> "verb"
                UiLanguage.RU -> "глаг."
                UiLanguage.DE -> "Verb"
                UiLanguage.TR -> "fiil"
                UiLanguage.FR -> "verbe"
                UiLanguage.ES -> "verbo"
                UiLanguage.IT -> "verbo"
            }
            "sifət", "adj", "adjective" -> when (ui) {
                UiLanguage.AZ -> "sifət"
                UiLanguage.EN -> "adj."
                UiLanguage.RU -> "прил."
                UiLanguage.DE -> "Adj."
                UiLanguage.TR -> "sıfat"
                UiLanguage.FR -> "adj."
                UiLanguage.ES -> "adj."
                UiLanguage.IT -> "agg."
            }
            "zərf", "adv", "adverb" -> when (ui) {
                UiLanguage.AZ -> "zərf"
                UiLanguage.EN -> "adverb"
                UiLanguage.RU -> "нареч."
                UiLanguage.DE -> "Adverb"
                UiLanguage.TR -> "zarf"
                UiLanguage.FR -> "adv."
                UiLanguage.ES -> "adv."
                UiLanguage.IT -> "avv."
            }
            "ifadə", "phrase", "expression" -> when (ui) {
                UiLanguage.AZ -> "ifadə"
                UiLanguage.EN -> "phrase"
                UiLanguage.RU -> "фраза"
                UiLanguage.DE -> "Ausdruck"
                UiLanguage.TR -> "ifade"
                UiLanguage.FR -> "expression"
                UiLanguage.ES -> "frase"
                UiLanguage.IT -> "frase"
            }
            "sual", "question" -> when (ui) {
                UiLanguage.AZ -> "sual"
                UiLanguage.EN -> "question"
                UiLanguage.RU -> "вопрос"
                UiLanguage.DE -> "Frage"
                UiLanguage.TR -> "soru"
                UiLanguage.FR -> "question"
                UiLanguage.ES -> "pregunta"
                UiLanguage.IT -> "domanda"
            }
            "əvəzlik", "pronoun" -> when (ui) {
                UiLanguage.AZ -> "əvəzlik"
                UiLanguage.EN -> "pronoun"
                UiLanguage.RU -> "мест."
                UiLanguage.DE -> "Pronomen"
                UiLanguage.TR -> "zamir"
                UiLanguage.FR -> "pronom"
                UiLanguage.ES -> "pronombre"
                UiLanguage.IT -> "pronome"
            }
            "say", "number", "numeral" -> when (ui) {
                UiLanguage.AZ -> "say"
                UiLanguage.EN -> "number"
                UiLanguage.RU -> "числ."
                UiLanguage.DE -> "Zahl"
                UiLanguage.TR -> "sayı"
                UiLanguage.FR -> "nombre"
                UiLanguage.ES -> "número"
                UiLanguage.IT -> "numero"
            }
            "bağlayıcı", "conjunction" -> when (ui) {
                UiLanguage.AZ -> "bağlayıcı"
                UiLanguage.EN -> "conjunction"
                UiLanguage.RU -> "союз"
                UiLanguage.DE -> "Konj."
                UiLanguage.TR -> "bağlaç"
                UiLanguage.FR -> "conj."
                UiLanguage.ES -> "conj."
                UiLanguage.IT -> "cong."
            }
            "qoşma", "preposition", "prep" -> when (ui) {
                UiLanguage.AZ -> "qoşma"
                UiLanguage.EN -> "prep."
                UiLanguage.RU -> "предлог"
                UiLanguage.DE -> "Präp."
                UiLanguage.TR -> "edat"
                UiLanguage.FR -> "prép."
                UiLanguage.ES -> "prep."
                UiLanguage.IT -> "prep."
            }
            else -> raw
        }
    }

    fun weakTopicsTitle(cefrCode: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Zəif Mövzuların Təkrarı ($cefrCode)"
        UiLanguage.EN -> "Weak Topics Review ($cefrCode)"
        UiLanguage.RU -> "Повторение слабых тем ($cefrCode)"
        UiLanguage.DE -> "Schwache Themen üben ($cefrCode)"
        UiLanguage.TR -> "Zayıf Konuları Tekrarla ($cefrCode)"
        UiLanguage.FR -> "Révision des points faibles ($cefrCode)"
        UiLanguage.ES -> "Repaso de temas débiles ($cefrCode)"
        UiLanguage.IT -> "Ripasso argomenti deboli ($cefrCode)"
    }

    fun gameCompletedToast(correct: Int, total: Int, xp: Int, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Oyun tamamlandı! $correct/$total (+$xp XP)"
        UiLanguage.EN -> "Game completed! $correct/$total (+$xp XP)"
        UiLanguage.RU -> "Игра завершена! $correct/$total (+$xp XP)"
        UiLanguage.DE -> "Spiel abgeschlossen! $correct/$total (+$xp XP)"
        UiLanguage.TR -> "Oyun tamamlandı! $correct/$total (+$xp XP)"
        UiLanguage.FR -> "Jeu terminé ! $correct/$total (+$xp XP)"
        UiLanguage.ES -> "¡Juego completado! $correct/$total (+$xp XP)"
        UiLanguage.IT -> "Gioco completato! $correct/$total (+$xp XP)"
    }

    fun checkpointResultToast(passed: Boolean, pct: Int, ui: UiLanguage): String = if (passed) {
        when (ui) {
            UiLanguage.AZ -> "Yoxlama məntəqəsi keçildi! ($pct%)"
            UiLanguage.EN -> "Checkpoint passed! ($pct%)"
            UiLanguage.RU -> "Контрольная точка пройдена! ($pct%)"
            UiLanguage.DE -> "Checkpunkt bestanden! ($pct%)"
            UiLanguage.TR -> "Kontrol noktası geçildi! ($pct%)"
            UiLanguage.FR -> "Étape validée ! ($pct%)"
            UiLanguage.ES -> "¡Punto de control superado! ($pct%)"
            UiLanguage.IT -> "Checkpoint superato! ($pct%)"
        }
    } else {
        when (ui) {
            UiLanguage.AZ -> "Yoxlama məntəqəsi: $pct% — 70%+ hədəfləyin"
            UiLanguage.EN -> "Checkpoint: $pct% — aim for 70%+"
            UiLanguage.RU -> "Контрольная точка: $pct% — цель 70%+"
            UiLanguage.DE -> "Checkpunkt: $pct% — Ziel 70%+"
            UiLanguage.TR -> "Kontrol noktası: $pct% — hedef %70+"
            UiLanguage.FR -> "Étape : $pct% — visez 70%+"
            UiLanguage.ES -> "Control: $pct% — objetivo 70%+"
            UiLanguage.IT -> "Checkpoint: $pct% — obiettivo 70%+"
        }
    }

    fun wordsNotLoadedMsg(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Bu mövzu üçün sözlər hələ yüklənməyib."
        UiLanguage.EN -> "Words for this topic are not loaded yet."
        UiLanguage.RU -> "Слова для этой темы ещё не загружены."
        UiLanguage.DE -> "Wörter für dieses Thema sind noch nicht geladen."
        UiLanguage.TR -> "Bu konu için kelimeler henüz yüklenmedi."
        UiLanguage.FR -> "Les mots de ce thème ne sont pas encore chargés."
        UiLanguage.ES -> "Las palabras de este tema aún no están cargadas."
        UiLanguage.IT -> "Le parole di questo tema non sono ancora caricate."
    }

    fun wordsStartingWithTitle(letter: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "\"$letter\" hərfi ilə sözlər"
        UiLanguage.EN -> "Words starting with \"$letter\""
        UiLanguage.RU -> "Слова на букву «$letter»"
        UiLanguage.DE -> "Wörter mit „$letter“"
        UiLanguage.TR -> "\"$letter\" harfiyle kelimeler"
        UiLanguage.FR -> "Mots commençant par « $letter »"
        UiLanguage.ES -> "Palabras con \"$letter\""
        UiLanguage.IT -> "Parole con \"$letter\""
    }

    fun noWordsForLetterMsg(letter: String, ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "\"$letter\" hərfi üçün söz tapılmadı."
        UiLanguage.EN -> "No words found for \"$letter\"."
        UiLanguage.RU -> "Слова на букву «$letter» не найдены."
        UiLanguage.DE -> "Keine Wörter für „$letter“ gefunden."
        UiLanguage.TR -> "\"$letter\" harfi için kelime bulunamadı."
        UiLanguage.FR -> "Aucun mot trouvé pour « $letter »."
        UiLanguage.ES -> "No se encontraron palabras con \"$letter\"."
        UiLanguage.IT -> "Nessuna parola trovata per \"$letter\"."
    }

    fun noExercisesYetMsg(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Hazırda tapşırıq yoxdur."
        UiLanguage.EN -> "No exercises available right now."
        UiLanguage.RU -> "Сейчас нет доступных упражнений."
        UiLanguage.DE -> "Derzeit keine Übungen verfügbar."
        UiLanguage.TR -> "Şu anda alıştırma bulunmuyor."
        UiLanguage.FR -> "Aucun exercice disponible pour le moment."
        UiLanguage.ES -> "No hay ejercicios disponibles ahora."
        UiLanguage.IT -> "Nessun esercizio disponibile al momento."
    }

    fun weakTopicsHint(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Zəif mövzular (Təkrar tövsiyə olunur):"
        UiLanguage.EN -> "Weak topics (Review recommended):"
        UiLanguage.RU -> "Слабые темы (Рекомендуем повторить):"
        UiLanguage.DE -> "Schwache Themen (Wiederholung empfohlen):"
        UiLanguage.TR -> "Zayıf konular (Tekrar önerilir):"
        UiLanguage.FR -> "Points faibles (Révision conseillée) :"
        UiLanguage.ES -> "Temas débiles (Se recomienda repasar):"
        UiLanguage.IT -> "Argomenti deboli (Ripasso consigliato):"
    }

    fun reviewWeakTopicsBtn(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Zəif mövzuları təkrarla"
        UiLanguage.EN -> "Review Weak Topics"
        UiLanguage.RU -> "Повторить слабые темы"
        UiLanguage.DE -> "Schwache Themen üben"
        UiLanguage.TR -> "Zayıf konuları tekrarla"
        UiLanguage.FR -> "Réviser les points faibles"
        UiLanguage.ES -> "Repasar temas débiles"
        UiLanguage.IT -> "Ripassa argomenti deboli"
    }

    fun lessonObjectiveLabel(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Dərsin Məqsədi"
        UiLanguage.EN -> "Lesson Objective"
        UiLanguage.RU -> "Цель урока"
        UiLanguage.DE -> "Lernziel"
        UiLanguage.TR -> "Dersin Amacı"
        UiLanguage.FR -> "Objectif de la leçon"
        UiLanguage.ES -> "Objetivo de la lección"
        UiLanguage.IT -> "Obiettivo della lezione"
    }

    fun keyWordsPronunciationLabel(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Əsas Sözlər və Tələffüz"
        UiLanguage.EN -> "Key Words & Pronunciation"
        UiLanguage.RU -> "Ключевые слова и произношение"
        UiLanguage.DE -> "Schlüsselwörter & Aussprache"
        UiLanguage.TR -> "Temel Kelimeler ve Telaffuz"
        UiLanguage.FR -> "Mots clés et prononciation"
        UiLanguage.ES -> "Palabras clave y pronunciación"
        UiLanguage.IT -> "Parole chiave e pronuncia"
    }

    fun startExercisesBtn(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Tapşırıqlara Başla"
        UiLanguage.EN -> "Start Exercises"
        UiLanguage.RU -> "Начать упражнения"
        UiLanguage.DE -> "Übungen starten"
        UiLanguage.TR -> "Alıştırmalara Başla"
        UiLanguage.FR -> "Commencer les exercices"
        UiLanguage.ES -> "Comenzar ejercicios"
        UiLanguage.IT -> "Inizia gli esercizi"
    }

    fun dictationPlaceholder(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Eşitdiyini yaz..."
        UiLanguage.EN -> "Type what you hear..."
        UiLanguage.RU -> "Напишите услышанное..."
        UiLanguage.DE -> "Schreib, was du hörst..."
        UiLanguage.TR -> "Duyduğunu yaz..."
        UiLanguage.FR -> "Écrivez ce que vous entendez..."
        UiLanguage.ES -> "Escribe lo que escuchas..."
        UiLanguage.IT -> "Scrivi ciò che senti..."
    }

    fun shortWritingPlaceholder(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Qısa cümlə yaz..."
        UiLanguage.EN -> "Write a short sentence..."
        UiLanguage.RU -> "Напишите короткое предложение..."
        UiLanguage.DE -> "Schreib einen kurzen Satz..."
        UiLanguage.TR -> "Kısa bir cümle yaz..."
        UiLanguage.FR -> "Écrivez une phrase courte..."
        UiLanguage.ES -> "Escribe una frase corta..."
        UiLanguage.IT -> "Scrivi una breve frase..."
    }
}
