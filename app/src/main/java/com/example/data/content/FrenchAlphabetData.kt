package com.example.data.content

/**
 * Complete French (Français) alphabet, accented characters, and grouped reading/pronunciation rules
 * with accurate IPA transcriptions and authentic examples.
 */
object FrenchAlphabetData {

    val letters: List<AlphabetLetterInfo> = listOf(
        AlphabetLetterInfo("A", "A", "a", "a", "/a/", "[Sa] - sait", true, "Aydın «a» səsidir; an/am birləşməsində burun sait [ɑ̃] olur.", listOf(
            PhoneticExample("ami", "dost", "🤝", "a", "/ami/"),
            PhoneticExample("avion", "təyyarə", "✈️", "a", "/avjɔ̃/")
        )),
        AlphabetLetterInfo("B", "B", "b", "bé", "/be/", "[Sam] - samit", false, "Aydın «b» samitidir.", listOf(
            PhoneticExample("bonjour", "salam", "👋", "b", "/bɔ̃ʒuʁ/"),
            PhoneticExample("bateau", "gəmi", "⛵", "b", "/bato/")
        )),
        AlphabetLetterInfo("C", "C", "c", "cé", "/se/", "[Sam] - samit", false, "e, i, y qarşısında [s], a, o, u qarşısında [k] oxunur; «ç» həmişə [s] verir.", listOf(
            PhoneticExample("café", "qəhvə", "☕", "c", "/kafe/"),
            PhoneticExample("ciel", "səma", "☁️", "c", "/sjɛl/")
        )),
        AlphabetLetterInfo("D", "D", "d", "dé", "/de/", "[Sam] - samit", false, "Söz başında [d], söz sonunda isə çox vaxt səssizdir (froid, grand).", listOf(
            PhoneticExample("dame", "xanım", "👩", "d", "/dam/"),
            PhoneticExample("froid", "soyuq", "❄️", "d", "/fʁwa/")
        )),
        AlphabetLetterInfo("E", "E", "e", "e", "/ə/", "[Sa] - sait", true, "Qapalı hecada [ə]/[ɛ]; söz sonundakı tək «e» adətən oxunmur, lakin əvvəlki samiti səsləndirir.", listOf(
            PhoneticExample("mer", "dəniz", "🌊", "e", "/mɛʁ/"),
            PhoneticExample("petit", "kiçik", "🔹", "e", "/pti/")
        )),
        AlphabetLetterInfo("F", "F", "f", "effe", "/ɛf/", "[Sam] - samit", false, "Aydın [f] səsidir; söz sonunda da adətən tələffüz olunur (neuf, chef).", listOf(
            PhoneticExample("fleur", "gül", "🌸", "f", "/flœʁ/"),
            PhoneticExample("neuf", "doqquz / yeni", "9️⃣", "f", "/nœf/")
        )),
        AlphabetLetterInfo("G", "G", "g", "gé", "/ʒe/", "[Sam] - samit", false, "e, i, y qarşısında «j» [ʒ], a, o, u qarşısında «q/g» [ɡ], gn birləşməsində [ɲ] oxunur.", listOf(
            PhoneticExample("gare", "vağzal", "🚉", "g", "/ɡaʁ/"),
            PhoneticExample("girafe", "zürafə", "🦒", "g", "/ʒiʁaf/")
        )),
        AlphabetLetterInfo("H", "H", "h", "hache", "/aʃ/", "[Sam] - səssiz", false, "Fransız dilində «h» heç vaxt tələffüz olunmur (səssizdir).", listOf(
            PhoneticExample("hôtel", "otel", "🏨", "h", "/otɛl/"),
            PhoneticExample("heure", "saat / vaxt", "🕒", "h", "/œʁ/")
        )),
        AlphabetLetterInfo("I", "I", "i", "i", "/i/", "[Sa] - sait", true, "Aydın [i] saitidir; in/im birləşməsində burun sait [ɛ̃] verir.", listOf(
            PhoneticExample("idée", "fikir", "💡", "i", "/ide/"),
            PhoneticExample("île", "ada", "🏝️", "î", "/il/")
        )),
        AlphabetLetterInfo("J", "J", "j", "ji", "/ʒi/", "[Sam] - samit", false, "Həmişə yumşaq «j» [ʒ] kimi tələffüz olunur.", listOf(
            PhoneticExample("jour", "gün", "☀️", "j", "/ʒuʁ/"),
            PhoneticExample("jardin", "bağ", "🌳", "j", "/ʒaʁdɛ̃/")
        )),
        AlphabetLetterInfo("K", "K", "k", "ka", "/ka/", "[Sam] - samit", false, "Əsasən alınma sözlərdə aydın [k] səsi verir.", listOf(
            PhoneticExample("kilo", "kiloqram", "⚖️", "k", "/kilo/"),
            PhoneticExample("kiwi", "kivi", "🥝", "k", "/kiwi/")
        )),
        AlphabetLetterInfo("L", "L", "l", "elle", "/ɛl/", "[Sam] - samit", false, "Yumşaq [l] səsi; «ill» birləşməsi çox vaxt [j] kimi oxunur (famille).", listOf(
            PhoneticExample("lune", "ay", "🌙", "l", "/lyn/"),
            PhoneticExample("famille", "ailə", "👨‍👩‍👧", "ill", "/famij/")
        )),
        AlphabetLetterInfo("M", "M", "m", "emme", "/ɛm/", "[Sam] - samit", false, "Söz başında [m], eyni hecada saitdən sonra burun saiti yaradır (temps, nom).", listOf(
            PhoneticExample("maison", "ev", "🏠", "m", "/mɛzɔ̃/"),
            PhoneticExample("mer", "dəniz", "🌊", "m", "/mɛʁ/")
        )),
        AlphabetLetterInfo("N", "N", "n", "enne", "/ɛn/", "[Sam] - samit", false, "Saitdən sonra gəlib heca sonunda qaldıqda burun saiti yaradır (an, on, in).", listOf(
            PhoneticExample("nuage", "bulud", "☁️", "n", "/nɥaʒ/"),
            PhoneticExample("nez", "burun", "👃", "n", "/ne/")
        )),
        AlphabetLetterInfo("O", "O", "o", "o", "/o/", "[Sa] - sait", true, "Tək halda [o]/[ɔ]; «ou» → [u], «oi» → [wa], «on» → [ɔ̃] oxunur.", listOf(
            PhoneticExample("orange", "portağal", "🍊", "o", "/ɔʁɑ̃ʒ/"),
            PhoneticExample("soleil", "günəş", "☀️", "o", "/sɔlɛj/")
        )),
        AlphabetLetterInfo("P", "P", "p", "pé", "/pe/", "[Sam] - samit", false, "«ph» birləşməsi [f] oxunur; söz sonundakı p çox vaxt səssizdir (trop, coup).", listOf(
            PhoneticExample("pain", "çörək", "🥖", "p", "/pɛ̃/"),
            PhoneticExample("photo", "foto", "📷", "ph", "/fɔto/")
        )),
        AlphabetLetterInfo("Q", "Q", "q", "qu", "/ky/", "[Sam] - samit", false, "Demək olar həmişə «qu» kimi yazılır və [k] oxunur («u» səssizdir).", listOf(
            PhoneticExample("quatre", "dörd", "4️⃣", "qu", "/katʁ/"),
            PhoneticExample("question", "sual", "❓", "qu", "/kɛstjɔ̃/")
        )),
        AlphabetLetterInfo("R", "R", "r", "erre", "/ɛʁ/", "[Sam] - samit", false, "Boğazın arxasında yumşaq sürtünən [ʁ] səsidir; -er fel sonunda səssizdir.", listOf(
            PhoneticExample("rouge", "qırmızı", "🔴", "r", "/ʁuʒ/"),
            PhoneticExample("rue", "küçə", "🛣️", "r", "/ʁy/")
        )),
        AlphabetLetterInfo("S", "S", "s", "esse", "/ɛs/", "[Sam] - samit", false, "İki sait arasında [z], söz sonunda adətən səssiz, əvvəlində və qoşa «ss» kimi [s] oxunur.", listOf(
            PhoneticExample("sable", "qum", "🏖️", "s", "/sabl/"),
            PhoneticExample("maison", "ev", "🏠", "s", "/mɛzɔ̃/")
        )),
        AlphabetLetterInfo("T", "T", "t", "té", "/te/", "[Sam] - samit", false, "Söz sonunda çox vaxt səssizdir; «-tion» birləşməsi [sjɔ̃] oxunur.", listOf(
            PhoneticExample("table", "masa", "🪑", "t", "/tabl/"),
            PhoneticExample("nation", "millət", "🌍", "tion", "/nasjɔ̃/")
        )),
        AlphabetLetterInfo("U", "U", "u", "u", "/y/", "[Sa] - sait", true, "Tək «u» Azərbaycan dilindəki «ü» [y] səsinə uyğundur! «ou» isə «u» verir.", listOf(
            PhoneticExample("lune", "ay", "🌙", "u", "/lyn/"),
            PhoneticExample("rue", "küçə", "🛣️", "u", "/ʁy/")
        )),
        AlphabetLetterInfo("V", "V", "v", "vé", "/ve/", "[Sam] - samit", false, "Aydın «v» samitidir.", listOf(
            PhoneticExample("ville", "şəhər", "🏙️", "v", "/vil/"),
            PhoneticExample("vert", "yaşıl", "🟢", "v", "/vɛʁ/")
        )),
        AlphabetLetterInfo("W", "W", "w", "double vé", "/dubləve/", "[Sam] - samit", false, "Alınma sözlərdə [v] (wagon) və ya [w] (week-end) oxunur.", listOf(
            PhoneticExample("wagon", "vaqon", "🚃", "w", "/vaɡɔ̃/"),
            PhoneticExample("kiwi", "kivi", "🥝", "w", "/kiwi/")
        )),
        AlphabetLetterInfo("X", "X", "x", "ixe", "/iks/", "[Sam] - samit", false, "Söz ortasında [ks]/[ɡz], söz sonunda isə əksərən səssizdir (prix, deux).", listOf(
            PhoneticExample("taxi", "taksi", "🚕", "x", "/taksi/"),
            PhoneticExample("prix", "qiymət", "🏷️", "x", "/pʁi/")
        )),
        AlphabetLetterInfo("Y", "Y", "y", "i grec", "/iɡʁɛk/", "[Sa] - sait", true, "Tək halda [i], sait qarşısında isə [j] («y») kimi oxunur.", listOf(
            PhoneticExample("yeux", "gözlər", "👀", "y", "/jø/"),
            PhoneticExample("voyage", "səyahət", "🧳", "y", "/vwajaʒ/")
        )),
        AlphabetLetterInfo("Z", "Z", "z", "zède", "/zɛd/", "[Sam] - samit", false, "Söz başında [z]; «-ez» sonluğunda səssiz olub «é» [e] səsi verir.", listOf(
            PhoneticExample("zéro", "sıfır", "0️⃣", "z", "/zeʁo/"),
            PhoneticExample("chez", "yanında / evində", "🏡", "ez", "/ʃe/")
        )),
        AlphabetLetterInfo("É", "É", "é", "e accent aigu", "/e/", "[Sa] - aksentli", true, "Kəskin aksentli «é» həmişə qapalı, aydın «e» [e] kimi oxunur.", listOf(
            PhoneticExample("été", "yay", "☀️", "é", "/ete/"),
            PhoneticExample("école", "məktəb", "🏫", "é", "/ekɔl/")
        )),
        AlphabetLetterInfo("È", "È", "è", "e accent grave", "/ɛ/", "[Sa] - aksentli", true, "Açıq aksentli «è» geniş [ɛ] səsi verir.", listOf(
            PhoneticExample("mère", "ana", "👩", "è", "/mɛʁ/"),
            PhoneticExample("père", "ata", "👨", "è", "/pɛʁ/")
        )),
        AlphabetLetterInfo("Ê", "Ê", "ê", "e circonflexe", "/ɛ/", "[Sa] - aksentli", true, "Sirkonfleksli «ê» açıq [ɛ] oxunur (çox vaxt tarixi «s» hərfini əvəz edir: forêt).", listOf(
            PhoneticExample("fête", "bayram", "🎉", "ê", "/fɛt/"),
            PhoneticExample("forêt", "meşə", "🌲", "ê", "/fɔʁɛ/")
        )),
        AlphabetLetterInfo("Ç", "Ç", "ç", "c cédille", "/s/", "[Sam] - xüsusi", false, "Sediya (ç) işarəsi a, o, u qarşısında «c» hərfini [s] kimi oxutdurur.", listOf(
            PhoneticExample("français", "fransızca", "🇫🇷", "ç", "/fʁɑ̃sɛ/"),
            PhoneticExample("garçon", "oğlan", "👦", "ç", "/ɡaʁsɔ̃/")
        )),
        AlphabetLetterInfo("Œ", "Œ", "œ", "e dans l'o", "/œ/", "[Sa] - liqatura", true, "«œ» / «œu» birləşməsi Azərbaycan dilindəki «ö» səsinə yaxın [œ]/[ø] verir.", listOf(
            PhoneticExample("cœur", "ürək", "❤️", "œu", "/kœʁ/"),
            PhoneticExample("sœur", "bacı", "👧", "œu", "/sœʁ/")
        ))
    )

    val ruleGroups: List<PhoneticRuleGroup> = listOf(
        PhoneticRuleGroup(
            key = "Burun Saitləri",
            label = "Burun Saitləri",
            rules = listOf(
                PhoneticRuleItem(
                    id = "fr_r_nasal_an",
                    groupKey = "Burun Saitləri",
                    ipa = "/ɑ̃/",
                    titleAz = "an, am, en, em → burun [ɑ̃]",
                    explanationAz = "Eyni hecada bu birləşmələrdə «n/m» ayrı oxunmur, hava həm ağızdan, həm burundan çıxır.",
                    examples = listOf(
                        PhoneticExample("enfant", "uşaq", "🧒", "an", "/ɑ̃fɑ̃/"),
                        PhoneticExample("temps", "vaxt / hava", "⏰", "em", "/tɑ̃/")
                    )
                ),
                PhoneticRuleItem(
                    id = "fr_r_nasal_on",
                    groupKey = "Burun Saitləri",
                    ipa = "/ɔ̃/",
                    titleAz = "on, om → burun [ɔ̃]",
                    explanationAz = "Dodaqları yuvarlayıb burun səsi ilə «o» çıxarın: bon, maison, nom.",
                    examples = listOf(
                        PhoneticExample("bon", "yaxşı", "👍", "on", "/bɔ̃/"),
                        PhoneticExample("nom", "ad / soyad", "🪪", "om", "/nɔ̃/")
                    )
                ),
                PhoneticRuleItem(
                    id = "fr_r_nasal_in",
                    groupKey = "Burun Saitləri",
                    ipa = "/ɛ̃/",
                    titleAz = "in, im, ain, ein → burun [ɛ̃]",
                    explanationAz = "Açıq burun «e» səsi kimi oxunur; lakin sonra sait və ya qoşa nn/mm gələrsə (ami, bonne) burunlaşma olmur.",
                    examples = listOf(
                        PhoneticExample("pain", "çörək", "🥖", "ain", "/pɛ̃/"),
                        PhoneticExample("matin", "səhər", "🌅", "in", "/matɛ̃/")
                    )
                )
            )
        ),
        PhoneticRuleGroup(
            key = "Sait Birləşmələri",
            label = "Sait Birləşmələri",
            rules = listOf(
                PhoneticRuleItem(
                    id = "fr_r_ou_oi",
                    groupKey = "Sait Birləşmələri",
                    ipa = "/u, wa/",
                    titleAz = "ou → «u», oi → «wa»",
                    explanationAz = "Tək «u» Azərbaycan «ü» səsidir (/y/), əsl «u» səsi isə «ou» ilə yazılır. «oi» isə həmişə «va/wa» oxunur.",
                    examples = listOf(
                        PhoneticExample("rouge", "qırmızı", "🔴", "ou", "/ʁuʒ/"),
                        PhoneticExample("moi", "mən", "👤", "oi", "/mwa/"),
                        PhoneticExample("bonjour", "salam", "👋", "ou", "/bɔ̃ʒuʁ/")
                    )
                ),
                PhoneticRuleItem(
                    id = "fr_r_au_eau",
                    groupKey = "Sait Birləşmələri",
                    ipa = "/o/",
                    titleAz = "au, eau → qapalı «o»",
                    explanationAz = "Üç hərf birləşib tək qapalı [o] səsi verir (eau = su, bateau = gəmi).",
                    examples = listOf(
                        PhoneticExample("eau", "su", "💧", "eau", "/o/"),
                        PhoneticExample("bateau", "gəmi", "⛵", "eau", "/bato/")
                    )
                ),
                PhoneticRuleItem(
                    id = "fr_r_ai_ei",
                    groupKey = "Sait Birləşmələri",
                    ipa = "/ɛ, e/",
                    titleAz = "ai, ei → «e / ə»",
                    explanationAz = "«ai» və «ei» birləşmələri tək [ɛ] və ya [e] səsi verir; «eu/œu» isə «ö» [ø/œ] oxunur.",
                    examples = listOf(
                        PhoneticExample("maison", "ev", "🏠", "ai", "/mɛzɔ̃/"),
                        PhoneticExample("fleur", "gül", "🌸", "eu", "/flœʁ/")
                    )
                )
            )
        ),
        PhoneticRuleGroup(
            key = "Samit və Birləşmələr",
            label = "Samit və Birləşmələr",
            rules = listOf(
                PhoneticRuleItem(
                    id = "fr_r_ch_gn_ph",
                    groupKey = "Samit və Birləşmələr",
                    ipa = "/ʃ, ɲ, f/",
                    titleAz = "ch → «ş», gn → «ny», ph → «f»",
                    explanationAz = "Bu üç samit birləşməsi fransız yazısında çox sabit və təxmin ediləndir.",
                    examples = listOf(
                        PhoneticExample("chat", "pişik", "🐱", "ch", "/ʃa/"),
                        PhoneticExample("montagne", "dağ", "⛰️", "gn", "/mɔ̃taɲ/"),
                        PhoneticExample("téléphone", "telefon", "📱", "ph", "/telefɔn/")
                    )
                ),
                PhoneticRuleItem(
                    id = "fr_r_c_g",
                    groupKey = "Samit və Birləşmələr",
                    ipa = "/s, ʒ/",
                    titleAz = "Yumşaq C/G (e, i, y qarşısında)",
                    explanationAz = "«c» → [s], «g» → [ʒ] («j») olur. A, o, u qarşısında isə [k] və [ɡ] kimi sərt oxunur.",
                    examples = listOf(
                        PhoneticExample("citron", "limon", "🍋", "ci", "/sitʁɔ̃/"),
                        PhoneticExample("fromage", "pendir", "🧀", "ge", "/fʁɔmaʒ/")
                    )
                ),
                PhoneticRuleItem(
                    id = "fr_r_tion",
                    groupKey = "Samit və Birləşmələr",
                    ipa = "/sjɔ̃/",
                    titleAz = "-tion sonluğu → «syon»",
                    explanationAz = "İsimlərin sonundakı «-tion» demək olar həmişə [sjɔ̃] kimi tələffüz olunur.",
                    examples = listOf(
                        PhoneticExample("information", "məlumat", "ℹ️", "tion", "/ɛ̃fɔʁmasjɔ̃/"),
                        PhoneticExample("station", "stansiya", "🚉", "tion", "/stasjɔ̃/")
                    )
                )
            )
        ),
        PhoneticRuleGroup(
            key = "Səssiz Hərflər və Bağlantı",
            label = "Səssiz Hərflər və Bağlantı",
            rules = listOf(
                PhoneticRuleItem(
                    id = "fr_r_silent",
                    groupKey = "Səssiz Hərflər və Bağlantı",
                    ipa = "/∅/",
                    titleAz = "Səssiz son samitlər (C-R-F-L qaydası)",
                    explanationAz = "Söz sonundakı d, p, s, t, x, z adətən oxunmur. C, R, F, L (CaReFuL) isə əksərən səslənir (sac, mer, neuf, sel).",
                    examples = listOf(
                        PhoneticExample("petit", "kiçik", "🔹", "t", "/pti/"),
                        PhoneticExample("paris", "Paris", "🗼", "s", "/paʁi/"),
                        PhoneticExample("sel", "duz", "🧂", "l", "/sɛl/")
                    )
                ),
                PhoneticRuleItem(
                    id = "fr_r_liaison",
                    groupKey = "Səssiz Hərflər və Bağlantı",
                    ipa = "/‿/",
                    titleAz = "Liaison (sözlərin səs bağlantısı)",
                    explanationAz = "Növbəti söz saitlə və ya səssiz «h» ilə başladıqda əvvəlki sözün səssiz son samiti (s, x, t, n) oxunaraq birləşir.",
                    examples = listOf(
                        PhoneticExample("les amis", "dostlar", "🤝", "s‿a", "/le.z‿a.mi/"),
                        PhoneticExample("un hôtel", "bir otel", "🏨", "n‿h", "/œ̃.n‿o.tɛl/")
                    )
                ),
                PhoneticRuleItem(
                    id = "fr_r_er_ez",
                    groupKey = "Səssiz Hərflər və Bağlantı",
                    ipa = "/e/",
                    titleAz = "-er / -ez sonluğu → qapalı «e»",
                    explanationAz = "I qrup fellərin məsdərində (-er) və «vous» formasında (-ez) son samit oxunmur, [e] səsi eşidilir.",
                    examples = listOf(
                        PhoneticExample("parler", "danışmaq", "🗣️", "er", "/paʁle/"),
                        PhoneticExample("parlez", "danışın / danışırsınız", "💬", "ez", "/paʁle/")
                    )
                )
            )
        )
    )
}
