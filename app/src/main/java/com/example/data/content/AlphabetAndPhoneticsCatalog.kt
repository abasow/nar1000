package com.example.data.content

import com.example.i18n.LearningLanguage

data class PhoneticExample(
    val word: String,
    val translationAz: String,
    val emoji: String,
    val highlightPattern: String = "",
    val ipa: String = ""
)

data class AlphabetLetterInfo(
    val letter: String,
    val upper: String,
    val lower: String,
    val nameAz: String,
    val ipa: String,
    val shortTypeTagAz: String, // e.g. "[Sa] - sait", "[Sam] - samit", "[İş] - işarə"
    val isVowel: Boolean,
    val tipAz: String,
    val examples: List<PhoneticExample>
)

data class PhoneticRuleItem(
    val id: String,
    val groupKey: String,
    val ipa: String,
    val titleAz: String,
    val explanationAz: String,
    val examples: List<PhoneticExample>
)

data class PhoneticRuleGroup(
    val key: String,
    val label: String,
    val rules: List<PhoneticRuleItem>
)

object AlphabetAndPhoneticsCatalog {

    fun lettersFor(language: LearningLanguage): List<AlphabetLetterInfo> = when (language) {
        LearningLanguage.EN -> englishLetters
        LearningLanguage.DE -> germanLetters
        LearningLanguage.RU -> russianLetters
        LearningLanguage.TR -> StarterCoursesData.packs["tr"]?.letters.orEmpty()
        LearningLanguage.ES -> StarterCoursesData.packs["es_es"]?.letters.orEmpty()
        LearningLanguage.IT -> StarterCoursesData.packs["it"]?.letters.orEmpty()
        LearningLanguage.EL -> GreekAlphabetData.letters
        LearningLanguage.FR -> FrenchAlphabetData.letters
        LearningLanguage.AR -> ArabicAlphabetData.letters
    }

    fun ruleGroupsFor(language: LearningLanguage): List<PhoneticRuleGroup> = when (language) {
        LearningLanguage.EN -> englishRuleGroups
        LearningLanguage.DE -> germanRuleGroups
        LearningLanguage.RU -> russianRuleGroups
        LearningLanguage.TR -> {
            val rules = TurkishFullCourseData.forCourseId("tr")?.rules
                ?: StarterCoursesData.packs["tr"]?.rules.orEmpty()
            buildGroups(rules, rules.map { it.groupKey }.distinct())
        }
        LearningLanguage.ES -> {
            val rules = StarterCoursesData.packs["es_es"]?.rules.orEmpty()
            buildGroups(rules, rules.map { it.groupKey }.distinct())
        }
        LearningLanguage.IT -> {
            val rules = StarterCoursesData.packs["it"]?.rules.orEmpty()
            buildGroups(rules, rules.map { it.groupKey }.distinct())
        }
        LearningLanguage.EL -> GreekAlphabetData.ruleGroups
        LearningLanguage.FR -> FrenchAlphabetData.ruleGroups
        LearningLanguage.AR -> ArabicAlphabetData.ruleGroups
    }

    fun totalRulesCount(language: LearningLanguage): Int =
        ruleGroupsFor(language).sumOf { it.rules.size }

    private fun buildGroups(rules: List<PhoneticRuleItem>, order: List<String>): List<PhoneticRuleGroup> {
        val grouped = rules.groupBy { it.groupKey }
        val orderedKeys = (order.filter { grouped.containsKey(it) } +
            grouped.keys.filter { it !in order }).distinct()
        return orderedKeys.map { key ->
            PhoneticRuleGroup(
                key = key,
                label = key,
                rules = grouped[key].orEmpty()
            )
        }
    }

    // ───────────────────────────────────────────────────────────────
    //  ENGLISH (26 letters + comprehensive reading rules A–Z)
    // ───────────────────────────────────────────────────────────────

    private val englishLetters: List<AlphabetLetterInfo> = listOf(
        AlphabetLetterInfo("A", "A", "a", "ey", "/eɪ/", "[Sa] - sait", true, "Sözlərdə ən çox [æ] (alma), [eɪ] (ey) və [ɑː] kimi oxunur.", listOf(
            PhoneticExample("apple", "alma", "🍎", "a", "/ˈæp.əl/"),
            PhoneticExample("airplane", "təyyarə", "✈️", "a", "/ˈeə.pleɪn/"),
            PhoneticExample("arm", "qol", "💪", "a", "/ɑːm/")
        )),
        AlphabetLetterInfo("B", "B", "b", "bi", "/biː/", "[Sam] - samit", false, "Azərbaycan dilindəki «b» kimi tələffüz olunur; mb və bt sonunda bəzən oxunmur.", listOf(
            PhoneticExample("book", "kitab", "📘", "b", "/bʊk/"),
            PhoneticExample("ball", "top", "⚽", "b", "/bɔːl/"),
            PhoneticExample("bread", "çörək", "🍞", "b", "/bred/")
        )),
        AlphabetLetterInfo("C", "C", "c", "si", "/siː/", "[Sam] - samit", false, "e, i, y qarşısında [s], qalan hallarda isə [k] kimi oxunur.", listOf(
            PhoneticExample("cat", "pişik", "🐱", "c", "/kæt/"),
            PhoneticExample("city", "şəhər", "🏙️", "c", "/ˈsɪt.i/"),
            PhoneticExample("car", "maşın", "🚗", "c", "/kɑː/")
        )),
        AlphabetLetterInfo("D", "D", "d", "di", "/diː/", "[Sam] - samit", false, "Dil ucunu yuxarı damağa toxundurmaqla aydın «d» səsi verilir.", listOf(
            PhoneticExample("dog", "it", "🐶", "d", "/dɒɡ/"),
            PhoneticExample("door", "qapı", "🚪", "d", "/dɔː/"),
            PhoneticExample("desk", "masa", "🪑", "d", "/desk/")
        )),
        AlphabetLetterInfo("E", "E", "e", "i", "/iː/", "[Sa] - sait", true, "Qapalı hecada [e], açıq hecada [iː] oxunur; söz sonunda isə çox vaxt səssizdir.", listOf(
            PhoneticExample("egg", "yumurta", "🥚", "e", "/eɡ/"),
            PhoneticExample("elephant", "fil", "🐘", "e", "/ˈel.ɪ.fənt/"),
            PhoneticExample("eye", "göz", "👁️", "e", "/aɪ/")
        )),
        AlphabetLetterInfo("F", "F", "f", "ef", "/ef/", "[Sam] - samit", false, "Üst dişləri alt dodağa yüngül toxunduraraq «f» səsi çıxarılır.", listOf(
            PhoneticExample("fish", "balıq", "🐟", "f", "/fɪʃ/"),
            PhoneticExample("flower", "gül", "🌸", "f", "/ˈflaʊ.ə/"),
            PhoneticExample("fire", "od", "🔥", "f", "/faɪə/")
        )),
        AlphabetLetterInfo("G", "G", "g", "ci", "/dʒiː/", "[Sam] - samit", false, "Əksər hallarda [ɡ], e/i/y qarşısında isə çox vaxt [dʒ] (c) kimi oxunur.", listOf(
            PhoneticExample("green", "yaşıl", "🟢", "g", "/ɡriːn/"),
            PhoneticExample("garden", "bağ", "🌿", "g", "/ˈɡɑː.dən/"),
            PhoneticExample("giraffe", "zürafə", "🦒", "g", "/dʒɪˈrɑːf/")
        )),
        AlphabetLetterInfo("H", "H", "h", "eyç", "/eɪtʃ/", "[Sam] - samit", false, "Yumşaq nəfəsli «h» kimi oxunur; hour və honest sözlərində səssizdir.", listOf(
            PhoneticExample("house", "ev", "🏠", "h", "/haʊs/"),
            PhoneticExample("hand", "əl", "✋", "h", "/hænd/"),
            PhoneticExample("hat", "papaq", "🎩", "h", "/hæt/")
        )),
        AlphabetLetterInfo("I", "I", "i", "ay", "/aɪ/", "[Sa] - sait", true, "Qapalı hecada qısa [ɪ], açıq hecada isə [aɪ] (ay) kimi səslənir.", listOf(
            PhoneticExample("ice", "buz", "🧊", "i", "/aɪs/"),
            PhoneticExample("island", "ada", "🏝️", "i", "/ˈaɪ.lənd/"),
            PhoneticExample("ink", "mürəkkəb", "🖋️", "i", "/ɪŋk/")
        )),
        AlphabetLetterInfo("J", "J", "j", "cey", "/dʒeɪ/", "[Sam] - samit", false, "Həmişə Azərbaycan dilindəki «c» [dʒ] kimi tələffüz edilir.", listOf(
            PhoneticExample("juice", "şirə", "🧃", "j", "/dʒuːs/"),
            PhoneticExample("jacket", "pencək", "🧥", "j", "/ˈdʒæk.ɪt/"),
            PhoneticExample("jam", "mürəbbə", "🍓", "j", "/dʒæm/")
        )),
        AlphabetLetterInfo("K", "K", "k", "key", "/keɪ/", "[Sam] - samit", false, "Aydın «k» səsidir; n hərfindən əvvəl (know, knife) oxunmur.", listOf(
            PhoneticExample("key", "açar", "🔑", "k", "/kiː/"),
            PhoneticExample("king", "kral", "👑", "k", "/kɪŋ/"),
            PhoneticExample("kite", "çərpələng", "🪁", "k", "/kaɪt/")
        )),
        AlphabetLetterInfo("L", "L", "l", "el", "/el/", "[Sam] - samit", false, "Saitdən əvvəl incə, heca sonunda isə daha qalın «l» səsi verir.", listOf(
            PhoneticExample("lemon", "limon", "🍋", "l", "/ˈlem.ən/"),
            PhoneticExample("lion", "şir", "🦁", "l", "/ˈlaɪ.ən/"),
            PhoneticExample("lamp", "lampa", "💡", "l", "/læmp/")
        )),
        AlphabetLetterInfo("M", "M", "m", "em", "/em/", "[Sam] - samit", false, "Dodaqları yumaraq səsləndirilən «m» samitidir.", listOf(
            PhoneticExample("moon", "ay", "🌙", "m", "/muːn/"),
            PhoneticExample("milk", "süd", "🥛", "m", "/mɪlk/"),
            PhoneticExample("map", "xəritə", "🗺️", "m", "/mæp/")
        )),
        AlphabetLetterInfo("N", "N", "n", "en", "/en/", "[Sam] - samit", false, "ng birləşməsində burundan [ŋ] səsi kimi oxunur.", listOf(
            PhoneticExample("name", "ad", "🏷️", "n", "/neɪm/"),
            PhoneticExample("night", "gecə", "🌃", "n", "/naɪt/"),
            PhoneticExample("nose", "burun", "👃", "n", "/nəʊz/")
        )),
        AlphabetLetterInfo("O", "O", "o", "ou", "/əʊ/", "[Sa] - sait", true, "Qapalı hecada [ɒ], açıq hecada [əʊ]/[oʊ], oo birləşməsində [uː]/[ʊ] verir.", listOf(
            PhoneticExample("orange", "portağal", "🍊", "o", "/ˈɒr.ɪndʒ/"),
            PhoneticExample("ocean", "okean", "🌊", "o", "/ˈəʊ.ʃən/"),
            PhoneticExample("open", "açıq", "🔓", "o", "/ˈəʊ.pən/")
        )),
        AlphabetLetterInfo("P", "P", "p", "pi", "/piː/", "[Sam] - samit", false, "Söz başında yüngül nəfəslə (aspirasiya ilə) deyilir; ph isə [f] oxunur.", listOf(
            PhoneticExample("pen", "qələm", "🖊️", "p", "/pen/"),
            PhoneticExample("park", "park", "🌳", "p", "/pɑːk/"),
            PhoneticExample("pizza", "pitsa", "🍕", "p", "/ˈpiːt.sə/")
        )),
        AlphabetLetterInfo("Q", "Q", "q", "kyu", "/kjuː/", "[Sam] - samit", false, "Demək olar ki, həmişə u ilə birlikdə (qu) gəlir və [kw] oxunur.", listOf(
            PhoneticExample("queen", "kraliça", "👸", "qu", "/kwiːn/"),
            PhoneticExample("question", "sual", "❓", "qu", "/ˈkwes.tʃən/"),
            PhoneticExample("quiet", "sakit", "🤫", "qu", "/ˈkwaɪ.ət/")
        )),
        AlphabetLetterInfo("R", "R", "r", "ar", "/ɑː/", "[Sam] - samit", false, "Dil ucunu yuxarı qatlayıb titrətmədən yumşaq [r] səsi verilir.", listOf(
            PhoneticExample("rain", "yağış", "🌧️", "r", "/reɪn/"),
            PhoneticExample("red", "qırmızı", "🔴", "r", "/red/"),
            PhoneticExample("road", "yol", "🛣️", "r", "/rəʊd/")
        )),
        AlphabetLetterInfo("S", "S", "s", "es", "/es/", "[Sam] - samit", false, "Çox vaxt [s], iki sait arasında [z], sh birləşməsində [ʃ] (ş) oxunur.", listOf(
            PhoneticExample("sun", "günəş", "☀️", "s", "/sʌn/"),
            PhoneticExample("star", "ulduz", "⭐", "s", "/stɑː/"),
            PhoneticExample("sea", "dəniz", "🌊", "s", "/siː/")
        )),
        AlphabetLetterInfo("T", "T", "t", "ti", "/tiː/", "[Sam] - samit", false, "Yüngül nəfəsli «t»; th birləşməsi isə dişarası [θ] və ya [ð] kimi oxunur.", listOf(
            PhoneticExample("tree", "ağac", "🌳", "t", "/triː/"),
            PhoneticExample("tea", "çay", "🍵", "t", "/tiː/"),
            PhoneticExample("time", "vaxt", "⏰", "t", "/taɪm/")
        )),
        AlphabetLetterInfo("U", "U", "u", "yu", "/juː/", "[Sa] - sait", true, "Qapalı hecada [ʌ] (qısa «a»), açıq hecada isə [juː] (yu) və ya [uː] oxunur.", listOf(
            PhoneticExample("umbrella", "çətir", "☂️", "u", "/ʌmˈbrel.ə/"),
            PhoneticExample("up", "yuxarı", "⬆️", "u", "/ʌp/"),
            PhoneticExample("unicorn", "təkbuynuz", "🦄", "u", "/ˈjuː.nɪ.kɔːn/")
        )),
        AlphabetLetterInfo("V", "V", "v", "vi", "/viː/", "[Sam] - samit", false, "Üst dişləri alt dodağa toxundurub səsli «v» tələffüz edin.", listOf(
            PhoneticExample("van", "mikroavtobus", "🚐", "v", "/væn/"),
            PhoneticExample("violin", "skripka", "🎻", "v", "/ˌvaɪ.əˈlɪn/"),
            PhoneticExample("vase", "güldan", "🏺", "v", "/vɑːz/")
        )),
        AlphabetLetterInfo("W", "W", "w", "dablyu", "/ˈdʌb.əl.juː/", "[Sam] - samit", false, "Dodaqları büzərək [w] səsi verilir; r hərfindən əvvəl (write) səssizdir.", listOf(
            PhoneticExample("water", "su", "💧", "w", "/ˈwɔː.tə/"),
            PhoneticExample("window", "pəncərə", "🪟", "w", "/ˈwɪn.dəʊ/"),
            PhoneticExample("watch", "saat", "⌚", "w", "/wɒtʃ/")
        )),
        AlphabetLetterInfo("X", "X", "x", "eks", "/eks/", "[Sam] - samit", false, "Əsasən [ks], saitdən əvvəl vurğulu hecada [ɡz], söz başında isə [z] oxunur.", listOf(
            PhoneticExample("box", "qutu", "📦", "x", "/bɒks/"),
            PhoneticExample("six", "altı", "6️⃣", "x", "/sɪks/"),
            PhoneticExample("taxi", "taksi", "🚕", "x", "/ˈtæk.si/")
        )),
        AlphabetLetterInfo("Y", "Y", "y", "vay", "/waɪ/", "[Sam] - samit", false, "Söz başında [j] (y), söz ortasında və sonunda isə [aɪ] və ya [i] sait səsi verir.", listOf(
            PhoneticExample("yellow", "sarı", "🟡", "y", "/ˈjel.əʊ/"),
            PhoneticExample("year", "il", "📅", "y", "/jɪə/"),
            PhoneticExample("yes", "bəli", "✅", "y", "/jes/")
        )),
        AlphabetLetterInfo("Z", "Z", "z", "zed", "/zed/", "[Sam] - samit", false, "Britaniya ingiliscəsində «zed», Amerika ingiliscəsində «zi» adlanır.", listOf(
            PhoneticExample("zebra", "zebra", "🦓", "z", "/ˈzeb.rə/"),
            PhoneticExample("zero", "sıfır", "0️⃣", "z", "/ˈzɪə.rəʊ/"),
            PhoneticExample("zoo", "zoopark", "🦁", "z", "/zuː/")
        ))
    )

    private val englishRuleGroups: List<PhoneticRuleGroup> = buildGroups(
        listOf(
            // A (9 rules)
            PhoneticRuleItem("en_a_ae", "A", "æ", "Qapalı hecada A", "Vurğulu qapalı hecada (samitlə bitəndə) a hərfi [æ] — açıq «ə» kimi oxunur.", listOf(
                PhoneticExample("apple", "alma", "🍎", "a", "/ˈæp.əl/"),
                PhoneticExample("man", "kişi", "👨", "a", "/mæn/"),
                PhoneticExample("family", "ailə", "👨‍👩‍👧", "a", "/ˈfæm.ə.li/")
            )),
            PhoneticRuleItem("en_a_ei", "A", "eɪ", "Açıq hecada A", "Söz sonunda səssiz e və ya açıq heca olduqda a hərfi əlifbadakı adı kimi [eɪ] oxunur.", listOf(
                PhoneticExample("cake", "tort", "🍰", "a", "/keɪk/"),
                PhoneticExample("April", "aprel", "📅", "A", "/ˈeɪ.prəl/"),
                PhoneticExample("able", "bacarıqlı", "💪", "a", "/ˈeɪ.bəl/")
            )),
            PhoneticRuleItem("en_a_ai_ay", "A", "eɪ", "ai / ay birləşməsi", "ai və ay birləşmələri demək olar ki, həmişə [eɪ] (ey) səsi verir.", listOf(
                PhoneticExample("rain", "yağış", "🌧️", "ai", "/reɪn/"),
                PhoneticExample("day", "gün", "☀️", "ay", "/deɪ/"),
                PhoneticExample("train", "qatar", "🚆", "ai", "/treɪn/")
            )),
            PhoneticRuleItem("en_a_oo", "A", "ɔː", "au / aw / al birləşmələri", "au, aw və l qarşısında a (all, ball) uzadılmış [ɔː] (o) kimi oxunur.", listOf(
                PhoneticExample("autumn", "payız", "🍂", "au", "/ˈɔː.təm/"),
                PhoneticExample("draw", "çəkmək", "🎨", "aw", "/drɔː/"),
                PhoneticExample("ball", "top", "⚽", "a", "/bɔːl/")
            )),
            PhoneticRuleItem("en_a_ar", "A", "ɑː", "a + r birləşməsi", "ar birləşməsi dərin və uzun [ɑː] səsi verir; r çox vaxt Britaniya variantında oxunmur.", listOf(
                PhoneticExample("car", "maşın", "🚗", "ar", "/kɑː/"),
                PhoneticExample("star", "ulduz", "⭐", "ar", "/stɑː/"),
                PhoneticExample("park", "park", "🌳", "ar", "/pɑːk/")
            )),
            PhoneticRuleItem("en_a_wa", "A", "ɒ", "w / qu sonrası A", "w və qu-dan sonra gələn a qapalı hecada qısa [ɒ] (o) kimi səslənir.", listOf(
                PhoneticExample("was", "idi", "🕰️", "a", "/wɒz/"),
                PhoneticExample("watch", "saat", "⌚", "a", "/wɒtʃ/"),
                PhoneticExample("want", "istəmək", "🙌", "a", "/wɒnt/")
            )),
            PhoneticRuleItem("en_a_ea", "A", "eə", "are / air birləşmələri", "are və air birləşmələri [eə] diftonqu kimi tələffüz olunur.", listOf(
                PhoneticExample("care", "qayğı", "💛", "are", "/keə/"),
                PhoneticExample("air", "hava", "💨", "air", "/eə/"),
                PhoneticExample("chair", "stul", "🪑", "air", "/tʃeə/")
            )),
            PhoneticRuleItem("en_a_schwa", "A", "ə", "Vurğusuz A (şva)", "Vurğusuz hecalarda «a» hərfi qısa, neytral [ə] səsinə çevrilir (məs., «banana» sözündə yalnız birinci və sonuncu «a» [ə], ortadakı vurğulu «a» isə [ɑː] oxunur).", listOf(
                PhoneticExample("about", "haqqında", "💬", "a", "/əˈbaʊt/"),
                PhoneticExample("away", "uzaqda", "➡️", "a", "/əˈweɪ/"),
                PhoneticExample("sofa", "divan", "🛋️", "a", "/ˈsəʊ.fə/")
            )),
            PhoneticRuleItem("en_a_ie", "A", "iː", "ae birləşməsi (Britaniya)", "Britaniya ingiliscəsində tibbi və elmi mənşəli sözlərdə «ae» adətən uzun [iː] kimi oxunur (ABŞ-da çox vaxt sadəcə «e» yazılır).", listOf(
                PhoneticExample("anaemia", "anemiya", "🩺", "ae", "/əˈniː.mi.ə/"),
                PhoneticExample("aesthetic", "estetik", "✨", "ae", "/iːsˈθet.ɪk/")
            )),
            PhoneticRuleItem("en_a_age", "A", "ɪ", "Vurğusuz -age sonluğu", "İki və daha çox hecalı sözlərin vurğusuz -age sonluğunda «a» qısa [ɪ] kimi tələffüz olunur (məs., village, message).", listOf(
                PhoneticExample("village", "kənd", "🏡", "age", "/ˈvɪl.ɪdʒ/"),
                PhoneticExample("package", "bağlama", "📦", "age", "/ˈpæk.ɪdʒ/"),
                PhoneticExample("message", "mesaj", "💬", "age", "/ˈmes.ɪdʒ/")
            )),

            // B (2 rules)
            PhoneticRuleItem("en_b_std", "B", "b", "Adi B səsi", "b hərfi demək olar ki, həmişə aydın [b] kimi oxunur.", listOf(
                PhoneticExample("book", "kitab", "📘", "b", "/bʊk/"),
                PhoneticExample("bird", "quş", "🐦", "b", "/bɜːd/"),
                PhoneticExample("banana", "banan", "🍌", "b", "/bəˈnɑː.nə/")
            )),
            PhoneticRuleItem("en_b_silent", "B", "∅", "Səssiz B (mb / bt)", "Söz sonunda mb və ya bəzi bt birləşmələrində b tələffüz olunmur.", listOf(
                PhoneticExample("climb", "dırmanmaq", "🧗", "b", "/klaɪm/"),
                PhoneticExample("thumb", "baş barmaq", "👍", "b", "/θʌm/"),
                PhoneticExample("debt", "borc", "💳", "b", "/det/")
            )),

            // C (4 rules)
            PhoneticRuleItem("en_c_k", "C", "k", "Sərt C — [k]", "a, o, u, samitlər qarşısında və söz sonunda c hərfi [k] kimi oxunur.", listOf(
                PhoneticExample("cat", "pişik", "🐱", "c", "/kæt/"),
                PhoneticExample("coffee", "qəhvə", "☕", "c", "/ˈkɒf.i/"),
                PhoneticExample("music", "musiqi", "🎵", "c", "/ˈmjuː.zɪk/")
            )),
            PhoneticRuleItem("en_c_s", "C", "s", "Yumşaq C — [s]", "e, i, y saitlərindən əvvəl c hərfi [s] kimi oxunur.", listOf(
                PhoneticExample("city", "şəhər", "🏙️", "c", "/ˈsɪt.i/"),
                PhoneticExample("ice", "buz", "🧊", "c", "/aɪs/"),
                PhoneticExample("cycle", "velosiped", "🚲", "c", "/ˈsaɪ.kəl/")
            )),
            PhoneticRuleItem("en_c_ch", "C", "tʃ", "ch birləşməsi", "ch birləşməsi əksər ingilis sözlərində [tʃ] (ç) kimi oxunur.", listOf(
                PhoneticExample("chair", "stul", "🪑", "ch", "/tʃeə/"),
                PhoneticExample("teacher", "müəllim", "🧑‍🏫", "ch", "/ˈtiː.tʃə/"),
                PhoneticExample("watch", "saat", "⌚", "ch", "/wɒtʃ/")
            )),
            PhoneticRuleItem("en_c_ck", "C", "k", "ck birləşməsi", "Qısa saitdən sonra gələn ck tək [k] səsi kimi oxunur.", listOf(
                PhoneticExample("clock", "saat", "🕒", "ck", "/klɒk/"),
                PhoneticExample("black", "qara", "⚫", "ck", "/blæk/"),
                PhoneticExample("duck", "ördək", "🦆", "ck", "/dʌk/")
            )),
            PhoneticRuleItem("en_c_sh", "C", "ʃ", "Saitdən əvvəl ci / ce → [ʃ]", "Alınma sözlərdə saitdən əvvəl gələn vurğusuz «ci» və «ce» birləşmələri [ʃ] («ş») kimi oxunur.", listOf(
                PhoneticExample("ocean", "okean", "🌊", "ce", "/ˈəʊ.ʃən/"),
                PhoneticExample("special", "xüsusi", "⭐", "ci", "/ˈspeʃ.əl/"),
                PhoneticExample("social", "sosial", "👥", "ci", "/ˈsəʊ.ʃəl/")
            )),

            // D (2 rules)
            PhoneticRuleItem("en_d_std", "D", "d", "Adi D səsi", "d hərfi əksər sözlərdə yumşaq [d] kimi tələffüz olunur.", listOf(
                PhoneticExample("dog", "it", "🐶", "d", "/dɒɡ/"),
                PhoneticExample("door", "qapı", "🚪", "d", "/dɔː/"),
                PhoneticExample("red", "qırmızı", "🔴", "d", "/red/")
            )),
            PhoneticRuleItem("en_d_ed", "D", "t/d/ɪd", "-ed sonluğu", "Kar samitdən sonra [t], cingiltili/saitdən sonra [d], t/d sonrası isə [ɪd] oxunur.", listOf(
                PhoneticExample("worked", "işlədi", "💼", "ed", "/wɜːkt/"),
                PhoneticExample("played", "oynadı", "🎮", "ed", "/pleɪd/"),
                PhoneticExample("wanted", "istədi", "✨", "ed", "/ˈwɒn.tɪd/")
            )),

            // E (5 rules)
            PhoneticRuleItem("en_e_short", "E", "e", "Qapalı hecada E", "Qapalı vurğulu hecada e hərfi qısa [e] kimi oxunur.", listOf(
                PhoneticExample("bed", "çarpayı", "🛏️", "e", "/bed/"),
                PhoneticExample("pen", "qələm", "🖊️", "e", "/pen/"),
                PhoneticExample("desk", "masa", "🪑", "e", "/desk/")
            )),
            PhoneticRuleItem("en_e_ee_ea", "E", "iː", "ee / ea uzun [iː]", "ee və bir çox ea birləşmələri uzun [iː] kimi səslənir.", listOf(
                PhoneticExample("tree", "ağac", "🌳", "ee", "/triː/"),
                PhoneticExample("tea", "çay", "🍵", "ea", "/tiː/"),
                PhoneticExample("green", "yaşıl", "🟢", "ee", "/ɡriːn/")
            )),
            PhoneticRuleItem("en_e_er", "E", "ɜː", "er (vurğulu)", "Vurğulu hecada «er» birləşməsi dərin və uzun [ɜː] səsi verir; Britaniya variantında «r» oxunmur, ABŞ variantında yumşaq [r] ilə [ɝ] kimi deyilir.", listOf(
                PhoneticExample("her", "onun", "👩", "er", "/hɜː/"),
                PhoneticExample("person", "şəxs", "🧑", "er", "/ˈpɜː.sən/"),
                PhoneticExample("verb", "feil", "📖", "er", "/vɜːb/")
            )),
            PhoneticRuleItem("en_e_ear", "E", "ɪə", "ear / eer diftonqu", "Britaniya ingiliscəsində «ear» və «eer» birləşmələri əksər hallarda [ɪə] kimi tələffüz olunur (bear, wear kimi istisnalar [eə]).", listOf(
                PhoneticExample("ear", "qulaq", "👂", "ear", "/ɪə/"),
                PhoneticExample("year", "il", "📅", "ear", "/jɪə/"),
                PhoneticExample("deer", "maral", "🦌", "eer", "/dɪə/")
            )),
            PhoneticRuleItem("en_e_silent", "E", "∅", "Səssiz son E", "Söz sonundakı tək «e» oxunmur və adətən əvvəlki saitin açıq heca kimi (əlifba adı ilə) oxunmasına işarə edir.", listOf(
                PhoneticExample("make", "etmək", "🛠️", "e", "/meɪk/"),
                PhoneticExample("name", "ad", "🏷️", "e", "/neɪm/"),
                PhoneticExample("home", "ev", "🏡", "e", "/həʊm/")
            )),

            // F (1 rule)
            PhoneticRuleItem("en_f_std", "F", "f", "F səsi", "f hərfi həmişə aydın [f] səsi kimi oxunur (of istisna olaraq [v]).", listOf(
                PhoneticExample("fish", "balıq", "🐟", "f", "/fɪʃ/"),
                PhoneticExample("friend", "dost", "🤝", "f", "/frend/"),
                PhoneticExample("coffee", "qəhvə", "☕", "ff", "/ˈkɒf.i/")
            )),

            // G (3 rules)
            PhoneticRuleItem("en_g_hard", "G", "ɡ", "Sərt G — [ɡ]", "a, o, u və samitlərdən əvvəl g hərfi [ɡ] kimi oxunur.", listOf(
                PhoneticExample("go", "getmək", "🚶", "g", "/ɡəʊ/"),
                PhoneticExample("game", "oyun", "🎮", "g", "/ɡeɪm/"),
                PhoneticExample("garden", "bağ", "🌿", "g", "/ˈɡɑː.dən/")
            )),
            PhoneticRuleItem("en_g_soft", "G", "dʒ", "Yumşaq G — [dʒ]", "e, i, y saitlərindən əvvəl «g» çox vaxt [dʒ] («c») kimi səslənir (get, give, girl kimi bəzi ümumi sözlər istisna olaraq [ɡ] qalır).", listOf(
                PhoneticExample("page", "səhifə", "📄", "g", "/peɪdʒ/"),
                PhoneticExample("orange", "portağal", "🍊", "g", "/ˈɒr.ɪndʒ/"),
                PhoneticExample("gym", "idman zalı", "🏋️", "g", "/dʒɪm/")
            )),
            PhoneticRuleItem("en_g_silent", "G", "∅", "Səssiz G (gn / gh)", "n qarşısında gn və bəzi gh birləşmələrində g səssiz qalır.", listOf(
                PhoneticExample("sign", "işarə", "🪧", "g", "/saɪn/"),
                PhoneticExample("night", "gecə", "🌃", "gh", "/naɪt/"),
                PhoneticExample("light", "işıq", "💡", "gh", "/laɪt/")
            )),

            // H (2 rules)
            PhoneticRuleItem("en_h_std", "H", "h", "Yumşaq H səsi", "Söz başında sait qarşısında yüngül nəfəsli [h] kimi oxunur.", listOf(
                PhoneticExample("hello", "salam", "👋", "h", "/həˈləʊ/"),
                PhoneticExample("happy", "xoşbəxt", "😊", "h", "/ˈhæp.i/"),
                PhoneticExample("house", "ev", "🏠", "h", "/haʊs/")
            )),
            PhoneticRuleItem("en_h_silent", "H", "∅", "Səssiz H", "hour, honest, heir kimi bir neçə sözün başında h oxunmur.", listOf(
                PhoneticExample("hour", "saat (müddət)", "⏳", "h", "/aʊə/"),
                PhoneticExample("honest", "dürüst", "🤝", "h", "/ˈɒn.ɪst/")
            )),

            // I (3 rules)
            PhoneticRuleItem("en_i_short", "I", "ɪ", "Qapalı hecada I", "Qapalı hecada i hərfi qısa [ɪ] kimi oxunur.", listOf(
                PhoneticExample("fish", "balıq", "🐟", "i", "/fɪʃ/"),
                PhoneticExample("milk", "süd", "🥛", "i", "/mɪlk/"),
                PhoneticExample("sit", "oturmaq", "🪑", "i", "/sɪt/")
            )),
            PhoneticRuleItem("en_i_ai", "I", "aɪ", "Açıq hecada I / igh", "Açıq hecada və igh birləşməsində i [aɪ] (ay) kimi oxunur.", listOf(
                PhoneticExample("time", "vaxt", "⏰", "i", "/taɪm/"),
                PhoneticExample("bike", "velosiped", "🚲", "i", "/baɪk/"),
                PhoneticExample("night", "gecə", "🌃", "igh", "/naɪt/")
            )),
            PhoneticRuleItem("en_i_ir", "I", "ɜː", "ir birləşməsi", "Vurğulu ir birləşməsi uzun [ɜː] səsi verir.", listOf(
                PhoneticExample("bird", "quş", "🐦", "ir", "/bɜːd/"),
                PhoneticExample("girl", "qız", "👧", "ir", "/ɡɜːl/"),
                PhoneticExample("first", "birinci", "🥇", "ir", "/fɜːst/")
            )),

            // J (1 rule)
            PhoneticRuleItem("en_j_std", "J", "dʒ", "J həmişə [dʒ]", "İngiliscə j hərfi bütün sözlərdə [dʒ] (Azərbaycan «c») kimi oxunur.", listOf(
                PhoneticExample("juice", "şirə", "🧃", "j", "/dʒuːs/"),
                PhoneticExample("job", "iş", "💼", "j", "/dʒɒb/"),
                PhoneticExample("jump", "tullanmaq", "🦘", "j", "/dʒʌmp/")
            )),

            // K (2 rules)
            PhoneticRuleItem("en_k_std", "K", "k", "K səsi", "k hərfi aydın [k] kimi oxunur.", listOf(
                PhoneticExample("key", "açar", "🔑", "k", "/kiː/"),
                PhoneticExample("kitchen", "mətbəx", "🍳", "k", "/ˈkɪtʃ.ɪn/"),
                PhoneticExample("book", "kitab", "📘", "k", "/bʊk/")
            )),
            PhoneticRuleItem("en_k_silent", "K", "∅", "Səssiz K (kn)", "Söz başında n qarşısındakı k heç vaxt tələffüz olunmur.", listOf(
                PhoneticExample("know", "bilmək", "🧠", "k", "/nəʊ/"),
                PhoneticExample("knife", "bıçaq", "🔪", "k", "/naɪf/"),
                PhoneticExample("knee", "diz", "🦵", "k", "/niː/")
            )),

            // L (2 rules)
            PhoneticRuleItem("en_l_std", "L", "l", "L səsi", "Söz başında incə, sonunda isə bir qədər qalın [l] səsi verilir.", listOf(
                PhoneticExample("lamp", "lampa", "💡", "l", "/læmp/"),
                PhoneticExample("lemon", "limon", "🍋", "l", "/ˈlem.ən/"),
                PhoneticExample("school", "məktəb", "🏫", "l", "/skuːl/")
            )),
            PhoneticRuleItem("en_l_silent", "L", "∅", "Səssiz L", "walk, talk, half, calm kimi sözlərdə l səssizdir.", listOf(
                PhoneticExample("walk", "gəzmək", "🚶", "l", "/wɔːk/"),
                PhoneticExample("talk", "danışmaq", "🗣️", "l", "/tɔːk/"),
                PhoneticExample("half", "yarım", "½", "l", "/hɑːf/")
            )),

            // M (1 rule)
            PhoneticRuleItem("en_m_std", "M", "m", "M səsi", "m hərfi bütün mövqelərdə aydın [m] kimi oxunur.", listOf(
                PhoneticExample("map", "xəritə", "🗺️", "m", "/mæp/"),
                PhoneticExample("morning", "səhər", "🌅", "m", "/ˈmɔː.nɪŋ/"),
                PhoneticExample("room", "otaq", "🛏️", "m", "/ruːm/")
            )),

            // N (2 rules)
            PhoneticRuleItem("en_n_std", "N", "n", "Adi N səsi", "n hərfi normal [n] samiti kimi oxunur.", listOf(
                PhoneticExample("nose", "burun", "👃", "n", "/nəʊz/"),
                PhoneticExample("new", "yeni", "🆕", "n", "/njuː/"),
                PhoneticExample("sun", "günəş", "☀️", "n", "/sʌn/")
            )),
            PhoneticRuleItem("en_n_ng", "N", "ŋ", "ng burun səsi", "ng birləşməsində g ayrı oxunmur, burundan tək [ŋ] səsi çıxarılır.", listOf(
                PhoneticExample("sing", "oxumaq", "🎤", "ng", "/sɪŋ/"),
                PhoneticExample("song", "mahnı", "🎶", "ng", "/sɒŋ/"),
                PhoneticExample("ring", "üzük", "💍", "ng", "/rɪŋ/")
            )),

            // O (5 rules)
            PhoneticRuleItem("en_o_short", "O", "ɒ", "Qapalı hecada O", "Qapalı vurğulu hecada o hərfi qısa açıq [ɒ] kimi oxunur.", listOf(
                PhoneticExample("hot", "isti", "🔥", "o", "/hɒt/"),
                PhoneticExample("dog", "it", "🐶", "o", "/dɒɡ/"),
                PhoneticExample("box", "qutu", "📦", "o", "/bɒks/")
            )),
            PhoneticRuleItem("en_o_ou", "O", "əʊ", "Açıq hecada O / oa / ow", "Açıq hecada, oa və bir çox ow birləşmələrində [əʊ] səslənir.", listOf(
                PhoneticExample("home", "ev", "🏡", "o", "/həʊm/"),
                PhoneticExample("boat", "qayıq", "⛵", "oa", "/bəʊt/"),
                PhoneticExample("snow", "qar", "❄️", "ow", "/snəʊ/")
            )),
            PhoneticRuleItem("en_o_oo", "O", "uː", "oo uzun [uː]", "Əksər sözlərdə qoşa oo uzun [uː] (food, moon) kimi oxunur.", listOf(
                PhoneticExample("moon", "ay", "🌙", "oo", "/muːn/"),
                PhoneticExample("food", "yemək", "🍲", "oo", "/fuːd/"),
                PhoneticExample("school", "məktəb", "🏫", "oo", "/skuːl/")
            )),
            PhoneticRuleItem("en_o_or", "O", "ɔː", "or / oor birləşməsi", "Vurğulu «or» və «oor» birləşmələri Britaniya ingiliscəsində uzun [ɔː] kimi səslənir (ABŞ-da sonda yumşaq [r] eşidilir).", listOf(
                PhoneticExample("door", "qapı", "🚪", "oor", "/dɔː/"),
                PhoneticExample("sport", "idman", "🏅", "or", "/spɔːt/"),
                PhoneticExample("horse", "at", "🐴", "or", "/hɔːs/")
            )),
            PhoneticRuleItem("en_o_ou_au", "O", "aʊ", "ou / ow diftonqu", "house, cloud, cow kimi sözlərdə ou/ow [aʊ] kimi oxunur.", listOf(
                PhoneticExample("house", "ev", "🏠", "ou", "/haʊs/"),
                PhoneticExample("cloud", "bulud", "☁️", "ou", "/klaʊd/"),
                PhoneticExample("flower", "gül", "🌸", "ow", "/ˈflaʊ.ə/")
            )),

            // P (2 rules)
            PhoneticRuleItem("en_p_std", "P", "p", "P səsi", "p hərfi yüngül nəfəsli [p] kimi oxunur.", listOf(
                PhoneticExample("pen", "qələm", "🖊️", "p", "/pen/"),
                PhoneticExample("paper", "kağız", "📄", "p", "/ˈpeɪ.pə/"),
                PhoneticExample("cup", "fincan", "☕", "p", "/kʌp/")
            )),
            PhoneticRuleItem("en_p_ph", "P", "f", "ph birləşməsi", "Yunan mənşəli sözlərdə ph həmişə [f] kimi oxunur.", listOf(
                PhoneticExample("phone", "telefon", "📱", "ph", "/fəʊn/"),
                PhoneticExample("photo", "fotoşəkil", "📷", "ph", "/ˈfəʊ.təʊ/"),
                PhoneticExample("elephant", "fil", "🐘", "ph", "/ˈel.ɪ.fənt/")
            )),

            // Q (1 rule)
            PhoneticRuleItem("en_q_qu", "Q", "kw", "qu birləşməsi", "q hərfi həmişə u ilə işlənir və [kw] kimi tələffüz olunur.", listOf(
                PhoneticExample("queen", "kraliça", "👸", "qu", "/kwiːn/"),
                PhoneticExample("quick", "sürətli", "⚡", "qu", "/kwɪk/"),
                PhoneticExample("quiet", "sakit", "🤫", "qu", "/ˈkwaɪ.ət/")
            )),

            // R (1 rule)
            PhoneticRuleItem("en_r_std", "R", "r", "Yumşaq ingiliscə R", "Dil ucunu yuxarı qaldırıb titrətmədən [r] səsi verilir; Britaniya variantında (RP) yalnız saitdən əvvəl oxunur, söz/heca sonunda (car, park) səslənmir — növbəti söz saitlə başlasa bağlayıcı [r] kimi eşidilir (far away).", listOf(
                PhoneticExample("rain", "yağış", "🌧️", "r", "/reɪn/"),
                PhoneticExample("read", "oxumaq", "📚", "r", "/riːd/"),
                PhoneticExample("river", "çay", "🏞️", "r", "/ˈrɪv.ə/")
            )),

            // S (3 rules)
            PhoneticRuleItem("en_s_std", "S", "s", "Kar S — [s]", "Söz başında və kar samitlərdən sonra s [s] kimi oxunur.", listOf(
                PhoneticExample("sun", "günəş", "☀️", "s", "/sʌn/"),
                PhoneticExample("star", "ulduz", "⭐", "s", "/stɑː/"),
                PhoneticExample("bus", "avtobus", "🚌", "s", "/bʌs/")
            )),
            PhoneticRuleItem("en_s_z", "S", "z", "Cingiltili S — [z]", "İki sait arasında və ya cingiltili samitdən sonra s [z] kimi oxunur.", listOf(
                PhoneticExample("music", "musiqi", "🎵", "s", "/ˈmjuː.zɪk/"),
                PhoneticExample("rose", "qızılgül", "🌹", "s", "/rəʊz/"),
                PhoneticExample("days", "günlər", "📆", "s", "/deɪz/")
            )),
            PhoneticRuleItem("en_s_sh", "S", "ʃ", "sh birləşməsi", "sh birləşməsi həmişə Azərbaycan dilindəki «ş» [ʃ] kimi səslənir.", listOf(
                PhoneticExample("ship", "gəmi", "🚢", "sh", "/ʃɪp/"),
                PhoneticExample("shoe", "ayaqqabı", "👟", "sh", "/ʃuː/"),
                PhoneticExample("fish", "balıq", "🐟", "sh", "/fɪʃ/")
            )),

            // T (4 rules)
            PhoneticRuleItem("en_t_std", "T", "t", "Adi T səsi", "Söz başında yüngül aspirasiya ilə [t] kimi tələffüz olunur.", listOf(
                PhoneticExample("time", "vaxt", "⏰", "t", "/taɪm/"),
                PhoneticExample("table", "masa", "🪑", "t", "/ˈteɪ.bəl/"),
                PhoneticExample("cat", "pişik", "🐱", "t", "/kæt/")
            )),
            PhoneticRuleItem("en_t_th_unv", "T", "θ", "Kar th — [θ]", "Dil ucunu dişlərin arasına qoyaraq nəfəslə kar [θ] səsi çıxarın.", listOf(
                PhoneticExample("think", "düşünmək", "🤔", "th", "/θɪŋk/"),
                PhoneticExample("three", "üç", "3️⃣", "th", "/θriː/"),
                PhoneticExample("thank", "təşəkkür", "🙏", "th", "/θæŋk/")
            )),
            PhoneticRuleItem("en_t_th_v", "T", "ð", "Cingiltili th — [ð]", "Artikl və əvəzliklərdə th səsli, cingiltili [ð] kimi oxunur.", listOf(
                PhoneticExample("this", "bu", "👉", "th", "/ðɪs/"),
                PhoneticExample("mother", "ana", "👩", "th", "/ˈmʌð.ə/"),
                PhoneticExample("weather", "hava", "🌤️", "th", "/ˈweð.ə/")
            )),
            PhoneticRuleItem("en_t_tion", "T", "ʃən", "-tion sonluğu", "Söz sonundakı -tion adətən [ʃən] kimi tələffüz olunur (lakin «s» hərfindən sonra gəldikdə — məs. question — [tʃən] oxunur).", listOf(
                PhoneticExample("station", "stansiya", "🚉", "tion", "/ˈsteɪ.ʃən/"),
                PhoneticExample("nation", "millət", "🌍", "tion", "/ˈneɪ.ʃən/"),
                PhoneticExample("information", "məlumat", "ℹ️", "tion", "/ˌɪn.fəˈmeɪ.ʃən/")
            )),

            // U (4 rules)
            PhoneticRuleItem("en_u_short", "U", "ʌ", "Qapalı hecada U", "Qapalı vurğulu hecada «u» qısa açıq [ʌ] (qısa «a»ya yaxın) kimi oxunur.", listOf(
                PhoneticExample("cup", "fincan", "☕", "u", "/kʌp/"),
                PhoneticExample("sun", "günəş", "☀️", "u", "/sʌn/"),
                PhoneticExample("bus", "avtobus", "🚌", "u", "/bʌs/")
            )),
            PhoneticRuleItem("en_u_ju", "U", "juː", "Açıq hecada U", "Açıq hecada «u» çox vaxt [juː] («yu») kimi oxunur.", listOf(
                PhoneticExample("music", "musiqi", "🎵", "u", "/ˈmjuː.zɪk/"),
                PhoneticExample("student", "tələbə", "🎓", "u", "/ˈstjuː.dənt/"),
                PhoneticExample("use", "istifadə etmək", "🔧", "u", "/juːz/")
            )),
            PhoneticRuleItem("en_u_oo", "U", "uː", "r / l / j sonrası U və ui", "r, l, j samitlərindən sonra açıq hecada «u» və «ui» birləşməsi uzun [uː] kimi səslənir.", listOf(
                PhoneticExample("blue", "mavi", "🔵", "u", "/bluː/"),
                PhoneticExample("rule", "qayda", "📏", "u", "/ruːl/"),
                PhoneticExample("juice", "şirə", "🧃", "ui", "/dʒuːs/")
            )),
            PhoneticRuleItem("en_u_ur", "U", "ɜː", "ur birləşməsi", "Vurğulu ur birləşməsi uzun [ɜː] səsi verir.", listOf(
                PhoneticExample("turn", "dönmək", "↪️", "ur", "/tɜːn/"),
                PhoneticExample("purple", "bənövşəyi", "🟣", "ur", "/ˈpɜː.pəl/"),
                PhoneticExample("nurse", "tibb bacısı", "👩‍⚕️", "ur", "/nɜːs/")
            )),

            // V (1 rule)
            PhoneticRuleItem("en_v_std", "V", "v", "V səsi", "Alt dodaqla üst dişləri titrədərək aydın [v] səsi çıxarılır.", listOf(
                PhoneticExample("voice", "səs", "🔊", "v", "/vɔɪs/"),
                PhoneticExample("river", "çay", "🏞️", "v", "/ˈrɪv.ə/"),
                PhoneticExample("love", "sevgi", "❤️", "v", "/lʌv/")
            )),

            // W (3 rules)
            PhoneticRuleItem("en_w_std", "W", "w", "Dodaqlanan W", "Dodaqları irəli büzüb [w] səsi verin (v ilə qarışdırmayın).", listOf(
                PhoneticExample("water", "su", "💧", "w", "/ˈwɔː.tə/"),
                PhoneticExample("window", "pəncərə", "🪟", "w", "/ˈwɪn.dəʊ/"),
                PhoneticExample("week", "həftə", "📅", "w", "/wiːk/")
            )),
            PhoneticRuleItem("en_w_wr", "W", "∅", "Səssiz W (wr)", "wr birləşməsinin başında w tələffüz olunmur.", listOf(
                PhoneticExample("write", "yazmaq", "✍️", "w", "/raɪt/"),
                PhoneticExample("wrong", "səhv", "❌", "w", "/rɒŋ/"),
                PhoneticExample("wrist", "bilək", "⌚", "w", "/rɪst/")
            )),
            PhoneticRuleItem("en_w_wh", "W", "w/h", "wh birləşməsi", "Çox sözlərdə [w] oxunur; «o» saitindən əvvəl (who, whole, whose) isə [w] səssiz qalır və yalnız [h] səslənir.", listOf(
                PhoneticExample("what", "nə", "❓", "wh", "/wɒt/"),
                PhoneticExample("when", "nə vaxt", "🕒", "wh", "/wen/"),
                PhoneticExample("who", "kim", "🧑", "wh", "/huː/")
            )),

            // X (2 rules)
            PhoneticRuleItem("en_x_ks", "X", "ks", "Kar X — [ks]", "Söz sonunda və kar samit qarşısında «x» [ks] kimi oxunur.", listOf(
                PhoneticExample("box", "qutu", "📦", "x", "/bɒks/"),
                PhoneticExample("taxi", "taksi", "🚕", "x", "/ˈtæk.si/"),
                PhoneticExample("six", "altı", "6️⃣", "x", "/sɪks/")
            )),
            PhoneticRuleItem("en_x_gz", "X", "ɡz", "Cingiltili X — [ɡz]", "Vurğulu saitdən əvvəl ex- birləşməsində «x» cingiltili [ɡz] kimi oxunur.", listOf(
                PhoneticExample("exam", "imtahan", "📝", "x", "/ɪɡˈzæm/"),
                PhoneticExample("example", "nümunə", "💡", "x", "/ɪɡˈzɑːm.pəl/"),
                PhoneticExample("exact", "dəqiq", "🎯", "x", "/ɪɡˈzækt/")
            )),

            // Y (3 rules)
            PhoneticRuleItem("en_y_j", "Y", "j", "Söz başında Y — [j]", "Saitdən əvvəl gəldikdə samit [j] (y) kimi oxunur.", listOf(
                PhoneticExample("yes", "bəli", "✅", "y", "/jes/"),
                PhoneticExample("yellow", "sarı", "🟡", "y", "/ˈjel.əʊ/"),
                PhoneticExample("young", "gənc", "🧑", "y", "/jʌŋ/")
            )),
            PhoneticRuleItem("en_y_i", "Y", "i", "Vurğusuz sonda Y — [i]", "Çoxhecalı sözlərin sonunda vurğusuz y qısa [i] kimi səslənir.", listOf(
                PhoneticExample("happy", "xoşbəxt", "😊", "y", "/ˈhæp.i/"),
                PhoneticExample("city", "şəhər", "🏙️", "y", "/ˈsɪt.i/"),
                PhoneticExample("family", "ailə", "👨‍👩‍👧", "y", "/ˈfæm.ə.li/")
            )),
            PhoneticRuleItem("en_y_ai", "Y", "aɪ", "Vurğulu sonda Y — [aɪ]", "Təkhecalı sözlərin sonunda y [aɪ] (ay) kimi oxunur.", listOf(
                PhoneticExample("sky", "göy", "🌌", "y", "/skaɪ/"),
                PhoneticExample("fly", "uçmaq", "🕊️", "y", "/flaɪ/"),
                PhoneticExample("my", "mənim", "👤", "y", "/maɪ/")
            )),

            // Z (1 rule)
            PhoneticRuleItem("en_z_std", "Z", "z", "Z səsi", "z hərfi həmişə cingiltili [z] kimi oxunur.", listOf(
                PhoneticExample("zebra", "zebra", "🦓", "z", "/ˈzeb.rə/"),
                PhoneticExample("zero", "sıfır", "0️⃣", "z", "/ˈzɪə.rəʊ/"),
                PhoneticExample("zoo", "zoopark", "🦁", "z", "/zuː/")
            ))
        ),
        order = ('A'..'Z').map { it.toString() }
    )

    // ───────────────────────────────────────────────────────────────
    //  GERMAN (30 letters incl. Ä Ö Ü ß + authentic reading rules)
    // ───────────────────────────────────────────────────────────────

    private val germanLetters: List<AlphabetLetterInfo> = listOf(
        AlphabetLetterInfo("A", "A", "a", "a", "/aː/", "[Sa] - sait", true, "Aydın «a» səsidir; qoşa samitdən əvvəl qısa, tək samitdən əvvəl uzun oxunur.", listOf(
            PhoneticExample("Apfel", "alma", "🍎", "A", "/ˈap.fəl/"),
            PhoneticExample("Abend", "axşam", "🌆", "A", "/ˈaː.bənt/"),
            PhoneticExample("Auto", "maşın", "🚗", "Au", "/ˈaʊ.to/")
        )),
        AlphabetLetterInfo("B", "B", "b", "be", "/beː/", "[Sam] - samit", false, "Söz başında [b], söz sonunda və ya heca sonunda karlaşaraq [p] kimi oxunur.", listOf(
            PhoneticExample("Buch", "kitab", "📘", "B", "/buːx/"),
            PhoneticExample("Brot", "çörək", "🍞", "B", "/bʁoːt/"),
            PhoneticExample("Baum", "ağac", "🌳", "B", "/baʊm/")
        )),
        AlphabetLetterInfo("C", "C", "c", "tse", "/tseː/", "[Sam] - samit", false, "ch, sch, ck birləşmələrində çox yaygındır; əsasən [ts] və ya [k] oxunur.", listOf(
            PhoneticExample("Café", "kafe", "☕", "C", "/kaˈfeː/"),
            PhoneticExample("Computer", "kompüter", "💻", "C", "/kɔmˈpjuː.tɐ/"),
            PhoneticExample("Cent", "sent", "🪙", "C", "/tsɛnt/")
        )),
        AlphabetLetterInfo("D", "D", "d", "de", "/deː/", "[Sam] - samit", false, "Söz başında [d], söz sonunda isə karlaşaraq [t] kimi oxunur (Hund → [hʊnt]).", listOf(
            PhoneticExample("Danke", "təşəkkür", "🙏", "D", "/ˈdaŋ.kə/"),
            PhoneticExample("Dorf", "kənd", "🏡", "D", "/dɔʁf/"),
            PhoneticExample("Deutsch", "almanca", "🇩🇪", "D", "/dɔʏtʃ/")
        )),
        AlphabetLetterInfo("E", "E", "e", "e", "/eː/", "[Sa] - sait", true, "Vurğulu hecada [eː]/[ɛ], söz sonunda vurğusuz halda isə qısa [ə] oxunur.", listOf(
            PhoneticExample("Ei", "yumurta", "🥚", "Ei", "/aɪ/"),
            PhoneticExample("Essen", "yemək", "🍲", "E", "/ˈɛs.ən/"),
            PhoneticExample("Elefant", "fil", "🐘", "E", "/e.leˈfant/")
        )),
        AlphabetLetterInfo("F", "F", "f", "ef", "/ɛf/", "[Sam] - samit", false, "Üst dişləri alt dodağa toxunduraraq aydın [f] kimi tələffüz olunur.", listOf(
            PhoneticExample("Fisch", "balıq", "🐟", "F", "/fɪʃ/"),
            PhoneticExample("Fenster", "pəncərə", "🪟", "F", "/ˈfɛn.stɐ/"),
            PhoneticExample("Freund", "dost", "🤝", "F", "/fʁɔʏnt/")
        )),
        AlphabetLetterInfo("G", "G", "g", "ge", "/ɡeː/", "[Sam] - samit", false, "Əsasən [ɡ], söz sonunda [k], -ig sonluğunda isə [ɪç] kimi oxunur.", listOf(
            PhoneticExample("Garten", "bağ", "🌿", "G", "/ˈɡaʁ.tən/"),
            PhoneticExample("Geld", "pul", "💶", "G", "/ɡɛlt/"),
            PhoneticExample("Grün", "yaşıl", "🟢", "G", "/ɡʁyːn/")
        )),
        AlphabetLetterInfo("H", "H", "h", "ha", "/haː/", "[Sam] - samit", false, "Söz başında yumşaq [h], saitdən sonra isə oxunmur — sadəcə saiti uzadır.", listOf(
            PhoneticExample("Haus", "ev", "🏠", "H", "/haʊs/"),
            PhoneticExample("Hand", "əl", "✋", "H", "/hant/"),
            PhoneticExample("Herz", "ürək", "❤️", "H", "/hɛʁts/")
        )),
        AlphabetLetterInfo("I", "I", "i", "i", "/iː/", "[Sa] - sait", true, "ie birləşməsində uzun [iː], qoşa samitdən əvvəl qısa [ɪ] oxunur.", listOf(
            PhoneticExample("Insel", "ada", "🏝️", "I", "/ˈɪn.zəl/"),
            PhoneticExample("Igel", "kirpi", "🦔", "I", "/ˈiː.ɡəl/"),
            PhoneticExample("Idee", "ideya", "💡", "I", "/iˈdeː/")
        )),
        AlphabetLetterInfo("J", "J", "j", "yot", "/jɔt/", "[Sam] - samit", false, "Alman dilində j həmişə Azərbaycan dilindəki «y» [j] kimi oxunur.", listOf(
            PhoneticExample("Jahr", "il", "📅", "J", "/jaːʁ/"),
            PhoneticExample("Ja", "bəli", "✅", "J", "/jaː/"),
            PhoneticExample("Jacke", "pencək", "🧥", "J", "/ˈjak.ə/")
        )),
        AlphabetLetterInfo("K", "K", "k", "ka", "/kaː/", "[Sam] - samit", false, "Aydın, yüngül nəfəsli [k] səsidir.", listOf(
            PhoneticExample("Kaffee", "qəhvə", "☕", "K", "/ˈka.fe/"),
            PhoneticExample("Katze", "pişik", "🐱", "K", "/ˈka.tsə/"),
            PhoneticExample("Kind", "uşaq", "🧒", "K", "/kɪnt/")
        )),
        AlphabetLetterInfo("L", "L", "l", "el", "/ɛl/", "[Sam] - samit", false, "Hər yerdə yumşaq, incə [l] kimi oxunur.", listOf(
            PhoneticExample("Lampe", "lampa", "💡", "L", "/ˈlam.pə/"),
            PhoneticExample("Liebe", "sevgi", "❤️", "L", "/ˈliː.bə/"),
            PhoneticExample("Land", "ölkə", "🌍", "L", "/lant/")
        )),
        AlphabetLetterInfo("M", "M", "m", "em", "/ɛm/", "[Sam] - samit", false, "Aydın [m] səsi kimi oxunur.", listOf(
            PhoneticExample("Mond", "ay", "🌙", "M", "/moːnt/"),
            PhoneticExample("Milch", "süd", "🥛", "M", "/mɪlç/"),
            PhoneticExample("Musik", "musiqi", "🎵", "M", "/muˈziːk/")
        )),
        AlphabetLetterInfo("N", "N", "n", "en", "/ɛn/", "[Sam] - samit", false, "ng birləşməsində burundan [ŋ] səsi kimi tələffüz olunur.", listOf(
            PhoneticExample("Name", "ad", "🏷️", "N", "/ˈnaː.mə/"),
            PhoneticExample("Nacht", "gecə", "🌃", "N", "/naxt/"),
            PhoneticExample("Nase", "burun", "👃", "N", "/ˈnaː.zə/")
        )),
        AlphabetLetterInfo("O", "O", "o", "o", "/oː/", "[Sa] - sait", true, "Dodaqları yuvarlaqlaşdıraraq uzun [oː] və ya qısa [ɔ] kimi oxunur.", listOf(
            PhoneticExample("Obst", "meyvə", "🍇", "O", "/oːpst/"),
            PhoneticExample("Ohr", "qulaq", "👂", "O", "/oːʁ/"),
            PhoneticExample("Ozean", "okean", "🌊", "O", "/ˈoː.tse.aːn/")
        )),
        AlphabetLetterInfo("P", "P", "p", "pe", "/peː/", "[Sam] - samit", false, "pf birləşməsində hər iki səs ardıcıl [pf] deyilir.", listOf(
            PhoneticExample("Park", "park", "🌳", "P", "/paʁk/"),
            PhoneticExample("Papier", "kağız", "📄", "P", "/paˈpiːʁ/"),
            PhoneticExample("Pizza", "pitsa", "🍕", "P", "/ˈpɪ.tsa/")
        )),
        AlphabetLetterInfo("Q", "Q", "q", "ku", "/kuː/", "[Sam] - samit", false, "Həmişə u ilə (qu) işlənir və ingiliscədən fərqli olaraq [kv] oxunur!", listOf(
            PhoneticExample("Quelle", "mənbə", "💧", "Qu", "/ˈkvɛ.lə/"),
            PhoneticExample("Quadrat", "kvadrat", "🟦", "Qu", "/kvaˈdʁaːt/"),
            PhoneticExample("Qualität", "keyfiyyət", "⭐", "Qu", "/kvaliˈtɛːt/")
        )),
        AlphabetLetterInfo("R", "R", "r", "er", "/ɛʁ/", "[Sam] - samit", false, "Boğazın arxasında yumşaq [ʁ] səsi ilə, heca sonunda isə [ɐ] kimi oxunur.", listOf(
            PhoneticExample("Regen", "yağış", "🌧️", "R", "/ˈʁeː.ɡən/"),
            PhoneticExample("Rot", "qırmızı", "🔴", "R", "/ʁoːt/"),
            PhoneticExample("Reise", "səyahət", "🧳", "R", "/ˈʁaɪ.zə/")
        )),
        AlphabetLetterInfo("S", "S", "s", "es", "/ɛs/", "[Sam] - samit", false, "Sait qarşısında [z], sp/st başında [ʃp]/[ʃt], sch birləşməsində [ʃ] oxunur.", listOf(
            PhoneticExample("Sonne", "günəş", "☀️", "S", "/ˈzɔ.nə/"),
            PhoneticExample("Stern", "ulduz", "⭐", "St", "/ʃtɛʁn/"),
            PhoneticExample("Schule", "məktəb", "🏫", "Sch", "/ˈʃuː.lə/")
        )),
        AlphabetLetterInfo("T", "T", "t", "te", "/teː/", "[Sam] - samit", false, "tz birləşməsində [ts], -tion sonluğunda isə [tsi̯oːn] oxunur.", listOf(
            PhoneticExample("Tee", "çay", "🍵", "T", "/teː/"),
            PhoneticExample("Tisch", "masa", "🪑", "T", "/tɪʃ/"),
            PhoneticExample("Tür", "qapı", "🚪", "T", "/tyːʁ/")
        )),
        AlphabetLetterInfo("U", "U", "u", "u", "/uː/", "[Sa] - sait", true, "Dodaqları yuvarlaqlaşdıraraq aydın uzun [uː] və ya qısa [ʊ] verilir.", listOf(
            PhoneticExample("Uhr", "saat", "⌚", "U", "/uːʁ/"),
            PhoneticExample("Urlaub", "məzuniyyət", "🏖️", "U", "/ˈuːʁ.laʊp/"),
            PhoneticExample("U-Bahn", "metro", "🚇", "U", "/ˈuː.baːn/")
        )),
        AlphabetLetterInfo("V", "V", "v", "fau", "/faʊ/", "[Sam] - samit", false, "Alman sözlərində çox vaxt [f] (Vater), alınma sözlərdə [v] (Vase) oxunur.", listOf(
            PhoneticExample("Vater", "ata", "👨", "V", "/ˈfaː.tɐ/"),
            PhoneticExample("Vogel", "quş", "🐦", "V", "/ˈfoː.ɡəl/"),
            PhoneticExample("Vase", "güldan", "🏺", "V", "/ˈvaː.zə/")
        )),
        AlphabetLetterInfo("W", "W", "w", "ve", "/veː/", "[Sam] - samit", false, "Alman dilində w həmişə Azərbaycan dilindəki «v» [v] kimi oxunur!", listOf(
            PhoneticExample("Wasser", "su", "💧", "W", "/ˈva.sɐ/"),
            PhoneticExample("Welt", "dünya", "🌍", "W", "/vɛlt/"),
            PhoneticExample("Wetter", "hava", "🌤️", "W", "/ˈvɛ.tɐ/")
        )),
        AlphabetLetterInfo("X", "X", "x", "iks", "/ɪks/", "[Sam] - samit", false, "Həmişə [ks] birləşməsi kimi tələffüz olunur.", listOf(
            PhoneticExample("Taxi", "taksi", "🚕", "x", "/ˈta.ksi/"),
            PhoneticExample("Text", "mətn", "📄", "x", "/tɛkst/"),
            PhoneticExample("Xylofon", "ksilofon", "🎼", "X", "/ksy.loˈfoːn/")
        )),
        AlphabetLetterInfo("Y", "Y", "y", "üpsilon", "/ˈʏp.si.lɔn/", "[Sa] - sait", true, "Alınma sözlərdə [yː]/[ʏ] (ü) və ya [iː] kimi səslənir.", listOf(
            PhoneticExample("Yoga", "yoqa", "🧘", "Y", "/ˈjoː.ɡa/"),
            PhoneticExample("System", "sistem", "⚙️", "y", "/zʏsˈteːm/"),
            PhoneticExample("Handy", "mobil telefon", "📱", "y", "/ˈhɛn.di/")
        )),
        AlphabetLetterInfo("Z", "Z", "z", "tset", "/tsɛt/", "[Sam] - samit", false, "Alman dilində z həmişə kəskin «ts» [ts] kimi oxunur!", listOf(
            PhoneticExample("Zeit", "vaxt", "⏰", "Z", "/tsaɪt/"),
            PhoneticExample("Zug", "qatar", "🚆", "Z", "/tsuːk/"),
            PhoneticExample("Zehn", "on", "🔟", "Z", "/tseːn/")
        )),
        AlphabetLetterInfo("Ä", "Ä", "ä", "a-umlaut", "/ɛː/", "[Sa] - umlaut sait", true, "Azərbaycan dilindəki «ə/e» səsinə yaxındır; äu isə [ɔʏ] (oy) oxunur.", listOf(
            PhoneticExample("Äpfel", "almalar", "🍎", "Ä", "/ˈɛp.fəl/"),
            PhoneticExample("Bär", "ayı", "🐻", "ä", "/bɛːʁ/"),
            PhoneticExample("Mädchen", "qız", "👧", "ä", "/ˈmɛːt.çən/")
        )),
        AlphabetLetterInfo("Ö", "Ö", "ö", "o-umlaut", "/øː/", "[Sa] - umlaut sait", true, "Azərbaycan dilindəki «ö» səsinə tam uyğundur!", listOf(
            PhoneticExample("Öl", "yağ", "🫒", "Ö", "/øːl/"),
            PhoneticExample("schön", "gözəl", "✨", "ö", "/ʃøːn/"),
            PhoneticExample("Löwe", "şir", "🦁", "ö", "/ˈløː.və/")
        )),
        AlphabetLetterInfo("Ü", "Ü", "ü", "u-umlaut", "/yː/", "[Sa] - umlaut sait", true, "Azərbaycan dilindəki «ü» səsinə tam uyğundur!", listOf(
            PhoneticExample("Übung", "tapşırıq", "📝", "Ü", "/ˈyː.bʊŋ/"),
            PhoneticExample("Tür", "qapı", "🚪", "ü", "/tyːʁ/"),
            PhoneticExample("Küche", "mətbəx", "🍳", "ü", "/ˈkʏ.çə/")
        )),
        AlphabetLetterInfo("ß", "ß", "ß", "esszett (scharfes s)", "/ɛsˈtsɛt/", "[Sam] - xüsusi samit", false, "Uzun sait və ya diftonqdan sonra gələn kəskin, uzun [s] səsidir.", listOf(
            PhoneticExample("Straße", "küçə", "🛣️", "ß", "/ˈʃtʁaː.sə/"),
            PhoneticExample("groß", "böyük", "🐘", "ß", "/ɡʁoːs/"),
            PhoneticExample("Fußball", "futbol", "⚽", "ß", "/ˈfuːs.bal/")
        ))
    )

    private val germanRuleGroups: List<PhoneticRuleGroup> = buildGroups(
        listOf(
            PhoneticRuleItem("de_a_long", "A", "aː", "Uzun A", "Tək samitdən və ya h-dan əvvəl gələn a uzun [aː] kimi oxunur.", listOf(
                PhoneticExample("Tag", "gün", "☀️", "a", "/taːk/"),
                PhoneticExample("Bahn", "dəmir yolu", "🚆", "ah", "/baːn/"),
                PhoneticExample("Name", "ad", "🏷️", "a", "/ˈnaː.mə/")
            )),
            PhoneticRuleItem("de_a_short", "A", "a", "Qısa A", "Qoşa və ya iki samitdən əvvəl gələn a qısa [a] oxunur.", listOf(
                PhoneticExample("Apfel", "alma", "🍎", "A", "/ˈap.fəl/"),
                PhoneticExample("Ball", "top", "⚽", "a", "/bal/"),
                PhoneticExample("Wasser", "su", "💧", "a", "/ˈva.sɐ/")
            )),
            PhoneticRuleItem("de_a_au", "A", "aʊ", "au diftonqu", "au birləşməsi həmişə aydın [aʊ] kimi səslənir.", listOf(
                PhoneticExample("Haus", "ev", "🏠", "au", "/haʊs/"),
                PhoneticExample("Auto", "maşın", "🚗", "Au", "/ˈaʊ.to/"),
                PhoneticExample("Baum", "ağac", "🌳", "au", "/baʊm/")
            )),
            PhoneticRuleItem("de_ae_std", "Ä", "ɛː/ɛ", "Ä umlautu (uzun və qısa)", "Tək samitdən əvvəl uzun açıq [ɛː] (Bär, Käse), qoşa/bir neçə samitdən əvvəl isə qısa [ɛ] (Äpfel) kimi oxunur.", listOf(
                PhoneticExample("Bär", "ayı", "🐻", "ä", "/bɛːʁ/"),
                PhoneticExample("Käse", "pendir", "🧀", "ä", "/ˈkɛː.zə/"),
                PhoneticExample("Äpfel", "almalar", "🍎", "Ä", "/ˈɛp.fəl/")
            )),
            PhoneticRuleItem("de_ae_au", "Ä", "ɔʏ", "äu diftonqu", "äu birləşməsi eu kimi [ɔʏ] («oy») oxunur.", listOf(
                PhoneticExample("Bäume", "ağaclar", "🌳", "äu", "/ˈbɔʏ.mə/"),
                PhoneticExample("Häuser", "evlər", "🏘️", "äu", "/ˈhɔʏ.zɐ/"),
                PhoneticExample("Läufer", "qaçışçı", "🏃", "äu", "/ˈlɔʏ.fɐ/")
            )),
            PhoneticRuleItem("de_b_devoice", "B", "p", "Söz sonunda B → [p]", "Alman dilində b heca və ya söz sonunda karlaşaraq [p] kimi oxunur.", listOf(
                PhoneticExample("ab", "-dan / aşağı", "⬇️", "b", "/ap/"),
                PhoneticExample("Urlaub", "məzuniyyət", "🏖️", "b", "/ˈuːʁ.laʊp/"),
                PhoneticExample("lieb", "sevimli", "💛", "b", "/liːp/")
            )),
            PhoneticRuleItem("de_c_ich", "C", "ç", "Yumşaq ch (ich-Laut)", "e, i, ä, ö, ü, ei, eu, l, n, r sonrası ch yumşaq [ç] («x'») kimi oxunur.", listOf(
                PhoneticExample("ich", "mən", "👤", "ch", "/ɪç/"),
                PhoneticExample("Milch", "süd", "🥛", "ch", "/mɪlç/"),
                PhoneticExample("nicht", "deyil", "🚫", "ch", "/nɪçt/")
            )),
            PhoneticRuleItem("de_c_ach", "C", "x", "Sərt ch (ach-Laut)", "a, o, u, au saitlərindən sonra ch dərin [x] kimi oxunur (kiçiltmə -chen şəkilçisi istisna olaraq həmişə yumşaq [ç] qalır, məs. Häuschen).", listOf(
                PhoneticExample("Buch", "kitab", "📘", "ch", "/buːx/"),
                PhoneticExample("Nacht", "gecə", "🌃", "ch", "/naxt/"),
                PhoneticExample("machen", "etmək", "🛠️", "ch", "/ˈma.xən/")
            )),
            PhoneticRuleItem("de_c_sch", "C", "ʃ", "sch birləşməsi", "sch üçlüsü həmişə Azərbaycan dilindəki «ş» [ʃ] kimi oxunur.", listOf(
                PhoneticExample("Schule", "məktəb", "🏫", "Sch", "/ˈʃuː.lə/"),
                PhoneticExample("Fisch", "balıq", "🐟", "sch", "/fɪʃ/"),
                PhoneticExample("Tisch", "masa", "🪑", "sch", "/tɪʃ/")
            )),
            PhoneticRuleItem("de_d_devoice", "D", "t", "Söz sonunda D → [t]", "d hərfi söz və ya heca sonunda karlaşaraq [t] kimi oxunur.", listOf(
                PhoneticExample("Hund", "it", "🐶", "d", "/hʊnt/"),
                PhoneticExample("Hand", "əl", "✋", "d", "/hant/"),
                PhoneticExample("Abend", "axşam", "🌆", "d", "/ˈaː.bənt/")
            )),
            PhoneticRuleItem("de_e_ei", "E", "aɪ", "ei / ai diftonqu", "«ei» (və «ai») birləşməsi həmişə [aɪ] («ay») kimi oxunur.", listOf(
                PhoneticExample("eins", "bir", "1️⃣", "ei", "/aɪns/"),
                PhoneticExample("mein", "mənim", "👤", "ei", "/maɪn/"),
                PhoneticExample("Zeit", "vaxt", "⏰", "ei", "/tsaɪt/")
            )),
            PhoneticRuleItem("de_e_eu", "E", "ɔʏ", "eu diftonqu", "«eu» birləşməsi həmişə [ɔʏ] («oy») kimi tələffüz olunur.", listOf(
                PhoneticExample("Deutsch", "almanca", "🇩🇪", "eu", "/dɔʏtʃ/"),
                PhoneticExample("Freund", "dost", "🤝", "eu", "/fʁɔʏnt/"),
                PhoneticExample("heute", "bu gün", "📅", "eu", "/ˈhɔʏ.tə/")
            )),
            PhoneticRuleItem("de_e_long_short", "E", "eː/ɛ", "Uzun və qısa E", "Tək samitdən, h-dan əvvəl və ya ee kimi uzun [eː] (Tee, gehen), qoşa samitdən əvvəl qısa [ɛ] (Bett, essen) oxunur.", listOf(
                PhoneticExample("Tee", "çay", "🍵", "ee", "/teː/"),
                PhoneticExample("Bett", "çarpayı", "🛏️", "e", "/bɛt/"),
                PhoneticExample("gehen", "getmək", "🚶", "eh", "/ˈɡeː.ən/")
            )),
            PhoneticRuleItem("de_e_schwa", "E", "ə", "Vurğusuz son E", "Söz sonundakı vurğusuz «e» ingiliscədən fərqli olaraq oxunur — qısa [ə] səsi verir.", listOf(
                PhoneticExample("Katze", "pişik", "🐱", "e", "/ˈka.tsə/"),
                PhoneticExample("Blume", "gül", "🌸", "e", "/ˈbluː.mə/"),
                PhoneticExample("Lampe", "lampa", "💡", "e", "/ˈlam.pə/")
            )),
            PhoneticRuleItem("de_g_ig", "G", "ɪç", "-ig sonluğu", "Standart almancada (Duden) söz sonundakı -ig [ɪç] kimi tələffüz olunur; sait əlavə olunanda [ɡ] (Könige), -lich qarşısında isə [k] (königlich) olur. Cənub bölgələrdə [ɪk] də işlənir.", listOf(
                PhoneticExample("richtig", "düzgün", "✅", "ig", "/ˈʁɪç.tɪç/"),
                PhoneticExample("wichtig", "vacib", "❗", "ig", "/ˈvɪç.tɪç/"),
                PhoneticExample("König", "kral", "👑", "ig", "/ˈkøː.nɪç/")
            )),
            PhoneticRuleItem("de_g_end", "G", "k", "Söz sonunda G → [k]", "Heca və söz sonunda «g» karlaşaraq [k] kimi oxunur (-ig sonluğu istisna olmaqla).", listOf(
                PhoneticExample("Tag", "gün", "☀️", "g", "/taːk/"),
                PhoneticExample("Zug", "qatar", "🚆", "g", "/tsuːk/"),
                PhoneticExample("Flug", "uçuş", "✈️", "g", "/fluːk/")
            )),
            PhoneticRuleItem("de_h_lengthen", "H", "∅", "Uzadıcı H (Dehnungs-h)", "Saitdən sonra gələn h tələffüz olunmur, yalnız əvvəlki saiti uzadır.", listOf(
                PhoneticExample("Jahr", "il", "📅", "h", "/jaːʁ/"),
                PhoneticExample("Uhr", "saat", "⌚", "h", "/uːʁ/"),
                PhoneticExample("gehen", "getmək", "🚶", "h", "/ˈɡeː.ən/")
            )),
            PhoneticRuleItem("de_i_ie", "I", "iː", "ie birləşməsi", "ie qoşa saiti uzun [iː] kimi oxunur (e səssiz qalır)!", listOf(
                PhoneticExample("Liebe", "sevgi", "❤️", "ie", "/ˈliː.bə/"),
                PhoneticExample("spielen", "oynamaq", "🎮", "ie", "/ˈʃpiː.lən/"),
                PhoneticExample("vier", "dörd", "4️⃣", "ie", "/fiːʁ/")
            )),
            PhoneticRuleItem("de_j_std", "J", "j", "J → [j] («y»)", "Alman dilində j hərfi həmişə yumşaq «y» kimi oxunur.", listOf(
                PhoneticExample("Ja", "bəli", "✅", "J", "/jaː/"),
                PhoneticExample("Jahr", "il", "📅", "J", "/jaːʁ/"),
                PhoneticExample("jung", "gənc", "🧑", "j", "/jʊŋ/")
            )),
            PhoneticRuleItem("de_o_uml", "Ö", "øː", "Uzun Ö umlautu", "Tək samitdən əvvəl «ö» dodaqları yuvarlaqlaşdıraraq uzun [øː] (Azərbaycan «ö» səsi kimi) oxunur.", listOf(
                PhoneticExample("schön", "gözəl", "✨", "ö", "/ʃøːn/"),
                PhoneticExample("Löwe", "şir", "🦁", "ö", "/ˈløː.və/"),
                PhoneticExample("Öl", "yağ", "🫒", "Ö", "/øːl/")
            )),
            PhoneticRuleItem("de_o_uml_short", "Ö", "œ", "Qısa Ö umlautu", "Qoşa və ya bir neçə samitdən əvvəl «ö» qısa və açıq [œ] kimi oxunur.", listOf(
                PhoneticExample("öffnen", "açmaq", "🔓", "ö", "/ˈœf.nən/"),
                PhoneticExample("zwölf", "on iki", "🕛", "ö", "/tsvœlf/")
            )),
            PhoneticRuleItem("de_p_pf", "P", "pf", "pf birləşməsi", "p və f birlikdə sürətli [pf] səsi kimi tələffüz olunur.", listOf(
                PhoneticExample("Pferd", "at", "🐴", "Pf", "/pfeːɐ̯t/"),
                PhoneticExample("Apfel", "alma", "🍎", "pf", "/ˈap.fəl/"),
                PhoneticExample("Kopf", "baş", "🗣️", "pf", "/kɔpf/")
            )),
            PhoneticRuleItem("de_q_qu", "Q", "kv", "qu → [kv]", "Alman dilində qu birləşməsi həmişə [kv] kimi oxunur.", listOf(
                PhoneticExample("Quelle", "mənbə", "💧", "Qu", "/ˈkvɛ.lə/"),
                PhoneticExample("Quadrat", "kvadrat", "🟦", "Qu", "/kvaˈdʁaːt/")
            )),
            PhoneticRuleItem("de_r_end", "R", "ɐ", "Söz sonu -er → [ɐ]", "Vurğusuz -er sonluğu qısa [ɐ] («a»ya yaxın) kimi oxunur.", listOf(
                PhoneticExample("Mutter", "ana", "👩", "er", "/ˈmʊ.tɐ/"),
                PhoneticExample("Vater", "ata", "👨", "er", "/ˈfaː.tɐ/"),
                PhoneticExample("Wasser", "su", "💧", "er", "/ˈva.sɐ/")
            )),
            PhoneticRuleItem("de_s_z", "S", "z", "Sait qarşısında S → [z]", "Söz və ya heca başında saitdən əvvəl «s» cingiltili [z] (Azərbaycan «z») kimi oxunur.", listOf(
                PhoneticExample("Sonne", "günəş", "☀️", "S", "/ˈzɔ.nə/"),
                PhoneticExample("sehr", "çox", "🌟", "s", "/zeːʁ/"),
                PhoneticExample("Reise", "səyahət", "🧳", "s", "/ˈʁaɪ.zə/")
            )),
            PhoneticRuleItem("de_s_st_sp", "S", "ʃt/ʃp", "Söz/kök başında st / sp", "Söz və ya kök hecanın başında «st» [ʃt] («şt»), «sp» isə [ʃp] («şp») kimi oxunur; söz ortasında isə [st]/[sp] qalır (məs., Fenster).", listOf(
                PhoneticExample("Stadt", "şəhər", "🏙️", "St", "/ʃtat/"),
                PhoneticExample("Straße", "küçə", "🛣️", "St", "/ˈʃtʁaː.sə/"),
                PhoneticExample("Sport", "idman", "🏅", "Sp", "/ʃpɔʁt/")
            )),
            PhoneticRuleItem("de_u_uml", "Ü", "yː", "Uzun Ü umlautu", "Tək samitdən əvvəl «ü» Azərbaycan dilindəki «ü» kimi uzun [yː] oxunur.", listOf(
                PhoneticExample("Tür", "qapı", "🚪", "ü", "/tyːʁ/"),
                PhoneticExample("Grün", "yaşıl", "🟢", "ü", "/ɡʁyːn/"),
                PhoneticExample("Bücher", "kitablar", "📚", "ü", "/ˈbyː.çɐ/")
            )),
            PhoneticRuleItem("de_u_uml_short", "Ü", "ʏ", "Qısa Ü umlautu", "Qoşa və ya bir neçə samitdən əvvəl «ü» qısa [ʏ] kimi səslənir.", listOf(
                PhoneticExample("Glück", "xoşbəxtlik", "🍀", "ü", "/ɡlʏk/"),
                PhoneticExample("Küche", "mətbəx", "🍳", "ü", "/ˈkʏ.çə/")
            )),
            PhoneticRuleItem("de_v_f", "V", "f", "Alman sözlərində V → [f]", "Əsl alman sözlərində «v» [f] kimi oxunur (Vase, Villa kimi alınma sözlərdə isə [v]).", listOf(
                PhoneticExample("Vater", "ata", "👨", "V", "/ˈfaː.tɐ/"),
                PhoneticExample("Vogel", "quş", "🐦", "V", "/ˈfoː.ɡəl/"),
                PhoneticExample("viel", "çox", "✨", "v", "/fiːl/")
            )),
            PhoneticRuleItem("de_w_v", "W", "v", "W həmişə [v]", "w hərfi bütün alman sözlərində cingiltili [v] oxunur.", listOf(
                PhoneticExample("Wasser", "su", "💧", "W", "/ˈva.sɐ/"),
                PhoneticExample("Wohnung", "mənzil", "🏢", "W", "/ˈvoː.nʊŋ/"),
                PhoneticExample("wollen", "istəmək", "🙌", "w", "/ˈvɔ.lən/")
            )),
            PhoneticRuleItem("de_z_ts", "Z", "ts", "Z / tz → [ts]", "z və tz hər zaman kəskin [ts] («ts») kimi oxunur.", listOf(
                PhoneticExample("Zug", "qatar", "🚆", "Z", "/tsuːk/"),
                PhoneticExample("Katze", "pişik", "🐱", "tz", "/ˈka.tsə/"),
                PhoneticExample("zwei", "iki", "2️⃣", "z", "/tsvaɪ/")
            )),
            PhoneticRuleItem("de_ss_sharp", "ß", "s", "Uzun sait sonrası ß", "Uzun sait və ya diftonqdan sonra ß kəskin [s] səsi verir.", listOf(
                PhoneticExample("Straße", "küçə", "🛣️", "ß", "/ˈʃtʁaː.sə/"),
                PhoneticExample("groß", "böyük", "🐘", "ß", "/ɡʁoːs/"),
                PhoneticExample("heißen", "adlanmaq", "🏷️", "ß", "/ˈhaɪ.sən/")
            )),
            // Missing DE letter rule groups (F, K, L, M, N, O, T, U, X, Y) + digraph polish
            PhoneticRuleItem("de_f_std", "F", "f", "F / ff → [f]", "f və qoşa ff hər zaman aydın [f] səsi verir; ff əvvəlki saiti qısaldır.", listOf(
                PhoneticExample("Fisch", "balıq", "🐟", "F", "/fɪʃ/"),
                PhoneticExample("Kaffee", "qəhvə", "☕", "ff", "/ˈka.fe/"),
                PhoneticExample("offen", "açıq", "🔓", "ff", "/ˈɔ.fən/")
            )),
            PhoneticRuleItem("de_k_std", "K", "k", "K / ck → [k]", "«k» aydın [k], qoşa «ck» isə əvvəlki saiti qısaldan tək [k] səsidir.", listOf(
                PhoneticExample("Katze", "pişik", "🐱", "K", "/ˈka.tsə/"),
                PhoneticExample("Zucker", "şəkər", "🍬", "ck", "/ˈtsʊ.kɐ/"),
                PhoneticExample("backen", "bişirmək", "🥐", "ck", "/ˈba.kən/")
            )),
            PhoneticRuleItem("de_l_std", "L", "l", "İncə L səsi", "Alman dilində l hər zaman incə və yumşaq [l] kimi oxunur.", listOf(
                PhoneticExample("Lampe", "lampa", "💡", "L", "/ˈlam.pə/"),
                PhoneticExample("Liebe", "sevgi", "❤️", "L", "/ˈliː.bə/"),
                PhoneticExample("Ball", "top", "⚽", "ll", "/bal/")
            )),
            PhoneticRuleItem("de_m_std", "M", "m", "M / mm → [m]", "m aydın [m] səsidir; qoşa mm əvvəlki saiti qısaldır.", listOf(
                PhoneticExample("Mond", "ay", "🌙", "M", "/moːnt/"),
                PhoneticExample("Sommer", "yay", "☀️", "mm", "/ˈzɔ.mɐ/"),
                PhoneticExample("Zimmer", "otaq", "🛏️", "mm", "/ˈtsɪ.mɐ/")
            )),
            PhoneticRuleItem("de_n_std", "N", "n", "Adi N səsi", "n hərfi bütün mövqelərdə aydın [n] kimi tələffüz olunur.", listOf(
                PhoneticExample("Name", "ad", "🏷️", "N", "/ˈnaː.mə/"),
                PhoneticExample("Sonne", "günəş", "☀️", "nn", "/ˈzɔ.nə/"),
                PhoneticExample("Nase", "burun", "👃", "N", "/ˈnaː.zə/")
            )),
            PhoneticRuleItem("de_n_ng", "N", "ŋ", "ng burun səsi", "ng birləşməsində g ayrı oxunmur, burundan tək [ŋ] səsi verilir.", listOf(
                PhoneticExample("singen", "oxumaq", "🎤", "ng", "/ˈzɪ.ŋən/"),
                PhoneticExample("Finger", "barmaq", "☝️", "ng", "/ˈfɪ.ŋɐ/"),
                PhoneticExample("Zeitung", "qəzet", "📰", "ng", "/ˈtsaɪ.tʊŋ/")
            )),
            PhoneticRuleItem("de_o_long", "O", "oː", "Uzun O", "Tək samitdən və ya h-dan əvvəl gələn o uzun [oː] oxunur.", listOf(
                PhoneticExample("Ohr", "qulaq", "👂", "Oh", "/oːʁ/"),
                PhoneticExample("Brot", "çörək", "🍞", "o", "/bʁoːt/"),
                PhoneticExample("Wohnung", "mənzil", "🏢", "oh", "/ˈvoː.nʊŋ/")
            )),
            PhoneticRuleItem("de_o_short", "O", "ɔ", "Qısa O", "Qoşa və ya bir neçə samitdən əvvəl o qısa [ɔ] kimi səslənir.", listOf(
                PhoneticExample("Sonne", "günəş", "☀️", "o", "/ˈzɔ.nə/"),
                PhoneticExample("Morgen", "səhər", "🌅", "o", "/ˈmɔʁ.ɡən/"),
                PhoneticExample("Kopf", "baş", "🗣️", "o", "/kɔpf/")
            )),
            PhoneticRuleItem("de_t_std", "T", "t", "T / dt → [t]", "t və söz sonundakı dt aydın [t] kimi oxunur.", listOf(
                PhoneticExample("Tisch", "masa", "🪑", "T", "/tɪʃ/"),
                PhoneticExample("Stadt", "şəhər", "🏙️", "dt", "/ʃtat/"),
                PhoneticExample("Tag", "gün", "☀️", "T", "/taːk/")
            )),
            PhoneticRuleItem("de_t_tion", "T", "tsi̯oːn", "-tion sonluğu", "Alınma sözlərdə -tion həmişə vurğulu [ˈtsi̯oːn] kimi oxunur.", listOf(
                PhoneticExample("Station", "stansiya", "🚉", "tion", "/ʃtaˈtsi̯oːn/"),
                PhoneticExample("Information", "məlumat", "ℹ️", "tion", "/ɪnfɔʁmaˈtsi̯oːn/")
            )),
            PhoneticRuleItem("de_u_long", "U", "uː", "Uzun U", "Tək samitdən və ya h-dan əvvəl gələn u uzun [uː] kimi oxunur.", listOf(
                PhoneticExample("Uhr", "saat", "⌚", "Uh", "/uːʁ/"),
                PhoneticExample("Buch", "kitab", "📘", "u", "/buːx/"),
                PhoneticExample("Schule", "məktəb", "🏫", "u", "/ˈʃuː.lə/")
            )),
            PhoneticRuleItem("de_u_short", "U", "ʊ", "Qısa U", "Qoşa samitdən əvvəl u qısa [ʊ] kimi tələffüz olunur.", listOf(
                PhoneticExample("Mutter", "ana", "👩", "u", "/ˈmʊ.tɐ/"),
                PhoneticExample("Hund", "it", "🐶", "u", "/hʊnt/"),
                PhoneticExample("Butter", "kərə yağı", "🧈", "u", "/ˈbʊ.tɐ/")
            )),
            PhoneticRuleItem("de_x_ks", "X", "ks", "X → [ks]", "x hərfi bütün alman sözlərində [ks] səsi verir.", listOf(
                PhoneticExample("Taxi", "taksi", "🚕", "x", "/ˈta.ksi/"),
                PhoneticExample("Text", "mətn", "📄", "x", "/tɛkst/"),
                PhoneticExample("Xylofon", "ksilofon", "🎼", "X", "/ksy.loˈfoːn/")
            )),
            PhoneticRuleItem("de_y_std", "Y", "y/i/j", "Y → [y], [i] və ya [j]", "Yunan mənşəli sözlərdə [yː]/[ʏ] («ü», System), ingilis alınmalarında [i] (Handy), söz başında saitdən əvvəl isə [j] («y», Yoga) kimi oxunur.", listOf(
                PhoneticExample("System", "sistem", "⚙️", "y", "/zʏsˈteːm/"),
                PhoneticExample("Handy", "mobil telefon", "📱", "y", "/ˈhɛn.di/"),
                PhoneticExample("Yoga", "yoqa", "🧘", "Y", "/ˈjoː.ɡa/")
            )),
            PhoneticRuleItem("de_s_ss", "S", "s", "Qoşa ss (qısa sait sonrası)", "Qısa saitdən sonra gələn ss kəskin [s] səsi verir.", listOf(
                PhoneticExample("Wasser", "su", "💧", "ss", "/ˈva.sɐ/"),
                PhoneticExample("essen", "yemək", "🍲", "ss", "/ˈɛ.sən/"),
                PhoneticExample("Fluss", "çay", "🏞️", "ss", "/flʊs/")
            )),
            PhoneticRuleItem("de_c_ck", "C", "k", "ck birləşməsi", "ck qısa saitdən sonra tək [k] kimi oxunur.", listOf(
                PhoneticExample("Jacke", "pencək", "🧥", "ck", "/ˈja.kə/"),
                PhoneticExample("Brücke", "körpü", "🌉", "ck", "/ˈbʁʏ.kə/")
            )),
            PhoneticRuleItem("de_b_std", "B", "b", "Söz başında B → [b]", "Saitdən əvvəl b hərfi aydın cingiltili [b] kimi oxunur.", listOf(
                PhoneticExample("Buch", "kitab", "📘", "B", "/buːx/"),
                PhoneticExample("Baum", "ağac", "🌳", "B", "/baʊm/")
            )),
            PhoneticRuleItem("de_d_std", "D", "d", "Söz başında D → [d]", "Saitdən əvvəl d hərfi aydın [d] kimi oxunur.", listOf(
                PhoneticExample("Danke", "təşəkkür", "🙏", "D", "/ˈdaŋ.kə/"),
                PhoneticExample("Dorf", "kənd", "🏡", "D", "/dɔʁf/")
            ))
        ),
        order = ('A'..'Z').map { it.toString() } + listOf("Ä", "Ö", "Ü", "ß")
    )

    // ───────────────────────────────────────────────────────────────
    //  RUSSIAN (33 letters А–Я incl. Ё Й Ъ Ь + authentic rules)
    // ───────────────────────────────────────────────────────────────

    private val russianLetters: List<AlphabetLetterInfo> = listOf(
        AlphabetLetterInfo("А", "А", "а", "а", "/a/", "[Sa] - sait", true, "Vurğulu hecada aydın [a], vurğusuz hecalarda isə qısa [ɐ] / [ə] kimi oxunur.", listOf(
            PhoneticExample("арбуз", "qarpız", "🍉", "а", "/ɐrˈbus/"),
            PhoneticExample("автобус", "avtobus", "🚌", "а", "/ɐfˈtobʊs/"),
            PhoneticExample("адрес", "ünvan", "📍", "а", "/ˈadrʲɪs/")
        )),
        AlphabetLetterInfo("Б", "Б", "б", "бэ", "/bɛ/", "[Sam] - samit", false, "Söz başında [b], söz sonunda karlaşaraq [p] kimi oxunur (хлеб → [xlʲep]).", listOf(
            PhoneticExample("брат", "qardaş", "👦", "б", "/brat/"),
            PhoneticExample("банк", "bank", "🏦", "б", "/bank/"),
            PhoneticExample("банан", "banan", "🍌", "б", "/bɐˈnan/")
        )),
        AlphabetLetterInfo("В", "В", "в", "вэ", "/vɛ/", "[Sam] - samit", false, "Söz sonunda karlaşaraq [f] kimi səslənir (остров → [ˈostrəf]).", listOf(
            PhoneticExample("вода", "su", "💧", "в", "/vɐˈda/"),
            PhoneticExample("время", "vaxt", "⏰", "в", "/ˈvrʲemʲə/"),
            PhoneticExample("врач", "həkim", "🧑‍⚕️", "в", "/vratɕ/")
        )),
        AlphabetLetterInfo("Г", "Г", "г", "гэ", "/ɡɛ/", "[Sam] - samit", false, "Söz sonunda [k], -ого/-его sonluqlarında isə [v] kimi oxunur!", listOf(
            PhoneticExample("город", "şəhər", "🏙️", "г", "/ˈɡorət/"),
            PhoneticExample("глаз", "göz", "👁️", "г", "/ɡlas/"),
            PhoneticExample("год", "il", "📅", "г", "/ɡot/")
        )),
        AlphabetLetterInfo("Д", "Д", "д", "дэ", "/dɛ/", "[Sam] - samit", false, "Söz sonunda karlaşaraq [t] kimi oxunur (город → [ˈɡorət]).", listOf(
            PhoneticExample("дом", "ev", "🏠", "д", "/dom/"),
            PhoneticExample("день", "gün", "☀️", "д", "/dʲenʲ/"),
            PhoneticExample("друг", "dost", "🤝", "д", "/druk/")
        )),
        AlphabetLetterInfo("Е", "Е", "е", "йе", "/je/", "[Sa] - sait", true, "Söz başında və saitdən sonra vurğulu [je] (vurğusuz [jɪ]), samitdən sonra isə samiti yumşaldıb [e]/[ɪ] verir.", listOf(
            PhoneticExample("еда", "yemək", "🍲", "е", "/jɪˈda/"),
            PhoneticExample("лес", "meşə", "🌲", "е", "/lʲes/"),
            PhoneticExample("день", "gün", "☀️", "е", "/dʲenʲ/")
        )),
        AlphabetLetterInfo("Ё", "Ё", "ё", "йо", "/jo/", "[Sa] - sait", true, "Həmişə vurğuludur! Söz başında [jo], samitdən sonra yumşaldıb [o] verir.", listOf(
            PhoneticExample("ёлка", "yolka", "🎄", "ё", "/ˈjolkə/"),
            PhoneticExample("мёд", "bal", "🍯", "ё", "/mʲot/"),
            PhoneticExample("лёд", "buz", "🧊", "ё", "/lʲot/")
        )),
        AlphabetLetterInfo("Ж", "Ж", "ж", "жэ", "/ʐɛ/", "[Sam] - samit", false, "Həmişə qalındır! жи birləşməsi «жы» kimi oxunur.", listOf(
            PhoneticExample("жизнь", "həyat", "🌱", "ж", "/ʐɨzʲnʲ/"),
            PhoneticExample("жук", "böcək", "🐞", "ж", "/ʐuk/"),
            PhoneticExample("жена", "həyat yoldaşı", "👩", "ж", "/ʐɨˈna/")
        )),
        AlphabetLetterInfo("З", "З", "з", "зэ", "/zɛ/", "[Sam] - samit", false, "Söz sonunda karlaşaraq [s] kimi oxunur (глаз → [ɡlas]).", listOf(
            PhoneticExample("зима", "qış", "❄️", "з", "/zʲɪˈma/"),
            PhoneticExample("звезда", "ulduz", "⭐", "з", "/zvʲɪzˈda/"),
            PhoneticExample("зелёный", "yaşıl", "🟢", "з", "/zʲɪˈlʲonɨj/")
        )),
        AlphabetLetterInfo("И", "И", "и", "и", "/i/", "[Sa] - sait", true, "Əvvəlki samiti yumşaldır (ж, ш, ц istisna olmaqla).", listOf(
            PhoneticExample("игра", "oyun", "🎮", "и", "/ɪˈɡra/"),
            PhoneticExample("имя", "ad", "🏷️", "и", "/ˈimʲə/"),
            PhoneticExample("история", "tarix", "📜", "и", "/ɪˈstorʲɪjə/")
        )),
        AlphabetLetterInfo("Й", "Й", "й", "и краткое", "«y»", "[Sam] - qısa samit", false, "Azərbaycan dilindəki qısa «y» səsi kimi oxunur (IPA-da [j] yazılır, «j» deyil!), həmişə yumşaqdır.", listOf(
            PhoneticExample("йогурт", "yoqurt", "🥛", "й", "/ˈjoɡʊrt/"),
            PhoneticExample("чай", "çay", "🍵", "й", "/tɕaj/"),
            PhoneticExample("май", "may", "🌸", "й", "/maj/")
        )),
        AlphabetLetterInfo("К", "К", "к", "ка", "/ka/", "[Sam] - samit", false, "Aydın kar [k] samitidir.", listOf(
            PhoneticExample("книга", "kitab", "📘", "к", "/ˈknʲiɡə/"),
            PhoneticExample("кот", "pişik", "🐱", "к", "/kot/"),
            PhoneticExample("кофе", "qəhvə", "☕", "к", "/ˈkofʲɪ/")
        )),
        AlphabetLetterInfo("Л", "Л", "л", "эль", "/ɛlʲ/", "[Sam] - samit", false, "е/ё/и/ю/я/ь qarşısında yumşaq [lʲ], qalan hallarda qalın [l] oxunur.", listOf(
            PhoneticExample("лампа", "lampa", "💡", "л", "/ˈlampə/"),
            PhoneticExample("лето", "yay", "☀️", "л", "/ˈlʲetə/"),
            PhoneticExample("луна", "ay", "🌙", "л", "/lʊˈna/")
        )),
        AlphabetLetterInfo("М", "М", "м", "эм", "/ɛm/", "[Sam] - samit", false, "Aydın dodaq [m] samitidir.", listOf(
            PhoneticExample("мама", "ana", "👩", "м", "/ˈmamə/"),
            PhoneticExample("море", "dəniz", "🌊", "м", "/ˈmorʲɪ/"),
            PhoneticExample("молоко", "süd", "🥛", "м", "/məlɐˈko/")
        )),
        AlphabetLetterInfo("Н", "Н", "н", "эн", "/ɛn/", "[Sam] - samit", false, "Aydın [n] və ya yumşaq [nʲ] kimi oxunur.", listOf(
            PhoneticExample("нос", "burun", "👃", "н", "/nos/"),
            PhoneticExample("ночь", "gecə", "🌃", "н", "/notɕ/"),
            PhoneticExample("небо", "göy", "☁️", "н", "/ˈnʲebə/")
        )),
        AlphabetLetterInfo("О", "О", "о", "о", "/o/", "[Sa] - sait", true, "Vurğulu hecada [o], vurğudan əvvəl [ɐ] («a»ya yaxın), digər vurğusuz hecalarda [ə] kimi oxunur («аканье»).", listOf(
            PhoneticExample("окно", "pəncərə", "🪟", "о", "/ɐkˈno/"),
            PhoneticExample("осень", "payız", "🍂", "о", "/ˈosʲɪnʲ/"),
            PhoneticExample("облако", "bulud", "☁️", "о", "/ˈobləkə/")
        )),
        AlphabetLetterInfo("П", "П", "п", "пэ", "/pɛ/", "[Sam] - samit", false, "Aydın [p] səsidir.", listOf(
            PhoneticExample("парк", "park", "🌳", "п", "/park/"),
            PhoneticExample("поезд", "qatar", "🚆", "п", "/ˈpojɪst/"),
            PhoneticExample("птица", "quş", "🐦", "п", "/ˈptʲitsə/")
        )),
        AlphabetLetterInfo("Р", "Р", "р", "эр", "/ɛr/", "[Sam] - samit", false, "Dil ucu ilə titrək, aydın [r] səsi verilir.", listOf(
            PhoneticExample("рука", "əl", "✋", "р", "/rʊˈka/"),
            PhoneticExample("река", "çay", "🏞️", "р", "/rʲɪˈka/"),
            PhoneticExample("рыба", "balıq", "🐟", "р", "/ˈrɨbə/")
        )),
        AlphabetLetterInfo("С", "С", "с", "эс", "/ɛs/", "[Sam] - samit", false, "сч birləşməsində uzun yumşaq [ɕː] («щ») kimi oxunur.", listOf(
            PhoneticExample("солнце", "günəş", "☀️", "с", "/ˈsontsə/"),
            PhoneticExample("стол", "masa", "🪑", "с", "/stol/"),
            PhoneticExample("снег", "qar", "❄️", "с", "/snʲek/")
        )),
        AlphabetLetterInfo("Т", "Т", "т", "тэ", "/tɛ/", "[Sam] - samit", false, "-тс- və -ться birləşmələri [ts] kimi tələffüz olunur.", listOf(
            PhoneticExample("такси", "taksi", "🚕", "т", "/tɐkˈsʲi/"),
            PhoneticExample("телефон", "telefon", "📱", "т", "/tʲɪlʲɪˈfon/"),
            PhoneticExample("тигр", "pələng", "🐯", "т", "/tʲiɡr/")
        )),
        AlphabetLetterInfo("У", "У", "у", "у", "/u/", "[Sa] - sait", true, "Hər zaman aydın [u] səsi verir.", listOf(
            PhoneticExample("утро", "səhər", "🌅", "у", "/ˈutrə/"),
            PhoneticExample("улица", "küçə", "🛣️", "у", "/ˈulʲɪtsə/"),
            PhoneticExample("ухо", "qulaq", "👂", "у", "/ˈuxə/")
        )),
        AlphabetLetterInfo("Ф", "Ф", "ф", "эф", "/ɛf/", "[Sam] - samit", false, "Aydın kar [f] samitidir.", listOf(
            PhoneticExample("фото", "fotoşəkil", "📷", "ф", "/ˈfotə/"),
            PhoneticExample("фрукт", "meyvə", "🍎", "ф", "/frukt/"),
            PhoneticExample("флаг", "bayraq", "🚩", "ф", "/flak/")
        )),
        AlphabetLetterInfo("Х", "Х", "х", "ха", "/xa/", "[Sam] - samit", false, "Azərbaycan dilindəki «x» səsinə bənzər kar samitdir.", listOf(
            PhoneticExample("хлеб", "çörək", "🍞", "х", "/xlʲep/"),
            PhoneticExample("хорошо", "yaxşı", "👍", "х", "/xərɐˈʂo/"),
            PhoneticExample("холодно", "soyuqdur", "🥶", "х", "/ˈxolədnə/")
        )),
        AlphabetLetterInfo("Ц", "Ц", "ц", "цэ", "/tsɛ/", "[Sam] - samit", false, "Həmişə qalın [ts] («ts») kimi oxunur; ци → «цы» kimi səslənir.", listOf(
            PhoneticExample("цветок", "gül", "🌸", "ц", "/tsvʲɪˈtok/"),
            PhoneticExample("центр", "mərkəz", "🎯", "ц", "/tsɛntr/"),
            PhoneticExample("цирк", "sirk", "🎪", "ц", "/tsɨrk/")
        )),
        AlphabetLetterInfo("Ч", "Ч", "ч", "че", "/tɕɛ/", "[Sam] - samit", false, "Həmişə yumşaq [tɕ] («ç») kimi oxunur.", listOf(
            PhoneticExample("чай", "çay", "🍵", "ч", "/tɕaj/"),
            PhoneticExample("часы", "saat", "⌚", "ч", "/tɕɪˈsɨ/"),
            PhoneticExample("человек", "insan", "🧑", "ч", "/tɕɪlɐˈvʲek/")
        )),
        AlphabetLetterInfo("Ш", "Ш", "ш", "ша", "/ʂa/", "[Sam] - samit", false, "Həmişə qalındır! ши birləşməsi «шы» kimi oxunur.", listOf(
            PhoneticExample("школа", "məktəb", "🏫", "ш", "/ˈʂkolə/"),
            PhoneticExample("шар", "şar", "🎈", "ш", "/ʂar/"),
            PhoneticExample("шум", "səs-küy", "🔊", "ш", "/ʂum/")
        )),
        AlphabetLetterInfo("Щ", "Щ", "щ", "ща", "/ɕːa/", "[Sam] - samit", false, "Həmişə uzun və yumşaq [ɕː] («ş'ş'») kimi oxunur.", listOf(
            PhoneticExample("щука", "durna balığı", "🐟", "щ", "/ˈɕːukə/"),
            PhoneticExample("щенок", "küçük", "🐶", "щ", "/ɕːɪˈnok/"),
            PhoneticExample("овощи", "tərəvəzlər", "🥦", "щ", "/ˈovəɕːɪ/")
        )),
        AlphabetLetterInfo("Ъ", "Ъ", "ъ", "твёрдый знак", "∅ (y)", "[İş] - ayırıcı işarə", false, "Öz səsi yoxdur; özündən əvvəlki samiti sərt saxlayıb sonrakı е, ё, ю, я saitlərini Azərbaycan dilindəki «y» səsi ilə («j» deyil!) ayırır: объект → ab-yekt.", listOf(
            PhoneticExample("объект", "obyekt", "🏢", "ъ", "/ɐbˈjekt/"),
            PhoneticExample("подъезд", "giriş", "🚪", "ъ", "/pɐdˈjest/")
        )),
        AlphabetLetterInfo("Ы", "Ы", "ы", "ы", "/ɨ/", "[Sa] - sait", true, "Azərbaycan dilindəki «ı» səsinə çox yaxın, bir qədər dərin saitdir.", listOf(
            PhoneticExample("сын", "oğul", "👦", "ы", "/sɨn/"),
            PhoneticExample("сыр", "pendir", "🧀", "ы", "/sɨr/"),
            PhoneticExample("рыба", "balıq", "🐟", "ы", "/ˈrɨbə/")
        )),
        AlphabetLetterInfo("Ь", "Ь", "ь", "мягкий знак", "yumşaq / y", "[İş] - yumşaldıcı işarə", false, "Ayrıca səs vermir: samiti yumşaldır (день, ночь); е, ё, ю, я, и qarşısında isə «y» səsi («j» deyil!) ilə ayırır (семья → sem-ya).", listOf(
            PhoneticExample("день", "gün", "☀️", "ь", "/dʲenʲ/"),
            PhoneticExample("дверь", "qapı", "🚪", "ь", "/dvʲerʲ/"),
            PhoneticExample("семья", "ailə (sem-ya)", "👨‍👩‍👧", "ь", "/sʲɪmʲˈja/")
        )),
        AlphabetLetterInfo("Э", "Э", "э", "э", "/ɛ/", "[Sa] - sait", true, "Samiti yumşaltmayan açıq [ɛ] saitidir (vurğusuz mövqedə [ɪ] səsinə yaxınlaşır).", listOf(
            PhoneticExample("это", "bu", "👉", "э", "/ˈɛtə/"),
            PhoneticExample("экран", "ekran", "🖥️", "э", "/ɪˈkran/"),
            PhoneticExample("этаж", "mərtəbə", "🏢", "э", "/ɪˈtaʂ/")
        )),
        AlphabetLetterInfo("Ю", "Ю", "ю", "йу", "yu / u", "[Sa] - sait", true, "Söz başında və sait/ъ/ь-dən sonra «yu» (IPA: [ju], «j» deyil!), samitdən sonra samiti yumşaldıb «u» verir.", listOf(
            PhoneticExample("юг", "cənub", "🧭", "ю", "/juk/"),
            PhoneticExample("люди", "insanlar", "👥", "ю", "/ˈlʲudʲɪ/"),
            PhoneticExample("июнь", "iyun", "☀️", "ю", "/ɪˈjunʲ/")
        )),
        AlphabetLetterInfo("Я", "Я", "я", "йа", "/ja/", "[Sa] - sait", true, "Söz başında [ja], samitdən sonra samiti yumşaldıb [a] verir.", listOf(
            PhoneticExample("яблоко", "alma", "🍎", "я", "/ˈjabləkə/"),
            PhoneticExample("семья", "ailə", "👨‍👩‍👧", "я", "/sʲɪmʲˈja/"),
            PhoneticExample("язык", "dil", "🗣️", "я", "/jɪˈzɨk/")
        ))
    )

    private val russianRuleGroups: List<PhoneticRuleGroup> = buildGroups(
        listOf(
            PhoneticRuleItem("ru_o_akanje", "О", "ɐ", "Vurğusuz О → [ɐ] / [ə] (аканье)", "Vurğudan bir heca əvvəl «о» qısa [ɐ] («a»ya yaxın), digər vurğusuz hecalarda isə daha zəif [ə] kimi oxunur.", listOf(
                PhoneticExample("вода", "su", "💧", "о", "/vɐˈda/"),
                PhoneticExample("окно", "pəncərə", "🪟", "о", "/ɐkˈno/"),
                PhoneticExample("молоко", "süd", "🥛", "о", "/məlɐˈko/")
            )),
            PhoneticRuleItem("ru_o_stress", "О", "o", "Vurğulu О → [o]", "Yalnız vurğu altında «о» aydın, dodaqlanmış [o] kimi oxunur.", listOf(
                PhoneticExample("дом", "ev", "🏠", "о", "/dom/"),
                PhoneticExample("нос", "burun", "👃", "о", "/nos/"),
                PhoneticExample("море", "dəniz", "🌊", "о", "/ˈmorʲɪ/")
            )),
            PhoneticRuleItem("ru_e_iot", "Е", "je", "Vurğulu Е → [je] (söz başında)", "Söz başında, saitdən və ъ/ь-dən sonra vurğulu «е» [je] («ye») kimi oxunur; samitdən sonra isə samiti yumşaldıb [e] verir (лес → /lʲes/).", listOf(
                PhoneticExample("есть", "var / yemək", "🍽️", "е", "/jesʲtʲ/"),
                PhoneticExample("ехать", "getmək (nəqliyyatla)", "🚗", "е", "/ˈjexətʲ/"),
                PhoneticExample("если", "əgər", "🤔", "е", "/ˈjeslʲɪ/")
            )),
            PhoneticRuleItem("ru_e_unstr", "Е", "ɪ", "Vurğusuz Е → [ɪ] (иканье)", "Samitdən sonra vurğusuz hecada «е» əvvəlki samiti yumşaldır və qısa «i»yə yaxın [ɪ] kimi səslənir (söz başında isə [jɪ] olur, məs. еда).", listOf(
                PhoneticExample("река", "çay", "🏞️", "е", "/rʲɪˈka/"),
                PhoneticExample("сестра", "bacı", "👧", "е", "/sʲɪˈstra/"),
                PhoneticExample("весна", "yaz", "🌷", "е", "/vʲɪˈsna/")
            )),
            PhoneticRuleItem("ru_yo_std", "Ё", "jo", "Həmişə vurğulu Ё", "«ё» olan heca həmişə vurğuludur: söz başında və saitdən sonra [jo], samitdən sonra isə samiti yumşaldıb [o] verir.", listOf(
                PhoneticExample("ёлка", "yolka", "🎄", "ё", "/ˈjolkə/"),
                PhoneticExample("мёд", "bal", "🍯", "ё", "/mʲot/"),
                PhoneticExample("самолёт", "təyyarə", "✈️", "ё", "/səmɐˈlʲot/")
            )),
            PhoneticRuleItem("ru_zh_hard", "Ж", "ʐɨ", "жи həmişə «жы»", "«ж» həmişə qalın samitdir — yazılışda «и» gəlsə də, tələffüzdə [ɨ] («ı») kimi oxunur.", listOf(
                PhoneticExample("жизнь", "həyat", "🌱", "жи", "/ʐɨzʲnʲ/"),
                PhoneticExample("жить", "yaşamaq", "🏡", "жи", "/ʐɨtʲ/"),
                PhoneticExample("ужин", "şam yeməyi", "🍽️", "жи", "/ˈuʐɨn/")
            )),
            PhoneticRuleItem("ru_sh_hard", "Ш", "ʂɨ", "ши həmişə «шы»", "«ш» həmişə qalındır — «ши» birləşməsi yazılışdan asılı olmayaraq [ʂɨ] («şı») kimi oxunur.", listOf(
                PhoneticExample("машина", "maşın", "🚗", "ши", "/mɐˈʂɨnə/"),
                PhoneticExample("тишина", "sakitlik", "🤫", "ши", "/tʲɪʂɨˈna/"),
                PhoneticExample("ошибка", "səhv", "❌", "ши", "/ɐˈʂɨpkə/")
            )),
            PhoneticRuleItem("ru_ts_hard", "Ц", "tsɨ", "ци həmişə «цы»", "«ц» rus dilində həmişə qalın [ts] səsidir — «ци» birləşməsi həmişə [tsɨ] («tsı») kimi oxunur.", listOf(
                PhoneticExample("цирк", "sirk", "🎪", "ци", "/tsɨrk/"),
                PhoneticExample("цифра", "rəqəm", "🔢", "ци", "/ˈtsɨfrə/"),
                PhoneticExample("цитата", "sitat", "💬", "ци", "/tsɨˈtatə/")
            )),
            PhoneticRuleItem("ru_g_v", "Г", "v", "-ого / -его → [-vo / -əvə]", "Sifət və əvəzliklərin -ого / -его sonluqlarında və «сегодня» sözündə «г» hərfi [v] kimi oxunur; vurğulu halda [-vo], vurğusuz halda isə [-əvə / -ɪvə] olur (məs., нового → /ˈnovəvə/).", listOf(
                PhoneticExample("его", "onun", "👤", "г", "/jɪˈvo/"),
                PhoneticExample("сегодня", "bu gün", "📅", "г", "/sʲɪˈvodnʲə/"),
                PhoneticExample("ничего", "heç nə", "🤷", "г", "/nʲɪtɕɪˈvo/")
            )),
            PhoneticRuleItem("ru_g_k", "Г", "k", "Söz sonunda Г → [k]", "Cingiltili «г» söz sonunda və kar samitdən əvvəl karlaşaraq [k] kimi oxunur.", listOf(
                PhoneticExample("друг", "dost", "🤝", "г", "/druk/"),
                PhoneticExample("снег", "qar", "❄️", "г", "/snʲek/"),
                PhoneticExample("берег", "sahil", "🏖️", "г", "/ˈbʲerʲɪk/")
            )),
            PhoneticRuleItem("ru_b_p", "Б", "p", "Söz sonunda Б → [p]", "Cingiltili «б» söz sonunda və kar samitdən əvvəl kar [p] səsinə çevrilir.", listOf(
                PhoneticExample("хлеб", "çörək", "🍞", "б", "/xlʲep/"),
                PhoneticExample("зуб", "diş", "🦷", "б", "/zup/"),
                PhoneticExample("гриб", "göbələk", "🍄", "б", "/ɡrʲip/")
            )),
            PhoneticRuleItem("ru_v_f", "В", "f", "Söz sonunda В → [f]", "«в» hərfi söz sonunda və kar samit qarşısında karlaşaraq [f] oxunur.", listOf(
                PhoneticExample("остров", "ada", "🏝️", "в", "/ˈostrəf/"),
                PhoneticExample("завтра", "sabah", "🌅", "в", "/ˈzaftrə/"),
                PhoneticExample("автобус", "avtobus", "🚌", "в", "/ɐfˈtobʊs/")
            )),
            PhoneticRuleItem("ru_d_t", "Д", "t", "Söz sonunda Д → [t]", "«д» hərfi söz sonunda və kar samit qarşısında kar [t] kimi oxunur.", listOf(
                PhoneticExample("город", "şəhər", "🏙️", "д", "/ˈɡorət/"),
                PhoneticExample("год", "il", "📅", "д", "/ɡot/"),
                PhoneticExample("сад", "bağ", "🌿", "д", "/sat/")
            )),
            PhoneticRuleItem("ru_z_s", "З", "s", "Söz sonunda З → [s]", "«з» hərfi söz sonunda və kar samit qarşısında kar [s] kimi oxunur.", listOf(
                PhoneticExample("глаз", "göz", "👁️", "з", "/ɡlas/"),
                PhoneticExample("раз", "dəfə", "🔁", "з", "/ras/"),
                PhoneticExample("мороз", "şaxta", "🥶", "з", "/mɐˈros/")
            )),
            PhoneticRuleItem("ru_s_sch", "С", "ɕː", "сч → [щ]", "сч və зч birləşmələri uzun yumşaq [ɕː] («щ») kimi tələffüz olunur.", listOf(
                PhoneticExample("счастье", "xoşbəxtlik", "😊", "сч", "/ˈɕːasʲtʲjə/"),
                PhoneticExample("считать", "saymaq", "🔢", "сч", "/ɕːɪˈtatʲ/")
            )),
            PhoneticRuleItem("ru_t_ts", "Т", "tsːə", "-тся / -ться → [tsːə]", "Feil sonluqlarındakı -тся və -ться tam eyni — uzadılmış [tsːə] kimi tələffüz olunur («ь» oxunmur).", listOf(
                PhoneticExample("учиться", "oxumaq", "📚", "ться", "/ʊˈtɕit͡sːə/"),
                PhoneticExample("нравится", "xoşuna gəlir", "❤️", "тся", "/ˈnravʲɪt͡sːə/")
            )),
            PhoneticRuleItem("ru_t_silent", "Л", "∅", "Səssiz samit (лнц / рдц / вств)", "Üç və dörd samitli birləşmələrdə ortadakı hərf tələffüz olunmur: солнце (л), сердце (д), здравствуйте (birinci в).", listOf(
                PhoneticExample("солнце", "günəş", "☀️", "л", "/ˈsontsə/"),
                PhoneticExample("сердце", "ürək", "❤️", "д", "/ˈsʲertsə/"),
                PhoneticExample("здравствуйте", "salam", "👋", "в", "/ˈzdrastvʊjtʲɪ/")
            )),
            PhoneticRuleItem("ru_ch_soft", "Ч", "tɕ", "Həmişə yumşaq Ч", "«ч» hərfi bütün mövqelərdə yumşaq [tɕ] («ç») səsi verir.", listOf(
                PhoneticExample("чай", "çay", "🍵", "ч", "/tɕaj/"),
                PhoneticExample("часы", "saat", "⌚", "ч", "/tɕɪˈsɨ/"),
                PhoneticExample("ночь", "gecə", "🌃", "ч", "/notɕ/")
            )),
            PhoneticRuleItem("ru_sch_soft", "Щ", "ɕː", "Uzun yumşaq Щ", "«щ» hərfi həmişə uzun və yumşaq [ɕː] kimi oxunur.", listOf(
                PhoneticExample("овощи", "tərəvəzlər", "🥦", "щ", "/ˈovəɕːɪ/"),
                PhoneticExample("площадь", "meydan", "🏛️", "щ", "/ˈploɕːətʲ/")
            )),
            PhoneticRuleItem("ru_soft_sign", "Ь", "yumşaq / y", "Yumşaldıcı işarə Ь (мягкий знак)", "«ь» ayrıca səs vermir: özündən əvvəlki samiti yumşaldır (день, дверь, мать). е, ё, ю, я, и saitlərindən əvvəl gəldikdə isə ayırıcı olub Azərbaycan dilindəki «y» («j» deyil!) səsini yaradır (семья → sem-ya, платье → plat-ye). Qeyd: IPA transkripsiyasındakı «ʲ» işarəsi yalnız yumşaqlıq göstərir, «j» kimi oxunmur.", listOf(
                PhoneticExample("день", "gün", "☀️", "ь", "yumşaq n"),
                PhoneticExample("дверь", "qapı", "🚪", "ь", "yumşaq r"),
                PhoneticExample("семья", "ailə", "👨‍👩‍👧", "ь", "sem-ya (y ilə)")
            )),
            PhoneticRuleItem("ru_hard_sign", "Ъ", "∅ / y", "Ayırıcı işarə Ъ (твёрдый знак)", "«ъ» səssizdir: özündən əvvəlki samiti sərt saxlayıb sonrakı е, ё, ю, я saitlərini Azərbaycan dilindəki «y» səsi («j» deyil! IPA-da [j] kimi yazılır) ilə ayırır.", listOf(
                PhoneticExample("объект", "obyekt", "🏢", "ъ", "ab-yekt"),
                PhoneticExample("подъезд", "giriş", "🚪", "ъ", "pad-yezd")
            )),
            PhoneticRuleItem("ru_yu_iot", "Ю", "yu / u", "İki cür oxunan Ю", "Söz başında, saitdən və ъ/ь-dən sonra «yu» («j» deyil! IPA: [ju]), samitdən sonra isə samiti yumşaldaraq «u» kimi oxunur.", listOf(
                PhoneticExample("юг", "cənub", "🧭", "ю", "yuk"),
                PhoneticExample("люди", "insanlar", "👥", "ю", "lyu-di")
            )),
            PhoneticRuleItem("ru_ya_iot", "Я", "ya / a", "Vurğulu Я → «ya» / yumşaq «a»", "Söz başında, saitdən və ъ/ь-dən sonra vurğulu «я» «ya» («j» deyil! IPA: [ja]), samitdən sonra isə samiti yumşaldıb «a» kimi oxunur.", listOf(
                PhoneticExample("яблоко", "alma", "🍎", "я", "yab-la-ka"),
                PhoneticExample("семья", "ailə", "👨‍👩‍👧", "я", "sem-ya"),
                PhoneticExample("мясо", "ət", "🥩", "я", "mya-sa")
            )),
            PhoneticRuleItem("ru_ya_unstr", "Я", "yı / i", "Vurğusuz Я → qısa «yı» / «i»", "Vurğusuz hecalarda söz başında «я» qısa «yı/ye» («j» deyil! IPA: [jɪ]), samitdən sonra isə yumşaldaraq qısa «i» kimi səslənir.", listOf(
                PhoneticExample("язык", "dil", "🗣️", "я", "yı-zık"),
                PhoneticExample("январь", "yanvar", "❄️", "я", "yın-var"),
                PhoneticExample("девять", "doqquz", "9️⃣", "я", "de-vit")
            )),
            // Complete RU letter rule groups (А split accurately into stressed & unstressed!)
            PhoneticRuleItem("ru_a_stress", "А", "a", "Vurğulu А → [a]", "Yalnız vurğu altında «а» aydın və açıq [a] səsi kimi oxunur (Azərbaycan dilindəki «a» kimi).", listOf(
                PhoneticExample("адрес", "ünvan", "📍", "а", "/ˈadrʲɪs/"),
                PhoneticExample("парк", "park", "🌳", "а", "/park/"),
                PhoneticExample("банк", "bank", "🏦", "а", "/bank/")
            )),
            PhoneticRuleItem("ru_a_unstress", "А", "ɐ", "Vurğusuz А → [ɐ] / [ə]", "Vurğusuz hecalarda «а» qısa və zəif [ɐ] (vurğudan bir heca əvvəl) və ya [ə] (digər vurğusuz hecalarda) kimi oxunur.", listOf(
                PhoneticExample("арбуз", "qarpız", "🍉", "а", "/ɐrˈbus/"),
                PhoneticExample("апрель", "aprel", "🌸", "а", "/ɐˈprʲelʲ/"),
                PhoneticExample("автобус", "avtobus", "🚌", "а", "/ɐfˈtobʊs/")
            )),
            PhoneticRuleItem("ru_i_soft", "И", "i", "Yumşaldıcı И", "«и» özündən əvvəlki samiti yumşaldır; lakin həmişə qalın olan ж, ш, ц hərflərindən sonra [ɨ] («ı») kimi oxunur.", listOf(
                PhoneticExample("игра", "oyun", "🎮", "и", "/ɪˈɡra/"),
                PhoneticExample("зима", "qış", "❄️", "и", "/zʲɪˈma/"),
                PhoneticExample("книга", "kitab", "📘", "и", "/ˈknʲiɡə/")
            )),
            PhoneticRuleItem("ru_y_short", "Й", "y", "Qısa Й («y»)", "Həmişə Azərbaycan dilindəki yumşaq «y» samiti («j» deyil! IPA: [j]) kimi oxunur; saitdən sonra qısa diftonq yaradır.", listOf(
                PhoneticExample("чай", "çay", "🍵", "й", "çay"),
                PhoneticExample("май", "may", "🌸", "й", "may"),
                PhoneticExample("йогурт", "yoqurt", "🥛", "й", "/ˈjoɡʊrt/")
            )),
            PhoneticRuleItem("ru_k_std", "К", "k", "Sərt və yumşaq К", "а, о, у, ы, э qarşısında sərt [k], е, ё, и, ю, я qarşısında isə yumşaq [kʲ] oxunur.", listOf(
                PhoneticExample("кот", "pişik", "🐱", "к", "/kot/"),
                PhoneticExample("кино", "kino", "🎬", "к", "/kʲɪˈno/"),
                PhoneticExample("книга", "kitab", "📘", "к", "/ˈknʲiɡə/")
            )),
            PhoneticRuleItem("ru_m_std", "М", "m", "Sərt və yumşaq М", "а, о, у, ы, э qarşısında sərt [m], е, ё, и, ю, я və ь qarşısında yumşaq [mʲ] tələffüz olunur.", listOf(
                PhoneticExample("море", "dəniz", "🌊", "м", "/ˈmorʲɪ/"),
                PhoneticExample("мир", "sülh / dünya", "🌍", "м", "/mʲir/"),
                PhoneticExample("молоко", "süd", "🥛", "м", "/məlɐˈko/")
            )),
            PhoneticRuleItem("ru_n_std", "Н", "n", "Sərt və yumşaq Н", "а, о, у, ы, э qarşısında sərt [n], е, ё, и, ю, я və ь qarşısında yumşaq [nʲ] oxunur.", listOf(
                PhoneticExample("нос", "burun", "👃", "н", "/nos/"),
                PhoneticExample("небо", "göy", "☁️", "н", "/ˈnʲebə/"),
                PhoneticExample("день", "gün", "☀️", "нь", "/dʲenʲ/")
            )),
            PhoneticRuleItem("ru_p_std", "П", "p", "Sərt və yumşaq П", "а, о, у, ы, э qarşısında sərt [p], е, ё, и, ю, я və ь qarşısında yumşaq [pʲ] oxunur.", listOf(
                PhoneticExample("парк", "park", "🌳", "п", "/park/"),
                PhoneticExample("письмо", "məktub", "✉️", "п", "/pʲɪsʲˈmo/"),
                PhoneticExample("поезд", "qatar", "🚆", "п", "/ˈpojɪst/")
            )),
            PhoneticRuleItem("ru_r_std", "Р", "r", "Titrək Р səsi", "Dil ucunu titrədərək а, о, у, ы qarşısında sərt [r], е, ё, и, ю, я və ь qarşısında yumşaq [rʲ] verilir.", listOf(
                PhoneticExample("рыба", "balıq", "🐟", "р", "/ˈrɨbə/"),
                PhoneticExample("река", "çay", "🏞️", "р", "/rʲɪˈka/"),
                PhoneticExample("рука", "əl", "✋", "р", "/rʊˈka/")
            )),
            PhoneticRuleItem("ru_u_std", "У", "u", "Aydın У saiti", "Həm vurğulu, həm vurğusuz hecalarda keyfiyyətini dəyişmədən aydın [u] kimi oxunur (vurğusuz bir qədər qısalır).", listOf(
                PhoneticExample("утро", "səhər", "🌅", "у", "/ˈutrə/"),
                PhoneticExample("улица", "küçə", "🛣️", "у", "/ˈulʲɪtsə/"),
                PhoneticExample("ухо", "qulaq", "👂", "у", "/ˈuxə/")
            )),
            PhoneticRuleItem("ru_f_std", "Ф", "f", "Sərt və yumşaq Ф", "а, о, у, ы qarşısında sərt [f], е, ё, и, ю, я və ь qarşısında yumşaq [fʲ] kimi oxunur.", listOf(
                PhoneticExample("фото", "fotoşəkil", "📷", "ф", "/ˈfotə/"),
                PhoneticExample("фрукт", "meyvə", "🍎", "ф", "/frukt/"),
                PhoneticExample("кофе", "qəhvə", "☕", "ф", "/ˈkofʲɪ/")
            )),
            PhoneticRuleItem("ru_kh_std", "Х", "x", "Х səsi", "Azərbaycan dilindəki «x» səsinə yaxın kar samitdir: а, о, у, ы qarşısında qalın [x], е, и qarşısında yumşaq [xʲ] oxunur.", listOf(
                PhoneticExample("хлеб", "çörək", "🍞", "х", "/xlʲep/"),
                PhoneticExample("хорошо", "yaxşı", "👍", "х", "/xərɐˈʂo/"),
                PhoneticExample("холодно", "soyuqdur", "🥶", "х", "/ˈxolədnə/")
            )),
            PhoneticRuleItem("ru_y_hard", "Ы", "ɨ", "Ы saiti («ı»)", "Azərbaycan dilindəki «ı» səsinə yaxındır; özündən əvvəlki samit həmişə sərt qalır.", listOf(
                PhoneticExample("сын", "oğul", "👦", "ы", "/sɨn/"),
                PhoneticExample("сыр", "pendir", "🧀", "ы", "/sɨr/"),
                PhoneticExample("мыло", "sabun", "🧼", "ы", "/ˈmɨlə/")
            )),
            PhoneticRuleItem("ru_e_hard", "Э", "ɛ", "Vurğulu sərt Э → [ɛ]", "Vurğulu hecada əvvəlki samiti yumşaltmayan açıq [ɛ] saitidir (vurğusuz mövqedə — məs. экран, этаж — [ɪ] səsinə yaxınlaşır).", listOf(
                PhoneticExample("это", "bu", "👉", "э", "/ˈɛtə/"),
                PhoneticExample("эхо", "əks-səda", "📣", "э", "/ˈɛxə/"),
                PhoneticExample("поэт", "şair", "✍️", "э", "/pɐˈɛt/")
            )),
            PhoneticRuleItem("ru_b_std", "Б", "b", "Sait qarşısında Б → [b]", "а, о, у, ы, э qarşısında sərt [b], е, ё, и, ю, я qarşısında yumşaq [bʲ] kimi oxunur.", listOf(
                PhoneticExample("брат", "qardaş", "👦", "б", "/brat/"),
                PhoneticExample("банк", "bank", "🏦", "б", "/bank/")
            )),
            PhoneticRuleItem("ru_d_std", "Д", "d", "Sait qarşısında Д → [d]", "а, о, у, ы, э qarşısında sərt [d], е, ё, и, ю, я qarşısında yumşaq [dʲ] kimi oxunur.", listOf(
                PhoneticExample("дом", "ev", "🏠", "д", "/dom/"),
                PhoneticExample("день", "gün", "☀️", "д", "/dʲenʲ/")
            )),
            PhoneticRuleItem("ru_v_std", "В", "v", "Sait qarşısında В → [v]", "а, о, у, ы, э qarşısında sərt [v], е, ё, и, ю, я qarşısında yumşaq [vʲ] kimi oxunur.", listOf(
                PhoneticExample("вода", "su", "💧", "в", "/vɐˈda/"),
                PhoneticExample("время", "vaxt", "⏰", "в", "/ˈvrʲemʲə/")
            ))
        ),
        order = listOf(
            "А", "Б", "В", "Г", "Д", "Е", "Ё", "Ж", "З", "И", "Й",
            "К", "Л", "М", "Н", "О", "П", "Р", "С", "Т", "У", "Ф",
            "Х", "Ц", "Ч", "Ш", "Щ", "Ъ", "Ы", "Ь", "Э", "Ю", "Я"
        )
    )
}
