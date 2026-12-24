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
            LearningLanguage.EN,
            LearningLanguage.DE,
            LearningLanguage.FR,
            LearningLanguage.ES,
            LearningLanguage.IT,
            LearningLanguage.TR -> formatCleanIpa(ipa)
        }.trim()
    }

    /**
     * Normalizes an IPA string into clean single-slash notation (e.g. "/ˈfæməli/").
     * Strips duplicate slashes, enclosing brackets, and stray whitespace while preserving
     * real IPA characters, stress marks (ˈ, ˌ), and length marks (ː).
     */
    private fun formatCleanIpa(raw: String): String {
        val cleaned = raw
            .trim()
            .replace(Regex("/+"), "/")
            .trim('/', '[', ']', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isBlank()) return ""
        return "/$cleaned/"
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
                'ь' -> ""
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

    private fun transliterateGreek(text: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            val lower = stripGreekAccent(ch.lowercaseChar())
            val next = if (i + 1 < text.length) stripGreekAccent(text[i + 1].lowercaseChar()) else ' '
            val pair = "$lower$next"
            val isUpper = ch.isUpperCase()

            val digraph = when (pair) {
                "αι" -> "e"
                "ει" -> "i"
                "οι" -> "i"
                "υι" -> "i"
                "ου" -> "u"
                "μπ" -> if (i == 0 || text[i - 1].isWhitespace()) "b" else "mb"
                "ντ" -> if (i == 0 || text[i - 1].isWhitespace()) "d" else "nd"
                "γκ", "γγ" -> if (i == 0 || text[i - 1].isWhitespace()) "g" else "ng"
                "τσ" -> "ts"
                "τζ" -> "dz"
                "αυ", "ευ" -> {
                    val after = nextAfter(text, i + 2)
                    val voiceless = after in "κπτθφχσξψ " || after == '\u0000'
                    if (lower == 'α') (if (voiceless) "af" else "av")
                    else (if (voiceless) "ef" else "ev")
                }
                else -> null
            }
            if (digraph != null) {
                sb.append(if (isUpper && digraph.isNotEmpty()) digraph[0].uppercaseChar() + digraph.substring(1) else digraph)
                i += 2
                continue
            }

            val single = when (lower) {
                'α' -> "a"
                'β' -> "v"
                'γ' -> if (next in "ει") "y" else "gh"
                'δ' -> "dh"
                'ε' -> "e"
                'ζ' -> "z"
                'η' -> "i"
                'θ' -> "th"
                'ι' -> "i"
                'κ' -> "k"
                'λ' -> "l"
                'μ' -> "m"
                'ν' -> "n"
                'ξ' -> "ks"
                'ο' -> "o"
                'π' -> "p"
                'ρ' -> "r"
                'σ', 'ς' -> "s"
                'τ' -> "t"
                'υ' -> "i"
                'φ' -> "f"
                'χ' -> "h"
                'ψ' -> "ps"
                'ω' -> "o"
                else -> ch.toString()
            }
            sb.append(if (isUpper && single.isNotEmpty()) single[0].uppercaseChar() + single.substring(1) else single)
            i++
        }
        return sb.toString()
    }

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
            return formatCleanIpa(ipa)
        }
        val sb = StringBuilder()
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            val mapped = when (ch) {
                'ا', 'أ', 'إ', 'آ', 'ٱ' -> if (i == 0 || text[i - 1].isWhitespace()) "" else "a"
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
                'ع' -> "a"
                'غ' -> "gh"
                'ف' -> "f"
                'ق' -> "q"
                'ك' -> "k"
                'ل' -> "l"
                'م' -> "m"
                'ن' -> "n"
                'ه', 'ة' -> "h"
                'و' -> "w"
                'ي', 'ى' -> "y"
                'ء', 'ؤ', 'ئ' -> "'"
                '\u064E' -> "a"
                '\u064F' -> "u"
                '\u0650' -> "i"
                '\u064B' -> "an"
                '\u064C' -> "un"
                '\u064D' -> "in"
                '\u0652' -> ""
                '\u0651' -> ""
                else -> if (ch.isWhitespace() || ch in "!?.,-–—") ch.toString() else ""
            }
            sb.append(mapped)
            i++
        }
        val res = sb.toString()
            .replace("aa", "a")
            .replace("uw", "u")
            .replace("iy", "i")
            .replace("'", "")
            .trim()
        return res.ifBlank { formatCleanIpa(ipa) }
    }
}
