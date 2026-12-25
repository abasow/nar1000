package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import coil.compose.AsyncImage
import com.example.ui.components.MascotEmotion
import com.example.ui.components.WordIllustrationCard
import com.example.ui.components.WordVisualCatalog
import com.example.ui.components.rememberWordVisualFile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import java.util.Locale

private val GridAccentPalette = listOf(
    Color(0xFF3B8EEA),
    Color(0xFF34D399),
    Color(0xFFF59E0B),
    Color(0xFFA78BFA)
)

private fun gameUiHint(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "İpucu"
    UiLanguage.EN -> "Hint"
    UiLanguage.RU -> "Подсказка"
    UiLanguage.DE -> "Hinweis"
    UiLanguage.TR -> "İpucu"
    UiLanguage.FR -> "Indice"
    UiLanguage.ES -> "Pista"
    UiLanguage.IT -> "Suggerimento"
}

private fun gameUiPairHint(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Cüt ipucu"
    UiLanguage.EN -> "Pair hint"
    UiLanguage.RU -> "Подсказка пары"
    UiLanguage.DE -> "Paar-Hinweis"
    UiLanguage.TR -> "Çift ipucu"
    UiLanguage.FR -> "Indice paire"
    UiLanguage.ES -> "Pista de par"
    UiLanguage.IT -> "Aiuto coppia"
}

private fun gameUiCheck(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Yoxla"
    UiLanguage.EN -> "Check"
    UiLanguage.RU -> "Проверить"
    UiLanguage.DE -> "Prüfen"
    UiLanguage.TR -> "Kontrol et"
    UiLanguage.FR -> "Vérifier"
    UiLanguage.ES -> "Comprobar"
    UiLanguage.IT -> "Controlla"
}

private fun gameUiDelete(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Sil"
    UiLanguage.EN -> "Delete"
    UiLanguage.RU -> "Удалить"
    UiLanguage.DE -> "Löschen"
    UiLanguage.TR -> "Sil"
    UiLanguage.FR -> "Effacer"
    UiLanguage.ES -> "Borrar"
    UiLanguage.IT -> "Cancella"
}

private fun gameUiGreatNext(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Əla! Növbəti"
    UiLanguage.EN -> "Great! Next"
    UiLanguage.RU -> "Отлично! Далее"
    UiLanguage.DE -> "Super! Weiter"
    UiLanguage.TR -> "Harika! Sonraki"
    UiLanguage.FR -> "Super ! Suivant"
    UiLanguage.ES -> "¡Genial! Siguiente"
    UiLanguage.IT -> "Ottimo! Avanti"
}

private fun gameUiCorrectPrefix(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Düzgün"
    UiLanguage.EN -> "Correct"
    UiLanguage.RU -> "Верно"
    UiLanguage.DE -> "Richtig"
    UiLanguage.TR -> "Doğru"
    UiLanguage.FR -> "Correct"
    UiLanguage.ES -> "Correcto"
    UiLanguage.IT -> "Corretto"
}

private fun gameUiCorrectSpelling(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Düzgün yazılış"
    UiLanguage.EN -> "Correct spelling"
    UiLanguage.RU -> "Правильное написание"
    UiLanguage.DE -> "Richtige Schreibweise"
    UiLanguage.TR -> "Doğru yazılış"
    UiLanguage.FR -> "Bonne orthographe"
    UiLanguage.ES -> "Ortografía correcta"
    UiLanguage.IT -> "Ortografia corretta"
}

private fun gameUiListenTitle(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Səsi dinlə və düzgün cavabı tap"
    UiLanguage.EN -> "Listen and find the right answer"
    UiLanguage.RU -> "Послушайте и выберите правильный ответ"
    UiLanguage.DE -> "Höre zu und finde die richtige Antwort"
    UiLanguage.TR -> "Sesi dinle ve doğru cevabı bul"
    UiLanguage.FR -> "Écoute et trouve la bonne réponse"
    UiLanguage.ES -> "Escucha y encuentra la respuesta correcta"
    UiLanguage.IT -> "Ascolta e trova la risposta giusta"
}

private fun gameUiTapReplay(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Təkrar dinləmək üçün toxun"
    UiLanguage.EN -> "Tap to listen again"
    UiLanguage.RU -> "Нажмите, чтобы прослушать снова"
    UiLanguage.DE -> "Zum erneuten Anhören tippen"
    UiLanguage.TR -> "Tekrar dinlemek için dokun"
    UiLanguage.FR -> "Touche pour réécouter"
    UiLanguage.ES -> "Toca para escuchar de nuevo"
    UiLanguage.IT -> "Tocca per riascoltare"
}

private fun gameUiSpellHeard(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Eşitdiyin sözü hərflərlə qur"
    UiLanguage.EN -> "Build the word you hear"
    UiLanguage.RU -> "Соберите услышанное слово"
    UiLanguage.DE -> "Bilde das gehörte Wort"
    UiLanguage.TR -> "Duyduğun kelimeyi harflerle kur"
    UiLanguage.FR -> "Construis le mot entendu"
    UiLanguage.ES -> "Forma la palabra que oyes"
    UiLanguage.IT -> "Componi la parola ascoltata"
}

private fun gameUiOrderPlaceholder(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "Sözləri ardıcıl seçin..."
    UiLanguage.EN -> "Tap the words in order..."
    UiLanguage.RU -> "Выберите слова по порядку..."
    UiLanguage.DE -> "Wähle die Wörter der Reihe nach..."
    UiLanguage.TR -> "Kelimeleri sırayla seç..."
    UiLanguage.FR -> "Touche les mots dans l'ordre..."
    UiLanguage.ES -> "Toca las palabras en orden..."
    UiLanguage.IT -> "Tocca le parole in ordine..."
}

private fun gameUiCompleteTitle(pct: Int, ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> if (pct >= 80) "Əla nəticə!" else "Yaxşı cəhd!"
    UiLanguage.EN -> if (pct >= 80) "Great result!" else "Nice try!"
    UiLanguage.RU -> if (pct >= 80) "Отличный результат!" else "Хорошая попытка!"
    UiLanguage.DE -> if (pct >= 80) "Tolles Ergebnis!" else "Guter Versuch!"
    UiLanguage.TR -> if (pct >= 80) "Harika sonuç!" else "Güzel deneme!"
    UiLanguage.FR -> if (pct >= 80) "Super résultat !" else "Bon essai !"
    UiLanguage.ES -> if (pct >= 80) "¡Excelente resultado!" else "¡Buen intento!"
    UiLanguage.IT -> if (pct >= 80) "Ottimo risultato!" else "Bel tentativo!"
}

private fun gameUiCorrectWord(ui: UiLanguage): String = when (ui) {
    UiLanguage.AZ -> "düzgün"
    UiLanguage.EN -> "correct"
    UiLanguage.RU -> "верно"
    UiLanguage.DE -> "richtig"
    UiLanguage.TR -> "doğru"
    UiLanguage.FR -> "corrects"
    UiLanguage.ES -> "correctas"
    UiLanguage.IT -> "corrette"
}

private fun chunkDistractorsFor(lang: LearningLanguage): List<String> = when (lang) {
    LearningLanguage.EN -> listOf("very", "good", "now")
    LearningLanguage.RU -> listOf("очень", "хорошо", "сейчас")
    LearningLanguage.DE -> listOf("sehr", "gut", "jetzt")
    LearningLanguage.TR -> listOf("çok", "güzel", "şimdi")
    LearningLanguage.ES -> listOf("muy", "bien", "ahora")
    LearningLanguage.IT -> listOf("molto", "bene", "ora")
    LearningLanguage.EL -> listOf("πολύ", "καλά", "τώρα")
    LearningLanguage.FR -> listOf("très", "bien", "maintenant")
    LearningLanguage.AR -> listOf("جِدًّا", "الْآنَ", "هُنَا")
}

private fun stripArabicMarks(input: String): String =
    input.replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")

@Composable
private fun InteractiveGameHeader(
    title: String,
    subtitle: String,
    progress: Float,
    onClose: () -> Unit,
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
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
                    contentDescription = l.back,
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
    uiLanguage: UiLanguage = UiLanguage.AZ,
    showAudio: Boolean = true,
    hintLabel: String = gameUiHint(uiLanguage),
    onHintClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (showAudio) Arrangement.SpaceBetween else Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showAudio) {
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
                            contentDescription = l.listenNormal,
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
                            contentDescription = l.listenSlow,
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
    uiLanguage: UiLanguage = UiLanguage.AZ,
    onContinue: () -> Unit
) {
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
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
            text = gameUiCompleteTitle(pct, uiLanguage),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "$modeTitle • $correct / $total ${gameUiCorrectWord(uiLanguage)} ($pct%)",
            style = MaterialTheme.typography.titleMedium,
            color = EmeraldPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(26.dp))
        BulbulTactileButton(
            text = l.continueBtn,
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
        LearningLanguage.FR -> "abcdefghijklmnopqrstuvwxyzàâçéèêëîïôùûüœ".toList()
        LearningLanguage.AR -> "ابتثجحخدذرزسشصضطظعغفقكلمنهوي".toList()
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
                onClose = onClose,
                uiLanguage = uiLanguage
            )

            Spacer(Modifier.height(10.dp))

            if (isFinished) {
                InteractiveGameCompleteView(
                    correct = correctCount,
                    total = deck.size,
                    modeTitle = localizedModeTitle,
                    uiLanguage = uiLanguage,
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
    // CHOOSE_WORD ("Sözü seç") is purely visual/reading-based — audio belongs only to LISTEN_SELECT.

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
            // Vivid word-specific illustration card matching the Alphabet Study card style
            val wordEmoji = remember(item.id, item.targetText, item.translationAz, learningLanguage) {
                WordVisualCatalog.emojiForWord(
                    targetText = item.targetText,
                    translation = item.translationAz.ifBlank { item.translationEn },
                    topic = item.topic,
                    fallbackEmoji = "📘",
                    language = learningLanguage.code,
                    useTopicFallback = false
                )
            }
            val wordImageKey = remember(item.id, item.targetText, item.translationAz, learningLanguage) {
                WordVisualCatalog.imageKeyForWord(
                    targetText = item.targetText,
                    translation = item.translationAz.ifBlank { item.translationEn },
                    topic = item.topic,
                    language = learningLanguage.code
                )
            }
            WordIllustrationCard(
                emoji = wordEmoji,
                accentColor = topicMeta.cardColor,
                badgeText = item.cefrLevel,
                imageKey = wordImageKey,
                cardSize = 168.dp,
                emojiSize = 76.sp
            )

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
                            color = if (isEliminated) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                            else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (isEliminated) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        AudioHintActionBar(
            audioText = "",
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            hintAvailable = selectedId == null && hintLeft,
            uiLanguage = uiLanguage,
            showAudio = false,
            onHintClick = {
                options.firstOrNull { it.id != item.id && it.id !in eliminatedIds }?.let { eliminatedIds.add(it.id) }
            }
        )

        if (selectedId != null) {
            val isCorrect = selectedId == item.id
            val chosenText = options.firstOrNull { it.id == selectedId }?.targetText.orEmpty()
            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = if (isCorrect) gameUiGreatNext(uiLanguage)
                else "${gameUiCorrectPrefix(uiLanguage)}: ${item.targetText} • ${UiLocalizer.labels(uiLanguage).continueBtn}",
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
                        text = gameUiListenTitle(uiLanguage),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = gameUiTapReplay(uiLanguage),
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
                        val optEmoji = remember(opt.id, opt.targetText, opt.translationAz, learningLanguage) {
                            WordVisualCatalog.emojiForWord(
                                targetText = opt.targetText,
                                translation = opt.translationAz.ifBlank { opt.translationEn },
                                topic = opt.topic,
                                fallbackEmoji = "",
                                language = learningLanguage.code,
                                useTopicFallback = false
                            )
                        }
                        val optImageKey = remember(opt.id, opt.targetText, opt.translationAz, learningLanguage) {
                            WordVisualCatalog.imageKeyForWord(
                                targetText = opt.targetText,
                                translation = opt.translationAz.ifBlank { opt.translationEn },
                                topic = opt.topic,
                                language = learningLanguage.code
                            )
                        }
                        val optVisualFile = rememberWordVisualFile(optImageKey)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = when {
                                selectedId != null && isCorrectOpt -> EmeraldPrimary.copy(alpha = 0.22f)
                                isSelected && !isCorrectOpt -> BerryCoral.copy(alpha = 0.20f)
                                isEliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (selectedId != null && (isCorrectOpt || isSelected)) 2.5.dp else 1.dp,
                                color = when {
                                    selectedId != null && isCorrectOpt -> EmeraldPrimary
                                    isSelected && !isCorrectOpt -> BerryCoral
                                    isEliminated -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(186.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(enabled = selectedId == null && !isEliminated) {
                                    selectedId = opt.id
                                }
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1.25f)
                                        .background(
                                            when {
                                                optVisualFile != null -> Color.White
                                                isEliminated -> accent.copy(alpha = 0.08f)
                                                else -> WordVisualCatalog.pastelBackgroundFor(opt.targetText)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (optVisualFile != null) {
                                        AsyncImage(
                                            model = optVisualFile,
                                            contentDescription = opt.translation(uiLanguage),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(8.dp)
                                        )
                                    } else if (optEmoji.isNotBlank()) {
                                        Text(
                                            text = optEmoji,
                                            fontSize = 46.sp
                                        )
                                    } else {
                                        val initial = opt.targetText.trim().firstOrNull { it.isLetter() }?.uppercaseChar()?.toString() ?: "✦"
                                        Surface(
                                            shape = CircleShape,
                                            color = accent.copy(alpha = 0.22f),
                                            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.48f)),
                                            modifier = Modifier.size(66.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = initial,
                                                    fontSize = 30.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = accent
                                                )
                                            }
                                        }
                                    }
                                    if (selectedId != null && isCorrectOpt) {
                                        Surface(
                                            color = EmeraldPrimary,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                                .size(26.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("✓", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.65f)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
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
            uiLanguage = uiLanguage,
            showAudio = true,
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

    val density = LocalDensity.current.density

    @Composable
    fun GridCard(opt: TopicStudyItem, colorIdx: Int, modifier: Modifier) {
        val accent = GridAccentPalette[colorIdx % GridAccentPalette.size]
        val isEliminated = opt.id in eliminatedIds
        val isSelected = selectedId == opt.id
        val isCorrectOpt = opt.id == item.id
        // Picture stays hidden until tapped (or revealed on the correct answer after selection!)
        val isRevealed = isSelected || (selectedId != null && isCorrectOpt)
        val flipRotation by animateFloatAsState(
            targetValue = if (isRevealed) 180f else 0f,
            animationSpec = tween(durationMillis = 360),
            label = "find_visual_flip"
        )
        val optEmoji = remember(opt.id, opt.targetText, opt.translationAz, learningLanguage) {
            WordVisualCatalog.emojiForWord(
                targetText = opt.targetText,
                translation = opt.translationAz.ifBlank { opt.translationEn },
                topic = opt.topic,
                fallbackEmoji = "",
                language = learningLanguage.code,
                useTopicFallback = false
            )
        }
        val optImageKey = remember(opt.id, opt.targetText, opt.translationAz, learningLanguage) {
            WordVisualCatalog.imageKeyForWord(
                targetText = opt.targetText,
                translation = opt.translationAz.ifBlank { opt.translationEn },
                topic = opt.topic,
                language = learningLanguage.code
            )
        }
        val optVisualFile = rememberWordVisualFile(optImageKey)

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = when {
                selectedId != null && isCorrectOpt -> EmeraldPrimary.copy(alpha = 0.16f)
                isSelected && !isCorrectOpt -> BerryCoral.copy(alpha = 0.16f)
                isEliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                else -> Color(0xFF5D7491)
            },
            border = BorderStroke(
                width = if (isRevealed) 3.dp else 1.dp,
                color = when {
                    selectedId != null && isCorrectOpt -> EmeraldPrimary
                    isSelected && !isCorrectOpt -> BerryCoral
                    isEliminated -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    else -> Color(0xFF7B93B0).copy(alpha = 0.45f)
                }
            ),
            modifier = modifier
                .height(176.dp)
                .graphicsLayer {
                    rotationY = flipRotation
                    cameraDistance = 12f * density
                }
                .clip(RoundedCornerShape(24.dp))
                .clickable(enabled = selectedId == null && !isEliminated) {
                    selectedId = opt.id
                    audioManager.speak(opt.targetText, learningLanguage, 0.95f)
                }
                .testTag("find_visual_card_${opt.id}")
        ) {
            if (flipRotation <= 90f) {
                // Front face BEFORE tapping: clean slate-blue card with ONLY the target word!
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = opt.targetText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isEliminated) Color.White.copy(alpha = 0.35f) else Color.White
                    )
                }
            } else {
                // Back face AFTER tapping: reveals the 3D cartoon picture inside the card!
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .background(if (optVisualFile != null) Color.White else WordVisualCatalog.pastelBackgroundFor(opt.targetText)),
                    contentAlignment = Alignment.Center
                ) {
                    if (optVisualFile != null) {
                        AsyncImage(
                            model = optVisualFile,
                            contentDescription = opt.targetText,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFFFAF9F7), accent.copy(alpha = 0.25f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (optEmoji.isNotBlank()) {
                                Text(optEmoji, fontSize = 68.sp, modifier = Modifier.padding(bottom = 18.dp))
                            } else {
                                val initial = opt.targetText.trim().firstOrNull { it.isLetter() }?.uppercaseChar()?.toString() ?: "✦"
                                Surface(
                                    shape = CircleShape,
                                    color = accent.copy(alpha = 0.22f),
                                    border = BorderStroke(2.dp, accent.copy(alpha = 0.50f)),
                                    modifier = Modifier
                                        .padding(bottom = 18.dp)
                                        .size(78.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = initial,
                                            fontSize = 38.sp,
                                            fontWeight = FontWeight.Black,
                                            color = accent
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom pill showing revealed word & check badge
                    Surface(
                        color = if (isCorrectOpt) Color(0xE6059669) else Color(0xE6DC2626),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (isCorrectOpt) "✓ ${opt.targetText}" else "✕ ${opt.targetText}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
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
            uiLanguage = uiLanguage,
            onHintClick = {
                options.firstOrNull { it.id != item.id && it.id !in eliminatedIds }?.let { eliminatedIds.add(it.id) }
            }
        )

        if (selectedId != null) {
            val isCorrect = selectedId == item.id
            val chosen = options.firstOrNull { it.id == selectedId }?.targetText.orEmpty()
            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = if (isCorrect) gameUiGreatNext(uiLanguage)
                else "${gameUiCorrectPrefix(uiLanguage)}: ${item.targetText} • ${UiLocalizer.labels(uiLanguage).continueBtn}",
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
    val spellTarget = remember(cleanTarget, learningLanguage) {
        if (learningLanguage == LearningLanguage.AR) stripArabicMarks(cleanTarget) else cleanTarget
    }
    val useWordChips = spellTarget.contains(' ') || spellTarget.length > 14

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

    val chars = remember(item.id, spellTarget) { spellTarget.toCharArray().toList() }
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
        val ok = attempt.equals(spellTarget, ignoreCase = true)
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
            // Audio / cartoon illustration prompt card
            val wordEmoji = remember(item.id, item.targetText, item.translationAz, learningLanguage) {
                WordVisualCatalog.emojiForWord(
                    targetText = item.targetText,
                    translation = item.translationAz.ifBlank { item.translationEn },
                    topic = item.topic,
                    fallbackEmoji = "📘",
                    language = learningLanguage.code,
                    useTopicFallback = false
                )
            }
            val wordImageKey = remember(item.id, item.targetText, item.translationAz, learningLanguage) {
                WordVisualCatalog.imageKeyForWord(
                    targetText = item.targetText,
                    translation = item.translationAz.ifBlank { item.translationEn },
                    topic = item.topic,
                    language = learningLanguage.code
                )
            }
            if (isDictation) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = RoyalPurple.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, RoyalPurple.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { audioManager.speak(cleanTarget, learningLanguage, 0.85f) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (checkedState != null) {
                            WordIllustrationCard(
                                emoji = wordEmoji,
                                accentColor = RoyalPurple,
                                imageKey = wordImageKey,
                                cardSize = 86.dp,
                                emojiSize = 40.sp,
                                onClick = { audioManager.speak(cleanTarget, learningLanguage, 0.85f) }
                            )
                        } else {
                            Surface(shape = CircleShape, color = RoyalPurple, modifier = Modifier.size(60.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(30.dp))
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = gameUiSpellHeard(uiLanguage),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = item.translation(uiLanguage),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = WordVisualCatalog.pastelBackgroundFor(item.targetText),
                    border = BorderStroke(1.5.dp, topicMeta.cardColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { audioManager.speak(cleanTarget, learningLanguage, 0.95f) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        WordIllustrationCard(
                            emoji = wordEmoji,
                            accentColor = topicMeta.cardColor,
                            imageKey = wordImageKey,
                            cardSize = 96.dp,
                            emojiSize = 44.sp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.cefrLevel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SkyAzure
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.translation(uiLanguage),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                        }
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
                    text = "${gameUiCorrectSpelling(uiLanguage)}: $cleanTarget",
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
                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = gameUiDelete(uiLanguage), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(gameUiDelete(uiLanguage), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        AudioHintActionBar(
            audioText = cleanTarget,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            hintAvailable = checkedState == null && !allFilled,
            uiLanguage = uiLanguage,
            onHintClick = { revealOneHint() }
        )

        Spacer(Modifier.height(10.dp))

        BulbulTactileButton(
            text = when (checkedState) {
                true -> gameUiGreatNext(uiLanguage)
                false -> UiLocalizer.labels(uiLanguage).nextWord
                null -> gameUiCheck(uiLanguage)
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
    val bank = remember(item.id, learningLanguage) {
        (words + chunkDistractorsFor(learningLanguage).filter { it !in words }.take(2)).shuffled()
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
            val chunkEmoji = remember(item.id, item.targetText, item.translationAz, learningLanguage) {
                WordVisualCatalog.emojiForWord(
                    targetText = item.targetText,
                    translation = item.translationAz.ifBlank { item.translationEn },
                    topic = item.topic,
                    fallbackEmoji = "📘",
                    language = learningLanguage.code,
                    useTopicFallback = false
                )
            }
            val chunkImageKey = remember(item.id, item.targetText, item.translationAz, learningLanguage) {
                WordVisualCatalog.imageKeyForWord(
                    targetText = item.targetText,
                    translation = item.translationAz.ifBlank { item.translationEn },
                    topic = item.topic,
                    language = learningLanguage.code
                )
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = topicMeta.cardColor.copy(alpha = 0.18f),
                border = BorderStroke(1.5.dp, topicMeta.cardColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WordIllustrationCard(
                        emoji = chunkEmoji,
                        accentColor = topicMeta.cardColor,
                        imageKey = chunkImageKey,
                        cardSize = 84.dp,
                        emojiSize = 38.sp
                    )
                    Text(
                        text = if (isDictation) "${UiLocalizer.promptListenWrite(item.translation(uiLanguage), uiLanguage)}" else item.translation(uiLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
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
                        text = assembled.ifBlank { gameUiOrderPlaceholder(uiLanguage) },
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
                    text = "${gameUiCorrectPrefix(uiLanguage)}: ${item.targetText}",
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
            uiLanguage = uiLanguage,
            onHintClick = {
                val nextWord = words.getOrNull(chosenIndices.size) ?: return@AudioHintActionBar
                val matchIdx = bank.indices.firstOrNull { it !in chosenIndices && bank[it].equals(nextWord, ignoreCase = true) }
                if (matchIdx != null) chosenIndices.add(matchIdx)
            }
        )
        Spacer(Modifier.height(10.dp))
        BulbulTactileButton(
            text = when (checkedState) {
                true -> gameUiGreatNext(uiLanguage)
                false -> UiLocalizer.labels(uiLanguage).continueBtn
                null -> gameUiCheck(uiLanguage)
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
                onClose = onClose,
                uiLanguage = uiLanguage
            )

            Spacer(Modifier.height(12.dp))

            if (allDone) {
                InteractiveGameCompleteView(
                    correct = maxOf(1, pairs.size - mistakes.coerceAtMost(pairs.size - 1)),
                    total = pairs.size,
                    modeTitle = matchTitle,
                    uiLanguage = uiLanguage,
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
                            Icon(Icons.Default.Lightbulb, contentDescription = gameUiHint(uiLanguage), tint = AmberGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(gameUiPairHint(uiLanguage), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AmberGold)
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
                onClose = onClose,
                uiLanguage = uiLanguage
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

