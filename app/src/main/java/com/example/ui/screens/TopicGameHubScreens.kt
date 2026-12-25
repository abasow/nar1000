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
import androidx.compose.material.icons.filled.GridOn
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.draw.alpha
import com.example.core.AudioSpeechManager
import com.example.ui.components.WordIllustrationCard
import com.example.ui.components.WordVisualCatalog
import com.example.core.PronunciationResult
import com.example.data.content.CurriculumLesson
import com.example.data.content.ExerciseItem
import com.example.data.content.ExerciseType
import com.example.data.content.SubLessonKind
import com.example.data.local.MistakeEntity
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
import com.example.ui.theme.FlameOrange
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
    TopicGameMode.CROSSWORD -> Icons.Default.GridOn
    TopicGameMode.GRAMMAR -> Icons.Default.School
    TopicGameMode.VIDEO_SCENE -> Icons.Default.VideoLibrary
}

/**
 * BÜLBÜL's compact Chapter & Topic Learning Hub:
 * - Shows the 8 core interactive learning modes (with slim progress bars)
 * - Highlights **Film & Video** when launched from a chapter (Crossword lives in Games tab; Grammar lives on Home)
 * - Adds quick action chips for **AI Dialoq** and **Bölmə Testi**, plus bottom **Təkrarla** & **Sürətli quiz** actions
 */
@Composable
fun TopicGamePickerOverlay(
    session: TopicGameSession,
    modeProgress: Map<String, Float>,
    completedLessonIds: Set<String> = emptySet(),
    mistakeCount: Int = 0,
    onSelectMode: (TopicGameMode) -> Unit,
    onStartAiChat: () -> Unit = {},
    onStartChapterTest: () -> Unit = {},
    onStartMistakeReview: () -> Unit = {},
    onStartQuickQuiz: () -> Unit = {},
    onStartSubLesson: (CurriculumLesson) -> Unit = {},
    onClose: () -> Unit,
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    BackHandler { onClose() }
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    val coreHubModes = remember { TopicGameMode.coreEight }
    val hasVideoScene = session.matchedMovieScenes.isNotEmpty()
    val hasChapterTest = session.chapterTestLesson != null
    val availableModes = remember(session.sessionKey, hasVideoScene) {
        buildList {
            addAll(coreHubModes)
            if (hasVideoScene) add(TopicGameMode.VIDEO_SCENE)
            add(TopicGameMode.CROSSWORD)
        }
    }
    val firstIncomplete = remember(session.sessionKey, modeProgress, coreHubModes) {
        coreHubModes.firstOrNull { (modeProgress[it.id] ?: 0f) < 1f } ?: TopicGameMode.FLASHCARDS
    }
    var selectedMode by remember(session.sessionKey) { mutableStateOf(firstIncomplete) }
    val overallProgress = remember(modeProgress, availableModes) {
        if (availableModes.isEmpty()) 0f
        else availableModes.sumOf { (modeProgress[it.id] ?: 0f).toDouble() }.toFloat() / availableModes.size
    }
    val isChapterHub = session.chapter != null
    val visibleHubCardCount = coreHubModes.size + 3 + (if (hasVideoScene) 1 else 0)
    val distinctChapterLessons = remember(session.chapter?.id) {
        session.chapter?.lessons.orEmpty().filter { sub ->
            sub.subLessonKind !in setOf(
                SubLessonKind.AI_CHAT_SI,
                SubLessonKind.CHAPTER_TEST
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
                text = if (isChapterHub) "${l.lessonModes} ($visibleHubCardCount)" else l.pickGame,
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

            // Quick-pills at top: AI Dialoq | Bölmə Testi
            if (session.chapterAiLesson != null || hasChapterTest) {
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
                    if (hasChapterTest) {
                        val isTestDone = session.chapterTestLesson?.id in completedLessonIds
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = AmberGold.copy(alpha = 0.16f),
                            border = BorderStroke(
                                1.dp,
                                if (isTestDone) EmeraldPrimary.copy(alpha = 0.65f) else AmberGold.copy(alpha = 0.6f)
                            ),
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
                                Icon(
                                    imageVector = if (isTestDone) Icons.Default.CheckCircle else Icons.Default.Quiz,
                                    contentDescription = l.chapterTest,
                                    tint = if (isTestDone) EmeraldPrimary else AmberGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = l.chapterTest,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTestDone) EmeraldPrimary else AmberGold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            val reviewEnabled = mistakeCount > 0
            val quickQuizCount = session.words.size.coerceAtMost(10)
            val quickQuizEnabled = quickQuizCount > 0

            // Scrollable 2-column grid:
            // Rows 1-4: 8 core interactive learning modes
            // Row 5: Film & Video (left) | Crossword game (right)
            // Section: Extra skill drills (all chapter sub-lessons except AI chat & chapter test)
            // Final row: Quick quiz (left) | Review mistakes (right)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(coreHubModes, key = { it.id }) { mode ->
                    val isSelected = mode == selectedMode
                    val prog = (modeProgress[mode.id] ?: 0f).coerceIn(0f, 1f)
                    val isSpecial = false
                    val modeSubLabel: String? = null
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
                                        text = if (mode == TopicGameMode.VIDEO_SCENE) "VIDEO" else "",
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

                // Row 5: Film & Video (left) | Crossword game (right)
                if (hasVideoScene) {
                    item(key = "hub_media_video") {
                        val videoMode = TopicGameMode.VIDEO_SCENE
                        val isSelected = selectedMode == videoMode
                        val prog = (modeProgress[videoMode.id] ?: 0f).coerceIn(0f, 1f)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(124.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    if (selectedMode == videoMode) onSelectMode(videoMode)
                                    else selectedMode = videoMode
                                }
                                .testTag("game_mode_tile_${videoMode.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = videoMode.accentColor.copy(alpha = 0.12f),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = if (isSelected) AmberGold else videoMode.accentColor.copy(alpha = 0.65f)
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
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
                                            .background(videoMode.accentColor.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = videoMode.iconVector(),
                                            contentDescription = videoMode.title(uiLanguage),
                                            tint = videoMode.accentColor,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = videoMode.title(uiLanguage),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val sceneTitle = session.matchedMovieScenes.firstOrNull()?.scene?.sourceTitle
                                        if (!sceneTitle.isNullOrBlank()) {
                                            Text(
                                                text = sceneTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = videoMode.accentColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                    BulbulSlimProgressBar(
                                        progress = prog,
                                        color = if (prog >= 1f) EmeraldPrimary else videoMode.accentColor,
                                        height = 5.dp
                                    )
                                }
                                if (prog >= 1f) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = l.completed,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.align(Alignment.TopEnd).size(18.dp)
                                    )
                                } else {
                                    Surface(
                                        color = videoMode.accentColor,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Text(
                                            text = "VIDEO",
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
                }

                item(
                    span = { GridItemSpan(if (hasVideoScene) 1 else 2) },
                    key = "hub_media_crossword"
                ) {
                    val gameMode = TopicGameMode.CROSSWORD
                    val isSelected = selectedMode == gameMode
                    val prog = (modeProgress[gameMode.id] ?: 0f).coerceIn(0f, 1f)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                if (selectedMode == gameMode) onSelectMode(gameMode)
                                else selectedMode = gameMode
                            }
                            .testTag("game_mode_tile_${gameMode.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = gameMode.accentColor.copy(alpha = 0.12f),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.5.dp,
                            color = if (isSelected) AmberGold else gameMode.accentColor.copy(alpha = 0.65f)
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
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
                                        .background(gameMode.accentColor.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = gameMode.iconVector(),
                                        contentDescription = gameMode.title(uiLanguage),
                                        tint = gameMode.accentColor,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = gameMode.title(uiLanguage),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "5×",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = gameMode.accentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                BulbulSlimProgressBar(
                                    progress = prog,
                                    color = if (prog >= 1f) EmeraldPrimary else gameMode.accentColor,
                                    height = 5.dp
                                )
                            }
                            if (prog >= 1f) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = l.completed,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.align(Alignment.TopEnd).size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Row 6: Quick quiz (left) | Review mistakes (right) — directly below Film & Crossword
                item(key = "hub_bottom_quick_quiz") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (quickQuizEnabled) {
                            FlameOrange.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            width = if (quickQuizEnabled) 1.5.dp else 1.dp,
                            color = if (quickQuizEnabled) {
                                FlameOrange.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                            .alpha(if (quickQuizEnabled) 1f else 0.55f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = quickQuizEnabled) { onStartQuickQuiz() }
                            .testTag("hub_quick_quiz_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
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
                                        .background(
                                            if (quickQuizEnabled) FlameOrange.copy(alpha = 0.22f)
                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = UiLocalizer.hubQuickQuizLabel(uiLanguage),
                                        tint = if (quickQuizEnabled) FlameOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = UiLocalizer.hubQuickQuizLabel(uiLanguage),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (quickQuizEnabled) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = UiLocalizer.hubQuestionsCountLabel(quickQuizCount, uiLanguage),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (quickQuizEnabled) FlameOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (quickQuizEnabled) FlameOrange else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = "10s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (quickQuizEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                item(key = "hub_bottom_review") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (reviewEnabled) {
                            BerryCoral.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            width = if (reviewEnabled) 1.5.dp else 1.dp,
                            color = if (reviewEnabled) {
                                BerryCoral.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                            .alpha(if (reviewEnabled) 1f else 0.55f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = reviewEnabled) { onStartMistakeReview() }
                            .testTag("hub_review_mistakes_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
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
                                        .background(
                                            if (reviewEnabled) BerryCoral.copy(alpha = 0.22f)
                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = UiLocalizer.hubReviewMistakesLabel(uiLanguage),
                                        tint = if (reviewEnabled) BerryCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = UiLocalizer.hubReviewMistakesLabel(uiLanguage),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (reviewEnabled) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (reviewEnabled) {
                                            UiLocalizer.hubWordsCountLabel(mistakeCount, uiLanguage)
                                        } else {
                                            UiLocalizer.hubNoMistakesLabel(uiLanguage)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (reviewEnabled) BerryCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (reviewEnabled) BerryCoral else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = mistakeCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reviewEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                // Restored Extra Skill Drills (all chapter practice modules except AI chat & Chapter Test)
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
                            SubLessonKind.LISTENING ->
                                Triple(Icons.Default.Headphones, Color(0xFF60A5FA), l.listen)
                            SubLessonKind.DIALOGUE ->
                                Triple(Icons.Default.Forum, Color(0xFFA78BFA), l.aiDialogue)
                            SubLessonKind.REVIEW ->
                                Triple(Icons.Default.Refresh, BerryCoral, UiLocalizer.hubReviewMistakesLabel(uiLanguage))
                            SubLessonKind.VOCABULARY, SubLessonKind.VOCAB_IN_CONTEXT ->
                                Triple(Icons.AutoMirrored.Filled.MenuBook, EmeraldPrimary, l.lessonBadge)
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
    var quizMode by remember(session.sessionKey) { mutableStateOf(true) }
    var askTargetFirst by remember(session.sessionKey) { mutableStateOf(false) }
    var isAnswerRevealed by remember(session.sessionKey, currentIndex, quizMode, askTargetFirst) { mutableStateOf(!quizMode) }
    var retryQueue by remember(session.sessionKey) { mutableStateOf<List<TopicStudyItem>>(emptyList()) }
    var knownCount by remember(session.sessionKey) { mutableIntStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }
    var pronunciationResult by remember(currentIndex) { mutableStateOf<PronunciationResult?>(null) }
    val speechState by audioManager.speechState.collectAsStateWithLifecycle()

    val deck = remember(items, retryQueue) { items + retryQueue }
    val item = deck[currentIndex.coerceIn(0, deck.lastIndex)]
    val displayWord = remember(item.targetText, item.forms, learningLanguage) {
        com.example.core.ReadablePronunciation.formatDisplayWithArticle(
            item.targetText,
            item.forms,
            learningLanguage
        )
    }
    val progress = ((currentIndex + 1).toFloat() / deck.size.toFloat()).coerceIn(0f, 1f)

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
                text = "${l.skillVocabulary} • ${currentIndex + 1}/${deck.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(8.dp))

            // Mode toggle: Quiz (default — hides answer until tapped!) vs Study (shows both)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (quizMode) AmberGold.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(if (quizMode) 1.5.dp else 1.dp, if (quizMode) AmberGold else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            quizMode = true
                            isAnswerRevealed = false
                        }
                        .testTag("flashcard_mode_quiz_btn")
                ) {
                    Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = when (uiLanguage) {
                                UiLanguage.AZ, UiLanguage.TR -> "Sual rejimi"
                                UiLanguage.RU -> "Режим теста"
                                UiLanguage.DE -> "Quiz-Modus"
                                else -> "Quiz mode"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (quizMode) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (!quizMode) SkyAzure.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(if (!quizMode) 1.5.dp else 1.dp, if (!quizMode) SkyAzure else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            quizMode = false
                            isAnswerRevealed = true
                        }
                        .testTag("flashcard_mode_study_btn")
                ) {
                    Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = when (uiLanguage) {
                                UiLanguage.AZ, UiLanguage.TR -> "Öyrən"
                                UiLanguage.RU -> "Учить"
                                UiLanguage.DE -> "Lernen"
                                else -> "Study"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (!quizMode) SkyAzure else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            askTargetFirst = !askTargetFirst
                            if (quizMode) isAnswerRevealed = false
                        }
                        .testTag("flashcard_direction_btn")
                ) {
                    Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (askTargetFirst) "🌐 → AZ" else "AZ → 🌐",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Visual Word Illustration Card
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
                val canPlayAudioNow = isAnswerRevealed || askTargetFirst
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    WordIllustrationCard(
                        emoji = wordEmoji,
                        accentColor = session.topicMeta.cardColor,
                        badgeText = item.cefrLevel,
                        caption = session.topicMeta.title(uiLanguage),
                        imageKey = wordImageKey,
                        cardSize = 200.dp,
                        emojiSize = 88.sp,
                        onClick = if (canPlayAudioNow) {
                            { audioManager.speak(displayWord, learningLanguage, 1.0f) }
                        } else {
                            { isAnswerRevealed = true }
                        },
                        modifier = Modifier.testTag("flashcard_word_illustration")
                    )
                }

                // QUESTION CARD (always visible)
                val secondaryNote = remember(item.id, item.targetText, item.translationAz, learningLanguage, uiLanguage) {
                    item.secondaryMeaningNote(learningLanguage, uiLanguage)
                }
                val promptTitle = if (askTargetFirst) displayWord else item.translation(uiLanguage).ifBlank { item.targetText }
                val questionTag = when {
                    quizMode && askTargetFirst -> when (uiLanguage) {
                        UiLanguage.AZ, UiLanguage.TR -> "Bu sözün mənası nədir?"
                        UiLanguage.RU -> "Что означает это слово?"
                        UiLanguage.DE -> "Was bedeutet dieses Wort?"
                        else -> "What does this word mean?"
                    }
                    quizMode && !askTargetFirst -> when (uiLanguage) {
                        UiLanguage.AZ -> "Bu sözü ${learningLanguage.titleAz} dilində de:"
                        UiLanguage.TR -> "Bu sözü ${learningLanguage.titleTr} dilinde söyle:"
                        UiLanguage.RU -> "Как сказать это (${learningLanguage.titleRu})?"
                        UiLanguage.DE -> "Wie heißt das auf ${learningLanguage.titleDe}?"
                        else -> "How do you say this in ${learningLanguage.titleEn}?"
                    }
                    else -> null
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = if (canPlayAudioNow) 56.dp else 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (questionTag != null) {
                            Text(
                                text = questionTag,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = AmberGold,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = promptTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (secondaryNote != null && (isAnswerRevealed || !askTargetFirst)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SkyAzure.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = secondaryNote,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SkyAzure,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    if (canPlayAudioNow) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SkyAzure,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { audioManager.speak(displayWord, learningLanguage, 1.0f) }
                                .testTag("flashcard_play_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PlayArrow, contentDescription = l.listen, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }

                // ANSWER CARD: hidden behind "Cavabı göstər" until user taps in Quiz mode!
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isAnswerRevealed) MaterialTheme.colorScheme.surfaceVariant else SkyAzure.copy(alpha = 0.10f),
                    border = BorderStroke(
                        width = if (isAnswerRevealed) 1.dp else 1.5.dp,
                        color = if (isAnswerRevealed) MaterialTheme.colorScheme.outline else SkyAzure.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { isAnswerRevealed = !isAnswerRevealed }
                        .testTag("flashcard_answer_card")
                ) {
                    if (!isAnswerRevealed) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = SkyAzure,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = when (uiLanguage) {
                                    UiLanguage.AZ, UiLanguage.TR -> "Cavabı göstər"
                                    UiLanguage.RU -> "Показать ответ"
                                    UiLanguage.DE -> "Antwort zeigen"
                                    else -> "Show answer"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = SkyAzure
                            )
                            Text(
                                text = when (uiLanguage) {
                                    UiLanguage.AZ, UiLanguage.TR -> "Əvvəlcə özün xatırlamağa çalış, sonra toxun"
                                    UiLanguage.RU -> "Сначала попробуйте вспомнить, затем нажмите"
                                    UiLanguage.DE -> "Erst überlegen, dann tippen"
                                    else -> "Try to recall first, then tap to check"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val effectiveForms = if (displayWord != item.targetText) item.forms else ""
                            if (item.partOfSpeech.isNotBlank() || effectiveForms.isNotBlank()) {
                                Text(
                                    text = UiLocalizer.localizePartOfSpeech(
                                        item.partOfSpeech.ifBlank { "noun" },
                                        uiLanguage,
                                        effectiveForms
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (askTargetFirst) item.translation(uiLanguage).ifBlank { displayWord } else displayWord,
                                style = if (displayWord.length > 26 && !askTargetFirst) MaterialTheme.typography.titleLarge
                                else MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val readingHint = remember(item.targetText, item.ipa, learningLanguage) {
                                com.example.core.ReadablePronunciation.format(item.targetText, item.ipa, learningLanguage)
                            }
                            if (readingHint.isNotBlank()) {
                                Text(
                                    text = readingHint,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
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

            // Audio Action Row (visible once revealed, or when target word is the prompt)
            if (isAnswerRevealed || askTargetFirst) {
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
                                .clickable { audioManager.speak(displayWord, learningLanguage, 1.0f) }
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
                                .clickable { audioManager.speak(displayWord, learningLanguage, 0.7f) }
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
            }

            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (quizMode && !isAnswerRevealed) {
                    BulbulTactileButton(
                        text = when (uiLanguage) {
                            UiLanguage.AZ, UiLanguage.TR -> "Cavabı göstər"
                            UiLanguage.RU -> "Показать ответ"
                            UiLanguage.DE -> "Antwort zeigen"
                            else -> "Show answer"
                        },
                        containerColor = SkyAzure,
                        lipColor = SkyAzureDark,
                        onClick = {
                            isAnswerRevealed = true
                            audioManager.speak(displayWord, learningLanguage, 1.0f)
                        },
                        modifier = Modifier.weight(1f).testTag("flashcard_reveal_btn")
                    )
                } else if (quizMode) {
                    BulbulTactileButton(
                        text = when (uiLanguage) {
                            UiLanguage.AZ, UiLanguage.TR -> "Bilmədim"
                            UiLanguage.RU -> "Не знал"
                            UiLanguage.DE -> "Nochmal"
                            else -> "Again"
                        },
                        containerColor = BerryCoral,
                        lipColor = Color(0xFFB91C1C),
                        onClick = {
                            // Re-queue card later in deck so the user actually learns it!
                            if (retryQueue.size < items.size * 2) {
                                retryQueue = retryQueue + item
                            }
                            pronunciationResult = null
                            isAnswerRevealed = false
                            if (currentIndex < deck.lastIndex) {
                                currentIndex++
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("flashcard_again_btn")
                    )
                    BulbulTactileButton(
                        text = when (uiLanguage) {
                            UiLanguage.AZ, UiLanguage.TR -> "Bildim ✓"
                            UiLanguage.RU -> "Знаю ✓"
                            UiLanguage.DE -> "Gewusst ✓"
                            else -> "Got it ✓"
                        },
                        containerColor = EmeraldPrimary,
                        lipColor = Color(0xFF059669),
                        onClick = {
                            knownCount++
                            pronunciationResult = null
                            if (currentIndex < deck.lastIndex) {
                                currentIndex++
                                isAnswerRevealed = false
                            } else {
                                onCompleted(knownCount.coerceAtLeast(items.size))
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("flashcard_know_btn")
                    )
                } else {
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
                        text = if (currentIndex < deck.lastIndex) l.nextWord else l.complete,
                        containerColor = if (currentIndex < deck.lastIndex) SkyAzure else EmeraldPrimary,
                        lipColor = if (currentIndex < deck.lastIndex) SkyAzureDark else Color(0xFF059669),
                        onClick = {
                            if (currentIndex < deck.lastIndex) {
                                currentIndex++
                                pronunciationResult = null
                            } else {
                                onCompleted(deck.size)
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("flashcard_next_btn")
                    )
                }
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
                        audioText = "",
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

    fun buildQuickQuizExercises(
        session: TopicGameSession,
        maxQuestions: Int = 10,
        uiLanguage: UiLanguage = UiLanguage.AZ
    ): List<ExerciseItem> {
        val pool = session.words.filter { it.targetText.isNotBlank() && it.translation(uiLanguage).isNotBlank() }
        if (pool.isEmpty()) return emptyList()
        return pool.shuffled().take(maxQuestions).mapIndexed { idx, item ->
            val locTrans = item.translation(uiLanguage)
            val transDistractors = pool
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

            when (idx % 3) {
                0 -> {
                    val opts = (listOf(locTrans) + transDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_qq_$idx",
                        type = ExerciseType.MULTIPLE_CHOICE,
                        itemId = item.id,
                        promptMap = UiLanguage.entries.associateWith { UiLocalizer.promptMeaningOf(item.targetText, it) },
                        targetText = item.targetText,
                        audioText = item.targetText,
                        options = opts,
                        correctAnswer = locTrans,
                        explanationMap = UiLanguage.entries.associateWith { "${item.targetText} — ${item.translation(it)}" },
                        topic = item.topic,
                        cefrLevel = item.cefrLevel
                    )
                }
                1 -> {
                    val opts = (listOf(item.targetText) + targetDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_qq_$idx",
                        type = ExerciseType.MULTIPLE_CHOICE,
                        itemId = item.id,
                        promptMap = UiLanguage.entries.associateWith { UiLocalizer.promptChooseWord(item.translation(it), it) },
                        targetText = locTrans,
                        audioText = "",
                        options = opts,
                        correctAnswer = item.targetText,
                        explanationMap = UiLanguage.entries.associateWith { "${item.targetText} — ${item.translation(it)}" },
                        topic = item.topic,
                        cefrLevel = item.cefrLevel
                    )
                }
                else -> {
                    val opts = (listOf(locTrans) + transDistractors).distinct().shuffled()
                    ExerciseItem(
                        id = "${session.sessionKey}_qq_$idx",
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
            }
        }
    }

    /**
     * Builds comprehensive multi-stage mastery review exercises for the hub's open mistakes.
     * Each missed word must pass EVERY interactive stage (Vocabulary, Find Word, Listening,
     * Spelling/Order, Dictation) — interleaved round-by-round — before resolving.
     */
    fun buildMistakeReviewExercises(
        session: TopicGameSession,
        mistakes: List<MistakeEntity>,
        uiLanguage: UiLanguage = UiLanguage.AZ
    ): List<ExerciseItem> {
        if (mistakes.isEmpty()) return emptyList()
        val pool = session.words.filter { it.targetText.isNotBlank() && it.translation(uiLanguage).isNotBlank() }
        val chapterExercisesByItemId = session.chapter?.lessons.orEmpty()
            .flatMap { it.exercises }
            .filter { it.itemId.isNotBlank() }
            .associateBy { it.itemId }

        val byRound = linkedMapOf<com.example.domain.ReviewStage, MutableList<ExerciseItem>>()
        com.example.domain.ReviewStage.FULL_WORD_STAGES.forEach { byRound[it] = mutableListOf() }

        mistakes.forEachIndexed { idx, mistake ->
            val matchedWord = pool.firstOrNull { word ->
                word.id == mistake.itemId ||
                    word.targetText.equals(mistake.correctAnswer, ignoreCase = true) ||
                    mistake.itemId.equals(word.targetText, ignoreCase = true) ||
                    word.translation(uiLanguage).equals(mistake.correctAnswer, ignoreCase = true)
            }
            val matchedChapterEx = chapterExercisesByItemId[mistake.itemId]
            val targetStr = matchedWord?.targetText
                ?: matchedChapterEx?.targetText?.takeIf { it.isNotBlank() && !it.contains("___") && it.length <= 42 }
                ?: mistake.correctAnswer
            val transStr = matchedWord?.translation(uiLanguage)
                ?: mistake.correctAnswer
            val audioStr = matchedWord?.targetText
                ?: matchedChapterEx?.audioText?.takeIf { it.isNotBlank() }
                ?: targetStr.takeIf { it.isNotBlank() && it.length <= 48 }
                ?: ""
            val hasAudio = audioStr.isNotBlank()
            val reqStages = com.example.domain.ReviewMasteryEngine.requiredStages(mistake, hasAudio)
            val remStages = com.example.domain.ReviewMasteryEngine.remainingStages(mistake, hasAudio)

            val transDistractors = pool
                .filter { (matchedWord == null || it.id != matchedWord.id) && !it.translation(uiLanguage).equals(transStr, ignoreCase = true) }
                .shuffled()
                .map { it.translation(uiLanguage) }
                .distinct()
                .take(3)
            val targetDistractors = pool
                .filter { (matchedWord == null || it.id != matchedWord.id) && !it.targetText.equals(targetStr, ignoreCase = true) }
                .shuffled()
                .map { it.targetText }
                .distinct()
                .take(3)

            remStages.forEach { stage ->
                val stageIdx = reqStages.indexOf(stage) + 1
                val totalStages = reqStages.size
                val exId = "${session.sessionKey}_rev_${idx}_${stage.key}"
                val explanationMap = UiLanguage.entries.associateWith { ui ->
                    if (matchedWord != null) "${matchedWord.targetText} — ${matchedWord.translation(ui)}"
                    else mistake.explanation.ifBlank { "$targetStr — $transStr" }
                }
                val topicVal = matchedWord?.topic ?: matchedChapterEx?.topic ?: session.topicMeta.dbTopic
                val cefrVal = matchedWord?.cefrLevel ?: matchedChapterEx?.cefrLevel ?: session.cefrLevel

                val ex: ExerciseItem = when (stage) {
                    com.example.domain.ReviewStage.VOCAB_MEANING -> {
                        if (matchedWord != null) {
                            val opts = (listOf(transStr) + transDistractors).distinct().shuffled()
                            ExerciseItem(
                                id = exId,
                                type = ExerciseType.MULTIPLE_CHOICE,
                                itemId = mistake.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${UiLocalizer.promptMeaningOf(matchedWord.targetText, ui)}"
                                },
                                targetText = matchedWord.targetText,
                                audioText = matchedWord.targetText,
                                options = opts,
                                correctAnswer = transStr,
                                explanationMap = explanationMap,
                                topic = topicVal,
                                cefrLevel = cefrVal,
                                reviewStageKey = stage.key
                            )
                        } else if (matchedChapterEx != null) {
                            matchedChapterEx.copy(
                                id = exId,
                                itemId = mistake.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${matchedChapterEx.prompt(ui)}"
                                },
                                reviewStageKey = stage.key
                            )
                        } else {
                            val opts = buildList {
                                add(mistake.correctAnswer)
                                if (mistake.userAnswer.isNotBlank() && !mistake.userAnswer.equals(mistake.correctAnswer, ignoreCase = true)) {
                                    add(mistake.userAnswer)
                                }
                                transDistractors.forEach { if (size < 4 && it !in this) add(it) }
                            }.distinct().shuffled()
                            ExerciseItem(
                                id = exId,
                                type = ExerciseType.MULTIPLE_CHOICE,
                                itemId = mistake.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${mistake.questionText.ifBlank { mistake.correctAnswer }}"
                                },
                                targetText = mistake.correctAnswer,
                                audioText = audioStr,
                                options = opts,
                                correctAnswer = mistake.correctAnswer,
                                explanationMap = explanationMap,
                                topic = topicVal,
                                cefrLevel = cefrVal,
                                reviewStageKey = stage.key
                            )
                        }
                    }
                    com.example.domain.ReviewStage.FIND_WORD -> {
                        if (matchedWord != null) {
                            val opts = (listOf(matchedWord.targetText) + targetDistractors).distinct().shuffled()
                            ExerciseItem(
                                id = exId,
                                type = ExerciseType.MULTIPLE_CHOICE,
                                itemId = mistake.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${UiLocalizer.promptChooseWord(matchedWord.translation(ui), ui)}"
                                },
                                targetText = transStr,
                                audioText = matchedWord.targetText,
                                options = opts,
                                correctAnswer = matchedWord.targetText,
                                explanationMap = explanationMap,
                                topic = topicVal,
                                cefrLevel = cefrVal,
                                reviewStageKey = stage.key
                            )
                        } else {
                            val opts = (listOf(targetStr) + targetDistractors).distinct().shuffled()
                            ExerciseItem(
                                id = exId,
                                type = ExerciseType.MULTIPLE_CHOICE,
                                itemId = mistake.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${UiLocalizer.promptChooseWord(mistake.questionText.ifBlank { transStr }, ui)}"
                                },
                                targetText = transStr,
                                audioText = audioStr,
                                options = opts,
                                correctAnswer = targetStr,
                                explanationMap = explanationMap,
                                topic = topicVal,
                                cefrLevel = cefrVal,
                                reviewStageKey = stage.key
                            )
                        }
                    }
                    com.example.domain.ReviewStage.LISTENING -> {
                        val opts = (listOf(transStr) + transDistractors).distinct().shuffled()
                        ExerciseItem(
                            id = exId,
                            type = ExerciseType.LISTENING_SELECT,
                            itemId = mistake.itemId,
                            promptMap = UiLanguage.entries.associateWith { ui ->
                                "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${UiLocalizer.promptListenSelect(ui)}"
                            },
                            targetText = targetStr,
                            audioText = audioStr,
                            options = opts,
                            correctAnswer = transStr,
                            explanationMap = explanationMap,
                            topic = topicVal,
                            cefrLevel = cefrVal,
                            reviewStageKey = stage.key
                        )
                    }
                    com.example.domain.ReviewStage.SPELLING -> {
                        val words = targetStr.split(Regex("\\s+")).filter { it.isNotBlank() }
                        if (words.size >= 3) {
                            ExerciseItem(
                                id = exId,
                                type = ExerciseType.SENTENCE_ORDER,
                                itemId = mistake.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${transStr}"
                                },
                                targetText = transStr,
                                audioText = audioStr,
                                options = words.shuffled(),
                                correctAnswer = words.joinToString(" "),
                                explanationMap = explanationMap,
                                topic = topicVal,
                                cefrLevel = cefrVal,
                                reviewStageKey = stage.key
                            )
                        } else {
                            val masked = maskMiddleChars(targetStr)
                            ExerciseItem(
                                id = exId,
                                type = ExerciseType.SPELLING_INPUT,
                                itemId = mistake.itemId,
                                promptMap = UiLanguage.entries.associateWith { ui ->
                                    "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${UiLocalizer.promptCompleteWord(masked, if (matchedWord != null) matchedWord.translation(ui) else transStr, ui)}"
                                },
                                targetText = masked,
                                audioText = audioStr,
                                options = emptyList(),
                                correctAnswer = targetStr,
                                explanationMap = explanationMap,
                                topic = topicVal,
                                cefrLevel = cefrVal,
                                reviewStageKey = stage.key
                            )
                        }
                    }
                    com.example.domain.ReviewStage.DICTATION -> {
                        ExerciseItem(
                            id = exId,
                            type = ExerciseType.DICTATION,
                            itemId = mistake.itemId,
                            promptMap = UiLanguage.entries.associateWith { ui ->
                                "${com.example.domain.ReviewMasteryEngine.stagePrefixBadge(stage, stageIdx, totalStages, ui)}\n${UiLocalizer.promptListenWrite(if (matchedWord != null) matchedWord.translation(ui) else transStr, ui)}"
                            },
                            targetText = "",
                            audioText = audioStr,
                            options = emptyList(),
                            correctAnswer = targetStr,
                            explanationMap = explanationMap,
                            topic = topicVal,
                            cefrLevel = cefrVal,
                            reviewStageKey = stage.key
                        )
                    }
                }
                byRound[stage]?.add(ex)
            }
        }
        return byRound.values.flatten().take(25)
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
