package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.DisposableEffect
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.AudioSpeechManager
import com.example.data.content.CheckpointInfo
import com.example.data.content.CurriculumCatalog
import com.example.data.content.CurriculumChapter
import com.example.data.content.CurriculumLesson
import com.example.data.content.GrammarAndMediaCatalog
import com.example.data.content.GrammarRuleLesson
import com.example.data.content.ListeningLessonItem
import com.example.data.content.MovieSceneCatalog
import com.example.data.content.MovieSceneItem
import com.example.data.content.SceneSourceType
import com.example.data.content.VideoLessonItem
import com.example.data.local.AssessmentResultEntity
import com.example.data.local.LanguageProgressEntity
import com.example.data.local.LocalAppPrefs
import com.example.data.local.SceneWatchEntity
import com.example.data.remote.AdminModuleDoc
import com.example.data.remote.AdminVideoDoc
import com.example.domain.EwaSceneMatcher
import com.example.domain.MatchedSceneResult
import com.example.i18n.AppStrings
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.MascotEmotion
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.NightingaleBrown
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import kotlin.math.sin

@Composable
fun LearnTopHeaderHud(
    prefs: LocalAppPrefs,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    onSwitchLearningLang: (LearningLanguage) -> Unit,
    onSwitchUiLang: (UiLanguage) -> Unit,
    onOpenOfflineManager: () -> Unit,
    onOpenCoursesHub: () -> Unit = {}
) {
    var showUiMenu by remember { mutableStateOf(false) }

    val learnFlag = when (learningLanguage) {
        LearningLanguage.EN -> "🇬🇧"
        LearningLanguage.DE -> "🇩🇪"
        LearningLanguage.RU -> "🇷🇺"
        LearningLanguage.TR -> "🇹🇷"
        LearningLanguage.ES -> "🇪🇸"
        LearningLanguage.IT -> "🇮🇹"
        LearningLanguage.EL -> "🇬🇷"
        LearningLanguage.FR -> "🇫🇷"
        LearningLanguage.AR -> "🇸🇦"
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Sleek course switcher pill with subtle accent ring & chevron
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenCoursesHub)
                        .testTag("hud_learning_lang_picker")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = learnFlag, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = learningLanguage.code.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Tinted Streak & XP stat pills
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = FlameOrange.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = FlameOrange,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                "${prefs.streak}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AmberGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.34f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = "XP",
                                tint = AmberGoldDark,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                "${prefs.totalXp}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Neat tonal icon actions (full 48dp accessible touch targets)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(
                            onClick = { showUiMenu = true },
                            modifier = Modifier.testTag("hud_ui_lang_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = uiLanguage.code.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        DropdownMenu(expanded = showUiMenu, onDismissRequest = { showUiMenu = false }) {
                            UiLanguage.entries.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text("${u.flagEmoji} ${u.nativeName} (${u.code.uppercase()})") },
                                    onClick = {
                                        showUiMenu = false
                                        onSwitchUiLang(u)
                                    }
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onOpenOfflineManager,
                        modifier = Modifier.testTag("hud_offline_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Download,
                                    contentDescription = "Offline Modules",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(
                thickness = 0.6.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
            )
        }
    }
}

@Composable
fun LearnTabScreen(
    strings: AppStrings,
    prefs: LocalAppPrefs,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    progress: LanguageProgressEntity,
    isGuest: Boolean,
    isOnline: Boolean,
    downloadingLevel: String?,
    adminModules: List<AdminModuleDoc>,
    adminVideos: List<AdminVideoDoc>,
    assessmentResults: List<AssessmentResultEntity> = emptyList(),
    sceneWatchHistory: List<SceneWatchEntity> = emptyList(),
    audioManager: AudioSpeechManager,
    onStartLesson: (CurriculumLesson) -> Unit,
    onStartChapterTest: (CurriculumChapter, CurriculumLesson) -> Unit,
    onStartChapterAiChat: (CurriculumChapter, CurriculumLesson) -> Unit,
    onStartCheckpoint: (CheckpointInfo) -> Unit = {},
    onStartCefrExam: (CefrLevel) -> Unit,
    onStartGrammarDrill: (GrammarRuleLesson) -> Unit,
    onOpenChapterHub: (CurriculumChapter, GrammarRuleLesson?, List<MatchedSceneResult>) -> Unit = { _, _, _ -> },
    onOpenLetterGamePicker: (letter: String) -> Unit = {},
    onStartPostVideoQuiz: (VideoLessonItem) -> Unit,
    onOpenMovieScene: (MovieSceneItem, List<MatchedSceneResult>, List<String>, String) -> Unit = { _, _, _, _ -> },
    onStartListeningQuiz: (ListeningLessonItem) -> Unit,
    onDownloadLevel: (CefrLevel) -> Unit,
    onDownloadChapter: (CurriculumChapter) -> Unit = {},
    downloadedModuleIds: Set<String> = emptySet(),
    onRequireSignIn: (Activity) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableIntStateOf(1) } // Default to Dərslər with Əlifba right at left!
    var activeVideo by remember(learningLanguage) { mutableStateOf<VideoLessonItem?>(null) }
    var showGuestGateDialog by remember { mutableStateOf(false) }

    val currentVideo = activeVideo
    if (currentVideo != null) {
        VideoPlayerOverlay(
            video = currentVideo,
            strings = strings,
            uiLanguage = uiLanguage,
            learningLanguage = learningLanguage,
            isOnline = isOnline,
            audioManager = audioManager,
            onTakeVideoQuiz = {
                activeVideo = null
                onStartPostVideoQuiz(currentVideo)
            },
            onClose = { activeVideo = null }
        )
        return
    }

    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
    val subTabs = listOf(
        l.alphabet to Icons.Default.TextFields,
        strings.learningPathTitle to Icons.Default.School,
        strings.grammarTab to Icons.AutoMirrored.Filled.MenuBook
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedSubTab.coerceIn(0, 2),
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = AmberGold,
            indicator = { tabPositions ->
                val idx = selectedSubTab.coerceIn(0, tabPositions.lastIndex)
                if (idx in tabPositions.indices) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[idx]),
                        height = 3.dp,
                        color = AmberGold
                    )
                }
            }
        ) {
            subTabs.forEachIndexed { idx, (label, icon) ->
                val isSelected = selectedSubTab == idx
                Tab(
                    selected = isSelected,
                    onClick = { selectedSubTab = idx },
                    selectedContentColor = MaterialTheme.colorScheme.onBackground,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = label,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    },
                    modifier = Modifier.testTag("learn_subtab_$idx")
                )
            }
        }

        when (selectedSubTab) {
            0 -> AlphabetAndRulesTabView(
                learningLanguage = learningLanguage,
                audioManager = audioManager,
                onOpenLetterGamePicker = onOpenLetterGamePicker,
                uiLanguage = uiLanguage
            )
            1 -> BusuuCourseRoadmapView(
                strings = strings,
                uiLanguage = uiLanguage,
                learningLanguage = learningLanguage,
                progress = progress,
                isGuest = isGuest,
                isOnline = isOnline,
                downloadingLevel = downloadingLevel,
                adminModules = adminModules.filter { it.language == learningLanguage.code },
                assessmentResults = assessmentResults,
                sceneWatchHistory = sceneWatchHistory,
                onStartLesson = onStartLesson,
                onStartChapterTest = onStartChapterTest,
                onStartChapterAiChat = onStartChapterAiChat,
                onStartCheckpoint = onStartCheckpoint,
                onStartCefrExam = onStartCefrExam,
                onStartGrammarRule = onStartGrammarDrill,
                onOpenChapterHub = onOpenChapterHub,
                onOpenVideo = { vid ->
                    if (isOnline) activeVideo = vid else onShowToast(strings.videoOnlineOnlyMsg)
                },
                onOpenMovieScene = onOpenMovieScene,
                onDownloadLevel = onDownloadLevel,
                onDownloadChapter = onDownloadChapter,
                downloadedModuleIds = downloadedModuleIds,
                onGuestRestricted = { showGuestGateDialog = true },
                onLockedClick = { onShowToast(strings.lockedLevelHint) }
            )
            else -> GrammarListView(
                strings = strings,
                uiLanguage = uiLanguage,
                learningLanguage = learningLanguage,
                isGuest = isGuest,
                audioManager = audioManager,
                onStartDrill = onStartGrammarDrill,
                onGuestRestricted = { showGuestGateDialog = true }
            )
        }
    }

    if (showGuestGateDialog) {
        AlertDialog(
            onDismissRequest = { showGuestGateDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BulbulMascot(emotion = MascotEmotion.IDLE, size = 54.dp, showAura = false)
                    Spacer(Modifier.width(10.dp))
                    Text(strings.guestGateTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            text = { Text(strings.guestGateBody, style = MaterialTheme.typography.bodyMedium) },
            dismissButton = {
                TextButton(onClick = { showGuestGateDialog = false }) {
                    Text(strings.cancelBtn)
                }
            },
            confirmButton = {
                BulbulTactileButton(
                    text = strings.signInWithGoogle,
                    onClick = {
                        showGuestGateDialog = false
                        (context as? Activity)?.let(onRequireSignIn)
                    },
                    modifier = Modifier.testTag("guest_gate_signin_btn")
                )
            }
        )
    }
}



private fun unitColorPair(level: CefrLevel): Pair<Color, Color> = when (level) {
    CefrLevel.A1 -> EmeraldPrimary to EmeraldDark
    CefrLevel.A2 -> SkyAzure to SkyAzureDark
    CefrLevel.B1 -> RoyalPurple to RoyalPurpleDark
    CefrLevel.B2 -> FlameOrange to BerryCoral
    CefrLevel.C1 -> BerryCoral to NightingaleBrown
    CefrLevel.C2 -> AmberGoldDark to NightingaleBrown
}

@Composable
private fun CefrFilterStrip(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    selectedCefr: String,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = EmeraldPrimary.copy(alpha = 0.12f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "${learningLanguage.code.uppercase()} • ${learningLanguage.displayName(uiLanguage)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCefr == "ALL",
                    onClick = { onSelect("ALL") },
                    label = { Text(strings.allLevels) }
                )
            }
            items(CefrLevel.entries) { lvl ->
                FilterChip(
                    selected = selectedCefr == lvl.code,
                    onClick = { onSelect(lvl.code) },
                    label = { Text(lvl.code) }
                )
            }
        }
    }
}

@Composable
private fun GrammarListView(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    isGuest: Boolean,
    audioManager: AudioSpeechManager,
    onStartDrill: (GrammarRuleLesson) -> Unit,
    onGuestRestricted: () -> Unit
) {
    var selectedCefr by remember(learningLanguage) { mutableStateOf("ALL") }
    val allRules = remember(learningLanguage) { GrammarAndMediaCatalog.grammarForLanguage(learningLanguage) }
    val filteredRules = remember(allRules, selectedCefr) {
        if (selectedCefr == "ALL") allRules else allRules.filter { it.cefrLevel.code == selectedCefr }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CefrFilterStrip(
                strings = strings,
                uiLanguage = uiLanguage,
                learningLanguage = learningLanguage,
                selectedCefr = selectedCefr,
                onSelect = { selectedCefr = it }
            )
        }

        itemsIndexed(filteredRules, key = { _, r -> r.id }) { idx, rule ->
            val guestLocked = false
            BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = unitColorPair(rule.cefrLevel).first.copy(alpha = 0.20f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = rule.title(uiLanguage),
                                tint = unitColorPair(rule.cefrLevel).first,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            rule.cefrLevel.code,
                            style = MaterialTheme.typography.labelSmall,
                            color = unitColorPair(rule.cefrLevel).first,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(rule.title(uiLanguage), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(rule.summary(uiLanguage), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = SkyAzure.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = rule.formula,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(10.dp),
                        color = SkyAzureDark,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (rule.breakdownTable.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            rule.breakdownTable.forEach { (left, right) ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(left, style = MaterialTheme.typography.labelMedium, color = unitColorPair(rule.cefrLevel).second, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(0.38f))
                                    Text(right, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.62f))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                rule.examples.forEach { (exText, exTrans) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { audioManager.speak(exText, learningLanguage, 0.9f) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(exText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(exTrans, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                BulbulTactileButton(
                    text = "${strings.grammarPracticeBtn} (${rule.drills.size})",
                    containerColor = if (guestLocked) MaterialTheme.colorScheme.surfaceVariant else SkyAzure,
                    lipColor = if (guestLocked) MaterialTheme.colorScheme.outline else SkyAzureDark,
                    contentColor = if (guestLocked) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    onClick = { if (guestLocked) onGuestRestricted() else onStartDrill(rule) },
                    modifier = Modifier.fillMaxWidth().testTag("grammar_drill_${rule.id}"),
                    leadingIcon = if (guestLocked) {
                        { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else null
                )
            }
        }
    }
}

@Composable
private fun VideoListView(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    progress: LanguageProgressEntity,
    sceneWatchHistory: List<SceneWatchEntity>,
    isOnline: Boolean,
    adminVideos: List<AdminVideoDoc>,
    onSelectMovieScene: (MovieSceneItem, List<MatchedSceneResult>, List<String>, String) -> Unit,
    onSelectVideo: (VideoLessonItem) -> Unit
) {
    var selectedCefr by remember(learningLanguage) { mutableStateOf("ALL") }
    var selectedSource by remember(learningLanguage) { mutableStateOf<SceneSourceType?>(null) }

    val allScenes = remember(learningLanguage) { MovieSceneCatalog.scenesForLanguage(learningLanguage) }
    val watchBySceneId = remember(sceneWatchHistory) { sceneWatchHistory.associateBy { it.sceneId } }

    // Find user's current active chapter so we auto-recommend matching scenes right at the top
    val activeChapter = remember(learningLanguage, progress.currentLevel, progress.completedLessonIdsCsv) {
        val completedIds = progress.completedLessonIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
        val level = CefrLevel.fromCode(progress.currentLevel)
        val chapters = CurriculumCatalog.getChaptersForLanguage(learningLanguage).filter { it.cefrLevel == level }
        chapters.firstOrNull { !it.isCompleted(completedIds) } ?: chapters.firstOrNull()
    }
    val recommendedForLesson = remember(activeChapter, sceneWatchHistory) {
        activeChapter?.let { EwaSceneMatcher.matchScenesForChapter(it, sceneWatchHistory, maxResults = 3) }.orEmpty()
    }

    val filteredScenes = remember(allScenes, selectedCefr, selectedSource) {
        allScenes.filter { scene ->
            (selectedCefr == "ALL" || scene.cefrLevel.code == selectedCefr) &&
                (selectedSource == null || scene.sourceType == selectedSource)
        }
    }

    val builtIn = remember(learningLanguage) { GrammarAndMediaCatalog.videosForLanguage(learningLanguage) }
    val extraAdminVideos = remember(builtIn, adminVideos) {
        adminVideos.map { av ->
            VideoLessonItem(
                id = av.videoId,
                language = learningLanguage,
                cefrLevel = CefrLevel.fromCode(av.cefrLevel),
                title = av.title,
                youtubeId = av.youtubeId,
                topic = av.topic,
                cues = builtIn.firstOrNull()?.cues.orEmpty(),
                pronunciationFocus = builtIn.firstOrNull()?.pronunciationFocus.orEmpty(),
                quiz = builtIn.firstOrNull()?.quiz.orEmpty()
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isOnline) {
            item {
                BulbulCard(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    borderColor = BerryCoral,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BulbulMascot(emotion = MascotEmotion.THINKING, size = 56.dp, showAura = false)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudOff, null, tint = BerryCoral, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Oflayn Rejim", style = MaterialTheme.typography.titleSmall, color = BerryCoral, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "Video axını internet tələb edir, amma səhnə dialoqlarını təbii səslə dinləyib 7 tapşırığı oflayn işləyə bilərsiniz.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // Auto-Matched Spotlight for User's Current Chapter
        if (activeChapter != null && recommendedForLesson.isNotEmpty()) {
            item(key = "ewa_recommended_header") {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
                    Text(
                        text = "${l.matchingMovieScenes} (${activeChapter.cefrLevel.code} • ${l.chapter} ${activeChapter.chapterNumber})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldPrimary
                    )
                    recommendedForLesson.forEach { match ->
                        val sc = match.scene
                        BulbulCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("video_tab_rec_${sc.id}"),
                            borderColor = EmeraldPrimary.copy(alpha = 0.55f),
                            containerColor = EmeraldPrimary.copy(alpha = 0.06f),
                            onClick = {
                                onSelectMovieScene(sc, recommendedForLesson, match.matchedWords, activeChapter.id)
                            }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = EmeraldPrimary.copy(alpha = 0.16f),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.VideoLibrary, null, tint = EmeraldPrimary)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${sc.cefrLevel.code} • ${sc.titleAz}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${sc.sourceTitle} • ${com.example.i18n.UiLocalizer.sceneSourceLabel(sc.sourceType.name, uiLanguage)} • ${sc.durationSec}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (match.matchedWords.isNotEmpty()) {
                                        Text(
                                            text = "${l.matchedWordsLabel}: ${match.matchedWords.joinToString(" • ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldDark,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Icon(Icons.Default.PlayArrow, contentDescription = l.openScene, tint = EmeraldPrimary)
                            }
                        }
                    }
                }
            }
        }

        item {
            CefrFilterStrip(
                strings = strings,
                uiLanguage = uiLanguage,
                learningLanguage = learningLanguage,
                selectedCefr = selectedCefr,
                onSelect = { selectedCefr = it }
            )
        }

        item {
            val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
            LazyRow(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedSource == null,
                        onClick = { selectedSource = null },
                        label = { Text(l.all) }
                    )
                }
                items(SceneSourceType.entries) { st ->
                    FilterChip(
                        selected = selectedSource == st,
                        onClick = { selectedSource = st },
                        label = { Text(com.example.i18n.UiLocalizer.sceneSourceLabel(st.name, uiLanguage)) }
                    )
                }
            }
        }

        itemsIndexed(filteredScenes, key = { _, s -> s.id }) { _, scene ->
            val watch = watchBySceneId[scene.id]
            val badgeColor = unitColorPair(scene.cefrLevel).first
            val sameLevelAlternatives = filteredScenes
                .filter { it.cefrLevel == scene.cefrLevel }
                .map { s ->
                    val w = watchBySceneId[s.id]
                    MatchedSceneResult(
                        scene = s,
                        matchedWords = emptyList(),
                        score = 50,
                        watchCount = w?.watchCount ?: 0,
                        tasksCompleted = w?.tasksCompleted == true
                    )
                }

            BulbulCard(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .testTag("ewa_catalog_scene_${scene.id}"),
                onClick = {
                    onSelectMovieScene(scene, sameLevelAlternatives, emptyList(), "")
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = badgeColor.copy(alpha = 0.16f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (watch?.tasksCompleted == true) Icons.Default.CheckCircle else Icons.Default.VideoLibrary,
                                contentDescription = null,
                                tint = if (watch?.tasksCompleted == true) EmeraldPrimary else badgeColor
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${scene.cefrLevel.code} • ${scene.titleAz}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${scene.sourceTitle} • ${com.example.i18n.UiLocalizer.sceneSourceLabel(scene.sourceType.name, uiLanguage)} • ${com.example.i18n.UiLocalizer.sceneSpeedLabel(scene.speechSpeed.name, uiLanguage)} • ${scene.durationSec}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = scene.targetExpressions.take(4).joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyAzureDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = com.example.i18n.UiLocalizer.labels(uiLanguage).watch,
                        tint = EmeraldPrimary
                    )
                }
            }
        }

        if (extraAdminVideos.isNotEmpty()) {
            itemsIndexed(extraAdminVideos, key = { _, v -> "admin_${v.id}" }) { _, vid ->
                val badgeColor = unitColorPair(vid.cefrLevel).first
                BulbulCard(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    onClick = { onSelectVideo(vid) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = badgeColor.copy(alpha = 0.16f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.VideoLibrary, null, tint = badgeColor)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${vid.cefrLevel.code} • ${vid.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(vid.topic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = EmeraldPrimary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoPlayerOverlay(
    video: VideoLessonItem,
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    isOnline: Boolean,
    audioManager: AudioSpeechManager,
    onTakeVideoQuiz: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val context = LocalContext.current
    var activeCue by remember(video.id) { mutableStateOf(video.cues.firstOrNull()) }
    var loadedVideoId by remember { mutableStateOf("") }
    var videoWebViewRef by remember { mutableStateOf<WebView?>(null) }
    val appRefererUrl = remember { "https://${context.packageName}/" }

    DisposableEffect(Unit) {
        onDispose {
            audioManager.stopSpeaking()
            videoWebViewRef?.apply {
                stopLoading()
                onPause()
                destroy()
            }
            videoWebViewRef = null
        }
    }

    val embedHtml = remember(video.youtubeId) {
        """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <meta name="referrer" content="strict-origin-when-cross-origin">
        <style>
          html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000000; overflow: hidden; }
          iframe { width: 100%; height: 100%; border: 0; }
        </style>
        </head>
        <body>
          <iframe
            src="https://www.youtube.com/embed/${video.youtubeId}?playsinline=1&rel=0&modestbranding=1&enablejsapi=1"
            referrerpolicy="strict-origin-when-cross-origin"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
            allowfullscreen>
          </iframe>
        </body>
        </html>
        """.trimIndent()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = strings.backBtn) }
                Text("${video.cefrLevel.code} • ${video.title}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))

            if (video.youtubeId.isBlank()) {
                BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = SkyAzure.copy(alpha = 0.6f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.GraphicEq, contentDescription = null, tint = SkyAzure)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = when (uiLanguage) {
                                    UiLanguage.AZ -> "İnteraktiv audio dərs (Edge TTS)"
                                    UiLanguage.EN -> "Interactive audio lesson (Edge TTS)"
                                    UiLanguage.RU -> "Интерактивный аудиоурок (Edge TTS)"
                                    UiLanguage.DE -> "Interaktive Audiolektion (Edge TTS)"
                                    UiLanguage.TR -> "Etkileşimli sesli ders (Edge TTS)"
                                    UiLanguage.FR -> "Leçon audio interactive (Edge TTS)"
                                    UiLanguage.ES -> "Lección de audio interactiva (Edge TTS)"
                                    UiLanguage.IT -> "Lezione audio interattiva (Edge TTS)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = when (uiLanguage) {
                                UiLanguage.AZ -> "Cümlələri normal və ya yavaş sürətlə dinləyin, sonra aşağıdakı tapşırığı tamamlayın."
                                UiLanguage.EN -> "Listen at normal or slow speed, then complete the exercise below."
                                UiLanguage.RU -> "Слушайте фразы в обычном или медленном темпе, затем выполните задание ниже."
                                UiLanguage.DE -> "Höre die Sätze normal oder langsam an und löse anschließend die Aufgabe unten."
                                UiLanguage.TR -> "Cümleleri normal veya yavaş hızda dinleyin, ardından aşağıdaki alıştırmayı tamamlayın."
                                UiLanguage.FR -> "Écoutez les phrases à vitesse normale ou lente, puis faites l'exercice ci-dessous."
                                UiLanguage.ES -> "Escucha las frases a velocidad normal o lenta y luego completa el ejercicio de abajo."
                                UiLanguage.IT -> "Ascolta le frasi a velocità normale o lenta, poi completa l'esercizio qui sotto."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = {
                                    val combined = video.cues.joinToString(". ") { it.text }
                                    audioManager.speak(combined, learningLanguage, 0.72f)
                                },
                                label = { Text("0.7x") },
                                leadingIcon = { Icon(Icons.Default.SlowMotionVideo, null, Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
            } else if (!isOnline) {
                BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = BerryCoral) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudOff, null, tint = BerryCoral)
                        Spacer(Modifier.width(10.dp))
                        Text(strings.videoOnlineOnlyMsg, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                // App-Package Referer BaseURL fixes YouTube Error 153 inside Android WebView
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp)),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            webViewClient = WebViewClient()
                            webChromeClient = WebChromeClient()
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            loadedVideoId = video.youtubeId
                            loadDataWithBaseURL(
                                appRefererUrl,
                                embedHtml,
                                "text/html",
                                "utf-8",
                                null
                            )
                            videoWebViewRef = this
                        }
                    },
                    update = { wv ->
                        videoWebViewRef = wv
                        if (loadedVideoId != video.youtubeId) {
                            loadedVideoId = video.youtubeId
                            wv.loadDataWithBaseURL(
                                appRefererUrl,
                                embedHtml,
                                "text/html",
                                "utf-8",
                                null
                            )
                        }
                    }
                )
            }

            Spacer(Modifier.height(10.dp))
            BulbulTactileButton(
                text = strings.playDialogueAudioBtn,
                containerColor = SkyAzure,
                lipColor = SkyAzureDark,
                onClick = {
                    val combinedSpeech = video.cues.joinToString(". ") { it.text }
                    audioManager.speak(combinedSpeech, learningLanguage, 0.9f)
                },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White) }
            )

            // Ewa-Style Pronunciation Focus Cards
            if (video.pronunciationFocus.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RecordVoiceOver, null, tint = RoyalPurple, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.pronunciationFocusLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                video.pronunciationFocus.forEach { pf ->
                    BulbulCard(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        borderColor = RoyalPurple.copy(alpha = 0.45f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pf.phrase, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                Text(pf.ipa, style = MaterialTheme.typography.labelLarge, color = SkyAzureDark)
                            }
                            AssistChip(
                                onClick = { audioManager.speak(pf.phrase, learningLanguage, 0.65f) },
                                label = { Text("0.7x") },
                                leadingIcon = { Icon(Icons.Default.SlowMotionVideo, null, Modifier.size(16.dp)) }
                            )
                            Spacer(Modifier.width(6.dp))
                            IconButton(onClick = { audioManager.speak(pf.phrase, learningLanguage, 1.0f) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = strings.listenNormal, tint = EmeraldPrimary)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(pf.tip(uiLanguage), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("İnteraktiv alt yazılar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))

            video.cues.forEach { cue ->
                val isSelected = activeCue == cue
                BulbulCard(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    borderColor = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outline,
                    onClick = {
                        activeCue = cue
                        audioManager.speak(cue.text, learningLanguage, 0.9f)
                    }
                ) {
                    Text("[0:${String.format(Locale.US, "%02d", cue.startSec)}] ${cue.text}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(cue.translation(uiLanguage), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (isSelected) {
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            cue.text.split(Regex("\\s+")).forEach { token ->
                                AssistChip(
                                    onClick = { audioManager.speak(token.trim('.', ',', '?', '!'), learningLanguage, 0.75f) },
                                    label = { Text(token, style = MaterialTheme.typography.labelMedium) }
                                )
                            }
                        }
                    }
                }
            }

            if (video.quiz.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                BulbulTactileButton(
                    text = strings.quizzesTitle,
                    onClick = onTakeVideoQuiz,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Quiz, null, tint = Color.White) }
                )
            }
        }
    }
}

@Composable
private fun ListeningListView(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    isGuest: Boolean,
    audioManager: AudioSpeechManager,
    onStartListeningQuiz: (ListeningLessonItem) -> Unit,
    onGuestRestricted: () -> Unit,
    onShowToast: (String) -> Unit
) {
    var selectedCefr by remember(learningLanguage) { mutableStateOf("ALL") }
    val allLessons = remember(learningLanguage) { GrammarAndMediaCatalog.listeningForLanguage(learningLanguage) }
    val filteredLessons = remember(allLessons, selectedCefr) {
        if (selectedCefr == "ALL") allLessons else allLessons.filter { it.cefrLevel.code == selectedCefr }
    }

    // State maps keyed per lesson ID so typing in one dictation box never bleeds into another
    val dictationInputs = remember(learningLanguage) { mutableStateMapOf<String, String>() }
    val dictationCheckedMap = remember(learningLanguage) { mutableStateMapOf<String, Boolean>() }
    val transcriptVisibleMap = remember(learningLanguage) { mutableStateMapOf<String, Boolean>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CefrFilterStrip(
                strings = strings,
                uiLanguage = uiLanguage,
                learningLanguage = learningLanguage,
                selectedCefr = selectedCefr,
                onSelect = { selectedCefr = it }
            )
        }

        itemsIndexed(filteredLessons, key = { _, item -> item.id }) { idx, item ->
            val guestLocked = false
            val inputVal = dictationInputs[item.id] ?: ""
            val isChecked = dictationCheckedMap[item.id] ?: false
            val showTranscript = transcriptVisibleMap[item.id] ?: false
            val levelColor = unitColorPair(item.cefrLevel).first

            BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = levelColor.copy(alpha = 0.20f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Headphones,
                                contentDescription = item.title,
                                tint = levelColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.cefrLevel.code,
                            style = MaterialTheme.typography.labelSmall,
                            color = levelColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {
                            if (guestLocked) onGuestRestricted()
                            else audioManager.speak(item.audioScript, learningLanguage, 1.0f)
                        },
                        label = { Text("1.0x ${strings.listenNormal}") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(16.dp)) }
                    )
                    AssistChip(
                        onClick = {
                            if (guestLocked) onGuestRestricted()
                            else audioManager.speak(item.audioScript, learningLanguage, 0.7f)
                        },
                        label = { Text("0.7x ${strings.listenSlow}") },
                        leadingIcon = { Icon(Icons.Default.SlowMotionVideo, null, Modifier.size(16.dp)) }
                    )
                    AssistChip(
                        onClick = {
                            if (guestLocked) onGuestRestricted()
                            else transcriptVisibleMap[item.id] = !showTranscript
                        },
                        label = { Text(if (showTranscript) strings.hideTranscriptBtn else strings.showTranscriptBtn) },
                        leadingIcon = { Icon(Icons.Default.Subtitles, null, Modifier.size(16.dp)) }
                    )
                }

                AnimatedVisibility(visible = showTranscript && !guestLocked) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text(
                            text = item.audioScript,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("${strings.dictationSection}: \"${item.dictationPhrase.take(4)}...\"", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = inputVal,
                    onValueChange = {
                        dictationInputs[item.id] = it
                        dictationCheckedMap[item.id] = false
                    },
                    enabled = !guestLocked,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    ),
                    label = { Text(strings.dictationSection) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            if (guestLocked) onGuestRestricted()
                            else audioManager.speak(item.dictationPhrase, learningLanguage, 0.72f)
                        },
                        label = { Text(strings.listenSlow) }
                    )
                    FilterChip(
                        selected = isChecked,
                        onClick = {
                            if (guestLocked) {
                                onGuestRestricted()
                            } else {
                                dictationCheckedMap[item.id] = true
                                val ok = inputVal.trim().equals(item.dictationPhrase.trim(), ignoreCase = true)
                                onShowToast(if (ok) strings.mascotCorrect else "${strings.mascotWrong} (${item.dictationPhrase})")
                            }
                        },
                        label = { Text(strings.checkAnswer) }
                    )
                }
                Spacer(Modifier.height(10.dp))
                BulbulTactileButton(
                    text = strings.startLesson,
                    containerColor = if (guestLocked) MaterialTheme.colorScheme.surfaceVariant else EmeraldPrimary,
                    lipColor = if (guestLocked) MaterialTheme.colorScheme.outline else EmeraldDark,
                    contentColor = if (guestLocked) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    onClick = { if (guestLocked) onGuestRestricted() else onStartListeningQuiz(item) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = if (guestLocked) {
                        { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else null
                )
            }
        }
    }
}
