package com.example.data.content

/**
 * Complete Modern Standard Arabic (العربية الفصحى) 28-letter alphabet with all 4 contextual forms
 * (isolated · initial · medial · final), harakat/short vowel rules, sun/moon letters, and writing rules.
 */
object ArabicAlphabetData {

    val letters: List<AlphabetLetterInfo> = listOf(
        AlphabetLetterInfo("ا", "ا", "ـا", "əlif", "/aː/", "[Sa] - sait/dayağ", true, "Sağdan sola yazılır. Özündən sonra bitişmir! Uzun «a» səsi və ya həmzə dayağıdır.", listOf(
            PhoneticExample("أَب", "ata", "👨", "أ", "/ʔab/"),
            PhoneticExample("بَاب", "qapı", "🚪", "ا", "/baːb/")
        )),
        AlphabetLetterInfo("ب", "بـ ـبـ", "ـب", "bə", "/b/", "[Sam] - qəməriyyə", false, "Altında bir nöqtə var; Azərbaycan dilindəki «b» səsidir.", listOf(
            PhoneticExample("بَيْت", "ev", "🏠", "ب", "/bajt/"),
            PhoneticExample("كِتَاب", "kitab", "📘", "ب", "/kiˈtaːb/")
        )),
        AlphabetLetterInfo("ت", "تـ ـتـ", "ـت", "tə", "/t/", "[Sam] - şəmsiyyə", false, "Üstündə iki nöqtə var; aydın «t» səsidir.", listOf(
            PhoneticExample("تُفَّاح", "alma", "🍎", "ت", "/tufˈfaːħ/"),
            PhoneticExample("بِنْت", "qız", "👧", "ت", "/bint/")
        )),
        AlphabetLetterInfo("ث", "ثـ ـثـ", "ـث", "sə (peltek)", "/θ/", "[Sam] - şəmsiyyə", false, "Üstündə üç nöqtə var; ingilis «th» (think) kimi yumşaq dişarası kar /θ/ səsidir.", listOf(
            PhoneticExample("ثَلاَثَة", "üç", "3️⃣", "ث", "/θaˈlaːθa/"),
            PhoneticExample("ثَلْج", "qar", "❄️", "ث", "/θaldʒ/")
        )),
        AlphabetLetterInfo("ج", "جـ ـجـ", "ـج", "cim", "/dʒ/", "[Sam] - qəməriyyə", false, "İçində/altında bir nöqtə var; Azərbaycan dilindəki «c» (/dʒ/) səsidir.", listOf(
            PhoneticExample("جَبَل", "dağ", "⛰️", "ج", "/ˈdʒabal/"),
            PhoneticExample("جَامِع", "məscid", "🕌", "ج", "/ˈdʒaːmiʕ/")
        )),
        AlphabetLetterInfo("ح", "حـ ـحـ", "ـح", "ha (boğaz)", "/ħ/", "[Sam] - qəməriyyə", false, "Nöqtəsizdir; boğazın ortasından sıxılaraq çıxarılan aydın kar /ħ/ səsidir.", listOf(
            PhoneticExample("حَلِيب", "süd", "🥛", "ح", "/ħaˈliːb/"),
            PhoneticExample("بَحْر", "dəniz", "🌊", "ح", "/baħr/")
        )),
        AlphabetLetterInfo("خ", "خـ ـخـ", "ـخ", "xa", "/x/", "[Sam] - qəməriyyə", false, "Üstündə bir nöqtə var; Azərbaycan dilindəki «x» səsidir.", listOf(
            PhoneticExample("خُبْز", "çörək", "🍞", "خ", "/xubz/"),
            PhoneticExample("أَخ", "qardaş", "👦", "خ", "/ʔax/")
        )),
        AlphabetLetterInfo("د", "د", "ـد", "dəl", "/d/", "[Sam] - şəmsiyyə", false, "Özündən sonraya bitişmir! Aydın «d» səsidir.", listOf(
            PhoneticExample("دَرْس", "dərs", "📚", "د", "/dars/"),
            PhoneticExample("يَد", "əl", "✋", "د", "/jad/")
        )),
        AlphabetLetterInfo("ذ", "ذ", "ـذ", "zəl (peltek)", "/ð/", "[Sam] - şəmsiyyə", false, "Özündən sonraya bitişmir! İngilis «th» (this) kimi cingiltili dişarası /ð/ səsidir.", listOf(
            PhoneticExample("ذَهَب", "qızıl", "🥇", "ذ", "/ˈðahab/"),
            PhoneticExample("هٰذَا", "bu", "👉", "ذ", "/ˈhaːðaː/")
        )),
        AlphabetLetterInfo("ر", "ر", "ـر", "ra", "/r/", "[Sam] - şəmsiyyə", false, "Özündən sonraya bitişmir! Titrək «r» səsidir.", listOf(
            PhoneticExample("رَجُل", "kişi", "👨", "ر", "/ˈradʒul/"),
            PhoneticExample("قَمَر", "ay", "🌙", "ر", "/ˈqamar/")
        )),
        AlphabetLetterInfo("ز", "ز", "ـز", "zə", "/z/", "[Sam] - şəmsiyyə", false, "Özündən sonraya bitişmir! Aydın «z» səsidir.", listOf(
            PhoneticExample("زَهْرَة", "çiçək", "🌸", "ز", "/ˈzahra/"),
            PhoneticExample("أَرْز", "düyü", "🍚", "ز", "/ʔarz/")
        )),
        AlphabetLetterInfo("س", "سـ ـسـ", "ـس", "sin", "/s/", "[Sam] - şəmsiyyə", false, "Üç dişli, nöqtəsizdir; aydın incə «s» səsidir.", listOf(
            PhoneticExample("سَلَام", "salam / sülh", "👋", "س", "/saˈlaːm/"),
            PhoneticExample("شَمْس", "günəş", "☀️", "س", "/ʃams/")
        )),
        AlphabetLetterInfo("ش", "شـ ـشـ", "ـش", "şin", "/ʃ/", "[Sam] - şəmsiyyə", false, "Üç dişli, üstündə üç nöqtə var; Azərbaycan dilindəki «ş» səsidir.", listOf(
            PhoneticExample("شَمْس", "günəş", "☀️", "ش", "/ʃams/"),
            PhoneticExample("شَاي", "çay", "🍵", "ش", "/ʃaːj/")
        )),
        AlphabetLetterInfo("ص", "صـ ـصـ", "ـص", "sad (qalın)", "/sˤ/", "[Sam] - şəmsiyyə", false, "Qalın və güclü «s» səsidir; yanındakı saitləri qalınlaşdırır.", listOf(
            PhoneticExample("صَبَاح", "səhər", "🌅", "ص", "/sˤaˈbaːħ/"),
            PhoneticExample("صَدِيق", "dost", "🤝", "ص", "/sˤaˈdiːq/")
        )),
        AlphabetLetterInfo("ض", "ضـ ـضـ", "ـض", "dad (qalın)", "/dˤ/", "[Sam] - şəmsiyyə", false, "Ərəb dilinə xas qalın «d» səsidir (üstündə bir nöqtə).", listOf(
            PhoneticExample("ضَيْف", "qonaq", "🧳", "ض", "/dˤajf/"),
            PhoneticExample("أَرْض", "torpaq / yer", "🌍", "ض", "/ʔardˤ/")
        )),
        AlphabetLetterInfo("ط", "طـ ـطـ", "ـط", "ta (qalın)", "/tˤ/", "[Sam] - şəmsiyyə", false, "Qalın və güclü «t» səsidir.", listOf(
            PhoneticExample("طَعَام", "yemək", "🍽️", "ط", "/tˤaˈʕaːm/"),
            PhoneticExample("طَرِيق", "yol", "🛣️", "ط", "/tˤaˈriːq/")
        )),
        AlphabetLetterInfo("ظ", "ظـ ـظـ", "ـظ", "za (qalın)", "/ðˤ/", "[Sam] - şəmsiyyə", false, "Qalın dişarası «z/ð» səsidir (üstündə bir nöqtə).", listOf(
            PhoneticExample("ظَرْف", "zərf / şərait", "✉️", "ظ", "/ðˤarf/"),
            PhoneticExample("نَظِيف", "təmiz", "✨", "ظ", "/naˈðˤiːf/")
        )),
        AlphabetLetterInfo("ع", "عـ ـعـ", "ـع", "ayn", "/ʕ/", "[Sam] - qəməriyyə", false, "Boğazın dərinliyindən çıxan cingiltili ərəb «ayn» səsidir.", listOf(
            PhoneticExample("عَيْن", "göz", "👁️", "ع", "/ʕajn/"),
            PhoneticExample("سَعِيد", "xoşbəxt", "😊", "ع", "/saˈʕiːd/")
        )),
        AlphabetLetterInfo("غ", "غـ ـغـ", "ـغ", "ğayn", "/ɣ/", "[Sam] - qəməriyyə", false, "Üstündə bir nöqtə var; Azərbaycan dilindəki «ğ» səsinə tam uyğundur!", listOf(
            PhoneticExample("غَدًا", "sabah", "📅", "غ", "/ˈɣadan/"),
            PhoneticExample("لُغَة", "dil", "🗣️", "غ", "/ˈluɣa/")
        )),
        AlphabetLetterInfo("ف", "فـ ـفـ", "ـف", "fə", "/f/", "[Sam] - qəməriyyə", false, "Üstündə bir nöqtə var; aydın «f» səsidir.", listOf(
            PhoneticExample("فَم", "ağız", "👄", "ف", "/fam/"),
            PhoneticExample("فُنْدُق", "otel", "🏨", "ف", "/ˈfunduq/")
        )),
        AlphabetLetterInfo("ق", "قـ ـقـ", "ـق", "qaf", "/q/", "[Sam] - qəməriyyə", false, "Üstündə iki nöqtə var; dərindən çıxan qalın «q» səsidir.", listOf(
            PhoneticExample("قَلَم", "qələm", "✏️", "ق", "/ˈqalam/"),
            PhoneticExample("قَهْوَة", "qəhvə", "☕", "ق", "/ˈqahwa/")
        )),
        AlphabetLetterInfo("ك", "كـ ـكـ", "ـك", "kəf", "/k/", "[Sam] - qəməriyyə", false, "İncə «k» səsidir; söz əvvəlində və ortasında şəkil dəyişərək «كـ» olur.", listOf(
            PhoneticExample("كِتَاب", "kitab", "📘", "ك", "/kiˈtaːb/"),
            PhoneticExample("شُكْرًا", "təşəkkür", "🙏", "ك", "/ˈʃukran/")
        )),
        AlphabetLetterInfo("ل", "لـ ـلـ", "ـل", "ləm", "/l/", "[Sam] - qəməriyyə", false, "Aydın «l» səsidir; «ال» artikli ilə bütün sözlərə qoşulur.", listOf(
            PhoneticExample("لَيْل", "gecə", "🌙", "ل", "/lajl/"),
            PhoneticExample("مَال", "pul / mal", "💰", "ل", "/maːl/")
        )),
        AlphabetLetterInfo("م", "مـ ـمـ", "ـم", "mim", "/m/", "[Sam] - qəməriyyə", false, "Aydın «m» səsidir.", listOf(
            PhoneticExample("مَاء", "su", "💧", "م", "/maːʔ/"),
            PhoneticExample("مَدْرَسَة", "məktəb", "🏫", "م", "/ˈmadrasa/")
        )),
        AlphabetLetterInfo("ن", "نـ ـنـ", "ـن", "nun", "/n/", "[Sam] - şəmsiyyə", false, "Üstündə bir nöqtə var; aydın «n» səsidir.", listOf(
            PhoneticExample("نُور", "işıq / nur", "💡", "ن", "/nuːr/"),
            PhoneticExample("نَهْر", "çay (axar)", "🏞️", "ن", "/nahr/")
        )),
        AlphabetLetterInfo("ه", "هـ ـهـ", "ـه", "hə", "/h/", "[Sam] - qəməriyyə", false, "Yumşaq nəfəsli «h» səsidir (Azərbaycan «h» kimi).", listOf(
            PhoneticExample("هَوَاء", "hava", "🌬️", "ه", "/haˈwaːʔ/"),
            PhoneticExample("هُنَا", "burada", "📍", "ه", "/ˈhunaː/")
        )),
        AlphabetLetterInfo("و", "و", "ـو", "vav", "/w, uː/", "[Sa/Sam] - qəməriyyə", true, "Özündən sonraya bitişmir! Samit kimi [w/v], uzun sait kimi isə «uː» oxunur.", listOf(
            PhoneticExample("وَقْت", "vaxt", "⏰", "و", "/waqt/"),
            PhoneticExample("سُوق", "bazar", "🛒", "و", "/suːq/")
        )),
        AlphabetLetterInfo("ي", "يـ ـيـ", "ـي", "yə", "/j, iː/", "[Sa/Sam] - qəməriyyə", true, "Altında iki nöqtə var. Samit kimi [y], uzun sait kimi isə «iː» oxunur.", listOf(
            PhoneticExample("يَوْم", "gün", "📅", "ي", "/jawm/"),
            PhoneticExample("كَبِير", "böyük", "📏", "ي", "/kaˈbiːr/")
        ))
    )

    val ruleGroups: List<PhoneticRuleGroup> = listOf(
        PhoneticRuleGroup(
            key = "Hərəkələr (Qısa Saitlər)",
            label = "Hərəkələr (Qısa Saitlər)",
            rules = listOf(
                PhoneticRuleItem(
                    id = "ar_r_harakat",
                    groupKey = "Hərəkələr (Qısa Saitlər)",
                    ipa = "/a, i, u/",
                    titleAz = "Fəthə (ـَ), Kəsrə (ـِ), Zəmmə (ـُ)",
                    explanationAz = "Ərəb dilində qısa saitlər hərfin üstündə və ya altında qoyulan kiçik işarələrlə göstərilir: ـَ = «a/ə», ـِ = «i», ـُ = «u».",
                    examples = listOf(
                        PhoneticExample("كَتَبَ", "yazdı", "✍️", "َ", "/ˈkataba/"),
                        PhoneticExample("بِنْت", "qız", "👧", "ِ", "/bint/"),
                        PhoneticExample("كُتُب", "kitablar", "📚", "ُ", "/ˈkutub/")
                    )
                ),
                PhoneticRuleItem(
                    id = "ar_r_sukun_shadda",
                    groupKey = "Hərəkələr (Qısa Saitlər)",
                    ipa = "/∅, Cː/",
                    titleAz = "Sükun (ـْ) və Şəddə (ـّ)",
                    explanationAz = "Sükun (ـْ) hərfin saitsiz oxunduğunu bildirir. Şəddə (ـّ) samitin ikiqat, güclü tələffüzünü göstərir.",
                    examples = listOf(
                        PhoneticExample("بَيْت", "ev", "🏠", "ْ", "/bajt/"),
                        PhoneticExample("مُعَلِّم", "müəllim", "👨‍🏫", "ّ", "/muˈʕallim/")
                    )
                ),
                PhoneticRuleItem(
                    id = "ar_r_tanwin",
                    groupKey = "Hərəkələr (Qısa Saitlər)",
                    ipa = "/-an, -in, -un/",
                    titleAz = "Tənvin (ـً ـٍ ـٌ) — qeyri-müəyyənlik",
                    explanationAz = "Qoşa hərəkə sözün sonunda «-an / -in / -un» səsi verir (شُكْرًا = şükran).",
                    examples = listOf(
                        PhoneticExample("شُكْرًا", "təşəkkür edirəm", "🙏", "ً", "/ˈʃukran/"),
                        PhoneticExample("مَرْحَبًا", "salam / xoş gəldiniz", "👋", "ً", "/ˈmarħaban/")
                    )
                )
            )
        ),
        PhoneticRuleGroup(
            key = "Uzun Saitlər və Artikl",
            label = "Uzun Saitlər və Artikl",
            rules = listOf(
                PhoneticRuleItem(
                    id = "ar_r_long_vowels",
                    groupKey = "Uzun Saitlər və Artikl",
                    ipa = "/aː, iː, uː/",
                    titleAz = "Uzun saitlər (ا, و, ي)",
                    explanationAz = "Fəthədən sonra «ا» uzun «ā», zəmmədən sonra «و» uzun «ū», kəsrədən sonra «ي» uzun «ī» səsi yaradır.",
                    examples = listOf(
                        PhoneticExample("بَاب", "qapı", "🚪", "ا", "/baːb/"),
                        PhoneticExample("نُور", "işıq", "💡", "و", "/nuːr/"),
                        PhoneticExample("صَدِيق", "dost", "🤝", "ي", "/sˤaˈdiːq/")
                    )
                ),
                PhoneticRuleItem(
                    id = "ar_r_sun_moon",
                    groupKey = "Uzun Saitlər və Artikl",
                    ipa = "/al- vs aC-/",
                    titleAz = "«ال» Artikli: Şəmsiyyə və Qəməriyyə",
                    explanationAz = "Qəməriyyə hərflərindən (قمر) əvvəl «ال» aydın «əl-» oxunur (الْقَمَرُ = əl-qəməru). Şəmsiyyə hərflərindən (شمس) əvvəl isə «l» düşür və növbəti hərf şəddələnir (الشَّمْسُ = əş-şəmsu).",
                    examples = listOf(
                        PhoneticExample("الْقَمَر", "ay (müəyyən)", "🌙", "الْ", "/alˈqamar/"),
                        PhoneticExample("الشَّمْس", "günəş (müəyyən)", "☀️", "الشَّ", "/aʃˈʃams/")
                    )
                )
            )
        ),
        PhoneticRuleGroup(
            key = "Xüsusi Hərflər və Yazı Qaydası",
            label = "Xüsusi Hərflər və Yazı Qaydası",
            rules = listOf(
                PhoneticRuleItem(
                    id = "ar_r_non_connectors",
                    groupKey = "Xüsusi Hərflər və Yazı Qaydası",
                    ipa = "/→/",
                    titleAz = "Sol tərəfə bitişməyən 6 hərf",
                    explanationAz = "Ərəbcə sağdan sola yazılır. ا, د, ذ, ر, ز, و hərfləri sağdan bitişir, lakin sol tərəfdəki hərfə HEÇ VAXT bitişmir!",
                    examples = listOf(
                        PhoneticExample("دَار", "ev / yurd", "🏡", "د", "/daːr/"),
                        PhoneticExample("وَرْد", "qızılgül", "🌹", "و", "/ward/")
                    )
                ),
                PhoneticRuleItem(
                    id = "ar_r_ta_marbuta",
                    groupKey = "Xüsusi Hərflər və Yazı Qaydası",
                    ipa = "/a / at/",
                    titleAz = "Tə mərbutə (ة) və Əlif məqsurə (ى)",
                    explanationAz = "«ة» adətən qadın cinsli isimlərin sonunda gəlir; fasilədə «a/ə», birləşəndə «t» oxunur. «ى» söz sonunda uzun «ā» səsidir.",
                    examples = listOf(
                        PhoneticExample("مَدِينَة", "şəhər", "🏙️", "ة", "/maˈdiːna/"),
                        PhoneticExample("إِلَى", "-a / tərəf", "➡️", "ى", "/ˈʔilaː/")
                    )
                ),
                PhoneticRuleItem(
                    id = "ar_r_emphatic",
                    groupKey = "Xüsusi Hərflər və Yazı Qaydası",
                    ipa = "/sˤ, dˤ, tˤ, ðˤ/",
                    titleAz = "Qalın (Mufəxxəm) samitlər",
                    explanationAz = "ص, ض, ط, ظ, ق, خ, غ qalın hərfləridir; fəthə (ـَ) bu hərflərdə incə «ə» deyil, qalın «a» kimi səslənir.",
                    examples = listOf(
                        PhoneticExample("صَبَاح", "səhər", "🌅", "ص", "/sˤaˈbaːħ/"),
                        PhoneticExample("طَائِر", "quş", "🐦", "ط", "/ˈtˤaːʔir/")
                    )
                )
            )
        )
    )
}
