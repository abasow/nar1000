package com.example.data.content

/**
 * Phase 1 Full Structured Course — Turkish (`tr`, tr-TR).
 * Built to TDK (Türk Dil Kurumu) standards specifically for native Azerbaijani learners:
 * - 29 official letters (reused from verified StarterCoursesData.packs["tr"])
 * - 10 official phonetic, vowel harmony & consonant mutation rules
 * - 150 verified vocabulary entries spanning A1–C2 with real examples & IPA
 * - 24 authentic everyday-to-professional phrases
 * - 12 grammar lessons & 18 A1–C2 chapters (from TurkishLessonsAndGrammarData)
 */
object TurkishFullCourseData {

    val allStructuredCourses: Map<String, StructuredFullCourse> by lazy {
        mapOf("tr" to buildTurkishCourse())
    }

    fun forCourseId(courseId: String): StructuredFullCourse? = allStructuredCourses[courseId]

    private fun buildTurkishCourse(): StructuredFullCourse {
        val baseLetters = StarterCoursesData.packs["tr"]?.letters.orEmpty()
        return StructuredFullCourse(
            courseId = "tr",
            bcp47 = "tr-TR",
            letters = baseLetters,
            rules = turkishRules,
            vocabulary = turkishVocabulary,
            grammarLessons = TurkishLessonsAndGrammarData.grammarLessons,
            chapters = TurkishLessonsAndGrammarData.chapters,
            phrases = turkishPhrases
        )
    }

    val turkishRules: List<PhoneticRuleItem> = listOf(
        PhoneticRuleItem(
            "tr_soft_g", "Ğ", "ː", "Yumuşaq G (ğ) qaydası",
            "TDK-ya görə «ğ» söz başında gəlmir. Qalın saitdən sonra özündən əvvəlki saiti uzadır (dağ → daa, yağmur → yaamur); incə saitlər arasında isə yumşaq «y» keçidi yaradır (değil → de-yil).",
            listOf(
                PhoneticExample("dağ", "dağ", "⛰️", "ğ", "/daː/"),
                PhoneticExample("yağmur", "yağış", "🌧️", "ğ", "/jaːˈmuɾ/"),
                PhoneticExample("değil", "deyil", "🚫", "ğ", "/deˈjil/"),
                PhoneticExample("öğrenci", "tələbə / şagird", "🎓", "ğ", "/œːɾenˈdʒi/")
            )
        ),
        PhoneticRuleItem(
            "tr_i_dot", "I / İ", "ɯ / i", "Nöqtəsiz I və Nöqtəli İ",
            "Türkcədə «I / ı» qalın nöqtəsiz saitdir (böyük forması nöqtəsiz «I» — Işık, Ispanak), «İ / i» isə incə nöqtəli saitdir (böyük forması nöqtəli «İ» — İstanbul, İyi). Böyük-kiçik yazılışda nöqtə fərqi mənanı dəyişir!",
            listOf(
                PhoneticExample("ılık", "ılıq", "🌡️", "ı", "/ɯˈɫɯk/"),
                PhoneticExample("İstanbul", "İstanbul", "🌉", "İ", "/isˈtanbuɫ/"),
                PhoneticExample("kır", "çöl / qır", "🌾", "ı", "/kɯɾ/"),
                PhoneticExample("kir", "çirk", "🧽", "i", "/ciɾ/")
            )
        ),
        PhoneticRuleItem(
            "tr_vowel_harmony_2", "a/e", "2-li", "Böyük Sait Uyumu (a / e)",
            "Türk dilində qalın saitlər (a, ı, o, u) və incə saitlər (e, i, ö, ü) bir-biri ilə ahəng təşkil edir. Cəm (-ler/-lar) və yönlük (-e/-a) şəkilçiləri son saitə görə seçilir.",
            listOf(
                PhoneticExample("evler", "evlər", "🏘️", "e", "/evˈleɾ/"),
                PhoneticExample("okullar", "məktəblər", "🏫", "a", "/okuɫˈɫaɾ/"),
                PhoneticExample("masalar", "masalar", "🪑", "a", "/masaˈɫaɾ/")
            )
        ),
        PhoneticRuleItem(
            "tr_vowel_harmony_4", "ı/i/u/ü", "4-lü", "Kiçik Sait Uyumu (ı / i / u / ü)",
            "Mənsubiyyət, təsirlik və sual (-mi) şəkilçiləri 4 variantlıdır: a/ı → ı, e/i → i, o/u → u, ö/ü → ü.",
            listOf(
                PhoneticExample("kapı", "qapı", "🚪", "ı", "/kaˈpɯ/"),
                PhoneticExample("gözü", "gözü", "👁️", "ü", "/ɟœˈzy/"),
                PhoneticExample("yolu", "yolu", "🛣️", "u", "/joˈɫu/"),
                PhoneticExample("evi", "evi", "🏠", "i", "/eˈvi/")
            )
        ),
        PhoneticRuleItem(
            "tr_hardening", "f,s,t,k,ç,ş,h,p", "t/ç/k", "Ünsüz Benzeşməsi (Fıstıkçı Şahap)",
            "Söz kar samitlərdən biri ilə (f, s, t, k, ç, ş, h, p — yadda saxlamaq üçün «Fıstıkçı Şahap») bitdikdə, ona qoşulan c, d, g ilə başlayan şəkilçi ç, t, k-ya çevrilir (kitap-da → kitapta, sınıf-da → sınıfta).",
            listOf(
                PhoneticExample("kitapta", "kitabda", "📘", "t", "/citapˈta/"),
                PhoneticExample("sınıfta", "sinifdə", "🏫", "t", "/sɯnɯfˈta/"),
                PhoneticExample("mutfaktan", "mətbəxdən", "🍳", "t", "/mutfakˈtan/")
            )
        ),
        PhoneticRuleItem(
            "tr_softening", "p,ç,t,k", "b,c,d,ğ", "Ünsüz Yumuşaması (Keçid qaydası)",
            "Kar p, ç, t, k samitləri ilə bitən sözə saitlə başlayan şəkilçi qoşulduqda onlar b, c, d, ğ (bəzən g) samitinə çevrilir: kitap → kitabı, ağaç → ağacı, renk → rengi.",
            listOf(
                PhoneticExample("kitabı", "kitabı", "📖", "b", "/citaˈbɯ/"),
                PhoneticExample("ağacı", "ağacı", "🌳", "c", "/aːˈdʒɯ/"),
                PhoneticExample("rengi", "rəngi", "🎨", "g", "/ɾeɲˈɟi/")
            )
        ),
        PhoneticRuleItem(
            "tr_vowel_drop", "Sait düşməsi", "∅", "Ünlü Düşməsi (Qısalma)",
            "İkihecalı bəzi sözlərə saitlə başlayan şəkilçi qoşulduqda ikinci hecadakı dar sait (ı, i, u, ü) düşür: burun → burnu, şehir → şehri, ağız → ağzı, akıl → aklı.",
            listOf(
                PhoneticExample("şehri", "şəhəri", "🏙️", "r", "/ʃehˈɾi/"),
                PhoneticExample("burnu", "burnu", "👃", "n", "/buɾˈnu/"),
                PhoneticExample("aklı", "ağlı", "🧠", "l", "/akˈɫɯ/")
            )
        ),
        PhoneticRuleItem(
            "tr_buffer", "y, ş, s, n", "y/ş/s/n", "Kaynaştırma Hərfləri (Bağlayıcı samitlər)",
            "Türk dilində iki sait yan-yana gəlməz! Bu zaman araya «y, ş, s, n» hərflərindən biri girir (YaŞaSıN): araba + a → arabaya, oda + ı → odası, iki + er → ikişer.",
            listOf(
                PhoneticExample("arabaya", "maşına", "🚗", "y", "/aɾabaˈja/"),
                PhoneticExample("odası", "otağı", "🛏️", "s", "/odaˈsɯ/"),
                PhoneticExample("ikişer", "iki-iki", "2️⃣", "ş", "/iciˈʃeɾ/")
            )
        ),
        PhoneticRuleItem(
            "tr_c_s", "C / Ç / Ş / J", "dʒ/tʃ/ʃ/ʒ", "Xüsusi hərf səsləri",
            "Türk əlifbasında «C» həmişə [dʒ] (Azərbaycan «c»si), «Ç» [tʃ] («ç»), «Ş» [ʃ] («ş»), «J» isə yalnız alınma sözlərdə [ʒ] («j») kimi oxunur. Q, W, X hərfləri rəsmi türk əlifbasına daxil deyil.",
            listOf(
                PhoneticExample("cam", "şüşə", "🪟", "c", "/dʒam/"),
                PhoneticExample("çay", "çay", "🍵", "ç", "/tʃaj/"),
                PhoneticExample("şimdi", "indi", "⏱️", "ş", "/ʃimˈdi/"),
                PhoneticExample("plaj", "çimərlik", "🏖️", "j", "/pɫaʒ/")
            )
        ),
        PhoneticRuleItem(
            "tr_stress", "Vurğu", "ˈ", "Vurğu qaydası",
            "Türk sözlərinin böyük əksəriyyətində vurğu son hecaya düşür (ki-TAP, o-kul-LAR). İstisna: ölkə/şəhər adları (İS-tan-bul, AN-ka-ra) və inkar şəkilçisi (-me/-ma: GİT-me!).",
            listOf(
                PhoneticExample("kitap", "kitab", "📘", "a", "/ciˈtap/"),
                PhoneticExample("Ankara", "Ankara", "🏛️", "A", "/ˈaŋkaɾa/"),
                PhoneticExample("gitme", "getmə!", "🚫", "i", "/ˈɟitme/")
            )
        )
    )

    val turkishVocabulary: List<StructuredVocabEntry> = listOf(
        // A1 — Core Everyday (36 verified words)
        StructuredVocabEntry("Merhaba", "Salam", "/meɾhaˈba/", "👋", "A1", "Salamlaşma", "Merhaba, nasılsın?", "Salam, necəsən?"),
        StructuredVocabEntry("Günaydın", "Sabahınız xeyir", "/ɡyˈnajdɯn/", "🌅", "A1", "Salamlaşma", "Günaydın, iyi sabahlar!", "Sabahınız xeyir, xoş səhərlər!"),
        StructuredVocabEntry("İyi akşamlar", "Axşamınız xeyir", "/iˈji akʃamˈɫaɾ/", "🌆", "A1", "Salamlaşma", "İyi akşamlar, hoş geldiniz.", "Axşamınız xeyir, xoş gəlmisiniz."),
        StructuredVocabEntry("Hoşça kal", "Sağ ol (qalan şəxsə)", "/ˈhoʃtʃa kaɫ/", "👋", "A1", "Salamlaşma", "Hoşça kal, yarın görüşürüz!", "Sağ ol, sabah görüşərik!"),
        StructuredVocabEntry("Teşekkür ederim", "Təşəkkür edirəm", "/teʃecˈcyɾ edeˈɾim/", "🙏", "A1", "Nəzakət", "Yardımınız için teşekkür ederim.", "Köməyiniz üçün təşəkkür edirəm."),
        StructuredVocabEntry("Lütfen", "Zəhmət olmasa", "/ˈlytfen/", "🙂", "A1", "Nəzakət", "Lütfen bir çay verin.", "Zəhmət olmasa bir çay verin."),
        StructuredVocabEntry("Özür dilerim", "Üzr istəyirəm", "/œˈzyɾ dileˈɾim/", "🙇", "A1", "Nəzakət", "Geç kaldığım için özür dilerim.", "Gecikdiyim üçün üzr istəyirəm."),
        StructuredVocabEntry("Evet", "Bəli", "/eˈvet/", "✅", "A1", "Əsas", "Evet, anlıyorum.", "Bəli, başa düşürəm."),
        StructuredVocabEntry("Hayır", "Xeyr", "/haˈjɯɾ/", "❌", "A1", "Əsas", "Hayır, teşekkürler.", "Xeyr, təşəkkürlər."),
        StructuredVocabEntry("Su", "Su", "/su/", "💧", "A1", "Yemək-İçmək", "Bir bardak su alabilir miyim?", "Bir stəkan su ala bilərəmmi?"),
        StructuredVocabEntry("Ekmek", "Çörək", "/ecˈmec/", "🍞", "A1", "Yemək-İçmək", "Fırından taze ekmek aldım.", "Fırından təzə çörək aldım."),
        StructuredVocabEntry("Çay", "Çay", "/tʃaj/", "🍵", "A1", "Yemək-İçmək", "Sabahları sıcak çay içerim.", "Səhərlər isti çay içirəm."),
        StructuredVocabEntry("Kahve", "Qəhvə", "/kahˈve/", "☕", "A1", "Yemək-İçmək", "Türk kahvesi çok güzel.", "Türk qəhvəsi çox gözəldir."),
        StructuredVocabEntry("Kahvaltı", "Səhər yeməyi", "/kahvaɫˈtɯ/", "🍳", "A1", "Yemək-İçmək", "Saat sekizde kahvaltı yapıyoruz.", "Saat səkkizdə səhər yeməyi yeyirik."),
        StructuredVocabEntry("Elma", "Alma", "/elˈma/", "🍎", "A1", "Yemək-İçmək", "Kırmızı elma seviyorum.", "Qırmızı alma sevirəm."),
        StructuredVocabEntry("Peynir", "Pendir", "/pejˈniɾ/", "🧀", "A1", "Yemək-İçmək", "Beyaz peynir ve zeytin var.", "Ağ pendir və zeytun var."),
        StructuredVocabEntry("Ev", "Ev", "/ev/", "🏠", "A1", "Gündəlik", "Evim okula çok yakın.", "Evim məktəbə çox yaxındır."),
        StructuredVocabEntry("Oda", "Otaq", "/oˈda/", "🛏️", "A1", "Gündəlik", "Bu oda güneş alıyor.", "Bu otağa günəş düşür."),
        StructuredVocabEntry("Masa", "Masa", "/maˈsa/", "🪑", "A1", "Gündəlik", "Kitaplar masanın üstünde.", "Kitablar masanın üstündədir."),
        StructuredVocabEntry("Kapı", "Qapı", "/kaˈpɯ/", "🚪", "A1", "Gündəlik", "Lütfen kapıyı kapat.", "Zəhmət olmasa qapını ört."),
        StructuredVocabEntry("Kitap", "Kitab", "/ciˈtap/", "📘", "A1", "Təhsil", "Her gün Türkçe kitap okuyorum.", "Hər gün türkcə kitab oxuyuram."),
        StructuredVocabEntry("Kalem", "Qələm", "/kaˈlem/", "✏️", "A1", "Təhsil", "Mavi kalemim çantamda.", "Mavi qələmim çantamdadır."),
        StructuredVocabEntry("Okul", "Məktəb", "/oˈkuɫ/", "🏫", "A1", "Təhsil", "Kardeşim okula gidiyor.", "Qardaşım məktəbə gedir."),
        StructuredVocabEntry("Öğretmen", "Müəllim", "/œːɾetˈmen/", "👩‍🏫", "A1", "Təhsil", "Öğretmenimiz çok sabırlı.", "Müəllimimiz çox səbirlidir."),
        StructuredVocabEntry("Öğrenci", "Şagird / Tələbə", "/œːɾenˈdʒi/", "🎓", "A1", "Təhsil", "Ben üniversite öğrencisiyim.", "Mən universitet tələbəsiyəm."),
        StructuredVocabEntry("Aile", "Ailə", "/aːiˈle/", "👨‍👩‍👧", "A1", "İnsanlar", "Ailemle birlikte yaşıyorum.", "Ailəmlə birlikdə yaşayıram."),
        StructuredVocabEntry("Anne", "Ana", "/anˈne/", "👩", "A1", "İnsanlar", "Annem çok lezzetli yemek yapar.", "Anam çox ləzzətli yemək bişirir."),
        StructuredVocabEntry("Baba", "Ata", "/baˈba/", "👨", "A1", "İnsanlar", "Babam sabah işe gider.", "Atam səhər işə gedir."),
        StructuredVocabEntry("Arkadaş", "Dost", "/aɾkaˈdaʃ/", "🤝", "A1", "İnsanlar", "En iyi arkadaşım Bakü'de yaşıyor.", "Ən yaxşı dostum Bakıda yaşayır."),
        StructuredVocabEntry("Bugün", "Bu gün", "/buˈɟyn/", "📅", "A1", "Zaman", "Bugün hava çok güzel.", "Bu gün hava çox gözəldir."),
        StructuredVocabEntry("Yarın", "Sabah", "/jaˈɾɯn/", "⏭️", "A1", "Zaman", "Yarın sinemaya gidelim mi?", "Sabah kinoya gedəkmi?"),
        StructuredVocabEntry("Dün", "Dünən", "/dyn/", "⏮️", "A1", "Zaman", "Dün evde dinlendim.", "Dünən evdə dincəldim."),
        StructuredVocabEntry("Şimdi", "İndi", "/ʃimˈdi/", "⏱️", "A1", "Zaman", "Şimdi derse başlıyoruz.", "İndi dərsə başlayırıq."),
        StructuredVocabEntry("Bir", "Bir", "/biɾ/", "1️⃣", "A1", "Saylar", "Bir dakika bekler misin?", "Bir dəqiqə gözləyərsənmi?"),
        StructuredVocabEntry("Kırmızı", "Qırmızı", "/kɯɾmɯˈzɯ/", "🔴", "A1", "Rənglər", "Kırmızı araba çok hızlı.", "Qırmızı maşın çox sürətlidir."),
        StructuredVocabEntry("Güzel", "Gözəl", "/ɟyˈzel/", "✨", "A1", "Sifətlər", "Bu şehir gerçekten güzel.", "Bu şəhər doğrudan da gözəldir."),

        // A2 — Travel, City, Daily Routines (26 verified words)
        StructuredVocabEntry("Havaalanı", "Hava limanı", "/havaːɫaˈnɯ/", "✈️", "A2", "Səyahət", "Uçak iki saat sonra havaalanından kalkacak.", "Təyyarə iki saat sonra hava limanından qalxacaq."),
        StructuredVocabEntry("Bilet", "Bilet", "/biˈlet/", "🎟️", "A2", "Səyahət", "İzmir için iki gidiş-dönüş bilet aldım.", "İzmir üçün iki gediş-dönüş bileti aldım."),
        StructuredVocabEntry("Otobüs", "Avtobus", "/otoˈbys/", "🚌", "A2", "Nəqliyyat", "Durakta otobüs bekliyorum.", "Dayanacaqda avtobus gözləyirəm."),
        StructuredVocabEntry("Durak", "Dayanacaq", "/duˈɾak/", "🚏", "A2", "Nəqliyyat", "Sonraki durakta ineceğim.", "Növbəti dayanacaqda düşəcəyəm."),
        StructuredVocabEntry("Harita", "Xəritə", "/haɾiˈta/", "🗺️", "A2", "Səyahət", "Haritaya bakarak yolu bulduk.", "Xəritəyə baxaraq yolu tapdıq."),
        StructuredVocabEntry("Bavul", "Çamadan", "/baˈvuɫ/", "🧳", "A2", "Səyahət", "Bavulumu akşamdan hazırladım.", "Çamadanımı axşamdan hazırladım."),
        StructuredVocabEntry("Sokak", "Küçə", "/soˈkak/", "🛣️", "A2", "Şəhər", "Bu sokakta çok güzel kafeler var.", "Bu küçədə çox gözəl kafelər var."),
        StructuredVocabEntry("Mağaza", "Mağaza", "/maːˈza/", "🛍️", "A2", "Alış-veriş", "Mağaza saat onda açılıyor.", "Mağaza saat onda açılır."),
        StructuredVocabEntry("Fiyat", "Qiymət", "/fiˈjat/", "🏷️", "A2", "Alış-veriş", "Bu ceketin fiyatı ne kadar?", "Bu gödəkcənin qiyməti neçəyədir?"),
        StructuredVocabEntry("İndirim", "Endirim", "/indiˈɾim/", "💸", "A2", "Alış-veriş", "Kışlık ürünlerde büyük indirim var.", "Qışlıq məhsullarda böyük endirim var."),
        StructuredVocabEntry("Hastane", "Xəstəxana", "/hastaːˈne/", "🏥", "A2", "Sağlamlıq", "Eczane hastanenin hemen karşısında.", "Aptek xəstəxananın düz qarşısındadır."),
        StructuredVocabEntry("Eczane", "Aptek", "/edʒzaːˈne/", "💊", "A2", "Sağlamlıq", "Eczaneden ağrı kesici aldım.", "Aptekdən ağrıkəsici aldım."),
        StructuredVocabEntry("Doktor", "Həkim", "/dokˈtoɾ/", "🩺", "A2", "Sağlamlıq", "Doktor bana bol su içmemi söyledi.", "Həkim mənə bol su içməyimi dedi."),
        StructuredVocabEntry("Mutfak", "Mətbəx", "/mutˈfak/", "🍳", "A2", "Ev", "Annem mutfakta çorba pişiriyor.", "Anam mətbəxdə şorba bişirir."),
        StructuredVocabEntry("Pencere", "Pəncərə", "/pendʒeˈɾe/", "🪟", "A2", "Ev", "Hava sıcak, pencereyi açalım.", "Hava istidir, pəncərəni açaq."),
        StructuredVocabEntry("Anahtar", "Açar", "/anahˈtaɾ/", "🔑", "A2", "Gündəlik", "Ev anahtarımı bulamıyorum.", "Ev açarımı tapa bilmirəm."),
        StructuredVocabEntry("Saat", "Saat", "/saˈat/", "⏰", "A2", "Zaman", "Toplantımız saat üçte başlıyor.", "İclasımız saat üçdə başlayır."),
        StructuredVocabEntry("Hafta sonu", "Həftəsonu", "/hafta soˈnu/", "🎉", "A2", "Zaman", "Hafta sonu denize gideceğiz.", "Həftəsonu dənizə gedəcəyik."),
        StructuredVocabEntry("Yağmur", "Yağış", "/jaːˈmuɾ/", "🌧️", "A2", "Hava", "Dışarıda yağmur yağıyor, şemsiye al.", "Çöldə yağış yağır, çətir götür."),
        StructuredVocabEntry("Güneşli", "Günəşli", "/ɟyneʃˈli/", "☀️", "A2", "Hava", "Bugün Antalya çok güneşli.", "Bu gün Antalya çox günəşlidir."),
        StructuredVocabEntry("Beklemek", "Gözləmək", "/becleˈmec/", "⏳", "A2", "Feillər", "Seni kafede bekliyorum.", "Səni kafedə gözləyirəm."),
        StructuredVocabEntry("Anlamak", "Başa düşmək", "/anɫaˈmak/", "💡", "A2", "Feillər", "Söylediklerini çok iyi anladım.", "Dediklərini çox yaxşı başa düşdüm."),
        StructuredVocabEntry("Unutmak", "Unutmaq", "/unutˈmak/", "🤔", "A2", "Feillər", "Telefonumu evde unuttum.", "Telefonumu evdə unutdum."),
        StructuredVocabEntry("Hazırlamak", "Hazırlamaq", "/hazɯɾɫaˈmak/", "📝", "A2", "Feillər", "Misafirler için çay hazırladım.", "Qonaqlar üçün çay hazırladım."),
        StructuredVocabEntry("Uzak", "Uzaq", "/uˈzak/", "📍", "A2", "Sifətlər", "İş yerim eve biraz uzak.", "İş yerim evə bir az uzaqdır."),
        StructuredVocabEntry("Kolay", "Asan", "/koˈɫaj/", "👍", "A2", "Sifətlər", "Bu alıştırma çok kolay.", "Bu çalışma çox asandır."),

        // B1 — Work, Culture, Opinions, Emotions (24 verified words)
        StructuredVocabEntry("Toplantı", "İclas / Görüş", "/topɫanˈtɯ/", "💼", "B1", "İş", "Sabahki toplantıda yeni projeyi konuşacağız.", "Səhərki iclasda yeni layihədən danışacağıq."),
        StructuredVocabEntry("Deneyim", "Təcrübə", "/deneˈjim/", "🏅", "B1", "İş", "Yazılım alanında beş yıllık deneyimim var.", "Proqramlaşdırma sahəsində beş illik təcrübəm var."),
        StructuredVocabEntry("Başarı", "Uğur", "/baʃaˈɾɯ/", "🏆", "B1", "İş", "Takım çalışması başarıyı getirir.", "Komanda işi uğur gətirir."),
        StructuredVocabEntry("Sözleşme", "Müqavilə", "/sœzˈleʃme/", "📄", "B1", "İş", "Sözleşmeyi dikkatle okuyup imzaladım.", "Müqaviləni diqqətlə oxuyub imzaladım."),
        StructuredVocabEntry("Maaş", "Maaş", "/maˈaʃ/", "💰", "B1", "İş", "Maaşlar her ayın başında yatırılıyor.", "Maaşlar hər ayın əvvəlində köçürülür."),
        StructuredVocabEntry("Öneri", "Təklif", "/œneˈɾi/", "💬", "B1", "Ünsiyyət", "Güzel bir öneri sundun.", "Gözəl bir təklif irəli sürdün."),
        StructuredVocabEntry("Açıklama", "İzah / Açıqlama", "/atʃɯkɫaˈma/", "🗣️", "B1", "Ünsiyyət", "Bu açıklama her şeyi netleştirdi.", "Bu izah hər şeyi aydınlaşdırdı."),
        StructuredVocabEntry("Tartışma", "Müzakirə / Mübahisə", "/taɾtɯʃˈma/", "⚖️", "B1", "Ünsiyyət", "Konu üzerinde verimli bir tartışma yaptık.", "Mövzu barədə səmərəli müzakirə apardıq."),
        StructuredVocabEntry("Fırsat", "Fürsət", "/fɯɾˈsat/", "🚪", "B1", "Gündəlik", "Bu kursu kaçırmamalısın, harika bir fırsat.", "Bu kursu qaçırmamalısan, əla fürsətdir."),
        StructuredVocabEntry("Alışkanlık", "Vərdiş", "/aɫɯʃkanˈɫɯk/", "🔄", "B1", "Gündəlik", "Düzenli okumak güzel bir alışkanlıktır.", "Müntəzəm oxumaq gözəl vərdişdir."),
        StructuredVocabEntry("Sabır", "Səbir", "/saˈbɯɾ/", "🧘", "B1", "Duyğular", "Dil öğrenmek sabır ve pratik ister.", "Dil öyrənmək səbir və təcrübə tələb edir."),
        StructuredVocabEntry("Endişe", "Narahatlıq", "/endiˈʃe/", "😟", "B1", "Duyğular", "Sınav için endişe etmene gerek yok.", "İmtahan üçün narahat olmağa ehtiyac yoxdur."),
        StructuredVocabEntry("Heyecan", "Həyəcan", "/hejeˈdʒan/", "🤩", "B1", "Duyğular", "Yeni bir ülkeye gitmek büyük heyecan veriyor.", "Yeni ölkəyə getmək böyük həyəcan verir."),
        StructuredVocabEntry("Güven", "Etibar / Güvən", "/ɟyˈven/", "🛡️", "B1", "Duyğular", "Karşılıklı güven her ilişkinin temelidir.", "Qarşılıqlı etibar hər münasibətin təməlidir."),
        StructuredVocabEntry("Çevre", "Ətraf mühit", "/tʃevˈɾe/", "🌍", "B1", "Təbiət", "Çevreyi korumak hepimizin görevidir.", "Ətraf mühiti qorumaq hamımızın borcudur."),
        StructuredVocabEntry("Kültür", "Mədəniyyət", "/cylˈtyɾ/", "🎭", "B1", "Cəmiyyət", "İki ülkenin kültürü birbirine çok benziyor.", "İki ölkənin mədəniyyəti bir-birinə çox bənzəyir."),
        StructuredVocabEntry("Gelenek", "Ənənə", "/ɟeleˈnec/", "🪔", "B1", "Cəmiyyət", "Misafirperverlik bizim en eski geleneğimizdir.", "Qonaqpərvərlik bizim ən qədim ənənəmizdir."),
        StructuredVocabEntry("Bölge", "Bölgə", "/bœlˈɟe/", "🗺️", "B1", "Coğrafiya", "Ege bölgesi yazın çok canlı olur.", "Egey bölgəsi yayda çox canlı olur."),
        StructuredVocabEntry("Gelişmek", "İnkişaf etmək", "/ɟeliʃˈmec/", "📈", "B1", "Feillər", "Konuşma becerin hızla gelişiyor.", "Danışıq bacarığın sürətlə inkişaf edir."),
        StructuredVocabEntry("Katılmak", "İştirak etmək / Qoşulmaq", "/katɯɫˈmak/", "🙋", "B1", "Feillər", "Seminere ben de katılacağım.", "Seminara mən də qoşulacağam."),
        StructuredVocabEntry("Karar vermek", "Qərar vermək", "/kaˈɾaɾ veɾˈmec/", "🎯", "B1", "Feillər", "Yurt dışında okumaya karar verdim.", "Xaricdə oxumağa qərar verdim."),
        StructuredVocabEntry("Fark etmek", "Fərqinə varmaq", "/faɾk etˈmec/", "👀", "B1", "Feillər", "Hatanı hemen fark ettim.", "Səhvi dərhal hiss etdim."),
        StructuredVocabEntry("Önemli", "Vacib / Önəmli", "/œnemˈli/", "❗", "B1", "Sifətlər", "Bu belgeyi saklamak çok önemli.", "Bu sənədi saxlamaq çox vacibdir."),
        StructuredVocabEntry("Sakin", "Sakit", "/saˈcin/", "🌿", "B1", "Sifətlər", "Deniz kenarı sabahları çok sakin.", "Dəniz kənarı səhərlər çox sakit olur."),

        // B2 — Tech, Society, Media, Nuance (24 verified words)
        StructuredVocabEntry("Sürdürülebilir", "Davamlı / Dayanıqlı", "/syɾdyɾylebiˈliɾ/", "♻️", "B2", "Ekologiya", "Sürdürülebilir enerji yatırımları artıyor.", "Dayanıqlı enerji sərmayələri artır."),
        StructuredVocabEntry("Yapay zekâ", "Süni intellekt", "/jaˈpaj zeˈcaː/", "🤖", "B2", "Texnologiya", "Yapay zekâ günlük işlerimizi kolaylaştırıyor.", "Süni intellekt gündəlik işlərimizi asanlaşdırır."),
        StructuredVocabEntry("Veri", "Məlumat / Data", "/veˈɾi/", "📊", "B2", "Texnologiya", "Kararlarımızı güvenilir verilere dayandırıyoruz.", "Qərarlarımızı etibarlı məlumatlara əsaslandırırıq."),
        StructuredVocabEntry("Sorumluluk", "Məsuliyyət", "/soɾumɫuˈɫuk/", "🧭", "B2", "Cəmiyyət", "Bu görevin büyük bir sorumluluk gerektirdiğini biliyorum.", "Bu vəzifənin böyük məsuliyyət tələb etdiyini bilirəm."),
        StructuredVocabEntry("Eşitsizlik", "Bərabərsizlik", "/eʃitsizˈlic/", "⚖️", "B2", "Cəmiyyət", "Eğitim fırsatlarındaki eşitsizlik azaltılmalıdır.", "Təhsil imkanlarındakı bərabərsizlik azaldılmalıdır."),
        StructuredVocabEntry("Yatırım", "Sərmayə / İnvestisiya", "/jatɯˈɾɯm/", "💹", "B2", "İqtisadiyyat", "Eğitime yapılan yatırım geleceği şekillendirir.", "Təhsilə qoyulan sərmayə gələcəyi formalaşdırır."),
        StructuredVocabEntry("Tüketici", "İstehlakçı", "/tycetiˈdʒi/", "🛒", "B2", "İqtisadiyyat", "Bilinçli tüketici ürün etiketlerini kontrol eder.", "Şüurlu istehlakçı məhsul etiketlərini yoxlayır."),
        StructuredVocabEntry("Bütçe", "Büdcə", "/bytˈtʃe/", "🧮", "B2", "İqtisadiyyat", "Aylık bütçemizi yeniden planlamalıyız.", "Aylıq büdcəmizi yenidən planlaşdırmalıyıq."),
        StructuredVocabEntry("Kaynak", "Mənbə", "/kajˈnak/", "📚", "B2", "Elm", "Araştırmada birden fazla bilimsel kaynak kullandık.", "Tədqiqatda bir neçə elmi mənbədən istifadə etdik."),
        StructuredVocabEntry("Yöntem", "Üsul / Metod", "/jœnˈtem/", "🧩", "B2", "Elm", "Bu yöntem zaman tasarrufu sağlar.", "Bu üsul vaxta qənaət etməyə imkan verir."),
        StructuredVocabEntry("Eleştiri", "Tənqid", "/eleʃtiˈɾi/", "🔍", "B2", "Ünsiyyət", "Yapıcı eleştiri gelişime katkı sağlar.", "Konstruktiv tənqid inkişafa töhfə verir."),
        StructuredVocabEntry("Önyargı", "Qərəz / Ön mühakimə", "/œnjaɾˈɡɯ/", "🧠", "B2", "Psixologiya", "Önyargılardan kurtulmak empati gerektirir.", "Qərəzlərdən azad olmaq empatiya tələb edir."),
        StructuredVocabEntry("Farkındalık", "Fərqindəlik / Şüurluluq", "/faɾkɯndaˈɫɯk/", "✨", "B2", "Psixologiya", "Sağlıklı beslenme konusunda farkındalık arttı.", "Sağlam qidalanma barədə maariflənmə artıb."),
        StructuredVocabEntry("Çözüm", "Həll yolu", "/tʃœˈzym/", "🔑", "B2", "İş", "Soruna kalıcı bir çözüm ürettik.", "Problemə daimi həll yolu tapdıq."),
        StructuredVocabEntry("Etkilemek", "Təsir etmək", "/etcileˈmec/", "🌊", "B2", "Feillər", "İklim değişikliği tarımı doğrudan etkiliyor.", "İqlim dəyişikliyi kənd təsərrüfatına birbaşa təsir edir."),
        StructuredVocabEntry("Değerlendirmek", "Dəyərləndirmək", "/deːeɾlendiɾˈmec/", "📋", "B2", "Feillər", "Adayların başvurularını titizlikle değerlendirdik.", "Namizədlərin müraciətlərini diqqətlə dəyərləndirdik."),
        StructuredVocabEntry("Desteklemek", "Dəstəkləmək", "/destecleˈmec/", "🤝", "B2", "Feillər", "Bu fikri verilerle desteklemek gerekir.", "Bu fikri faktlarla dəstəkləmək lazımdır."),
        StructuredVocabEntry("Vurgulamak", "Vurğulamaq", "/vuɾɡuɫaˈmak/", "📌", "B2", "Feillər", "Konuşmacı iş birliğinin önemini vurguladı.", "Çıxışçı əməkdaşlığın vacibliyini vurğuladı."),
        StructuredVocabEntry("Uygun", "Uyğun / Münasib", "/ujˈɡun/", "👌", "B2", "Sifətlər", "Bu saat benim programıma uygun.", "Bu vaxt mənim cədvəlimə uyğundur."),
        StructuredVocabEntry("Kararlı", "Qətiyyətli", "/kaɾaɾˈɫɯ/", "💪", "B2", "Sifətlər", "Hedefine ulaşmakta son derece kararlı.", "Məqsədinə çatmaqda son dərəcə qətiyyətlidir."),
        StructuredVocabEntry("Karmaşık", "Mürəkkəb", "/kaɾmaˈʃɯk/", "🕸️", "B2", "Sifətlər", "Bu konu göründüğünden daha karmaşık.", "Bu mövzu göründüyündən daha mürəkkəbdir."),
        StructuredVocabEntry("Oysa", "Halbuki / Əksinə", "/ojˈsa/", "↔️", "B2", "Bağlayıcılar", "Kolay sandım, oysa epey zaman aldı.", "Asan sandım, halbuki xeyli vaxt apardı."),
        StructuredVocabEntry("Rağmen", "Baxmayaraq", "/ɾaːˈmen/", "⚡", "B2", "Bağlayıcılar", "Yağmura rağmen yürüyüşe çıktık.", "Yağışa baxmayaraq gəzintiyə çıxdıq."),
        StructuredVocabEntry("Dolayısıyla", "Dolayısı ilə / Buna görə", "/doɫajɯˈsɯjɫa/", "➡️", "B2", "Bağlayıcılar", "Uçuş ertelendi, dolayısıyla geç varacağız.", "Uçuş təxirə salındı, buna görə gec çatacağıq."),

        // C1 — Academic, Law, Formal Rhetoric (20 verified words)
        StructuredVocabEntry("Yaklaşım", "Yanaşma", "/jakɫaˈʃɯm/", "🧭", "C1", "Akademik", "Soruna disiplinlerarası bir yaklaşım gerekiyor.", "Problemə fənlərarası yanaşma lazımdır."),
        StructuredVocabEntry("Ölçüt", "Meyar / Kriteriya", "/œlˈtʃyt/", "📏", "C1", "Akademik", "Değerlendirmede üç temel ölçüt esas alındı.", "Qiymətləndirmədə üç əsas meyar götürüldü."),
        StructuredVocabEntry("Kapsam", "Əhatə dairəsi", "/kapˈsam/", "🌐", "C1", "Akademik", "Raporun kapsamı oldukça geniştir.", "Hesabatın əhatə dairəsi olduqca genişdir."),
        StructuredVocabEntry("Varsayım", "Fərziyyə", "/vaɾsaˈjɯm/", "🧪", "C1", "Akademik", "Bu varsayım deneylerle test edilmelidir.", "Bu fərziyyə təcrübələrlə yoxlanmalıdır."),
        StructuredVocabEntry("Çelişki", "Ziddiyyət", "/tʃeliʃˈci/", "⚡", "C1", "Akademik", "İki ifade arasında açık bir çelişki var.", "İki ifadə arasında açıq ziddiyyət var."),
        StructuredVocabEntry("Tutarlı", "Ardıcıl / Ziddiyyətsiz", "/tutaɾˈɫɯ/", "🧱", "C1", "Akademik", "Argümanları baştan sona son derece tutarlı.", "Arqumentləri başdan sona qədər ardıcıldır."),
        StructuredVocabEntry("Müdahale", "Müdaxilə", "/mydaːhaˈle/", "✋", "C1", "Hüquq", "Zamanında yapılan müdahale krizi önledi.", "Vaxtında edilən müdaxilə böhranın qarşısını aldı."),
        StructuredVocabEntry("Yaptırım", "Sanksiya / Tədbir", "/japtɯˈɾɯm/", "⚖️", "C1", "Hüquq", "Kural ihlaline karşı ciddi yaptırımlar uygulanacak.", "Qayda pozuntusuna qarşı ciddi tədbirlər görüləcək."),
        StructuredVocabEntry("Uzlaşma", "Razılaşma / Kompromis", "/uzɫaʃˈma/", "🤝", "C1", "Hüquq", "Taraflar uzun görüşmelerin ardından uzlaşmaya vardı.", "Tərəflər uzun danışıqlardan sonra razılığa gəldilər."),
        StructuredVocabEntry("Saygın", "Nüfuzlu / Hörmətli", "/sajˈɡɯn/", "🏛️", "C1", "Cəmiyyət", "Bu üniversite uluslararası alanda saygın bir yere sahip.", "Bu universitet beynəlxalq aləmdə nüfuzlu yerə malikdir."),
        StructuredVocabEntry("Öncül", "Öncül / Qabaqcıl", "/œnˈdʒyl/", "🚀", "C1", "Elm", "Ekip, yenilikçi projelerde öncül rol üstlendi.", "Komanda innovativ layihələrdə öncül rol oynadı."),
        StructuredVocabEntry("Dönüşüm", "Transformasiya / Çevrilmə", "/dœnyˈʃym/", "🔁", "C1", "Cəmiyyət", "Dijital dönüşüm iş dünyasını kökten değiştirdi.", "Rəqəmsal transformasiya iş dünyasını kökündən dəyişdi."),
        StructuredVocabEntry("Nitelikli", "Kvalifikasiyalı / Keyfiyyətli", "/nitelicˈli/", "💎", "C1", "İş", "Nitelikli iş gücüne olan talep artıyor.", "Kvalifikasiyalı işçi qüvvəsinə tələbat artır."),
        StructuredVocabEntry("Söz konusu", "Söhbət gedən / Bəhs olunan", "/sœz konuˈsu/", "📌", "C1", "Rəsmi", "Söz konusu belge geçen hafta onaylandı.", "Bəhs olunan sənəd keçən həftə təsdiqləndi."),
        StructuredVocabEntry("Üstelik", "Üstəlik", "/ysteˈlic/", "➕", "C1", "Bağlayıcılar", "Fiyatı uygun, üstelik kalitesi de yüksek.", "Qiyməti münasibdir, üstəlik keyfiyyəti də yüksəkdir."),
        StructuredVocabEntry("Kısacası", "Qısacası / Bir sözlə", "/kɯsadʒaˈsɯ/", "🎯", "C1", "Bağlayıcılar", "Kısacası, planı zamanında tamamladık.", "Bir sözlə, planı vaxtında tamamladıq."),
        StructuredVocabEntry("Belirlemek", "Müəyyən etmək", "/beliɾleˈmec/", "🔍", "C1", "Feillər", "Öncelikleri net biçimde belirledik.", "Prioritetləri aydın şəkildə müəyyən etdik."),
        StructuredVocabEntry("Öngörmek", "Öncədən görmək", "/œnɟœɾˈmec/", "🔭", "C1", "Feillər", "Ekonomistler büyümenin süreceğini öngörüyor.", "İqtisadçılar artımın davam edəcəyini proqnozlaşdırırlar."),
        StructuredVocabEntry("Benimsemek", "Mənimsəmək / Qəbul etmək", "/benimseˈmec/", "🌱", "C1", "Feillər", "Yeni çalışma modelini hızla benimsedik.", "Yeni iş modelini sürətlə mənimsədik."),
        StructuredVocabEntry("Sağlamak", "Təmin etmək", "/saːɫaˈmak/", "✅", "C1", "Feillər", "Adil rekabet eşit şartlar sağlar.", "Ədalətli rəqabət bərabər şərait təmin edir."),

        // C2 — Idiomatic, Literary, High Precision (20 verified words)
        StructuredVocabEntry("İncelik", "Nüans / Zəriflik", "/indʒeˈlic/", "🎻", "C2", "Ədəbi", "Bu dilin anlatım inceliklerini öğrenmek keyifli.", "Bu dilin ifadə nüanslarını öyrənmək zövqlüdür."),
        StructuredVocabEntry("Duyarlılık", "Həssaslıq", "/dujaɾɫɯˈɫɯk/", "💗", "C2", "Cəmiyyət", "Toplumsal duyarlılık dayanışmayı güçlendirir.", "İctimai həssaslıq həmrəyliyi gücləndirir."),
        StructuredVocabEntry("Yetkin", "Yetkin / Peşəkar", "/jetˈcin/", "🎓", "C2", "Akademik", "Bu konuda yetkin bir uzmanla görüştük.", "Bu mövzuda yetkin bir mütəxəssislə danışdıq."),
        StructuredVocabEntry("Yansımak", "Əks olunmaq", "/jansɯˈmak/", "🪞", "C2", "Ədəbi", "Şairin duyguları dizelerine derinden yansımış.", "Şairin duyğuları misralarında dərindən əks olunub."),
        StructuredVocabEntry("Kavramak", "Dərindən qavramaq", "/kavɾaˈmak/", "💡", "C2", "Fəlsəfə", "Meselenin özünü tam olarak kavradım.", "Məsələnin mahiyyətini tam qavradım."),
        StructuredVocabEntry("İstikrar", "Sabitlik / İstiqrar", "/isticˈɾaɾ/", "⚓", "C2", "İqtisadiyyat", "Uzun vadeli istikrar güven ortamı yaratır.", "Uzunmüddətli sabitlik etibar mühiti yaradır."),
        StructuredVocabEntry("Nihayetinde", "Nəticə etibarilə", "/nihaːjetinˈde/", "🏁", "C2", "Bağlayıcılar", "Nihayetinde ortak bir karara ulaştık.", "Nəticə etibarilə ortaq qərara gəldik."),
        StructuredVocabEntry("Binaenaleyh", "Buna əsasən (rəsmi/klassik)", "/binaːenaˈlejh/", "📜", "C2", "Rəsmi", "Koşullar değişmiştir; binaenaleyh plan güncellenmiştir.", "Şərtlər dəyişmişdir; buna əsasən plan yenilənmişdir."),
        StructuredVocabEntry("Özveri", "Fədakarlıq", "/œzveˈɾi/", "🔥", "C2", "Ədəbi", "Büyük bir özveriyle gece gündüz çalıştılar.", "Böyük fədakarlıqla gecə-gündüz çalışdılar."),
        StructuredVocabEntry("Sezgi", "İntuisiya / Duyum", "/sezˈɟi/", "✨", "C2", "Psixologiya", "Güçlü sezgileri sayesinde doğru adımı attı.", "Güclü intuisiyası sayəsində düzgün addım atdı."),
        StructuredVocabEntry("Mütevazı", "Təvazökar", "/mytevaˈzɯ/", "🕊️", "C2", "Xarakter", "Başarılarına rağmen son derece mütevazı biri.", "Uğurlarına baxmayaraq son dərəcə təvazökar biridir."),
        StructuredVocabEntry("Ayrıcalık", "İmtiyaz / Üstünlük", "/ajɾɯdʒaˈɫɯk/", "👑", "C2", "Hüquq", "Bu okulda okumak gerçek bir ayrıcalık.", "Bu məktəbdə oxumaq əsl üstünlükdür."),
        StructuredVocabEntry("Bütünlük", "Bütövlük / Tamlıq", "/bytynˈlyc/", "🧩", "C2", "Fəlsəfə", "Metnin anlatım bütünlüğü kusursuz.", "Mətnin ifadə bütövlüyü qüsursuzdur."),
        StructuredVocabEntry("Kıvılcım", "Qığılcım", "/kɯvɯɫˈdʒɯm/", "✨", "C2", "Ədəbi", "Küçük bir fikir büyük bir kıvılcım yakabilir.", "Kiçik bir fikir böyük bir qığılcım yandıra bilər."),
        StructuredVocabEntry("Göze almak", "Gözə almaq (riski qəbul etmək)", "/ɟœˈze aɫˈmak/", "🎲", "C2", "İdiomlar", "Hayalini gerçekleştirmek için her zorluğu göze aldı.", "Arzusunu reallaşdırmaq üçün hər çətinliyi gözə aldı."),
        StructuredVocabEntry("El ele vermek", "Əl-ələ vermək / Birlikdə çalışmaq", "/el eˈle veɾˈmec/", "🤝", "C2", "İdiomlar", "Sorunu aşmak için el ele verdiler.", "Problemi aşmaq üçün əl-ələ verdilər."),
        StructuredVocabEntry("Göz kamaştırmak", "Göz qamaşdırmaq / Heyran etmək", "/ɟœz kamaʃtɯɾˈmak/", "🌟", "C2", "İdiomlar", "Tarihi sarayın mimarisi göz kamaştırıyor.", "Tarixi sarayın memarlığı göz qamaşdırır."),
        StructuredVocabEntry("Kılı kırk yarmak", "Xırdaçılıqla yoxlamaq / Həddən artıq diqqət", "/kɯˈɫɯ kɯɾk jaɾˈmak/", "🔬", "C2", "İdiomlar", "Editör metni yayımlamadan kılı kırk yarar.", "Redaktor mətni dərc etməzdən əvvəl çox incələyir."),
        StructuredVocabEntry("Dilin kemiği yok", "Söz asan deyilir (məsəl)", "/diˈlin cemiˈji jok/", "💬", "C2", "İdiomlar", "Dilin kemiği yok, herkes kolay konuşur.", "Söz demək asandır, hər kəs rahat danışar."),
        StructuredVocabEntry("Bir taşla iki kuş", "Bir güllə ilə iki dovşan", "/biɾ taʃˈɫa iˈci kuʃ/", "🎯", "C2", "İdiomlar", "İş gezisinde dostlarını da görüp bir taşla iki kuş vurdu.", "İş səfərində dostlarını da görüb bir güllə ilə iki dovşan vurdu.")
    )

    val turkishPhrases: List<StarterPhraseItem> = listOf(
        StarterPhraseItem("Nasılsınız? — İyiyim, teşekkür ederim.", "Necəsiniz? — Yaxşıyam, təşəkkür edirəm.", "/nasɯɫˈsɯnɯz/", "😊", "A1 • Rəsmi hal-əhval"),
        StarterPhraseItem("Benim adım Ali, memnun oldum.", "Mənim adım Əlidir, tanışlığımıza şad oldum.", "/beˈnim aˈdɯm aˈli/", "🪪", "A1 • Özünü təqdim etmə"),
        StarterPhraseItem("Bu ne kadar?", "Bu neçəyədir?", "/bu ne kaˈdaɾ/", "💳", "A1 • Alış-veriş"),
        StarterPhraseItem("Bir çay alabilir miyim?", "Bir çay ala bilərəmmi?", "/biɾ tʃaj aɫabiˈliɾ mijim/", "🍵", "A1 • Kafe / Restoran"),
        StarterPhraseItem("Anlamadım, tekrar eder misiniz?", "Başa düşmədim, təkrar edərsinizmi?", "/anɫaˈmadɯm/", "🔁", "A1 • Kömək istəmək"),
        StarterPhraseItem("Afiyet olsun!", "Nuş olsun!", "/aːfiˈjet oɫˈsun/", "🍽️", "A1 • Yeməkdə"),
        StarterPhraseItem("Kolay gelsin!", "Uğurlar / Yorulmayasınız!", "/koˈɫaj ɟelˈsin/", "💪", "A2 • İşləyən adama nəzakətli salam"),
        StarterPhraseItem("Geçmiş olsun!", "Keçmiş olsun / Şəfa tapın!", "/ɟetʃˈmiʃ oɫˈsun/", "💐", "A2 • Xəstə və ya çətinlik yaşayana"),
        StarterPhraseItem("Elinize sağlık!", "Əlinizə sağlıq!", "/eliniˈze saːˈɫɯk/", "👨‍🍳", "A2 • Yemək hazırlayana təşəkkür"),
        StarterPhraseItem("Havaalanına nasıl gidebilirim?", "Hava limanına necə gedə bilərəm?", "/havaːɫanɯˈna nasɯɫ/", "✈️", "A2 • İstiqamət soruşmaq"),
        StarterPhraseItem("Hesabı alabilir miyiz?", "Hesabı ala bilərikmi?", "/hesaˈbɯ aɫabiˈliɾ mijiz/", "🧾", "A2 • Restoran"),
        StarterPhraseItem("Biraz daha yavaş konuşabilir misiniz?", "Bir az daha yavaş danışa bilərsinizmi?", "/biˈɾaz daˈha jaˈvaʃ/", "🐢", "A2 • Ünsiyyət"),
        StarterPhraseItem("Bana göre bu çok mantıklı.", "Məncə bu çox məntiqlidir.", "/baˈna ɟœˈɾe/", "💡", "B1 • Fikir bildirmə"),
        StarterPhraseItem("Aynı fikirdeyim.", "Eyni fikirdəyəm.", "/ajˈnɯ ficiɾdeˈjim/", "👍", "B1 • Razılaşma"),
        StarterPhraseItem("Size katılmıyorum.", "Sizinlə razı deyiləm.", "/siˈze katɯɫmɯˈjoɾum/", "🤔", "B1 • Nəzakətli etiraz"),
        StarterPhraseItem("Vaktiniz varsa görüşelim.", "Vaxtınız varsa görüşək.", "/vactiˈniz vaɾˈsa/", "📅", "B1 • Planlama"),
        StarterPhraseItem("Kusura bakmayın, biraz geciktim.", "Bağışlayın, bir az gecikdim.", "/kusuˈɾa bakmaˈjɯn/", "⏱️", "B1 • Üzr"),
        StarterPhraseItem("Şu an müsait değilim.", "Hazırda uyğun/boş deyiləm.", "/ʃu an mysaːˈit deˈjilim/", "📵", "B1 • Telefon / İş"),
        StarterPhraseItem("Bu konuyu detaylıca değerlendirelim.", "Bu mövzunu ətraflı dəyərləndirək.", "/bu konuˈju/", "📊", "B2 • İş görüşməsi"),
        StarterPhraseItem("Hem hızlı hem de güvenilir bir çözüm.", "Həm sürətli, həm də etibarlı bir həll.", "/hem hɯzˈɫɯ/", "⚙️", "B2 • Təqdimat"),
        StarterPhraseItem("Sözün kısası, anlaşmaya vardık.", "Sözün qısası, razılığa gəldik.", "/sœˈzyn kɯsaˈsɯ/", "🤝", "B2 • Xülasə"),
        StarterPhraseItem("Her şeye rağmen vazgeçmedik.", "Hər şeyə baxmayaraq vaz keçmədik.", "/heɾ ʃeˈje ɾaːˈmen/", "🔥", "B2 • Motivasiya"),
        StarterPhraseItem("Bu yaklaşımın uzun vadeli etkileri var.", "Bu yanaşmanın uzunmüddətli təsirləri var.", "/bu jakɫaʃɯˈmɯn/", "🏛️", "C1 • Akademik"),
        StarterPhraseItem("Zamanla her şey yerli yerine oturur.", "Zamanla hər şey öz yerini tapar.", "/zamanˈɫa heɾ ʃej/", "🌿", "C2 • Deyim / Müdriklik")
    )
}
