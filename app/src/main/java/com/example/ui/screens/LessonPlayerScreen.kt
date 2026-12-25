package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AudioSpeechManager
import com.example.data.content.ExerciseItem
import com.example.data.content.ExerciseType
import com.example.data.content.LessonBriefing
import com.example.data.local.EnglishAccent
import com.example.data.local.VoiceGender
import com.example.i18n.AppStrings
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.MascotEmotion
import com.example.ui.components.NaturalAudioControlBar
import com.example.ui.components.WordIllustrationCard
import com.example.ui.components.WordVisualCatalog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldContainerLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonExercisePlayer(
    title: String,
    exercises: List<ExerciseItem>,
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    briefing: LessonBriefing? = null,
    isSpeedQuizMode: Boolean = false,
    isExamMode: Boolean = false,
    questionTimeSeconds: Int = 10,
    englishAccent: EnglishAccent = EnglishAccent.US,
    voiceGender: VoiceGender = VoiceGender.FEMALE,
    onChangeAccent: ((EnglishAccent) -> Unit)? = null,
    onChangeGender: ((VoiceGender) -> Unit)? = null,
    onAttemptRecorded: (item: ExerciseItem, isCorrect: Boolean, userAnswer: String, responseMs: Long) -> Unit,
    onPracticeWeakTopics: ((List<String>) -> Unit)? = null,
    onCompleted: (correctCount: Int, totalCount: Int, earnedXp: Int) -> Unit,
    onClose: () -> Unit
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    var finished by remember(exercises) { mutableStateOf(false) }

    val requestExit = {
        if (finished) onClose() else showExitConfirm = true
    }
    BackHandler { requestExit() }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(com.example.i18n.UiLocalizer.exitLessonTitle(uiLanguage), fontWeight = FontWeight.ExtraBold) },
            text = { Text(com.example.i18n.UiLocalizer.exitLessonBody(uiLanguage)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onClose()
                    },
                    modifier = Modifier.testTag("lesson_exit_confirm_button")
                ) {
                    Text(
                        com.example.i18n.UiLocalizer.exitLessonConfirm(uiLanguage),
                        color = BerryCoral,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitConfirm = false },
                    modifier = Modifier.testTag("lesson_exit_cancel_button")
                ) {
                    Text(
                        com.example.i18n.UiLocalizer.exitLessonStay(uiLanguage),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    val context = LocalContext.current
    val speechState by audioManager.speechState.collectAsStateWithLifecycle()
    val audioStatus by audioManager.audioStatus.collectAsStateWithLifecycle()

    var showBriefing by remember(briefing, exercises) {
        mutableStateOf(briefing != null && !isExamMode && !isSpeedQuizMode)
    }

    val queue = remember(exercises) { mutableStateListOf<ExerciseItem>().apply { addAll(exercises) } }
    var cursor by remember(exercises) { mutableIntStateOf(0) }
    val masteredIds = remember(exercises) { mutableStateListOf<String>() }
    val missedTopics = remember(exercises) { mutableStateListOf<String>() }
    var firstTryCorrectCount by remember(exercises) { mutableIntStateOf(0) }

    var selectedOption by remember { mutableStateOf<String?>(null) }
    var typedText by remember { mutableStateOf("") }
    val orderedWords = remember { mutableStateListOf<String>() }

    // Interactive Word Matching state
    var selectedMatchLeft by remember(cursor) { mutableStateOf<String?>(null) }
    val matchedPairs = remember(cursor) { mutableStateListOf<String>() }
    var matchErrorFlash by remember(cursor) { mutableStateOf(false) }

    var checked by remember { mutableStateOf(false) }
    var isAnswerCorrect by remember { mutableStateOf(false) }
    var questionStartedMs by remember(cursor) { mutableLongStateOf(System.currentTimeMillis()) }

    // Global non-repeating mascot combo system
    var comboStreak by remember(exercises) { mutableIntStateOf(0) }
    val comboEmotions = remember {
        listOf(
            MascotEmotion.HAPPY_FLAP,
            MascotEmotion.STREAK,
            MascotEmotion.SUPERHERO,
            MascotEmotion.CELEBRATE,
            MascotEmotion.LEVEL_UP,
            MascotEmotion.EXPLORER,
            MascotEmotion.SPEAKING
        )
    }
    var lastComboPoseIndex by remember(exercises) { mutableIntStateOf(-1) }
    var activeComboEmotion by remember(exercises) { mutableStateOf<MascotEmotion?>(null) }

    val timerActive = isSpeedQuizMode || isExamMode
    var secondsLeft by remember(cursor, timerActive, questionTimeSeconds, exercises) {
        mutableIntStateOf(questionTimeSeconds.coerceAtLeast(5))
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val currentEx = queue.getOrNull(cursor)
            if (currentEx != null) {
                audioManager.startListening(learningLanguage) { spoken ->
                    typedText = spoken
                }
            }
        }
    }

    // 1. Pre-Lesson Structured Briefing Screen (Busuu-style Study Card before Drills)
    if (showBriefing && briefing != null) {
        LessonBriefingStudyScreen(
            title = title,
            briefing = briefing,
            uiLanguage = uiLanguage,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            strings = strings,
            englishAccent = englishAccent,
            voiceGender = voiceGender,
            onChangeAccent = onChangeAccent,
            onChangeGender = onChangeGender,
            onStartExercises = { showBriefing = false },
            onClose = onClose
        )
        return
    }

    fun advanceNext() {
        if (cursor + 1 >= queue.size) {
            finished = true
        } else {
            cursor++
            selectedOption = null
            typedText = ""
            orderedWords.clear()
            selectedMatchLeft = null
            matchedPairs.clear()
            matchErrorFlash = false
            checked = false
            isAnswerCorrect = false
        }
    }

    fun recordResult(ex: ExerciseItem, correct: Boolean, userAnswer: String, elapsedMs: Long) {
        val isInitialAttempt = cursor < exercises.size
        if (correct) {
            if (ex.id !in masteredIds) {
                masteredIds.add(ex.id)
                if (isInitialAttempt) firstTryCorrectCount++
            }
            comboStreak++
            if (comboStreak >= 2) {
                val nextPoseIdx = (lastComboPoseIndex + 1) % comboEmotions.size
                lastComboPoseIndex = nextPoseIdx
                activeComboEmotion = comboEmotions[nextPoseIdx]
            } else {
                activeComboEmotion = null
            }
        } else {
            comboStreak = 0
            activeComboEmotion = null
            if (ex.topic.isNotBlank() && ex.topic !in missedTopics) {
                missedTopics.add(ex.topic)
            }
            if (!isExamMode) {
                val hasUpcomingDuplicate = (cursor + 1 until queue.size).any { queue[it].id == ex.id }
                if (!hasUpcomingDuplicate && queue.size < exercises.size * 3) {
                    val insertPos = minOf(queue.size, cursor + 3)
                    queue.add(insertPos, ex)
                }
            }
        }
        isAnswerCorrect = correct
        checked = true
        onAttemptRecorded(ex, correct, userAnswer, elapsedMs)
    }

    if (exercises.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .systemBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BulbulMascot(emotion = MascotEmotion.THINKING, size = 140.dp)
            Spacer(Modifier.height(12.dp))
            Text(com.example.i18n.UiLocalizer.noExercisesYetMsg(uiLanguage), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            BulbulTactileButton(text = strings.backBtn, onClick = onClose)
        }
        return
    }

    if (finished) {
        val total = exercises.size.coerceAtLeast(1)
        val displayCorrect = if (isExamMode) {
            firstTryCorrectCount.coerceAtMost(total)
        } else {
            maxOf(firstTryCorrectCount, masteredIds.size).coerceAtMost(total)
        }
        val pct = (displayCorrect * 100) / total
        val passThreshold = if (isExamMode && total >= 40) 75 else 70
        val passed = pct >= passThreshold
        val xp = if (isExamMode) {
            if (passed) 20 + displayCorrect * 3 else 10 + displayCorrect
        } else {
            15 + masteredIds.size * 5
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BulbulMascot(
                    emotion = if (passed) MascotEmotion.CELEBRATE else MascotEmotion.SAD_ENCOURAGE,
                    size = 165.dp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (passed) strings.mascotCelebrate else strings.mascotWrong,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                BulbulCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$pct%", style = MaterialTheme.typography.headlineMedium, color = EmeraldPrimary)
                            Text("$displayCorrect / $total", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("+$xp XP", style = MaterialTheme.typography.headlineMedium, color = AmberGold)
                            Text("Bonus", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (missedTopics.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    BulbulCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = FlameOrange.copy(alpha = 0.08f)
                    ) {
                        Text(
                            text = com.example.i18n.UiLocalizer.weakTopicsHint(uiLanguage),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FlameOrange
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            missedTopics.take(5).forEach { topic ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = topic.replace('_', ' '),
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        if (onPracticeWeakTopics != null) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onPracticeWeakTopics(missedTopics.toList()) },
                                modifier = Modifier.fillMaxWidth().testTag("practice_weak_topics_btn")
                            ) {
                                Text(com.example.i18n.UiLocalizer.reviewWeakTopicsBtn(uiLanguage))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                BulbulTactileButton(
                    text = strings.finishLesson,
                    onClick = { onCompleted(displayCorrect, total, xp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson_finish_button")
                )
            }
        }
        return
    }

    val ex = queue[cursor]
    val progress = if (isExamMode) {
        (cursor + if (checked) 1 else 0).toFloat() / exercises.size.coerceAtLeast(1).toFloat()
    } else {
        masteredIds.size.toFloat() / exercises.size.coerceAtLeast(1).toFloat()
    }

    // Per-question countdown timer for speed quiz and exam modes
    LaunchedEffect(cursor, checked, finished, timerActive, questionTimeSeconds) {
        if (timerActive && !checked && !finished) {
            val limit = questionTimeSeconds.coerceAtLeast(5)
            secondsLeft = limit
            while (secondsLeft > 0 && !checked) {
                delay(1000L)
                if (!checked) secondsLeft--
            }
            if (secondsLeft <= 0 && !checked && !finished) {
                recordResult(ex, false, "", limit * 1000L)
            }
        }
    }

    LaunchedEffect(cursor, checked, isAnswerCorrect, timerActive) {
        if (timerActive && checked && isAnswerCorrect && !finished) {
            delay(if (isExamMode) 600L else 750L)
            advanceNext()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = requestExit, modifier = Modifier.testTag("lesson_close_button")) {
                    Icon(Icons.Default.Close, contentDescription = strings.cancelBtn)
                }
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = EmeraldPrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.width(10.dp))
                if (timerActive) {
                    val urgent = secondsLeft <= 3
                    Surface(
                        color = if (urgent) BerryCoral.copy(alpha = 0.16f) else FlameOrange.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, if (urgent) BerryCoral else FlameOrange),
                        modifier = Modifier.testTag("speed_timer_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Timer,
                                contentDescription = strings.secondsLeftLabel,
                                tint = if (urgent) BerryCoral else FlameOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${secondsLeft}s",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (urgent) BerryCoral else FlameOrange
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Text(text = "${cursor + 1}/${queue.size}", style = MaterialTheme.typography.labelLarge)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (briefing != null && !isExamMode && !isSpeedQuizMode) {
                    AssistChip(
                        onClick = { showBriefing = true },
                        label = { Text(com.example.i18n.UiLocalizer.labels(uiLanguage).rules) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(16.dp)) }
                    )
                }
                if (cursor >= exercises.size) {
                    Spacer(Modifier.width(6.dp))
                    Surface(color = AmberGold.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Replay, null, modifier = Modifier.size(14.dp), tint = AmberGold)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.repeatIncorrectLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Combo banner
            AnimatedVisibility(
                visible = checked && isAnswerCorrect && comboStreak >= 2 && activeComboEmotion != null,
                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f)
            ) {
                Surface(
                    color = AmberGold.copy(alpha = 0.18f),
                    border = BorderStroke(1.5.dp, AmberGold),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("combo_streak_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BulbulMascot(emotion = activeComboEmotion ?: MascotEmotion.STREAK, size = 50.dp)
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.Default.Bolt, null, tint = FlameOrange)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${comboStreak}x ${strings.comboStreakLabel}!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberGold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 10.dp)
            ) {
                val hasSelectedAnswer = !selectedOption.isNullOrBlank() ||
                    orderedWords.isNotEmpty() ||
                    typedText.isNotBlank() ||
                    selectedMatchLeft != null ||
                    matchedPairs.isNotEmpty()

                Row(verticalAlignment = Alignment.CenterVertically) {
                    BulbulMascot(
                        emotion = when {
                            checked && isAnswerCorrect -> activeComboEmotion ?: MascotEmotion.HAPPY_FLAP
                            checked && !isAnswerCorrect -> MascotEmotion.SAD_ENCOURAGE
                            audioStatus.isPlaying -> MascotEmotion.SPEAKING
                            hasSelectedAnswer -> MascotEmotion.AHA
                            speechState.isListening -> MascotEmotion.THINKING
                            else -> MascotEmotion.THINKING
                        },
                        isSpeaking = audioStatus.isPlaying,
                        size = 74.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = ex.prompt(uiLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Vivid word illustration card for lesson vocabulary exercises (mirrors Alphabet Study cards)
                if (!isExamMode && !isSpeedQuizMode &&
                    (ex.type == ExerciseType.MULTIPLE_CHOICE || ex.type == ExerciseType.SPEAKING_REPEAT)
                ) {
                    val wordCandidate = ex.targetText.trim()
                    val isShortWord = wordCandidate.isNotBlank() && wordCandidate.split(' ').size <= 3 && !wordCandidate.contains(" + ")
                    if (isShortWord) {
                        val matchedEmoji = remember(ex.id, wordCandidate, learningLanguage) {
                            WordVisualCatalog.emojiForWord(
                                targetText = wordCandidate,
                                translation = ex.prompt(uiLanguage),
                                topic = ex.topic,
                                fallbackEmoji = "",
                                language = learningLanguage.code,
                                useTopicFallback = false
                            )
                        }
                        val matchedImageKey = remember(ex.id, wordCandidate, learningLanguage) {
                            WordVisualCatalog.imageKeyForWord(
                                targetText = wordCandidate,
                                translation = ex.prompt(uiLanguage),
                                topic = ex.topic,
                                language = learningLanguage.code
                            )
                        }
                        if (matchedEmoji.isNotBlank() || matchedImageKey != null) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                WordIllustrationCard(
                                    emoji = matchedEmoji.ifBlank { "📘" },
                                    accentColor = SkyAzure,
                                    badgeText = ex.cefrLevel.ifBlank { null },
                                    imageKey = matchedImageKey,
                                    cardSize = 132.dp,
                                    emojiSize = 62.sp,
                                    onClick = if (ex.audioText.isNotBlank()) {
                                        { audioManager.speak(ex.audioText, learningLanguage, 1.0f) }
                                    } else null
                                )
                            }
                        }
                    }
                }

                // Upgraded Natural Neural Voice Control Bar
                if (ex.audioText.isNotBlank()) {
                    NaturalAudioControlBar(
                        textToSpeak = ex.audioText,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        strings = strings,
                        showVoiceToggles = false,
                        englishAccent = englishAccent,
                        voiceGender = voiceGender,
                        onChangeAccent = onChangeAccent,
                        onChangeGender = onChangeGender
                    )
                    Spacer(Modifier.height(12.dp))
                }

                when (ex.type) {
                    ExerciseType.WORD_MATCHING -> {
                        val pairs = remember(ex.id) {
                            ex.options.mapNotNull { raw ->
                                val parts = raw.split("=")
                                if (parts.size >= 2) parts[0].trim() to parts[1].trim() else null
                            }
                        }
                        val rightShuffled = remember(ex.id) { pairs.map { it.second }.shuffled() }

                        if (matchErrorFlash) {
                            Text(
                                text = com.example.i18n.UiLocalizer.labels(uiLanguage).matchMismatch,
                                style = MaterialTheme.typography.labelMedium,
                                color = BerryCoral,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                pairs.forEach { (leftWord, _) ->
                                    val isMatched = leftWord in matchedPairs
                                    val isSel = selectedMatchLeft == leftWord
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !checked && !isMatched) {
                                                selectedMatchLeft = leftWord
                                                matchErrorFlash = false
                                                audioManager.speak(leftWord, learningLanguage, 1.0f)
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = when {
                                            isMatched -> EmeraldPrimary.copy(alpha = 0.20f)
                                            isSel -> SkyAzure.copy(alpha = 0.16f)
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        border = BorderStroke(
                                            2.dp,
                                            when {
                                                isMatched -> EmeraldPrimary
                                                isSel -> SkyAzure
                                                else -> MaterialTheme.colorScheme.outline
                                            }
                                        )
                                    ) {
                                        Text(
                                            text = leftWord,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                rightShuffled.forEach { rightAz ->
                                    val ownerLeft = pairs.firstOrNull { it.second == rightAz }?.first
                                    val isMatched = ownerLeft != null && ownerLeft in matchedPairs
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !checked && !isMatched && selectedMatchLeft != null) {
                                                if (selectedMatchLeft == ownerLeft && ownerLeft != null) {
                                                    matchedPairs.add(ownerLeft)
                                                    selectedMatchLeft = null
                                                    matchErrorFlash = false
                                                    if (matchedPairs.size == pairs.size) {
                                                        val elapsed = (System.currentTimeMillis() - questionStartedMs).coerceAtLeast(500L)
                                                        recordResult(ex, true, ex.correctAnswer, elapsed)
                                                    }
                                                } else {
                                                    matchErrorFlash = true
                                                    selectedMatchLeft = null
                                                }
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isMatched) EmeraldPrimary.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(2.dp, if (isMatched) EmeraldPrimary else MaterialTheme.colorScheme.outline)
                                    ) {
                                        Text(
                                            text = rightAz,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ExerciseType.TRUE_FALSE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ex.options.forEachIndexed { idx, opt ->
                                val isSel = selectedOption == opt
                                val isTrueLabel = idx == 0
                                val borderColor = when {
                                    checked && opt == ex.correctAnswer -> EmeraldPrimary
                                    checked && isSel && opt != ex.correctAnswer -> BerryCoral
                                    isSel -> SkyAzure
                                    else -> MaterialTheme.colorScheme.outline
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(enabled = !checked) { selectedOption = opt }
                                        .testTag("tf_option_$idx"),
                                    shape = RoundedCornerShape(18.dp),
                                    color = when {
                                        checked && opt == ex.correctAnswer -> EmeraldPrimary.copy(alpha = 0.20f)
                                        isSel -> SkyAzure.copy(alpha = 0.14f)
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(2.dp, borderColor)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 22.dp, horizontal = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (isTrueLabel) "✓" else "✗",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = if (isTrueLabel) EmeraldPrimary else BerryCoral,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(opt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    ExerciseType.MULTIPLE_CHOICE,
                    ExerciseType.LISTENING_SELECT,
                    ExerciseType.GRAMMAR_FILL,
                    ExerciseType.CORRECT_MISTAKE,
                    ExerciseType.READING_COMPREHENSION,
                    ExerciseType.DIALOGUE_COMPLETION,
                    ExerciseType.SITUATION_RESPONSE -> {
                        if ((ex.type == ExerciseType.GRAMMAR_FILL || ex.type == ExerciseType.READING_COMPREHENSION) &&
                            ex.targetText.contains("___")
                        ) {
                            BulbulCard(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ) {
                                Text(
                                    text = ex.targetText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        ex.options.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == opt
                            val borderColor = when {
                                checked && opt == ex.correctAnswer -> EmeraldPrimary
                                checked && isSelected && opt != ex.correctAnswer -> BerryCoral
                                isSelected -> SkyAzure
                                else -> MaterialTheme.colorScheme.outline
                            }
                            val bgColor = when {
                                checked && opt == ex.correctAnswer -> EmeraldPrimary.copy(alpha = 0.20f)
                                isSelected -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clickable(enabled = !checked) { selectedOption = opt }
                                    .testTag("exercise_option_$idx"),
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(2.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(opt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    if (checked && opt == ex.correctAnswer) {
                                        Icon(Icons.Default.CheckCircle, null, tint = EmeraldPrimary)
                                    }
                                }
                            }
                        }
                    }

                    ExerciseType.SPELLING_INPUT,
                    ExerciseType.DICTATION,
                    ExerciseType.SHORT_WRITING,
                    ExerciseType.TRANSLATION_BUILD -> {
                        if (ex.type == ExerciseType.SHORT_WRITING && ex.targetText.isNotBlank()) {
                            Surface(
                                color = RoyalPurple.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                            ) {
                                val keywordHint = when (uiLanguage) {
                                    UiLanguage.AZ -> "Açar söz: \"${ex.targetText}\" — bu sözü işlədərək öz qısa cümləni yaz. Məna və qrammatika baxımından düzgün alternativlər qəbul edilir!"
                                    UiLanguage.EN -> "Keyword: \"${ex.targetText}\" — write a short sentence using this word. Any grammatically sound equivalent is accepted!"
                                    UiLanguage.RU -> "Ключевое слово: «${ex.targetText}» — составьте короткое предложение. Принимаются любые грамматически верные варианты!"
                                    UiLanguage.DE -> "Schlüsselwort: „${ex.targetText}“ — schreibe einen kurzen Satz damit. Korrekte Alternativen werden akzeptiert!"
                                    UiLanguage.TR -> "Anahtar kelime: \"${ex.targetText}\" — bu kelimeyle kısa bir cümle yaz. Doğru alternatifler kabul edilir!"
                                    UiLanguage.FR -> "Mot-clé : « ${ex.targetText} » — écris une courte phrase. Les variantes correctes sont acceptées !"
                                    UiLanguage.ES -> "Palabra clave: «${ex.targetText}» — escribe una frase corta. ¡Se aceptan alternativas correctas!"
                                    UiLanguage.IT -> "Parola chiave: «${ex.targetText}» — scrivi una breve frase. Sono accettate alternative corrette!"
                                }
                                Text(
                                    text = keywordHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalPurple,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = typedText,
                            onValueChange = { if (!checked) typedText = it },
                            label = {
                                Text(
                                    when (ex.type) {
                                        ExerciseType.DICTATION -> com.example.i18n.UiLocalizer.dictationPlaceholder(uiLanguage)
                                        ExerciseType.SHORT_WRITING -> com.example.i18n.UiLocalizer.shortWritingPlaceholder(uiLanguage)
                                        else -> strings.checkAnswer
                                    }
                                )
                            },
                            singleLine = ex.type != ExerciseType.SHORT_WRITING,
                            minLines = if (ex.type == ExerciseType.SHORT_WRITING) 2 else 1,
                            keyboardOptions = KeyboardOptions(
                                autoCorrectEnabled = false,
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exercise_spelling_input")
                        )
                    }

                    ExerciseType.SENTENCE_ORDER -> {
                        BulbulCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            if (orderedWords.isEmpty()) {
                                Text("...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    orderedWords.forEachIndexed { i, word ->
                                        AssistChip(
                                            onClick = { if (!checked) orderedWords.removeAt(i) },
                                            label = { Text(word, fontWeight = FontWeight.Bold) }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        val shuffledTokens = remember(ex.id) { ex.options.shuffled() }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            shuffledTokens.forEach { w ->
                                val usedCount = orderedWords.count { it == w }
                                val totalCount = shuffledTokens.count { it == w }
                                val available = usedCount < totalCount
                                AssistChip(
                                    onClick = { if (!checked && available) orderedWords.add(w) },
                                    enabled = available && !checked,
                                    label = { Text(w) }
                                )
                            }
                        }
                    }

                    ExerciseType.SPEAKING_REPEAT -> {
                        BulbulCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = ex.targetText,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(12.dp))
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
                                        typedText = spoken
                                    }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Mic, null, tint = Color.White) }
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = typedText,
                            onValueChange = { if (!checked) typedText = it },
                            label = { Text(speechState.partialText.ifBlank { strings.tapToSpeak }) },
                            keyboardOptions = KeyboardOptions(
                                autoCorrectEnabled = false,
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                if (checked) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = if (isAnswerCorrect) EmeraldPrimary.copy(alpha = 0.20f) else MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isAnswerCorrect) strings.mascotCorrect else strings.mascotWrong,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isAnswerCorrect) EmeraldPrimary else MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = ex.explanation(uiLanguage),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isAnswerCorrect) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer
                            )
                            if (!isAnswerCorrect) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "→ ${ex.correctAnswer}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Action Button
            val userAnswer = when (ex.type) {
                ExerciseType.SENTENCE_ORDER -> orderedWords.joinToString(" ")
                ExerciseType.SPELLING_INPUT,
                ExerciseType.SPEAKING_REPEAT,
                ExerciseType.DICTATION,
                ExerciseType.SHORT_WRITING,
                ExerciseType.TRANSLATION_BUILD -> typedText.trim()
                ExerciseType.WORD_MATCHING -> if (checked) ex.correctAnswer else ""
                else -> selectedOption.orEmpty()
            }

            if (!checked) {
                if (ex.type != ExerciseType.WORD_MATCHING) {
                    BulbulTactileButton(
                        text = strings.checkAnswer,
                        enabled = userAnswer.isNotBlank(),
                        onClick = {
                            val correct = evaluateExerciseAnswer(ex, userAnswer, audioManager)
                            val elapsed = (System.currentTimeMillis() - questionStartedMs).coerceAtLeast(500L)
                            recordResult(ex, correct, userAnswer, elapsed)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exercise_check_button")
                    )
                }
            } else {
                BulbulTactileButton(
                    text = if (cursor + 1 >= queue.size) strings.finishLesson else strings.nextQuestion,
                    onClick = { advanceNext() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exercise_next_button")
                )
            }
        }
    }
}

private fun evaluateExerciseAnswer(
    ex: ExerciseItem,
    userAnswer: String,
    audioManager: AudioSpeechManager
): Boolean {
    fun norm(s: String): String =
        s.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

    return when (ex.type) {
        ExerciseType.SPEAKING_REPEAT -> {
            audioManager.evaluatePronunciation(ex.correctAnswer, userAnswer).scorePercent >= 62
        }
        ExerciseType.DICTATION, ExerciseType.SPELLING_INPUT, ExerciseType.TRANSLATION_BUILD -> {
            val u = norm(userAnswer)
            val c = norm(ex.correctAnswer)
            u == c || audioManager.evaluatePronunciation(c, u).scorePercent >= 88
        }
        ExerciseType.SHORT_WRITING -> {
            // Flexible semantic evaluation: accepts valid alternative sentences using the target word/phrase
            val u = norm(userAnswer)
            val targetKey = norm(ex.targetText)
            val words = u.split(" ").filter { it.isNotBlank() }
            u == norm(ex.correctAnswer) ||
                (words.size >= 2 && targetKey.isNotBlank() && u.contains(targetKey)) ||
                audioManager.evaluatePronunciation(ex.correctAnswer, userAnswer).scorePercent >= 70
        }
        else -> userAnswer.equals(ex.correctAnswer.trim(), ignoreCase = true)
    }
}

@Composable
private fun LessonBriefingStudyScreen(
    title: String,
    briefing: LessonBriefing,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    strings: AppStrings,
    englishAccent: EnglishAccent,
    voiceGender: VoiceGender,
    onChangeAccent: ((EnglishAccent) -> Unit)?,
    onChangeGender: ((VoiceGender) -> Unit)?,
    onStartExercises: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = strings.cancelBtn)
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Objective Banner
                BulbulCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = EmeraldPrimary.copy(alpha = 0.16f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.School, null, tint = EmeraldPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = com.example.i18n.UiLocalizer.lessonObjectiveLabel(uiLanguage),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = briefing.objective(uiLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Target Vocabulary Cards
                if (briefing.vocabulary.isNotEmpty()) {
                    Text(
                        text = com.example.i18n.UiLocalizer.keyWordsPronunciationLabel(uiLanguage),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    briefing.vocabulary.forEach { v ->
                        val wordEmoji = remember(v.word, v.translationAz, learningLanguage) {
                            WordVisualCatalog.emojiForWord(
                                targetText = v.word,
                                translation = v.translationAz.ifBlank { v.translationEn },
                                topic = title,
                                fallbackEmoji = "📘",
                                language = learningLanguage.code,
                                useTopicFallback = false
                            )
                        }
                        val wordImageKey = remember(v.word, v.translationAz, learningLanguage) {
                            WordVisualCatalog.imageKeyForWord(
                                targetText = v.word,
                                translation = v.translationAz.ifBlank { v.translationEn },
                                topic = title,
                                language = learningLanguage.code
                            )
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                WordIllustrationCard(
                                    emoji = wordEmoji,
                                    accentColor = SkyAzure,
                                    imageKey = wordImageKey,
                                    cardSize = 54.dp,
                                    emojiSize = 28.sp,
                                    onClick = { audioManager.speak(v.word, learningLanguage, 1.0f) }
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = v.word,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        val formattedIpa = remember(v.word, v.ipa, learningLanguage) {
                                            com.example.core.ReadablePronunciation.format(v.word, v.ipa, learningLanguage)
                                        }
                                        if (formattedIpa.isNotBlank()) {
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = formattedIpa,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = v.translation(uiLanguage),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (v.grammarTag.isNotBlank()) {
                                        Text(
                                            text = com.example.i18n.UiLocalizer.localizePartOfSpeech(v.grammarTag, uiLanguage),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalPurple
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { audioManager.speak(v.word, learningLanguage, 1.0f) }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = strings.listenNormal, tint = SkyAzure)
                                }
                            }
                        }
                    }
                }

                // Azerbaijani Grammar Note
                if (briefing.grammarNoteAz.isNotBlank()) {
                    BulbulCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SkyAzure.copy(alpha = 0.08f)
                    ) {
                        Text(
                            text = "${com.example.i18n.UiLocalizer.labels(uiLanguage).grammarExplanation} (${uiLanguage.code.uppercase()})",
                            style = MaterialTheme.typography.labelLarge,
                            color = SkyAzure,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = briefing.grammarNoteAz,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Contextual Reading / Dialogue Card with Natural Audio Controls
                if (briefing.readingText.isNotBlank()) {
                    BulbulCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = com.example.i18n.UiLocalizer.labels(uiLanguage).contextualReading,
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = briefing.readingText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        if (briefing.readingTranslationAz.isNotBlank() && (uiLanguage == UiLanguage.AZ || uiLanguage == UiLanguage.TR)) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = briefing.readingTranslationAz,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        NaturalAudioControlBar(
                            textToSpeak = briefing.readingText,
                            learningLanguage = learningLanguage,
                            audioManager = audioManager,
                            strings = strings,
                            showVoiceToggles = false,
                            englishAccent = englishAccent,
                            voiceGender = voiceGender,
                            onChangeAccent = onChangeAccent,
                            onChangeGender = onChangeGender
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = com.example.i18n.UiLocalizer.startExercisesBtn(uiLanguage),
                onClick = onStartExercises,
                leadingIcon = { Icon(Icons.Default.PlayArrow, null, tint = Color.White) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("briefing_start_exercises_btn")
            )
        }
    }
}
