package com.example.core

import com.example.i18n.LearningLanguage

/**
 * Formats accurate, language-appropriate pronunciation guides:
 * - Latin-script languages with established phonetic transcription (EN, DE, FR, ES, IT, TR):
 *   clean, normalized single-slash standard IPA (e.g. "/ˈfæməli/", "/həˈloʊ/", "/əˈɡriː/", "/abˈla/").
 * - Non-Latin scripts (RU, EL, AR):
 *   clean, readable Latin transliteration (e.g. "Privet!", "Kalimera", "Marhaban").
 */
object ReadablePronunciation {

    fun format(
        targetText: String,
        ipa: String = "",
        language: LearningLanguage
    ): String {
        val text = targetText.trim()
        return when (language) {
            LearningLanguage.RU -> {
                if (text.isBlank()) "" else transliterateRussian(text)
            }
            LearningLanguage.EL -> {
                if (text.isBlank()) "" else transliterateGreek(text)
            }
            LearningLanguage.AR -> {
                if (text.isBlank()) "" else transliterateArabic(text, ipa)
            }
            LearningLanguage.IT -> {
                if (text.isBlank()) ""
                else formatCleanIpa(ipa, language).ifBlank { italianFallbackIpa(text) }
            }
            LearningLanguage.FR -> {
                if (text.isBlank()) ""
                else formatCleanIpa(ipa, language).ifBlank { frenchFallbackIpa(text) }
            }
            LearningLanguage.EN,
            LearningLanguage.DE,
            LearningLanguage.ES,
            LearningLanguage.TR -> formatCleanIpa(ipa, language)
        }.trim()
    }

    private val nonArticleGermanWords = setOf(
        "ich", "du", "er", "sie", "es", "wir", "ihr", "man", "sich",
        "mich", "dich", "uns", "euch", "ihm", "ihn", "mir", "dir", "ihnen",
        "mein", "dein", "sein", "unser", "euer",
        "ja", "nein", "doch", "aber", "denn", "weil", "wenn", "als", "ob", "dass",
        "habe", "hast", "hat", "haben", "bin", "bist", "ist", "sind", "war",
        "kann", "will", "muss", "soll", "darf", "mag", "geht", "komme", "mach",
        "bitte", "danke", "hallo", "tschüss", "servus", "moin",
        "und", "oder", "was", "wer", "wie", "wo", "wann", "warum",
        "zu", "ein", "eine", "der", "die", "das", "kein", "keine", "nicht",
        "auch", "noch", "schon", "nur", "sehr", "ganz", "fast", "etwa", "wohl",
        "hier", "dort", "da", "so", "dann", "mal", "gut", "neu", "alt", "klar",
        "von", "mit", "auf", "aus", "bei", "nach", "vor", "über", "unter",
        "für", "bis", "durch", "gegen", "ohne", "um", "seit", "ab", "pro", "per",
        "viel", "viele", "alle", "alles", "nichts", "etwas", "nie", "immer", "oft",
        "heute", "morgen", "gestern", "jetzt", "bald", "später", "wieder",
        "los", "weg", "raus", "rein", "hoch", "runter", "zurück", "zusammen",
        "allein", "gern", "gerne", "leider", "sicher", "richtig", "falsch",
        "groß", "klein", "lang", "kurz", "schnell", "warm", "kalt", "hell", "dunkel",
        "frei", "voll", "leer", "schwer", "leicht", "stark", "schwach", "wichtig", "fertig"
    )

    /**
     * Unified article/gender extractor used across Topic Hubs, Flashcards, and the Dictionary
     * so DE, EL, ES, IT, and FR consistently show definite articles everywhere.
     */
    fun resolveForms(
        word: String,
        forms: String,
        usageNote: String,
        language: LearningLanguage
    ): String = forms.ifBlank {
        when (language) {
            LearningLanguage.EL -> extractGreekFormsFromNote(word, usageNote)
            LearningLanguage.ES -> extractSpanishFormsFromNote(word, usageNote)
            LearningLanguage.IT -> extractItalianFormsFromNote(word, usageNote)
            LearningLanguage.FR -> extractFrenchFormsFromNote(word, usageNote)
            else -> ""
        }
    }

    /**
     * Extracts canonical article/gender metadata from Greek pack usageNote entries
     * (e.g. "A1 · η οικογένεια; ΟΙ = /i/." -> "η (feminine)").
     */
    fun extractGreekFormsFromNote(word: String, usageNote: String): String {
        val cleanWord = word.trim()
        val note = usageNote.trim()
        if (cleanWord.isBlank() || note.isBlank()) return ""
        val escaped = Regex.escape(cleanWord)
        val m = Regex("[·•]\\s*(ο/η|ο|η|το|τα)\\s+$escaped(?:\\b|[.,;()\\s]|$)", RegexOption.IGNORE_CASE)
            .find(note) ?: return ""
        return when (m.groupValues[1].lowercase()) {
            "ο" -> "ο (masculine)"
            "η" -> "η (feminine)"
            "ο/η" -> "ο (masculine/feminine)"
            "το" -> "το (neuter)"
            "τα" -> "τα (plural)"
            else -> ""
        }
    }

    /**
     * Extracts canonical article/gender metadata from Spanish pack usageNote entries
     * (e.g. "A1 · la familia (qadın cinsi)." -> "la (feminine)",
     *  "A1 · el agua (qadın cinsi, lakin təkdə 'el'!)." -> "el (feminine)").
     */
    fun extractSpanishFormsFromNote(word: String, usageNote: String): String {
        val cleanWord = word.trim()
        val note = usageNote.trim()
        if (cleanWord.isBlank() || note.isBlank()) return ""
        val escaped = Regex.escape(cleanWord)
        val m = Regex("[·•]\\s*(el|la|los|las)\\s+$escaped(?:\\b|[.,;()\\s]|$)", RegexOption.IGNORE_CASE)
            .find(note) ?: return ""
        val art = m.groupValues[1].lowercase()
        val noteLower = note.lowercase()
        val gender = when {
            art == "los" || art == "las" -> "plural"
            "qadın" in noteLower && "tək kişi" !in noteLower -> "feminine"
            "kişi" in noteLower -> "masculine"
            art == "la" -> "feminine"
            else -> "masculine"
        }
        return "$art ($gender)"
    }

    /**
     * Extracts canonical article/gender metadata from Italian pack usageNote entries
     * (e.g. "A1 · Qadın cinsi (la famiglia)." -> "la (feminine)",
     *  "A1 · Qadın cinsi (l'acqua)." -> "l' (feminine)",
     *  "A2 · Artikl: lo zio, gli zii." -> "lo (masculine)",
     *  "A1 · Qadın cinsi. Səmimi: mamma." -> "la (feminine)").
     */
    fun extractItalianFormsFromNote(word: String, usageNote: String): String {
        val cleanWord = word.trim()
        val note = usageNote.trim()
        if (cleanWord.isBlank() || note.isBlank()) return ""
        val escaped = Regex.escape(cleanWord)
        val noteLower = note.lowercase()
        val explicit = Regex("(?:\\(|artikl:\\s*|\\s)(il|lo|la|i|gli|le)\\s+$escaped(?:\\b|[.,;()\\s]|$)", RegexOption.IGNORE_CASE)
            .find(note)
        val explicitElided = Regex("(?:\\(|artikl:\\s*|\\s)(l')$escaped(?:\\b|[.,;()\\s]|$)", RegexOption.IGNORE_CASE)
            .find(note)
        val art = when {
            explicitElided != null -> "l'"
            explicit != null -> explicit.groupValues[1].lowercase()
            "qadın cins" in noteLower -> {
                if (cleanWord.first().lowercaseChar() in "aeiouàèéìòù") "l'" else "la"
            }
            "kişi cins" in noteLower -> {
                val wl = cleanWord.lowercase()
                val first = wl.first()
                when {
                    first in "aeiouàèéìòù" -> "l'"
                    wl.startsWith("z") || wl.startsWith("gn") || wl.startsWith("ps") ||
                        wl.startsWith("pn") || wl.startsWith("x") || wl.startsWith("y") ||
                        (wl.startsWith("s") && wl.length > 1 && wl[1] !in "aeiouàèéìòù") -> "lo"
                    else -> "il"
                }
            }
            else -> return ""
        }
        val gender = when {
            art == "i" || art == "gli" || art == "le" -> "plural"
            "qadın cins" in noteLower -> "feminine"
            "kişi cins" in noteLower -> "masculine"
            art == "la" -> "feminine"
            else -> "masculine"
        }
        return "$art ($gender)"
    }

    private val frenchAspiratedHWords = setOf(
        "hache", "hachette", "hachis", "hachoir", "haha", "haie", "haine", "hall", "halle",
        "halo", "halte", "halètement", "hamac", "hamburger", "hameau", "hammam", "hamster",
        "hanche", "handicap", "hangar", "hantise", "haras", "harcèlement", "hareng", "haricot",
        "harnais", "hasard", "hasch", "hausse", "haut", "haut-parleur", "hautbois", "hauteur",
        "havre", "hawaïen", "haïtien", "henné", "henry", "hernie", "hibou", "hic", "highlander",
        "hindi", "hindou", "hippie", "hit", "hit-parade", "hiérarchie", "hobby", "hochet",
        "hockey", "holocauste", "homard", "homo", "hongrois", "honte", "hoquet", "hors-jeu",
        "hors-la-loi", "hotline", "hotte", "houle", "houlette", "houmous", "hourra", "house",
        "houx", "hublot", "huis", "huit", "huitième", "hurlement", "hurricane", "hutte", "hyène",
        "hâte", "hébétement", "hélas", "hérisson", "héros"
    )

    private val frenchNonElidingPrefixes = setOf("yoga", "yaourt", "yacht", "onze", "ouate", "oui")

    private val frenchPluralOnlyNouns = setOf(
        "affaires", "lunettes", "ciseaux", "menottes", "fiançailles", "funérailles", "ténèbres",
        "mathématiques", "mœurs", "vivres", "dépens", "vacances", "archives", "frais",
        "honoraires", "environs", "entrailles", "décombres", "condoléances", "intempéries",
        "représailles", "pourparlers", "paroles", "chips", "économies"
    )

    private fun frenchTakesElision(wordLower: String): Boolean {
        if (wordLower.isEmpty()) return false
        if (wordLower in frenchNonElidingPrefixes || wordLower in frenchAspiratedHWords) return false
        val first = wordLower[0]
        if (first in "aeiouyàâäéèêëîïôöùûüœæ") return true
        return first == 'h'
    }

    /**
     * Extracts canonical definite article/gender metadata from French pack usageNote entries
     * (e.g. "A1 · la famille (qadın cinsi)." -> "la (feminine)",
     *  "A1 · le frère (kişi cinsi)." -> "le (masculine)",
     *  "A1 · l'école (qadın cinsi)." -> "l' (feminine)",
     *  "kişi cinsi (le/un) · Kaikki/Wiktionary · isim" -> "le (masculine)").
     * Skips adjective form notes such as "A1 · Qadın cinsi: blanche.".
     */
    fun extractFrenchFormsFromNote(word: String, usageNote: String): String {
        val cleanWord = word.trim()
        val note = usageNote.trim()
        if (cleanWord.isBlank() || note.isBlank()) return ""
        val wordLower = cleanWord.lowercase()
        val noteLower = note.lowercase()

        // Guard against adjective notes like "A1 · Qadın cinsi: blanche." or "Hər iki cinsdə dəyişmir."
        if ("qadın cinsi:" in noteLower || "kişi cinsi:" in noteLower ||
            "hər iki cinsdə" in noteLower || "cinsə görə dəyişmir" in noteLower ||
            "· sifət" in noteLower || "· fel" in noteLower || "· feil" in noteLower ||
            "· zərf" in noteLower
        ) return ""
        if (wordLower in frenchPluralOnlyNouns) return "les (plural)"

        val escaped = Regex.escape(cleanWord)
        val explicit = Regex("[·•]\\s*(le|la|les)\\s+$escaped(?:\\b|[.,;()\\s]|$)", RegexOption.IGNORE_CASE)
            .find(note)
        val explicitElided = Regex("[·•]\\s*(l')$escaped(?:\\b|[.,;()\\s]|$)", RegexOption.IGNORE_CASE)
            .find(note)
        val explicitIndef = Regex("[·•]\\s*(un|une|un/une)\\s+$escaped(?:\\b|[.,;()\\s]|$)", RegexOption.IGNORE_CASE)
            .find(note)

        val isBoth = "kişi/qadın" in noteLower || "hər iki" in noteLower ||
            explicitIndef?.groupValues?.get(1)?.equals("un/une", ignoreCase = true) == true
        val isFem = !isBoth && ("qadın cins" in noteLower ||
            explicit?.groupValues?.get(1)?.equals("la", ignoreCase = true) == true ||
            explicitIndef?.groupValues?.get(1)?.equals("une", ignoreCase = true) == true)
        val isMasc = !isBoth && !isFem && ("kişi cins" in noteLower ||
            explicit?.groupValues?.get(1)?.equals("le", ignoreCase = true) == true ||
            explicitIndef?.groupValues?.get(1)?.equals("un", ignoreCase = true) == true)

        if (explicitElided == null && explicit == null && !isBoth && !isFem && !isMasc) return ""

        val art = when {
            explicitElided != null -> "l'"
            explicit != null -> explicit.groupValues[1].lowercase()
            frenchTakesElision(wordLower) -> "l'"
            isFem -> "la"
            else -> "le"
        }
        val gender = when {
            art == "les" -> "plural"
            isBoth -> "masculine/feminine"
            isFem -> "feminine"
            else -> "masculine"
        }
        return "$art ($gender)"
    }

    /**
     * Prepends the definite article when available in [forms]:
     * - German (DE): der / die / das (e.g. "die (feminine)" + "Mutter" -> "die Mutter")
     * - Greek (EL): ο / η / το / τα (e.g. "η (feminine)" + "μητέρα" -> "η μητέρα")
     * - Spanish (ES): el / la / los / las (e.g. "la (feminine)" + "familia" -> "la familia")
     * - Italian (IT): il / lo / la / l' / i / gli / le (e.g. "l' (feminine)" + "acqua" -> "l'acqua")
     * - French (FR): le / la / l' / les (e.g. "la (feminine)" + "famille" -> "la famille")
     */
    fun formatDisplayWithArticle(
        targetText: String,
        forms: String = "",
        language: LearningLanguage
    ): String {
        val word = targetText.trim()
        if (word.isBlank()) return ""
        if (word.contains(' ')) return word
        val lower = word.lowercase()
        val formsLower = forms.trim().lowercase()
        return when (language) {
            LearningLanguage.DE -> {
                if (lower in nonArticleGermanWords) return word
                if (lower.startsWith("der ") || lower.startsWith("die ") || lower.startsWith("das ")) return word
                val article = when {
                    formsLower.startsWith("der ") || formsLower == "der" || "masculine" in formsLower -> "der"
                    formsLower.startsWith("die ") || formsLower == "die" || "feminine" in formsLower -> "die"
                    formsLower.startsWith("das ") || formsLower == "das" || "neuter" in formsLower -> "das"
                    else -> return word
                }
                "$article $word"
            }
            LearningLanguage.EL -> {
                if (lower.startsWith("ο ") || lower.startsWith("η ") || lower.startsWith("το ") || lower.startsWith("τα ")) {
                    return word
                }
                val article = when {
                    formsLower.startsWith("ο ") || formsLower == "ο" -> "ο"
                    formsLower.startsWith("η ") || formsLower == "η" -> "η"
                    formsLower.startsWith("το ") || formsLower == "το" -> "το"
                    formsLower.startsWith("τα ") || formsLower == "τα" -> "τα"
                    else -> return word
                }
                "$article $word"
            }
            LearningLanguage.ES -> {
                if (lower.startsWith("el ") || lower.startsWith("la ") || lower.startsWith("los ") || lower.startsWith("las ")) {
                    return word
                }
                val article = when {
                    formsLower.startsWith("el ") || formsLower == "el" -> "el"
                    formsLower.startsWith("la ") || formsLower == "la" -> "la"
                    formsLower.startsWith("los ") || formsLower == "los" -> "los"
                    formsLower.startsWith("las ") || formsLower == "las" -> "las"
                    else -> return word
                }
                "$article $word"
            }
            LearningLanguage.IT -> {
                if (lower.startsWith("il ") || lower.startsWith("lo ") || lower.startsWith("la ") ||
                    lower.startsWith("l'") || lower.startsWith("i ") || lower.startsWith("gli ") || lower.startsWith("le ")
                ) {
                    return word
                }
                when {
                    formsLower.startsWith("l' ") || formsLower == "l'" -> "l'$word"
                    formsLower.startsWith("il ") || formsLower == "il" -> "il $word"
                    formsLower.startsWith("lo ") || formsLower == "lo" -> "lo $word"
                    formsLower.startsWith("la ") || formsLower == "la" -> "la $word"
                    formsLower.startsWith("gli ") || formsLower == "gli" -> "gli $word"
                    formsLower.startsWith("le ") || formsLower == "le" -> "le $word"
                    formsLower.startsWith("i ") || formsLower == "i" -> "i $word"
                    else -> word
                }
            }
            LearningLanguage.FR -> {
                if (lower.startsWith("le ") || lower.startsWith("la ") ||
                    lower.startsWith("l'") || lower.startsWith("les ")
                ) {
                    return word
                }
                when {
                    formsLower.startsWith("l' ") || formsLower == "l'" -> "l'$word"
                    formsLower.startsWith("les ") || formsLower == "les" -> "les $word"
                    formsLower.startsWith("la ") || formsLower == "la" -> "la $word"
                    formsLower.startsWith("le ") || formsLower == "le" -> "le $word"
                    else -> word
                }
            }
            else -> word
        }
    }

    /**
     * Normalizes an IPA string into clean single-slash notation (e.g. "/famiːljə/", "/mʊtɐ/", "/faːtɐ/").
     * Strips duplicate slashes, enclosing brackets, combining tie-bars/ticks that break Android font
     * rendering, and distracting clutter while preserving real IPA sounds and length marks (ː).
     */
    private fun formatCleanIpa(raw: String, language: LearningLanguage = LearningLanguage.EN): String {
        var cleaned = raw
            .trim()
            .replace(Regex("/+"), "/")
            .trim('/', '[', ']', ' ')
            // Strip combining tie-bars (t͡s -> ts, p͡f -> pf), non-syllabic arcs (aɪ̯ -> aɪ),
            // and syllabic vertical bars (n̩ -> n, l̩ -> l) so Android renders crisp clean glyphs
            .replace("\u0361", "")
            .replace("\u035C", "")
            .replace("\u032F", "")
            .replace("\u0329", "")
            .replace("\u0325", "")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (language == LearningLanguage.DE) {
            cleaned = cleaned
                .replace("ʔ", "")
                .replace("ˈ", "")
                .replace("ˌ", "")
                .replace("ɐ̯", "ɐ")
                .replace(Regex("\\s+"), " ")
                .trim()
        } else if (language == LearningLanguage.FR) {
            // Compact single-slash French IPA matching reference style: /famij/, /mɛʁ/, /fʁɛʁ/, /sœʁ/, /pɛʁ/
            cleaned = cleaned
                .replace(Regex("\\[[^\\]]*$"), "")
                .replace(Regex("\\[[^\\]]*\\]"), "")
                .substringBefore('|')
                .replace(".", "")
                .replace("ˈ", "")
                .replace("ˌ", "")
                .replace("(", "")
                .replace(")", "")
                .replace("‿", "")
                .replace("ː", "")
                .replace("/", "")
                .replace(Regex("\\s+"), " ")
                .trim()
        } else if (language == LearningLanguage.ES || language == LearningLanguage.IT || language == LearningLanguage.TR) {
            // Drop any trailing duplicate [phonetic] transcription (e.g. ES hormiga/inteligente, TR yavaşça)
            val withoutBrackets = raw
                .trim()
                .replace(Regex("\\s*\\[.*$"), "")
                .replace(Regex("/+"), "/")
                .trim('/', '[', ']', ' ')
                .replace("\u0361", "")
                .replace("\u035C", "")
                .replace("\u032F", "")
                .replace("\u0329", "")
                .replace("\u0325", "")
            // Keep authentic stress mark (ˈ) while removing noisy syllable dots (.), secondary stress (ˌ), parens, and liaison arcs (‿)
            cleaned = withoutBrackets
                .replace(".", "")
                .replace("ˌ", "")
                .replace("(", "")
                .replace(")", "")
                .replace("‿", if (language == LearningLanguage.TR) " " else "")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (language == LearningLanguage.TR) {
                // Match reference Turkish IPA style: /aile/, /anne/, /kɯz kaɾdeʃ/ (no stress ˈ/ˌ or length ː)
                cleaned = cleaned
                    .replace("ˈ", "")
                    .replace("ˌ", "")
                    .replace("ː", "")
                    .replace("ʔ", "")
                    .replace("ʲ", "")
                    .replace("ʷ", "")
                    .replace("ä", "a")
                    .replace(Regex("\\s+"), " ")
                    .trim()
            }
        }

        if (cleaned.isBlank()) return ""
        return "/$cleaned/"
    }

    /**
     * Clean rule-based French IPA fallback for entries where the source pack has blank IPA
     * (covers ~435 words across the 12,000-word French dictionary).
     */
    private fun frenchFallbackIpa(rawText: String): String {
        val text = rawText.trim().lowercase().replace(
            Regex("^(le|la|les)\\s+|^l'"),
            ""
        )
        if (text.isBlank()) return ""
        val parts = text.split(Regex("[\\s-]+")).filter { it.isNotBlank() }
        val result = parts.joinToString(" ") { frenchWordFallbackIpa(it) }.trim()
        return if (result.isBlank()) "" else "/$result/"
    }

    private fun frenchWordFallbackIpa(word: String): String {
        val vowels = "aeiouyàâäéèêëîïôöùûüœæ"
        val sb = StringBuilder()
        var w = word.lowercase().trim()
        if (w.isEmpty()) return ""

        // Strip silent plural -s/-x on polysyllabic words
        if (w.length > 3 && (w.endsWith("es") || w.endsWith("e"))) {
            // Preserve common suffixes handled in loop; trim bare trailing silent -e/-es
        }
        var i = 0
        val n = w.length
        while (i < n) {
            val rest = w.substring(i)
            val ch = w[i]
            val next = if (i + 1 < n) w[i + 1] else ' '
            val prev = if (i > 0) w[i - 1] else ' '
            val nextIsVowel = next in vowels
            val next2 = if (i + 2 < n) w[i + 2] else ' '

            when {
                // High-frequency French endings
                rest == "tion" || rest == "tions" -> { sb.append("sjɔ̃"); break }
                rest == "ssion" || rest == "ssions" -> { sb.append("sjɔ̃"); break }
                rest == "ment" || rest == "ments" -> { sb.append("mɑ̃"); break }
                rest == "eux" -> { sb.append("ø"); break }
                rest == "euse" -> { sb.append("øz"); break }
                rest == "euses" -> { sb.append("øz"); break }
                rest == "eur" || rest == "eurs" -> { sb.append("œʁ"); break }
                rest == "eau" || rest == "eaux" -> { sb.append("o"); break }
                rest == "aux" || rest == "au" -> { sb.append("o"); break }
                rest == "ier" || rest == "iers" -> { sb.append("je"); break }
                rest == "ien" || rest == "iens" -> { sb.append("jɛ̃"); break }
                rest == "ienne" || rest == "iennes" -> { sb.append("jɛn"); break }
                rest == "ette" || rest == "ettes" -> { sb.append("ɛt"); break }
                rest == "elle" || rest == "elles" -> { sb.append("ɛl"); break }
                rest == "age" || rest == "ages" -> { sb.append("aʒ"); break }
                rest == "isme" || rest == "ismes" -> { sb.append("ism"); break }
                rest == "able" || rest == "ables" -> { sb.append("abl"); break }
                rest == "ible" || rest == "ibles" -> { sb.append("ibl"); break }
                rest == "ique" || rest == "iques" -> { sb.append("ik"); break }
                rest == "ez" -> { sb.append("e"); break }
                rest == "er" && i >= 2 -> { sb.append("e"); break }
                rest == "ex" && n > 3 -> { sb.append("ɛks"); break }
                rest == "ée" || rest == "ées" || rest == "é" || rest == "és" -> { sb.append("e"); break }
                rest == "oy" -> { sb.append("wa"); break }
                rest == "uel" || rest == "uels" -> { sb.append("ɥɛl"); break }

                // Trigraphs
                rest.startsWith("eau") -> { sb.append("o"); i += 3 }
                rest.startsWith("œu") -> { sb.append("œ"); i += 2 }
                rest.startsWith("ain") && (i + 3 == n || (w[i + 3] !in vowels && w[i + 3] != 'n')) -> {
                    sb.append("ɛ̃"); i += 3
                }
                rest.startsWith("ein") && (i + 3 == n || (w[i + 3] !in vowels && w[i + 3] != 'n')) -> {
                    sb.append("ɛ̃"); i += 3
                }
                rest.startsWith("oin") && (i + 3 == n || (w[i + 3] !in vowels && w[i + 3] != 'n')) -> {
                    sb.append("wɛ̃"); i += 3
                }
                rest.startsWith("ill") && i > 0 -> {
                    // Post-vocalic -ill- -> j; post-consonantal -ill- -> ij (e.g. habillé -> abije)
                    sb.append(if (prev in vowels) "j" else "ij"); i += 3
                }
                rest.startsWith("ionn") -> { sb.append("jɔn"); i += 4 }
                rest.startsWith("ion") && (i + 3 == n || (w[i + 3] !in vowels && w[i + 3] != 'n')) -> {
                    sb.append("jɔ̃"); i += 3
                }

                // Digraphs
                rest.startsWith("ch") -> { sb.append("ʃ"); i += 2 }
                rest.startsWith("ph") -> { sb.append("f"); i += 2 }
                rest.startsWith("gn") -> { sb.append("ɲ"); i += 2 }
                rest.startsWith("qu") -> { sb.append("k"); i += 2 }
                rest.startsWith("gu") && next2 in "eiéèêy" -> { sb.append("ɡ"); i += 2 }
                rest.startsWith("ou") || rest.startsWith("où") || rest.startsWith("oû") -> { sb.append("u"); i += 2 }
                rest.startsWith("oi") -> { sb.append("wa"); i += 2 }
                rest.startsWith("au") -> { sb.append("o"); i += 2 }
                rest.startsWith("ai") || rest.startsWith("ei") -> { sb.append("ɛ"); i += 2 }
                rest.startsWith("eu") -> { sb.append(if (i + 2 == n) "ø" else "œ"); i += 2 }
                rest.startsWith("th") -> { sb.append("t"); i += 2 }
                rest.startsWith("sh") -> { sb.append("ʃ"); i += 2 }

                // Nasal vowels before consonant (not double n/m or vowel)
                (ch == 'a' || ch == 'e') && (next == 'n' || next == 'm') &&
                    (i + 2 == n || (next2 !in vowels && next2 != next)) -> {
                    sb.append("ɑ̃"); i += 2
                }
                ch == 'o' && (next == 'n' || next == 'm') &&
                    (i + 2 == n || (next2 !in vowels && next2 != next)) -> {
                    sb.append("ɔ̃"); i += 2
                }
                (ch == 'i' || ch == 'y') && (next == 'n' || next == 'm') &&
                    (i + 2 == n || (next2 !in vowels && next2 != next)) -> {
                    sb.append("ɛ̃"); i += 2
                }
                ch == 'u' && (next == 'n' || next == 'm') &&
                    (i + 2 == n || (next2 !in vowels && next2 != next)) -> {
                    sb.append("œ̃"); i += 2
                }

                // Final silent -e / -es and silent final consonants (keep final -t in short loanwords like kit)
                i == n - 1 && ch == 'e' && n > 2 -> { i++ }
                rest == "es" && n > 3 -> { break }
                i == n - 1 && ch in "dgpstxz" && n > 2 && !(n <= 3 && ch == 't') -> { i++ }

                // Double consonant collapse
                ch == next && ch in "bcdfglmnprstz" -> { i++ }

                // Single letters
                ch == 'h' -> { i++ }
                ch == 'ç' -> { sb.append("s"); i++ }
                ch == 'c' -> { sb.append(if (next in "eiéèêy") "s" else "k"); i++ }
                ch == 'g' -> { sb.append(if (next in "eiéèêy") "ʒ" else "ɡ"); i++ }
                ch == 'j' -> { sb.append("ʒ"); i++ }
                ch == 'r' -> { sb.append("ʁ"); i++ }
                ch == 's' -> {
                    sb.append(if (prev in vowels && nextIsVowel) "z" else "s"); i++
                }
                ch == 'q' -> { sb.append("k"); i++ }
                ch == 'x' -> { sb.append("ks"); i++ }
                ch == 'u' || ch == 'ù' || ch == 'û' -> { sb.append("y"); i++ }
                ch == 'y' -> { sb.append("i"); i++ }
                ch == 'é' -> { sb.append("e"); i++ }
                ch == 'è' || ch == 'ê' || ch == 'ë' -> { sb.append("ɛ"); i++ }
                ch == 'e' -> {
                    val closed = next != ' ' && !nextIsVowel && next2 != ' ' && next2 !in vowels
                    sb.append(if (closed) "ɛ" else "ə"); i++
                }
                ch == 'à' || ch == 'â' -> { sb.append("a"); i++ }
                ch == 'î' || ch == 'ï' -> { sb.append("i"); i++ }
                ch == 'ô' -> { sb.append("o"); i++ }
                ch == 'œ' -> { sb.append("œ"); i++ }
                ch == 'æ' -> { sb.append("e"); i++ }
                else -> { sb.append(ch); i++ }
            }
        }
        return sb.toString()
    }

    /**
     * Clean rule-based Italian IPA fallback for entries where the source pack has blank IPA
     * (covers ~2,830 words across the 12,000-word Italian dictionary).
     */
    private fun italianFallbackIpa(rawText: String): String {
        val text = rawText.trim().lowercase().replace(
            Regex("^(il|lo|la|i|gli|le)\\s+|^l'"),
            ""
        )
        if (text.isBlank()) return ""
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        val result = words.joinToString(" ") { italianWordFallbackIpa(it) }.trim()
        return if (result.isBlank()) "" else "/$result/"
    }

    private fun italianWordFallbackIpa(text: String): String {
        val vowels = "aeiouàèéìòóù"
        val voicedConsonants = "bdglmnrvwz"
        val sb = StringBuilder()
        var i = 0
        val n = text.length
        while (i < n) {
            val ch = text[i]
            val prev = if (i > 0) text[i - 1] else ' '
            val next = if (i + 1 < n) text[i + 1] else ' '
            val next2 = if (i + 2 < n) text[i + 2] else ' '
            val next3 = if (i + 3 < n) text[i + 3] else ' '
            val betweenVowels = prev in vowels
            when {
                // Double cc/gg before front vowels -> ttʃ / ddʒ (e.g. boccio, arieggiare)
                ch == 'c' && next == 'c' && next2 in "eièéì" -> {
                    sb.append("ttʃ")
                    i += if (next2 == 'i' && next3 in "aouàòóù") 3 else 2
                }
                ch == 'g' && next == 'g' && next2 in "eièéì" -> {
                    sb.append("ddʒ")
                    i += if (next2 == 'i' && next3 in "aouàòóù") 3 else 2
                }
                // gli -> ʎʎ (intervocalic) / ʎ before a,e,o,u (silent i), ʎi before consonant/end
                ch == 'g' && next == 'l' && next2 == 'i' -> {
                    val gem = if (betweenVowels) "ʎʎ" else "ʎ"
                    sb.append(gem)
                    i += if (next3 in "aeouàèéòóù") 3 else 2
                }
                // gn -> ɲɲ (intervocalic) / ɲ
                ch == 'g' && next == 'n' -> {
                    sb.append(if (betweenVowels) "ɲɲ" else "ɲ")
                    i += 2
                }
                // sc + e/i -> ʃʃ (intervocalic) / ʃ, dropping silent i before a/o/u (sciampo, lasciare)
                ch == 's' && next == 'c' && next2 in "eièéì" -> {
                    sb.append(if (betweenVowels) "ʃʃ" else "ʃ")
                    i += if (next2 == 'i' && next3 in "aouàòóù") 3 else 2
                }
                ch == 'c' && next == 'h' -> { sb.append("k"); i += 2 }
                ch == 'g' && next == 'h' -> { sb.append("ɡ"); i += 2 }
                ch == 'c' && next in "eièéì" -> {
                    sb.append("tʃ")
                    i += if (next == 'i' && next2 in "aouàòóù") 2 else 1
                }
                ch == 'g' && next in "eièéì" -> {
                    sb.append("dʒ")
                    i += if (next == 'i' && next2 in "aouàòóù") 2 else 1
                }
                ch == 'q' && next == 'u' -> { sb.append("kw"); i += 2 }
                ch == 'g' && next == 'u' && next2 in "aeiouàèéìòóù" -> { sb.append("ɡw"); i += 2 }
                ch == 'c' -> { sb.append("k"); i++ }
                ch == 'g' -> { sb.append("ɡ"); i++ }
                ch == 'h' -> { i++ }
                // zz -> tts (e.g. sfrontatezza, diguazzare)
                ch == 'z' && next == 'z' -> { sb.append("tts"); i += 2 }
                ch == 'z' -> { sb.append("ts"); i++ }
                // s -> z between vowels or before voiced consonant (sbagliarsi)
                ch == 's' && ((prev in vowels && next in vowels) || (next != 's' && next in voicedConsonants)) -> {
                    sb.append("z"); i++
                }
                // Pre-vocalic i/u glides in common diphthongs (e.g. -zione -> -tsjone)
                ch == 'i' && prev !in vowels && next in "aeouàèéòóù" && i + 1 < n -> {
                    sb.append("j"); i++
                }
                ch == 'à' -> { sb.append("a"); i++ }
                ch == 'è' -> { sb.append("ɛ"); i++ }
                ch == 'é' -> { sb.append("e"); i++ }
                ch == 'ì' -> { sb.append("i"); i++ }
                ch == 'ò' -> { sb.append("ɔ"); i++ }
                ch == 'ó' -> { sb.append("o"); i++ }
                ch == 'ù' -> { sb.append("u"); i++ }
                else -> { sb.append(ch); i++ }
            }
        }
        return sb.toString().trim()
    }

    private fun transliterateRussian(text: String): String {
        val sb = StringBuilder()
        for (i in text.indices) {
            val ch = text[i]
            val lower = ch.lowercaseChar()
            val isUpper = ch.isUpperCase()
            val prev = if (i > 0) text[i - 1].lowercaseChar() else ' '
            val prevIsVowelOrBoundary = prev in "аеёиоуыэюя" || prev == ' ' || prev == '-' || prev == 'ь' || prev == 'ъ'
            val mapped = when (lower) {
                'а' -> "a"
                'б' -> "b"
                'в' -> "v"
                'г' -> "g"
                'д' -> "d"
                'е' -> if (prevIsVowelOrBoundary) "ye" else "e"
                'ё' -> "yo"
                'ж' -> "zh"
                'з' -> "z"
                'и' -> "i"
                'й' -> "y"
                'к' -> "k"
                'л' -> "l"
                'м' -> "m"
                'н' -> "n"
                'о' -> "o"
                'п' -> "p"
                'р' -> "r"
                'с' -> "s"
                'т' -> "t"
                'у' -> "u"
                'ф' -> "f"
                'х' -> "kh"
                'ц' -> "ts"
                'ч' -> "ch"
                'ш' -> "sh"
                'щ' -> "shch"
                'ъ' -> ""
                'ы' -> "y"
                'ь' -> "'"
                'э' -> "e"
                'ю' -> "yu"
                'я' -> "ya"
                else -> ch.toString()
            }
            if (isUpper && mapped.isNotEmpty()) {
                sb.append(mapped[0].uppercaseChar()).append(mapped.substring(1))
            } else {
                sb.append(mapped)
            }
        }
        return sb.toString()
    }

    /**
     * Modern Greek Latin transliteration preserving stress accents (á, é, í, ó, ú),
     * proper γ palatalization before all front vowel sounds, digraph rules, voiced/voiceless
     * αυ/ευ, single pronunciation of geminate consonants, and stripping leading articles
     * (e.g. "η οικογένεια" -> "ikoyénia", "η μητέρα" -> "mitéra", "ο πατέρας" -> "patéras").
     */
    private fun transliterateGreek(rawText: String): String {
        val text = rawText.trim().replace(
            Regex("^(ο|η|το|τα|οι)\\s+", RegexOption.IGNORE_CASE),
            ""
        )
        val sb = StringBuilder()
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            val lowerRaw = ch.lowercaseChar()
            val lower = stripGreekAccent(lowerRaw)
            val nextRaw = if (i + 1 < text.length) text[i + 1].lowercaseChar() else ' '
            val next = stripGreekAccent(nextRaw)
            val pair = "$lower$next"
            val isUpper = ch.isUpperCase()
            val isAtWordStart = i == 0 || text[i - 1].isWhitespace() || text[i - 1] == '-'
            val isPairStressed = isGreekAccented(lowerRaw) || isGreekAccented(nextRaw)

            // Handle common word-initial/syllabic "γεια" -> "ya"
            if (lower == 'γ' && next == 'ε' && i + 2 < text.length && stripGreekAccent(text[i + 2].lowercaseChar()) == 'ι') {
                val afterEi = if (i + 3 < text.length) stripGreekAccent(text[i + 3].lowercaseChar()) else ' '
                if (afterEi in "αοωε") {
                    sb.append(if (isUpper) "Y" else "y")
                    i += 3
                    continue
                }
            }

            // Collapse Modern Greek double consonants (pronounced single: λλ -> l, σσ -> s, etc.; exclude γ for γγ digraph)
            if (lower == next && lower in "βζκλμνπρστ") {
                i++
                continue
            }

            // Do NOT merge vowel digraphs when the second vowel carries a diaeresis (e.g. μαϊμού -> maimú, προϊόν -> proión)
            val nextHasDiaeresis = nextRaw in "ϊϋΐΰ"
            val digraph = if (nextHasDiaeresis) null else when (pair) {
                "αι" -> if (isGreekAccented(nextRaw)) "é" else "e"
                "ει" -> if (isGreekAccented(nextRaw)) "í" else "i"
                "οι" -> if (isGreekAccented(nextRaw)) "í" else "i"
                "υι" -> if (isGreekAccented(nextRaw)) "í" else "i"
                "ου" -> if (isGreekAccented(nextRaw)) "ú" else "u"
                "μπ" -> if (isAtWordStart) "b" else "mb"
                "ντ" -> if (isAtWordStart) "d" else "nd"
                "γκ", "γγ" -> if (isAtWordStart) "g" else "ng"
                "τσ" -> "ts"
                "τζ" -> "dz"
                "αυ", "ευ" -> {
                    val after = nextAfter(text, i + 2)
                    val voiceless = after in "κπτθφχσξψ " || after == '\u0000'
                    val v = when {
                        lower == 'α' && isPairStressed -> "á"
                        lower == 'α' -> "a"
                        isPairStressed -> "é"
                        else -> "e"
                    }
                    v + if (voiceless) "f" else "v"
                }
                else -> null
            }
            if (digraph != null) {
                sb.append(if (isUpper && digraph.isNotEmpty()) digraph[0].uppercaseChar() + digraph.substring(1) else digraph)
                i += 2
                continue
            }

            val stressed = isGreekAccented(lowerRaw)
            val single = when (lower) {
                'α' -> if (stressed) "á" else "a"
                'β' -> "v"
                'γ' -> if (next in "ειηυ") "y" else "gh"
                'δ' -> "dh"
                'ε' -> if (stressed) "é" else "e"
                'ζ' -> "z"
                'η' -> if (stressed) "í" else "i"
                'θ' -> "th"
                'ι' -> if (stressed) "í" else "i"
                'κ' -> "k"
                'λ' -> "l"
                'μ' -> "m"
                'ν' -> "n"
                'ξ' -> "ks"
                'ο' -> if (stressed) "ó" else "o"
                'π' -> "p"
                'ρ' -> "r"
                'σ', 'ς' -> if (lower == 'σ' && next in "βγδζμν") "z" else "s"
                'τ' -> "t"
                'υ' -> if (stressed) "í" else "i"
                'φ' -> "f"
                'χ' -> "h"
                'ψ' -> "ps"
                'ω' -> if (stressed) "ó" else "o"
                else -> ch.toString()
            }
            sb.append(if (isUpper && single.isNotEmpty()) single[0].uppercaseChar() + single.substring(1) else single)
            i++
        }
        return sb.toString()
    }

    private fun isGreekAccented(c: Char): Boolean = c in "άέήίόύώΐΰ"

    private fun nextAfter(text: String, idx: Int): Char =
        if (idx < text.length) stripGreekAccent(text[idx].lowercaseChar()) else '\u0000'

    private fun stripGreekAccent(c: Char): Char = when (c) {
        'ά', 'ἀ', 'ἁ', 'ὰ', 'ᾶ', 'ᾳ' -> 'α'
        'έ', 'ἐ', 'ἑ', 'ὲ' -> 'ε'
        'ή', 'ἠ', 'ἡ', 'ὴ', 'ῆ', 'ῃ' -> 'η'
        'ί', 'ϊ', 'ΐ', 'ἰ', 'ἱ', 'ὶ', 'ῖ' -> 'ι'
        'ό', 'ὀ', 'ὁ', 'ὸ' -> 'ο'
        'ύ', 'ϋ', 'ΰ', 'ὐ', 'ὑ', 'ὺ', 'ῦ' -> 'υ'
        'ώ', 'ὠ', 'ὡ', 'ὼ', 'ῶ', 'ῳ' -> 'ω'
        else -> c
    }

    private fun transliterateArabic(text: String, ipa: String): String {
        val hasVowels = text.any { it in '\u064B'..'\u0652' }
        if (!hasVowels && ipa.isNotBlank()) {
            return cleanArabicIpaFallback(ipa)
        }
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val result = words.joinToString(" ") { transliterateArabicWord(it) }.trim()
        return result.ifBlank { cleanArabicIpaFallback(ipa) }
    }

    /**
     * Converts raw IPA fallback strings for unvoweled Arabic entries (e.g. "/baː.roːn/", "/ʔaːl/", "[bæˈdiːl]")
     * into clean modern Latin transliteration matching the rest of the Arabic dictionary.
     */
    private fun cleanArabicIpaFallback(raw: String): String = raw
        .trim()
        .replace("\u0361", "")
        .replace("\u035C", "")
        .replace("\u032F", "")
        .replace("\u0329", "")
        .replace("\u0325", "")
        .replace("dʒ", "j")
        .replace("tʃ", "ch")
        .replace("ħ", "h")
        .replace("x", "kh")
        .replace("ʃ", "sh")
        .replace("ð", "dh")
        .replace("θ", "th")
        .replace("ɣ", "gh")
        .replace("æ", "a")
        .replace("ɡ", "g")
        .replace(Regex("[/\\[\\].ˈˌːʔʕˤ()‿]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()

    private fun transliterateArabicWord(rawWord: String): String {
        var word = rawWord.trim()
        var punct = ""
        while (word.isNotEmpty() && word.last() in "؟?!.,;:،") {
            val mappedPunct = when (word.last()) {
                '؟' -> '?'
                '،' -> ','
                else -> word.last()
            }
            punct = mappedPunct + punct
            word = word.dropLast(1)
        }
        if (word.isEmpty()) return punct

        // Strip trailing tanwin -un/-in, shadda, and case-ending -u/-i on nouns/adjectives
        while (word.isNotEmpty() && word.last() in "\u064C\u064D\u0651") {
            word = word.dropLast(1)
        }
        if (word.length >= 2 && word.last() in "\u064B\u064E\u064F\u0650" && word[word.length - 2] == 'ة') {
            word = word.dropLast(1)
        }
        while (word.isNotEmpty() && word.last() in "\u064C\u064D\u0651") {
            word = word.dropLast(1)
        }
        val baseLetters = word.count { it !in '\u064B'..'\u0652' }
        if (baseLetters >= 3 && word.isNotEmpty() && word.last() in "\u064F\u0650") {
            if (word !in setOf("نَحْنُ", "أَنْتِ", "هٰذِهِ", "هَذِهِ")) {
                word = word.dropLast(1)
            }
        }
        while (word.isNotEmpty() && word.last() in "\u064C\u064D\u0651") {
            word = word.dropLast(1)
        }

        val sunLetters = "تثدذرزسشصضطظلن"
        val out = StringBuilder()
        var i = 0
        val n = word.length

        // Definite article الـ with sun-letter assimilation (as-salama, ash-shams, al-khayr)
        if (n >= 3 && (word[0] == 'ا' || word[0] == 'ٱ') && word[1] == 'ل') {
            var k = 2
            if (k < n && word[k] == '\u0652') k++
            val hasSunShadda = k < n && word[k] in sunLetters && (
                (k + 1 < n && word[k + 1] == '\u0651') ||
                    (k + 2 < n && word[k + 1] in '\u064B'..'\u0650' && word[k + 2] == '\u0651')
                )
            if (hasSunShadda) {
                val sc = arabicConsonant(word[k])
                out.append("a").append(sc).append("-")
                i = k
            } else {
                out.append("al-")
                i = k
            }
        }

        while (i < n) {
            val ch = word[i]
            val diacStart = i + 1
            var j = diacStart
            while (j < n && word[j] in '\u064B'..'\u0652') {
                j++
            }
            val diacs = word.substring(diacStart, j)
            val prevLast = if (out.isNotEmpty()) out.last() else '\u0000'
            val nextBaseChar = if (j < n) word[j] else '\u0000'

            when {
                ch == 'ا' || ch == 'أ' || ch == 'إ' || ch == 'آ' || ch == 'ٱ' -> {
                    when {
                        ch == 'آ' -> out.append('a')
                        i == 0 -> when {
                            '\u064F' in diacs -> out.append('u')
                            '\u0650' in diacs -> out.append('i')
                            '\u064E' in diacs -> out.append('a')
                            ch == 'إ' -> out.append('i')
                            ch == 'أ' -> out.append('a')
                        }
                        '\u064B' in diacs -> out.append("an")
                        '\u064F' in diacs -> out.append('u')
                        '\u0650' in diacs -> out.append('i')
                        '\u064E' in diacs -> {
                            if (nextBaseChar == 'ة') out.append("'a")
                            else if (prevLast != 'a') out.append('a')
                        }
                        prevLast != 'a' -> out.append('a')
                    }
                }
                ch == 'ء' || ch == 'ؤ' || ch == 'ئ' -> {
                    when {
                        '\u064E' in diacs -> out.append('a')
                        '\u064F' in diacs -> out.append('u')
                        '\u0650' in diacs -> out.append('i')
                    }
                }
                ch == 'ى' || ch == 'ة' -> {
                    if (prevLast != 'a') out.append('a')
                }
                ch == 'و' -> {
                    when {
                        '\u064B' in diacs -> {
                            out.append("wan")
                            if (j < n && word[j] == 'ا' && (j + 1 >= n || word[j + 1] !in '\u064B'..'\u0652')) j++
                        }
                        '\u064E' in diacs -> out.append("wa")
                        '\u064F' in diacs -> out.append("wu")
                        '\u0650' in diacs -> out.append("wi")
                        prevLast == 'u' -> Unit
                        else -> out.append('w')
                    }
                }
                ch == 'ي' -> {
                    when {
                        '\u064B' in diacs -> {
                            out.append("yan")
                            if (j < n && word[j] == 'ا' && (j + 1 >= n || word[j + 1] !in '\u064B'..'\u0652')) j++
                        }
                        '\u064E' in diacs -> out.append("ya")
                        '\u064F' in diacs -> out.append("yu")
                        '\u0650' in diacs -> out.append("yi")
                        prevLast == 'i' -> Unit
                        else -> out.append('y')
                    }
                }
                ch == 'ع' -> {
                    when {
                        '\u064B' in diacs -> {
                            out.append(if (prevLast == 'a') "'an" else "an")
                            if (j < n && word[j] == 'ا' && (j + 1 >= n || word[j + 1] !in '\u064B'..'\u0652')) j++
                        }
                        '\u064E' in diacs -> out.append(if (prevLast == 'a') "'a" else "a")
                        '\u064F' in diacs -> out.append('u')
                        '\u0650' in diacs -> out.append('i')
                        j == n -> Unit
                        prevLast != 'a' -> out.append('a')
                    }
                }
                else -> {
                    val c = arabicConsonant(ch)
                    if (c.isNotEmpty()) {
                        when {
                            '\u064B' in diacs -> {
                                out.append(c).append("an")
                                // Skip trailing silent seat alif/alif maqsura after fathatan (e.g. مَرْحَبًا -> marhaban, مِعًى -> mi'an)
                                if (j < n && (word[j] == 'ا' || word[j] == 'ى') && (j + 1 >= n || word[j + 1] !in '\u064B'..'\u0652')) j++
                            }
                            '\u064E' in diacs -> out.append(c).append('a')
                            '\u064F' in diacs -> out.append(c).append('u')
                            '\u0650' in diacs -> out.append(c).append('i')
                            else -> out.append(c)
                        }
                    }
                }
            }
            i = j
        }

        val cleaned = out.toString()
            .replace(Regex("a{2,}"), "a")
            .replace(Regex("i{2,}"), "i")
            .replace(Regex("u{2,}"), "u")
            .trim()
        return cleaned + punct
    }

    private fun arabicConsonant(ch: Char): String = when (ch) {
        'ب' -> "b"
        'ت' -> "t"
        'ث' -> "th"
        'ج' -> "j"
        'ح' -> "h"
        'خ' -> "kh"
        'د' -> "d"
        'ذ' -> "dh"
        'ر' -> "r"
        'ز' -> "z"
        'س' -> "s"
        'ش' -> "sh"
        'ص' -> "s"
        'ض' -> "d"
        'ط' -> "t"
        'ظ' -> "z"
        'غ' -> "gh"
        'ف' -> "f"
        'ق' -> "q"
        'ك' -> "k"
        'ل' -> "l"
        'م' -> "m"
        'ن' -> "n"
        'ه' -> "h"
        else -> ""
    }
}
