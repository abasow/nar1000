package com.example.data.content

/**
 * Complete Modern Greek (Ελληνικά) 24-letter alphabet and essential reading rules
 * with accurate IPA transcriptions, vowel/consonant classification, and authentic examples.
 */
object GreekAlphabetData {

    val letters: List<AlphabetLetterInfo> = listOf(
        AlphabetLetterInfo("Α", "Α", "α", "alfa", "/ˈalfa/", "[Sa] - sait", true, "Azərbaycan dilindəki «a» səsinə yaxındır.", listOf(
            PhoneticExample("αγάπη", "sevgi", "❤️", "α", "/aˈɣapi/"),
            PhoneticExample("αεροπλάνο", "təyyarə", "✈️", "α", "/aeroˈplano/")
        )),
        AlphabetLetterInfo("Β", "Β", "β", "vita", "/ˈvita/", "[Sam] - samit", false, "Müasir yunan dilində həmişə «v» kimi oxunur («b» deyil!).", listOf(
            PhoneticExample("βιβλίο", "kitab", "📘", "β", "/viˈvlio/"),
            PhoneticExample("βροχή", "yağış", "🌧️", "β", "/vroˈçi/")
        )),
        AlphabetLetterInfo("Γ", "Γ", "γ", "qama", "/ˈɣama/", "[Sam] - samit", false, "a/o/u qarşısında yumşaq «ğ» (/ɣ/), e/i qarşısında isə «y» (/ʝ/) kimi oxunur.", listOf(
            PhoneticExample("γάλα", "süd", "🥛", "γ", "/ˈɣala/"),
            PhoneticExample("γεια", "salam", "👋", "γ", "/ʝa/")
        )),
        AlphabetLetterInfo("Δ", "Δ", "δ", "delta", "/ˈðelta/", "[Sam] - samit", false, "İngilis «th» (this) kimi yumşaq dişarası /ð/ səsidir.", listOf(
            PhoneticExample("δάσος", "meşə", "🌲", "δ", "/ˈðasos/"),
            PhoneticExample("δρόμος", "yol", "🛣️", "δ", "/ˈðromos/")
        )),
        AlphabetLetterInfo("Ε", "Ε", "ε", "epsilon", "/ˈepsilon/", "[Sa] - sait", true, "Qısa və aydın «e» səsi verir.", listOf(
            PhoneticExample("ελλάδα", "Yunanıstan", "🇬🇷", "ε", "/eˈlaða/"),
            PhoneticExample("ένα", "bir", "1️⃣", "έ", "/ˈena/")
        )),
        AlphabetLetterInfo("Ζ", "Ζ", "ζ", "zita", "/ˈzita/", "[Sam] - samit", false, "Azərbaycan dilindəki «z» səsidir.", listOf(
            PhoneticExample("ζωή", "həyat", "🌱", "ζ", "/zoˈi/"),
            PhoneticExample("ζεστός", "isti", "🔥", "ζ", "/zeˈstos/")
        )),
        AlphabetLetterInfo("Η", "Η", "η", "ita", "/ˈita/", "[Sa] - sait", true, "Müasir yunan dilində həmişə «i» kimi oxunur.", listOf(
            PhoneticExample("ήλιος", "günəş", "☀️", "ή", "/ˈiʎos/"),
            PhoneticExample("ημέρα", "gün", "📅", "η", "/iˈmera/")
        )),
        AlphabetLetterInfo("Θ", "Θ", "θ", "tita", "/ˈθita/", "[Sam] - samit", false, "İngilis «th» (think) kimi kar dişarası /θ/ səsidir.", listOf(
            PhoneticExample("θάλασσα", "dəniz", "🌊", "θ", "/ˈθalasa/"),
            PhoneticExample("θέλω", "istəyirəm", "✨", "θ", "/ˈθelo/")
        )),
        AlphabetLetterInfo("Ι", "Ι", "ι", "iota", "/ˈʝota/", "[Sa] - sait", true, "Aydın «i» səsidir; vurğulu saitdən sonra qısa /j/ kimi birləşə bilər.", listOf(
            PhoneticExample("ιδέα", "fikir", "💡", "ι", "/iˈðea/"),
            PhoneticExample("ιστορία", "tarix", "📜", "ι", "/istoˈria/")
        )),
        AlphabetLetterInfo("Κ", "Κ", "κ", "kapa", "/ˈkapa/", "[Sam] - samit", false, "«k» kimi oxunur; e/i qarşısında bir qədər yumşaq tələffüz olunur.", listOf(
            PhoneticExample("καφές", "qəhvə", "☕", "κ", "/kaˈfes/"),
            PhoneticExample("καλημέρα", "sabahın xeyir", "🌅", "κ", "/kaliˈmera/")
        )),
        AlphabetLetterInfo("Λ", "Λ", "λ", "lambda", "/ˈlamða/", "[Sam] - samit", false, "Azərbaycan dilindəki «l» səsinə uyğundur.", listOf(
            PhoneticExample("λεμόνι", "limon", "🍋", "λ", "/leˈmoni/"),
            PhoneticExample("λουλούδι", "gül", "🌸", "λ", "/luˈluði/")
        )),
        AlphabetLetterInfo("Μ", "Μ", "μ", "mi", "/mi/", "[Sam] - samit", false, "«m» səsidir; «μπ» birləşməsi isə «b» (/b/) kimi oxunur.", listOf(
            PhoneticExample("μήλο", "alma", "🍎", "μ", "/ˈmilo/"),
            PhoneticExample("μητέρα", "ana", "👩", "μ", "/miˈtera/")
        )),
        AlphabetLetterInfo("Ν", "Ν", "ν", "ni", "/ni/", "[Sam] - samit", false, "«n» səsidir; «ντ» birləşməsi «d» (/d/) səsi verir.", listOf(
            PhoneticExample("νερό", "su", "💧", "ν", "/neˈro/"),
            PhoneticExample("νύχτα", "gecə", "🌙", "ν", "/ˈnixta/")
        )),
        AlphabetLetterInfo("Ξ", "Ξ", "ξ", "ksi", "/ksi/", "[Sam] - samit", false, "Həmişə «ks» birləşməsi kimi oxunur.", listOf(
            PhoneticExample("ξένος", "xarici / qonaq", "🧳", "ξ", "/ˈksenos/"),
            PhoneticExample("ξίδι", "sirkə", "🫙", "ξ", "/ˈksiði/")
        )),
        AlphabetLetterInfo("Ο", "Ο", "ο", "omikron", "/ˈomikron/", "[Sa] - sait", true, "Qısa və dəqiq «o» səsi verir.", listOf(
            PhoneticExample("όνομα", "ad", "🪪", "ό", "/ˈonoma/"),
            PhoneticExample("ουρανός", "göy üzü", "☁️", "ο", "/uraˈnos/")
        )),
        AlphabetLetterInfo("Π", "Π", "π", "pi", "/pi/", "[Sam] - samit", false, "«p» səsi kimi tələffüz olunur.", listOf(
            PhoneticExample("πόλη", "şəhər", "🏙️", "π", "/ˈpoli/"),
            PhoneticExample("παρακαλώ", "zəhmət olmasa", "🙏", "π", "/parakaˈlo/")
        )),
        AlphabetLetterInfo("Ρ", "Ρ", "ρ", "ro", "/ro/", "[Sam] - samit", false, "Titrək «r» səsidir, Azərbaycan dilindəki «r» kimidir.", listOf(
            PhoneticExample("ρόλο", "rol", "🎭", "ρ", "/ˈrolo/"),
            PhoneticExample("ρολόι", "saat", "⌚", "ρ", "/roˈloi/")
        )),
        AlphabetLetterInfo("Σ", "Σ", "σ/ς", "siqma", "/ˈsiɣma/", "[Sam] - samit", false, "«s» səsidir. Sözün sonunda «ς», ortasında və əvvəlində «σ» yazılır!", listOf(
            PhoneticExample("σπίτι", "ev", "🏠", "σ", "/ˈspiti/"),
            PhoneticExample("φίλος", "dost", "🤝", "ς", "/ˈfilos/")
        )),
        AlphabetLetterInfo("Τ", "Τ", "τ", "taf", "/taf/", "[Sam] - samit", false, "Aydın «t» səsi verir.", listOf(
            PhoneticExample("τραπέζι", "masa", "🪑", "τ", "/traˈpezi/"),
            PhoneticExample("τσάι", "çay", "🍵", "τ", "/ˈtsai/")
        )),
        AlphabetLetterInfo("Υ", "Υ", "υ", "ipsilon", "/ˈipsilon/", "[Sa] - sait", true, "Tək işləndikdə «i» kimi oxunur; αυ / ευ birləşmələrində «f» və ya «v» olur.", listOf(
            PhoneticExample("υγεία", "sağlamlıq", "💚", "υ", "/iˈʝia/"),
            PhoneticExample("ύπνος", "yuxu", "😴", "ύ", "/ˈipnos/")
        )),
        AlphabetLetterInfo("Φ", "Φ", "φ", "fi", "/fi/", "[Sam] - samit", false, "Azərbaycan dilindəki «f» səsidir.", listOf(
            PhoneticExample("φαγητό", "yemək", "🍽️", "φ", "/faʝiˈto/"),
            PhoneticExample("φως", "işıq", "💡", "φ", "/fos/")
        )),
        AlphabetLetterInfo("Χ", "Χ", "χ", "xi", "/çi/", "[Sam] - samit", false, "a/o/u qarşısında «x» (/x/), e/i qarşısında isə yumşaq «h/ç» (/ç/) səsi verir.", listOf(
            PhoneticExample("χαρά", "sevinc", "😊", "χ", "/xaˈra/"),
            PhoneticExample("χέρι", "əl", "✋", "χ", "/ˈçeri/")
        )),
        AlphabetLetterInfo("Ψ", "Ψ", "ψ", "psi", "/psi/", "[Sam] - samit", false, "Həmişə «ps» kimi tələffüz olunur.", listOf(
            PhoneticExample("ψωμί", "çörək", "🍞", "ψ", "/psoˈmi/"),
            PhoneticExample("ψάρι", "balıq", "🐟", "ψ", "/ˈpsari/")
        )),
        AlphabetLetterInfo("Ω", "Ω", "ω", "omeqa", "/oˈmeɣa/", "[Sa] - sait", true, "Müasir yunan dilində «ο» kimi sadə «o» səsi verir.", listOf(
            PhoneticExample("ώρα", "saat / vaxt", "🕒", "ώ", "/ˈora/"),
            PhoneticExample("ωραίος", "gözəl", "🌟", "ω", "/oˈreos/")
        ))
    )

    val ruleGroups: List<PhoneticRuleGroup> = listOf(
        PhoneticRuleGroup(
            key = "Sait Birləşmələri",
            label = "Sait Birləşmələri",
            rules = listOf(
                PhoneticRuleItem(
                    id = "el_r_ai",
                    groupKey = "Sait Birləşmələri",
                    ipa = "/e/",
                    titleAz = "αι → «e»",
                    explanationAz = "«α» və «ι» yan-yana gəldikdə tək «e» səsi kimi oxunur.",
                    examples = listOf(
                        PhoneticExample("και", "və", "➕", "αι", "/ce/"),
                        PhoneticExample("παιδί", "uşaq", "🧒", "αι", "/peˈði/")
                    )
                ),
                PhoneticRuleItem(
                    id = "el_r_ei_oi",
                    groupKey = "Sait Birləşmələri",
                    ipa = "/i/",
                    titleAz = "ει, οι, υι → «i»",
                    explanationAz = "Yunan dilində η, ι, υ ilə yanaşı ει, οι, υι birləşmələrinin hamısı «i» kimi tələffüz edilir.",
                    examples = listOf(
                        PhoneticExample("είμαι", "mənəm", "👤", "ει", "/ˈime/"),
                        PhoneticExample("οικογένεια", "ailə", "👨‍👩‍👧", "οι", "/ikoˈʝenia/")
                    )
                ),
                PhoneticRuleItem(
                    id = "el_r_ou",
                    groupKey = "Sait Birləşmələri",
                    ipa = "/u/",
                    titleAz = "ου → «u»",
                    explanationAz = "Yunan əlifbasında tək «u» hərfi yoxdur — «ου» birləşməsi həmişə «u» verir.",
                    examples = listOf(
                        PhoneticExample("πού", "harada", "📍", "ού", "/pu/"),
                        PhoneticExample("μουσική", "musiqi", "🎵", "ου", "/musiˈci/")
                    )
                ),
                PhoneticRuleItem(
                    id = "el_r_av_ev",
                    groupKey = "Sait Birləşmələri",
                    ipa = "/av, af | ev, ef/",
                    titleAz = "αυ və ευ → «av/af», «ev/ef»",
                    explanationAz = "Sait və cingiltili samitdən əvvəl «av / ev», kar samitdən (κ, π, τ, φ, θ, χ, σ, ξ, ψ) əvvəl isə «af / ef» oxunur.",
                    examples = listOf(
                        PhoneticExample("αυτοκίνητο", "avtomobil", "🚗", "αυ", "/aftoˈcinito/"),
                        PhoneticExample("ευχαριστώ", "təşəkkür edirəm", "🙏", "ευ", "/efxariˈsto/"),
                        PhoneticExample("αύριο", "sabah", "🌅", "αύ", "/ˈavrio/")
                    )
                )
            )
        ),
        PhoneticRuleGroup(
            key = "Samit Birləşmələri",
            label = "Samit Birləşmələri",
            rules = listOf(
                PhoneticRuleItem(
                    id = "el_r_mp",
                    groupKey = "Samit Birləşmələri",
                    ipa = "/b, mb/",
                    titleAz = "μπ → «b» / «mb»",
                    explanationAz = "Sözün əvvəlində «b» (/b/), söz ortasında isə adətən «mb» və ya «b» kimi oxunur.",
                    examples = listOf(
                        PhoneticExample("μπάλα", "top", "⚽", "μπ", "/ˈbala/"),
                        PhoneticExample("μπαμπάς", "ata", "👨", "μπ", "/baˈbas/")
                    )
                ),
                PhoneticRuleItem(
                    id = "el_r_nt",
                    groupKey = "Samit Birləşmələri",
                    ipa = "/d, nd/",
                    titleAz = "ντ → «d» / «nd»",
                    explanationAz = "Sözün əvvəlində «d» (/d/), ortasında «nd» və ya «d» səsi verir.",
                    examples = listOf(
                        PhoneticExample("ντομάτα", "pomidor", "🍅", "ντ", "/doˈmata/"),
                        PhoneticExample("αντίο", "sağ ol", "👋", "ντ", "/aˈdio/")
                    )
                ),
                PhoneticRuleItem(
                    id = "el_r_gk",
                    groupKey = "Samit Birləşmələri",
                    ipa = "/ɡ, ŋɡ/",
                    titleAz = "γκ / γγ → «q» / «nq»",
                    explanationAz = "«γκ» söz əvvəlində «ɡ» (Azərbaycan «q/g»), söz ortasında «γγ» və «γκ» isə «nq» kimi tələffüz olunur.",
                    examples = listOf(
                        PhoneticExample("γκρι", "boz", "🩶", "γκ", "/ɡri/"),
                        PhoneticExample("Αγγλία", "İngiltərə", "🇬🇧", "γγ", "/aˈɡlia/")
                    )
                )
            )
        ),
        PhoneticRuleGroup(
            key = "Vurğu və Yazılış",
            label = "Vurğu və Yazılış",
            rules = listOf(
                PhoneticRuleItem(
                    id = "el_r_tonos",
                    groupKey = "Vurğu və Yazılış",
                    ipa = "/ˈ/",
                    titleAz = "Τόνος (´) — Vurğu İşarəsi",
                    explanationAz = "İki və daha çox hecalı hər bir yunan sözündə vurğulu saitin üzərində (ά, έ, ή, ί, ό, ύ, ώ) işarəsi qoyulur.",
                    examples = listOf(
                        PhoneticExample("καλημέρα", "sabahın xeyir", "🌅", "έ", "/kaliˈmera/"),
                        PhoneticExample("ευχαριστώ", "təşəkkür", "🙏", "ώ", "/efxariˈsto/")
                    )
                ),
                PhoneticRuleItem(
                    id = "el_r_sigma",
                    groupKey = "Vurğu və Yazılış",
                    ipa = "/s/",
                    titleAz = "Sonluq Siqma (σ vs ς)",
                    explanationAz = "Sözün əvvəlində və ortasında «σ», sözün lap sonunda isə həmişə «ς» yazılır.",
                    examples = listOf(
                        PhoneticExample("σχολείο", "məktəb", "🏫", "σ", "/sxoˈlio/"),
                        PhoneticExample("άνθρωπος", "insan", "🧑", "ς", "/ˈanθropos/")
                    )
                )
            )
        )
    )
}
