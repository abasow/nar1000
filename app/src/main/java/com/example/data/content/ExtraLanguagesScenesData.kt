package com.example.data.content

import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage

/**
 * Curated A1–C2 audio-guided dialogue & movie-style scenes for Turkish, Spanish, Italian, and Greek.
 * Uses empty youtubeId so EwaScenePlayerOverlay plays crisp Edge TTS audio seamlessly both online
 * and offline (zero unverified or broken video embeds).
 */
internal object ExtraLanguagesScenesData {
    private fun w(word: String, az: String, pos: String, note: String = "") =
        word.lowercase() to SceneWordInfo(word, az, pos, note)

    private fun scene(
        id: String,
        lang: LearningLanguage,
        cefr: CefrLevel,
        titleAz: String,
        sourceTitle: String,
        type: SceneSourceType,
        speed: SceneSpeechSpeed,
        complexity: Int,
        topic: String,
        grammarTags: List<String>,
        expressions: List<String>,
        noteAz: String,
        cues: List<SceneSubtitleCue>,
        questionAz: String,
        options: List<String>,
        correct: String,
        contLine: String,
        contPromptAz: String,
        samples: List<String>
    ) = MovieSceneItem(
        id = id,
        language = lang,
        cefrLevel = cefr,
        titleAz = titleAz,
        sourceTitle = sourceTitle,
        sourceType = type,
        licenseAttribution = "Bülbül Original Audio Dialogue • Edge TTS",
        youtubeId = "",
        startSec = 0,
        endSec = cues.maxOfOrNull { it.endSec } ?: 30,
        speechSpeed = speed,
        dialogueComplexity = complexity,
        topic = topic,
        grammarTags = grammarTags,
        targetExpressions = expressions,
        situationNoteAz = noteAz,
        cues = cues,
        comprehensionQuestionAz = questionAz,
        comprehensionOptions = options,
        comprehensionCorrect = correct,
        continuationCharacterLine = contLine,
        continuationPromptAz = contPromptAz,
        sampleContinuations = samples
    )

    val turkishScenes: List<MovieSceneItem> = listOf(
        scene(
            id = "tr_scene_a1_greet",
            lang = LearningLanguage.TR,
            cefr = CefrLevel.A1,
            titleAz = "İlk tanışlıq və salamlaşma",
            sourceTitle = "İstanbul Günlüğü — Bölüm 1",
            type = SceneSourceType.SERIES,
            speed = SceneSpeechSpeed.SLOW,
            complexity = 1,
            topic = "greetings",
            grammarTags = listOf("greetings", "personal_pronouns"),
            expressions = listOf("merhaba", "günaydın", "nasılsınız", "memnun oldum", "hoşça kal"),
            noteAz = "Türk dilində rəsmi görüşlərdə 'Nasılsınız?', dostlar arasında isə 'Nasılsın?' işlədilir.",
            cues = listOf(
                SceneSubtitleCue(0, 8, "Ayşe", "Günaydın! Benim adım Ayşe. Sizin adınız ne?", "Sabahınız xeyir! Mənim adım Ayşədir. Sizin adınız nədir?",
                    mapOf(w("günaydın", "sabahınız xeyir", "ifadə"), w("adım", "adım", "isim"), w("adınız", "adınız", "isim"))),
                SceneSubtitleCue(8, 16, "Emre", "Merhaba Ayşe! Ben Emre. Tanıştığımıza çok memnun oldum.", "Salam Ayşə! Mən Əmrə. Tanış olduğumuza çox şadam.",
                    mapOf(w("merhaba", "salam", "nida"), w("tanıştığımıza", "tanış olduğumuza", "fel"), w("memnun", "məmnun / şad", "sifət"))),
                SceneSubtitleCue(16, 24, "Ayşe", "Ben de memnun oldum. Bakü'den mi geliyorsunuz?", "Mən də şadam. Bakıdanmı gəlirsiniz?",
                    mapOf(w("geliyorsunuz", "gəlirsiniz", "fel", "-iyor indiki zaman şəkilçisi")))
            ),
            questionAz = "Ayşə həmsöhbətinin haradan gəldiyini soruşur?",
            options = listOf("Bakıdan", "Ankaradan", "İzmirdən", "Bursadan"),
            correct = "Bakıdan",
            contLine = "Siz nerelisiniz ve bugün nasılsınız?",
            contPromptAz = "Öz adını, haralı olduğunu və necə olduğunu türkcə cavabla.",
            samples = listOf("Ben Bakülüyüm, teşekkür ederim, iyiyim.")
        ),
        scene(
            id = "tr_scene_a1_cafe",
            lang = LearningLanguage.TR,
            cefr = CefrLevel.A1,
            titleAz = "Kafedə çay və simit sifarişi",
            sourceTitle = "Boğazda Kahve — Sahne 2",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.SLOW,
            complexity = 1,
            topic = "cafe",
            grammarTags = listOf("polite_requests", "food"),
            expressions = listOf("bakar mısınız", "menü", "çay", "simit", "hesap lütfen"),
            noteAz = "Türkiyədə ofisiantı çağırmaq üçün ən nəzakətli ifadə 'Bakar mısınız?' qəlibidir.",
            cues = listOf(
                SceneSubtitleCue(0, 9, "Müşteri", "Affedersiniz, bakar mısınız? Menüyü alabilir miyim?", "Bağışlayın, baxarsınızmı? Menyunu ala bilərəmmi?",
                    mapOf(w("affedersiniz", "bağışlayın", "ifadə"), w("menüyü", "menyunu", "isim"), w("alabilir", "ala bilər", "fel"))),
                SceneSubtitleCue(9, 18, "Müşteri", "Bir bardak sıcak çay, bir simit ve bir şişe su istiyorum.", "Bir stəkan isti çay, bir simit və bir şüşə su istəyirəm.",
                    mapOf(w("bardak", "stəkan", "isim"), w("sıcak", "isti", "sifət"), w("istiyorum", "istəyirəm", "fel"))),
                SceneSubtitleCue(18, 27, "Garson", "Tabii efendim, hemen getiriyorum. Başka bir arzunuz var mı?", "Əlbəttə, dərhal gətirirəm. Başqa bir istəyiniz varmı?",
                    mapOf(w("hemen", "dərhal", "zərf"), w("getiriyorum", "gətirirəm", "fel")))
            ),
            questionAz = "Müştəri hansı içkiləri sifariş verir?",
            options = listOf("İsti çay və su", "Yalnız qəhvə", "Portağal şirəsi", "Ayran və kola"),
            correct = "İsti çay və su",
            contLine = "Başka bir şey ister misiniz, yoksa hesabı getireyim mi?",
            contPromptAz = "Ofisianta başqa sifarişini və ya hesabı istədiyini türkcə söylə.",
            samples = listOf("Teşekkürler, hesabı alabilir miyim lütfen?")
        ),
        scene(
            id = "tr_scene_a2_direction",
            lang = LearningLanguage.TR,
            cefr = CefrLevel.A2,
            titleAz = "Şəhərdə yol soruşmaq və metro",
            sourceTitle = "Şehirde Bir Gün",
            type = SceneSourceType.FILM,
            speed = SceneSpeechSpeed.MEDIUM,
            complexity = 2,
            topic = "travel",
            grammarTags = listOf("imperatives", "cases"),
            expressions = listOf("düz gidin", "sağa dönün", "metro istasyonu", "yakın mı"),
            noteAz = "İstiqamət göstərərkən 'düz gidin', 'sağa/sola dönün' əmr qəlibləri istifadə olunur.",
            cues = listOf(
                SceneSubtitleCue(0, 9, "Zeynep", "Pardon, en yakın metro istasyonu nerede?", "Bağışlayın, ən yaxın metro stansiyası haradadır?",
                    mapOf(w("yakın", "yaxın", "sifət"), w("nerede", "harada", "sual"))),
                SceneSubtitleCue(9, 18, "Murat", "Bu caddeden düz gidin, köşeden sağa dönün.", "Bu küçə ilə düz gedin, tinindən sağa dönün.",
                    mapOf(w("caddeden", "küçədən", "isim"), w("köşeden", "tindən", "isim"), w("dönün", "dönün", "fel"))),
                SceneSubtitleCue(18, 27, "Zeynep", "Yürüyerek yaklaşık kaç dakika sürer?", "Piyada təxminən neçə dəqiqə çəkər?",
                    mapOf(w("yürüyerek", "piyada / yeriyərək", "feli bağlama"), w("dakika", "dəqiqə", "isim")))
            ),
            questionAz = "Tinə çatanda hansı tərəfə dönmək lazımdır?",
            options = listOf("Sağa", "Sola", "Geri", "Yuxarı"),
            correct = "Sağa",
            contLine = "Metroya giderken size eşlik edeyim mi?",
            contPromptAz = "Yol göstərən şəxsə təşəkkür et və ya yardımını qəbul et.",
            samples = listOf("Çok teşekkür ederim, kendim bulabilirim.")
        ),
        scene(
            id = "tr_scene_b1_interview",
            lang = LearningLanguage.TR,
            cefr = CefrLevel.B1,
            titleAz = "İş müsahibəsi və təcrübə",
            sourceTitle = "Kariyer Sohbetleri — Bölüm 4",
            type = SceneSourceType.SERIES,
            speed = SceneSpeechSpeed.MEDIUM,
            complexity = 3,
            topic = "career_and_work",
            grammarTags = listOf("past_tense", "professional_style"),
            expressions = listOf("ekip çalışması", "deneyim", "proje", "hedef"),
            noteAz = "Müsahibədə keçmiş nailiyyətləri 'yönettim', 'tamamladım' kimi şühudi keçmiş zamanla təqdim edin.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Müdür", "Bize önceki iş deneyiminizden kısaca bahsedebilir misiniz?", "Əvvəlki iş təcrübənizdən qısaca bəhs edə bilərsinizmi?",
                    mapOf(w("önceki", "əvvəlki", "sifət"), w("deneyiminizden", "təcrübənizdən", "isim"))),
                SceneSubtitleCue(10, 20, "Aday", "Geçen yıl beş kişilik bir ekiple çalıştım ve projeyi zamanında teslim ettik.", "Keçən il beş nəfərlik komanda ilə çalışdım və layihəni vaxtında təhvil verdik.",
                    mapOf(w("ekiple", "komanda ilə", "isim"), w("zamanında", "vaxtında", "zərf"), w("teslim", "təhvil", "isim"))),
                SceneSubtitleCue(20, 30, "Müdür", "Harika! Bu pozisyon için uzun vadeli hedefiniz nedir?", "Əla! Bu vəzifə üçün uzunmüddətli hədəfiniz nədir?",
                    mapOf(w("uzun", "uzun", "sifət"), w("hedefiniz", "hədəfiniz", "isim")))
            ),
            questionAz = "Namizəd keçən il neçə nəfərlik komanda ilə çalışıb?",
            options = listOf("5 nəfərlik", "2 nəfərlik", "10 nəfərlik", "15 nəfərlik"),
            correct = "5 nəfərlik",
            contLine = "Sizce en güçlü mesleki özelliğiniz hangisi?",
            contPromptAz = "Ən güclü peşəkar keyfiyyətini türkcə izah et.",
            samples = listOf("Hızlı öğreniyorum ve ekip içinde açık iletişim kuruyorum.")
        ),
        scene(
            id = "tr_scene_b2_tech",
            lang = LearningLanguage.TR,
            cefr = CefrLevel.B2,
            titleAz = "Texnologiya və süni intellekt müzakirəsi",
            sourceTitle = "Gelecek Forumu",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.NATIVE,
            complexity = 4,
            topic = "technology_and_science",
            grammarTags = listOf("passive_voice", "connectors"),
            expressions = listOf("ancak", "sürdürülebilir", "alışkanlık", "verimli"),
            noteAz = "B2 müzakirələrində 'ancak', 'bununla birlikte' bağlayıcıları fikirləri dəqiq əlaqələndirir.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Sunucu", "Yapay zeka eğitim araçlarını kişiselleştirerek öğrenmeyi hızlandırıyor.", "Süni intellekt təhsil alətlərini fərdiləşdirərək öyrənməni sürətləndirir.",
                    mapOf(w("kişiselleştirerek", "fərdiləşdirərək", "feli bağlama"), w("hızlandırıyor", "sürətləndirir", "fel"))),
                SceneSubtitleCue(11, 22, "Dr. Kaya", "Ancak gerçek ustalık için düzenli tekrar ve sabır hâlâ belirleyicidir.", "Lakin həqiqi ustalıq üçün müntəzəm təkrar və səbir hələ də həlledicidir.",
                    mapOf(w("ustalık", "ustalıq", "isim"), w("düzenli", "müntəzəm", "sifət"), w("belirleyicidir", "həlledicidir", "sifət")))
            ),
            questionAz = "Dr. Kaya əsl ustalıq üçün nəyi həlledici sayır?",
            options = listOf("Müntəzəm təkrar və səbri", "Yalnız bir gün oxumağı", "Texnologiyanı söndürməyi", "Heç danışmamağı"),
            correct = "Müntəzəm təkrar və səbri",
            contLine = "Sizce teknoloji dikkatimizi dağıtıyor mu, yoksa destekliyor mu?",
            contPromptAz = "Öz mövqeyini əsaslandıraraq 1–2 cümləlik B2 cavabı ver.",
            samples = listOf("Bilinçli kullanıldığında teknoloji öğrenmeyi çok verimli hale getiriyor.")
        ),
        scene(
            id = "tr_scene_c1_rhetoric",
            lang = LearningLanguage.TR,
            cefr = CefrLevel.C1,
            titleAz = "Rəsmi çıxış və inandırma sənəti",
            sourceTitle = "Akademik Konuşma — C1",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.NATIVE,
            complexity = 5,
            topic = "academic_rhetoric",
            grammarTags = listOf("formal_style", "nominalization"),
            expressions = listOf("ikna", "açıklık", "kanıt", "sorumluluk"),
            noteAz = "C1 səviyyəsində rəsmi natiqlikdə 'dayanmak', 'kanıt' və 'uzlaşma' kimi akademik leksika önəm daşıyır.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Konuşmacı", "Etkili bir konuşma yüksek sese değil, açıklığa ve güvenilir kanıtlara dayanır.", "Təsirli çıxış uca səsə deyil, aydınlığa və etibarlı dəlillərə əsaslanır.",
                    mapOf(w("etkili", "təsirli", "sifət"), w("kanıtlara", "dəlillərə", "isim"), w("dayanır", "əsaslanır", "fel"))),
                SceneSubtitleCue(11, 22, "Konuşmacı", "Gerçek ikna, dinleyiciyi ortak bir çözüme davet etmekle başlar.", "Əsl inandırma dinləyicini ortaq həll yoluna dəvət etməklə başlayır.",
                    mapOf(w("ikna", "inandırma", "isim"), w("ortak", "ortaq", "sifət"), w("çözüme", "həll yoluna", "isim")))
            ),
            questionAz = "Təsirli çıxış nəyə əsaslanır?",
            options = listOf("Aydınlığa və etibarlı dəlillərə", "Yalnız uca səsə", "Uzun fasilələrə", "Mürəkkəb jarqona"),
            correct = "Aydınlığa və etibarlı dəlillərə",
            contLine = "Bir liderin toplumu ikna etmesinde en kritik unsur nedir?",
            contPromptAz = "C1 üslubunda inandırma və etimad barədə qısa şərh yaz və ya söylə.",
            samples = listOf("Şeffaflık ve somut sorumluluk almak toplumsal güveni güçlendirir.")
        )
    )

    val spanishScenes: List<MovieSceneItem> = listOf(
        scene(
            id = "es_scene_a1_greet",
            lang = LearningLanguage.ES,
            cefr = CefrLevel.A1,
            titleAz = "İlk tanışlıq və salamlaşma",
            sourceTitle = "Mañana en Madrid — Escena 1",
            type = SceneSourceType.SERIES,
            speed = SceneSpeechSpeed.SLOW,
            complexity = 1,
            topic = "greetings",
            grammarTags = listOf("ser_estar", "greetings"),
            expressions = listOf("buenos días", "cómo estás", "mucho gusto", "soy de"),
            noteAz = "İspan dilində hal-əhval üçün 'estar', mənşə bildirmək üçün isə 'ser' (soy de...) feli işlənir.",
            cues = listOf(
                SceneSubtitleCue(0, 8, "Lucía", "¡Hola! Buenos días. Me llamo Lucía. ¿Cómo estás?", "Salam! Sabahınız xeyir. Mənim adım Lusiyadır. Necəsən?",
                    mapOf(w("hola", "salam", "nida"), w("llamo", "adlanıram", "fel"), w("cómo", "necə", "sual"))),
                SceneSubtitleCue(8, 16, "Mateo", "¡Muy bien, gracias! Soy Mateo y soy de Valencia. Mucho gusto.", "Çox yaxşıyam, sağ ol! Mən Mateoyam və Valensiyadanam. Tanış olmağıma şadam.",
                    mapOf(w("bien", "yaxşı", "zərf"), w("soy", "mən -am/-əm", "fel"), w("gusto", "məmnuniyyət", "isim")))
            ),
            questionAz = "Mateo hansı şəhərdəndir?",
            options = listOf("Valensiyadan", "Madriddən", "Sevilyadan", "Bilbaodan"),
            correct = "Valensiyadan",
            contLine = "¿De dónde eres y cómo te llamas?",
            contPromptAz = "Öz adını və haralı olduğunu ispanca söylə.",
            samples = listOf("Me llamo Leyla y soy de Bakú.")
        ),
        scene(
            id = "es_scene_a1_cafe",
            lang = LearningLanguage.ES,
            cefr = CefrLevel.A1,
            titleAz = "İspan kafesində sifariş",
            sourceTitle = "Café del Sol",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.SLOW,
            complexity = 1,
            topic = "cafe",
            grammarTags = listOf("polite_requests", "food"),
            expressions = listOf("por favor", "quisiera", "la cuenta", "café con leche"),
            noteAz = "Nəzakətli sifariş üçün 'Quiero' əvəzinə 'Quisiera...' işlətmək daha təbii səslənir.",
            cues = listOf(
                SceneSubtitleCue(0, 9, "Cliente", "Disculpe, quisiera un café con leche y una tostada, por favor.", "Bağışlayın, zəhmət olmasa südlü qəhvə və tost istərdim.",
                    mapOf(w("disculpe", "bağışlayın", "ifadə"), w("quisiera", "istərdim", "fel"), w("leche", "süd", "isim"))),
                SceneSubtitleCue(9, 18, "Camarero", "¡Claro! ¿Desea un vaso de agua también?", "Əlbəttə! Bir stəkan su da istəyirsinizmi?",
                    mapOf(w("claro", "əlbəttə", "zərf"), w("agua", "su", "isim"))),
                SceneSubtitleCue(18, 27, "Cliente", "Sí, gracias. Y cuando pueda, la cuenta por favor.", "Bəli, təşəkkürlər. Mümkün olanda hesabı gətirin, zəhmət olmasa.",
                    mapOf(w("cuenta", "hesab", "isim"), w("gracias", "təşəkkür", "ifadə")))
            ),
            questionAz = "Müştəri südlü qəhvə ilə yanaşı nə istəyir?",
            options = listOf("Tost və su", "Yalnız meyvə", "Şorba", "Dondurma"),
            correct = "Tost və su",
            contLine = "¿Le gustaría pedir algo más?",
            contPromptAz = "Ofisianta başqa nə istədiyini ispanca de.",
            samples = listOf("No, gracias. La cuenta, por favor.")
        ),
        scene(
            id = "es_scene_a2_airport",
            lang = LearningLanguage.ES,
            cefr = CefrLevel.A2,
            titleAz = "Hava limanında qeydiyyat",
            sourceTitle = "Viaje a Sevilla",
            type = SceneSourceType.FILM,
            speed = SceneSpeechSpeed.MEDIUM,
            complexity = 2,
            topic = "travel",
            grammarTags = listOf("travel", "questions"),
            expressions = listOf("pasaporte", "puerta de embarque", "equipaje", "vuelo"),
            noteAz = "Səyahət dialoqlarında '¿Dónde está la puerta de embarque?' sualı çox işlənir.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Agente", "Buenos días, ¿puede mostrarme su pasaporte y su billete?", "Sabahınız xeyir, pasportunuzu və biletinizi göstərə bilərsinizmi?",
                    mapOf(w("pasaporte", "pasport", "isim"), w("billete", "bilet", "isim"))),
                SceneSubtitleCue(10, 20, "Viajero", "Aquí tiene. ¿A qué hora sale mi vuelo y cuál es la puerta?", "Buyurun. Uçuşum saat neçədə çıxır və çıxış qapısı hansıdır?",
                    mapOf(w("vuelo", "uçuş", "isim"), w("puerta", "qapı", "isim")))
            ),
            questionAz = "Sərnişin qeydiyyat əməkdaşından nəyi soruşur?",
            options = listOf("Uçuş saatını və çıxış qapısını", "Otel qiymətini", "Hava proqnozunu", "Avtobus dayanacağını"),
            correct = "Uçuş saatını və çıxış qapısını",
            contLine = "¿Lleva alguna maleta para facturar?",
            contPromptAz = "Baqajın olub-olmadığını ispanca cavabla.",
            samples = listOf("Solo llevo una mochila pequeña.")
        ),
        scene(
            id = "es_scene_b1_interview",
            lang = LearningLanguage.ES,
            cefr = CefrLevel.B1,
            titleAz = "İş müsahibəsi və məqsədlər",
            sourceTitle = "Oficina Abierta",
            type = SceneSourceType.SERIES,
            speed = SceneSpeechSpeed.MEDIUM,
            complexity = 3,
            topic = "career_and_work",
            grammarTags = listOf("preterito_indefinido", "work"),
            expressions = listOf("equipo", "proyecto", "experiencia", "plazo"),
            noteAz = "Tamamlanmış keçmiş nailiyyətləri təsvir edərkən Pretérito Indefinido ('trabajé', 'dirigí') işlənir.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Entrevistadora", "¿Cuál ha sido su mayor logro profesional hasta ahora?", "İndiyə qədər ən böyük peşəkar uğurunuz nə olub?",
                    mapOf(w("logro", "nailiyyət", "isim"), w("profesional", "peşəkar", "sifət"))),
                SceneSubtitleCue(10, 21, "Candidato", "El año pasado lideré un equipo de cinco personas y entregamos el proyecto a tiempo.", "Keçən il beş nəfərlik komandaya rəhbərlik etdim və layihəni vaxtında təhvil verdik.",
                    mapOf(w("lideré", "rəhbərlik etdim", "fel"), w("tiempo", "vaxt", "isim")))
            ),
            questionAz = "Namizəd layihəni nə vaxt təhvil verib?",
            options = listOf("Vaxtında", "İki ay gec", "Ləğv edilib", "Hələ başlamayıb"),
            correct = "Vaxtında",
            contLine = "¿Por qué quiere trabajar en nuestra empresa?",
            contPromptAz = "Bu şirkətdə işləmək istəmə səbəbini ispanca izah et.",
            samples = listOf("Me interesa crecer profesionalmente y aportar valor al equipo.")
        ),
        scene(
            id = "es_scene_b2_tech",
            lang = LearningLanguage.ES,
            cefr = CefrLevel.B2,
            titleAz = "Texnologiya və dil öyrənmə",
            sourceTitle = "Voces de Innovación",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.NATIVE,
            complexity = 4,
            topic = "technology_and_science",
            grammarTags = listOf("subjuntivo", "connectors"),
            expressions = listOf("sin embargo", "constancia", "herramienta", "fluidez"),
            noteAz = "B2 arqumentasiyasında 'sin embargo' və 'aunque' + Subjuntivo əsas bağlayıcılardır.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Locutora", "Las plataformas digitales facilitan el acceso a contenidos reales desde cualquier lugar.", "Rəqəmsal platformalar istənilən yerdən real məzmuna çıxışı asanlaşdırır.",
                    mapOf(w("facilitan", "asanlaşdırır", "fel"), w("contenidos", "məzmunlar", "isim"))),
                SceneSubtitleCue(11, 22, "Profesor", "Sin embargo, la constancia diaria sigue siendo clave para alcanzar fluidez.", "Lakin sərbəst danışığa çatmaq üçün gündəlik davamlılıq hələ də açardır.",
                    mapOf(w("constancia", "davamlılıq", "isim"), w("fluidez", "sərbəstlik", "isim")))
            ),
            questionAz = "Professor sərbəstlik üçün nəyi açar sayır?",
            options = listOf("Gündəlik davamlılığı", "Yalnız imtahandan əvvəl oxumağı", "Səssiz qalmağı", "Təsadüfi məşqi"),
            correct = "Gündəlik davamlılığı",
            contLine = "¿Cómo equilibras la tecnología con la práctica oral?",
            contPromptAz = "Texnologiya ilə danışıq məşqini necə tarazladığını ispanca yaz.",
            samples = listOf("Escucho diálogos reales y repito en voz alta cada día.")
        ),
        scene(
            id = "es_scene_c1_rhetoric",
            lang = LearningLanguage.ES,
            cefr = CefrLevel.C1,
            titleAz = "Ritorika, nüans və məsuliyyət",
            sourceTitle = "Debate Académico — C1",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.NATIVE,
            complexity = 5,
            topic = "academic_rhetoric",
            grammarTags = listOf("c1_discourse", "subjuntivo_imperfecto"),
            expressions = listOf("persuasión", "claridad", "evidencia", "diálogo"),
            noteAz = "C1 səviyyəsində rəsmi debatda arqumentin dəlil və etimadla əsaslandırılması əsasdır.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Orador", "La persuasión genuina se basa en la claridad, el matiz y la evidencia verificable.", "Əsl inandırma aydınlığa, incə nüansa və yoxlanıla bilən dəlilə əsaslanır.",
                    mapOf(w("persuasión", "inandırma", "isim"), w("matiz", "nüans", "isim"), w("evidencia", "dəlil", "isim"))),
                SceneSubtitleCue(11, 22, "Orador", "Un argumento sólido invita a la reflexión en lugar de imponer una postura.", "Güclü arqument mövqeyi zorla qəbul etdirmək əvəzinə düşünməyə dəvət edir.",
                    mapOf(w("reflexión", "düşünmə / təfəkkür", "isim"), w("postura", "mövqe", "isim")))
            ),
            questionAz = "Natiqə görə əsl inandırma nəyə söykənir?",
            options = listOf("Aydınlıq, nüans və dəlilə", "Yalnız uca səsə", "Təzyiqə", "Sadə şüarlara"),
            correct = "Aydınlıq, nüans və dəlilə",
            contLine = "¿Qué cualidad hace inolvidable a un orador?",
            contPromptAz = "C1 səviyyəsində natiqlik haqqında fikrini bildir.",
            samples = listOf("La coherencia entre las palabras y los hechos genera confianza duradera.")
        )
    )

    val italianScenes: List<MovieSceneItem> = listOf(
        scene(
            id = "it_scene_a1_greet",
            lang = LearningLanguage.IT,
            cefr = CefrLevel.A1,
            titleAz = "İlk tanışlıq və salamlaşma",
            sourceTitle = "Buongiorno Roma — Scena 1",
            type = SceneSourceType.SERIES,
            speed = SceneSpeechSpeed.SLOW,
            complexity = 1,
            topic = "greetings",
            grammarTags = listOf("essere", "greetings"),
            expressions = listOf("ciao", "buongiorno", "piacere", "come stai"),
            noteAz = "İtalyan dilində 'Ciao' həm salam, həm də sağ ol kimi səmimi ünsiyyətdə işlənir.",
            cues = listOf(
                SceneSubtitleCue(0, 8, "Giulia", "Buongiorno! Mi chiamo Giulia. Come stai oggi?", "Sabahınız xeyir! Mənim adım Culiyadır. Bu gün necəsən?",
                    mapOf(w("buongiorno", "sabahınız xeyir", "ifadə"), w("chiamo", "adlanıram", "fel"))),
                SceneSubtitleCue(8, 16, "Marco", "Ciao Giulia! Sto molto bene, grazie. Sono Marco, piacere!", "Salam Culiya! Çox yaxşıyam, sağ ol. Mən Markoyam, şadam!",
                    mapOf(w("bene", "yaxşı", "zərf"), w("piacere", "şadam", "ifadə")))
            ),
            questionAz = "Marko özünü necə hiss edir?",
            options = listOf("Çox yaxşı", "Yorğun", "Xəstə", "Kədərli"),
            correct = "Çox yaxşı",
            contLine = "Di dove sei e cosa fai oggi?",
            contPromptAz = "Haralı olduğunu italyanca de.",
            samples = listOf("Sono di Baku e oggi studio l'italiano.")
        ),
        scene(
            id = "it_scene_a1_cafe",
            lang = LearningLanguage.IT,
            cefr = CefrLevel.A1,
            titleAz = "İtalyan kafesində espresso və kruasan",
            sourceTitle = "Al Bar di Firenze",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.SLOW,
            complexity = 1,
            topic = "cafe",
            grammarTags = listOf("polite_requests", "food"),
            expressions = listOf("vorrei", "un caffè", "un cornetto", "il conto"),
            noteAz = "İtaliyada 'vorrei' (istərdim) ifadəsi bar və restoranlarda ən nəzakətli sifariş qəlibidir.",
            cues = listOf(
                SceneSubtitleCue(0, 9, "Cliente", "Buongiorno, vorrei un caffè espresso e un cornetto caldo, per favore.", "Sabahınız xeyir, bir espresso və isti kruasan istərdim, zəhmət olmasa.",
                    mapOf(w("vorrei", "istərdim", "fel"), w("cornetto", "kruasan", "isim"))),
                SceneSubtitleCue(9, 18, "Barista", "Subito! Vuole anche un bicchiere d'acqua naturale?", "Dərhal! Bir stəkan qazsız su da istəyirsinizmi?",
                    mapOf(w("subito", "dərhal", "zərf"), w("bicchiere", "stəkan", "isim")))
            ),
            questionAz = "Müştəri nə sifariş edir?",
            options = listOf("Espresso və isti kruasan", "Pitsa", "Salat", "Çay"),
            correct = "Espresso və isti kruasan",
            contLine = "Desidera qualcos'altro?",
            contPromptAz = "Baristaya cavabını italyanca de.",
            samples = listOf("Sì, un bicchiere d'acqua, grazie.")
        ),
        scene(
            id = "it_scene_a2_train",
            lang = LearningLanguage.IT,
            cefr = CefrLevel.A2,
            titleAz = "Vağzalda qatar bileti",
            sourceTitle = "In Stazione",
            type = SceneSourceType.FILM,
            speed = SceneSpeechSpeed.MEDIUM,
            complexity = 2,
            topic = "travel",
            grammarTags = listOf("travel", "time"),
            expressions = listOf("biglietto", "binario", "partenza", "andata e ritorno"),
            noteAz = "Qatarda 'andata e ritorno' gediş-dönüş bileti, 'binario' isə perron deməkdir.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Viaggiatrice", "Vorrei un biglietto di andata e ritorno per Milano, per favore.", "Milana gediş-dönüş bileti istərdim, zəhmət olmasa.",
                    mapOf(w("biglietto", "bilet", "isim"), w("ritorno", "qayıdış", "isim"))),
                SceneSubtitleCue(10, 20, "Addetto", "Il treno parte dal binario quattro alle dieci e mezzo.", "Qatar saat on yarımda dördüncü perrondan çıxır.",
                    mapOf(w("parte", "çıxır / yola düşür", "fel"), w("binario", "perron", "isim")))
            ),
            questionAz = "Qatar hansı perrondan çıxır?",
            options = listOf("Dördüncü", "Birinci", "Səkkizinci", "İkinci"),
            correct = "Dördüncü",
            contLine = "Preferisce un posto vicino al finestrino?",
            contPromptAz = "Pəncərə kənarı yeri istəyib-istəmədiyini de.",
            samples = listOf("Sì, vicino al finestrino, grazie mille.")
        ),
        scene(
            id = "it_scene_b1_interview",
            lang = LearningLanguage.IT,
            cefr = CefrLevel.B1,
            titleAz = "İş müsahibəsi və komanda işi",
            sourceTitle = "Lavoro a Milano",
            type = SceneSourceType.SERIES,
            speed = SceneSpeechSpeed.MEDIUM,
            complexity = 3,
            topic = "career_and_work",
            grammarTags = listOf("passato_prossimo", "work"),
            expressions = listOf("esperienza", "squadra", "progetto", "scadenza"),
            noteAz = "İtalyan dilində tamamlanmış iş təcrübəsi əsasən Passato Prossimo ilə ifadə olunur.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Direttrice", "Mi parli del progetto più importante che ha seguito.", "İştirak etdiyiniz ən mühüm layihədən danışın.",
                    mapOf(w("progetto", "layihə", "isim"), w("importante", "mühüm", "sifət"))),
                SceneSubtitleCue(10, 20, "Candidato", "L'anno scorso ho guidato una squadra di cinque persone rispettando tutte le scadenze.", "Keçən il beş nəfərlik komandaya rəhbərlik etdim və bütün son tarixlərə əməl etdik.",
                    mapOf(w("squadra", "komanda", "isim"), w("scadenze", "son tarixlər", "isim")))
            ),
            questionAz = "Namizəd nəyə əməl etdiyini vurğulayır?",
            options = listOf("Bütün son tarixlərə", "Yalnız büdcəyə", "Tətil qrafikinə", "Heç birinə"),
            correct = "Bütün son tarixlərə",
            contLine = "Qual è il suo punto di forza principale?",
            contPromptAz = "Güclü tərəfini italyanca söylə.",
            samples = listOf("Comunico con chiarezza e imparo velocemente.")
        ),
        scene(
            id = "it_scene_b2_tech",
            lang = LearningLanguage.IT,
            cefr = CefrLevel.B2,
            titleAz = "Rəqəmsal təhsil və davamlılıq",
            sourceTitle = "Dialoghi Moderni",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.NATIVE,
            complexity = 4,
            topic = "technology_and_science",
            grammarTags = listOf("congiuntivo", "connectors"),
            expressions = listOf("tuttavia", "costanza", "strumento", "padronanza"),
            noteAz = "B2 səviyyəsində 'tuttavia' (lakin) və 'affinché' (+ congiuntivo) fikirləri akademik səviyyəyə qaldırır.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Relatore", "Le applicazioni digitali personalizzano lo studio in base al ritmo di ciascuno.", "Rəqəmsal tətbiqlər təhsili hər kəsin ritminə uyğun fərdiləşdirir.",
                    mapOf(w("ritmo", "ritm", "isim"), w("personalizzano", "fərdiləşdirir", "fel"))),
                SceneSubtitleCue(11, 22, "Professoressa", "Tuttavia, la pratica quotidiana resta essenziale per raggiungere una vera padronanza.", "Lakin həqiqi ustalığa çatmaq üçün gündəlik məşq əsas olaraq qalır.",
                    mapOf(w("tuttavia", "lakin", "bağlayıcı"), w("padronanza", "ustalıq", "isim")))
            ),
            questionAz = "Müəlliməyə görə həqiqi ustalıq üçün nə əsasdır?",
            options = listOf("Gündəlik məşq", "Yalnız nəzəriyyə", "Tətbiqi silmək", "Nadir hallarda oxumaq"),
            correct = "Gündəlik məşq",
            contLine = "Come riesce a mantenere la costanza nello studio?",
            contPromptAz = "Gündəlik təhsil vərdişini italyanca izah et.",
            samples = listOf("Studio venti minuti ogni giorno e ascolto dialoghi autentici.")
        ),
        scene(
            id = "it_scene_c1_rhetoric",
            lang = LearningLanguage.IT,
            cefr = CefrLevel.C1,
            titleAz = "Natiqlik və məntiqli arqument",
            sourceTitle = "Forum Culturale — C1",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.NATIVE,
            complexity = 5,
            topic = "academic_rhetoric",
            grammarTags = listOf("formal_style", "nuance"),
            expressions = listOf("chiarezza", "sfumatura", "prove", "confronto"),
            noteAz = "C1 səviyyəsində 'sfumatura' (incə nüans) və 'prove' (dəlillər) üslubi dəqiqliyi təmin edir.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Oratore", "L'efficacia retorica nasce dalla chiarezza, dalla sfumatura e dal rigore delle prove.", "Ritorik təsir aydınlıqdan, nüansdan və dəlillərin dəqiqliyindən doğur.",
                    mapOf(w("chiarezza", "aydınlıq", "isim"), w("sfumatura", "nüans", "isim"), w("prove", "dəlillər", "isim"))),
                SceneSubtitleCue(11, 22, "Oratore", "Persuadere significa invitare l'ascoltatore a un confronto costruttivo.", "İnandırmaq dinləyicini konstruktiv müzakirəyə dəvət etmək deməkdir.",
                    mapOf(w("confronto", "müzakirə", "isim"), w("costruttivo", "konstruktiv", "sifət")))
            ),
            questionAz = "Natiqə görə inandırmaq nə deməkdir?",
            options = listOf("Konstruktiv müzakirəyə dəvət", "Məcburi razılıq", "Ucadan danışmaq", "Təkfikirlilik"),
            correct = "Konstruktiv müzakirəyə dəvət",
            contLine = "Cosa distingue un buon oratore da uno mediocre?",
            contPromptAz = "C1 səviyyəsində qısa fikrini italyanca ifadə et.",
            samples = listOf("La capacità di ascoltare e adattare il linguaggio al pubblico è decisiva.")
        )
    )

    val greekScenes: List<MovieSceneItem> = listOf(
        scene(
            id = "el_scene_a1_greet",
            lang = LearningLanguage.EL,
            cefr = CefrLevel.A1,
            titleAz = "İlk tanışlıq və salamlaşma",
            sourceTitle = "Καλημέρα Αθήνα — Σκηνή 1",
            type = SceneSourceType.SERIES,
            speed = SceneSpeechSpeed.SLOW,
            complexity = 1,
            topic = "greetings",
            grammarTags = listOf("greetings", "eimai"),
            expressions = listOf("γεια σου", "καλημέρα", "με λένε", "χαίρω πολύ"),
            noteAz = "Yunan dilində 'γεια σου' (səmimi) və 'γεια σας' (rəsmi/cəm) fərqinə diqqət edin.",
            cues = listOf(
                SceneSubtitleCue(0, 8, "Ελένη", "Καλημέρα! Με λένε Ελένη. Πώς σε λένε;", "Sabahınız xeyir! Mənim adım Elenidir. Sənin adın nədir?",
                    mapOf(w("καλημέρα", "sabahınız xeyir", "ifadə"), w("λένε", "adlandırırlar", "fel"))),
                SceneSubtitleCue(8, 16, "Νίκος", "Γεια σου Ελένη! Είμαι ο Νίκος. Χαίρω πολύ!", "Salam Eleni! Mən Nikosam. Tanış olmağıma çox şadam!",
                    mapOf(w("είμαι", "mən -am/-əm", "fel"), w("χαίρω", "şadam", "fel")))
            ),
            questionAz = "Oğlanın adı nədir?",
            options = listOf("Nikos", "Kostas", "Yannis", "Dimitris"),
            correct = "Nikos",
            contLine = "Από πού είσαι και πώς είσαι σήμερα;",
            contPromptAz = "Haralı olduğunu və bu gün necə olduğunu yunanca de.",
            samples = listOf("Είμαι από το Μπακού και είμαι πολύ καλά, ευχαριστώ.")
        ),
        scene(
            id = "el_scene_a1_cafe",
            lang = LearningLanguage.EL,
            cefr = CefrLevel.A1,
            titleAz = "Yunan kafesində sifariş",
            sourceTitle = "Στο Καφενείο",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.SLOW,
            complexity = 1,
            topic = "cafe",
            grammarTags = listOf("polite_requests", "food"),
            expressions = listOf("θα ήθελα", "παρακαλώ", "νερό", "λογαριασμός"),
            noteAz = "'Θα ήθελα' (istərdim) kafedə və restoranda ən nəzakətli sifariş ifadəsidir.",
            cues = listOf(
                SceneSubtitleCue(0, 9, "Πελάτης", "Συγγνώμη, θα ήθελα έναν ελληνικό καφέ και ένα ποτήρι νερό, παρακαλώ.", "Bağışlayın, bir yunan qəhvəsi və bir stəkan su istərdim, zəhmət olmasa.",
                    mapOf(w("συγγνώμη", "bağışlayın", "ifadə"), w("καφέ", "qəhvə", "isim"), w("νερό", "su", "isim"))),
                SceneSubtitleCue(9, 18, "Σερβιτόρος", "Βεβαίως! Θα θέλατε και κάτι να φάτε;", "Əlbəttə! Yeməyə də nəsə istərdinizmi?",
                    mapOf(w("βεβαίως", "əlbəttə", "zərf"), w("φάτε", "yemək", "fel")))
            ),
            questionAz = "Müştəri qəhvə ilə yanaşı nə istəyir?",
            options = listOf("Bir stəkan su", "Portağal şirəsi", "Çay", "Süd"),
            correct = "Bir stəkan su",
            contLine = "Θέλετε τον λογαριασμό τώρα;",
            contPromptAz = "Ofisianta hesabı istədiyini yunanca söylə.",
            samples = listOf("Ναι, τον λογαριασμό παρακαλώ. Ευχαριστώ!")
        ),
        scene(
            id = "el_scene_a2_direction",
            lang = LearningLanguage.EL,
            cefr = CefrLevel.A2,
            titleAz = "Şəhərdə metro və istiqamət",
            sourceTitle = "Βόλτα στη Θεσσαλονίκη",
            type = SceneSourceType.FILM,
            speed = SceneSpeechSpeed.MEDIUM,
            complexity = 2,
            topic = "travel",
            grammarTags = listOf("imperatives", "directions"),
            expressions = listOf("ευθεία", "δεξιά", "σταθμός", "κοντά"),
            noteAz = "İstiqamət verərkən 'ευθεία' (düz), 'δεξιά' (sağa), 'αριστερά' (sola) sözləri işlənir.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Τουρίστας", "Πού είναι ο πιο κοντινός σταθμός του μετρό;", "Ən yaxın metro stansiyası haradadır?",
                    mapOf(w("σταθμός", "stansiya", "isim"), w("μετρό", "metro", "isim"))),
                SceneSubtitleCue(10, 20, "Κάτοικος", "Πηγαίνετε ευθεία και στρίψτε δεξιά στη γωνία.", "Düz gedin və tindən sağa dönün.",
                    mapOf(w("ευθεία", "düz", "zərf"), w("δεξιά", "sağa", "zərf")))
            ),
            questionAz = "Tindən hara dönmək lazımdır?",
            options = listOf("Sağa", "Sola", "Geri", "Yuxarı"),
            correct = "Sağa",
            contLine = "Είναι περίπου πέντε λεπτά με τα πόδια.",
            contPromptAz = "Təşəkkürünü və başa düşdüyünü yunanca bildir.",
            samples = listOf("Ευχαριστώ πολύ, κατάλαβα!")
        ),
        scene(
            id = "el_scene_b1_interview",
            lang = LearningLanguage.EL,
            cefr = CefrLevel.B1,
            titleAz = "İş müsahibəsi və əməkdaşlıq",
            sourceTitle = "Επαγγελματικός Διάλογος",
            type = SceneSourceType.SERIES,
            speed = SceneSpeechSpeed.MEDIUM,
            complexity = 3,
            topic = "career_and_work",
            grammarTags = listOf("aoristos", "work"),
            expressions = listOf("ομάδα", "έργο", "εμπειρία", "στόχος"),
            noteAz = "Keçmiş layihələri danışarkən Yunan dilində sadə keçmiş zaman (Αόριστος) işlənir.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Διευθυντής", "Μπορείτε να μου πείτε για την προηγούμενη εμπειρία σας;", "Əvvəlki təcrübəniz barədə deyə bilərsinizmi?",
                    mapOf(w("εμπειρία", "təcrübə", "isim"), w("προηγούμενη", "əvvəlki", "sifət"))),
                SceneSubtitleCue(10, 20, "Υποψήφιος", "Πέρυσι συνεργάστηκα με μια ομάδα πέντε ατόμων και παραδώσαμε το έργο έγκαιρα.", "Keçən il beş nəfərlik komanda ilə çalışdım və layihəni vaxtında təhvil verdik.",
                    mapOf(w("ομάδα", "komanda", "isim"), w("έργο", "layihə", "isim"), w("έγκαιρα", "vaxtında", "zərf")))
            ),
            questionAz = "Namizəd layihəni necə təhvil verib?",
            options = listOf("Vaxtında", "Gecikmə ilə", "Yarımçıq", "Təxirə salınıb"),
            correct = "Vaxtında",
            contLine = "Ποιος είναι ο βασικός σας στόχος στην εταιρεία μας;",
            contPromptAz = "Əsas karyera hədəfini yunanca söylə.",
            samples = listOf("Θέλω να εξελιχθώ και να βοηθήσω την ομάδα.")
        ),
        scene(
            id = "el_scene_b2_tech",
            lang = LearningLanguage.EL,
            cefr = CefrLevel.B2,
            titleAz = "Texnologiya və dil təhsili",
            sourceTitle = "Σύγχρονες Συζητήσεις",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.NATIVE,
            complexity = 4,
            topic = "technology_and_science",
            grammarTags = listOf("passive_voice", "connectors"),
            expressions = listOf("ωστόσο", "συνέπεια", "τεχνολογία", "ευχέρεια"),
            noteAz = "B2 səviyyəsində 'ωστόσο' (lakin) və 'συνέπεια' (davamlılıq) fikirləri peşəkar bağlayır.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Παρουσιαστής", "Τα ψηφιακά εργαλεία προσαρμόζουν τη μάθηση στις ανάγκες του κάθε μαθητή.", "Rəqəmsal alətlər öyrənməni hər tələbənin ehtiyaclarına uyğunlaşdırır.",
                    mapOf(w("εργαλεία", "alətlər", "isim"), w("μάθηση", "öyrənmə", "isim"))),
                SceneSubtitleCue(11, 22, "Καθηγήτρια", "Ωστόσο, η καθημερινή συνέπεια παραμένει απαραίτητη για πραγματική ευχέρεια.", "Lakin həqiqi sərbəstlik üçün gündəlik davamlılıq vacib olaraq qalır.",
                    mapOf(w("ωστόσο", "lakin", "bağlayıcı"), w("συνέπεια", "davamlılıq", "isim"), w("ευχέρεια", "sərbəstlik", "isim")))
            ),
            questionAz = "Müəllimə sərbəstlik üçün nəyi vacib sayır?",
            options = listOf("Gündəlik davamlılığı", "Bir dəfə oxumağı", "Təkbaşına susmağı", "Yalnız imtahana baxmağı"),
            correct = "Gündəlik davamlılığı",
            contLine = "Πώς χρησιμοποιείτε την τεχνολογία για εξάσκηση;",
            contPromptAz = "Texnologiyadan necə istifadə etdiyini yunanca izah et.",
            samples = listOf("Ακούω διαλόγους κάθε μέρα και επαναλαμβάνω δυνατά.")
        ),
        scene(
            id = "el_scene_c1_rhetoric",
            lang = LearningLanguage.EL,
            cefr = CefrLevel.C1,
            titleAz = "Ritorika, aydınlıq və dialoq",
            sourceTitle = "Ακαδημαϊκός Λόγος — C1",
            type = SceneSourceType.REAL_DIALOGUE,
            speed = SceneSpeechSpeed.NATIVE,
            complexity = 5,
            topic = "academic_rhetoric",
            grammarTags = listOf("c1_discourse", "abstract_nouns"),
            expressions = listOf("σαφήνεια", "αποδείξεις", "διάλογος", "πειθώ"),
            noteAz = "C1 səviyyəsində 'σαφήνεια' (aydınlıq) və 'αποδείξεις' (dəlillər) akademik nitqin əsasıdır.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Ομιλητής", "Η ουσιαστική πειθώ στηρίζεται στη σαφήνεια, στην απόχρωση και στις τεκμηριωμένες αποδείξεις.", "Həqiqi inandırma aydınlığa, incə nüansa və əsaslandırılmış dəlillərə söykənir.",
                    mapOf(w("σαφήνεια", "aydınlıq", "isim"), w("αποδείξεις", "dəlillər", "isim"))),
                SceneSubtitleCue(11, 22, "Ομιλητής", "Ο σεβασμός και ο ανοιχτός διάλογος ενισχύουν την εμπιστοσύνη του κοινού.", "Hörmət və açıq dialoq auditoriyanın etimadını gücləndirir.",
                    mapOf(w("διάλογος", "dialoq", "isim"), w("εμπιστοσύνη", "etimad", "isim")))
            ),
            questionAz = "Auditoriyanın etimadını nə gücləndirir?",
            options = listOf("Hörmət və açıq dialoq", "Uca səs", "Müzakirəni kəsmək", "Təkrarlanan şüarlar"),
            correct = "Hörmət və açıq dialoq",
            contLine = "Τι κάνει έναν ομιλητή πραγματικά πειστικό;",
            contPromptAz = "C1 səviyyəsində qısa şərh yaz və ya söylə.",
            samples = listOf("Η ειλικρίνεια και η λογική δομή του λόγου πείθουν το κοινό.")
        )
    )

    val frenchScenes: List<MovieSceneItem> = listOf(
        scene(
            id = "fr_scene_a1_greet", lang = LearningLanguage.FR, cefr = CefrLevel.A1,
            titleAz = "İlk tanışlıq və salamlaşma", sourceTitle = "Bonjour Paris — Épisode 1",
            type = SceneSourceType.SERIES, speed = SceneSpeechSpeed.SLOW, complexity = 1,
            topic = "greetings", grammarTags = listOf("greetings", "etre"),
            expressions = listOf("bonjour", "comment allez-vous", "enchanté", "au revoir"),
            noteAz = "Rəsmi salamlaşmada 'vous', dostlar arasında 'tu' işlədilir.",
            cues = listOf(
                SceneSubtitleCue(0, 8, "Claire", "Bonjour ! Je m'appelle Claire. Et vous ?", "Salam! Mənim adım Klerdir. Bəs siz?",
                    mapOf(w("bonjour", "salam", "ifadə"), w("m'appelle", "adım", "fel"))),
                SceneSubtitleCue(8, 16, "Marc", "Enchanté Claire ! Je suis Marc, je viens de Bakou.", "Şadam Kler! Mən Markam, Bakıdan gəlirəm.",
                    mapOf(w("enchanté", "tanış olmağıma şadam", "sifət")))
            ),
            questionAz = "Mark haradan gəlir?",
            options = listOf("Bakıdan", "Parisdən", "Lyondan", "Romadan"), correct = "Bakıdan",
            contLine = "Comment allez-vous aujourd'hui ?",
            contPromptAz = "Öz adını və necə olduğunu fransızca yaz.",
            samples = listOf("Bonjour, je vais très bien, merci !")
        ),
        scene(
            id = "fr_scene_a1_cafe", lang = LearningLanguage.FR, cefr = CefrLevel.A1,
            titleAz = "Kafedə sifariş", sourceTitle = "Café de Flore — Scène 2",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.SLOW, complexity = 1,
            topic = "cafe", grammarTags = listOf("polite_requests", "articles"),
            expressions = listOf("je voudrais", "s'il vous plaît", "l'addition"),
            noteAz = "'Je voudrais' nəzakətli sifariş üçün ən geniş ifadədir.",
            cues = listOf(
                SceneSubtitleCue(0, 8, "Client", "Bonjour, je voudrais un café crème et un croissant, s'il vous plaît.", "Salam, zəhmət olmasa südlü qəhvə və kruasan istərdim.",
                    mapOf(w("voudrais", "istərdim", "fel"), w("croissant", "kruasan", "isim"))),
                SceneSubtitleCue(8, 16, "Serveur", "Avec plaisir ! Ce sera tout ?", "Məmnuniyyətlə! Başqa bir şey?",
                    mapOf(w("plaisir", "məmnuniyyət", "isim")))
            ),
            questionAz = "Müştəri nə sifariş edir?",
            options = listOf("Qəhvə və kruasan", "Çay və tort", "Şorba", "Su"), correct = "Qəhvə və kruasan",
            contLine = "Et avec ceci, souhaitez-vous un verre d'eau ?",
            contPromptAz = "Nəzakətli cavab ver.",
            samples = listOf("Oui, un verre d'eau fraîche, s'il vous plaît.")
        ),
        scene(
            id = "fr_scene_b1_work", lang = LearningLanguage.FR, cefr = CefrLevel.B1,
            titleAz = "Layihə planlaşdırılması", sourceTitle = "Équipe Créative — B1",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.MEDIUM, complexity = 3,
            topic = "career", grammarTags = listOf("passe_compose", "connectors"),
            expressions = listOf("projet", "délai", "équipe", "proposer"),
            noteAz = "İşgüzar fransız dilində 'proposer' və 'respecter le délai' çox işlənir.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Sophie", "Nous devons terminer la présentation avant vendredi.", "Təqdimatı cümə günündən əvvəl bitirməliyik.",
                    mapOf(w("présentation", "təqdimat", "isim"), w("vendredi", "cümə", "isim"))),
                SceneSubtitleCue(10, 20, "Paul", "D'accord, je prépare les graphiques dès demain matin.", "Razıyam, qrafikləri sabah səhərdən hazırlayıram.",
                    mapOf(w("graphiques", "qrafiklər", "isim")))
            ),
            questionAz = "Təqdimat nə vaxta hazır olmalıdır?",
            options = listOf("Cümə günündən əvvəl", "Gələn ay", "Sabah axşam", "Gələn il"), correct = "Cümə günündən əvvəl",
            contLine = "Quelle partie préférez-vous prendre en charge ?",
            contPromptAz = "B1 səviyyəsində qısa cavab ver.",
            samples = listOf("Je peux m'occuper du résumé et de la conclusion.")
        ),
        scene(
            id = "fr_scene_b2_tech", lang = LearningLanguage.FR, cefr = CefrLevel.B2,
            titleAz = "Rəqəmsal məxfilik müzakirəsi", sourceTitle = "Débat Numérique — B2",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.MEDIUM, complexity = 4,
            topic = "technology", grammarTags = listOf("subjonctif", "argumentation"),
            expressions = listOf("confidentialité", "cependant", "innovation"),
            noteAz = "'Bien que' və 'cependant' B2 müzakirələrində vacib bağlayıcılardır.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "Luc", "L'innovation est utile, cependant la protection des données reste prioritaire.", "İnnovasiya faydalıdır, lakin məlumatların qorunması prioritet olaraq qalır.",
                    mapOf(w("données", "məlumatlar", "isim"), w("prioritaire", "prioritet", "sifət")))
            ),
            questionAz = "Hansı məsələ prioritet hesab olunur?",
            options = listOf("Məlumatların qorunması", "Daha çox reklam", "Yavaş internet", "Səssizlik"), correct = "Məlumatların qorunması",
            contLine = "Comment équilibrer innovation et sécurité ?",
            contPromptAz = "Fikrini bir fransız cümləsi ilə bildir.",
            samples = listOf("Il faut innover tout en respectant la vie privée.")
        ),
        scene(
            id = "fr_scene_c1_rhetoric", lang = LearningLanguage.FR, cefr = CefrLevel.C1,
            titleAz = "Ritorika və dəqiq ifadə", sourceTitle = "Conférence Académique — C1",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.NATIVE, complexity = 5,
            topic = "academic_rhetoric", grammarTags = listOf("c1_discourse", "nuance"),
            expressions = listOf("clarté", "preuve", "nuance", "crédibilité"),
            noteAz = "C1 səviyyəsində aydınlıq və incə nüans natiqin əsas gücüdür.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Oratrice", "Une argumentation convaincante repose sur la clarté et la rigueur des preuves.", "İnandırıcı arqumentasiya aydınlığa və dəlillərin möhkəmliyinə söykənir.",
                    mapOf(w("clarté", "aydınlıq", "isim"), w("preuves", "dəlillər", "isim")))
            ),
            questionAz = "İnandırıcı arqumentasiya nəyə söykənir?",
            options = listOf("Aydınlıq və dəlillər", "Uca səs", "Təkrarlar", "Şüarlar"), correct = "Aydınlıq və dəlillər",
            contLine = "Qu'est-ce qui renforce le plus un discours ?",
            contPromptAz = "C1 səviyyəsində şərh yaz.",
            samples = listOf("La précision du vocabulaire et le respect de l'auditoire.")
        ),
        scene(
            id = "fr_scene_c2_style", lang = LearningLanguage.FR, cefr = CefrLevel.C2,
            titleAz = "Ədəbi üslub incəliyi", sourceTitle = "Atelier de Style — C2",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.NATIVE, complexity = 5,
            topic = "rhetoric", grammarTags = listOf("literary_style"),
            expressions = listOf("sobriété", "éloquence", "justesse"),
            noteAz = "C2 üslubunda az sözlə dərin məna vermək əsasdır.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "Auteur", "La véritable éloquence fuit l'emphase et privilégie la justesse.", "Əsl bəlağət şişirtmədən qaçır və dəqiqliyə üstünlük verir.",
                    mapOf(w("éloquence", "bəlağət", "isim"), w("justesse", "dəqiqlik", "isim")))
            ),
            questionAz = "Əsl bəlağət nəyə üstünlük verir?",
            options = listOf("Dəqiqliyə", "Şişirtməyə", "Uzun təkrarlara", "Tələskənliyə"), correct = "Dəqiqliyə",
            contLine = "Comment reconnaît-on un style maîtrisé ?",
            contPromptAz = "Qısa C2 fikri bildir.",
            samples = listOf("Par l'équilibre entre sobriété et profondeur.")
        )
    )

    val arabicScenes: List<MovieSceneItem> = listOf(
        scene(
            id = "ar_scene_a1_greet", lang = LearningLanguage.AR, cefr = CefrLevel.A1,
            titleAz = "İlk tanışlıq və salamlaşma", sourceTitle = "لِقَاءٌ فِي الْقَاهِرَةِ — 1",
            type = SceneSourceType.SERIES, speed = SceneSpeechSpeed.SLOW, complexity = 1,
            topic = "greetings", grammarTags = listOf("greetings", "nominal_sentence"),
            expressions = listOf("السَّلَامُ عَلَيْكُمْ", "صَبَاحُ الْخَيْرِ", "أَهْلًا وَسَهْلًا"),
            noteAz = "Ərəb dilində indiki zamanda 'olmaq' feli işlənmir: أَنَا طَالِبٌ.",
            cues = listOf(
                SceneSubtitleCue(0, 8, "أحمد", "السَّلَامُ عَلَيْكُمْ! اِسْمِي أَحْمَدُ، أَنَا مِنْ بَاكُو.", "Salam! Mənim adım Əhməddir, Bakıdanam.",
                    mapOf(w("اسْمِي", "mənim adım", "isim"), w("بَاكُو", "Bakı", "isim"))),
                SceneSubtitleCue(8, 16, "سارة", "وَعَلَيْكُمُ السَّلَامُ! أَهْلًا وَسَهْلًا بِكَ يَا أَحْمَدُ.", "Əleykum salam! Xoş gəlmisən, Əhməd.",
                    mapOf(w("أَهْلًا", "xoş gəldin", "ifadə")))
            ),
            questionAz = "Əhməd haradandır?",
            options = listOf("Bakıdan", "Qahirədən", "Dubaydan", "Əmmandan"), correct = "Bakıdan",
            contLine = "كَيْفَ حَالُكَ الْيَوْمَ؟",
            contPromptAz = "Ərəbcə necə olduğunu cavabla.",
            samples = listOf("أَنَا بِخَيْرٍ، شُكْرًا جَزِيلًا.")
        ),
        scene(
            id = "ar_scene_a1_cafe", lang = LearningLanguage.AR, cefr = CefrLevel.A1,
            titleAz = "Kafedə qəhvə sifarişi", sourceTitle = "مَقْهَى بُلْبُل — 2",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.SLOW, complexity = 1,
            topic = "cafe", grammarTags = listOf("polite_requests", "food"),
            expressions = listOf("مِنْ فَضْلِكَ", "قَهْوَةٌ", "شُكْرًا"),
            noteAz = "'مِنْ فَضْلِكَ' (zəhmət olmasa) qadına müraciətdə 'مِنْ فَضْلِكِ' olur.",
            cues = listOf(
                SceneSubtitleCue(0, 8, "ضيف", "شَايٌ بِالنَّعْنَاعِ وَكُوبُ مَاءٍ مِنْ فَضْلِكَ.", "Zəhmət olmasa nanəli çay və bir stəkan su.",
                    mapOf(w("شَايٌ", "çay", "isim"), w("مَاءٍ", "su", "isim"))),
                SceneSubtitleCue(8, 16, "نادل", "تَفَضَّلْ! أَيُّ شَيْءٍ آخَرَ؟", "Buyurun! Başqa bir şey?",
                    mapOf(w("تَفَضَّلْ", "buyurun", "fel")))
            ),
            questionAz = "Qonaq nə sifariş edir?",
            options = listOf("Nanəli çay və su", "Qəhvə və tort", "Şorba", "Süd"), correct = "Nanəli çay və su",
            contLine = "هَلْ تُرِيدُ سُكَّرًا مَعَ الشَّايِ؟",
            contPromptAz = "Şəkərli və ya şəkərsiz olduğunu yaz.",
            samples = listOf("لَا، بِدُونِ سُكَّرٍ مِنْ فَضْلِكَ.")
        ),
        scene(
            id = "ar_scene_b1_work", lang = LearningLanguage.AR, cefr = CefrLevel.B1,
            titleAz = "Layihə və komanda işi", sourceTitle = "فَرِيقُ الْعَمَلِ — B1",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.MEDIUM, complexity = 3,
            topic = "career", grammarTags = listOf("past_tense", "idafa"),
            expressions = listOf("مَشْرُوعٌ", "فَرِيقٌ", "مَوْعِدٌ", "قَرَارٌ"),
            noteAz = "İzafə birləşməsində (فَرِيقُ الْعَمَلِ) ilk sözə 'الـ' qoşulmur.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "ليلى", "أَنْجَزْنَا الْمَشْرُوعَ قَبْلَ الْمَوْعِدِ بِيَوْمٍ وَاحِدٍ.", "Layihəni müddətdən bir gün əvvəl bitirdik.",
                    mapOf(w("الْمَشْرُوعَ", "layihəni", "isim"), w("الْمَوْعِدِ", "müddət", "isim")))
            ),
            questionAz = "Layihə nə vaxt tamamlanıb?",
            options = listOf("Müddətdən bir gün əvvəl", "Bir ay gec", "Sabah", "Ləğv edilib"), correct = "Müddətdən bir gün əvvəl",
            contLine = "مَا هِيَ الْخُطْوَةُ التَّالِيَةُ؟",
            contPromptAz = "Növbəti addımı ərəbcə ifadə et.",
            samples = listOf("سَنُرَاجِعُ النَّتَائِجَ مَعَ الْفَرِيقِ غَدًا.")
        ),
        scene(
            id = "ar_scene_b2_tech", lang = LearningLanguage.AR, cefr = CefrLevel.B2,
            titleAz = "Texnologiya və təhlükəsizlik", sourceTitle = "حِوَارٌ تِقْنِيٌّ — B2",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.MEDIUM, complexity = 4,
            topic = "technology", grammarTags = listOf("future", "relative_pronouns"),
            expressions = listOf("تِقْنِيَةٌ", "خُصُوصِيَّةٌ", "مَسْؤُولِيَّةٌ"),
            noteAz = "'الَّذِي' kişi, 'الَّتِي' qadın cinsi nisbi əvəzliyidir.",
            cues = listOf(
                SceneSubtitleCue(0, 10, "كريم", "التِّقْنِيَةُ تُسَهِّلُ حَيَاتَنَا، لَكِنَّ خُصُوصِيَّةَ الْمَعْلُومَاتِ مَسْؤُولِيَّةٌ مُشْتَرَكَةٌ.", "Texnologiya həyatımızı asanlaşdırır, lakin məlumat məxfiliyi ortaq məsuliyyətdir.",
                    mapOf(w("خُصُوصِيَّةَ", "məxfilik", "isim"), w("مَسْؤُولِيَّةٌ", "məsuliyyət", "isim")))
            ),
            questionAz = "Kərim nəyi ortaq məsuliyyət adlandırır?",
            options = listOf("Məlumat məxfiliyini", "Oyunları", "Reklamı", "Tələskənliyi"), correct = "Məlumat məxfiliyini",
            contLine = "كَيْفَ نَحْمِي بَيَانَاتِنَا؟",
            contPromptAz = "Ərəbcə bir təklif yaz.",
            samples = listOf("يَجِبُ اسْتِخْدَامُ كَلِمَاتِ مُرُورٍ قَوِيَّةٍ.")
        ),
        scene(
            id = "ar_scene_c1_rhetoric", lang = LearningLanguage.AR, cefr = CefrLevel.C1,
            titleAz = "Akademik obyektivlik", sourceTitle = "نَدْوَةٌ عِلْمِيَّةٌ — C1",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.NATIVE, complexity = 5,
            topic = "academic_rhetoric", grammarTags = listOf("verb_forms", "passive"),
            expressions = listOf("مَوْضُوعِيَّةٌ", "دَلِيلٌ", "اِسْتِنْتَاجٌ"),
            noteAz = "C1 mətnlərində məchul növ (نُشِرَ، كُتِبَ) geniş istifadə olunur.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "دكتور", "لَا يُمَكِّنُ بِنَاءُ اسْتِنْتَاجٍ سَلِيمٍ دُونَ دَلِيلٍ وَمَوْضُوعِيَّةٍ.", "Dəlil və obyektivlik olmadan düzgün nəticə qurmaq mümkün deyil.",
                    mapOf(w("دَلِيلٍ", "dəlil", "isim"), w("مَوْضُوعِيَّةٍ", "obyektivlik", "isim")))
            ),
            questionAz = "Düzgün nəticə üçün nə vacibdir?",
            options = listOf("Dəlil və obyektivlik", "Təsadüf", "Tələskənlik", "Təkrar"), correct = "Dəlil və obyektivlik",
            contLine = "مَا أَهَمُّ شَرْطٍ فِي الْبَحْثِ الْعِلْمِيِّ؟",
            contPromptAz = "Elmi tədqiqat şərtini ərəbcə yaz.",
            samples = listOf("الدِّقَّةُ فِي التَّحْلِيلِ وَمِصْدَاقِيَّةُ الْمَصَادِرِ.")
        ),
        scene(
            id = "ar_scene_c2_style", lang = LearningLanguage.AR, cefr = CefrLevel.C2,
            titleAz = "Bəlağət və yığcamlıq", sourceTitle = "فَنُّ الْبَلَاغَةِ — C2",
            type = SceneSourceType.REAL_DIALOGUE, speed = SceneSpeechSpeed.NATIVE, complexity = 5,
            topic = "rhetoric", grammarTags = listOf("rhetoric", "conditional"),
            expressions = listOf("بَلَاغَةٌ", "إِيجَازٌ", "بَصِيرَةٌ"),
            noteAz = "Klassik prinsip: 'الْبَلَاغَةُ فِي الْإِيجَازِ' — Bəlağət yığcamlıqdadır.",
            cues = listOf(
                SceneSubtitleCue(0, 11, "أديب", "لَوْ كَانَ الْكَلَامُ كَثِيرًا لَفَقَدَ بَرِيقَهُ؛ الْبَلَاغَةُ فِي الْإِيجَازِ.", "Söz çox olsaydı parlaqlığını itirərdi; bəlağət yığcamlıqdadır.",
                    mapOf(w("الْبَلَاغَةُ", "bəlağət", "isim"), w("الْإِيجَازِ", "yığcamlıq", "isim")))
            ),
            questionAz = "Ədəbi prinsipə görə bəlağət nədədir?",
            options = listOf("Yığcamlıqda", "Uzunçuluqda", "Qarışıqlıqda", "Yüksək səsdə"), correct = "Yığcamlıqda",
            contLine = "كَيْفَ تَتَجَلَّى فَصَاحَةُ الْكَاتِبِ؟",
            contPromptAz = "C2 səviyyəsində qısa cavab yaz.",
            samples = listOf("فِي دِقَّةِ الدَّلَالَةِ وَتَنَاسُقِ الْعِبَارَاتِ.")
        )
    )
}
