package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AudioSourceKind
import com.example.core.AudioSpeechManager
import com.example.core.PronunciationResult
import com.example.data.content.CurriculumCatalog
import com.example.data.content.GrammarAndMediaCatalog
import com.example.data.local.LanguageProgressEntity
import com.example.data.local.MistakeEntity
import com.example.i18n.AppStrings
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.MascotEmotion
import com.example.ui.components.NaturalAudioControlBar
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldContainerLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import com.example.viewmodel.PracticeAiViewModel
import com.example.viewmodel.RoleplayUiState
import com.example.viewmodel.SpeechCoachUiState

private data class PracticeTabSpec(
    val label: String,
    val icon: ImageVector,
    val tint: Color
)

private data class QuizModeCardSpec(
    val mode: String,
    val title: String,
    val subtitle: String,
    val badgeText: String?,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun PracticeTabScreen(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    progress: LanguageProgressEntity,
    openMistakes: List<MistakeEntity>,
    audioManager: AudioSpeechManager,
    aiViewModel: PracticeAiViewModel,
    onLaunchQuiz: (mode: String, cefr: CefrLevel, title: String) -> Unit,
    onLaunchSentenceGame: (SentenceGameMode, CefrLevel) -> Unit = { _, _ -> },
    onShowToast: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }

    val gamesTabLabel = when (uiLanguage) {
        UiLanguage.AZ, UiLanguage.TR -> "Oyunlar"
        UiLanguage.EN -> "Games"
        UiLanguage.RU -> "Игры"
        UiLanguage.DE -> "Spiele"
        UiLanguage.FR -> "Jeux"
        UiLanguage.ES -> "Juegos"
        UiLanguage.IT -> "Giochi"
    }

    val tabs = listOf(
        PracticeTabSpec(strings.quizzesTitle, Icons.Default.Quiz, FlameOrange),
        PracticeTabSpec(strings.speakingSection, Icons.Default.Mic, SkyAzure),
        PracticeTabSpec(strings.aiDialogueSection, Icons.Default.Forum, RoyalPurple),
        PracticeTabSpec(gamesTabLabel, Icons.Default.Extension, EmeraldPrimary)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab) {
            tabs.forEachIndexed { idx, spec ->
                val selected = subTab == idx
                Tab(
                    selected = selected,
                    onClick = { subTab = idx },
                    icon = {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = spec.label,
                            tint = if (selected) spec.tint else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = spec.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (selected) spec.tint else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.testTag("practice_subtab_$idx")
                )
            }
        }

        when (subTab) {
            0 -> QuizzesHubView(strings, learningLanguage, progress, openMistakes.size, onLaunchQuiz, onShowToast)
            1 -> SpeakingPracticeView(strings, uiLanguage, learningLanguage, audioManager, aiViewModel)
            2 -> AiRoleplayChatView(strings, uiLanguage, learningLanguage, audioManager, aiViewModel)
            else -> SentenceGamesHubView(
                uiLanguage = uiLanguage,
                learningLanguage = learningLanguage,
                defaultCefr = CefrLevel.fromCode(progress.currentLevel),
                onLaunchGame = onLaunchSentenceGame
            )
        }
    }
}

@Composable
private fun QuizzesHubView(
    strings: AppStrings,
    learningLanguage: LearningLanguage,
    progress: LanguageProgressEntity,
    mistakeCount: Int,
    onLaunchQuiz: (String, CefrLevel, String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val maxUnlockedCefr = remember(progress.highestUnlockedIndex) {
        CefrLevel.fromIndex(progress.highestUnlockedIndex)
    }
    val defaultCefr = remember(learningLanguage, progress.currentLevel, progress.highestUnlockedIndex) {
        val cur = CefrLevel.fromCode(progress.currentLevel)
        if (cur.index <= maxUnlockedCefr.index) cur else maxUnlockedCefr
    }
    var selectedCefr by remember(defaultCefr) { mutableStateOf(defaultCefr) }
    val scopeInfo = remember(learningLanguage, selectedCefr, progress) {
        CurriculumCatalog.computeCurrentScope(learningLanguage, selectedCefr, progress)
    }
    val scopeRangeText = if (scopeInfo.effectiveCefr.index > 0) {
        "A1–${scopeInfo.effectiveCefr.code} • ${strings.chapterWord} 1–${scopeInfo.frontierUnitNumber}/${scopeInfo.totalUnitsInLevel}"
    } else {
        "${scopeInfo.effectiveCefr.code} • ${strings.chapterWord} 1–${scopeInfo.frontierUnitNumber}/${scopeInfo.totalUnitsInLevel}"
    }

    val quizModes = listOf(
        QuizModeCardSpec(
            mode = "quick",
            title = strings.quickQuiz,
            subtitle = "$scopeRangeText • 10s",
            badgeText = "10s",
            icon = Icons.Default.Bolt,
            tint = FlameOrange
        ),
        QuizModeCardSpec(
            mode = "daily",
            title = strings.dailyQuiz,
            subtitle = scopeRangeText,
            badgeText = null,
            icon = Icons.Default.CalendarToday,
            tint = EmeraldPrimary
        ),
        QuizModeCardSpec(
            mode = "vocab",
            title = strings.vocabularyQuiz,
            subtitle = scopeRangeText,
            badgeText = null,
            icon = Icons.Default.Translate,
            tint = SkyAzure
        ),
        QuizModeCardSpec(
            mode = "mistakes",
            title = strings.mistakeReview,
            subtitle = "$mistakeCount • $scopeRangeText",
            badgeText = if (mistakeCount > 0) mistakeCount.toString() else null,
            icon = Icons.Default.HistoryEdu,
            tint = BerryCoral
        ),
        QuizModeCardSpec(
            mode = "adaptive",
            title = strings.adaptiveQuiz,
            subtitle = scopeRangeText,
            badgeText = "AI",
            icon = Icons.Default.Psychology,
            tint = RoyalPurple
        ),
        QuizModeCardSpec(
            mode = "exam",
            title = "${strings.cefrExam} (${scopeInfo.effectiveCefr.code})",
            subtitle = "${strings.unitWord} 1–${scopeInfo.frontierUnitNumber} — ${strings.examPassNote}",
            badgeText = "50",
            icon = Icons.Default.School,
            tint = AmberGoldDark
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth().testTag("quiz_scope_banner")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(FlameOrange, AmberGoldDark)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = strings.levelQuizLabel,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${strings.levelQuizLabel} • 10 ${strings.secondsLeftLabel}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.School,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${strings.quizScopeLabel}: $scopeRangeText",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CefrLevel.entries, key = { it.code }) { lvl ->
                        val isUnlocked = lvl.index <= progress.highestUnlockedIndex
                        FilterChip(
                            selected = isUnlocked && scopeInfo.effectiveCefr == lvl,
                            onClick = {
                                if (isUnlocked) {
                                    selectedCefr = lvl
                                } else {
                                    onShowToast(strings.lockedLevelHint)
                                }
                            },
                            leadingIcon = if (!isUnlocked) {
                                {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = strings.lockedLevelHint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            label = {
                                Text(
                                    text = "${lvl.code} (${lvl.labelEn})",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("quiz_cefr_chip_${lvl.code}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.quizzesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = EmeraldPrimary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${quizModes.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        items(quizModes, key = { it.mode }) { spec ->
            BulbulCard(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().testTag("quiz_card_${spec.mode}"),
                borderColor = spec.tint.copy(alpha = 0.35f),
                onClick = { onLaunchQuiz(spec.mode, scopeInfo.effectiveCefr, "${spec.title} • $scopeRangeText") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(spec.tint.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = spec.title,
                            tint = spec.tint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = spec.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (spec.badgeText != null) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = spec.tint.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = spec.badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = spec.tint,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = spec.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = spec.tint
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeakingPracticeView(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    aiViewModel: PracticeAiViewModel
) {
    val context = LocalContext.current
    val speechState by audioManager.speechState.collectAsStateWithLifecycle()
    val audioStatus by audioManager.audioStatus.collectAsStateWithLifecycle()
    val aiCoachState by aiViewModel.speechCoachState.collectAsStateWithLifecycle()

    val phrases = remember(learningLanguage) {
        when (learningLanguage) {
            LearningLanguage.EN -> listOf(
                "Could you help me find the nearest train station?",
                "I have been studying English every morning for six months.",
                "Consistent practice transforms confidence in real conversations."
            )
            LearningLanguage.RU -> listOf(
                "Подскажите, пожалуйста, где находится ближайшая станция метро?",
                "Я изучаю русский язык каждый день с удовольствием.",
                "Регулярная практика делает речь уверенной и естественной."
            )
            LearningLanguage.DE -> listOf(
                "Entschuldigung, wie komme ich bitte zum Hauptbahnhof?",
                "Ich lerne jeden Morgen dreißig Minuten Deutsch.",
                "Übung macht den Meister und stärkt das Selbstvertrauen."
            )
            LearningLanguage.TR -> listOf(
                "Affedersiniz, en yakın metro istasyonuna nasıl gidebilirim?",
                "Her sabah düzenli olarak Türkçe pratik yapıyorum.",
                "Tekrar ve sabır konuşma özgüvenini hızla artırır."
            )
            LearningLanguage.ES -> listOf(
                "Disculpe, ¿cómo puedo llegar a la estación de tren más cercana?",
                "Practico español cada mañana durante quince minutos.",
                "La constancia mejora la pronunciación y la confianza al hablar."
            )
            LearningLanguage.IT -> listOf(
                "Mi scusi, come posso arrivare alla stazione più vicina?",
                "Studio l'italiano ogni mattina con molto entusiasmo.",
                "La pratica quotidiana rende il parlato naturale e sicuro."
            )
            LearningLanguage.EL -> listOf(
                "Συγγνώμη, πώς μπορώ να πάω στον πιο κοντινό σταθμό;",
                "Μελετάω ελληνικά κάθε πρωί με χαρά.",
                "Η καθημερινή εξάσκηση χτίζει αυτοπεποίθηση στην ομιλία."
            )
            LearningLanguage.FR -> listOf(
                "Excusez-moi, pourriez-vous m'indiquer la gare la plus proche ?",
                "J'étudie le français chaque matin avec beaucoup de plaisir.",
                "Une pratique régulière renforce la confiance à l'oral."
            )
            LearningLanguage.AR -> listOf(
                "عَفْوًا، هَلْ يُمْكِنُكَ مُسَاعَدَتِي فِي الْعُثُورِ عَلَى أَقْرَبِ مَحَطَّةِ قِطَارٍ؟",
                "أَتَعَلَّمُ اللُّغَةَ الْعَرَبِيَّةَ كُلَّ صَبَاحٍ بِشَغَفٍ.",
                "التَّدْرِيبُ الْمُسْتَمِرُّ يَبْنِي الثِّقَةَ فِي الْمُحَادَثَةِ."
            )
        }
    }
    var phraseIdx by remember(learningLanguage) { mutableIntStateOf(0) }
    val displayIdx = phraseIdx % phrases.size
    val targetPhrase = phrases[displayIdx]
    var pronunciationResult by remember(learningLanguage) { mutableStateOf<PronunciationResult?>(null) }
    LaunchedEffect(learningLanguage) {
        aiViewModel.resetSpeechCoach()
    }

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            audioManager.startListening(learningLanguage) { spoken ->
                pronunciationResult = audioManager.evaluatePronunciation(targetPhrase, spoken)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(SkyAzure, SkyAzureDark)))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BulbulMascot(
                            emotion = when {
                                audioStatus.isPlaying -> MascotEmotion.SPEAKING
                                speechState.isListening -> MascotEmotion.THINKING
                                else -> MascotEmotion.IDLE
                            },
                            isSpeaking = audioStatus.isPlaying,
                            size = 64.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.speakingSection,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            val langFlag = when (learningLanguage) {
                                LearningLanguage.EN -> "🇬🇧"
                                LearningLanguage.RU -> "🇷🇺"
                                LearningLanguage.DE -> "🇩🇪"
                                LearningLanguage.TR -> "🇹🇷"
                                LearningLanguage.ES -> "🇪🇸"
                                LearningLanguage.IT -> "🇮🇹"
                                LearningLanguage.EL -> "🇬🇷"
                                LearningLanguage.FR -> "🇫🇷"
                                LearningLanguage.AR -> "🇸🇦"
                            }
                            Text(
                                text = "$langFlag ${learningLanguage.displayName(uiLanguage)} • ${displayIdx + 1}/${phrases.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            if (audioStatus.activeVoice.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Edge TTS: ${audioStatus.activeVoice}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = SkyAzure.copy(alpha = 0.35f)) {
                Text(
                    text = targetPhrase,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                NaturalAudioControlBar(
                    textToSpeak = targetPhrase,
                    learningLanguage = learningLanguage,
                    audioManager = audioManager,
                    strings = strings,
                    showVoiceToggles = false
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (audioStatus.activeSource) {
                            AudioSourceKind.EDGE_TTS_LIVE, AudioSourceKind.EDGE_TTS_CACHE -> "Neural Edge TTS"
                            AudioSourceKind.DEVICE_TTS -> when (uiLanguage) {
                                UiLanguage.AZ -> "Cihaz TTS"
                                UiLanguage.EN -> "Device TTS"
                                UiLanguage.RU -> "TTS устройства"
                                UiLanguage.DE -> "Geräte-TTS"
                                UiLanguage.TR -> "Cihaz TTS"
                                UiLanguage.FR -> "TTS de l'appareil"
                                UiLanguage.ES -> "TTS del dispositivo"
                                UiLanguage.IT -> "TTS del dispositivo"
                            }
                            AudioSourceKind.LOCAL_ASSET -> "MP3 Audio"
                            else -> "Edge Neural TTS"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    AssistChip(
                        onClick = {
                            phraseIdx++
                            pronunciationResult = null
                            aiViewModel.resetSpeechCoach()
                        },
                        label = { Text(strings.nextQuestion, fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(Icons.Default.SkipNext, null, Modifier.size(18.dp)) }
                    )
                }
            }

            BulbulTactileButton(
                text = if (speechState.isListening) strings.listeningInProgress else strings.tapToSpeak,
                containerColor = if (speechState.isListening) FlameOrange else SkyAzure,
                lipColor = if (speechState.isListening) BerryCoral else SkyAzureDark,
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        audioManager.startListening(learningLanguage) { spoken ->
                            pronunciationResult = audioManager.evaluatePronunciation(targetPhrase, spoken)
                        }
                    } else {
                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("speaking_mic_button"),
                leadingIcon = { Icon(Icons.Default.Mic, null, tint = Color.White) }
            )

            if (!speechState.error.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ErrorOutline, null, tint = BerryCoral, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = speechState.error.orEmpty(),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            pronunciationResult?.let { res ->
                BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = EmeraldPrimary.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = EmeraldPrimary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.pronunciationScore}: ${res.scorePercent}%",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = res.spokenPhrase,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        res.matchedWords.forEach { (word, ok) ->
                            Surface(
                                color = if (ok) EmeraldContainerLight else MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (ok) "✓ $word" else "✕ $word",
                                    color = if (ok) EmeraldDark else MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    BulbulTactileButton(
                        text = "AI Coach Feedback",
                        containerColor = RoyalPurple,
                        lipColor = RoyalPurpleDark,
                        onClick = { aiViewModel.analyzeSpeechWithAi(targetPhrase, res.spokenPhrase, learningLanguage, uiLanguage) },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = Color.White) }
                    )
                }
            }

            when (val cs = aiCoachState) {
                SpeechCoachUiState.Idle -> Unit
                SpeechCoachUiState.Loading -> Box(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = RoyalPurple)
                }
                is SpeechCoachUiState.Error -> Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = cs.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                is SpeechCoachUiState.Success -> {
                    BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = RoyalPurple.copy(alpha = 0.55f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RoyalPurple.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, tint = RoyalPurple)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "AI Coach: ${cs.data.naturalnessScore}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalPurple
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(cs.data.feedbackInUiLang, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            color = EmeraldPrimary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "→ ${cs.data.nativeSuggestion}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiRoleplayChatView(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    aiViewModel: PracticeAiViewModel
) {
    val state by aiViewModel.roleplayState.collectAsStateWithLifecycle()
    var messageInput by remember(learningLanguage) { mutableStateOf("") }
    LaunchedEffect(learningLanguage) {
        aiViewModel.resetRoleplay()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(GrammarAndMediaCatalog.roleplayScenarios, key = { it.id }) { sc ->
                    val active = (state as? RoleplayUiState.Active)?.scenario?.id == sc.id
                    FilterChip(
                        selected = active,
                        onClick = { aiViewModel.startScenario(sc, learningLanguage) },
                        label = { Text(sc.title(uiLanguage), fontWeight = FontWeight.Bold) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            when (val st = state) {
                RoleplayUiState.Idle -> {
                    BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = RoyalPurple.copy(alpha = 0.35f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BulbulMascot(emotion = MascotEmotion.TYPING, size = 80.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.aiDialogueSection,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalPurple
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = when (uiLanguage) {
                                        UiLanguage.AZ -> "Yuxarıdakı ssenarilərdən birini seçib BÜLBÜL AI ilə canlı söhbətə başla!"
                                        UiLanguage.EN -> "Choose one of the scenarios above to start a live chat with BÜLBÜL AI!"
                                        UiLanguage.RU -> "Выберите один из сценариев выше, чтобы начать диалог с BÜLBÜL AI!"
                                        UiLanguage.DE -> "Wähle oben ein Szenario aus, um einen Live-Chat mit BÜLBÜL AI zu starten!"
                                        UiLanguage.TR -> "Yukarıdaki senaryolardan birini seçip BÜLBÜL AI ile canlı sohbete başla!"
                                        UiLanguage.FR -> "Choisis un scénario ci-dessus pour démarrer une discussion avec BÜLBÜL AI !"
                                        UiLanguage.ES -> "¡Elige un escenario arriba para iniciar una charla con BÜLBÜL AI!"
                                        UiLanguage.IT -> "Scegli uno scenario sopra per iniziare una chat con BÜLBÜL AI!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                RoleplayUiState.Loading -> Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = RoyalPurple)
                }
                is RoleplayUiState.Active -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(st.messages) { msg ->
                            BulbulCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = if (msg.isUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surface,
                                borderColor = if (msg.isUser) EmeraldPrimary.copy(alpha = 0.55f) else RoyalPurple.copy(alpha = 0.45f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (msg.isUser) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { audioManager.speak(msg.text, learningLanguage, 0.95f) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = strings.listenNormal,
                                            tint = if (msg.isUser) EmeraldPrimary else RoyalPurple
                                        )
                                    }
                                }
                                if (msg.translation.isNotBlank()) {
                                    Text(
                                        text = msg.translation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (msg.correction.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, null, tint = SkyAzure, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = msg.correction,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = SkyAzureDark
                                        )
                                    }
                                }
                                if (msg.feedback.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Lightbulb, null, tint = AmberGoldDark, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = msg.feedback,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AmberGoldDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    st.error?.let { err ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            label = { Text(strings.sendMessageHint) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("roleplay_chat_input")
                        )
                        Spacer(Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = {
                                val txt = messageInput
                                if (txt.isNotBlank()) {
                                    messageInput = ""
                                    aiViewModel.sendRoleplayMessage(txt, learningLanguage, uiLanguage)
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .testTag("roleplay_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = strings.sendMessageHint
                            )
                        }
                    }
                }
            }
        }
    }
}
