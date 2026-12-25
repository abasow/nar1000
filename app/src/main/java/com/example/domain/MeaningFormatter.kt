package com.example.domain

import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage

data class CleanMeaningDisplay(
    val primary: String,
    val secondaryNote: String? = null
)

/**
 * Cleans dual/slash translations (e.g., "əlvida / hələlik" -> "sağ ol") and surfaces
 * concise secondary-meaning hints for polysemous words (e.g., "light" -> "işıq",
 * note: "Digər mənası: yüngül").
 */
object MeaningFormatter {

    // Exact synonym pairs where showing both with "/" creates visual clutter and only one
    // cleanest Azerbaijani equivalent should be displayed.
    private val preferredSingleAz: Map<String, String> = mapOf(
        "əlvida / hələlik" to "sağ ol",
        "əlvida/hələlik" to "sağ ol",
        "hələlik / əlvida" to "hələlik",
        "hələlik / sağ ol" to "hələlik",
        "sağ ol / hələlik" to "sağ ol",
        "yaxşı / qaydasında" to "yaxşı",
        "pul kisəsi / cüzdan" to "pulqabı",
        "pul kisəsi / çanta" to "qadın çantası",
        "vanna otağı / hamam" to "hamam",
        "iş / peşə" to "iş",
        "bazar / market" to "market",
        "fincan / stəkan" to "fincan",
        "kiçik şəhər / qəsəbə" to "qəsəbə",
        "gödəkçə / pencək" to "gödəkçə",
        "tələbə / şagird" to "tələbə",
        "həkim / doktor" to "həkim",
        "böyük / iri" to "böyük",
        "kiçik / balaca" to "kiçik",
        "gülməli / şən" to "gülməli",
        "darıxmaq / buraxmaq" to "darıxmaq",
        "sağ olun / əlvida" to "sağ olun",
        "sağ olun / təşəkkür edirəm" to "təşəkkür edirəm",
        "təşəkkür / sağ ol" to "təşəkkür edirəm",
        "bağışlayın / üzr istəyirəm" to "bağışlayın",
        "bəli / hə" to "bəli",
        "xeyr / yox" to "xeyr",
        "oxumaq / çalışmaq" to "oxumaq",
        "səyahət / yolçuluq" to "səyahət",
        "foto / şəkil" to "foto",
        "arzu / xəyal" to "arzu",
        "hədəf / məqsəd" to "məqsəd",
        "bayram / tətil" to "bayram",
        "qəbz / çek" to "qəbz",
        "çek / qəbz" to "qəbz",
        "gündəlik / gündəm" to "gündəm",
        "erkən / tez" to "erkən",
        "isti / ilıq" to "isti",
        "temperatur / hərarət" to "temperatur",
        "dalan / dar küçə" to "dalan",
        "ləhcə / aksent" to "ləhcə",
        "incəlik / çalar" to "incəlik",
        "şərh / rəy" to "şərh",
        "xahiş / sorğu" to "xahiş",
        "rəssam / sənətçi" to "rəssam",
        "təhlükəsizlik / salamatlıq" to "təhlükəsizlik",
        "əyləncə / şənlik" to "əyləncə",
        "kredit / borc" to "kredit",
        "məktub / hərf" to "məktub",
        "hərf / məktub" to "hərf",
        "tarix / görüş" to "tarix",
        "oyun / matç" to "matç",
        "məlumat / data" to "məlumat",
        "səs / ton" to "səs",
        "hiss / duyğu" to "hiss"
    )

    // Words whose slash/semicolon entries represent genuinely DIFFERENT meanings (polysemy)
    // rather than mere synonyms, keyed by lowercase target word.
    private val polysemyEnAz: Map<String, List<String>> = mapOf(
        "light" to listOf("işıq", "yüngül", "açıq rəng"),
        "right" to listOf("sağ", "doğru", "hüquq"),
        "left" to listOf("sol", "tərk etdi"),
        "bank" to listOf("bank", "çay sahili"),
        "match" to listOf("matç", "kibrit", "uyğun gəlmək"),
        "ring" to listOf("üzük", "zəng"),
        "watch" to listOf("qol saatı", "izləmək"),
        "book" to listOf("kitab", "bron etmək"),
        "letter" to listOf("məktub", "hərf"),
        "spring" to listOf("yaz", "bulaq", "yay"),
        "park" to listOf("park", "maşını saxlamaq"),
        "fly" to listOf("uçmaq", "milçək"),
        "kind" to listOf("mehriban", "növ"),
        "fine" to listOf("yaxşı", "cərimə"),
        "date" to listOf("tarix", "görüş", "xurma"),
        "play" to listOf("oynamaq", "tamaşa", "çalmaq"),
        "room" to listOf("otaq", "boş yer"),
        "key" to listOf("açar", "əsas", "düymə"),
        "glasses" to listOf("eynək", "stəkanlar"),
        "glass" to listOf("stəkan", "şüşə"),
        "bill" to listOf("hesab", "qanun layihəsi"),
        "tip" to listOf("çaypulu", "məsləhət", "uc"),
        "cold" to listOf("soyuq", "soyuqdəymə"),
        "change" to listOf("dəyişmək", "xırda pul"),
        "close" to listOf("bağlamaq", "yaxın"),
        "fast" to listOf("sürətli", "oruc tutmaq"),
        "hard" to listOf("çətin", "sərt"),
        "free" to listOf("pulsuz", "azad"),
        "present" to listOf("hədiyyə", "indiki", "təqdim etmək"),
        "second" to listOf("saniyə", "ikinci"),
        "train" to listOf("qatar", "məşq etmək"),
        "cool" to listOf("sərin", "əla"),
        "fair" to listOf("ədalətli", "yarmarka"),
        "note" to listOf("qeyd", "əskinas", "not"),
        "star" to listOf("ulduz", "məşhur şəxs"),
        "sign" to listOf("işarə", "imzalamaq"),
        "rest" to listOf("dincəlmək", "qalan hissə"),
        "part" to listOf("hissə", "rol"),
        "point" to listOf("nöqtə", "göstərmək", "fikir"),
        "bar" to listOf("bar", "parça", "çubuq"),
        "arm" to listOf("qol", "silah"),
        "back" to listOf("bel", "geri"),
        "head" to listOf("baş", "rəhbər"),
        "well" to listOf("yaxşı", "quyu"),
        "break" to listOf("sındırmaq", "fasilə"),
        "fall" to listOf("düşmək", "payız"),
        "plant" to listOf("bitki", "zavod", "əkmək"),
        "mouse" to listOf("siçan", "kompüter siçanı"),
        "space" to listOf("kosmos", "boş yer"),
        "wave" to listOf("dalğa", "əl yelləmək"),
        "rock" to listOf("qaya", "rok musiqisi"),
        "bat" to listOf("yarasa", "beysbol çubuğu"),
        "jam" to listOf("mürəbbə", "tıxac"),
        "nail" to listOf("dırnaq", "mismar"),
        "tear" to listOf("göz yaşı", "cırmaq"),
        "tie" to listOf("qalstuk", "bağlamaq", "heç-heçə"),
        "can" to listOf("bacarmaq", "konserv qutusu"),
        "miss" to listOf("darıxmaq", "qaçırmaq", "xanım"),
        "lie" to listOf("yalan", "uzanmaq"),
        "mean" to listOf("məna vermək", "xəsis"),
        "order" to listOf("sifariş", "qayda", "əmr"),
        "check" to listOf("yoxlamaq", "hesab"),
        "card" to listOf("kart", "açıqca"),
        "coat" to listOf("palto", "qat"),
        "dress" to listOf("don", "geyinmək"),
        "show" to listOf("göstərmək", "tamaşa"),
        "work" to listOf("iş", "işləmək", "əsər"),
        "time" to listOf("vaxt", "dəfə"),
        "water" to listOf("su", "sulamaq"),
        "face" to listOf("üz", "üzləşmək"),
        "foot" to listOf("ayaq", "fut (ölçü)"),
        "run" to listOf("qaçmaq", "idarə etmək"),
        "call" to listOf("zəng etmək", "adlandırmaq"),
        "fire" to listOf("od", "işdən çıxarmaq"),
        "orange" to listOf("portağal", "narıncı"),
        "gift" to listOf("hədiyyə", "istedad"),
        "save" to listOf("saxlamaq", "qənaət etmək", "xilas etmək"),
        "store" to listOf("mağaza", "saxlamaq"),
        "trip" to listOf("səyahət", "büdrəmək"),
        "drive" to listOf("sürmək", "sürücülük gəzintisi"),
        "season" to listOf("fəsil", "ədviyyatlamaq"),
        "degree" to listOf("dərəcə", "diplom"),
        "charge" to listOf("enerji yığmaq", "ödəniş", "ittiham")
    )

    private val polysemyOtherLangsAz: Map<String, Map<String, List<String>>> = mapOf(
        "de" to mapOf(
            "bank" to listOf("bank", "skamya"),
            "schloss" to listOf("qala", "kilid"),
            "tor" to listOf("qapı", "qol (idman)"),
            "leiter" to listOf("rəhbər", "nərdivan"),
            "ton" to listOf("səs", "gil"),
            "blatt" to listOf("yarpaq", "vərəq"),
            "birne" to listOf("armud", "lampa"),
            "zug" to listOf("qatar", "yelçəkən"),
            "maus" to listOf("siçan", "kompüter siçanı"),
            "licht" to listOf("işıq", "açıq"),
            "schirm" to listOf("çətir", "ekran"),
            "steuer" to listOf("vergi", "sükan"),
            "gericht" to listOf("xörək", "məhkəmə"),
            "flügel" to listOf("qanad", "royal (piyano)")
        ),
        "ru" to mapOf(
            "ключ" to listOf("açar", "bulaq"),
            "лук" to listOf("soğan", "kaman"),
            "мир" to listOf("sülh", "dünya"),
            "свет" to listOf("işıq", "dünya"),
            "замок" to listOf("qala", "kilid"),
            "лист" to listOf("yarpaq", "vərəq"),
            "ручка" to listOf("qələm", "qapı dəstəyi"),
            "язык" to listOf("dil (danışıq)", "dil (orqan)"),
            "коса" to listOf("hörük", "dəryaz"),
            "брак" to listOf("nikah", "zay mal"),
            "пол" to listOf("döşəmə", "cins"),
            "кисть" to listOf("fırça", "bilək")
        ),
        "tr" to mapOf(
            "yüz" to listOf("üz", "100"),
            "yaz" to listOf("yay", "yazmaq"),
            "gül" to listOf("qızılgül", "gülmək"),
            "el" to listOf("əl", "yad"),
            "açık" to listOf("açıq", "işıqlı"),
            "sağ" to listOf("sağ", "diri"),
            "dil" to listOf("dil (danışıq)", "dil (orqan)"),
            "ekmek" to listOf("çörək", "əkmək"),
            "ben" to listOf("mən", "xal"),
            "çay" to listOf("çay (içki)", "çay (axar su)"),
            "düş" to listOf("yuxu", "düşmək"),
            "bin" to listOf("min (1000)", "minmək"),
            "kaz" to listOf("qaz (quş)", "qazmaq"),
            "kır" to listOf("çöl", "qırmaq")
        ),
        "es" to mapOf(
            "banco" to listOf("bank", "skamya"),
            "hoja" to listOf("yarpaq", "vərəq"),
            "planta" to listOf("bitki", "mərtəbə"),
            "vela" to listOf("şam", "yelkən"),
            "carta" to listOf("məktub", "menyu", "oyun kartı"),
            "tiempo" to listOf("vaxt", "hava"),
            "derecho" to listOf("sağ", "hüquq"),
            "luz" to listOf("işıq", "elektrik"),
            "llama" to listOf("alov", "lama (heyvan)"),
            "sobre" to listOf("zərf", "üstündə")
        ),
        "fr" to mapOf(
            "avocat" to listOf("vəkil", "avokado"),
            "vol" to listOf("uçuş", "oğurluq"),
            "orange" to listOf("portağal", "narıncı"),
            "livre" to listOf("kitab", "funt"),
            "temps" to listOf("vaxt", "hava"),
            "droit" to listOf("sağ", "hüquq"),
            "glace" to listOf("dondurma", "buz", "güzgü"),
            "tour" to listOf("qüllə", "tur / dövrə"),
            "carte" to listOf("xəritə", "kart", "menyu"),
            "souris" to listOf("siçan", "kompüter siçanı")
        ),
        "it" to mapOf(
            "pesca" to listOf("şaftalı", "balıqçılıq"),
            "tempo" to listOf("vaxt", "hava"),
            "piano" to listOf("piyano", "mərtəbə", "sakit"),
            "carta" to listOf("kağız", "kart", "xəritə"),
            "camera" to listOf("otaq", "kamera"),
            "rete" to listOf("şəbəkə", "tor"),
            "leggero" to listOf("yüngül", "zəif")
        ),
        "el" to mapOf(
            "φως" to listOf("işıq", "elektrik"),
            "χρόνος" to listOf("vaxt", "il"),
            "κλειδί" to listOf("açar", "əsas"),
            "γλώσσα" to listOf("dil (danışıq)", "dil (orqan)"),
            "φύλλο" to listOf("yarpaq", "vərəq"),
            "κάρτα" to listOf("kart", "açıqca")
        ),
        "ar" to mapOf(
            "عين" to listOf("göz", "bulaq"),
            "ساعة" to listOf("saat", "vaxt"),
            "يد" to listOf("əl", "dəstək"),
            "بيت" to listOf("ev", "şeir beyti"),
            "نور" to listOf("işıq", "nur")
        )
    )

    private val synonymOnlyWords = setOf(
        "hello", "goodbye", "please", "thank you", "sorry", "excuse me", "fine", "yes", "no",
        "wallet", "purse", "bathroom", "jacket", "job", "market", "cup", "town", "student",
        "doctor", "big", "small", "happy", "glad", "study", "travel", "photo", "goal", "holiday",
        "receipt", "agenda", "early", "warm", "temperature", "alley", "accent", "nuance", "comment"
    )

    private fun stripArabicDiacritics(s: String): String =
        s.replace(Regex("[\u064B-\u065F\u0670]"), "").trim()

    fun primaryMeaning(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return raw
        val lower = trimmed.lowercase()
        preferredSingleAz[lower]?.let { return it }

        // Remove parenthetical clutter only when it duplicates an obvious short gloss like "may (ay adı)"
        val cleaned = trimmed
            .replace(Regex("\\s*\\(ay adı\\)\\s*", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s*\\(qız adı qarşısında müraciət forması\\)\\s*", RegexOption.IGNORE_CASE), "")
            .trim()

        // Split on "/" or ";" and take the first crisp natural meaning
        val parts = cleaned.split("/", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val first = parts.firstOrNull() ?: cleaned
        // Preserve capitalization of original when applicable
        return if (trimmed.firstOrNull()?.isUpperCase() == true && first.firstOrNull()?.isLowerCase() == true) {
            first.replaceFirstChar { it.uppercase() }
        } else {
            first
        }
    }

    fun secondaryLabelPrefix(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> "Digər mənası:"
        UiLanguage.EN -> "Also means:"
        UiLanguage.RU -> "Другое значение:"
        UiLanguage.DE -> "Auch:"
        UiLanguage.TR -> "Diğer anlamı:"
        UiLanguage.FR -> "Autre sens :"
        UiLanguage.ES -> "Otro significado:"
        UiLanguage.IT -> "Altro significato:"
    }

    /**
     * Returns clean primary display meaning and an optional secondary-meaning note
     * when the target word is polysemous (e.g., "light" -> primary "işıq", note "Digər mənası: yüngül").
     */
    fun format(
        rawTranslation: String,
        targetWord: String = "",
        learningLanguage: LearningLanguage = LearningLanguage.EN,
        uiLanguage: UiLanguage = UiLanguage.AZ
    ): CleanMeaningDisplay {
        val primary = primaryMeaning(rawTranslation)
        val normWord = when (learningLanguage) {
            LearningLanguage.AR -> stripArabicDiacritics(targetWord.lowercase())
            else -> targetWord.trim().lowercase()
                .removePrefix("der ").removePrefix("die ").removePrefix("das ")
                .removePrefix("el ").removePrefix("la ").removePrefix("le ")
                .removePrefix("il ").removePrefix("lo ")
                .trim()
        }

        // 1. Check curated polysemy dictionary first (gives clean accurate alternate senses)
        val curatedSenses: List<String>? = if (learningLanguage == LearningLanguage.EN) {
            polysemyEnAz[normWord]
        } else {
            polysemyOtherLangsAz[learningLanguage.code]?.get(normWord)
                ?: polysemyEnAz[normWord]
        }

        if (curatedSenses != null && curatedSenses.size >= 2) {
            // Only show AZ curated alternate senses for AZ/TR UI so EN/RU/DE users don't get mixed languages
            if (uiLanguage == UiLanguage.AZ || uiLanguage == UiLanguage.TR) {
                val primaryLower = primary.lowercase()
                val others = curatedSenses.filter { s ->
                    val sl = s.lowercase()
                    sl != primaryLower && !primaryLower.contains(sl) && !sl.contains(primaryLower)
                }
                if (others.isNotEmpty()) {
                    return CleanMeaningDisplay(
                        primary = primary,
                        secondaryNote = "${secondaryLabelPrefix(uiLanguage)} ${others.joinToString(", ")}"
                    )
                }
            }
        }

        // 2. If not in curated synonym-only list and raw translation contains genuinely distinct ";" senses
        if (normWord !in synonymOnlyWords && rawTranslation.contains(";")) {
            val distinct = rawTranslation.split(";")
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals(primary, ignoreCase = true) }
                .distinct()
            if (distinct.isNotEmpty()) {
                return CleanMeaningDisplay(
                    primary = primary,
                    secondaryNote = "${secondaryLabelPrefix(uiLanguage)} ${distinct.take(2).joinToString(", ")}"
                )
            }
        }

        return CleanMeaningDisplay(primary = primary, secondaryNote = null)
    }
}
