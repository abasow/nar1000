package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AudioSpeechManager
import com.example.data.content.CurriculumCatalog
import com.example.data.content.ExerciseType
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulSlimProgressBar
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.MascotEmotion
import com.example.ui.components.WordIllustrationCard
import com.example.ui.components.WordVisualCatalog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import java.util.Locale

data class CrosswordWordItem(
    val word: String,
    val clue: String,
    val topic: String,
    val cefr: String
)

enum class CrosswordDirection(val arrow: String) { ACROSS("→"), DOWN("↓") }

data class CrosswordEntry(
    val number: Int,
    val word: String,
    val normalized: String,
    val clue: String,
    val topic: String,
    val cefr: String,
    val row: Int,
    val col: Int,
    val direction: CrosswordDirection
) {
    val cells: List<Pair<Int, Int>>
        get() = normalized.indices.map { i ->
            if (direction == CrosswordDirection.ACROSS) row to (col + i) else (row + i) to col
        }
}

data class CrosswordPuzzle(
    val rows: Int,
    val cols: Int,
    val entries: List<CrosswordEntry>
) {
    val solutionMap: Map<Pair<Int, Int>, Char> by lazy {
        val m = HashMap<Pair<Int, Int>, Char>()
        for (e in entries) {
            e.normalized.forEachIndexed { idx, ch ->
                val coord = if (e.direction == CrosswordDirection.ACROSS) e.row to (e.col + idx) else (e.row + idx) to e.col
                m[coord] = ch
            }
        }
        m
    }
    val cellStartNumbers: Map<Pair<Int, Int>, Int> by lazy {
        entries.groupBy { it.row to it.col }.mapValues { (_, list) -> list.minOf { it.number } }
    }
}

object CrosswordGenerator {
    private val CYRILLIC_RE = Regex("[\\u0400-\\u04FF]+")
    private val GREEK_RE = Regex("[\\u0370-\\u03FF\\u1F00-\\u1FFF]+")
    private val ARABIC_RE = Regex("[\\u0600-\\u06FF]+")
    private val LATIN_RE = Regex("[A-Za-zÀ-ÿÇçĞğİıÖöŞşÜü]+")

    private fun stripArabicMarks(input: String): String =
        input.replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")

    fun normalizeWord(raw: String, lang: LearningLanguage): String {
        val trimmed = raw.trim().trim('.', ',', '!', '?', '«', '»', '"', '\'', '(', ')', '-', '—', '؟', '،')
        val base = if (lang == LearningLanguage.AR) stripArabicMarks(trimmed) else trimmed
        return base.uppercase(Locale.ROOT)
    }

    private fun isValidCandidate(word: String, lang: LearningLanguage): Boolean {
        if (word.length !in 3..9 || word.any { !it.isLetter() }) return false
        return when (lang) {
            LearningLanguage.RU -> CYRILLIC_RE.matches(word)
            LearningLanguage.EL -> GREEK_RE.matches(word)
            LearningLanguage.AR -> ARABIC_RE.matches(word)
            else -> LATIN_RE.matches(word)
        }
    }

    fun loadCrosswordPool(
        lang: LearningLanguage,
        cefr: CefrLevel,
        ui: UiLanguage,
        topicItems: List<TopicStudyItem> = emptyList(),
        limit: Int = 80
    ): List<CrosswordWordItem> {
        val out = ArrayList<CrosswordWordItem>()
        val seen = HashSet<String>()

        fun addCandidate(rawWord: String, rawClue: String, topic: String, lvl: String) {
            val cleanWord = rawWord.trim().trim('.', ',', '!', '?', '«', '»', '"', '\'')
            if (cleanWord.contains(' ')) return
            val norm = normalizeWord(cleanWord, lang)
            val clue = rawClue.trim()
            if (clue.isBlank() || clue.equals(cleanWord, ignoreCase = true)) return
            if (!isValidCandidate(norm, lang)) return
            if (seen.add(norm)) {
                out.add(CrosswordWordItem(cleanWord, clue.take(48), topic, lvl))
            }
        }

        // First prefer items supplied by the active chapter/topic session
        for (item in topicItems) {
            addCandidate(item.targetText, item.translation(ui), item.topic, item.cefrLevel)
            if (out.size >= limit) return out
        }

        // Then fill from curriculum vocabulary matching the CEFR level (and neighbors as fallback)
        val chapters = CurriculumCatalog.getChaptersForLanguage(lang)
            .sortedBy { kotlin.math.abs(it.cefrLevel.index - cefr.index) }

        for (ch in chapters) {
            for (lesson in ch.lessons) {
                for (ex in lesson.exercises) {
                    if (ex.type == ExerciseType.SPELLING_INPUT || ex.type == ExerciseType.DICTATION) {
                        val candidate = ex.correctAnswer.trim().ifBlank { ex.audioText.trim() }
                        val clue = extractClueFromExplanation(ex.explanation(ui), ex.prompt(ui), candidate)
                        addCandidate(candidate, clue, ex.topic.ifBlank { ch.topic }, ch.cefrLevel.code)
                    } else if (ex.type == ExerciseType.MULTIPLE_CHOICE && !ex.targetText.contains(' ')) {
                        val candidate = ex.targetText.trim()
                        val clue = ex.correctAnswer.trim()
                        if (isValidCandidate(normalizeWord(candidate, lang), lang)) {
                            addCandidate(candidate, clue, ex.topic.ifBlank { ch.topic }, ch.cefrLevel.code)
                        }
                    }
                    if (out.size >= limit) return out
                }
            }
        }

        // Safe starter fallback if a language level has few single-word rows
        if (out.size < 6) {
            starterWordsFor(lang, ui).forEach { (w, c) ->
                addCandidate(w, c, "Daily Life", cefr.code)
            }
        }
        return out
    }

    private fun extractClueFromExplanation(exp: String, prompt: String, word: String): String {
        val afterDash = exp.substringAfter("—", "").trim()
        if (afterDash.isNotBlank() && !afterDash.equals(word, ignoreCase = true)) {
            return afterDash.substringBefore(".").trim()
        }
        val quoted = Regex("[«\"„]([^»\"“]{2,40})[»\"“]").find(prompt)?.groupValues?.getOrNull(1)?.trim()
        if (!quoted.isNullOrBlank() && !quoted.equals(word, ignoreCase = true)) return quoted
        return prompt.replace(word, "", ignoreCase = true).trim().take(42)
    }

    private fun starterWordsFor(lang: LearningLanguage, ui: UiLanguage): List<Pair<String, String>> = when (lang) {
        LearningLanguage.RU -> listOf(
            "ПРИВЕТ" to if (ui == UiLanguage.AZ) "Salam" else "Hello",
            "ПОКА" to if (ui == UiLanguage.AZ) "Hələlik" else "Goodbye",
            "ДРУГ" to if (ui == UiLanguage.AZ) "Dost" else "Friend",
            "МАМА" to if (ui == UiLanguage.AZ) "Ana" else "Mom",
            "ПАПА" to if (ui == UiLanguage.AZ) "Ata" else "Dad",
            "ДОМ" to if (ui == UiLanguage.AZ) "Ev" else "House",
            "ВОДА" to if (ui == UiLanguage.AZ) "Su" else "Water",
            "ХЛЕБ" to if (ui == UiLanguage.AZ) "Çörək" else "Bread"
        )
        LearningLanguage.DE -> listOf(
            "HALLO" to if (ui == UiLanguage.AZ) "Salam" else "Hello",
            "HAUS" to if (ui == UiLanguage.AZ) "Ev" else "House",
            "BUCH" to if (ui == UiLanguage.AZ) "Kitab" else "Book",
            "APFEL" to if (ui == UiLanguage.AZ) "Alma" else "Apple",
            "FREUND" to if (ui == UiLanguage.AZ) "Dost" else "Friend",
            "BROT" to if (ui == UiLanguage.AZ) "Çörək" else "Bread",
            "NAME" to if (ui == UiLanguage.AZ) "Ad" else "Name"
        )
        LearningLanguage.TR -> listOf(
            "MERHABA" to if (ui == UiLanguage.AZ) "Salam" else "Hello",
            "KITAP" to if (ui == UiLanguage.AZ) "Kitab" else "Book",
            "ELMA" to if (ui == UiLanguage.AZ) "Alma" else "Apple",
            "OKUL" to if (ui == UiLanguage.AZ) "Məktəb" else "School",
            "ANNE" to if (ui == UiLanguage.AZ) "Ana" else "Mom",
            "BABA" to if (ui == UiLanguage.AZ) "Ata" else "Dad",
            "EKMEK" to if (ui == UiLanguage.AZ) "Çörək" else "Bread"
        )
        else -> listOf(
            "HELLO" to if (ui == UiLanguage.AZ) "Salam" else "Greeting",
            "HOME" to if (ui == UiLanguage.AZ) "Ev" else "Place you live",
            "BOOK" to if (ui == UiLanguage.AZ) "Kitab" else "Reading item",
            "WATER" to if (ui == UiLanguage.AZ) "Su" else "Drink",
            "APPLE" to if (ui == UiLanguage.AZ) "Alma" else "Red fruit",
            "FRIEND" to if (ui == UiLanguage.AZ) "Dost" else "Close companion",
            "MUSIC" to if (ui == UiLanguage.AZ) "Musiqi" else "Art of sound",
            "SMILE" to if (ui == UiLanguage.AZ) "Təbəssüm" else "Happy expression"
        )
    }

    fun generatePuzzle(
        pool: List<CrosswordWordItem>,
        lang: LearningLanguage,
        targetWordCount: Int = 6,
        excludeNormalized: Set<String> = emptySet()
    ): CrosswordPuzzle {
        val boardSize = 13
        val grid = Array(boardSize) { CharArray(boardSize) { ' ' } }
        val normalizedPool = pool
            .map { it to normalizeWord(it.word, lang) }
            .filter { (_, norm) -> norm.length in 3..9 }
            .distinctBy { it.second }
        val unused = normalizedPool.filter { (_, norm) -> norm !in excludeNormalized }
        val candidates = (if (unused.size >= 4) unused else normalizedPool)
            .shuffled()
            .take(40)

        if (candidates.isEmpty()) {
            return CrosswordPuzzle(0, 0, emptyList())
        }

        data class Placed(
            val item: CrosswordWordItem,
            val norm: String,
            val row: Int,
            val col: Int,
            val dir: CrosswordDirection
        )

        val placed = ArrayList<Placed>()
        // Anchor with a medium-long word near center
        val first = candidates.sortedByDescending { if (it.second.length in 5..7) 10 else it.second.length }.first()
        val startRow = boardSize / 2
        val startCol = ((boardSize - first.second.length) / 2).coerceAtLeast(0)
        first.second.forEachIndexed { i, ch -> grid[startRow][startCol + i] = ch }
        placed.add(Placed(first.first, first.second, startRow, startCol, CrosswordDirection.ACROSS))

        fun canPlace(norm: String, r: Int, c: Int, dir: CrosswordDirection): Int {
            val dr = if (dir == CrosswordDirection.DOWN) 1 else 0
            val dc = if (dir == CrosswordDirection.ACROSS) 1 else 0
            val endR = r + dr * (norm.length - 1)
            val endC = c + dc * (norm.length - 1)
            if (r < 0 || c < 0 || endR >= boardSize || endC >= boardSize) return -1

            // Cell immediately before start and after end must be empty
            val beforeR = r - dr
            val beforeC = c - dc
            if (beforeR in 0 until boardSize && beforeC in 0 until boardSize && grid[beforeR][beforeC] != ' ') return -1
            val afterR = endR + dr
            val afterC = endC + dc
            if (afterR in 0 until boardSize && afterC in 0 until boardSize && grid[afterR][afterC] != ' ') return -1

            var intersections = 0
            for (i in norm.indices) {
                val cr = r + dr * i
                val cc = c + dc * i
                val existing = grid[cr][cc]
                if (existing != ' ') {
                    if (existing != norm[i]) return -1
                    intersections++
                } else {
                    // Check perpendicular neighbors so words don't smear side-by-side
                    val n1r = cr + dc
                    val n1c = cc + dr
                    val n2r = cr - dc
                    val n2c = cc - dr
                    if (n1r in 0 until boardSize && n1c in 0 until boardSize && grid[n1r][n1c] != ' ') return -1
                    if (n2r in 0 until boardSize && n2c in 0 until boardSize && grid[n2r][n2c] != ' ') return -1
                }
            }
            return intersections
        }

        val remaining = candidates.filter { it.second != first.second }.toMutableList()
        var progress = true
        while (placed.size < targetWordCount && progress) {
            progress = false
            var bestPlacement: Pair<Int, Placed>? = null

            for ((candItem, candNorm) in remaining) {
                for (existing in placed) {
                    val newDir = if (existing.dir == CrosswordDirection.ACROSS) CrosswordDirection.DOWN else CrosswordDirection.ACROSS
                    existing.norm.forEachIndexed { eIdx, eChar ->
                        candNorm.forEachIndexed { cIdx, cChar ->
                            if (eChar == cChar) {
                                val r = if (newDir == CrosswordDirection.DOWN) existing.row - cIdx else existing.row + eIdx
                                val c = if (newDir == CrosswordDirection.ACROSS) existing.col - cIdx else existing.col + eIdx
                                val hits = canPlace(candNorm, r, c, newDir)
                                if (hits >= 1) {
                                    val score = hits * 10 - kotlin.math.abs(r - boardSize / 2) - kotlin.math.abs(c - boardSize / 2)
                                    if (bestPlacement == null || score > bestPlacement!!.first) {
                                        bestPlacement = score to Placed(candItem, candNorm, r, c, newDir)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            bestPlacement?.let { (_, p) ->
                val dr = if (p.dir == CrosswordDirection.DOWN) 1 else 0
                val dc = if (p.dir == CrosswordDirection.ACROSS) 1 else 0
                p.norm.forEachIndexed { i, ch -> grid[p.row + dr * i][p.col + dc * i] = ch }
                placed.add(p)
                remaining.removeAll { it.second == p.norm }
                progress = true
            }
        }

        // Trim empty outer margins
        var minR = boardSize
        var maxR = 0
        var minC = boardSize
        var maxC = 0
        for (p in placed) {
            val dr = if (p.dir == CrosswordDirection.DOWN) 1 else 0
            val dc = if (p.dir == CrosswordDirection.ACROSS) 1 else 0
            minR = minOf(minR, p.row)
            minC = minOf(minC, p.col)
            maxR = maxOf(maxR, p.row + dr * (p.norm.length - 1))
            maxC = maxOf(maxC, p.col + dc * (p.norm.length - 1))
        }

        val sortedPlaced = placed.sortedWith(compareBy({ it.row }, { it.col }, { if (it.dir == CrosswordDirection.ACROSS) 0 else 1 }))
        var nextNum = 1
        val coordToNumber = HashMap<Pair<Int, Int>, Int>()
        val entries = sortedPlaced.map { p ->
            val r = p.row - minR
            val c = p.col - minC
            val num = coordToNumber.getOrPut(r to c) { nextNum++ }
            CrosswordEntry(
                number = num,
                word = p.item.word,
                normalized = p.norm,
                clue = p.item.clue,
                topic = p.item.topic,
                cefr = p.item.cefr,
                row = r,
                col = c,
                direction = p.dir
            )
        }

        return CrosswordPuzzle(
            rows = (maxR - minR + 1).coerceAtLeast(1),
            cols = (maxC - minC + 1).coerceAtLeast(1),
            entries = entries
        )
    }
}

private fun crosswordTitle(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Krossvord"
    UiLanguage.EN -> "Crossword"
    UiLanguage.RU -> "Кроссворд"
    UiLanguage.DE -> "Kreuzworträtsel"
    UiLanguage.TR -> "Bulmaca"
    UiLanguage.FR -> "Mots croisés"
    UiLanguage.ES -> "Crucigrama"
    UiLanguage.IT -> "Cruciverba"
}

private fun crosswordLettersFor(
    activeWord: String,
    lang: LearningLanguage
): List<Char> {
    val extraAlphabet = when (lang) {
        LearningLanguage.DE -> "ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÜ"
        LearningLanguage.RU -> "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"
        LearningLanguage.TR -> "ABCÇDEFGĞHIİJKLMNOÖPRSŞTUÜVYZ"
        LearningLanguage.ES -> "ABCDEFGHIJKLMNÑOPQRSTUVWXYZ"
        LearningLanguage.IT -> "ABCDEFGHILMNOPQRSTUVZ"
        LearningLanguage.EL -> "ΑΒΓΔΕΖΗΘΙΚΛΜΝΞΟΠΡΣΤΥΦΧΨΩ"
        LearningLanguage.FR -> "ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÊÀÇ"
        LearningLanguage.AR -> "ابتثجحخدذرزسشصضطظعغفقكلمنهوي"
        LearningLanguage.EN -> "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    }.toList()

    val tiles = activeWord.toMutableList()
    val desiredSize = maxOf(10, activeWord.length + 3).coerceAtMost(14)
    val extras = extraAlphabet.filter { it !in tiles }.shuffled()
    var i = 0
    while (tiles.size < desiredSize && i < extras.size) {
        tiles.add(extras[i])
        i++
    }
    return tiles.shuffled()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CrosswordGameOverlay(
    cefr: CefrLevel,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    topicItems: List<TopicStudyItem> = emptyList(),
    onCompleted: (solvedWords: Int, totalWords: Int, xp: Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler {
        audioManager.stopSpeaking()
        onClose()
    }

    val totalStages = 5
    var currentStage by remember { mutableIntStateOf(1) }
    var roundSeed by remember { mutableIntStateOf(0) }
    val usedNormalized = remember(learningLanguage, cefr) { mutableStateListOf<String>() }
    var totalSolvedAcrossStages by remember { mutableIntStateOf(0) }
    var totalEntriesAcrossStages by remember { mutableIntStateOf(0) }
    var totalXpAcrossStages by remember { mutableIntStateOf(0) }

    val pool = remember(learningLanguage, cefr, uiLanguage, topicItems.size) {
        CrosswordGenerator.loadCrosswordPool(learningLanguage, cefr, uiLanguage, topicItems, 120)
    }
    val puzzle = remember(pool, roundSeed) {
        CrosswordGenerator.generatePuzzle(
            pool = pool,
            lang = learningLanguage,
            targetWordCount = 6,
            excludeNormalized = usedNormalized.toSet()
        )
    }

    val typedLetters = remember(puzzle) { mutableStateMapOf<Pair<Int, Int>, Char>() }
    val solvedIndices = remember(puzzle) { mutableStateMapOf<Int, Boolean>() }
    var activeEntryIndex by remember(puzzle) { mutableIntStateOf(0) }
    var activeCell by remember(puzzle) {
        mutableStateOf(puzzle.entries.firstOrNull()?.cells?.firstOrNull())
    }
    var wrongFlash by remember { mutableStateOf(false) }
    var hintsUsed by remember(puzzle) { mutableIntStateOf(0) }

    val entries = puzzle.entries
    val activeEntry = entries.getOrNull(activeEntryIndex)
    val activeCellsSet = remember(activeEntry) { activeEntry?.cells?.toSet().orEmpty() }
    val solvedCellsSet = remember(solvedIndices.size, entries) {
        val s = HashSet<Pair<Int, Int>>()
        entries.forEachIndexed { idx, e ->
            if (solvedIndices[idx] == true) s.addAll(e.cells)
        }
        s
    }

    val allSolved = entries.isNotEmpty() && solvedIndices.size == entries.size

    fun evaluateEntries(justFilledEntryIdx: Int? = null) {
        entries.forEachIndexed { idx, e ->
            if (solvedIndices[idx] != true) {
                val complete = e.cells.all { typedLetters[it] != null }
                if (complete) {
                    val matches = e.cells.indices.all { i -> typedLetters[e.cells[i]] == e.normalized[i] }
                    if (matches) {
                        solvedIndices[idx] = true
                        wrongFlash = false
                        audioManager.speak(e.word, learningLanguage, 0.95f)
                        // Jump to next unsolved entry
                        val nextIdx = entries.indices.firstOrNull { solvedIndices[it] != true }
                        if (nextIdx != null) {
                            activeEntryIndex = nextIdx
                            activeCell = entries[nextIdx].cells.firstOrNull { typedLetters[it] == null }
                                ?: entries[nextIdx].cells.firstOrNull()
                        }
                    } else if (idx == justFilledEntryIdx) {
                        wrongFlash = true
                    }
                }
            }
        }
    }

    fun selectCell(coord: Pair<Int, Int>) {
        val matching = entries.mapIndexedNotNull { idx, e -> if (coord in e.cells) idx else null }
        if (matching.isEmpty()) return
        wrongFlash = false
        if (coord == activeCell && matching.size > 1) {
            val curPos = matching.indexOf(activeEntryIndex)
            activeEntryIndex = matching[(curPos + 1) % matching.size]
        } else if (activeEntryIndex !in matching) {
            activeEntryIndex = matching.first()
        }
        activeCell = coord
    }

    fun inputLetter(ch: Char) {
        val entry = activeEntry ?: return
        val cell = activeCell ?: entry.cells.firstOrNull { it !in solvedCellsSet } ?: return
        if (cell in solvedCellsSet) {
            val nextFree = entry.cells.firstOrNull { it !in solvedCellsSet && typedLetters[it] == null }
            if (nextFree != null) {
                typedLetters[nextFree] = ch
                activeCell = nextFree
            }
        } else {
            typedLetters[cell] = ch
        }
        wrongFlash = false

        // Move cursor to next empty unlocked cell in active word
        val curIdx = entry.cells.indexOf(activeCell)
        val nextEmpty = (entry.cells.drop(curIdx + 1) + entry.cells.take(curIdx + 1))
            .firstOrNull { it !in solvedCellsSet && typedLetters[it] == null }
        if (nextEmpty != null) activeCell = nextEmpty

        evaluateEntries(justFilledEntryIdx = activeEntryIndex)
    }

    fun backspace() {
        val entry = activeEntry ?: return
        wrongFlash = false
        val cell = activeCell
        if (cell != null && cell !in solvedCellsSet && typedLetters[cell] != null) {
            typedLetters.remove(cell)
            return
        }
        val curIdx = if (cell != null) entry.cells.indexOf(cell) else entry.cells.lastIndex
        val prevEditable = entry.cells.take(curIdx.coerceAtLeast(0)).lastOrNull { it !in solvedCellsSet && typedLetters[it] != null }
            ?: entry.cells.lastOrNull { it !in solvedCellsSet && typedLetters[it] != null }
        if (prevEditable != null) {
            typedLetters.remove(prevEditable)
            activeCell = prevEditable
        }
    }

    fun revealHintLetter() {
        val entry = activeEntry ?: return
        val targetCell = activeCell?.takeIf { it in entry.cells && it !in solvedCellsSet && typedLetters[it] != puzzle.solutionMap[it] }
            ?: entry.cells.firstOrNull { it !in solvedCellsSet && typedLetters[it] != puzzle.solutionMap[it] }
            ?: return
        val correctChar = puzzle.solutionMap[targetCell] ?: return
        typedLetters[targetCell] = correctChar
        hintsUsed++
        wrongFlash = false
        activeCell = entry.cells.firstOrNull { it !in solvedCellsSet && typedLetters[it] == null } ?: targetCell
        evaluateEntries(justFilledEntryIdx = activeEntryIndex)
    }

    val keyboardTiles = remember(activeEntryIndex, puzzle) {
        if (activeEntry == null) emptyList() else crosswordLettersFor(activeEntry.normalized, learningLanguage)
    }

    LaunchedEffect(activeEntryIndex, puzzle) {
        wrongFlash = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        audioManager.stopSpeaking()
                        onClose()
                    },
                    modifier = Modifier.testTag("crossword_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Geri", modifier = Modifier.size(28.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = crosswordTitle(uiLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${learningLanguage.code.uppercase()} • ${cefr.code} • Mərhələ $currentStage/$totalStages",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = EmeraldPrimary.copy(alpha = 0.20f),
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Text(
                        text = "${solvedIndices.size}/${entries.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = { revealHintLetter() },
                    modifier = Modifier.testTag("crossword_hint_btn")
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = "İpucu", tint = AmberGold)
                }
            }

            if (entries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        BulbulMascot(emotion = MascotEmotion.THINKING, size = 90.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Bu səviyyə üçün krossvord sözləri tapılmadı.",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        BulbulTactileButton(text = "Geri", onClick = onClose)
                    }
                }
                return@Column
            }

            val progress = solvedIndices.size.toFloat() / entries.size.toFloat()
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                BulbulSlimProgressBar(progress = progress.coerceAtLeast(0.04f), color = AmberGold, height = 7.dp)
            }

            if (allSolved) {
                val stageXp = (entries.size * 10 - hintsUsed * 2).coerceAtLeast(25)
                val grandSolved = totalSolvedAcrossStages + entries.size
                val grandTotal = totalEntriesAcrossStages + entries.size
                val grandXp = totalXpAcrossStages + stageXp
                val hasNextStage = currentStage < totalStages

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    BulbulMascot(emotion = MascotEmotion.CELEBRATE, size = 120.dp)
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = AmberGold.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(
                            text = "Mərhələ $currentStage / $totalStages",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (hasNextStage) {
                            "Mərhələ $currentStage tamamlandı! 🎉"
                        } else {
                            "Bütün $totalStages mərhələ tamamlandı! 🏆"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (hasNextStage) {
                            "${entries.size} söz tapıldı • +$stageXp XP (Ümumi: $grandXp XP)"
                        } else {
                            "$grandSolved söz tapıldı • +$grandXp XP"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth()) {
                        BulbulSlimProgressBar(
                            progress = currentStage.toFloat() / totalStages.toFloat(),
                            color = EmeraldPrimary,
                            height = 8.dp
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    if (hasNextStage) {
                        BulbulTactileButton(
                            text = "Növbəti mərhələ (${currentStage + 1}/$totalStages)",
                            containerColor = SkyAzure,
                            lipColor = SkyAzureDark,
                            onClick = {
                                usedNormalized.addAll(entries.map { it.normalized })
                                totalSolvedAcrossStages = grandSolved
                                totalEntriesAcrossStages = grandTotal
                                totalXpAcrossStages = grandXp
                                currentStage++
                                roundSeed++
                            },
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .fillMaxWidth()
                                .testTag("crossword_next_stage_btn")
                        )
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onCompleted(grandSolved, grandTotal, grandXp) }
                                .testTag("crossword_finish_early_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.CheckCircle, null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Bitir və XP al", fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                            }
                        }
                    } else {
                        BulbulTactileButton(
                            text = "Bitir və XP al",
                            containerColor = EmeraldPrimary,
                            lipColor = EmeraldDark,
                            onClick = { onCompleted(grandSolved, grandTotal, grandXp) },
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .fillMaxWidth()
                                .testTag("crossword_finish_btn")
                        )
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.5.dp, SkyAzure.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    usedNormalized.clear()
                                    totalSolvedAcrossStages = 0
                                    totalEntriesAcrossStages = 0
                                    totalXpAcrossStages = 0
                                    currentStage = 1
                                    roundSeed++
                                }
                                .testTag("crossword_replay_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Refresh, null, tint = SkyAzure, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Yenidən oyna (5 mərhələ)", fontWeight = FontWeight.ExtraBold, color = SkyAzure)
                            }
                        }
                    }
                }
                return@Column
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Active Clue Card with 3D Cartoon Visual
                activeEntry?.let { entry ->
                    val wordDrawable = remember(entry.word, entry.clue, learningLanguage) {
                        WordVisualCatalog.drawableForWord(entry.word, entry.clue, entry.topic, language = learningLanguage.code)
                    }
                    val wordEmoji = remember(entry.word, entry.clue, learningLanguage) {
                        WordVisualCatalog.emojiForWord(entry.word, entry.clue, entry.topic, "🧩", language = learningLanguage.code, useTopicFallback = false)
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.5.dp, if (wrongFlash) BerryCoral else SkyAzure.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .testTag("crossword_clue_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WordIllustrationCard(
                                emoji = wordEmoji,
                                accentColor = if (entry.direction == CrosswordDirection.ACROSS) SkyAzure else AmberGold,
                                drawableRes = wordDrawable,
                                badgeText = "${entry.number}${entry.direction.arrow}",
                                cardSize = 78.dp,
                                emojiSize = 36.sp,
                                onClick = { audioManager.speak(entry.word, learningLanguage, 0.95f) }
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${entry.number} ${if (entry.direction == CrosswordDirection.ACROSS) "Üfüqi" else "Şaquli"} • ${entry.normalized.length} hərf",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (wrongFlash) BerryCoral else SkyAzure
                                )
                                Text(
                                    text = entry.clue,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (wrongFlash) {
                                    Text(
                                        text = "Söz uyğun gəlmir — hərfləri yoxla!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BerryCoral,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = CircleShape,
                                    color = SkyAzure,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { audioManager.speak(entry.word, learningLanguage, 0.95f) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, "Dinlə", tint = Color.White, modifier = Modifier.size(22.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick word-clue selector chips
                LazyRow(
                    modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(entries.indices.toList()) { idx ->
                        val e = entries[idx]
                        val isSolved = solvedIndices[idx] == true
                        val isActive = idx == activeEntryIndex
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isSolved -> EmeraldPrimary.copy(alpha = 0.2f)
                                isActive -> AmberGold.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                if (isActive) 1.5.dp else 1.dp,
                                when {
                                    isSolved -> EmeraldPrimary
                                    isActive -> AmberGold
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                }
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    activeEntryIndex = idx
                                    activeCell = e.cells.firstOrNull { it !in solvedCellsSet && typedLetters[it] == null }
                                        ?: e.cells.firstOrNull()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isSolved) {
                                    Icon(Icons.Default.CheckCircle, null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = "${e.number}${e.direction.arrow}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSolved) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Dynamic Crossword Grid
                BoxWithConstraints(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val gap = 4.dp
                    val rawCell = (maxWidth - gap * (puzzle.cols - 1)) / puzzle.cols.coerceAtLeast(1)
                    val cellSize = rawCell.coerceIn(30.dp, 48.dp)

                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        for (r in 0 until puzzle.rows) {
                            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                for (c in 0 until puzzle.cols) {
                                    val coord = r to c
                                    val hasLetter = puzzle.solutionMap.containsKey(coord)
                                    if (!hasLetter) {
                                        Spacer(Modifier.size(cellSize))
                                    } else {
                                        val isSolved = coord in solvedCellsSet
                                        val isActiveCell = coord == activeCell
                                        val isInActiveWord = coord in activeCellsSet
                                        val letter = typedLetters[coord]
                                        val startNum = puzzle.cellStartNumbers[coord]

                                        val bg by animateColorAsState(
                                            when {
                                                isSolved -> EmeraldPrimary.copy(alpha = 0.28f)
                                                wrongFlash && isInActiveWord -> BerryCoral.copy(alpha = 0.22f)
                                                isActiveCell -> AmberGold.copy(alpha = 0.34f)
                                                isInActiveWord -> SkyAzure.copy(alpha = 0.22f)
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            label = "cw_cell_bg"
                                        )
                                        val borderCol = when {
                                            isSolved -> EmeraldPrimary
                                            wrongFlash && isInActiveWord -> BerryCoral
                                            isActiveCell -> AmberGold
                                            isInActiveWord -> SkyAzure
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = bg,
                                            border = BorderStroke(if (isActiveCell || isSolved) 2.dp else 1.dp, borderCol),
                                            modifier = Modifier
                                                .size(cellSize)
                                                .clip(RoundedCornerShape(9.dp))
                                                .clickable { selectCell(coord) }
                                        ) {
                                            Box(modifier = Modifier.fillMaxSize()) {
                                                if (startNum != null) {
                                                    Text(
                                                        text = startNum.toString(),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier
                                                            .align(Alignment.TopStart)
                                                            .padding(start = 3.dp, top = 1.dp)
                                                    )
                                                }
                                                Text(
                                                    text = letter?.toString().orEmpty(),
                                                    fontSize = if (cellSize < 36.dp) 14.sp else 18.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isSolved) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom tactile letter keyboard for the active word
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        keyboardTiles.forEach { ch ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { inputLetter(ch) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = ch.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SkyAzure.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    activeEntry?.let { audioManager.speak(it.word, learningLanguage, 0.7f) }
                                }
                                .padding(horizontal = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SlowMotionVideo, "Yavaş dinlə", tint = SkyAzure, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("0.7x", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SkyAzure)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmberGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { revealHintLetter() }
                                .padding(horizontal = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lightbulb, "Hərf aç", tint = AmberGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hərf aç", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AmberGold)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { backspace() }
                                .padding(horizontal = 14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.Backspace, "Sil", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sil", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
