package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import com.example.core.AudioSpeechManager
import com.example.core.PronunciationResult
import com.example.data.content.CurriculumLesson
import com.example.data.content.ExerciseItem
import com.example.data.content.ExerciseType
import com.example.data.content.SubLessonKind
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.i18n.UiLocalizer
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulSlimProgressBar
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.MascotEmotion
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import com.example.ui.theme.TopicInkDark

private fun TopicGameMode.iconVector(): ImageVector = when (this) {
    TopicGameMode.FLASHCARDS -> Icons.AutoMirrored.Filled.MenuBook
    TopicGameMode.CHOOSE_WORD -> Icons.Default.TouchApp
    TopicGameMode.LISTEN_SELECT -> Icons.Default.GraphicEq
    TopicGameMode.FIND_VISUAL -> Icons.Default.ImageSearch
    TopicGameMode.MATCH_PAIRS -> Icons.AutoMirrored.Filled.CompareArrows
    TopicGameMode.COMPLETE_WORD -> Icons.Default.Edit
    TopicGameMode.LISTEN_WRITE -> Icons.Default.Headphones
    TopicGameMode.MIXED_GAME -> Icons.Default.Shuffle
    TopicGameMode.GRAMMAR -> Icons.Default.School
    TopicGameMode.VIDEO_SCENE -> Icons.Default.VideoLibrary
}

/**
 * BÜLBÜL's compact Chapter & Topic Learning Hub:
 * - Shows the 8 core interactive learning modes (with slim progress bars)
 * - Highlights **Qrammatika** and **Film & Video** (real EWA movie scenes) when launched from a chapter
 * - Adds quick action chips for **AI Dialoq** and **Bölmə Testi**
 */
@Composable
fun TopicGamePickerOverlay(
    session: TopicGameSession,
    modeProgress: Map<String, Float>,
    completedLessonIds: Set<String> = emptySet(),
    onSelectMode: (TopicGameMode) -> Unit,
    onStartAiChat: () -> Unit = {},
    onStartChapterTest: () -> Unit = {},
    onStartSubLesson: (CurriculumLesson) -> Unit = {},
    onClose: () -> Unit,
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    BackHandler { onClose() }
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    val availableModes = remember(session.sessionKey, session.grammarRule?.id, session.matchedMovieScenes.size) {
        buildList {
            addAll(TopicGameMode.coreEight)
            if (session.grammarRule != null) add(TopicGameMode.GRAMMAR)
            if (session.matchedMovieScenes.isNotEmpty()) add(TopicGameMode.VIDEO_SCENE)
        }
    }
    val firstIncomplete = remember(session.sessionKey, modeProgress, availableModes) {
        availableModes.firstOrNull { (modeProgress[it.id] ?: 0f) < 1f } ?: TopicGameMode.FLASHCARDS
    }
    var selectedMode by remember(session.sessionKey) { mutableStateOf(firstIncomplete) }
    val overallProgress = remember(modeProgress, availableModes) {
        if (availableModes.isEmpty()) 0f
        else availableModes.sumOf { (modeProgress[it.id] ?: 0f).toDouble() }.toFloat() / availableModes.size
    }
    val isChapterHub = session.chapter != null
    val distinctChapterLessons = remember(session.chapter?.id) {
        session.chapter?.lessons.orEmpty().filter { sub ->
            sub.subLessonKind in setOf(
                SubLessonKind.GRAMMAR,
                SubLessonKind.GRAMMAR_PRACTICE,
                SubLessonKind.SPEAKING_KP,
                SubLessonKind.PRONUNCIATION,
                SubLessonKind.READING,
                SubLessonKind.WRITING
            )
        }
    }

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
            // Minimal header (< + slim amber progress bar + Bülbül mascot badge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("game_picker_back_btn")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = l.back,
                        modifier = Modifier.size(28.dp)
                    )
                }
                BulbulSlimProgressBar(
                    progress = overallProgress.coerceAtLeast(0.06f),
                    color = AmberGold,
                    height = 6.dp,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                BulbulMascot(emotion = MascotEmotion.IDLE, size = 38.dp, showAura = false)
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isChapterHub) "${l.lessonModes} (${availableModes.size})" else l.pickGame,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${session.topicMeta.emoji} ${session.displayTitle(uiLanguage)} • ${session.displaySubtitle(uiLanguage)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Optional chapter quick-pills for AI Dialoq & Bölmə Testi
            if (session.chapterAiLesson != null || session.chapterTestLesson != null) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    if (session.chapterAiLesson != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF8B5CF6).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onStartAiChat() }
                                .testTag("hub_quick_ai_chat_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Forum, null, tint = Color(0xFFA78BFA), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(l.aiDialogue, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFFA78BFA))
                            }
                        }
                    }
                    if (session.chapterTestLesson != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = AmberGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onStartChapterTest() }
                                .testTag("hub_quick_chapter_test_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Quiz, null, tint = AmberGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(l.chapterTest, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AmberGold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Compact 2-column grid of all 8 core modes (+ Grammar & Film/Video inside chapters)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(availableModes, key = { it.id }) { mode ->
                    val isSelected = mode == selectedMode
                    val prog = (modeProgress[mode.id] ?: 0f).coerceIn(0f, 1f)
                    val isSpecial = !mode.isCoreEight
                    val modeSubLabel = when (mode) {
                        TopicGameMode.GRAMMAR -> session.grammarRule?.title(uiLanguage)
                        TopicGameMode.VIDEO_SCENE -> session.matchedMovieScenes.firstOrNull()?.scene?.sourceTitle
                        else -> null
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isSpecial) 130.dp else 118.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                if (selectedMode == mode) {
                                    onSelectMode(mode)
                                } else {
                                    selectedMode = mode
                                }
                            }
                            .testTag("game_mode_tile_${mode.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSpecial) mode.accentColor.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else if (isSpecial) 1.5.dp else 1.dp,
                            color = when {
                                isSelected -> AmberGold
                                isSpecial -> mode.accentColor.copy(alpha = 0.65f)
                                else -> MaterialTheme.colorScheme.outline
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (isSelected) {
                                        Modifier.background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    mode.accentColor.copy(alpha = 0.24f),
                                                    Color.Transparent
                                                ),
                                                radius = 220f
                                            )
                                        )
                                    } else Modifier
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(mode.accentColor.copy(alpha = 0.20f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = mode.iconVector(),
                                        contentDescription = mode.title(uiLanguage),
                                        tint = mode.accentColor,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = mode.title(uiLanguage),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!modeSubLabel.isNullOrBlank()) {
                                        Text(
                                            text = modeSubLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = mode.accentColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                BulbulSlimProgressBar(
                                    progress = prog,
                                    color = if (prog >= 1f) EmeraldPrimary else if (isSpecial) mode.accentColor else AmberGold,
                                    height = 5.dp
                                )
                            }
                            if (prog >= 1f) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = l.completed,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                )
                            } else if (isSpecial) {
                                Surface(
                                    color = mode.accentColor,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Text(
                                        text = if (mode == TopicGameMode.VIDEO_SCENE) "EWA" else "G",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Only genuinely distinct chapter practice modules (no duplicates of 8 core modes or top AI/Test pills!)
                if (distinctChapterLessons.isNotEmpty()) {
                    item(span = { GridItemSpan(2) }, key = "hub_sublessons_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${l.extraSkillDrills} (${distinctChapterLessons.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${l.speakingBadge} • ${l.readingBadge} • ${l.writingBadge}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    items(
                        items = distinctChapterLessons,
                        span = { GridItemSpan(2) },
                        key = { "hub_sub_${it.id}" }
                    ) { sub ->
                        val isDone = sub.id in completedLessonIds
                        val (subIcon, subAccent, subBadge) = when (sub.subLessonKind) {
                            SubLessonKind.GRAMMAR, SubLessonKind.GRAMMAR_PRACTICE ->
                                Triple(Icons.Default.School, SkyAzure, l.drillBadge)
                            SubLessonKind.READING ->
                                Triple(Icons.AutoMirrored.Filled.MenuBook, Color(0xFF2DD4BF), l.readingBadge)
                            SubLessonKind.PRONUNCIATION, SubLessonKind.SPEAKING_KP ->
                                Triple(Icons.Default.RecordVoiceOver, Color(0xFF38BDF8), l.speakingBadge)
                            SubLessonKind.WRITING ->
                                Triple(Icons.Default.EditNote, Color(0xFFA69EEA), l.writingBadge)
                            else ->
                                Triple(Icons.Default.AutoAwesome, AmberGold, l.lessonBadge)
                        }
                        val displayTitle = when (sub.subLessonKind) {
                            SubLessonKind.GRAMMAR, SubLessonKind.GRAMMAR_PRACTICE ->
                                l.grammarSentenceDrill
                            else -> sub.title(uiLanguage)
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDone) EmeraldPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isDone) EmeraldPrimary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onStartSubLesson(sub) }
                                .testTag("hub_sublesson_${sub.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isDone) EmeraldPrimary else subAccent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Default.Check else subIcon,
                                        contentDescription = displayTitle,
                                        tint = if (isDone) TopicInkDark else subAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (sub.exercises.isNotEmpty()) "${sub.exercises.size} ${l.tasksShort} • +${sub.xpReward} XP" else "+${sub.xpReward} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = subAccent.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = subBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = subAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = "${l.start} • ${selectedMode.title(uiLanguage)}",
                containerColor = SkyAzure,
                lipColor = SkyAzureDark,
                onClick = { onSelectMode(selectedMode) },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("game_picker_start_btn")
            )
        }
    }
}

/**
 * Sleek "Lüğət" Flashcard Screen inspired by the clean modern card reference:
 * Top back + amber progress bar + menu, large rounded visual card, centered AZ translation
 * + right floating blue play button, dark-slate word/IPA card, and bottom speaker/0.7x/mic bar.
 */
@Composable
fun SleekVocabFlashcardOverlay(
    session: TopicGameSession,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onSaveFavorite: (TopicStudyItem) -> Unit,
    onCompleted: (learnedCount: Int) -> Unit,
    onClose: () -> Unit,
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    BackHandler { onClose() }
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    val context = LocalContext.current
    val items = session.words.ifEmpty { return }
    var currentIndex by remember(session.sessionKey) { mutableIntStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }
    var pronunciationResult by remember(currentIndex) { mutableStateOf<PronunciationResult?>(null) }
    val speechState by audioManager.speechState.collectAsStateWithLifecycle()

    val item = items[currentIndex.coerceIn(0, items.lastIndex)]
    val progress = (currentIndex + 1).toFloat() / items.size.toFloat()

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            audioManager.startListening(learningLanguage) { spoken ->
                pronunciationResult = audioManager.evaluatePronunciation(item.targetText, spoken)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("flashcard_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = l.back, modifier = Modifier.size(28.dp))
                }
                BulbulSlimProgressBar(
                    progress = progress,
                    color = AmberGold,
                    height = 6.dp,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                )
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = l.options)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(l.addFavorite) },
                            leadingIcon = { Icon(Icons.Default.Star, null, tint = AmberGold) },
                            onClick = {
                                showMenu = false
                                onSaveFavorite(item)
                            }
                        )
                    }
                }
            }

            Text(
                text = "${l.skillVocabulary} • ${currentIndex + 1}/${items.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Visual Topic Card (clean real gradient + icon/emoji art + next chevron)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    session.topicMeta.cardColor,
                                    session.topicMeta.cardColor.copy(alpha = 0.72f)
                                )
                            )
                        )
                        .clickable { audioManager.speak(item.targetText, learningLanguage, 0.95f) }
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.align(Alignment.TopStart).padding(14.dp)
                    ) {
                        Text(
                            text = item.cefrLevel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TopicInkDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = session.topicMeta.emoji, fontSize = 68.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = session.topicMeta.title(uiLanguage),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TopicInkDark
                        )
                    }

                    if (currentIndex < items.lastIndex) {
                        IconButton(
                            onClick = {
                                currentIndex++
                                pronunciationResult = null
                            },
                            modifier = Modifier.align(Alignment.CenterEnd).padding(4.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = l.nextWord,
                                tint = TopicInkDark,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                // Centered Azerbaijani Translation + floating blue play circle on right
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = item.translation(uiLanguage).ifBlank { item.targetText },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = 56.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SkyAzure,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { audioManager.speak(item.targetText, learningLanguage, 1.0f) }
                            .testTag("flashcard_play_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PlayArrow, contentDescription = l.listen, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }

                // Sleek slate word card (part of speech italic, big target word, IPA, example)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (item.partOfSpeech.isNotBlank()) {
                            Text(
                                text = UiLocalizer.localizePartOfSpeech(item.partOfSpeech, uiLanguage),
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = item.targetText,
                            style = if (item.targetText.length > 26) MaterialTheme.typography.titleLarge
                            else MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (item.ipa.isNotBlank()) {
                            Text(
                                text = "/${item.ipa.trim('/')}/",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (item.exampleSentence.isNotBlank() && item.exampleSentence != item.targetText) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.exampleSentence,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = SkyAzure
                            )
                            if (item.exampleTranslationAz.isNotBlank()) {
                                Text(
                                    text = item.exampleTranslationAz,
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                pronunciationResult?.let { res ->
                    Surface(
                        color = if (res.scorePercent >= 70) EmeraldPrimary.copy(alpha = 0.16f) else BerryCoral.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${l.pronunciationScore}: ${res.scorePercent}% • \"${res.spokenPhrase}\"",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (res.scorePercent >= 70) EmeraldPrimary else BerryCoral,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Audio Action Row (Speaker | Slow 0.7x | Mic) + Next/Done
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = SkyAzure,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { audioManager.speak(item.targetText, learningLanguage, 1.0f) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = l.listenNormal, tint = Color.White)
                        }
                    }
                    Surface(
                        color = SkyAzure,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .width(62.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { audioManager.speak(item.targetText, learningLanguage, 0.7f) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.SlowMotionVideo, contentDescription = l.listenSlow, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("0.7x", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Surface(
                    color = if (speechState.isListening) BerryCoral else SkyAzure,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .clickable {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                audioManager.startListening(learningLanguage) { spoken ->
                                    pronunciationResult = audioManager.evaluatePronunciation(item.targetText, spoken)
                                }
                            } else {
                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        .testTag("flashcard_mic_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Mic, contentDescription = l.pronounce, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentIndex > 0) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .height(50.dp)
                            .width(64.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable {
                                currentIndex--
                                pronunciationResult = null
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = l.previous)
                        }
                    }
                }
                BulbulTactileButton(
                    text = if (currentIndex < items.lastIndex) l.nextWord else l.complete,
                    containerColor = if (currentIndex < items.lastIndex) SkyAzure else EmeraldPrimary,
                    lipColor = if (currentIndex < items.lastIndex) SkyAzureDark else Color(0xFF059669),
                    onClick = {
                        if (currentIndex < items.lastIndex) {
                            currentIndex++
                            pronunciationResult = null
                        } else {
                            onCompleted(items.size)
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("flashcard_next_btn")
                )
            }
        }
    }
}

/**
 * Interactive "Sözləri uyğunlaşdır" two-column pair-matching mini-game.
 */
@Composable
fun TopicMatchPairsOverlay(
    session: TopicGameSession,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onCompleted: (correct: Int, total: Int) -> Unit,
    onClose: () -> Unit,
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    BackHandler { onClose() }
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    val pairs = remember(session.sessionKey) { session.words.shuffled().take(6) }
    val leftItems = remember(pairs) { pairs.map { it.id to it.targetText }.shuffled() }
    val rightItems = remember(pairs, uiLanguage) { pairs.map { it.id to it.translation(uiLanguage).ifBlank { it.targetText } }.shuffled() }

    val matchedIds = remember(session.sessionKey) { mutableStateListOf<String>() }
    var selectedLeftId by remember { mutableStateOf<String?>(null) }
    var selectedRightId by remember { mutableStateOf<String?>(null) }
    var mistakes by remember { mutableIntStateOf(0) }
    var lastError by remember { mutableStateOf(false) }

    fun evaluatePair(lId: String?, rId: String?) {
        if (lId == null || rId == null) return
        if (lId == rId) {
            matchedIds.add(lId)
            lastError = false
        } else {
            mistakes++
            lastError = true
        }
        selectedLeftId = null
        selectedRightId = null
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
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = l.back, modifier = Modifier.size(28.dp))
                }
                BulbulSlimProgressBar(
                    progress = progress,
                    color = if (allDone) EmeraldPrimary else AmberGold,
                    height = 6.dp,
                    modifier = Modifier.weight(1f).padding(end = 16.dp)
                )
            }

            Text(
                text = UiLocalizer.gameModeTitle("match_pairs", uiLanguage),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (lastError) l.matchMismatch else "${matchedIds.size} / ${pairs.size} ${l.pairsFound}",
                style = MaterialTheme.typography.bodySmall,
                color = if (lastError) BerryCoral else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))

            if (allDone) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BulbulMascot(emotion = MascotEmotion.CELEBRATE, size = 140.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(l.allPairsFound, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text("${l.wrongAttempts}: $mistakes", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        leftItems.forEach { (id, text) ->
                            val matched = id in matchedIds
                            val selected = selectedLeftId == id
                            BulbulCard(
                                modifier = Modifier.fillMaxWidth().height(72.dp),
                                containerColor = when {
                                    matched -> EmeraldPrimary.copy(alpha = 0.16f)
                                    selected -> SkyAzure.copy(alpha = 0.22f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                borderColor = when {
                                    matched -> EmeraldPrimary
                                    selected -> AmberGold
                                    else -> MaterialTheme.colorScheme.outline
                                },
                                contentPadding = PaddingValues(10.dp),
                                onClick = if (!matched) {
                                    {
                                        audioManager.speak(text, learningLanguage, 0.95f)
                                        selectedLeftId = id
                                        evaluatePair(id, selectedRightId)
                                    }
                                } else null
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (matched) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rightItems.forEach { (id, text) ->
                            val matched = id in matchedIds
                            val selected = selectedRightId == id
                            BulbulCard(
                                modifier = Modifier.fillMaxWidth().height(72.dp),
                                containerColor = when {
                                    matched -> EmeraldPrimary.copy(alpha = 0.16f)
                                    selected -> SkyAzure.copy(alpha = 0.22f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                borderColor = when {
                                    matched -> EmeraldPrimary
                                    selected -> AmberGold
                                    else -> MaterialTheme.colorScheme.outline
                                },
                                contentPadding = PaddingValues(10.dp),
                                onClick = if (!matched) {
                                    {
                                        selectedRightId = id
                                        evaluatePair(selectedLeftId, id)
                                    }
                                } else null
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (matched) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            if (allDone) {
                BulbulTactileButton(
                    text = l.continueBtn,
                    containerColor = EmeraldPrimary,
                    lipColor = Color(0xFF059669),
                    onClick = { onCompleted(maxOf(1, pairs.size - mistakes.coerceAtMost(pairs.size - 1)), pairs.size) },
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                )
            }
        }
    }
}

/**
 * Builds real ExerciseItem lists for the 6 interactive quiz-backed modes inside the 8-mode hub.
 */
object TopicExerciseBuilder {
    fun buildExercises(
        session: TopicGameSession,
        mode: TopicGameMode,
        maxQuestions: Int = 10,
        uiLanguage: UiLanguage = UiLanguage.AZ
    ): List<ExerciseItem> {
        val pool = session.words.filter { it.targetText.isNotBlank() && it.translation(uiLanguage).isNotBlank() }
        if (pool.isEmpty()) return emptyList()
        val chosen = pool.shuffled().take(maxQuestions)

        return chosen.mapIndexed { idx, item ->
            val effectiveMode = if (mode == TopicGameMode.MIXED_GAME) {
                listOf(
                    TopicGameMode.CHOOSE_WORD,
                    TopicGameMode.LISTEN_SELECT,
                    TopicGameMode.FIND_VISUAL,
                    TopicGameMode.COMPLETE_WORD,
                    TopicGameMode.LISTEN_WRITE
                )[idx % 5]
            } else mode

            val locTrans = item.translation(uiLanguage)
            val azDistractors = pool
                .filter { it.id != item.id && !it.translation(uiLanguage).equals(locTrans, ignoreCase = true) }
                .shuffled()
                .map { it.translation(uiLanguage) }
                .distinct()
                .take(3)
            val targetDistractors = pool
                .filter { it.id != item.id && !it.targetText.equals(item.targetText, ignoreCase = true) }
                .shuffled()
                .map { it.targetText }
                .distinct()
                .take(3)

            when (effectiveMode) {
                TopicGameMode.CHOOSE_WORD -> {
                    val opts = (listOf(item.targetText) + targetDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_cw_$idx",
                        type = ExerciseType.MULTIPLE_CHOICE,
                        itemId = item.id,
                        promptMap = UiLanguage.entries.associateWith { UiLocalizer.promptChooseWord(item.translation(it), it) },
                        targetText = locTrans,
                        audioText = item.targetText,
                        options = opts,
                        correctAnswer = item.targetText,
                        explanationMap = UiLanguage.entries.associateWith { "${item.targetText} — ${item.translation(it)}" },
                        topic = item.topic,
                        cefrLevel = item.cefrLevel
                    )
                }

                TopicGameMode.LISTEN_SELECT -> {
                    val opts = (listOf(locTrans) + azDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_ls_$idx",
                        type = ExerciseType.LISTENING_SELECT,
                        itemId = item.id,
                        promptMap = UiLanguage.entries.associateWith { UiLocalizer.promptListenSelect(it) },
                        targetText = item.targetText,
                        audioText = item.targetText,
                        options = opts,
                        correctAnswer = locTrans,
                        explanationMap = UiLanguage.entries.associateWith { "${item.targetText} — ${item.translation(it)}" },
                        topic = item.topic,
                        cefrLevel = item.cefrLevel
                    )
                }

                TopicGameMode.FIND_VISUAL -> {
                    val opts = (listOf(locTrans) + azDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_fv_$idx",
                        type = ExerciseType.MULTIPLE_CHOICE,
                        itemId = item.id,
                        promptMap = UiLanguage.entries.associateWith {
                            UiLocalizer.promptFindVisual(session.topicMeta.emoji, session.topicMeta.title(it), item.targetText, it)
                        },
                        targetText = "${session.topicMeta.emoji}  ${item.targetText}",
                        audioText = item.targetText,
                        options = opts,
                        correctAnswer = locTrans,
                        explanationMap = UiLanguage.entries.associateWith { "${item.targetText} — ${item.translation(it)}" },
                        topic = item.topic,
                        cefrLevel = item.cefrLevel
                    )
                }

                TopicGameMode.COMPLETE_WORD -> {
                    val masked = maskMiddleChars(item.targetText)
                    val opts = (listOf(item.targetText) + targetDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_cmp_$idx",
                        type = ExerciseType.SPELLING_INPUT,
                        itemId = item.id,
                        promptMap = UiLanguage.entries.associateWith {
                            UiLocalizer.promptCompleteWord(masked, item.translation(it), it)
                        },
                        targetText = masked,
                        audioText = item.targetText,
                        options = opts,
                        correctAnswer = item.targetText,
                        explanationMap = UiLanguage.entries.associateWith { "${item.targetText} — ${item.translation(it)}" },
                        topic = item.topic,
                        cefrLevel = item.cefrLevel,
                        mcqOptions = opts,
                        mcqPromptMap = UiLanguage.entries.associateWith { UiLocalizer.promptCompleteWordShort(masked, it) }
                    )
                }

                TopicGameMode.LISTEN_WRITE -> {
                    val opts = (listOf(item.targetText) + targetDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_lw_$idx",
                        type = ExerciseType.DICTATION,
                        itemId = item.id,
                        promptMap = UiLanguage.entries.associateWith {
                            UiLocalizer.promptListenWrite(item.translation(it), it)
                        },
                        targetText = locTrans,
                        audioText = item.targetText,
                        options = opts,
                        correctAnswer = item.targetText,
                        explanationMap = UiLanguage.entries.associateWith { "${item.targetText} — ${item.translation(it)}" },
                        topic = item.topic,
                        cefrLevel = item.cefrLevel,
                        mcqOptions = opts
                    )
                }

                else -> {
                    val opts = (listOf(locTrans) + azDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_def_$idx",
                        type = ExerciseType.MULTIPLE_CHOICE,
                        itemId = item.id,
                        promptMap = UiLanguage.entries.associateWith { UiLocalizer.promptMeaningOf(item.targetText, it) },
                        targetText = "${session.topicMeta.title(uiLanguage)} • ${item.targetText}",
                        audioText = item.targetText,
                        options = opts,
                        correctAnswer = locTrans,
                        explanationMap = UiLanguage.entries.associateWith { "${item.targetText} — ${item.translation(it)}" },
                        topic = item.topic,
                        cefrLevel = item.cefrLevel
                    )
                }
            }
        }
    }

    private fun maskMiddleChars(word: String): String {
        if (word.length <= 2) return "_".repeat(word.length)
        return buildString {
            word.forEachIndexed { idx, ch ->
                if (!ch.isLetter() || idx == 0 || idx == word.lastIndex) append(ch)
                else if (idx % 2 == 1) append('_')
                else append(ch)
            }
        }
    }
}
