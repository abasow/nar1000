package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import androidx.core.net.toUri
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.SubtitlesOff
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.AudioSpeechManager
import com.example.data.content.MovieSceneItem
import com.example.data.content.SceneSubtitleCue
import com.example.data.content.SceneWordInfo
import com.example.data.local.AudioPlaybackMode
import com.example.data.local.VocabEntity
import com.example.data.local.VoiceGender
import com.example.domain.MatchedSceneResult
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.viewmodel.PracticeAiViewModel
import kotlinx.coroutines.launch

enum class SubtitleDisplayMode(val labelAz: String) {
    DUAL("Orijinal + AZ"),
    ORIGINAL_ONLY("Yalnız Orijinal"),
    HIDDEN("Gizli")
}

private data class InspectedSceneWord(
    val rawWord: String,
    val translationAz: String,
    val partOfSpeech: String,
    val noteAz: String,
    val exampleSentence: String
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EwaScenePlayerOverlay(
    initialScene: MovieSceneItem,
    alternatives: List<MatchedSceneResult>,
    matchedWords: List<String>,
    chapterId: String,
    isOnline: Boolean,
    learningLanguage: LearningLanguage,
    uiLanguage: UiLanguage,
    audioManager: AudioSpeechManager,
    aiViewModel: PracticeAiViewModel,
    onLookupWord: suspend (LearningLanguage, String) -> VocabEntity?,
    onSaveWordToMemory: (word: String, translationAz: String, cefr: String, topic: String, example: String) -> Unit,
    onSceneWatched: (sceneId: String, chapterId: String, tasksCompleted: Boolean, earnedXp: Int) -> Unit,
    onShowToast: (String) -> Unit,
    onClose: () -> Unit
) {
    val scenePool = remember(initialScene, alternatives) {
        val list = mutableListOf(initialScene)
        alternatives.forEach { alt ->
            if (list.none { it.id == alt.scene.id }) list.add(alt.scene)
        }
        list
    }
    var activeSceneIndex by remember(initialScene.id) { mutableIntStateOf(0) }
    val scene = scenePool[activeSceneIndex.coerceIn(0, scenePool.lastIndex)]

    var showPostTasks by remember(scene.id) { mutableStateOf(false) }
    var subtitleMode by remember { mutableStateOf(SubtitleDisplayMode.DUAL) }
    var slowMode by remember { mutableStateOf(false) }
    var currentSec by remember(scene.id) { mutableDoubleStateOf(scene.startSec.toDouble()) }
    var isVideoPlaying by remember(scene.id) { mutableStateOf(false) }
    var playerErrorCode by remember(scene.id) { mutableStateOf<Int?>(null) }
    var webViewRef by remember(scene.id) { mutableStateOf<WebView?>(null) }
    var inspectedWord by remember { mutableStateOf<InspectedSceneWord?>(null) }
    var wordSaved by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(scene.id) {
        onSceneWatched(scene.id, chapterId, false, 0)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioManager.stopSpeaking()
            audioManager.stopListening()
            webViewRef?.apply {
                stopLoading()
                onPause()
                destroy()
            }
            webViewRef = null
        }
    }

    BackHandler {
        if (showPostTasks) {
            showPostTasks = false
        } else {
            audioManager.stopSpeaking()
            onClose()
        }
    }

    if (showPostTasks) {
        EwaPostSceneTasksView(
            scene = scene,
            learningLanguage = learningLanguage,
            uiLanguage = uiLanguage,
            audioManager = audioManager,
            aiViewModel = aiViewModel,
            onBackToPlayer = { showPostTasks = false },
            onTasksCompleted = { earnedXp ->
                onSceneWatched(scene.id, chapterId, true, earnedXp)
                onShowToast("Səhnə tapşırıqları tamamlandı! +$earnedXp XP")
                onClose()
            }
        )
        return
    }

    val activeCueIndex = remember(scene.id, currentSec) {
        val sec = currentSec.toInt()
        val idx = scene.cues.indexOfFirst { sec in it.startSec until it.endSec }
        if (idx >= 0) idx else {
            scene.cues.indexOfLast { sec >= it.startSec }.coerceAtLeast(0)
        }
    }
    val activeCue = scene.cues.getOrElse(activeCueIndex) { scene.cues.firstOrNull() }
        ?: return

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Top bar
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
                    modifier = Modifier.testTag("ewa_player_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = scene.titleAz,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${scene.sourceTitle} • ${com.example.i18n.ContentLocalizer.localizeSceneSourceType(scene.sourceType, uiLanguage)} • ${scene.cefrLevel.code}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (scenePool.size > 1) {
                    FilledTonalButton(
                        onClick = {
                            audioManager.stopSpeaking()
                            activeSceneIndex = (activeSceneIndex + 1) % scenePool.size
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("ewa_switch_scene_btn")
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Digər səhnə", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${activeSceneIndex + 1}/${scenePool.size}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Video Player or Honest Offline/Audio-Guided Dialogue Card
                item(key = "player_${scene.id}") {
                    if (isOnline && scene.youtubeId.isNotBlank() && playerErrorCode == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(20.dp))
                        ) {
                            EwaYouTubeSceneWebView(
                                scene = scene,
                                onWebViewReady = { webViewRef = it },
                                onTimeUpdate = { sec -> currentSec = sec },
                                onPlayStateChanged = { playing -> isVideoPlaying = playing },
                                onPlayerError = { code -> playerErrorCode = code }
                            )
                        }
                    } else {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        when {
                                            scene.youtubeId.isBlank() -> Icons.Default.GraphicEq
                                            !isOnline -> Icons.Default.WifiOff
                                            else -> Icons.Default.Movie
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            scene.youtubeId.isBlank() -> "İnteraktiv audio dialoq (Edge TTS)"
                                            !isOnline -> "Oflayn rejim — Video axını üçün internet lazımdır"
                                            else -> "Daxili pleyer yüklənmədi (Kod: $playerErrorCode)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (scene.youtubeId.isBlank()) {
                                        when (uiLanguage) {
                                            UiLanguage.AZ -> "Bu səhnə APK daxilindəki təbii MP3 səslərlə (assets/audio/) işləyir. Dinləyib tapşırıqları tamamlayın."
                                            UiLanguage.EN -> "This scene uses bundled natural MP3 audio from assets/audio/. Listen and complete the exercises."
                                            UiLanguage.RU -> "Эта сцена использует встроенные MP3-файлы из assets/audio/. Слушайте и выполняйте задания."
                                            UiLanguage.DE -> "Diese Szene nutzt eingebettete MP3-Dateien aus assets/audio/. Höre zu und löse die Übungen."
                                            UiLanguage.TR -> "Bu sahne uygulama içindeki MP3 seslerle (assets/audio/) çalışır. Dinleyip alıştırmaları tamamlayın."
                                            UiLanguage.FR -> "Cette scène utilise les fichiers MP3 intégrés (assets/audio/). Écoutez et complétez les exercices."
                                            UiLanguage.ES -> "Esta escena usa archivos MP3 integrados (assets/audio/). Escucha y completa los ejercicios."
                                            UiLanguage.IT -> "Questa scena usa i file MP3 integrati (assets/audio/). Ascolta e completa gli esercizi."
                                        }
                                    } else {
                                        when (uiLanguage) {
                                            UiLanguage.AZ -> "Səhnəni birbaşa YouTube-da aça, yenidən yoxlaya və ya təbii Edge TTS səsi ilə dinləyərək tapşırıqları işləyə bilərsiniz."
                                            UiLanguage.EN -> "Open the scene on YouTube, retry, or listen with natural Edge TTS audio to complete the exercises."
                                            UiLanguage.RU -> "Откройте сцену на YouTube, повторите попытку или слушайте с помощью Edge TTS и выполняйте задания."
                                            UiLanguage.DE -> "Öffne die Szene auf YouTube, versuche es erneut oder höre sie mit Edge TTS an."
                                            UiLanguage.TR -> "Sahneyi YouTube'da açabilir, tekrar deneyebilir veya doğal Edge TTS sesiyle dinleyerek alıştırmaları çözebilirsiniz."
                                            UiLanguage.FR -> "Ouvrez la scène sur YouTube, réessayez ou écoutez avec Edge TTS pour faire les exercices."
                                            UiLanguage.ES -> "Abre la escena en YouTube, reintenta o escucha con voz natural Edge TTS para completar los ejercicios."
                                            UiLanguage.IT -> "Apri la scena su YouTube, riprova o ascolta con Edge TTS per completare gli esercizi."
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isOnline && scene.youtubeId.isNotBlank() && playerErrorCode != null) {
                                        FilledTonalButton(
                                            onClick = { playerErrorCode = null }
                                        ) {
                                            Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                when (uiLanguage) {
                                                    UiLanguage.AZ -> "Yenidən yoxla"
                                                    UiLanguage.EN -> "Retry"
                                                    UiLanguage.RU -> "Повторить"
                                                    UiLanguage.DE -> "Erneut"
                                                    UiLanguage.TR -> "Tekrar dene"
                                                    UiLanguage.FR -> "Réessayer"
                                                    UiLanguage.ES -> "Reintentar"
                                                    UiLanguage.IT -> "Riprova"
                                                }
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val url = "https://www.youtube.com/watch?v=${scene.youtubeId}&t=${scene.startSec}s"
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("YouTube")
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            val turns = scene.cues.mapIndexed { idx, cue ->
                                                cue.text to if (idx % 2 == 0) VoiceGender.FEMALE else VoiceGender.MALE
                                            }
                                            audioManager.speakDialogue(
                                                turns = turns,
                                                language = learningLanguage,
                                                rate = if (slowMode) 0.78f else 1.0f
                                            )
                                        },
                                        modifier = Modifier.testTag("ewa_offline_dialogue_play")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            when (uiLanguage) {
                                                UiLanguage.AZ -> "Dialoqu səslə dinlə"
                                                UiLanguage.EN -> "Listen to dialogue"
                                                UiLanguage.RU -> "Слушать диалог"
                                                UiLanguage.DE -> "Dialog anhören"
                                                UiLanguage.TR -> "Diyaloğu sesle dinle"
                                                UiLanguage.FR -> "Écouter le dialogue"
                                                UiLanguage.ES -> "Escuchar el diálogo"
                                                UiLanguage.IT -> "Ascolta il dialogo"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Matched Target Words Banner (when opened from a chapter/lesson)
                if (matchedWords.isNotEmpty()) {
                    item(key = "matched_words") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Dərsinizdən bu səhnədə eşidilən ifadələr:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    matchedWords.forEach { mw ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Text(
                                                text = mw,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Playback Controls: Play/Pause, Replay Line, Slow 0.75x / Normal, Chunked Audio
                item(key = "controls") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isOnline && scene.youtubeId.isNotBlank() && playerErrorCode == null) {
                            FilledTonalButton(
                                onClick = {
                                    webViewRef?.evaluateJavascript("window.ewaTogglePlay();", null)
                                },
                                modifier = Modifier.testTag("ewa_play_pause_btn")
                            ) {
                                Icon(
                                    if (isVideoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isVideoPlaying) "Dayandır" else "Oynat",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (isVideoPlaying) "Dayandır" else "Oynat")
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                if (isOnline && scene.youtubeId.isNotBlank() && playerErrorCode == null) {
                                    webViewRef?.evaluateJavascript("window.ewaSeek(${activeCue.startSec});", null)
                                }
                                audioManager.speakWithMode(
                                    text = activeCue.text,
                                    language = learningLanguage,
                                    mode = if (slowMode) AudioPlaybackMode.SLOW else AudioPlaybackMode.NORMAL
                                )
                            },
                            modifier = Modifier.testTag("ewa_replay_line_btn")
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = "Cümləni təkrarla", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cümləni təkrarla")
                        }

                        FilterChip(
                            selected = slowMode,
                            onClick = {
                                slowMode = !slowMode
                                val rate = if (slowMode) 0.75 else 1.0
                                webViewRef?.evaluateJavascript("window.ewaSetRate($rate);", null)
                            },
                            label = { Text(if (slowMode) "0.75x Yavaş" else "1.0x Normal") },
                            leadingIcon = {
                                Icon(Icons.Default.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.testTag("ewa_speed_toggle_btn")
                        )

                        OutlinedButton(
                            onClick = {
                                webViewRef?.evaluateJavascript("window.ewaPause();", null)
                                audioManager.speakWithMode(
                                    text = activeCue.text,
                                    language = learningLanguage,
                                    mode = AudioPlaybackMode.CHUNKED
                                )
                            },
                            modifier = Modifier.testTag("ewa_chunked_audio_btn")
                        ) {
                            Icon(Icons.Default.GraphicEq, contentDescription = com.example.i18n.UiLocalizer.labels(uiLanguage).chunkedAudio, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(com.example.i18n.UiLocalizer.labels(uiLanguage).chunkedAudio)
                        }
                    }
                }

                // 4. Subtitle Mode Selector (Default: Orijinal + AZ side-by-side)
                item(key = "subtitle_modes") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
                        SubtitleDisplayMode.entries.forEach { mode ->
                            val modeLabel = when (mode) {
                                SubtitleDisplayMode.DUAL -> l.subDual
                                SubtitleDisplayMode.ORIGINAL_ONLY -> l.subOriginalOnly
                                SubtitleDisplayMode.HIDDEN -> l.subHidden
                            }
                            FilterChip(
                                selected = subtitleMode == mode,
                                onClick = { subtitleMode = mode },
                                label = { Text(modeLabel, style = MaterialTheme.typography.labelMedium) },
                                leadingIcon = {
                                    Icon(
                                        if (mode == SubtitleDisplayMode.HIDDEN) Icons.Default.SubtitlesOff else Icons.Default.ClosedCaption,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("ewa_sub_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                }

                // 5. Synced Interactive Subtitle Cues (Tap any word for translation & explanation!)
                if (subtitleMode == SubtitleDisplayMode.HIDDEN) {
                    item(key = "subtitles_hidden") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = com.example.i18n.UiLocalizer.labels(uiLanguage).subtitlesHiddenHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    item(key = "tap_hint") {
                        Text(
                            text = "İstənilən sözə toxunun — Azərbaycan dilində tərcümə, izah və tələffüz açılacaq.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    itemsIndexed(scene.cues, key = { idx, c -> "${scene.id}_cue_$idx" }) { idx, cue ->
                        val isActive = idx == activeCueIndex
                        SceneSubtitleCueCard(
                            cue = cue,
                            isActive = isActive,
                            showAzTranslation = subtitleMode == SubtitleDisplayMode.DUAL,
                            onSelectCue = {
                                currentSec = cue.startSec.toDouble()
                                if (isOnline && playerErrorCode == null) {
                                    webViewRef?.evaluateJavascript("window.ewaSeek(${cue.startSec});", null)
                                }
                                audioManager.speakWithMode(
                                    text = cue.text,
                                    language = learningLanguage,
                                    mode = if (slowMode) AudioPlaybackMode.SLOW else AudioPlaybackMode.NORMAL
                                )
                            },
                            onSpeakChunked = {
                                webViewRef?.evaluateJavascript("window.ewaPause();", null)
                                audioManager.speakWithMode(
                                    text = cue.text,
                                    language = learningLanguage,
                                    mode = AudioPlaybackMode.CHUNKED
                                )
                            },
                            onWordTap = { rawToken ->
                                wordSaved = false
                                val cleanKey = rawToken.trim('.', ',', '?', '!', '"', '\'', '«', '»', ';', ':').lowercase()
                                val glossaryHit = cue.wordGlossary[cleanKey]
                                if (glossaryHit != null) {
                                    inspectedWord = InspectedSceneWord(
                                        rawWord = glossaryHit.word,
                                        translationAz = glossaryHit.translationAz,
                                        partOfSpeech = glossaryHit.partOfSpeech,
                                        noteAz = glossaryHit.noteAz,
                                        exampleSentence = cue.text
                                    )
                                } else {
                                    scope.launch {
                                        val dbWord = onLookupWord(learningLanguage, cleanKey)
                                        inspectedWord = if (dbWord != null) {
                                            InspectedSceneWord(
                                                rawWord = dbWord.word,
                                                translationAz = dbWord.translationAz,
                                                partOfSpeech = dbWord.partOfSpeech,
                                                noteAz = dbWord.usageNote.ifBlank { "Səhnə kontekstində: «${cue.translationAz}»" },
                                                exampleSentence = cue.text
                                            )
                                        } else {
                                            InspectedSceneWord(
                                                rawWord = rawToken.trim('.', ',', '?', '!', '"', '\'', '«', '»', ';', ':'),
                                                translationAz = "Cümlə tərcüməsi: ${cue.translationAz}",
                                                partOfSpeech = scene.cefrLevel.code,
                                                noteAz = scene.situationNoteAz,
                                                exampleSentence = cue.text
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                // 6. Situational Usage Note Card & License Attribution
                item(key = "situation_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Bu dialoq hansı situasiyada işlədilir?",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Text(
                                text = scene.situationNoteAz,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.16f)
                            )
                            Text(
                                text = "${scene.licenseAttribution} • ${com.example.i18n.ContentLocalizer.localizeSceneSpeed(scene.speechSpeed, uiLanguage)} • ${scene.startSec}s–${scene.endSec}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }

            // Bottom Primary CTA -> Launch 7-Step Post-Scene Tasks
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        webViewRef?.evaluateJavascript("window.ewaPause();", null)
                        audioManager.stopSpeaking()
                        aiViewModel.resetSceneExercises()
                        showPostTasks = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(52.dp)
                        .testTag("ewa_start_post_tasks_btn")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Səhnədən Sonrakı 7 Tapşırığa Başla",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Word Inspector Modal Bottom Sheet
    val currentWord = inspectedWord
    if (currentWord != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { inspectedWord = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentWord.rawWord,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (currentWord.partOfSpeech.isNotBlank()) {
                            Text(
                                text = currentWord.partOfSpeech,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                audioManager.speakWithMode(currentWord.rawWord, learningLanguage, AudioPlaybackMode.NORMAL)
                            },
                            modifier = Modifier.testTag("ewa_word_speak_normal")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Normal dinlə")
                        }
                        IconButton(
                            onClick = {
                                audioManager.speakWithMode(currentWord.rawWord, learningLanguage, AudioPlaybackMode.SLOW)
                            },
                            modifier = Modifier.testTag("ewa_word_speak_slow")
                        ) {
                            Icon(Icons.Default.SlowMotionVideo, contentDescription = "Yavaş dinlə")
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Azərbaycan dilində tərcüməsi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = currentWord.translationAz,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (currentWord.noteAz.isNotBlank()) {
                    Text(
                        text = currentWord.noteAz,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Səhnə cümləsi: «${currentWord.exampleSentence}»",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        onSaveWordToMemory(
                            currentWord.rawWord,
                            currentWord.translationAz,
                            scene.cefrLevel.code,
                            scene.topic,
                            currentWord.exampleSentence
                        )
                        wordSaved = true
                        onShowToast("«${currentWord.rawWord}» yaddaş kartlarına (SRS) əlavə edildi!")
                    },
                    enabled = !wordSaved,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ewa_save_word_srs_btn")
                ) {
                    Icon(
                        if (wordSaved) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (wordSaved) "Yaddaşa (SRS) əlavə edildi" else "Sözü yaddaşa (SRS) əlavə et")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SceneSubtitleCueCard(
    cue: SceneSubtitleCue,
    isActive: Boolean,
    showAzTranslation: Boolean,
    onSelectCue: () -> Unit,
    onSpeakChunked: () -> Unit,
    onWordTap: (String) -> Unit
) {
    val container = if (isActive) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val border = if (isActive) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        border = border,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${cue.speaker} • ${cue.startSec}s",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSelectCue) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Bu cümləni dinlə",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onSpeakChunked) {
                        Icon(
                            Icons.Default.GraphicEq,
                            contentDescription = "Cümləni hissə-hissə dinlə",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            // Tappable individual words with guaranteed 48dp accessible touch target
            val words = remember(cue.text) { cue.text.split(Regex("\\s+")).filter { it.isNotBlank() } }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                words.forEach { token ->
                    val cleanKey = token.trim('.', ',', '?', '!', '"', '\'', '«', '»', ';', ':').lowercase()
                    val isGlossary = cleanKey in cue.wordGlossary
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onWordTap(token) }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isGlossary) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = token,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isGlossary || isActive) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isGlossary) MaterialTheme.colorScheme.onTertiaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (showAzTranslation) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                Text(
                    text = cue.translationAz,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private class EwaYouTubeBridge(
    private val mainHandler: Handler,
    private val onTime: (Double) -> Unit,
    private val onPlayState: (Boolean) -> Unit,
    private val onError: (Int) -> Unit
) {
    @JavascriptInterface
    fun onTimeUpdate(sec: Double) {
        mainHandler.post { onTime(sec) }
    }

    @JavascriptInterface
    fun onPlayerState(state: Int) {
        mainHandler.post { onPlayState(state == 1) }
    }

    @JavascriptInterface
    fun onPlayerError(code: Int) {
        mainHandler.post { onError(code) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EwaYouTubeSceneWebView(
    scene: MovieSceneItem,
    onWebViewReady: (WebView) -> Unit,
    onTimeUpdate: (Double) -> Unit,
    onPlayStateChanged: (Boolean) -> Unit,
    onPlayerError: (Int) -> Unit
) {
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var loadedSceneId by remember { mutableStateOf("") }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            // Trailing-slash package Referer URL fixes YouTube Error 153 inside Android WebView
            val appRefererUrl = "https://${ctx.packageName}/"
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                addJavascriptInterface(
                    EwaYouTubeBridge(mainHandler, onTimeUpdate, onPlayStateChanged, onPlayerError),
                    "EwaBridge"
                )
                val html = buildYouTubeIFrameHtml(
                    videoId = scene.youtubeId,
                    startSec = scene.startSec,
                    endSec = scene.endSec
                )
                loadedSceneId = scene.id
                loadDataWithBaseURL(appRefererUrl, html, "text/html", "utf-8", null)
                onWebViewReady(this)
            }
        },
        update = { webView ->
            onWebViewReady(webView)
            if (loadedSceneId != scene.id) {
                loadedSceneId = scene.id
                val appRefererUrl = "https://${webView.context.packageName}/"
                val html = buildYouTubeIFrameHtml(
                    videoId = scene.youtubeId,
                    startSec = scene.startSec,
                    endSec = scene.endSec
                )
                webView.loadDataWithBaseURL(appRefererUrl, html, "text/html", "utf-8", null)
            }
        }
    )
}

private fun buildYouTubeIFrameHtml(
    videoId: String,
    startSec: Int,
    endSec: Int
): String = """
<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
<meta name="referrer" content="strict-origin-when-cross-origin">
<style>
  html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #0B1220; overflow: hidden; }
  iframe { width: 100%; height: 100%; border: 0; }
</style>
</head>
<body>
<iframe
  id="ytplayer"
  src="https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1&enablejsapi=1&start=$startSec&end=$endSec"
  referrerpolicy="strict-origin-when-cross-origin"
  allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
  allowfullscreen>
</iframe>
<script src="https://www.youtube.com/iframe_api"></script>
<script>
  var player = null;
  var startSec = $startSec;
  var endSec = $endSec;
  var timer = null;

  function onYouTubeIframeAPIReady() {
    try {
      player = new YT.Player('ytplayer', {
        events: {
          'onReady': function() {
            if (timer) clearInterval(timer);
            timer = setInterval(function() {
              if (!player || typeof player.getCurrentTime !== 'function') return;
              var t = player.getCurrentTime();
              if (typeof EwaBridge !== 'undefined') EwaBridge.onTimeUpdate(t);
              if (endSec > startSec && t >= endSec) {
                player.pauseVideo();
                player.seekTo(startSec, true);
              }
            }, 300);
          },
          'onStateChange': function(e) {
            if (typeof EwaBridge !== 'undefined') EwaBridge.onPlayerState(e.data);
          },
          'onError': function(e) {
            if (typeof EwaBridge !== 'undefined') EwaBridge.onPlayerError(e.data);
          }
        }
      });
    } catch (err) {}
  }

  window.ewaSeek = function(sec) {
    if (player && typeof player.seekTo === 'function') {
      player.seekTo(sec, true);
      player.playVideo();
    }
  };
  window.ewaSetRate = function(rate) {
    if (player && typeof player.setPlaybackRate === 'function') {
      player.setPlaybackRate(rate);
    }
  };
  window.ewaTogglePlay = function() {
    if (!player || typeof player.getPlayerState !== 'function') return;
    if (player.getPlayerState() === 1) player.pauseVideo();
    else player.playVideo();
  };
  window.ewaPause = function() {
    if (player && typeof player.pauseVideo === 'function') player.pauseVideo();
  };
</script>
</body>
</html>
""".trimIndent()
