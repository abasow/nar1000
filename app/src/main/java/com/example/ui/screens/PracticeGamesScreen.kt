package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldContainerLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import com.example.viewmodel.PracticeAiViewModel
import com.example.viewmodel.RoleplayUiState
import com.example.viewmodel.SpeechCoachUiState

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
    onShowToast: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        strings.quizzesTitle,
        strings.speakingSection,
        strings.aiDialogueSection
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = subTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    text = { Text(label, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("practice_subtab_$idx")
                )
            }
        }

        when (subTab) {
            0 -> QuizzesHubView(strings, learningLanguage, progress, openMistakes.size, onLaunchQuiz, onShowToast)
            1 -> SpeakingPracticeView(strings, uiLanguage, learningLanguage, audioManager, aiViewModel)
            else -> AiRoleplayChatView(strings, uiLanguage, learningLanguage, audioManager, aiViewModel)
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
        Triple("quick", strings.quickQuiz, Icons.Default.Bolt to FlameOrange),
        Triple("daily", strings.dailyQuiz, Icons.Default.CalendarToday to EmeraldPrimary),
        Triple("vocab", strings.vocabularyQuiz, Icons.Default.Translate to SkyAzure),
        Triple("mistakes", "${strings.mistakeReview} ($mistakeCount)", Icons.Default.HistoryEdu to BerryCoral),
        Triple("adaptive", strings.adaptiveQuiz, Icons.Default.Psychology to RoyalPurple),
        Triple("exam", "${strings.cefrExam} (${scopeInfo.effectiveCefr.code} • 50)", Icons.Default.School to AmberGoldDark)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                Surface(
                    color = FlameOrange.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Timer, null, tint = FlameOrange)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${strings.levelQuizLabel} • 10 ${strings.secondsLeftLabel}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FlameOrange
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = EmeraldPrimary.copy(alpha = 0.11f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("quiz_scope_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.School, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${strings.quizScopeLabel}: $scopeRangeText",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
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
            }
        }

        items(quizModes, key = { it.first }) { (mode, title, iconAndTint) ->
            BulbulCard(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().testTag("quiz_card_$mode"),
                borderColor = iconAndTint.second.copy(alpha = 0.5f),
                onClick = { onLaunchQuiz(mode, scopeInfo.effectiveCefr, "$title • $scopeRangeText") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = iconAndTint.second.copy(alpha = 0.15f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(iconAndTint.first, null, tint = iconAndTint.second)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            when (mode) {
                                "exam" -> "${scopeInfo.effectiveCefr.code} (${strings.unitWord} 1–${scopeInfo.frontierUnitNumber}) — ${strings.examPassNote}"
                                "mistakes" -> "$mistakeCount items • $scopeRangeText"
                                else -> "$scopeRangeText • ⚡ 10s"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Default.Quiz, null, tint = iconAndTint.second)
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
        }
    }
    var phraseIdx by remember(learningLanguage) { mutableIntStateOf(0) }
    val targetPhrase = phrases[phraseIdx % phrases.size]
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
        Column(modifier = Modifier.widthIn(max = 620.dp)) {
            BulbulCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BulbulMascot(
                        emotion = if (speechState.isListening) MascotEmotion.LISTENING else MascotEmotion.SPEAKING,
                        size = 76.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(targetPhrase, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = { audioManager.speak(targetPhrase, learningLanguage, 0.9f) },
                                label = { Text(strings.listenNormal) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(16.dp)) }
                            )
                            AssistChip(
                                onClick = {
                                    phraseIdx++
                                    pronunciationResult = null
                                    aiViewModel.resetSpeechCoach()
                                },
                                label = { Text(strings.nextQuestion) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            BulbulTactileButton(
                text = if (speechState.isListening) strings.listeningInProgress else strings.tapToSpeak,
                containerColor = SkyAzure,
                lipColor = SkyAzureDark,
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
                Spacer(Modifier.height(8.dp))
                Text(speechState.error.orEmpty(), color = BerryCoral, style = MaterialTheme.typography.bodySmall)
            }

            pronunciationResult?.let { res ->
                Spacer(Modifier.height(14.dp))
                BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = EmeraldPrimary) {
                    Text("${strings.pronunciationScore}: ${res.scorePercent}%", style = MaterialTheme.typography.headlineSmall, color = EmeraldPrimary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        res.matchedWords.forEach { (word, ok) ->
                            Surface(
                                color = if (ok) EmeraldContainerLight else MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    word,
                                    color = if (ok) EmeraldPrimary else MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    BulbulTactileButton(
                        text = "AI Coach Feedback",
                        containerColor = RoyalPurple,
                        lipColor = Color(0xFF6D28D9),
                        onClick = { aiViewModel.analyzeSpeechWithAi(targetPhrase, res.spokenPhrase, learningLanguage, uiLanguage) },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = Color.White) }
                    )
                }
            }

            when (val cs = aiCoachState) {
                SpeechCoachUiState.Idle -> Unit
                SpeechCoachUiState.Loading -> CircularProgressIndicator(Modifier.padding(16.dp))
                is SpeechCoachUiState.Error -> Text(cs.message, color = BerryCoral, modifier = Modifier.padding(8.dp))
                is SpeechCoachUiState.Success -> {
                    Spacer(Modifier.height(10.dp))
                    BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = RoyalPurple) {
                        Text("AI Coach: ${cs.data.naturalnessScore}%", style = MaterialTheme.typography.titleMedium, color = RoyalPurple)
                        Text(cs.data.feedbackInUiLang, style = MaterialTheme.typography.bodyMedium)
                        Text("→ ${cs.data.nativeSuggestion}", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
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
            // Scenario Selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GrammarAndMediaCatalog.roleplayScenarios.forEach { sc ->
                    val active = (state as? RoleplayUiState.Active)?.scenario?.id == sc.id
                    AssistChip(
                        onClick = { aiViewModel.startScenario(sc, learningLanguage) },
                        label = { Text(sc.title(uiLanguage)) },
                        leadingIcon = if (active) { { Icon(Icons.Default.Forum, null, Modifier.size(16.dp)) } } else null
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            when (val st = state) {
                RoleplayUiState.Idle -> {
                    BulbulCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BulbulMascot(emotion = MascotEmotion.TYPING, size = 84.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Select a roleplay scenario above to chat live with BÜLBÜL AI Tutor!",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                RoleplayUiState.Loading -> CircularProgressIndicator()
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
                                borderColor = if (msg.isUser) EmeraldPrimary else RoyalPurple.copy(alpha = 0.5f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(msg.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { audioManager.speak(msg.text, learningLanguage, 0.95f) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = EmeraldPrimary)
                                    }
                                }
                                if (msg.translation.isNotBlank()) {
                                    Text(msg.translation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (msg.correction.isNotBlank()) {
                                    Text("✓ ${msg.correction}", style = MaterialTheme.typography.labelLarge, color = SkyAzure)
                                }
                                if (msg.feedback.isNotBlank()) {
                                    Text("💡 ${msg.feedback}", style = MaterialTheme.typography.bodySmall, color = AmberGoldDark)
                                }
                            }
                        }
                    }

                    st.error?.let { err ->
                        Text(err, color = BerryCoral, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 4.dp))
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
                        IconButton(
                            onClick = {
                                val txt = messageInput
                                messageInput = ""
                                aiViewModel.sendRoleplayMessage(txt, learningLanguage, uiLanguage)
                            },
                            modifier = Modifier.size(52.dp).testTag("roleplay_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, null, tint = EmeraldPrimary)
                        }
                    }
                }
            }
        }
    }
}
