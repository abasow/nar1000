package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AudioSpeechManager
import com.example.core.PronunciationResult
import com.example.data.content.MovieSceneItem
import com.example.data.local.AudioPlaybackMode
import com.example.domain.EwaSceneExerciseBuilder
import com.example.domain.SceneChoiceTask
import com.example.domain.SceneContinueTask
import com.example.domain.SceneRepeatTask
import com.example.domain.SceneSentenceBuildTask
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.viewmodel.PracticeAiViewModel
import com.example.viewmodel.SceneContinuationUiState
import com.example.viewmodel.SpeechCoachUiState

@Composable
fun EwaPostSceneTasksView(
    scene: MovieSceneItem,
    learningLanguage: LearningLanguage,
    uiLanguage: UiLanguage,
    audioManager: AudioSpeechManager,
    aiViewModel: PracticeAiViewModel,
    onBackToPlayer: () -> Unit,
    onTasksCompleted: (earnedXp: Int) -> Unit
) {
    val bundle = remember(scene.id) { EwaSceneExerciseBuilder.buildForScene(scene) }
    var stepIndex by remember(scene.id) { mutableIntStateOf(0) } // 0..6 (7 steps)
    var correctCount by remember(scene.id) { mutableIntStateOf(0) }
    var canAdvance by remember(scene.id, stepIndex) { mutableStateOf(false) }

    val context = LocalContext.current
    val speechState by audioManager.speechState.collectAsStateWithLifecycle()
    val speechCoachState by aiViewModel.speechCoachState.collectAsStateWithLifecycle()
    val continuationState by aiViewModel.sceneContinuationState.collectAsStateWithLifecycle()

    var pendingMicAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingMicAction?.invoke()
        }
        pendingMicAction = null
    }

    fun requestMicAndRun(action: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            action()
        } else {
            pendingMicAction = action
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioManager.stopListening()
            audioManager.stopSpeaking()
        }
    }

    BackHandler {
        audioManager.stopListening()
        audioManager.stopSpeaking()
        onBackToPlayer()
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        audioManager.stopListening()
                        audioManager.stopSpeaking()
                        onBackToPlayer()
                    },
                    modifier = Modifier.testTag("ewa_tasks_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Səhnəyə qayıt")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Səhnə Tapşırıqları • ${stepIndex + 1}/7",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = scene.titleAz,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$correctCount/7 düzgün",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (stepIndex + 1) / 7f },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(8.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (stepIndex) {
                    0 -> ChoiceTaskSection(
                        task = bundle.step1ListenExpression,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        onAnswered = { ok ->
                            if (ok) correctCount++
                            canAdvance = true
                        }
                    )

                    1 -> ChoiceTaskSection(
                        task = bundle.step2FillBlank,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        onAnswered = { ok ->
                            if (ok) correctCount++
                            canAdvance = true
                        }
                    )

                    2 -> ChoiceTaskSection(
                        task = bundle.step3Translation,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        onAnswered = { ok ->
                            if (ok) correctCount++
                            canAdvance = true
                        }
                    )

                    3 -> SentenceBuildTaskSection(
                        task = bundle.step4BuildSentence,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        onAnswered = { ok ->
                            if (ok) correctCount++
                            canAdvance = true
                        }
                    )

                    4 -> ChoiceTaskSection(
                        task = bundle.step5Comprehension,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        onAnswered = { ok ->
                            if (ok) correctCount++
                            canAdvance = true
                        }
                    )

                    5 -> RepeatCharacterTaskSection(
                        task = bundle.step6RepeatLine,
                        learningLanguage = learningLanguage,
                        uiLanguage = uiLanguage,
                        audioManager = audioManager,
                        isListening = speechState.isListening,
                        partialTranscript = speechState.partialText,
                        micError = speechState.error,
                        speechCoachState = speechCoachState,
                        onRequestMic = ::requestMicAndRun,
                        onEvaluateWithAi = { spoken ->
                            aiViewModel.analyzeSpeechWithAi(
                                targetPhrase = bundle.step6RepeatLine.targetLine,
                                spokenText = spoken,
                                learningLang = learningLanguage,
                                uiLang = uiLanguage
                            )
                        },
                        onStepReady = { passed ->
                            if (!canAdvance) {
                                if (passed) correctCount++
                                canAdvance = true
                            }
                        }
                    )

                    else -> ContinueDialogueTaskSection(
                        scene = scene,
                        task = bundle.step7ContinueDialogue,
                        learningLanguage = learningLanguage,
                        audioManager = audioManager,
                        isListening = speechState.isListening,
                        partialTranscript = speechState.partialText,
                        micError = speechState.error,
                        continuationState = continuationState,
                        onRequestMic = ::requestMicAndRun,
                        onSubmitReply = { reply ->
                            aiViewModel.evaluateSceneContinuation(
                                sceneTitle = scene.titleAz,
                                cefrCode = scene.cefrLevel.code,
                                characterLine = bundle.step7ContinueDialogue.characterLine,
                                situationNoteAz = scene.situationNoteAz,
                                userReply = reply,
                                learningLang = learningLanguage
                            )
                        },
                        onStepReady = { passed ->
                            if (!canAdvance) {
                                if (passed) correctCount++
                                canAdvance = true
                            }
                        }
                    )
                }
            }

            // Bottom Navigation Bar
            Surface(tonalElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        audioManager.stopListening()
                        audioManager.stopSpeaking()
                        if (stepIndex < 6) {
                            stepIndex++
                        } else {
                            val earnedXp = 25 + (correctCount * 3)
                            onTasksCompleted(earnedXp)
                        }
                    },
                    enabled = canAdvance,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp)
                        .testTag("ewa_task_next_btn")
                ) {
                    Text(
                        text = if (stepIndex < 6) "Növbəti tapşırıq (${stepIndex + 2}/7)" else "Səhnəni tamamla (+XP)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        if (stepIndex < 6) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.CheckCircle,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

@Composable
private fun ChoiceTaskSection(
    task: SceneChoiceTask,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onAnswered: (Boolean) -> Unit
) {
    var selectedOption by remember(task) { mutableStateOf<String?>(null) }

    LaunchedEffect(task) {
        if (!task.audioLine.isNullOrBlank()) {
            audioManager.speakWithMode(task.audioLine, learningLanguage, AudioPlaybackMode.NORMAL)
        }
    }

    Text(
        text = task.stepTitleAz,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = task.promptAz,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )

    if (!task.audioLine.isNullOrBlank()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = { audioManager.speakWithMode(task.audioLine, learningLanguage, AudioPlaybackMode.NORMAL) }
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Dinlə")
            }
            OutlinedButton(
                onClick = { audioManager.speakWithMode(task.audioLine, learningLanguage, AudioPlaybackMode.SLOW) }
            ) {
                Icon(Icons.Default.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Yavaş")
            }
        }
    }

    if (!task.displaySentence.isNullOrBlank()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = task.displaySentence,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

    task.options.forEachIndexed { idx, opt ->
        val answered = selectedOption != null
        val isCorrect = opt == task.correctOption
        val isPicked = opt == selectedOption
        val bg = when {
            !answered -> MaterialTheme.colorScheme.surface
            isCorrect -> MaterialTheme.colorScheme.primaryContainer
            isPicked -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        }
        val border = when {
            !answered -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            isCorrect -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            isPicked -> BorderStroke(2.dp, MaterialTheme.colorScheme.error)
            else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        }
        Card(
            onClick = {
                if (!answered) {
                    selectedOption = opt
                    onAnswered(isCorrect)
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = bg),
            border = border,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ewa_choice_opt_$idx")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = opt,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isCorrect && answered) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                if (answered && isCorrect) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Düzgün", tint = MaterialTheme.colorScheme.primary)
                } else if (answered && isPicked) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = "Yanlış", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (selectedOption != null) {
        val wasRight = selectedOption == task.correctOption
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (wasRight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (wasRight) "Əla! Düzgün cavab." else "Düzgün cavab: ${task.correctOption}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(text = task.explanationAz, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceBuildTaskSection(
    task: SceneSentenceBuildTask,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onAnswered: (Boolean) -> Unit
) {
    val pickedIndices = remember(task.stepTitleAz) { mutableStateListOf<Int>() }
    var checked by remember(task.stepTitleAz) { mutableStateOf(false) }
    var isCorrect by remember(task.stepTitleAz) { mutableStateOf(false) }

    LaunchedEffect(task.stepTitleAz) {
        audioManager.speakWithMode(task.audioLine, learningLanguage, AudioPlaybackMode.NORMAL)
    }

    Text(
        text = task.stepTitleAz,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = task.promptAz,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = "Məna ipucu: ${task.translationHintAz}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(
            onClick = { audioManager.speakWithMode(task.audioLine, learningLanguage, AudioPlaybackMode.NORMAL) }
        ) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Dinlə")
        }
        OutlinedButton(
            onClick = { audioManager.speakWithMode(task.audioLine, learningLanguage, AudioPlaybackMode.SLOW) }
        ) {
            Icon(Icons.Default.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Yavaş")
        }
        OutlinedButton(
            onClick = { audioManager.speakWithMode(task.audioLine, learningLanguage, AudioPlaybackMode.CHUNKED) }
        ) {
            Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Hissə-hissə")
        }
    }

    // Assembled sentence area
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (pickedIndices.isEmpty()) {
                Text(
                    text = "Aşağıdakı sözlərə toxunaraq cümləni qurun...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pickedIndices.forEachIndexed { pos, srcIdx ->
                        AssistChip(
                            onClick = {
                                if (!checked) pickedIndices.removeAt(pos)
                            },
                            label = { Text(task.shuffledTokens[srcIdx], fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            }
        }
    }

    // Word bank
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        task.shuffledTokens.forEachIndexed { idx, token ->
            val used = idx in pickedIndices
            OutlinedButton(
                onClick = {
                    if (!checked && !used) pickedIndices.add(idx)
                },
                enabled = !used && !checked
            ) {
                Text(token)
            }
        }
    }

    if (!checked) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { pickedIndices.clear() },
                enabled = pickedIndices.isNotEmpty()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Təmizlə")
            }
            Button(
                onClick = {
                    val built = pickedIndices.map { task.shuffledTokens[it] }
                    val ok = built.joinToString(" ").equals(task.orderedTokens.joinToString(" "), ignoreCase = true)
                    isCorrect = ok
                    checked = true
                    onAnswered(ok)
                },
                enabled = pickedIndices.size == task.orderedTokens.size,
                modifier = Modifier.testTag("ewa_check_sentence_btn")
            ) {
                Text("Yoxla")
            }
        }
    } else {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isCorrect) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isCorrect) "Əla! Cümlə tam düzgündür." else "Düzgün ardıcıllıq:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(text = task.explanationAz, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepeatCharacterTaskSection(
    task: SceneRepeatTask,
    learningLanguage: LearningLanguage,
    uiLanguage: UiLanguage,
    audioManager: AudioSpeechManager,
    isListening: Boolean,
    partialTranscript: String,
    micError: String?,
    speechCoachState: SpeechCoachUiState,
    onRequestMic: (() -> Unit) -> Unit,
    onEvaluateWithAi: (String) -> Unit,
    onStepReady: (Boolean) -> Unit
) {
    var lastSpoken by remember(task.targetLine) { mutableStateOf("") }
    var localEval by remember(task.targetLine) { mutableStateOf<PronunciationResult?>(null) }

    LaunchedEffect(speechCoachState) {
        if (speechCoachState is SpeechCoachUiState.Success) {
            onStepReady(speechCoachState.data.naturalnessScore >= 60)
        }
    }

    Text(
        text = task.stepTitleAz,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = task.promptAz,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = task.speaker,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "«${task.targetLine}»",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = task.translationAz,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = { audioManager.speakWithMode(task.targetLine, learningLanguage, AudioPlaybackMode.NORMAL) }
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Dinlə")
                }
                OutlinedButton(
                    onClick = { audioManager.speakWithMode(task.targetLine, learningLanguage, AudioPlaybackMode.SLOW) }
                ) {
                    Icon(Icons.Default.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Yavaş")
                }
            }
        }
    }

    // Real Microphone Recording Button
    Button(
        onClick = {
            if (isListening) {
                audioManager.stopListening()
            } else {
                onRequestMic {
                    audioManager.stopSpeaking()
                    audioManager.startListening(learningLanguage) { finalText ->
                        lastSpoken = finalText
                        val res = audioManager.evaluatePronunciation(task.targetLine, finalText)
                        localEval = res
                        onEvaluateWithAi(finalText)
                        onStepReady(res.scorePercent >= 55)
                    }
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("ewa_repeat_mic_btn")
    ) {
        Icon(if (isListening) Icons.Default.MicOff else Icons.Default.Mic, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (isListening) "Dinlənilir... Dayandırmaq üçün toxunun" else "Mikrofona bas və təkrarla",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }

    if (isListening && partialTranscript.isNotBlank()) {
        Text(
            text = "Eşidilir: $partialTranscript",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }

    if (!micError.isNullOrBlank()) {
        Text(
            text = micError,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }

    localEval?.let { eval ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Sizin dediyiniz: «${eval.spokenPhrase}»",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Tələffüz uyğunluğu: ${eval.scorePercent}%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eval.matchedWords.forEach { (w, ok) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (ok) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = w,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    when (speechCoachState) {
        is SpeechCoachUiState.Loading -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("AI tələffüz və intonasiyanı təhlil edir...", style = MaterialTheme.typography.bodySmall)
            }
        }
        is SpeechCoachUiState.Success -> {
            val ai = speechCoachState.data
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "AI Tələffüz Qiymətləndirməsi: ${ai.naturalnessScore}/100",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = ai.feedbackInUiLang, style = MaterialTheme.typography.bodyMedium)
                    if (ai.nativeSuggestion.isNotBlank()) {
                        Text(
                            text = "Təbii variant: «${ai.nativeSuggestion}»",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        is SpeechCoachUiState.Error -> {
            Text(
                text = "AI təhlil xətası: ${speechCoachState.message}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        SpeechCoachUiState.Idle -> {
            if (lastSpoken.isBlank()) {
                OutlinedButton(
                    onClick = { onStepReady(false) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mikrofon olmadan bu mərhələni keç")
                }
            }
        }
    }
}

@Composable
private fun ContinueDialogueTaskSection(
    scene: MovieSceneItem,
    task: SceneContinueTask,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    isListening: Boolean,
    partialTranscript: String,
    micError: String?,
    continuationState: SceneContinuationUiState,
    onRequestMic: (() -> Unit) -> Unit,
    onSubmitReply: (String) -> Unit,
    onStepReady: (Boolean) -> Unit
) {
    var replyText by remember(scene.id) { mutableStateOf("") }
    var showHints by remember(scene.id) { mutableStateOf(false) }

    LaunchedEffect(scene.id) {
        audioManager.speakWithMode(task.characterLine, learningLanguage, AudioPlaybackMode.NORMAL)
    }

    LaunchedEffect(continuationState) {
        if (continuationState is SceneContinuationUiState.Success) {
            onStepReady(continuationState.data.score >= 60)
            audioManager.speakWithMode(
                continuationState.data.characterReply,
                learningLanguage,
                AudioPlaybackMode.NORMAL
            )
        }
    }

    Text(
        text = task.stepTitleAz,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = task.promptAz,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Personaj sizə deyir:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Text(
                text = "«${task.characterLine}»",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            FilledTonalButton(
                onClick = { audioManager.speakWithMode(task.characterLine, learningLanguage, AudioPlaybackMode.NORMAL) }
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Personajı təkrar dinlə")
            }
        }
    }

    // Mic + Text input for learner's own continuation
    OutlinedTextField(
        value = replyText,
        onValueChange = { replyText = it },
        label = { Text("Öz cavabınızı ${learningLanguage.displayName(UiLanguage.AZ)} dilində deyin və ya yazın") },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ewa_continue_input"),
        minLines = 2
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledTonalButton(
            onClick = {
                if (isListening) {
                    audioManager.stopListening()
                } else {
                    onRequestMic {
                        audioManager.stopSpeaking()
                        audioManager.startListening(learningLanguage) { finalText ->
                            replyText = finalText
                            onSubmitReply(finalText)
                        }
                    }
                }
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("ewa_continue_mic_btn")
        ) {
            Icon(if (isListening) Icons.Default.MicOff else Icons.Default.Mic, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(if (isListening) "Dayandır" else "Mikrofonla cavabla")
        }

        Button(
            onClick = { onSubmitReply(replyText) },
            enabled = replyText.isNotBlank() && continuationState !is SceneContinuationUiState.Loading,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("ewa_continue_send_btn")
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Cavabı göndər")
        }
    }

    if (isListening && partialTranscript.isNotBlank()) {
        Text(
            text = "Eşidilir: $partialTranscript",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }

    if (!micError.isNullOrBlank()) {
        Text(text = micError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }

    // Optional inspiration hints
    if (task.sampleContinuations.isNotEmpty()) {
        OutlinedButton(onClick = { showHints = !showHints }) {
            Text(if (showHints) "Nümunə cavabları gizlət" else "Cavab ideyasına bax")
        }
        if (showHints) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                task.sampleContinuations.forEach { sample ->
                    AssistChip(
                        onClick = { replyText = sample },
                        label = { Text(sample) }
                    )
                }
            }
        }
    }

    when (continuationState) {
        is SceneContinuationUiState.Loading -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("AI cavabınızı qiymətləndirir və dialoqu davam etdirir...", style = MaterialTheme.typography.bodySmall)
            }
        }
        is SceneContinuationUiState.Success -> {
            val res = continuationState.data
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Dialoq Qiyməti: ${res.score}/100 • ${if (res.isNatural) "Təbii cavab!" else "Yaxşı cəhd!"}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = res.grammarNoteAz, style = MaterialTheme.typography.bodyMedium)
                    if (res.betterPhrase.isNotBlank()) {
                        Text(
                            text = "Daha təbii ifadə: «${res.betterPhrase}»",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Personajın cavabı:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "«${res.characterReply}»",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = res.characterReplyAz,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilledTonalButton(
                                onClick = {
                                    audioManager.speakWithMode(res.characterReply, learningLanguage, AudioPlaybackMode.NORMAL)
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Cavabı dinlə")
                            }
                        }
                    }
                }
            }
        }
        is SceneContinuationUiState.Error -> {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = continuationState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    OutlinedButton(onClick = { onStepReady(true) }) {
                        Text("Davam et və səhnəni tamamla")
                    }
                }
            }
        }
        SceneContinuationUiState.Idle -> Unit
    }
}
