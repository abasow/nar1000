package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Lightbulb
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AudioSpeechManager
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.i18n.UiLocalizer
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulSlimProgressBar
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.MascotEmotion
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import java.util.Locale

private val DistractorFallbackPool = listOf(
    "salam", "su", "ev", "dost", "gün", "kitab", "yol", "vaxt", "iş", "ailə"
)

private val GridAccentPalette = listOf(
    Color(0xFF3B8EEA),
    Color(0xFF34D399),
    Color(0xFFF59E0B),
    Color(0xFFA78BFA)
)

@Composable
private fun InteractiveGameHeader(
    title: String,
    subtitle: String,
    progress: Float,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("interactive_game_back_btn")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Geri",
                    modifier = Modifier.size(28.dp)
                )
            }
            BulbulSlimProgressBar(
                progress = progress.coerceIn(0.05f, 1f),
                color = if (progress >= 1f) EmeraldPrimary else AmberGold,
                height = 7.dp,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AudioHintActionBar(
    audioText: String,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    hintAvailable: Boolean,
    hintLabel: String = "İpucu",
    onHintClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = SkyAzure,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { audioManager.speak(audioText, learningLanguage, 1.0f) }
                    .testTag("game_audio_normal_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Normal dinlə",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Surface(
                color = SkyAzure.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 66.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { audioManager.speak(audioText, learningLanguage, 0.7f) }
                    .testTag("game_audio_slow_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.SlowMotionVideo,
                        contentDescription = "Yavaş dinlə",
                        tint = SkyAzure,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "0.7x",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyAzure
                    )
                }
            }
        }

        Surface(
            color = if (hintAvailable) AmberGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(
                1.dp,
                if (hintAvailable) AmberGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = hintAvailable) { onHintClick() }
                .testTag("game_hint_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Lightbulb,
                    contentDescription = hintLabel,
                    tint = if (hintAvailable) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = hintLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (hintAvailable) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InteractiveGameCompleteView(
    correct: Int,
    total: Int,
    modeTitle: String,
    onContinue: () -> Unit
) {
    val pct = if (total == 0) 100 else (correct * 100) / total
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BulbulMascot(
            emotion = if (pct >= 70) MascotEmotion.CELEBRATE else MascotEmotion.HAPPY_FLAP,
            size = 136.dp
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (pct >= 80) "Əla nəticə!" else "Yaxşı cəhd!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "$modeTitle • $correct / $total düzgün ($pct%)",
            style = MaterialTheme.typography.titleMedium,
            color = EmeraldPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(26.dp))
        BulbulTactileButton(
            text = "Davam et",
            containerColor = EmeraldPrimary,
            lipColor = EmeraldDark,
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("interactive_game_finish_btn")
        )
    }
}

private fun buildChoiceOptions(
    target: TopicStudyItem,
    pool: List<TopicStudyItem>,
    pickTargetLanguage: Boolean,
    uiLanguage: UiLanguage = UiLanguage.AZ
): List<TopicStudyItem> {
    val targetTrans = target.translation(uiLanguage)
    val others = pool.filter { item ->
        item.id != target.id && if (pickTargetLanguage) {
            !item.targetText.equals(target.targetText, ignoreCase = true)
        } else {
            !item.translation(uiLanguage).equals(targetTrans, ignoreCase = true)
        }
    }.shuffled().distinctBy {
        if (pickTargetLanguage) it.targetText.lowercase(Locale.ROOT)
        else it.translation(uiLanguage).lowercase(Locale.ROOT)
    }.take(3)
    return (listOf(target) + others).shuffled()
}

private fun buildLetterBank(
    requiredChars: List<Char>,
    learningLanguage: LearningLanguage,
    totalSlots: Int = 12
): List<Char> {
    val alphabet = when (learningLanguage) {
        LearningLanguage.DE -> "abcdefghijklmnopqrstuvwxyzäöüß".toList()
        LearningLanguage.RU -> "абвгдеёжзийклмнопрстуфхцчшщъыьэюя".toList()
        LearningLanguage.TR -> "abcçdefgğhıijklmnoöprsştuüvyz".toList()
        LearningLanguage.ES -> "abcdefghijklmnñopqrstuvwxyzáéíóú".toList()
        LearningLanguage.IT -> "abcdefghilmnopqrstuvzàèéìòù".toList()
        LearningLanguage.EL -> "αβγδεζηθικλμνξοπρσςτυφχψωάέήίόύώ".toList()
        LearningLanguage.EN -> "abcdefghijklmnopqrstuvwxyz".toList()
    }
    val bank = requiredChars.toMutableList()
    val pool = alphabet.shuffled()
    var idx = 0
    while (bank.size < maxOf(totalSlots, requiredChars.size) && idx < pool.size) {
        bank.add(pool[idx])
        idx++
    }
    return bank.shuffled()
}

/**
 * Unified interactive runner supporting the sleek 8-mode pedagogical logic
 * with BÜLBÜL's own midnight-navy / amber / sky-blue / emerald identity:
 * - CHOOSE_WORD: badge + AZ prompt + big choice pills + lightbulb hint
 * - LISTEN_SELECT: auto audio + 2×2 card grid + slow 0.7x + hint
 * - FIND_VISUAL: 2×2 spacious grid with AZ prompt centered between top & bottom rows + hint
 * - COMPLETE_WORD: masked slots (`f r _ e n _`) + compact 2×6 clickable letter-tile bank + hint
 * - LISTEN_WRITE: audio + blank slots (`_ _ _ _`) + compact 2×6 clickable letter-tile bank + hint
 * - MIXED_GAME: seamlessly mixes all 5 modes above!
 */
@Composable
fun InteractiveTopicGameOverlay(
    session: TopicGameSession,
    mode: TopicGameMode,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onRecordAttempt: (item: TopicStudyItem, isCorrect: Boolean, userAnswer: String) -> Unit,
    onCompleted: (correct: Int, total: Int) -> Unit,
    onClose: () -> Unit,
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    BackHandler { onClose() }
    val localizedModeTitle = remember(mode.id, uiLanguage) { mode.title(uiLanguage) }
    val localizedSessionTitle = remember(session.sessionKey, uiLanguage) { session.displayTitle(uiLanguage) }
    val pool = remember(session.sessionKey, uiLanguage) {
        session.words.filter { it.targetText.isNotBlank() && it.translation(uiLanguage).isNotBlank() }
    }
    val deck = remember(session.sessionKey, mode.id) {
        pool.shuffled().take(10)
    }
    if (deck.isEmpty()) {
        onClose()
        return
    }

    var questionIdx by remember(session.sessionKey, mode.id) { mutableIntStateOf(0) }
    var correctCount by remember(session.sessionKey, mode.id) { mutableIntStateOf(0) }
    var isFinished by remember(session.sessionKey, mode.id) { mutableStateOf(false) }

    val progress = if (isFinished) 1f else (questionIdx + 1).toFloat() / deck.size.toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            InteractiveGameHeader(
                title = localizedModeTitle,
                subtitle = if (isFinished) "${session.topicMeta.emoji} $localizedSessionTitle" else "${questionIdx + 1} / ${deck.size} • $localizedSessionTitle",
                progress = progress,
                onClose = onClose
            )

            Spacer(Modifier.height(10.dp))

            if (isFinished) {
                InteractiveGameCompleteView(
                    correct = correctCount,
                    total = deck.size,
                    modeTitle = localizedModeTitle,
                    onContinue = { onCompleted(correctCount, deck.size) }
                )
            } else {
                val item = deck[questionIdx]
                val effectiveMode = remember(questionIdx, mode) {
                    if (mode == TopicGameMode.MIXED_GAME) {
                        listOf(
                            TopicGameMode.CHOOSE_WORD,
                            TopicGameMode.LISTEN_SELECT,
                            TopicGameMode.FIND_VISUAL,
                            TopicGameMode.COMPLETE_WORD,
                            TopicGameMode.LISTEN_WRITE
                        )[questionIdx % 5]
                    } else mode
                }

                val advance: (Boolean, String) -> Unit = { ok, userAnswer ->
                    if (ok) correctCount++
                    onRecordAttempt(item, ok, userAnswer)
                    if (questionIdx < deck.lastIndex) {
                        questionIdx++
                    } else {
                        isFinished = true
                    }
                }

                when (effectiveMode) {
                    TopicGameMode.CHOOSE_WORD -> WordChoiceQuestionPane(
                        item = item,
                        pool = pool,
                        topicMeta = session.topicMeta,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        uiLanguage = uiLanguage,
                        onAnswer = advance
                    )

                    TopicGameMode.LISTEN_SELECT -> ListenSelectGridPane(
                        item = item,
                        pool = pool,
                        topicMeta = session.topicMeta,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        uiLanguage = uiLanguage,
                        onAnswer = advance
                    )

                    TopicGameMode.FIND_VISUAL -> PromptCenterGridPane(
                        item = item,
                        pool = pool,
                        topicMeta = session.topicMeta,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        uiLanguage = uiLanguage,
                        onAnswer = advance
                    )

                    TopicGameMode.COMPLETE_WORD -> LetterTileSpellingPane(
                        item = item,
                        topicMeta = session.topicMeta,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        isDictation = false,
                        uiLanguage = uiLanguage,
                        onAnswer = advance
                    )

                    TopicGameMode.LISTEN_WRITE -> LetterTileSpellingPane(
                        item = item,
                        topicMeta = session.topicMeta,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        isDictation = true,
                        uiLanguage = uiLanguage,
                        onAnswer = advance
                    )

                    else -> WordChoiceQuestionPane(
                        item = item,
                        pool = pool,
                        topicMeta = session.topicMeta,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        uiLanguage = uiLanguage,
                        onAnswer = advance
                    )
                }
            }
        }
    }
}

@Composable
private fun WordChoiceQuestionPane(
    item: TopicStudyItem,
    pool: List<TopicStudyItem>,
    topicMeta: TopicVisualMeta,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    uiLanguage: UiLanguage = UiLanguage.AZ,
    onAnswer: (Boolean, String) -> Unit
) {
    val options = remember(item.id, uiLanguage) {
        buildChoiceOptions(item, pool, pickTargetLanguage = true, uiLanguage = uiLanguage)
    }
    var selectedId by remember(item.id) { mutableStateOf<String?>(null) }
    val eliminatedIds = remember(item.id) { mutableStateListOf<String>() }
    val hintLeft = options.count { it.id != item.id && it.id !in eliminatedIds } > 1

    LaunchedEffect(item.id) {
        audioManager.speak(item.targetText, learningLanguage, 0.95f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Original BÜLBÜL visual topic badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                topicMeta.cardColor.copy(alpha = 0.92f),
                                topicMeta.cardColor.copy(alpha = 0.62f)
                            )
                        )
                    )
                    .clickable { audioManager.speak(item.targetText, learningLanguage, 0.95f) },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(topicMeta.emoji, fontSize = 52.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.cefrLevel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                }
            }

            Text(
                text = item.translation(uiLanguage),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            options.forEach { opt ->
                val isEliminated = opt.id in eliminatedIds
                val isSelected = selectedId == opt.id
                val isCorrectOpt = opt.id == item.id
                val borderColor = when {
                    selectedId != null && isCorrectOpt -> EmeraldPrimary
                    isSelected && !isCorrectOpt -> BerryCoral
                    isEliminated -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    else -> MaterialTheme.colorScheme.outline
                }
                val bgColor = when {
                    selectedId != null && isCorrectOpt -> EmeraldPrimary.copy(alpha = 0.16f)
                    isSelected && !isCorrectOpt -> BerryCoral.copy(alpha = 0.16f)
                    isEliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(if (selectedId != null && (isCorrectOpt || isSelected)) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = selectedId == null && !isEliminated) {
                            selectedId = opt.id
                            audioManager.speak(opt.targetText, learningLanguage, 0.95f)
                        }
                        .testTag("choice_opt_${opt.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opt.targetText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isEliminated) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        AudioHintActionBar(
            audioText = item.targetText,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            hintAvailable = selectedId == null && hintLeft,
            onHintClick = {
                options.firstOrNull { it.id != item.id && it.id !in eliminatedIds }?.let { eliminatedIds.add(it.id) }
            }
        )

        if (selectedId != null) {
            val isCorrect = selectedId == item.id
            val chosenText = options.firstOrNull { it.id == selectedId }?.targetText.orEmpty()
            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = if (isCorrect) "Əla! Növbəti" else "Düzgün: ${item.targetText} • Növbəti",
                containerColor = if (isCorrect) EmeraldPrimary else BerryCoral,
                lipColor = if (isCorrect) EmeraldDark else Color(0xFFB91C1C),
                onClick = { onAnswer(isCorrect, chosenText) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ListenSelectGridPane(
    item: TopicStudyItem,
    pool: List<TopicStudyItem>,
    topicMeta: TopicVisualMeta,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    uiLanguage: UiLanguage = UiLanguage.AZ,
    onAnswer: (Boolean, String) -> Unit
) {
    val options = remember(item.id, uiLanguage) {
        buildChoiceOptions(item, pool, pickTargetLanguage = false, uiLanguage = uiLanguage)
    }
    var selectedId by remember(item.id) { mutableStateOf<String?>(null) }
    val eliminatedIds = remember(item.id) { mutableStateListOf<String>() }
    val hintLeft = options.count { it.id != item.id && it.id !in eliminatedIds } > 1

    LaunchedEffect(item.id) {
        audioManager.speak(item.targetText, learningLanguage, 0.92f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tactile listen header card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SkyAzure.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { audioManager.speak(item.targetText, learningLanguage, 0.95f) }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(shape = CircleShape, color = SkyAzure, modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Səsi dinlə və düzgün cavabı tap",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Təkrar dinləmək üçün toxun",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Spacious 2×2 grid of options
        val rows = options.chunked(2)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            rows.forEachIndexed { rIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEachIndexed { cIdx, opt ->
                        val accent = GridAccentPalette[(rIdx * 2 + cIdx) % GridAccentPalette.size]
                        val isEliminated = opt.id in eliminatedIds
                        val isSelected = selectedId == opt.id
                        val isCorrectOpt = opt.id == item.id
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = when {
                                selectedId != null && isCorrectOpt -> EmeraldPrimary.copy(alpha = 0.2f)
                                isSelected && !isCorrectOpt -> BerryCoral.copy(alpha = 0.18f)
                                isEliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (selectedId != null && (isCorrectOpt || isSelected)) 2.dp else 1.dp,
                                color = when {
                                    selectedId != null && isCorrectOpt -> EmeraldPrimary
                                    isSelected && !isCorrectOpt -> BerryCoral
                                    isEliminated -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(148.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(enabled = selectedId == null && !isEliminated) {
                                    selectedId = opt.id
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(accent.copy(alpha = if (isEliminated) 0.08f else 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (selectedId != null && isCorrectOpt) "✅" else topicMeta.emoji,
                                        fontSize = 26.sp
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = opt.translation(uiLanguage),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isEliminated) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        AudioHintActionBar(
            audioText = item.targetText,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            hintAvailable = selectedId == null && hintLeft,
            onHintClick = {
                options.firstOrNull { it.id != item.id && it.id !in eliminatedIds }?.let { eliminatedIds.add(it.id) }
            }
        )

        if (selectedId != null) {
            val isCorrect = selectedId == item.id
            val chosen = options.firstOrNull { it.id == selectedId }?.translation(uiLanguage).orEmpty()
            val locItemTrans = item.translation(uiLanguage)
            val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = if (isCorrect) l.continueBtn else "${item.targetText} = $locItemTrans • ${l.continueBtn}",
                containerColor = if (isCorrect) EmeraldPrimary else BerryCoral,
                lipColor = if (isCorrect) EmeraldDark else Color(0xFFB91C1C),
                onClick = { onAnswer(isCorrect, chosen) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * 2×2 grid layout with the Azerbaijani prompt centered cleanly between the top 2
 * and bottom 2 rounded target cards — implementing the effortless visual scan flow.
 */
@Composable
private fun PromptCenterGridPane(
    item: TopicStudyItem,
    pool: List<TopicStudyItem>,
    topicMeta: TopicVisualMeta,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    uiLanguage: UiLanguage = UiLanguage.AZ,
    onAnswer: (Boolean, String) -> Unit
) {
    val options = remember(item.id, uiLanguage) {
        buildChoiceOptions(item, pool, pickTargetLanguage = true, uiLanguage = uiLanguage)
    }
    var selectedId by remember(item.id) { mutableStateOf<String?>(null) }
    val eliminatedIds = remember(item.id) { mutableStateListOf<String>() }
    val hintLeft = options.count { it.id != item.id && it.id !in eliminatedIds } > 1

    val topRow = options.take(2)
    val bottomRow = options.drop(2).take(2)

    @Composable
    fun GridCard(opt: TopicStudyItem, colorIdx: Int, modifier: Modifier) {
        val accent = GridAccentPalette[colorIdx % GridAccentPalette.size]
        val isEliminated = opt.id in eliminatedIds
        val isSelected = selectedId == opt.id
        val isCorrectOpt = opt.id == item.id

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = when {
                selectedId != null && isCorrectOpt -> EmeraldPrimary.copy(alpha = 0.2f)
                isSelected && !isCorrectOpt -> BerryCoral.copy(alpha = 0.18f)
                isEliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                else -> MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                width = if (selectedId != null && (isCorrectOpt || isSelected)) 2.dp else 1.dp,
                color = when {
                    selectedId != null && isCorrectOpt -> EmeraldPrimary
                    isSelected && !isCorrectOpt -> BerryCoral
                    isEliminated -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    else -> MaterialTheme.colorScheme.outline
                }
            ),
            modifier = modifier
                .height(142.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable(enabled = selectedId == null && !isEliminated) {
                    selectedId = opt.id
                    audioManager.speak(opt.targetText, learningLanguage, 0.95f)
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = if (isEliminated) 0.08f else 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(topicMeta.emoji, fontSize = 24.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = opt.targetText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isEliminated) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                topRow.forEachIndexed { idx, opt -> GridCard(opt, idx, Modifier.weight(1f)) }
                if (topRow.size == 1) Spacer(Modifier.weight(1f))
            }

            // Center prompt pill between top and bottom rows
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.7f)),
                modifier = Modifier.padding(vertical = 18.dp)
            ) {
                Text(
                    text = item.translation(uiLanguage),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }

            if (bottomRow.isNotEmpty()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    bottomRow.forEachIndexed { idx, opt -> GridCard(opt, idx + 2, Modifier.weight(1f)) }
                    if (bottomRow.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        AudioHintActionBar(
            audioText = item.targetText,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            hintAvailable = selectedId == null && hintLeft,
            onHintClick = {
                options.firstOrNull { it.id != item.id && it.id !in eliminatedIds }?.let { eliminatedIds.add(it.id) }
            }
        )

        if (selectedId != null) {
            val isCorrect = selectedId == item.id
            val chosen = options.firstOrNull { it.id == selectedId }?.targetText.orEmpty()
            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = if (isCorrect) "Əla! Növbəti" else "Düzgün: ${item.targetText} • Növbəti",
                containerColor = if (isCorrect) EmeraldPrimary else BerryCoral,
                lipColor = if (isCorrect) EmeraldDark else Color(0xFFB91C1C),
                onClick = { onAnswer(isCorrect, chosen) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Clickable letter-tile builder used for both:
 * - **Sözü tamamla** (`isDictation = false`): masked slots (`f r _ e n _`) + 2×6 clickable letter bank
 * - **Dinlə & yaz** (`isDictation = true`): audio-first blank slots (`_ _ _ _`) + 2×6 clickable letter bank
 * Automatically falls back to **word-chip assembly** for multi-word phrases or long words (> 14 chars).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LetterTileSpellingPane(
    item: TopicStudyItem,
    topicMeta: TopicVisualMeta,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    isDictation: Boolean,
    uiLanguage: UiLanguage = UiLanguage.AZ,
    onAnswer: (Boolean, String) -> Unit
) {
    val cleanTarget = item.targetText.trim()
    val useWordChips = cleanTarget.contains(' ') || cleanTarget.length > 14

    if (useWordChips) {
        WordChunkAssemblyPane(
            item = item,
            topicMeta = topicMeta,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            isDictation = isDictation,
            uiLanguage = uiLanguage,
            onAnswer = onAnswer
        )
        return
    }

    val chars = remember(item.id) { cleanTarget.toCharArray().toList() }
    val hiddenIndices = remember(item.id, isDictation) {
        if (isDictation) {
            chars.indices.filter { chars[it].isLetter() }
        } else {
            val letters = chars.indices.filter { chars[it].isLetter() }
            if (letters.size <= 2) letters
            else letters.filterIndexed { order, _ -> order == 1 || order == letters.lastIndex || (order % 2 == 1) }
                .ifEmpty { listOf(letters.last()) }
        }
    }
    val requiredChars = remember(item.id, hiddenIndices) {
        hiddenIndices.map { chars[it].lowercaseChar() }
    }
    val letterBank = remember(item.id, hiddenIndices) {
        buildLetterBank(requiredChars, learningLanguage, totalSlots = maxOf(12, requiredChars.size + 4))
    }

    // Track chosen bank tile indices so each tile can only be used once
    val filledSlotMap = remember(item.id, hiddenIndices) {
        mutableStateListOf<Pair<Int, Int>>() // (slotPositionInHiddenIndices, bankIndex)
    }
    var checkedState by remember(item.id) { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(item.id) {
        if (isDictation) {
            audioManager.speak(cleanTarget, learningLanguage, 0.85f)
        }
    }

    val filledByCharIdx = remember(filledSlotMap.size) {
        filledSlotMap.associate { (hiddenPos, bankIdx) ->
            hiddenIndices[hiddenPos] to letterBank[bankIdx]
        }
    }
    val usedBankIndices = filledSlotMap.map { it.second }.toSet()
    val allFilled = filledSlotMap.size == hiddenIndices.size

    fun assembleAnswer(): String = buildString {
        chars.forEachIndexed { idx, ch ->
            if (idx in hiddenIndices) append(filledByCharIdx[idx] ?: '_')
            else append(ch)
        }
    }

    fun checkAnswer() {
        val attempt = assembleAnswer()
        val ok = attempt.equals(cleanTarget, ignoreCase = true)
        checkedState = ok
        audioManager.speak(cleanTarget, learningLanguage, 0.95f)
    }

    fun revealOneHint() {
        if (checkedState != null) return
        val nextHiddenPos = hiddenIndices.indices.firstOrNull { pos ->
            filledSlotMap.none { it.first == pos }
        } ?: return
        val neededChar = chars[hiddenIndices[nextHiddenPos]].lowercaseChar()
        val matchBankIdx = letterBank.indices.firstOrNull { bIdx ->
            bIdx !in usedBankIndices && letterBank[bIdx].lowercaseChar() == neededChar
        } ?: return
        filledSlotMap.add(nextHiddenPos to matchBankIdx)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Audio / visual prompt card
            if (isDictation) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = RoyalPurple.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { audioManager.speak(cleanTarget, learningLanguage, 0.85f) }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 22.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(shape = CircleShape, color = RoyalPurple, modifier = Modifier.size(56.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Eşitdiyin sözü hərflərlə qur",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.translation(uiLanguage),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(topicMeta.cardColor, topicMeta.cardColor.copy(alpha = 0.68f))
                            )
                        )
                        .clickable { audioManager.speak(cleanTarget, learningLanguage, 0.95f) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(topicMeta.emoji, fontSize = 44.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.translation(uiLanguage),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }

            // Masked / Empty Letter Slots Row
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val nextEmptyIdx = hiddenIndices.firstOrNull { hIdx -> hIdx !in filledByCharIdx }
                chars.forEachIndexed { idx, ch ->
                    val isHidden = idx in hiddenIndices
                    val filledChar = filledByCharIdx[idx]
                    val isActive = idx == nextEmptyIdx && checkedState == null
                    val borderColor = when {
                        checkedState == true -> EmeraldPrimary
                        checkedState == false && isHidden -> BerryCoral
                        isActive -> AmberGold
                        isHidden -> SkyAzure.copy(alpha = 0.6f)
                        else -> MaterialTheme.colorScheme.outline
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            checkedState == true -> EmeraldPrimary.copy(alpha = 0.16f)
                            checkedState == false && isHidden -> BerryCoral.copy(alpha = 0.16f)
                            isHidden && filledChar != null -> SkyAzure.copy(alpha = 0.18f)
                            isHidden -> MaterialTheme.colorScheme.surface
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = BorderStroke(if (isActive || checkedState != null) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .size(width = 36.dp, height = 46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = isHidden && filledChar != null && checkedState == null) {
                                val hPos = hiddenIndices.indexOf(idx)
                                filledSlotMap.removeAll { it.first == hPos }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = when {
                                    !isHidden -> ch.toString()
                                    filledChar != null -> filledChar.toString()
                                    else -> "_"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    isHidden && filledChar == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            if (checkedState == false) {
                Text(
                    text = "Düzgün yazılış: $cleanTarget",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BerryCoral
                )
            }

            // Compact 2×6 Clickable Letter-Tile Bank
            val bankRows = letterBank.withIndex().chunked(6)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bankRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { (bIdx, ch) ->
                            val isUsed = bIdx in usedBankIndices
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isUsed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isUsed) MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isUsed && checkedState == null && !allFilled) {
                                        val nextHiddenPos = hiddenIndices.indices.firstOrNull { pos ->
                                            filledSlotMap.none { it.first == pos }
                                        }
                                        if (nextHiddenPos != null) {
                                            filledSlotMap.add(nextHiddenPos to bIdx)
                                        }
                                    }
                                    .testTag("letter_tile_$bIdx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = ch.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isUsed) Color.Transparent else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            // Backspace row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = filledSlotMap.isNotEmpty() && checkedState == null) {
                            filledSlotMap.removeAt(filledSlotMap.lastIndex)
                        }
                        .padding(horizontal = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Sil", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sil", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        AudioHintActionBar(
            audioText = cleanTarget,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            hintAvailable = checkedState == null && !allFilled,
            onHintClick = { revealOneHint() }
        )

        Spacer(Modifier.height(10.dp))

        BulbulTactileButton(
            text = when (checkedState) {
                true -> "Əla! Növbəti"
                false -> "Növbəti söz"
                null -> "Yoxla"
            },
            containerColor = when (checkedState) {
                true -> EmeraldPrimary
                false -> BerryCoral
                null -> if (allFilled) SkyAzure else MaterialTheme.colorScheme.surfaceVariant
            },
            lipColor = when (checkedState) {
                true -> EmeraldDark
                false -> Color(0xFFB91C1C)
                null -> if (allFilled) SkyAzureDark else MaterialTheme.colorScheme.outline
            },
            contentColor = if (checkedState == null && !allFilled) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
            enabled = checkedState != null || allFilled,
            onClick = {
                if (checkedState == null) checkAnswer()
                else onAnswer(checkedState == true, assembleAnswer())
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("letter_tile_check_btn")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordChunkAssemblyPane(
    item: TopicStudyItem,
    topicMeta: TopicVisualMeta,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    isDictation: Boolean,
    uiLanguage: UiLanguage = UiLanguage.AZ,
    onAnswer: (Boolean, String) -> Unit
) {
    val words = remember(item.id) {
        item.targetText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val bank = remember(item.id) {
        (words + listOf("very", "good", "now").filter { it !in words }.take(2)).shuffled()
    }
    val chosenIndices = remember(item.id) { mutableStateListOf<Int>() }
    var checkedState by remember(item.id) { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(item.id) {
        audioManager.speak(item.targetText, learningLanguage, if (isDictation) 0.85f else 0.95f)
    }

    val assembled = chosenIndices.joinToString(" ") { bank[it] }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = topicMeta.cardColor.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, topicMeta.cardColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(topicMeta.emoji, fontSize = 36.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isDictation) "${UiLocalizer.promptListenWrite(item.translation(uiLanguage), uiLanguage)}" else item.translation(uiLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.5.dp,
                    when (checkedState) {
                        true -> EmeraldPrimary
                        false -> BerryCoral
                        null -> AmberGold.copy(alpha = 0.7f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
            ) {
                Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = assembled.ifBlank { "Sözləri ardıcıl seçin..." },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (assembled.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bank.forEachIndexed { idx, token ->
                    val used = idx in chosenIndices
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !used && checkedState == null) {
                                chosenIndices.add(idx)
                            }
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = token,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (used) Color.Transparent else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (checkedState == false) {
                Text(
                    text = "Düzgün: ${item.targetText}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = BerryCoral
                )
            }
        }

        AudioHintActionBar(
            audioText = item.targetText,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            hintAvailable = checkedState == null && chosenIndices.size < words.size,
            onHintClick = {
                val nextWord = words.getOrNull(chosenIndices.size) ?: return@AudioHintActionBar
                val matchIdx = bank.indices.firstOrNull { it !in chosenIndices && bank[it].equals(nextWord, ignoreCase = true) }
                if (matchIdx != null) chosenIndices.add(matchIdx)
            }
        )
        Spacer(Modifier.height(10.dp))
        BulbulTactileButton(
            text = when (checkedState) {
                true -> "Əla! Növbəti"
                false -> "Növbəti"
                null -> "Yoxla"
            },
            containerColor = when (checkedState) {
                true -> EmeraldPrimary
                false -> BerryCoral
                null -> SkyAzure
            },
            lipColor = when (checkedState) {
                true -> EmeraldDark
                false -> Color(0xFFB91C1C)
                null -> SkyAzureDark
            },
            enabled = checkedState != null || chosenIndices.isNotEmpty(),
            onClick = {
                if (checkedState == null) {
                    checkedState = assembled.equals(item.targetText.trim(), ignoreCase = true)
                    audioManager.speak(item.targetText, learningLanguage, 0.95f)
                } else {
                    onAnswer(checkedState == true, assembled)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Stacked pair-matching game: 5 target-language words stacked cleanly on top,
 * 5 Azerbaijani translations stacked cleanly below, plus lightbulb hint that
 * highlights one matching pair and spoken audio on tap!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StackedMatchPairsOverlay(
    session: TopicGameSession,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onCompleted: (correct: Int, total: Int) -> Unit,
    onClose: () -> Unit,
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    BackHandler { onClose() }
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    val matchTitle = remember(uiLanguage) { UiLocalizer.gameModeTitle("match_pairs", uiLanguage) }
    val pairs = remember(session.sessionKey, uiLanguage) {
        session.words.filter { it.targetText.isNotBlank() && it.translation(uiLanguage).isNotBlank() }.shuffled().take(5)
    }
    val topItems = remember(pairs) { pairs.map { it.id to it.targetText }.shuffled() }
    val bottomItems = remember(pairs, uiLanguage) { pairs.map { it.id to it.translation(uiLanguage) }.shuffled() }

    val matchedIds = remember(session.sessionKey) { mutableStateListOf<String>() }
    var selectedTopId by remember { mutableStateOf<String?>(null) }
    var selectedBottomId by remember { mutableStateOf<String?>(null) }
    var hintedPairId by remember { mutableStateOf<String?>(null) }
    var mistakes by remember { mutableIntStateOf(0) }
    var lastError by remember { mutableStateOf(false) }

    fun evaluatePair(tId: String?, bId: String?) {
        if (tId == null || bId == null) return
        if (tId == bId) {
            matchedIds.add(tId)
            hintedPairId = null
            lastError = false
        } else {
            mistakes++
            lastError = true
        }
        selectedTopId = null
        selectedBottomId = null
    }

    val progress = if (pairs.isEmpty()) 0f else matchedIds.size.toFloat() / pairs.size.toFloat()
    val allDone = pairs.isNotEmpty() && matchedIds.size == pairs.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            InteractiveGameHeader(
                title = matchTitle,
                subtitle = if (lastError) l.matchMismatch else "${matchedIds.size} / ${pairs.size} ${l.pairsFound}",
                progress = progress,
                onClose = onClose
            )

            Spacer(Modifier.height(12.dp))

            if (allDone) {
                InteractiveGameCompleteView(
                    correct = maxOf(1, pairs.size - mistakes.coerceAtMost(pairs.size - 1)),
                    total = pairs.size,
                    modeTitle = matchTitle,
                    onContinue = {
                        onCompleted(maxOf(1, pairs.size - mistakes.coerceAtMost(pairs.size - 1)), pairs.size)
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${learningLanguage.code.uppercase()} • ${l.words}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyAzure
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        topItems.forEach { (id, text) ->
                            val matched = id in matchedIds
                            val selected = selectedTopId == id
                            val hinted = hintedPairId == id && !matched
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    matched -> EmeraldPrimary.copy(alpha = 0.16f)
                                    selected -> SkyAzure.copy(alpha = 0.24f)
                                    hinted -> AmberGold.copy(alpha = 0.2f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (selected || hinted || matched) 2.dp else 1.dp,
                                    color = when {
                                        matched -> EmeraldPrimary
                                        selected || hinted -> AmberGold
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                ),
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !matched) {
                                        audioManager.speak(text, learningLanguage, 0.95f)
                                        selectedTopId = id
                                        evaluatePair(id, selectedBottomId)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (matched) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = uiLanguage.nativeName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmberGold
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        bottomItems.forEach { (id, text) ->
                            val matched = id in matchedIds
                            val selected = selectedBottomId == id
                            val hinted = hintedPairId == id && !matched
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    matched -> EmeraldPrimary.copy(alpha = 0.16f)
                                    selected -> SkyAzure.copy(alpha = 0.24f)
                                    hinted -> AmberGold.copy(alpha = 0.2f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (selected || hinted || matched) 2.dp else 1.dp,
                                    color = when {
                                        matched -> EmeraldPrimary
                                        selected || hinted -> AmberGold
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                ),
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !matched) {
                                        selectedBottomId = id
                                        evaluatePair(selectedTopId, id)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (matched) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        color = AmberGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val firstUnmatched = pairs.firstOrNull { it.id !in matchedIds }
                                hintedPairId = firstUnmatched?.id
                                if (firstUnmatched != null) {
                                    audioManager.speak(firstUnmatched.targetText, learningLanguage, 0.95f)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = "İpucu", tint = AmberGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cüt ipucu", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AmberGold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean midnight-navy Grammar lesson screen launched from the Chapter Hub's
 * **Qrammatika** card — displays formula, Azerbaijani explanation, breakdown table,
 * spoken examples, and a direct CTA to start the interactive grammar drills.
 */
@Composable
fun GrammarRuleStudyOverlay(
    rule: com.example.data.content.GrammarRuleLesson,
    uiLanguage: com.example.i18n.UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onStartDrills: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            InteractiveGameHeader(
                title = "${l.skillGrammar} • ${rule.cefrLevel.code}",
                subtitle = rule.title(uiLanguage),
                progress = 0.5f,
                onClose = onClose
            )

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = RoyalPurple.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, RoyalPurple.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = l.grammarFormula,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalPurple
                        )
                        Text(
                            text = rule.formula,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = l.explanation,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberGold
                        )
                        Text(
                            text = rule.summary(uiLanguage),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (rule.breakdownTable.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = l.structure,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SkyAzure
                            )
                            rule.breakdownTable.forEach { (left, right) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = left,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SkyAzure,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = right,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1.3f)
                                    )
                                }
                            }
                        }
                    }
                }

                if (rule.examples.isNotEmpty()) {
                    Text(
                        text = l.exampleSentences,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldPrimary
                    )
                    rule.examples.forEach { (exTarget, exAz) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { audioManager.speak(exTarget, learningLanguage, 0.92f) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exTarget, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(exAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = l.listen,
                                    tint = SkyAzure,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = if (rule.drills.isNotEmpty()) "${l.startGrammarPractice} (${rule.drills.size})" else l.close,
                containerColor = if (rule.drills.isNotEmpty()) RoyalPurple else SkyAzure,
                lipColor = if (rule.drills.isNotEmpty()) Color(0xFF6D28D9) else SkyAzureDark,
                onClick = { if (rule.drills.isNotEmpty()) onStartDrills() else onClose() },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("grammar_study_start_drill_btn")
            )
        }
    }
}

