package com.example.data.content

/**
 * Authentically researched starter course packs for Batch 1 new languages:
 * - Turkish (`tr`): 29 official TDK letters + reading rules + verified starter words & phrases
 * - French (`fr`): 26 official letters + nasal/accent/silent-ending rules + verified words & phrases
 * - Spanish (`es_es`): 27 official RAE letters + ñ/ll/rr/c/z/g/j/h/qu rules + verified words & phrases
 * - Italian (`it`): 21 native letters + c/g/ch/gh/ci/gi/sc/gl/gn/z/gemination rules + verified words & phrases
 */
object StarterCoursesData {

    val packs: Map<String, StarterCoursePack> = mapOf(
        "tr" to turkishPack(),
        "fr" to frenchPack(),
        "es_es" to spanishPack(),
        "it" to italianPack()
    )

    private fun turkishPack() = StarterCoursePack(
        courseId = "tr",
        bcp47 = "tr-TR",
        letters = listOf(
            AlphabetLetterInfo("A", "A", "a", "a", "/a/", "[Sa] - sait", true, "Açıq və qalın «a» səsidir.", listOf(PhoneticExample("araba", "maşın", "🚗", "a", "/aɾaˈba/"))),
            AlphabetLetterInfo("B", "B", "b", "be", "/b/", "[Sam] - samit", false, "Aydın «b» samitidir.", listOf(PhoneticExample("balık", "balıq", "🐟", "b", "/baˈɫɯk/"))),
            AlphabetLetterInfo("C", "C", "c", "ce", "/dʒ/", "[Sam] - samit", false, "Azərbaycan dilindəki «c» kimi oxunur.", listOf(PhoneticExample("cam", "şüşə", "🪟", "c", "/dʒam/"))),
            AlphabetLetterInfo("Ç", "Ç", "ç", "çe", "/tʃ/", "[Sam] - samit", false, "Azərbaycan dilindəki «ç» səsidir.", listOf(PhoneticExample("çay", "çay", "🍵", "ç", "/tʃaj/"))),
            AlphabetLetterInfo("D", "D", "d", "de", "/d/", "[Sam] - samit", false, "Aydın «d» samitidir.", listOf(PhoneticExample("dil", "dil", "🗣️", "d", "/dil/"))),
            AlphabetLetterInfo("E", "E", "e", "e", "/e/", "[Sa] - sait", true, "İncə «e» (bəzi sözlərdə «ə»yə yaxın) səsidir.", listOf(PhoneticExample("ev", "ev", "🏠", "e", "/ev/"))),
            AlphabetLetterInfo("F", "F", "f", "fe", "/f/", "[Sam] - samit", false, "Aydın «f» samitidir.", listOf(PhoneticExample("fil", "fil", "🐘", "f", "/fil/"))),
            AlphabetLetterInfo("G", "G", "g", "ge", "/ɡ/", "[Sam] - samit", false, "Qalın saitlərlə [ɡ], incə saitlərlə yumşaq [ɟ] oxunur.", listOf(PhoneticExample("göz", "göz", "👁️", "g", "/ɟœz/"))),
            AlphabetLetterInfo("Ğ", "Ğ", "ğ", "yumuşak g", "/ː/", "[Sam] - yumşaq g", false, "Söz başında işlənmir; özündən əvvəlki saiti uzadır (dağ → daa).", listOf(PhoneticExample("dağ", "dağ", "⛰️", "ğ", "/daː/"))),
            AlphabetLetterInfo("H", "H", "h", "he", "/h/", "[Sam] - samit", false, "Yumşaq nəfəsli «h» kimi oxunur.", listOf(PhoneticExample("hava", "hava", "🌤️", "h", "/haˈva/"))),
            AlphabetLetterInfo("I", "I", "ı", "ı", "/ɯ/", "[Sa] - sait", true, "Nöqtəsiz qalın «ı» səsidir; böyük forması «I» yazılır.", listOf(PhoneticExample("ılık", "ılıq", "🌡️", "ı", "/ɯˈɫɯk/"))),
            AlphabetLetterInfo("İ", "İ", "i", "i", "/i/", "[Sa] - sait", true, "Nöqtəli incə «i» səsidir; böyük forması «İ» yazılır.", listOf(PhoneticExample("iki", "iki", "2️⃣", "i", "/iˈci/"))),
            AlphabetLetterInfo("J", "J", "j", "je", "/ʒ/", "[Sam] - samit", false, "Azərbaycan dilindəki «j» (alınma sözlərdə).", listOf(PhoneticExample("plaj", "çimərlik", "🏖️", "j", "/pɫaʒ/"))),
            AlphabetLetterInfo("K", "K", "k", "ke", "/k/", "[Sam] - samit", false, "Qalın saitlərlə [k], incə saitlərlə incə [c] kimi oxunur.", listOf(PhoneticExample("kitap", "kitab", "📘", "k", "/ciˈtap/"))),
            AlphabetLetterInfo("L", "L", "l", "le", "/l/", "[Sam] - samit", false, "İncə saitlərlə [l], qalın saitlərlə [ɫ] oxunur.", listOf(PhoneticExample("limon", "limon", "🍋", "l", "/liˈmon/"))),
            AlphabetLetterInfo("M", "M", "m", "me", "/m/", "[Sam] - samit", false, "Aydın «m» samitidir.", listOf(PhoneticExample("masa", "masa", "🪑", "m", "/maˈsa/"))),
            AlphabetLetterInfo("N", "N", "n", "ne", "/n/", "[Sam] - samit", false, "Aydın «n» samitidir.", listOf(PhoneticExample("nar", "nar", "🍎", "n", "/naɾ/"))),
            AlphabetLetterInfo("O", "O", "o", "o", "/o/", "[Sa] - sait", true, "Qalın dodaqlanan «o» saitidir.", listOf(PhoneticExample("orman", "meşə", "🌲", "o", "/oɾˈman/"))),
            AlphabetLetterInfo("Ö", "Ö", "ö", "ö", "/œ/", "[Sa] - sait", true, "Azərbaycan dilindəki «ö» səsinə tam uyğundur.", listOf(PhoneticExample("ördek", "ördək", "🦆", "ö", "/œɾˈdec/"))),
            AlphabetLetterInfo("P", "P", "p", "pe", "/p/", "[Sam] - samit", false, "Aydın «p» samitidir.", listOf(PhoneticExample("para", "pul", "💰", "p", "/paˈɾa/"))),
            AlphabetLetterInfo("R", "R", "r", "re", "/ɾ/", "[Sam] - samit", false, "Yüngül toxunuşlu «r» (titrək tək vuruşlu).", listOf(PhoneticExample("renk", "rəng", "🎨", "r", "/ɾeɲc/"))),
            AlphabetLetterInfo("S", "S", "s", "se", "/s/", "[Sam] - samit", false, "Həmişə kar [s] kimi oxunur (heç vaxt «z» olmur).", listOf(PhoneticExample("su", "su", "💧", "s", "/su/"))),
            AlphabetLetterInfo("Ş", "Ş", "ş", "şe", "/ʃ/", "[Sam] - samit", false, "Azərbaycan dilindəki «ş» səsidir.", listOf(PhoneticExample("şimdi", "indi", "⏱️", "ş", "/ʃimˈdi/"))),
            AlphabetLetterInfo("T", "T", "t", "te", "/t/", "[Sam] - samit", false, "Aydın kar «t» samitidir.", listOf(PhoneticExample("top", "top", "⚽", "t", "/top/"))),
            AlphabetLetterInfo("U", "U", "u", "u", "/u/", "[Sa] - sait", true, "Qalın dodaqlanan «u» saitidir.", listOf(PhoneticExample("uçak", "təyyarə", "✈️", "u", "/uˈtʃak/"))),
            AlphabetLetterInfo("Ü", "Ü", "ü", "ü", "/y/", "[Sa] - sait", true, "Azərbaycan dilindəki «ü» səsidir.", listOf(PhoneticExample("üzüm", "üzüm", "🍇", "ü", "/yˈzym/"))),
            AlphabetLetterInfo("V", "V", "v", "ve", "/v/", "[Sam] - samit", false, "Aydın «v» samitidir.", listOf(PhoneticExample("vagon", "vaqon", "🚃", "v", "/vaˈɡon/"))),
            AlphabetLetterInfo("Y", "Y", "y", "ye", "/j/", "[Sam] - samit", false, "Həmişə «y» samitidir.", listOf(PhoneticExample("yol", "yol", "🛣️", "y", "/joɫ/"))),
            AlphabetLetterInfo("Z", "Z", "z", "ze", "/z/", "[Sam] - samit", false, "Aydın cingiltili «z» səsidir.", listOf(PhoneticExample("zaman", "zaman", "⏰", "z", "/zaˈman/")))
        ),
        rules = listOf(
            PhoneticRuleItem("tr_soft_g", "Ğ", "ː", "Yumuşaq G (ğ) qaydası", "TDK-ya görə «ğ» söz başında gəlmir; özündən əvvəlki saiti uzadır (dağ, yağmur), iki sait arasında isə incə keçid yaradır (değil).", listOf(
                PhoneticExample("dağ", "dağ", "⛰️", "ğ", "/daː/"),
                PhoneticExample("yağmur", "yağış", "🌧️", "ğ", "/jaːˈmuɾ/"),
                PhoneticExample("değil", "deyil", "🚫", "ğ", "/deˈjil/")
            )),
            PhoneticRuleItem("tr_i_dot", "I / İ", "ɯ / i", "Nöqtəsiz I və Nöqtəli İ", "Türkcədə «I / ı» qalın nöqtəsiz sait (Ispanak), «İ / i» isə incə nöqtəli saitdir (İstanbul). Böyük-kiçik yazılışda nöqtə mütləq qorunur!", listOf(
                PhoneticExample("ılık", "ılıq", "🌡️", "ı", "/ɯˈɫɯk/"),
                PhoneticExample("iki", "iki", "2️⃣", "i", "/iˈci/")
            )),
            PhoneticRuleItem("tr_vowel_harmony", "Saitlər", "a/ı/o/u", "Böyük Sait Uyumu", "Qalın saitlər (a, ı, o, u) və incə saitlər (e, i, ö, ü) bir-biri ilə ahəng təşkil edir. Şəkilçilər son hecadakı saitə uyğun seçilir (ev-ler, okul-lar).", listOf(
                PhoneticExample("evler", "evlər", "🏘️", "e", "/evˈleɾ/"),
                PhoneticExample("okullar", "məktəblər", "🏫", "a", "/okuɫˈɫaɾ/")
            )),
            PhoneticRuleItem("tr_c_s", "C / Ç / Ş", "dʒ/tʃ/ʃ", "Xüsusi hərf səsləri", "Türk əlifbasında «C» həmişə [dʒ] (cam), «Ç» [tʃ] (çay), «Ş» isə [ʃ] (şimdi) kimi oxunur; Q, W, X əlifbaya daxil deyil.", listOf(
                PhoneticExample("cam", "şüşə", "🪟", "c", "/dʒam/"),
                PhoneticExample("çay", "çay", "🍵", "ç", "/tʃaj/"),
                PhoneticExample("şimdi", "indi", "⏱️", "ş", "/ʃimˈdi/")
            ))
        ),
        words = listOf(
            StarterWordItem("Merhaba", "Salam", "/meɾhaˈba/", "👋", "Salamlaşma"),
            StarterWordItem("Teşekkür ederim", "Təşəkkür edirəm", "/teʃecˈcyɾ edeˈɾim/", "🙏", "Nəzakət"),
            StarterWordItem("Evet", "Bəli", "/eˈvet/", "✅", "Əsas"),
            StarterWordItem("Hayır", "Xeyr", "/haˈjɯɾ/", "❌", "Əsas"),
            StarterWordItem("Su", "Su", "/su/", "💧", "Yemək-İçmək"),
            StarterWordItem("Ekmek", "Çörək", "/ecˈmec/", "🍞", "Yemək-İçmək"),
            StarterWordItem("Çay", "Çay", "/tʃaj/", "🍵", "Yemək-İçmək"),
            StarterWordItem("Kahve", "Qəhvə", "/kahˈve/", "☕", "Yemək-İçmək"),
            StarterWordItem("Ev", "Ev", "/ev/", "🏠", "Gündəlik"),
            StarterWordItem("Kitap", "Kitab", "/ciˈtap/", "📘", "Təhsil"),
            StarterWordItem("Arkadaş", "Dost", "/aɾkaˈdaʃ/", "🤝", "İnsanlar"),
            StarterWordItem("Okul", "Məktəb", "/oˈkuɫ/", "🏫", "Təhsil")
        ),
        phrases = listOf(
            StarterPhraseItem("Nasılsınız?", "Necəsiniz?", "/nasɯɫˈsɯnɯz/", "😊", "Rəsmi və nəzakətli hal-əhval."),
            StarterPhraseItem("Benim adım Ali.", "Mənim adım Əlidir.", "/beˈnim aˈdɯm aˈli/", "🪪", "Özünü təqdim etmə."),
            StarterPhraseItem("Günaydın!", "Sabahınız xeyir!", "/ɡyˈnajdɯn/", "🌅", "Səhər salamlaşması."),
            StarterPhraseItem("İyi akşamlar!", "Axşamınız xeyir!", "/iˈji akʃamˈɫaɾ/", "🌆", "Axşam salamlaşması."),
            StarterPhraseItem("Bu ne kadar?", "Bu neçəyədir?", "/bu ne kaˈdaɾ/", "💳", "Mağazada qiymət soruşmaq üçün."),
            StarterPhraseItem("Görüşürüz!", "Görüşərik!", "/ɟœɾyˈʃyɾyz/", "👋", "Səmimi vidalaşma.")
        )
    )

    private fun frenchPack() = StarterCoursePack(
        courseId = "fr",
        bcp47 = "fr-FR",
        letters = listOf(
            AlphabetLetterInfo("A", "A", "a", "a", "/a/", "[Sa] - sait", true, "Aydın «a» səsidir; an/am birləşməsində burun sait [ɑ̃] olur.", listOf(PhoneticExample("ami", "dost", "🤝", "a", "/ami/"))),
            AlphabetLetterInfo("B", "B", "b", "bé", "/be/", "[Sam] - samit", false, "Aydın [b] samitidir.", listOf(PhoneticExample("bonjour", "salam", "👋", "b", "/bɔ̃ʒuʁ/"))),
            AlphabetLetterInfo("C", "C", "c", "cé", "/se/", "[Sam] - samit", false, "e, i, y qarşısında və ç kimi [s], a, o, u qarşısında [k] oxunur.", listOf(PhoneticExample("café", "qəhvə", "☕", "c", "/kafe/"))),
            AlphabetLetterInfo("D", "D", "d", "dé", "/de/", "[Sam] - samit", false, "Söz başında [d], söz sonunda isə çox vaxt səssizdir (froid).", listOf(PhoneticExample("dame", "xanım", "👩", "d", "/dam/"))),
            AlphabetLetterInfo("E", "E", "e", "e", "/ə/", "[Sa] - sait", true, "é [e] qapalı, è/ê [ɛ] açıq oxunur; söz sonundakı tək e adətən səssizdir.", listOf(PhoneticExample("été", "yay", "☀️", "é", "/ete/"))),
            AlphabetLetterInfo("F", "F", "f", "effe", "/ɛf/", "[Sam] - samit", false, "Aydın [f] səsidir; söz sonunda da adətən oxunur (neuf).", listOf(PhoneticExample("fleur", "gül", "🌸", "f", "/flœʁ/"))),
            AlphabetLetterInfo("G", "G", "g", "gé", "/ʒe/", "[Sam] - samit", false, "e, i, y qarşısında [ʒ] («j»), gn birləşməsində isə [ɲ] oxunur.", listOf(PhoneticExample("gare", "vağzal", "🚉", "g", "/ɡaʁ/"))),
            AlphabetLetterInfo("H", "H", "h", "hache", "/aʃ/", "[Sam] - samit", false, "Fransız dilində h səssizdir — tələffüz olunmur!", listOf(PhoneticExample("hôtel", "otel", "🏨", "h", "/otɛl/"))),
            AlphabetLetterInfo("I", "I", "i", "i", "/i/", "[Sa] - sait", true, "Aydın [i] səsidir; in/im isə burun sait [ɛ̃] verir.", listOf(PhoneticExample("île", "ada", "🏝️", "î", "/il/"))),
            AlphabetLetterInfo("J", "J", "j", "ji", "/ʒi/", "[Sam] - samit", false, "Həmişə yumşaq «j» [ʒ] kimi oxunur.", listOf(PhoneticExample("jour", "gün", "☀️", "j", "/ʒuʁ/"))),
            AlphabetLetterInfo("K", "K", "k", "ka", "/ka/", "[Sam] - samit", false, "Alınma sözlərdə [k] səsidir.", listOf(PhoneticExample("kilo", "kiloqram", "⚖️", "k", "/kilo/"))),
            AlphabetLetterInfo("L", "L", "l", "elle", "/ɛl/", "[Sam] - samit", false, "Yumşaq [l] səsi kimi oxunur.", listOf(PhoneticExample("lune", "ay", "🌙", "l", "/lyn/"))),
            AlphabetLetterInfo("M", "M", "m", "emme", "/ɛm/", "[Sam] - samit", false, "Saitdən sonra burun sait yarada bilər (temps).", listOf(PhoneticExample("mer", "dəniz", "🌊", "m", "/mɛʁ/"))),
            AlphabetLetterInfo("N", "N", "n", "enne", "/ɛn/", "[Sam] - samit", false, "Eyni hecada saitdən sonra gələndə burun saiti yaradır.", listOf(PhoneticExample("nez", "burun", "👃", "n", "/ne/"))),
            AlphabetLetterInfo("O", "O", "o", "o", "/o/", "[Sa] - sait", true, "oi → [wa], ou → [u], on → burun [ɔ̃] kimi oxunur.", listOf(PhoneticExample("orange", "portağal", "🍊", "o", "/ɔʁɑ̃ʒ/"))),
            AlphabetLetterInfo("P", "P", "p", "pé", "/pe/", "[Sam] - samit", false, "Söz sonunda çox vaxt səssizdir (coup).", listOf(PhoneticExample("pain", "çörək", "🥖", "p", "/pɛ̃/"))),
            AlphabetLetterInfo("Q", "Q", "q", "qu", "/ky/", "[Sam] - samit", false, "Adətən qu kimi yazılır və [k] oxunur (u səssizdir).", listOf(PhoneticExample("quatre", "dörd", "4️⃣", "qu", "/katʁ/"))),
            AlphabetLetterInfo("R", "R", "r", "erre", "/ɛʁ/", "[Sam] - samit", false, "Boğazın arxasında yumşaq [ʁ] səsi ilə deyilir.", listOf(PhoneticExample("rouge", "qırmızı", "🔴", "r", "/ʁuʒ/"))),
            AlphabetLetterInfo("S", "S", "s", "esse", "/ɛs/", "[Sam] - samit", false, "Söz sonunda adətən səssizdir; iki sait arasında [z] oxunur.", listOf(PhoneticExample("soleil", "günəş", "☀️", "s", "/sɔlɛj/"))),
            AlphabetLetterInfo("T", "T", "t", "té", "/te/", "[Sam] - samit", false, "Söz sonunda çox vaxt səssizdir (petit).", listOf(PhoneticExample("table", "masa", "🪑", "t", "/tabl/"))),
            AlphabetLetterInfo("U", "U", "u", "u", "/y/", "[Sa] - sait", true, "Tək «u» Azərbaycan dilindəki «ü» [y] səsinə yaxındır!", listOf(PhoneticExample("lune", "ay", "🌙", "u", "/lyn/"))),
            AlphabetLetterInfo("V", "V", "v", "vé", "/ve/", "[Sam] - samit", false, "Aydın [v] samitidir.", listOf(PhoneticExample("ville", "şəhər", "🏙️", "v", "/vil/"))),
            AlphabetLetterInfo("W", "W", "w", "double vé", "/dubləve/", "[Sam] - samit", false, "Alınma sözlərdə [v] və ya [w] oxunur.", listOf(PhoneticExample("wagon", "vaqon", "🚃", "w", "/vaɡɔ̃/"))),
            AlphabetLetterInfo("X", "X", "x", "ixe", "/iks/", "[Sam] - samit", false, "Söz sonunda çox vaxt səssizdir (prix).", listOf(PhoneticExample("taxi", "taksi", "🚕", "x", "/taksi/"))),
            AlphabetLetterInfo("Y", "Y", "y", "i grec", "/iɡʁɛk/", "[Sa] - sait", true, "Adətən [i] və ya [j] kimi oxunur.", listOf(PhoneticExample("yeux", "gözlər", "👀", "y", "/jø/"))),
            AlphabetLetterInfo("Z", "Z", "z", "zède", "/zɛd/", "[Sam] - samit", false, "Söz sonunda əsasən səssizdir (nez → [ne]).", listOf(PhoneticExample("zéro", "sıfır", "0️⃣", "z", "/zeʁo/")))
        ),
        rules = listOf(
            PhoneticRuleItem("fr_nasal", "an/on/in", "ɑ̃/ɔ̃/ɛ̃", "Burun saitləri (Nasal vowels)", "Eyni hecada saitdən sonra «n» və ya «m» gələndə samit ayrı oxunmur, səs burundan çıxır: an/en [ɑ̃], on [ɔ̃], in/ain [ɛ̃].", listOf(
                PhoneticExample("enfant", "uşaq", "🧒", "an", "/ɑ̃fɑ̃/"),
                PhoneticExample("bon", "yaxşı", "👍", "on", "/bɔ̃/"),
                PhoneticExample("pain", "çörək", "🥖", "ain", "/pɛ̃/")
            )),
            PhoneticRuleItem("fr_oi_ou_eau", "oi/ou/eau", "wa/u/o", "Sait birləşmələri (oi, ou, eau)", "Fransızcada «oi» → [wa], «ou» → [u], «au / eau» isə qapalı [o] kimi oxunur.", listOf(
                PhoneticExample("moi", "mən", "👤", "oi", "/mwa/"),
                PhoneticExample("rouge", "qırmızı", "🔴", "ou", "/ʁuʒ/"),
                PhoneticExample("bateau", "gəmi", "⛵", "eau", "/bato/")
            )),
            PhoneticRuleItem("fr_accents", "é / è / ê / ç", "e/ɛ/s", "Aksentlər və sediya (ç)", "«é» qapalı [e], «è / ê» açıq [ɛ], «ç» isə a, o, u qarşısında yumşaq [s] kimi oxunur (français).", listOf(
                PhoneticExample("été", "yay", "☀️", "é", "/ete/"),
                PhoneticExample("mère", "ana", "👩", "è", "/mɛʁ/"),
                PhoneticExample("français", "fransızca", "🇫🇷", "ç", "/fʁɑ̃sɛ/")
            )),
            PhoneticRuleItem("fr_ch_gn", "ch / gn", "ʃ / ɲ", "ch və gn birləşmələri", "«ch» həmişə [ʃ] («ş»), «gn» isə yumşaq [ɲ] («ny») kimi oxunur.", listOf(
                PhoneticExample("chat", "pişik", "🐱", "ch", "/ʃa/"),
                PhoneticExample("montagne", "dağ", "⛰️", "gn", "/mɔ̃taɲ/")
            )),
            PhoneticRuleItem("fr_silent_end", "Son samit", "∅", "Səssiz son samitlər (C-R-F-L istisnası)", "Fransızcada söz sonundakı s, t, d, p, x, z adətən oxunmur (les, petit, prix); C, R, F, L isə çox vaxt tələffüz olunur (sac, mer, neuf, sel).", listOf(
                PhoneticExample("petit", "kiçik", "🔹", "t", "/pti/"),
                PhoneticExample("prix", "qiymət", "🏷️", "x", "/pʁi/"),
                PhoneticExample("mer", "dəniz", "🌊", "r", "/mɛʁ/")
            ))
        ),
        words = listOf(
            StarterWordItem("Bonjour", "Salam", "/bɔ̃ʒuʁ/", "👋", "Salamlaşma"),
            StarterWordItem("Merci", "Təşəkkür", "/mɛʁsi/", "🙏", "Nəzakət"),
            StarterWordItem("Oui", "Bəli", "/wi/", "✅", "Əsas"),
            StarterWordItem("Non", "Xeyr", "/nɔ̃/", "❌", "Əsas"),
            StarterWordItem("Eau", "Su", "/o/", "💧", "Yemək-İçmək"),
            StarterWordItem("Pain", "Çörək", "/pɛ̃/", "🥖", "Yemək-İçmək"),
            StarterWordItem("Café", "Qəhvə", "/kafe/", "☕", "Yemək-İçmək"),
            StarterWordItem("Chat", "Pişik", "/ʃa/", "🐱", "Gündəlik"),
            StarterWordItem("Maison", "Ev", "/mɛzɔ̃/", "🏠", "Gündəlik"),
            StarterWordItem("Livre", "Kitab", "/livʁ/", "📘", "Təhsil"),
            StarterWordItem("Ami", "Dost", "/ami/", "🤝", "İnsanlar"),
            StarterWordItem("Ville", "Şəhər", "/vil/", "🏙️", "Səyahət")
        ),
        phrases = listOf(
            StarterPhraseItem("Comment allez-vous ?", "Necəsiniz?", "/kɔmɑ̃t‿ale vu/", "😊", "Nəzakətli rəsmi müraciət."),
            StarterPhraseItem("Je m’appelle Ali.", "Mənim adım Əlidir.", "/ʒə mapɛl ali/", "🪪", "Özünü təqdim etmə."),
            StarterPhraseItem("S’il vous plaît.", "Zəhmət olmasa.", "/sil vu plɛ/", "🙏", "Nəzakətli xahiş."),
            StarterPhraseItem("Excusez-moi.", "Bağışlayın.", "/ɛkskyze mwa/", "🙇", "Üzr və diqqət çəkmək üçün."),
            StarterPhraseItem("Combien ça coûte ?", "Bu neçəyədir?", "/kɔ̃bjɛ̃ sa kut/", "💳", "Qiymət soruşmaq üçün."),
            StarterPhraseItem("Au revoir !", "Sağ olun / Görüşərik!", "/o ʁəvwaʁ/", "👋", "Vidalaşma.")
        )
    )

    private fun spanishPack() = StarterCoursePack(
        courseId = "es_es",
        bcp47 = "es-ES",
        letters = listOf(
            AlphabetLetterInfo("A", "A", "a", "a", "/a/", "[Sa] - sait", true, "Həmişə aydın «a» kimi oxunur.", listOf(PhoneticExample("agua", "su", "💧", "a", "/ˈaɣwa/"))),
            AlphabetLetterInfo("B", "B", "b", "be", "/b/", "[Sam] - samit", false, "İspancada b və v eyni səsi verir ([b] və ya yumşaq [β]).", listOf(PhoneticExample("barco", "qayıq", "⛵", "b", "/ˈbaɾko/"))),
            AlphabetLetterInfo("C", "C", "c", "ce", "/θ/ / /k/", "[Sam] - samit", false, "a, o, u qarşısında [k]; e, i qarşısında İspaniyada [θ], Latın Amerikasında [s] oxunur.", listOf(PhoneticExample("casa", "ev", "🏠", "c", "/ˈkasa/"))),
            AlphabetLetterInfo("D", "D", "d", "de", "/d/", "[Sam] - samit", false, "Aydın «d», iki sait arasında isə yumşaq [ð].", listOf(PhoneticExample("día", "gün", "☀️", "d", "/ˈdia/"))),
            AlphabetLetterInfo("E", "E", "e", "e", "/e/", "[Sa] - sait", true, "Həmişə sabit [e] saitidir.", listOf(PhoneticExample("escuela", "məktəb", "🏫", "e", "/esˈkwela/"))),
            AlphabetLetterInfo("F", "F", "f", "efe", "/f/", "[Sam] - samit", false, "Aydın [f] səsidir.", listOf(PhoneticExample("flor", "gül", "🌸", "f", "/floɾ/"))),
            AlphabetLetterInfo("G", "G", "g", "ge", "/ɡ/ / /x/", "[Sam] - samit", false, "a, o, u qarşısında [ɡ], e, i qarşısında isə sərt boğaz [x] kimi oxunur.", listOf(PhoneticExample("gato", "pişik", "🐱", "g", "/ˈɡato/"))),
            AlphabetLetterInfo("H", "H", "h", "hache", "∅", "[Sam] - səssiz", false, "RAE qaydasına görə ispan sözlərində «h» tamamilə səssizdir!", listOf(PhoneticExample("hola", "salam", "👋", "h", "/ˈola/"))),
            AlphabetLetterInfo("I", "I", "i", "i", "/i/", "[Sa] - sait", true, "Həmişə sabit [i] saitidir.", listOf(PhoneticExample("isla", "ada", "🏝️", "i", "/ˈisla/"))),
            AlphabetLetterInfo("J", "J", "j", "jota", "/x/", "[Sam] - samit", false, "Azərbaycan dilindəki sərt «x» kimi oxunur.", listOf(PhoneticExample("jamón", "vetçina", "🍖", "j", "/xaˈmon/"))),
            AlphabetLetterInfo("K", "K", "k", "ka", "/k/", "[Sam] - samit", false, "Əsasən alınma sözlərdə [k].", listOf(PhoneticExample("kilo", "kilo", "⚖️", "k", "/ˈkilo/"))),
            AlphabetLetterInfo("L", "L", "l", "ele", "/l/", "[Sam] - samit", false, "Qoşa «ll» əksər bölgələrdə [ʝ] («y») kimi oxunur.", listOf(PhoneticExample("libro", "kitab", "📘", "l", "/ˈliβɾo/"))),
            AlphabetLetterInfo("M", "M", "m", "eme", "/m/", "[Sam] - samit", false, "Aydın [m] samitidir.", listOf(PhoneticExample("mesa", "masa", "🪑", "m", "/ˈmesa/"))),
            AlphabetLetterInfo("N", "N", "n", "ene", "/n/", "[Sam] - samit", false, "Aydın [n] samitidir.", listOf(PhoneticExample("noche", "gecə", "🌃", "n", "/ˈnotʃe/"))),
            AlphabetLetterInfo("Ñ", "Ñ", "ñ", "eñe", "/ɲ/", "[Sam] - xüsusi samit", false, "İspan əlifbasına məxsus [ɲ] («ny») səsidir.", listOf(PhoneticExample("niño", "uşaq", "🧒", "ñ", "/ˈniɲo/"))),
            AlphabetLetterInfo("O", "O", "o", "o", "/o/", "[Sa] - sait", true, "Həmişə sabit [o] səsidir.", listOf(PhoneticExample("ojo", "göz", "👁️", "o", "/ˈoxo/"))),
            AlphabetLetterInfo("P", "P", "p", "pe", "/p/", "[Sam] - samit", false, "Aydın [p] səsidir.", listOf(PhoneticExample("pan", "çörək", "🍞", "p", "/pan/"))),
            AlphabetLetterInfo("Q", "Q", "q", "cu", "/k/", "[Sam] - samit", false, "qu + e/i birləşməsində u səssiz qalır, [k] kimi oxunur (queso).", listOf(PhoneticExample("queso", "pendir", "🧀", "qu", "/ˈkeso/"))),
            AlphabetLetterInfo("R", "R", "r", "erre", "/ɾ/ / /r/", "[Sam] - samit", false, "Söz başında və qoşa «rr» titrək [r], ortada tək r yumşaq [ɾ] oxunur.", listOf(PhoneticExample("perro", "it", "🐶", "rr", "/ˈpero/"))),
            AlphabetLetterInfo("S", "S", "s", "ese", "/s/", "[Sam] - samit", false, "Həmişə aydın [s] səsidir.", listOf(PhoneticExample("sol", "günəş", "☀️", "s", "/sol/"))),
            AlphabetLetterInfo("T", "T", "t", "te", "/t/", "[Sam] - samit", false, "Aydın [t] samitidir.", listOf(PhoneticExample("té", "çay", "🍵", "t", "/te/"))),
            AlphabetLetterInfo("U", "U", "u", "u", "/u/", "[Sa] - sait", true, "Sabit [u] saitidir (qu/gu + e/i istisna olmaqla).", listOf(PhoneticExample("uno", "bir", "1️⃣", "u", "/ˈuno/"))),
            AlphabetLetterInfo("V", "V", "v", "uve", "/b/", "[Sam] - samit", false, "Müasir ispan dilində «b» ilə tam eyni tələffüz olunur!", listOf(PhoneticExample("vuelta", "dönüş", "↪️", "v", "/ˈbwelta/"))),
            AlphabetLetterInfo("W", "W", "w", "uve doble", "/w/", "[Sam] - samit", false, "Alınma sözlərdə [w] və ya [β].", listOf(PhoneticExample("wifi", "wi-fi", "📶", "w", "/ˈwifi/"))),
            AlphabetLetterInfo("X", "X", "x", "equis", "/ks/", "[Sam] - samit", false, "Əsasən [ks] kimi oxunur (México sözündə [x]).", listOf(PhoneticExample("taxi", "taksi", "🚕", "x", "/ˈtaksi/"))),
            AlphabetLetterInfo("Y", "Y", "y", "ye", "/ʝ/", "[Sam] - samit", false, "Tək işlənəndə («y» = və) [i] kimi oxunur.", listOf(PhoneticExample("yo", "mən", "👤", "y", "/ʝo/"))),
            AlphabetLetterInfo("Z", "Z", "z", "zeta", "/θ/ / /s/", "[Sam] - samit", false, "İspaniyada dişarası [θ], Latın Amerikasında isə [s] oxunur.", listOf(PhoneticExample("zapato", "ayaqqabı", "👟", "z", "/θaˈpato/")))
        ),
        rules = listOf(
            PhoneticRuleItem("es_c_z", "C / Z", "θ / s", "C (e/i) və Z qaydası", "Standart İspaniyada «ce, ci, z» dişarası [θ] (ingilis th kimi), Latın Amerikasında isə [s] (seseo) kimi tələffüz olunur. «ca, co, cu» həmişə [k] səsidir.", listOf(
                PhoneticExample("casa", "ev", "🏠", "c", "/ˈkasa/"),
                PhoneticExample("zapato", "ayaqqabı", "👟", "z", "/θaˈpato/")
            )),
            PhoneticRuleItem("es_h_silent", "H", "∅", "Səssiz H (hache)", "RAE qaydasına əsasən ispan sözlərində «h» heç vaxt oxunmur — növbəti saitdən başlayın.", listOf(
                PhoneticExample("hola", "salam", "👋", "h", "/ˈola/"),
                PhoneticExample("hotel", "otel", "🏨", "h", "/oˈtel/")
            )),
            PhoneticRuleItem("es_n_ll_rr", "Ñ / LL / RR", "ɲ / ʝ / r", "İspan dilinin 3 fərqli səsi", "«ñ» → [ɲ] (niño), «ll» → [ʝ] (llave, ənənəvi [ʎ]), iki sait arasında qoşa «rr» isə güclü titrək [r] (perro) kimi oxunur.", listOf(
                PhoneticExample("niño", "uşaq", "🧒", "ñ", "/ˈniɲo/"),
                PhoneticExample("llave", "açar", "🔑", "ll", "/ˈʝaβe/"),
                PhoneticExample("perro", "it", "🐶", "rr", "/ˈpero/")
            )),
            PhoneticRuleItem("es_g_j_qu", "G / J / QU", "x / ɡ / k", "G, J və QU/GU qaydası", "«j» və e/i qarşısındakı «g» sərt [x] oxunur. «qu» və «gu» (+e/i) birləşmələrində «u» səssizdir: queso [ˈkeso], guerra [ˈɡera].", listOf(
                PhoneticExample("gente", "insanlar", "👥", "g", "/ˈxente/"),
                PhoneticExample("queso", "pendir", "🧀", "qu", "/ˈkeso/"),
                PhoneticExample("pingüino", "pinqvin", "🐧", "gü", "/piŋˈɡwino/")
            ))
        ),
        words = listOf(
            StarterWordItem("Hola", "Salam", "/ˈola/", "👋", "Salamlaşma"),
            StarterWordItem("Gracias", "Təşəkkür", "/ˈɡɾaθjas/", "🙏", "Nəzakət"),
            StarterWordItem("Sí", "Bəli", "/si/", "✅", "Əsas"),
            StarterWordItem("No", "Xeyr", "/no/", "❌", "Əsas"),
            StarterWordItem("Agua", "Su", "/ˈaɣwa/", "💧", "Yemək-İçmək"),
            StarterWordItem("Pan", "Çörək", "/pan/", "🍞", "Yemək-İçmək"),
            StarterWordItem("Café", "Qəhvə", "/kaˈfe/", "☕", "Yemək-İçmək"),
            StarterWordItem("Casa", "Ev", "/ˈkasa/", "🏠", "Gündəlik"),
            StarterWordItem("Libro", "Kitab", "/ˈliβɾo/", "📘", "Təhsil"),
            StarterWordItem("Amigo", "Dost", "/aˈmiɣo/", "🤝", "İnsanlar"),
            StarterWordItem("Sol", "Günəş", "/sol/", "☀️", "Təbiət"),
            StarterWordItem("Ciudad", "Şəhər", "/θjuˈðað/", "🏙️", "Səyahət")
        ),
        phrases = listOf(
            StarterPhraseItem("¿Cómo estás?", "Necəsən?", "/ˈkomo esˈtas/", "😊", "Gündəlik səmimi sual."),
            StarterPhraseItem("Me llamo Ali.", "Mənim adım Əlidir.", "/me ˈʝamo aˈli/", "🪪", "Özünü təqdim etmə."),
            StarterPhraseItem("Por favor.", "Zəhmət olmasa.", "/poɾ faˈβoɾ/", "🙏", "Nəzakətli xahiş."),
            StarterPhraseItem("Buenos días.", "Sabahınız xeyir.", "/ˈbwenos ˈðias/", "🌅", "Səhər salamlaşması."),
            StarterPhraseItem("¿Cuánto cuesta?", "Bu neçəyədir?", "/ˈkwanto ˈkwesta/", "💳", "Alış-verişdə qiymət soruşmaq üçün."),
            StarterPhraseItem("¡Hasta luego!", "Görüşərik!", "/ˈasta ˈlweɣo/", "👋", "Vidalaşma.")
        )
    )

    private fun italianPack() = StarterCoursePack(
        courseId = "it",
        bcp47 = "it-IT",
        letters = listOf(
            AlphabetLetterInfo("A", "A", "a", "a", "/a/", "[Sa] - sait", true, "Aydın və təmiz «a» səsidir.", listOf(PhoneticExample("acqua", "su", "💧", "a", "/ˈakkwa/"))),
            AlphabetLetterInfo("B", "B", "b", "bi", "/b/", "[Sam] - samit", false, "Aydın [b] samitidir.", listOf(PhoneticExample("buono", "yaxşı", "👍", "b", "/ˈbwɔːno/"))),
            AlphabetLetterInfo("C", "C", "c", "ci", "/k/ / /tʃ/", "[Sam] - samit", false, "a, o, u qarşısında [k] (casa), e, i qarşısında isə [tʃ] («ç», cena) oxunur.", listOf(PhoneticExample("ciao", "salam", "👋", "ci", "/ˈtʃao/"))),
            AlphabetLetterInfo("D", "D", "d", "di", "/d/", "[Sam] - samit", false, "Aydın [d] samitidir.", listOf(PhoneticExample("donna", "qadın", "👩", "d", "/ˈdɔnna/"))),
            AlphabetLetterInfo("E", "E", "e", "e", "/e/", "[Sa] - sait", true, "Qapalı [e] və ya açıq [ɛ] kimi oxunur.", listOf(PhoneticExample("estate", "yay", "☀️", "e", "/eˈstaːte/"))),
            AlphabetLetterInfo("F", "F", "f", "effe", "/f/", "[Sam] - samit", false, "Aydın [f] səsidir.", listOf(PhoneticExample("famiglia", "ailə", "👨‍👩‍👧", "f", "/faˈmiʎʎa/"))),
            AlphabetLetterInfo("G", "G", "g", "gi", "/ɡ/ / /dʒ/", "[Sam] - samit", false, "a, o, u qarşısında [ɡ] (gatto), e, i qarşısında [dʒ] («c», gelato) oxunur.", listOf(PhoneticExample("gelato", "dondurma", "🍦", "g", "/dʒeˈlaːto/"))),
            AlphabetLetterInfo("H", "H", "h", "acca", "∅", "[Sam] - səssiz", false, "Həmişə səssizdir! Yalnız c/g-ni e, i qarşısında sərt saxlayır (chi, che).", listOf(PhoneticExample("chi", "kim", "❓", "ch", "/ki/"))),
            AlphabetLetterInfo("I", "I", "i", "i", "/i/", "[Sa] - sait", true, "Aydın [i] səsidir; ci/gi + a/o/u içində isə səssizdir.", listOf(PhoneticExample("isola", "ada", "🏝️", "i", "/ˈiːzola/"))),
            AlphabetLetterInfo("L", "L", "l", "elle", "/l/", "[Sam] - samit", false, "gl + i birləşməsində yumşaq [ʎ] oxunur (figlio).", listOf(PhoneticExample("luna", "ay", "🌙", "l", "/ˈluːna/"))),
            AlphabetLetterInfo("M", "M", "m", "emme", "/m/", "[Sam] - samit", false, "Aydın [m] səsidir.", listOf(PhoneticExample("mare", "dəniz", "🌊", "m", "/ˈmaːre/"))),
            AlphabetLetterInfo("N", "N", "n", "enne", "/n/", "[Sam] - samit", false, "gn birləşməsində yumşaq [ɲ] («ny») oxunur (bagno).", listOf(PhoneticExample("notte", "gecə", "🌃", "n", "/ˈnɔtte/"))),
            AlphabetLetterInfo("O", "O", "o", "o", "/o/", "[Sa] - sait", true, "Dodaqlanan qapalı [o] və ya açıq [ɔ].", listOf(PhoneticExample("oro", "qızıl", "🥇", "o", "/ˈɔːro/"))),
            AlphabetLetterInfo("P", "P", "p", "pi", "/p/", "[Sam] - samit", false, "Aydın [p] səsidir.", listOf(PhoneticExample("pizza", "pitsa", "🍕", "p", "/ˈpittsa/"))),
            AlphabetLetterInfo("Q", "Q", "q", "cu", "/kw/", "[Sam] - samit", false, "Həmişə u ilə (qu) yazılır və [kw] kimi oxunur.", listOf(PhoneticExample("quattro", "dörd", "4️⃣", "qu", "/ˈkwattro/"))),
            AlphabetLetterInfo("R", "R", "r", "erre", "/r/", "[Sam] - samit", false, "Aydın titrək «r» səsidir.", listOf(PhoneticExample("roma", "Roma", "🏛️", "r", "/ˈroːma/"))),
            AlphabetLetterInfo("S", "S", "s", "esse", "/s/ / /z/", "[Sam] - samit", false, "sc + e/i birləşməsində [ʃ] («ş») oxunur (pesce).", listOf(PhoneticExample("sole", "günəş", "☀️", "s", "/ˈsoːle/"))),
            AlphabetLetterInfo("T", "T", "t", "ti", "/t/", "[Sam] - samit", false, "Aydın [t] səsidir.", listOf(PhoneticExample("tavolo", "masa", "🪑", "t", "/ˈtaːvolo/"))),
            AlphabetLetterInfo("U", "U", "u", "u", "/u/", "[Sa] - sait", true, "Aydın [u] saitidir.", listOf(PhoneticExample("uno", "bir", "1️⃣", "u", "/ˈuːno/"))),
            AlphabetLetterInfo("V", "V", "v", "vu", "/v/", "[Sam] - samit", false, "Aydın [v] samitidir.", listOf(PhoneticExample("vita", "həyat", "🌱", "v", "/ˈviːta/"))),
            AlphabetLetterInfo("Z", "Z", "z", "zeta", "/ts/ / /dz/", "[Sam] - samit", false, "Sözünə görə kar [ts] (pizza) və ya cingiltili [dz] (zero) oxunur.", listOf(PhoneticExample("zero", "sıfır", "0️⃣", "z", "/ˈdzɛːro/")))
        ),
        rules = listOf(
            PhoneticRuleItem("it_c_g_ch_gh", "C / G / CH / GH", "k/tʃ/ɡ/dʒ", "Sərt və yumşaq C / G qaydası", "a, o, u qarşısında c [k], g [ɡ] sərtdir. e, i qarşısında c [tʃ] («ç», cena), g [dʒ] («c», gelato) olur. «h» əlavə ediləndə (chi, che, ghi, ghe) səs yenə sərt qalır!", listOf(
                PhoneticExample("ciao", "salam", "👋", "ci", "/ˈtʃao/"),
                PhoneticExample("spaghetti", "spagetti", "🍝", "gh", "/spaˈɡetti/"),
                PhoneticExample("chi", "kim", "❓", "ch", "/ki/")
            )),
            PhoneticRuleItem("it_sc_gl_gn", "SC / GL / GN", "ʃ / ʎ / ɲ", "Xüsusi birləşmələr (sc, gl, gn)", "«sc» + e/i → [ʃ] («ş», pesce), «gn» → [ɲ] («ny», bagno), «gl» + i → yumşaq [ʎ] (famiglia) kimi oxunur.", listOf(
                PhoneticExample("pesce", "balıq", "🐟", "sc", "/ˈpeʃʃe/"),
                PhoneticExample("bagno", "hamam", "🛁", "gn", "/ˈbaɲɲo/"),
                PhoneticExample("famiglia", "ailə", "👨‍👩‍👧", "gl", "/faˈmiʎʎa/")
            )),
            PhoneticRuleItem("it_double", "Qoşa samit", "Cː", "Qoşa samitlərin uzadılması", "İtalyancada qoşa samitlər daha uzun vurğu ilə deyilir və məna dəyişir: nonno (baba) vs nono (doqquzuncu), pala (kürək) vs palla (top).", listOf(
                PhoneticExample("nonno", "baba", "👴", "nn", "/ˈnɔnno/"),
                PhoneticExample("palla", "top", "⚽", "ll", "/ˈpalla/")
            ))
        ),
        words = listOf(
            StarterWordItem("Ciao", "Salam / Sağ ol", "/ˈtʃao/", "👋", "Salamlaşma"),
            StarterWordItem("Grazie", "Təşəkkür", "/ˈɡrattsje/", "🙏", "Nəzakət"),
            StarterWordItem("Sì", "Bəli", "/si/", "✅", "Əsas"),
            StarterWordItem("No", "Xeyr", "/nɔ/", "❌", "Əsas"),
            StarterWordItem("Acqua", "Su", "/ˈakkwa/", "💧", "Yemək-İçmək"),
            StarterWordItem("Pane", "Çörək", "/ˈpaːne/", "🍞", "Yemək-İçmək"),
            StarterWordItem("Caffè", "Qəhvə", "/kafˈfɛ/", "☕", "Yemək-İçmək"),
            StarterWordItem("Casa", "Ev", "/ˈkaːza/", "🏠", "Gündəlik"),
            StarterWordItem("Libro", "Kitab", "/ˈliːbro/", "📘", "Təhsil"),
            StarterWordItem("Amico", "Dost", "/aˈmiːko/", "🤝", "İnsanlar"),
            StarterWordItem("Sole", "Günəş", "/ˈsoːle/", "☀️", "Təbiət"),
            StarterWordItem("Città", "Şəhər", "/tʃitˈta/", "🏙️", "Səyahət")
        ),
        phrases = listOf(
            StarterPhraseItem("Come stai?", "Necəsən?", "/ˈkoːme ˈstai/", "😊", "Səmimi gündəlik sual."),
            StarterPhraseItem("Mi chiamo Ali.", "Mənim adım Əlidir.", "/mi ˈkjaːmo aˈli/", "🪪", "Özünü təqdim etmə."),
            StarterPhraseItem("Per favore.", "Zəhmət olmasa.", "/per faˈvoːre/", "🙏", "Nəzakətli xahiş."),
            StarterPhraseItem("Buongiorno!", "Sabahınız / Günortanız xeyir!", "/bwɔnˈdʒorno/", "☀️", "Gündüz salamlaşması."),
            StarterPhraseItem("Quanto costa?", "Bu neçəyədir?", "/ˈkwanto ˈkɔsta/", "💳", "Qiymət soruşmaq üçün."),
            StarterPhraseItem("Arrivederci!", "Görüşərik!", "/arriveˈdertʃi/", "👋", "Nəzakətli vidalaşma.")
        )
    )
}
