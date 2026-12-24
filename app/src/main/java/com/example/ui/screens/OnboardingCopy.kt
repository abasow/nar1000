package com.example.ui.screens

import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage

/**
 * 8-language localized strings for the guided 5-question BÜLBÜL onboarding flow.
 */
data class OnboardingStrings(
    val introBubble: String,
    val whichLangBubble: String,
    val nativeLangBubble: String,
    val seeAllNativeLangs: String,
    val hideNativeLangs: String,
    val levelQuestionBubble: (String) -> String,
    val levelZero: String,
    val levelBasics: String,
    val levelSimple: String,
    val levelConfident: String,
    val levelFluent: String,
    val dailyGoalBubble: String,
    val goalRelaxed: String,
    val goalStandard: String,
    val goalSerious: String,
    val goalIntensive: String,
    val minutesShort: (Int) -> String,
    val reasonBubble: (String) -> String,
    val planReadyBubble: (Int) -> String,
    val weekWordsBubble: (Int) -> String,
    val weekWordsHighlight: (Int) -> String,
    val threeMonthsBubble: String,
    val milestone1Title: String,
    val milestone1Sub: String,
    val milestone2Title: String,
    val milestone2Sub: String,
    val milestone3Title: String,
    val milestone3Sub: String,
    val startPlaceBubble: String,
    val recommendedBadge: String,
    val startFromZeroSub: String,
    val placementSub: String,
    val courseMeta: (LearningLanguage) -> String
)

object OnboardingCopy {
    fun forLanguage(ui: UiLanguage): OnboardingStrings = when (ui) {
        UiLanguage.AZ -> OnboardingStrings(
            introBubble = "Salam! İlk dərsdən əvvəl sənə cəmi 5 qısa sualımız var!",
            whichLangBubble = "Hansı dili öyrənmək istəyirsən?",
            nativeLangBubble = "Ana dilin hansıdır?",
            seeAllNativeLangs = "Bütün interfeys dillərinə bax",
            hideNativeLangs = "Siyahını yığ",
            levelQuestionBubble = { lang -> "$lang dilini nə dərəcədə bilirsən?" },
            levelZero = "Yeniyəm — sıfırdan başlayıram",
            levelBasics = "Bir neçə əsas söz bilirəm",
            levelSimple = "Sadə cümlələr qura bilirəm",
            levelConfident = "Gündəlik mövzularda danışıram",
            levelFluent = "Əksər mövzuları sərbəst anlayıram",
            dailyGoalBubble = "Gündəlik öyrənmə hədəfin nədir?",
            goalRelaxed = "Yüngül",
            goalStandard = "Normal",
            goalSerious = "Ciddi",
            goalIntensive = "İntensiv",
            minutesShort = { "$it dəq / gün" },
            reasonBubble = { lang -> "$lang dilini nə üçün öyrənirsən?" },
            planReadyBubble = { idx ->
                when (idx) {
                    0 -> "Əladır! Sıfırdan addım-addım birlikdə başlayacağıq!"
                    1 -> "Əsas bazan var — bunu sürətlə gücləndirəcəyik!"
                    else -> "Super! Səviyyənə uyğun ağıllı plan hazırdır!"
                }
            },
            weekWordsBubble = { w -> "İlk həftədə bu cəmi $w yeni söz deməkdir!" },
            weekWordsHighlight = { w -> "$w söz" },
            threeMonthsBubble = "3 ayda əldə edə biləcəklərin:",
            milestone1Title = "Gündəlik sərbəst ünsiyyət",
            milestone1Sub = "Kafe, səyahət və tanışlıqda rahat danış",
            milestone2Title = "Geniş lüğət və tələffüz",
            milestone2Sub = "IPA izahlı kartlar və səsli məşqlər",
            milestone3Title = "Davamlı vərdiş",
            milestone3Sub = "Qısa gündəlik sessiyalarla seriyanı qoru",
            startPlaceBubble = "İndi başlamaq üçün ən yaxşı yeri seçək!",
            recommendedBadge = "Tövsiyə olunur",
            startFromZeroSub = "A1 səviyyəsindən addım-addım öyrən",
            placementSub = "Qısa testlə dəqiq CEFR səviyyəni tap",
            courseMeta = { lang -> courseSummaryAz(lang) }
        )
        UiLanguage.EN -> OnboardingStrings(
            introBubble = "Hi! Before your first lesson, we have just 5 quick questions!",
            whichLangBubble = "Which language do you want to learn?",
            nativeLangBubble = "What is your native language?",
            seeAllNativeLangs = "See all native languages",
            hideNativeLangs = "Show fewer languages",
            levelQuestionBubble = { lang -> "How well do you know $lang?" },
            levelZero = "I'm brand new to it",
            levelBasics = "I know a few basic words",
            levelSimple = "I can understand simple phrases",
            levelConfident = "I can handle everyday topics",
            levelFluent = "I'm comfortable in most situations",
            dailyGoalBubble = "What is your daily learning goal?",
            goalRelaxed = "Relaxed",
            goalStandard = "Standard",
            goalSerious = "Serious",
            goalIntensive = "Intensive",
            minutesShort = { "$it min / day" },
            reasonBubble = { lang -> "Why are you learning $lang?" },
            planReadyBubble = { idx ->
                when (idx) {
                    0 -> "Got it, we'll start from zero together!"
                    1 -> "Nice foundation — let's build on it fast!"
                    else -> "Awesome! Your personalized plan is ready!"
                }
            },
            weekWordsBubble = { w -> "That's $w new words in your very first week!" },
            weekWordsHighlight = { w -> "$w words" },
            threeMonthsBubble = "In 3 months you can achieve:",
            milestone1Title = "Speak in real situations",
            milestone1Sub = "Handle travel, cafes, and introductions easily",
            milestone2Title = "Stronger vocabulary & IPA",
            milestone2Sub = "Audio flashcards and pronunciation drills",
            milestone3Title = "Lasting daily habit",
            milestone3Sub = "Build momentum with short focused sessions",
            startPlaceBubble = "Now let's find the best place to start!",
            recommendedBadge = "Recommended",
            startFromZeroSub = "Start step-by-step from A1",
            placementSub = "Find your exact CEFR level quickly",
            courseMeta = { lang -> courseSummaryEn(lang) }
        )
        UiLanguage.RU -> OnboardingStrings(
            introBubble = "Привет! Перед первым уроком у нас всего 5 быстрых вопросов!",
            whichLangBubble = "Какой язык ты хочешь учить?",
            nativeLangBubble = "Какой твой родной язык?",
            seeAllNativeLangs = "Показать все языки интерфейса",
            hideNativeLangs = "Скрыть список",
            levelQuestionBubble = { lang -> "Как хорошо ты знаешь: $lang?" },
            levelZero = "Начинаю с самого нуля",
            levelBasics = "Знаю несколько базовых слов",
            levelSimple = "Понимаю простые фразы",
            levelConfident = "Говорю на повседневные темы",
            levelFluent = "Свободно общаюсь почти обо всём",
            dailyGoalBubble = "Какая твоя ежедневная цель?",
            goalRelaxed = "Лёгкий",
            goalStandard = "Обычный",
            goalSerious = "Серьёзный",
            goalIntensive = "Интенсив",
            minutesShort = { "$it мин / день" },
            reasonBubble = { lang -> "Зачем ты изучаешь: $lang?" },
            planReadyBubble = { idx ->
                when (idx) {
                    0 -> "Отлично, начнём с самого нуля!"
                    1 -> "Хорошая база — быстро её укрепим!"
                    else -> "Супер! Персональный план готов!"
                }
            },
            weekWordsBubble = { w -> "Это $w новых слов уже в первую неделю!" },
            weekWordsHighlight = { w -> "$w слов" },
            threeMonthsBubble = "За 3 месяца ты сможешь:",
            milestone1Title = "Уверенно общаться",
            milestone1Sub = "Путешествия, кафе и знакомства без барьеров",
            milestone2Title = "Расширить словарь и IPA",
            milestone2Sub = "Карточки с озвучкой и тренировка речи",
            milestone3Title = "Закрепить привычку",
            milestone3Sub = "Короткие ежедневные занятия и серия дней",
            startPlaceBubble = "Теперь выберем лучшее место для старта!",
            recommendedBadge = "Рекомендуем",
            startFromZeroSub = "Начать шаг за шагом с A1",
            placementSub = "Узнать точный уровень CEFR тестом",
            courseMeta = { lang -> courseSummaryRu(lang) }
        )
        UiLanguage.DE -> OnboardingStrings(
            introBubble = "Hallo! Vor deiner ersten Lektion haben wir nur 5 kurze Fragen!",
            whichLangBubble = "Welche Sprache möchtest du lernen?",
            nativeLangBubble = "Was ist deine Muttersprache?",
            seeAllNativeLangs = "Alle App-Sprachen anzeigen",
            hideNativeLangs = "Weniger anzeigen",
            levelQuestionBubble = { lang -> "Wie gut kennst du $lang?" },
            levelZero = "Ich fange komplett bei Null an",
            levelBasics = "Ich kenne ein paar Grundwörter",
            levelSimple = "Ich verstehe einfache Sätze",
            levelConfident = "Ich spreche über Alltagsthemen",
            levelFluent = "Ich bin in den meisten Situationen sicher",
            dailyGoalBubble = "Was ist dein tägliches Lernziel?",
            goalRelaxed = "Entspannt",
            goalStandard = "Standard",
            goalSerious = "Ambitioniert",
            goalIntensive = "Intensiv",
            minutesShort = { "$it Min / Tag" },
            reasonBubble = { lang -> "Warum lernst du $lang?" },
            planReadyBubble = { idx ->
                when (idx) {
                    0 -> "Alles klar, wir starten gemeinsam bei Null!"
                    1 -> "Gute Basis — darauf bauen wir schnell auf!"
                    else -> "Super! Dein persönlicher Plan steht!"
                }
            },
            weekWordsBubble = { w -> "Das sind $w neue Wörter in deiner ersten Woche!" },
            weekWordsHighlight = { w -> "$w Wörter" },
            threeMonthsBubble = "In 3 Monaten kannst du erreichen:",
            milestone1Title = "Alltagsgespräche führen",
            milestone1Sub = "Reisen, Café und Vorstellungen leicht meistern",
            milestone2Title = "Wortschatz & Aussprache",
            milestone2Sub = "IPA-Karten mit Audio und Sprechübungen",
            milestone3Title = "Starke Lerngewohnheit",
            milestone3Sub = "Mit kurzen täglichen Einheiten dranbleiben",
            startPlaceBubble = "Lass uns den besten Startpunkt finden!",
            recommendedBadge = "Empfohlen",
            startFromZeroSub = "Schritt für Schritt ab A1 starten",
            placementSub = "Genaues CEFR-Niveau per Test bestimmen",
            courseMeta = { lang -> courseSummaryDe(lang) }
        )
        UiLanguage.TR -> OnboardingStrings(
            introBubble = "Merhaba! İlk dersten önce sadece 5 kısa sorumuz var!",
            whichLangBubble = "Hangi dili öğrenmek istiyorsun?",
            nativeLangBubble = "Ana dilin hangisi?",
            seeAllNativeLangs = "Tüm arayüz dillerini gör",
            hideNativeLangs = "Listeyi gizle",
            levelQuestionBubble = { lang -> "$lang dilini ne kadar biliyorsun?" },
            levelZero = "Sıfırdan başlıyorum",
            levelBasics = "Birkaç temel kelime biliyorum",
            levelSimple = "Basit cümleler anlayabiliyorum",
            levelConfident = "Günlük konularda konuşabiliyorum",
            levelFluent = "Çoğu durumda rahat anlıyorum",
            dailyGoalBubble = "Günlük öğrenme hedefin nedir?",
            goalRelaxed = "Hafif",
            goalStandard = "Normal",
            goalSerious = "Ciddi",
            goalIntensive = "Yoğun",
            minutesShort = { "$it dk / gün" },
            reasonBubble = { lang -> "$lang dilini neden öğreniyorsun?" },
            planReadyBubble = { idx ->
                when (idx) {
                    0 -> "Harika! Birlikte sıfırdan başlıyoruz!"
                    1 -> "Güzel bir temel — hızla geliştireceğiz!"
                    else -> "Süper! Kişisel planın hazır!"
                }
            },
            weekWordsBubble = { w -> "İlk haftada tam $w yeni kelime demek!" },
            weekWordsHighlight = { w -> "$w kelime" },
            threeMonthsBubble = "3 ayda ulaşabileceklerin:",
            milestone1Title = "Günlük rahat iletişim",
            milestone1Sub = "Seyahat, kafe ve tanışmada özgüvenli konuş",
            milestone2Title = "Güçlü sözlük ve telaffuz",
            milestone2Sub = "IPA destekli kartlar ve sesli pratikler",
            milestone3Title = "Kalıcı çalışma alışkanlığı",
            milestone3Sub = "Kısa günlük derslerle serini koru",
            startPlaceBubble = "Şimdi en iyi başlangıç noktasını seçelim!",
            recommendedBadge = "Önerilen",
            startFromZeroSub = "A1 seviyesinden adım adım başla",
            placementSub = "Kısa testle CEFR seviyeni öğren",
            courseMeta = { lang -> courseSummaryTr(lang) }
        )
        UiLanguage.FR -> OnboardingStrings(
            introBubble = "Salut ! Avant votre première leçon, nous avons 5 questions rapides !",
            whichLangBubble = "Quelle langue voulez-vous apprendre ?",
            nativeLangBubble = "Quelle est votre langue maternelle ?",
            seeAllNativeLangs = "Voir toutes les langues",
            hideNativeLangs = "Réduire la liste",
            levelQuestionBubble = { lang -> "Quel est votre niveau en $lang ?" },
            levelZero = "Je pars complètement de zéro",
            levelBasics = "Je connais quelques mots de base",
            levelSimple = "Je comprends des phrases simples",
            levelConfident = "Je parle des sujets du quotidien",
            levelFluent = "Je suis à l'aise dans la plupart des cas",
            dailyGoalBubble = "Quel est votre objectif quotidien ?",
            goalRelaxed = "Léger",
            goalStandard = "Standard",
            goalSerious = "Sérieux",
            goalIntensive = "Intensif",
            minutesShort = { "$it min / jour" },
            reasonBubble = { lang -> "Pourquoi apprenez-vous $lang ?" },
            planReadyBubble = { idx -> if (idx == 0) "Parfait, on part de zéro !" else "Super ! Votre plan est prêt !" },
            weekWordsBubble = { w -> "Cela fait $w nouveaux mots la première semaine !" },
            weekWordsHighlight = { w -> "$w mots" },
            threeMonthsBubble = "En 3 mois vous pouvez :",
            milestone1Title = "Communiquer au quotidien",
            milestone1Sub = "Voyages, cafés et présentations faciles",
            milestone2Title = "Vocabulaire et prononciation",
            milestone2Sub = "Cartes audio et transcriptions IPA",
            milestone3Title = "Habitude durable",
            milestone3Sub = "Sessions courtes et série quotidienne",
            startPlaceBubble = "Trouvons le meilleur point de départ !",
            recommendedBadge = "Recommandé",
            startFromZeroSub = "Commencer étape par étape (A1)",
            placementSub = "Trouver votre niveau CEFR",
            courseMeta = { lang -> courseSummaryEn(lang) }
        )
        UiLanguage.ES -> OnboardingStrings(
            introBubble = "¡Hola! Antes de tu primera lección, tenemos 5 preguntas rápidas.",
            whichLangBubble = "¿Qué idioma quieres aprender?",
            nativeLangBubble = "¿Cuál es tu idioma nativo?",
            seeAllNativeLangs = "Ver todos los idiomas",
            hideNativeLangs = "Ocultar lista",
            levelQuestionBubble = { lang -> "¿Cuánto sabes de $lang?" },
            levelZero = "Empiezo completamente desde cero",
            levelBasics = "Conozco algunas palabras básicas",
            levelSimple = "Entiendo frases sencillas",
            levelConfident = "Hablo sobre temas cotidianos",
            levelFluent = "Me desenvuelvo en casi todo",
            dailyGoalBubble = "¿Cuál es tu meta diaria?",
            goalRelaxed = "Suave",
            goalStandard = "Normal",
            goalSerious = "Serio",
            goalIntensive = "Intensivo",
            minutesShort = { "$it min / día" },
            reasonBubble = { lang -> "¿Por qué aprendes $lang?" },
            planReadyBubble = { idx -> if (idx == 0) "¡Perfecto, empezamos desde cero!" else "¡Genial! Tu plan está listo." },
            weekWordsBubble = { w -> "¡Son $w palabras nuevas en tu primera semana!" },
            weekWordsHighlight = { w -> "$w palabras" },
            threeMonthsBubble = "En 3 meses puedes lograr:",
            milestone1Title = "Hablar en situaciones reales",
            milestone1Sub = "Viajes, cafés y presentaciones con soltura",
            milestone2Title = "Vocabulario y pronunciación",
            milestone2Sub = "Tarjetas con audio e IPA claro",
            milestone3Title = "Hábito diario constante",
            milestone3Sub = "Mantén tu racha con sesiones cortas",
            startPlaceBubble = "¡Busquemos el mejor punto de partida!",
            recommendedBadge = "Recomendado",
            startFromZeroSub = "Empezar paso a paso desde A1",
            placementSub = "Descubre tu nivel CEFR rápido",
            courseMeta = { lang -> courseSummaryEn(lang) }
        )
        UiLanguage.IT -> OnboardingStrings(
            introBubble = "Ciao! Prima della tua prima lezione, abbiamo 5 brevi domande!",
            whichLangBubble = "Quale lingua vuoi imparare?",
            nativeLangBubble = "Qual è la tua lingua madre?",
            seeAllNativeLangs = "Vedi tutte le lingue",
            hideNativeLangs = "Nascondi elenco",
            levelQuestionBubble = { lang -> "Quanto conosci $lang?" },
            levelZero = "Inizio completamente da zero",
            levelBasics = "Conosco alcune parole di base",
            levelSimple = "Capisco frasi semplici",
            levelConfident = "Parlo di argomenti quotidiani",
            levelFluent = "Me la cavo nella maggior parte dei casi",
            dailyGoalBubble = "Qual è il tuo obiettivo giornaliero?",
            goalRelaxed = "Leggero",
            goalStandard = "Standard",
            goalSerious = "Serio",
            goalIntensive = "Intensivo",
            minutesShort = { "$it min / giorno" },
            reasonBubble = { lang -> "Perché impari $lang?" },
            planReadyBubble = { idx -> if (idx == 0) "Perfetto, partiamo da zero!" else "Ottimo! Il tuo piano è pronto!" },
            weekWordsBubble = { w -> "Sono $w nuove parole nella prima settimana!" },
            weekWordsHighlight = { w -> "$w parole" },
            threeMonthsBubble = "In 3 mesi puoi raggiungere:",
            milestone1Title = "Comunicare ogni giorno",
            milestone1Sub = "Viaggi, caffè e presentazioni naturali",
            milestone2Title = "Lessico e pronuncia",
            milestone2Sub = "Schede audio con trascrizione IPA",
            milestone3Title = "Abitudine costante",
            milestone3Sub = "Sessioni brevi per mantenere la serie",
            startPlaceBubble = "Troviamo il miglior punto di partenza!",
            recommendedBadge = "Consigliato",
            startFromZeroSub = "Inizia passo dopo passo da A1",
            placementSub = "Scopri subito il tuo livello CEFR",
            courseMeta = { lang -> courseSummaryEn(lang) }
        )
    }

    private fun courseSummaryAz(lang: LearningLanguage): String = when (lang) {
        LearningLanguage.EN, LearningLanguage.RU, LearningLanguage.DE -> "A1–C2 • 12 000 söz • 175 bölmə"
        LearningLanguage.EL -> "A1–C2 • 8 510 söz • 175 bölmə"
        LearningLanguage.ES -> "A1–C2 • 12 000 söz • 175 bölmə"
        LearningLanguage.IT -> "A1–C2 • 12 000 söz • 175 bölmə"
        LearningLanguage.TR -> "A1–C2 • 11 109 söz • 175 bölmə"
        LearningLanguage.FR -> "A1–C2 • 12 000 söz • 175 bölmə"
        LearningLanguage.AR -> "A1–C2 • 11 339 söz • 175 bölmə"
    }

    private fun courseSummaryEn(lang: LearningLanguage): String = when (lang) {
        LearningLanguage.EN, LearningLanguage.RU, LearningLanguage.DE -> "A1–C2 • 12,000 words • 175 units"
        LearningLanguage.EL -> "A1–C2 • 8,510 words • 175 units"
        LearningLanguage.ES -> "A1–C2 • 12,000 words • 175 units"
        LearningLanguage.IT -> "A1–C2 • 12,000 words • 175 units"
        LearningLanguage.TR -> "A1–C2 • 11,109 words • 175 units"
        LearningLanguage.FR -> "A1–C2 • 12,000 words • 175 units"
        LearningLanguage.AR -> "A1–C2 • 11,339 words • 175 units"
    }

    private fun courseSummaryRu(lang: LearningLanguage): String = when (lang) {
        LearningLanguage.EN, LearningLanguage.RU, LearningLanguage.DE -> "A1–C2 • 12 000 слов • 175 глав"
        LearningLanguage.EL -> "A1–C2 • 8 510 слов • 175 глав"
        LearningLanguage.ES -> "A1–C2 • 12 000 слов • 175 глав"
        LearningLanguage.IT -> "A1–C2 • 12 000 слов • 175 глав"
        LearningLanguage.TR -> "A1–C2 • 11 109 слов • 175 глав"
        LearningLanguage.FR -> "A1–C2 • 12 000 слов • 175 глав"
        LearningLanguage.AR -> "A1–C2 • 11 339 слов • 175 глав"
    }

    private fun courseSummaryDe(lang: LearningLanguage): String = when (lang) {
        LearningLanguage.EN, LearningLanguage.RU, LearningLanguage.DE -> "A1–C2 • 12.000 Wörter • 175 Kapitel"
        LearningLanguage.EL -> "A1–C2 • 8.510 Wörter • 175 Kapitel"
        LearningLanguage.ES -> "A1–C2 • 12.000 Wörter • 175 Kapitel"
        LearningLanguage.IT -> "A1–C2 • 12.000 Wörter • 175 Kapitel"
        LearningLanguage.TR -> "A1–C2 • 11.109 Wörter • 175 Kapitel"
        LearningLanguage.FR -> "A1–C2 • 12.000 Wörter • 175 Kapitel"
        LearningLanguage.AR -> "A1–C2 • 11.339 Wörter • 175 Kapitel"
    }

    private fun courseSummaryTr(lang: LearningLanguage): String = when (lang) {
        LearningLanguage.EN, LearningLanguage.RU, LearningLanguage.DE -> "A1–C2 • 12.000 kelime • 175 bölüm"
        LearningLanguage.EL -> "A1–C2 • 8.510 kelime • 175 bölüm"
        LearningLanguage.ES -> "A1–C2 • 12.000 kelime • 175 bölüm"
        LearningLanguage.IT -> "A1–C2 • 12.000 kelime • 175 bölüm"
        LearningLanguage.TR -> "A1–C2 • 11.109 kelime • 175 bölüm"
        LearningLanguage.FR -> "A1–C2 • 12.000 kelime • 175 bölüm"
        LearningLanguage.AR -> "A1–C2 • 11.339 kelime • 175 bölüm"
    }
}
