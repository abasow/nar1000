package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.CartoonConceptBanner
import com.example.ui.components.MascotEmotion
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyAzure
import java.util.Locale

/**
 * The 8 sentence-learning games inspired by the user's screenshot that are NOT
 * already duplicated in the Interactive Topic Hub (skipped: Dinlə & seç, Dinlə & yaz, Qarışıq oyun).
 */
enum class SentenceGameMode(
    val id: String,
    val titleAz: String,
    val accent: Color,
    val icon: ImageVector
) {
    CROSSWORD("crossword", "Krossvord", Color(0xFF14B8A6), Icons.Default.GridOn),
    CHOOSE_SENTENCE("choose_sentence", "Cümləni seçin", Color(0xFF84CC16), Icons.Default.Image),
    TRANSLATE_LISTEN("translate_listen", "Tərcümə et & dinlə", Color(0xFF60A5FA), Icons.Default.HeadsetMic),
    FILL_BLANKS("fill_blanks", "Boş sahələri doldurun", Color(0xFFF59E0B), Icons.Default.HelpOutline),
    COMPLETE_SENTENCE("complete_sentence", "Cümlələri tamamlayın", Color(0xFF4ADE80), Icons.Default.Extension),
    MATCH_SENTENCES("match_sentences", "Cümlələri uyğunlaşdırın", Color(0xFF2DD4BF), Icons.AutoMirrored.Filled.CompareArrows),
    FIND_ERROR("find_error", "Səhvi tap", Color(0xFFF97316), Icons.Default.FindInPage),
    TRANSLATE_BUILD("translate_build", "Cümlələri tərcümə edin", Color(0xFF38BDF8), Icons.Default.Translate),
    BUILD_SENTENCE("build_sentence", "Cümlələr qurun", Color(0xFFA3E635), Icons.Default.Layers);

    fun title(ui: UiLanguage): String = when (ui) {
        UiLanguage.AZ -> titleAz
        UiLanguage.EN -> when (this) {
            CROSSWORD -> "Crossword"
            CHOOSE_SENTENCE -> "Choose the sentence"
            TRANSLATE_LISTEN -> "Translate & listen"
            FILL_BLANKS -> "Fill in the blanks"
            COMPLETE_SENTENCE -> "Complete sentences"
            MATCH_SENTENCES -> "Match sentences"
            FIND_ERROR -> "Find the error"
            TRANSLATE_BUILD -> "Translate sentences"
            BUILD_SENTENCE -> "Build sentences"
        }
        UiLanguage.RU -> when (this) {
            CROSSWORD -> "Кроссворд"
            CHOOSE_SENTENCE -> "Выберите предложение"
            TRANSLATE_LISTEN -> "Переведи и слушай"
            FILL_BLANKS -> "Заполните пропуски"
            COMPLETE_SENTENCE -> "Дополните предложения"
            MATCH_SENTENCES -> "Сопоставьте фразы"
            FIND_ERROR -> "Найдите ошибку"
            TRANSLATE_BUILD -> "Переведите фразы"
            BUILD_SENTENCE -> "Составьте предложения"
        }
        UiLanguage.DE -> when (this) {
            CROSSWORD -> "Kreuzworträtsel"
            CHOOSE_SENTENCE -> "Satz wählen"
            TRANSLATE_LISTEN -> "Übersetzen & hören"
            FILL_BLANKS -> "Lücken füllen"
            COMPLETE_SENTENCE -> "Sätze ergänzen"
            MATCH_SENTENCES -> "Sätze zuordnen"
            FIND_ERROR -> "Fehler finden"
            TRANSLATE_BUILD -> "Sätze übersetzen"
            BUILD_SENTENCE -> "Sätze bauen"
        }
        UiLanguage.TR -> when (this) {
            CROSSWORD -> "Bulmaca"
            CHOOSE_SENTENCE -> "Cümleyi seçin"
            TRANSLATE_LISTEN -> "Çevir ve dinle"
            FILL_BLANKS -> "Boşlukları doldurun"
            COMPLETE_SENTENCE -> "Cümleleri tamamlayın"
            MATCH_SENTENCES -> "Cümleleri eşleştirin"
            FIND_ERROR -> "Hatayı bul"
            TRANSLATE_BUILD -> "Cümleleri çevirin"
            BUILD_SENTENCE -> "Cümle kurun"
        }
        UiLanguage.FR -> when (this) {
            CROSSWORD -> "Mots croisés"
            CHOOSE_SENTENCE -> "Choisir la phrase"
            TRANSLATE_LISTEN -> "Traduire et écouter"
            FILL_BLANKS -> "Remplir les blancs"
            COMPLETE_SENTENCE -> "Compléter les phrases"
            MATCH_SENTENCES -> "Associer les phrases"
            FIND_ERROR -> "Trouver l'erreur"
            TRANSLATE_BUILD -> "Traduire les phrases"
            BUILD_SENTENCE -> "Construire des phrases"
        }
        UiLanguage.ES -> when (this) {
            CROSSWORD -> "Crucigrama"
            CHOOSE_SENTENCE -> "Elige la frase"
            TRANSLATE_LISTEN -> "Traducir y escuchar"
            FILL_BLANKS -> "Rellenar espacios"
            COMPLETE_SENTENCE -> "Completar frases"
            MATCH_SENTENCES -> "Emparejar frases"
            FIND_ERROR -> "Encuentra el error"
            TRANSLATE_BUILD -> "Traducir frases"
            BUILD_SENTENCE -> "Construir frases"
        }
        UiLanguage.IT -> when (this) {
            CROSSWORD -> "Cruciverba"
            CHOOSE_SENTENCE -> "Scegli la frase"
            TRANSLATE_LISTEN -> "Traduci e ascolta"
            FILL_BLANKS -> "Riempi gli spazi"
            COMPLETE_SENTENCE -> "Completa le frasi"
            MATCH_SENTENCES -> "Abbina le frasi"
            FIND_ERROR -> "Trova l'errore"
            TRANSLATE_BUILD -> "Traduci le frasi"
            BUILD_SENTENCE -> "Costruisci frasi"
        }
    }
}

data class SentenceChallengeItem(
    val sentence: String,
    val translation: String,
    val topic: String
)

object SentenceGameDataBuilder {
    private val AZ_ONLY_CHARS = Regex("[əƏğĞşŞ]")
    private val CYRILLIC_RE = Regex("[\\u0400-\\u04FF]")
    private val GREEK_RE = Regex("[\\u0370-\\u03FF\\u1F00-\\u1FFF]")
    private val ARABIC_RE = Regex("[\\u0600-\\u06FF]")
    private val LATIN_RE = Regex("[A-Za-z]")

    private fun isPureTargetSentence(sent: String, lang: LearningLanguage): Boolean {
        val s = sent.trim()
        if (s.isBlank() || s.contains(" + ") || s.contains("—") || s.contains("AZ:")) return false
        return when (lang) {
            LearningLanguage.RU -> CYRILLIC_RE.containsMatchIn(s) && !AZ_ONLY_CHARS.containsMatchIn(s) && !LATIN_RE.containsMatchIn(s)
            LearningLanguage.EL -> GREEK_RE.containsMatchIn(s) && !AZ_ONLY_CHARS.containsMatchIn(s) && !CYRILLIC_RE.containsMatchIn(s)
            LearningLanguage.AR -> ARABIC_RE.containsMatchIn(s) && !AZ_ONLY_CHARS.containsMatchIn(s) && !LATIN_RE.containsMatchIn(s) && !CYRILLIC_RE.containsMatchIn(s)
            LearningLanguage.TR -> !CYRILLIC_RE.containsMatchIn(s) && !ARABIC_RE.containsMatchIn(s) && !s.contains('ə') && !s.contains('Ə')
            LearningLanguage.EN,
            LearningLanguage.DE,
            LearningLanguage.FR,
            LearningLanguage.ES,
            LearningLanguage.IT -> !AZ_ONLY_CHARS.containsMatchIn(s) && !CYRILLIC_RE.containsMatchIn(s) && !ARABIC_RE.containsMatchIn(s) && !GREEK_RE.containsMatchIn(s)
        }
    }

    fun loadSentencePool(
        lang: LearningLanguage,
        cefr: CefrLevel,
        ui: UiLanguage,
        limit: Int = 60
    ): List<SentenceChallengeItem> {
        val chapters = CurriculumCatalog.getChaptersForLanguage(lang)
        val sortedChapters = chapters.sortedBy { if (it.cefrLevel == cefr) 0 else 1 }
        val seen = HashSet<String>()
        val out = ArrayList<SentenceChallengeItem>(limit)

        for (ch in sortedChapters) {
            for (lesson in ch.lessons) {
                // Prefer real briefing reading sentences if pure target language & compact
                val reading = lesson.briefing?.readingText?.trim().orEmpty()
                val readingTr = lesson.briefing?.readingTranslationAz?.trim().orEmpty()
                if (reading.split(' ').size in 3..12 &&
                    isPureTargetSentence(reading, lang) &&
                    readingTr.isNotBlank() &&
                    !readingTr.contains("—")
                ) {
                    val key = reading.lowercase(Locale.ROOT)
                    if (seen.add(key)) {
                        out.add(SentenceChallengeItem(reading, readingTr, ch.topic))
                    }
                }
                // Pull real SENTENCE_ORDER / SPEAKING_REPEAT sentences using the ACTUAL target sentence
                // (In EN/DE/RU SENTENCE_ORDER rows, ex.targetText is the AZ prompt while ex.correctAnswer is the target sentence!)
                for (ex in lesson.exercises) {
                    if (ex.type == ExerciseType.SENTENCE_ORDER || ex.type == ExerciseType.SPEAKING_REPEAT) {
                        val sent = when (ex.type) {
                            ExerciseType.SENTENCE_ORDER -> ex.correctAnswer.trim().ifBlank { ex.audioText.trim() }
                            else -> ex.audioText.trim().ifBlank { ex.targetText.trim() }
                        }
                        val words = sent.split(Regex("\\s+")).filter { it.isNotBlank() }
                        if (words.size in 3..12 && isPureTargetSentence(sent, lang)) {
                            val rawTr = when {
                                ex.type == ExerciseType.SENTENCE_ORDER && ex.targetText.isNotBlank() && !isPureTargetSentence(ex.targetText, lang) ->
                                    ex.targetText.trim().replace(" + ", ", ")
                                else -> extractCleanTranslation(ex.prompt(ui), ex.explanation(ui))
                            }
                            if (rawTr.isNotBlank() &&
                                !rawTr.equals(sent, ignoreCase = true) &&
                                !rawTr.contains(" + ")
                            ) {
                                val key = sent.lowercase(Locale.ROOT)
                                if (seen.add(key)) {
                                    out.add(SentenceChallengeItem(sent, rawTr, ex.topic.ifBlank { ch.topic }))
                                }
                            }
                        }
                    }
                    if (out.size >= limit) return out
                }
            }
        }
        return out
    }

    private fun extractCleanTranslation(prompt: String, explanation: String): String {
        val quoted = Regex("[«\"„]([^»\"“]{3,90})[»\"“]").find(prompt)?.groupValues?.getOrNull(1)?.trim()
        if (!quoted.isNullOrBlank()) return quoted
        val paren = Regex("\\(([^()]{3,90})\\)").find(prompt)?.groupValues?.getOrNull(1)?.trim()
        if (!paren.isNullOrBlank()) return paren
        return explanation.substringBefore("—").trim().take(70)
    }

    fun tokenize(text: String): List<String> =
        text.trim()
            .split(Regex("\\s+"))
            .map { it.trim('.', ',', '!', '?', '؟', '،', '«', '»', '"', '\'', ':', ';') }
            .filter { it.isNotBlank() }

    fun corruptSentenceForErrorGame(
        sentence: String,
        distractorPool: List<String>
    ): Pair<List<String>, Pair<Int, String>> {
        val tokens = tokenize(sentence)
        if (tokens.size < 2) {
            return listOf(sentence, "???") to (1 to sentence)
        }
        val wrongIdx = (tokens.size / 2).coerceIn(0, tokens.lastIndex)
        val original = tokens[wrongIdx]
        val replacement = distractorPool
            .asSequence()
            .flatMap { tokenize(it).asSequence() }
            .firstOrNull {
                it.length >= 2 &&
                    !it.equals(original, ignoreCase = true) &&
                    !AZ_ONLY_CHARS.containsMatchIn(it) &&
                    tokens.none { t -> t.equals(it, ignoreCase = true) }
            } ?: if (original.length > 3) original.reversed() else "${original}s"
        val corrupted = tokens.toMutableList().apply { this[wrongIdx] = replacement }
        return corrupted to (wrongIdx to original)
    }
}

@Composable
fun SentenceGamesHubView(
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    defaultCefr: CefrLevel,
    onLaunchGame: (SentenceGameMode, CefrLevel) -> Unit
) {
    var selectedCefr by remember(defaultCefr) { mutableStateOf(defaultCefr) }
    val sectionTitle = when (uiLanguage) {
        UiLanguage.AZ -> "Cümlə öyrənmə oyunları"
        UiLanguage.EN -> "Sentence learning games"
        UiLanguage.RU -> "Игры с предложениями"
        UiLanguage.DE -> "Satz-Lernspiele"
        UiLanguage.TR -> "Cümle öğrenme oyunları"
        UiLanguage.FR -> "Jeux de phrases"
        UiLanguage.ES -> "Juegos de frases"
        UiLanguage.IT -> "Giochi di frasi"
    }
    val gamesCountBadge = when (uiLanguage) {
        UiLanguage.AZ -> "${SentenceGameMode.entries.size} oyun"
        UiLanguage.EN -> "${SentenceGameMode.entries.size} games"
        UiLanguage.RU -> "${SentenceGameMode.entries.size} игр"
        UiLanguage.DE -> "${SentenceGameMode.entries.size} Spiele"
        UiLanguage.TR -> "${SentenceGameMode.entries.size} oyun"
        UiLanguage.FR -> "${SentenceGameMode.entries.size} jeux"
        UiLanguage.ES -> "${SentenceGameMode.entries.size} juegos"
        UiLanguage.IT -> "${SentenceGameMode.entries.size} giochi"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("sentence_games_hub"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = sectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(
                            text = gamesCountBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                // Compact CEFR level chips
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(CefrLevel.entries) { lvl ->
                        FilterChip(
                            selected = selectedCefr == lvl,
                            onClick = { selectedCefr = lvl },
                            label = { Text(lvl.code, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("sentence_game_cefr_${lvl.code}")
                        )
                    }
                }
            }
        }

        items(SentenceGameMode.entries) { mode ->
            val cardBg = MaterialTheme.colorScheme.surface
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onLaunchGame(mode, selectedCefr) }
                    .testTag("sentence_game_card_${mode.id}"),
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = BorderStroke(1.5.dp, SkyAzure.copy(alpha = 0.65f)),
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(mode.accent.copy(alpha = 0.25f), mode.accent.copy(alpha = 0.08f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = mode.icon,
                            contentDescription = mode.title(uiLanguage),
                            tint = mode.accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = mode.title(uiLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceGamePlayerOverlay(
    mode: SentenceGameMode,
    cefr: CefrLevel,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onCompleted: (correct: Int, total: Int, xp: Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler {
        audioManager.stopSpeaking()
        onClose()
    }

    val pool = remember(learningLanguage, cefr, uiLanguage) {
        SentenceGameDataBuilder.loadSentencePool(learningLanguage, cefr, uiLanguage, 60)
    }
    val sessionItems = remember(pool, mode) {
        pool.shuffled().take(if (mode == SentenceGameMode.MATCH_SENTENCES) 6 else 8)
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var lastCorrect by remember { mutableStateOf(false) }
    var feedbackNote by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    audioManager.stopSpeaking()
                    onClose()
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Geri", modifier = Modifier.size(28.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mode.title(uiLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${learningLanguage.code.uppercase()} • ${cefr.code}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = AmberGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = "$correctCount ✓",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (sessionItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        BulbulMascot(emotion = MascotEmotion.THINKING, size = 84.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Bu səviyyə üçün kifayət qədər cümlə tapılmadı.",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        BulbulTactileButton(text = "Geri", onClick = onClose)
                    }
                }
                return@Column
            }

            if (finished) {
                val total = sessionItems.size.coerceAtLeast(1)
                val xp = (correctCount * 12).coerceAtLeast(15)
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    BulbulMascot(emotion = if (correctCount >= total / 2) MascotEmotion.CELEBRATE else MascotEmotion.HAPPY_FLAP, size = 110.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Əla! $correctCount / $total düzgün",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "+$xp XP qazandın",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldDark,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(24.dp))
                    BulbulTactileButton(
                        text = "Bitir və XP al",
                        containerColor = EmeraldPrimary,
                        lipColor = EmeraldDark,
                        onClick = { onCompleted(correctCount, total, xp) },
                        modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth()
                    )
                }
                return@Column
            }

            if (mode == SentenceGameMode.MATCH_SENTENCES) {
                MatchSentencesGameBody(
                    items = sessionItems.take(4),
                    learningLanguage = learningLanguage,
                    audioManager = audioManager,
                    onAllMatched = {
                        correctCount = 4
                        finished = true
                    }
                )
                return@Column
            }

            if (mode == SentenceGameMode.COMPLETE_SENTENCE) {
                CompleteSplitSentencesGameBody(
                    items = sessionItems.take(4),
                    learningLanguage = learningLanguage,
                    audioManager = audioManager,
                    onAllMatched = {
                        correctCount = 4
                        finished = true
                    }
                )
                return@Column
            }

            val progress = (currentIndex.toFloat() + if (answered) 1f else 0f) / sessionItems.size.toFloat()
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                BulbulSlimProgressBar(progress = progress.coerceIn(0f, 1f), color = mode.accent)
            }

            val current = sessionItems[currentIndex]

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                    AnimatedContent(
                        targetState = currentIndex,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "sentence_game_q"
                    ) { qIdx ->
                        val item = sessionItems[qIdx]
                        val others = remember(qIdx, pool) {
                            pool.filter { it.sentence != item.sentence }.shuffled().take(3)
                        }
                        when (mode) {
                            SentenceGameMode.CHOOSE_SENTENCE -> {
                                val opts = remember(qIdx) { (listOf(item.sentence) + others.map { it.sentence }.take(2)).shuffled() }
                                SentenceMcqPane(
                                    badge = "Tərcüməyə uyğun cümləni seç",
                                    mainText = item.translation,
                                    topic = item.topic,
                                    audioForBanner = item.sentence,
                                    accentColor = mode.accent,
                                    options = opts,
                                    correct = item.sentence,
                                    answered = answered,
                                    showAudioBeforeAnswer = false,
                                    audioText = "",
                                    learningLanguage = learningLanguage,
                                    audioManager = audioManager,
                                    onAnswer = { picked ->
                                        val ok = picked == item.sentence
                                        lastCorrect = ok; answered = true
                                        if (ok) correctCount++
                                        feedbackNote = "${item.sentence} — ${item.translation}"
                                    }
                                )
                            }

                            SentenceGameMode.TRANSLATE_LISTEN -> {
                                val opts = remember(qIdx) { (listOf(item.sentence) + others.map { it.sentence }.take(2)).shuffled() }
                                TranslateAndListenAudioPane(
                                    item = item,
                                    options = opts,
                                    answered = answered,
                                    accentColor = mode.accent,
                                    learningLanguage = learningLanguage,
                                    audioManager = audioManager,
                                    onAnswer = { picked ->
                                        val ok = picked == item.sentence
                                        lastCorrect = ok; answered = true
                                        if (ok) correctCount++
                                        feedbackNote = "${item.sentence} — ${item.translation}"
                                    }
                                )
                            }

                            SentenceGameMode.FILL_BLANKS -> {
                                val tokens = remember(qIdx) { SentenceGameDataBuilder.tokenize(item.sentence) }
                                val blankIdx = (tokens.size / 2).coerceIn(0, tokens.lastIndex)
                                val missing = tokens[blankIdx]
                                FillBlanksLetterTilePane(
                                    item = item,
                                    tokens = tokens,
                                    blankIdx = blankIdx,
                                    missingWord = missing,
                                    accentColor = mode.accent,
                                    learningLanguage = learningLanguage,
                                    audioManager = audioManager,
                                    answered = answered,
                                    onCheck = { typed ->
                                        val ok = typed.equals(missing, ignoreCase = true)
                                        lastCorrect = ok; answered = true
                                        if (ok) correctCount++
                                        feedbackNote = item.sentence
                                    }
                                )
                            }

                            SentenceGameMode.FIND_ERROR -> {
                                val corrupt = remember(qIdx) {
                                    SentenceGameDataBuilder.corruptSentenceForErrorGame(
                                        item.sentence,
                                        others.map { it.sentence }
                                    )
                                }
                                val wrongIdx = corrupt.second.first
                                val originalWord = corrupt.second.second
                                FindErrorSentencePane(
                                    item = item,
                                    tokens = corrupt.first,
                                    wrongIndex = wrongIdx,
                                    accentColor = mode.accent,
                                    answered = answered,
                                    onPickIndex = { idx ->
                                        val ok = idx == wrongIdx
                                        lastCorrect = ok; answered = true
                                        if (ok) correctCount++
                                        feedbackNote = "Düzgün söz: «$originalWord» → ${item.sentence}"
                                    }
                                )
                            }

                            SentenceGameMode.TRANSLATE_BUILD -> {
                                val targetTokens = remember(qIdx) { SentenceGameDataBuilder.tokenize(item.sentence) }
                                WordTileBuilderPane(
                                    badge = "Cümləni tərcümə et",
                                    promptText = item.translation,
                                    topic = item.topic,
                                    targetTokens = targetTokens,
                                    accentColor = mode.accent,
                                    audioText = item.sentence,
                                    learningLanguage = learningLanguage,
                                    audioManager = audioManager,
                                    answered = answered,
                                    onCheck = { built ->
                                        val ok = built.equals(targetTokens.joinToString(" "), ignoreCase = true)
                                        lastCorrect = ok; answered = true
                                        if (ok) correctCount++
                                        feedbackNote = item.sentence
                                    }
                                )
                            }

                            SentenceGameMode.BUILD_SENTENCE -> {
                                val targetTokens = remember(qIdx) { SentenceGameDataBuilder.tokenize(item.sentence) }
                                WordTileBuilderPane(
                                    badge = "Cümləni qur",
                                    promptText = item.translation,
                                    topic = item.topic,
                                    targetTokens = targetTokens,
                                    accentColor = mode.accent,
                                    audioText = item.sentence,
                                    learningLanguage = learningLanguage,
                                    audioManager = audioManager,
                                    answered = answered,
                                    onCheck = { built ->
                                        val ok = built.equals(targetTokens.joinToString(" "), ignoreCase = true)
                                        lastCorrect = ok; answered = true
                                        if (ok) correctCount++
                                        feedbackNote = item.sentence
                                    }
                                )
                            }

                            else -> Unit
                        }
                    }
                }

                if (answered) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = (if (lastCorrect) EmeraldPrimary else BerryCoral).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, if (lastCorrect) EmeraldPrimary else BerryCoral),
                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (lastCorrect) "Düzgündür! ✓" else "Səhvdir — düzgün cavab:",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (lastCorrect) EmeraldDark else BerryCoral
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(feedbackNote, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    BulbulTactileButton(
                        text = if (currentIndex + 1 < sessionItems.size) "Növbəti" else "Nəticə",
                        containerColor = if (lastCorrect) EmeraldPrimary else SkyAzure,
                        lipColor = if (lastCorrect) EmeraldDark else RoyalPurple,
                        onClick = {
                            if (currentIndex + 1 < sessionItems.size) {
                                currentIndex++
                                answered = false
                                lastCorrect = false
                                feedbackNote = ""
                            } else {
                                finished = true
                            }
                        },
                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().testTag("sentence_game_next_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun SentenceMcqPane(
    badge: String,
    mainText: String,
    topic: String,
    audioForBanner: String,
    accentColor: Color,
    options: List<String>,
    correct: String,
    answered: Boolean,
    showAudioBeforeAnswer: Boolean,
    audioText: String,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onAnswer: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        CartoonConceptBanner(
            targetText = audioForBanner.ifBlank { mainText },
            translation = mainText,
            topic = topic,
            accentColor = accentColor,
            height = 196.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = mainText,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(badge, style = MaterialTheme.typography.labelMedium, color = SkyAzure, fontWeight = FontWeight.Bold)
        if ((showAudioBeforeAnswer || answered) && audioText.isNotBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { audioManager.speak(audioText, learningLanguage, 1.0f) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(18.dp)) },
                    label = { Text("Dinlə") }
                )
                AssistChip(
                    onClick = { audioManager.speak(audioText, learningLanguage, 0.7f) },
                    leadingIcon = { Icon(Icons.Default.SlowMotionVideo, null, Modifier.size(18.dp)) },
                    label = { Text("Yavaş") }
                )
            }
        }
        options.forEach { opt ->
            val isCorrectOpt = opt.equals(correct, ignoreCase = true)
            val borderCol = when {
                answered && isCorrectOpt -> EmeraldPrimary
                answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                else -> Color(0xFF7B93B0).copy(alpha = 0.5f)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !answered) { onAnswer(opt) },
                shape = RoundedCornerShape(16.dp),
                color = if (answered && isCorrectOpt) EmeraldPrimary.copy(alpha = 0.16f) else Color(0xFF5D7491).copy(alpha = 0.18f),
                border = BorderStroke(1.5.dp, borderCol)
            ) {
                Text(
                    text = opt,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }
    }
}

/**
 * Screenshot 3 — "Tərcümə et & dinlə":
 * Big 3D cartoon card + native phrase + 3 audio rows with Speaker + Slow (0.7x) + Radio selector!
 */
@Composable
private fun TranslateAndListenAudioPane(
    item: SentenceChallengeItem,
    options: List<String>,
    answered: Boolean,
    accentColor: Color,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onAnswer: (String) -> Unit
) {
    var selectedOpt by remember(item.sentence) { mutableStateOf<String?>(null) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        CartoonConceptBanner(
            targetText = item.sentence,
            translation = item.translation,
            topic = item.topic,
            accentColor = accentColor,
            height = 204.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = item.translation,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Səsləri dinlə və düzgün variantı seç",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(4.dp))

        options.forEachIndexed { idx, opt ->
            val isCorrectOpt = opt == item.sentence
            val isSelected = selectedOpt == opt
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = when {
                    answered && isCorrectOpt -> EmeraldPrimary.copy(alpha = 0.16f)
                    answered && isSelected && !isCorrectOpt -> BerryCoral.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                },
                border = BorderStroke(
                    1.5.dp,
                    when {
                        answered && isCorrectOpt -> EmeraldPrimary
                        answered && isSelected && !isCorrectOpt -> BerryCoral
                        isSelected -> SkyAzure
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !answered) {
                        selectedOpt = opt
                        audioManager.speak(opt, learningLanguage, 1.0f)
                        onAnswer(opt)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = SkyAzure,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { audioManager.speak(opt, learningLanguage, 1.0f) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, "Dinlə ${idx + 1}", tint = Color.White)
                        }
                    }
                    Surface(
                        color = SkyAzure.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { audioManager.speak(opt, learningLanguage, 0.7f) }
                            .padding(horizontal = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SlowMotionVideo, "Yavaş ${idx + 1}", tint = SkyAzure, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("0.7x", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SkyAzure)
                        }
                    }
                    Text(
                        text = if (answered) opt else "Variant ${idx + 1}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = CircleShape,
                        color = when {
                            answered && isCorrectOpt -> EmeraldPrimary
                            answered && isSelected && !isCorrectOpt -> BerryCoral
                            else -> Color(0xFF5D7491).copy(alpha = 0.55f)
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        if (answered && (isCorrectOpt || isSelected)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (isCorrectOpt) "✓" else "✕", color = Color.White, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screenshot 4 — "Boş sahələri doldurun":
 * Cartoon illustration banner + masked sentence (`Как ____?`) + audio + clickable letter tile keyboard!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FillBlanksLetterTilePane(
    item: SentenceChallengeItem,
    tokens: List<String>,
    blankIdx: Int,
    missingWord: String,
    accentColor: Color,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    answered: Boolean,
    onCheck: (String) -> Unit
) {
    val cleanMissing = remember(missingWord) { missingWord.trim().filter { it.isLetter() } }
    val bank = remember(item.sentence, cleanMissing, learningLanguage) {
        val alphabet = when (learningLanguage) {
            LearningLanguage.RU -> "абвгдеёжзийклмнопрстуфхцчшщъыьэюя"
            LearningLanguage.DE -> "abcdefghijklmnopqrstuvwxyzäöüß"
            LearningLanguage.TR -> "abcçdefgğhıijklmnoöprsştuüvyz"
            LearningLanguage.EL -> "αβγδεζηθικλμνξοπρσςτυφχψω"
            LearningLanguage.AR -> "ابتثجحخدذرزسشصضطظعغفقكلمنهوي"
            else -> "abcdefghijklmnopqrstuvwxyz"
        }.toList()
        val req = cleanMissing.lowercase(Locale.ROOT).toMutableList()
        val extras = alphabet.filter { it !in req }.shuffled()
        var idx = 0
        while (req.size < maxOf(10, cleanMissing.length + 4) && idx < extras.size) {
            req.add(extras[idx])
            idx++
        }
        req.shuffled()
    }
    val typedIndices = remember(item.sentence, cleanMissing) { mutableStateListOf<Int>() }
    val typedWord = typedIndices.joinToString("") { bank[it].toString() }
    val maskedSentence = tokens.mapIndexed { i, t ->
        if (i == blankIdx) {
            buildString {
                for (k in cleanMissing.indices) {
                    append(typedWord.getOrNull(k) ?: '_')
                }
            }
        } else t
    }.joinToString(" ")

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        CartoonConceptBanner(
            targetText = item.sentence,
            translation = item.translation,
            topic = item.topic,
            accentColor = accentColor,
            height = 180.dp,
            overlayText = maskedSentence,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = item.translation,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = SkyAzure,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { audioManager.speak(item.sentence, learningLanguage, 1.0f) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, "Dinlə", tint = Color.White)
                    }
                }
                Surface(
                    color = SkyAzure.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { audioManager.speak(item.sentence, learningLanguage, 0.7f) }
                        .padding(horizontal = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SlowMotionVideo, "Yavaş", tint = SkyAzure, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("0.7x", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SkyAzure)
                    }
                }
            }

            Surface(
                color = AmberGold.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !answered && typedIndices.size < cleanMissing.length) {
                        val needed = cleanMissing[typedIndices.size].lowercaseChar()
                        val matchIdx = bank.indices.firstOrNull { it !in typedIndices && bank[it] == needed }
                        if (matchIdx != null) typedIndices.add(matchIdx)
                    }
                    .padding(horizontal = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, "İpucu", tint = AmberGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("İpucu", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AmberGold)
                }
            }
        }

        // Clickable letter keyboard
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            bank.forEachIndexed { idx, ch ->
                val used = idx in typedIndices
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                    else Color(0xFF5D7491).copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !used && !answered && typedIndices.size < cleanMissing.length) {
                            typedIndices.add(idx)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = ch.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (used) Color.Transparent else Color.White
                        )
                    }
                }
            }
        }

        if (!answered && typedIndices.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { typedIndices.removeAt(typedIndices.lastIndex) }
                        .padding(horizontal = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Backspace, "Sil", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sil", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.weight(1f))
                BulbulTactileButton(
                    text = "Yoxla",
                    containerColor = EmeraldPrimary,
                    lipColor = EmeraldDark,
                    onClick = { onCheck(typedWord) },
                    modifier = Modifier.width(150.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FindErrorSentencePane(
    item: SentenceChallengeItem,
    tokens: List<String>,
    wrongIndex: Int,
    accentColor: Color,
    answered: Boolean,
    onPickIndex: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        CartoonConceptBanner(
            targetText = item.sentence,
            translation = item.translation,
            topic = item.topic,
            accentColor = accentColor,
            height = 172.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Cümlədəki səhv sözü tap və toxun:", style = MaterialTheme.typography.labelLarge, color = AmberGold, fontWeight = FontWeight.Bold)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            FlowRow(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tokens.forEachIndexed { idx, tok ->
                    val isErr = idx == wrongIndex
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !answered) { onPickIndex(idx) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (answered && isErr) BerryCoral.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (answered && isErr) BerryCoral else SkyAzure.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = tok,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
        Text(
            text = item.translation,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordTileBuilderPane(
    badge: String,
    promptText: String,
    topic: String,
    targetTokens: List<String>,
    accentColor: Color,
    audioText: String,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    answered: Boolean,
    onCheck: (String) -> Unit
) {
    val shuffled = remember(promptText, targetTokens) {
        targetTokens.mapIndexed { i, w -> i to w }.shuffled()
    }
    val picked = remember(promptText, targetTokens) { mutableStateListOf<Pair<Int, String>>() }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        CartoonConceptBanner(
            targetText = audioText,
            translation = promptText,
            topic = topic,
            accentColor = accentColor,
            height = 178.dp,
            badgeText = "${targetTokens.size}",
            onClick = { audioManager.speak(audioText, learningLanguage, 1.0f) },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = promptText,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(badge, style = MaterialTheme.typography.labelMedium, color = SkyAzure, fontWeight = FontWeight.Bold)

        // Answer slot area
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, SkyAzure.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            FlowRow(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (picked.isEmpty()) {
                    Text("Aşağıdakı sözləri sırayla seç...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    picked.forEach { pair ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !answered) { picked.remove(pair) },
                            color = SkyAzure.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, SkyAzure)
                        ) {
                            Text(pair.second, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Clean word bank (no asterisks!)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shuffled.forEach { pair ->
                val used = picked.any { it.first == pair.first }
                if (!used) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !answered) { picked.add(pair) },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF5D7491).copy(alpha = 0.85f)
                    ) {
                        Text(
                            pair.second,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (!answered && picked.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                AssistChip(
                    onClick = { picked.clear() },
                    leadingIcon = { Icon(Icons.Default.Refresh, null, Modifier.size(16.dp)) },
                    label = { Text("Təmizlə") }
                )
                Spacer(Modifier.weight(1f))
                BulbulTactileButton(
                    text = "Yoxla",
                    containerColor = EmeraldPrimary,
                    lipColor = EmeraldDark,
                    onClick = { onCheck(picked.joinToString(" ") { it.second }) },
                    modifier = Modifier.width(150.dp)
                )
            }
        }
    }
}

/**
 * Screenshot 6 — "Cümlələri uyğunlaşdırın":
 * 4 target sentences stacked on top + 4 native translations stacked on bottom!
 */
@Composable
private fun MatchSentencesGameBody(
    items: List<SentenceChallengeItem>,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onAllMatched: () -> Unit
) {
    val bottomShuffled = remember(items) { items.map { it.translation }.shuffled() }
    var selectedTop by remember { mutableStateOf<String?>(null) }
    var mismatchFlash by remember { mutableStateOf(false) }
    val matchedTop = remember { mutableStateListOf<String>() }
    val matchedBottom = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (mismatchFlash) "Uyğun gəlmədi — yenidən cəhd et!" else "Cümləni uyğun tərcüməsi ilə birləşdir",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (mismatchFlash) BerryCoral else SkyAzure
        )

        // Top 4 target-language phrase cards
        items.forEach { item ->
            val done = item.sentence in matchedTop
            val isSel = selectedTop == item.sentence
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !done) {
                        selectedTop = item.sentence
                        mismatchFlash = false
                        audioManager.speak(item.sentence, learningLanguage, 1.0f)
                    },
                shape = RoundedCornerShape(16.dp),
                color = when {
                    done -> EmeraldPrimary.copy(alpha = 0.2f)
                    isSel -> SkyAzure.copy(alpha = 0.28f)
                    else -> Color(0xFF5D7491).copy(alpha = 0.85f)
                },
                border = BorderStroke(
                    if (isSel || done) 2.dp else 1.dp,
                    when {
                        done -> EmeraldPrimary
                        isSel -> AmberGold
                        else -> Color.Transparent
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (done) {
                        Icon(Icons.Default.CheckCircle, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = item.sentence,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (done) EmeraldDark else Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Bottom 4 native translation cards
        bottomShuffled.forEach { tr ->
            val done = tr in matchedBottom
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !done && selectedTop != null) {
                        val match = items.firstOrNull { it.sentence == selectedTop && it.translation == tr }
                        if (match != null) {
                            matchedTop.add(match.sentence)
                            matchedBottom.add(tr)
                            selectedTop = null
                            mismatchFlash = false
                            if (matchedTop.size == items.size) onAllMatched()
                        } else {
                            mismatchFlash = true
                            selectedTop = null
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                color = if (done) EmeraldPrimary.copy(alpha = 0.2f) else Color(0xFF5D7491).copy(alpha = 0.55f),
                border = BorderStroke(if (done) 2.dp else 1.dp, if (done) EmeraldPrimary else Color.Transparent)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (done) {
                        Icon(Icons.Default.CheckCircle, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = tr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (done) EmeraldDark else Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Screenshot 7 — "Cümlələri tamamlayın":
 * 4 split cards (left half = prefix, right half = drop slot) + 2×2 suffix bank at bottom!
 */
@Composable
private fun CompleteSplitSentencesGameBody(
    items: List<SentenceChallengeItem>,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onAllMatched: () -> Unit
) {
    val splits = remember(items) {
        items.mapIndexed { idx, item ->
            val clean = item.sentence.trim()
            val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
            val (head, tail) = if (words.size >= 2) {
                val mid = (words.size / 2).coerceAtLeast(1)
                words.take(mid).joinToString(" ") to words.drop(mid).joinToString(" ")
            } else {
                val cut = (clean.length / 2).coerceAtLeast(1)
                clean.substring(0, cut) to clean.substring(cut)
            }
            Triple(idx, head, tail)
        }
    }
    val tailChoices = remember(splits) { splits.map { it.first to it.third }.shuffled() }
    val matchedMap = remember(splits) { mutableStateMapOf<Int, String>() }
    var activeRowIdx by remember(splits) { mutableIntStateOf(0) }
    var mismatchFlash by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (mismatchFlash) "Bu hissə uyğun deyil — başqa hissə seç!" else "Cümlələrin ikinci hissəsini tamamla",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (mismatchFlash) BerryCoral else SkyAzure
        )

        // 4 split cards
        splits.forEach { (idx, head, _) ->
            val filledTail = matchedMap[idx]
            val isActive = idx == activeRowIdx && filledTail == null
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .height(62.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = filledTail == null) {
                        activeRowIdx = idx
                        mismatchFlash = false
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left half (prefix)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(if (filledTail != null) EmeraldPrimary.copy(alpha = 0.25f) else Color(0xFF5D7491))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = head,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (filledTail != null) EmeraldDark else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Right half (empty drop slot or filled suffix)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(
                            when {
                                filledTail != null -> EmeraldPrimary.copy(alpha = 0.16f)
                                isActive -> Color(0xFF141B24)
                                else -> Color(0xFF0F151D)
                            }
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = filledTail ?: if (isActive) "..." else "",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (filledTail != null) EmeraldDark else AmberGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 2×2 suffix bank at bottom
        tailChoices.chunked(2).forEach { rowPairs ->
            Row(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowPairs.forEach { (ownerIdx, tailText) ->
                    val alreadyUsed = matchedMap.containsKey(ownerIdx)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (alreadyUsed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                        else Color(0xFF5D7491).copy(alpha = 0.9f),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !alreadyUsed) {
                                if (ownerIdx == activeRowIdx) {
                                    matchedMap[ownerIdx] = tailText
                                    mismatchFlash = false
                                    audioManager.speak(items[ownerIdx].sentence, learningLanguage, 0.95f)
                                    val next = splits.firstOrNull { !matchedMap.containsKey(it.first) }?.first
                                    if (next != null) {
                                        activeRowIdx = next
                                    } else {
                                        onAllMatched()
                                    }
                                } else {
                                    mismatchFlash = true
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(
                                text = if (alreadyUsed) "" else tailText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 2,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (rowPairs.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

