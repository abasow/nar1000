package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AudioSpeechManager
import com.example.data.content.CheckpointInfo
import com.example.data.content.CurriculumCatalog
import com.example.data.content.CurriculumChapter
import com.example.data.content.CurriculumLesson
import com.example.data.content.GrammarAndMediaCatalog
import com.example.data.content.GrammarRuleLesson
import com.example.data.content.MovieSceneItem
import com.example.data.content.SubLessonKind
import com.example.data.content.VideoLessonItem
import com.example.data.local.AssessmentResultEntity
import com.example.data.local.LanguageProgressEntity
import com.example.data.local.SceneWatchEntity
import com.example.data.remote.AdminModuleDoc
import com.example.domain.EwaSceneMatcher
import com.example.domain.MatchedSceneResult
import com.example.i18n.AppStrings
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulSlimProgressBar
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
import com.example.ui.theme.TopicInkDark
import com.example.viewmodel.PracticeAiViewModel
import com.example.viewmodel.RoleplaySummaryUiState
import com.example.viewmodel.RoleplayUiState

private fun levelAccentPair(level: CefrLevel): Pair<Color, Color> = when (level) {
    CefrLevel.A1 -> EmeraldPrimary to EmeraldDark
    CefrLevel.A2 -> SkyAzure to SkyAzureDark
    CefrLevel.B1 -> RoyalPurple to RoyalPurpleDark
    CefrLevel.B2 -> FlameOrange to BerryCoral
    CefrLevel.C1 -> BerryCoral to NightingaleBrown
    CefrLevel.C2 -> AmberGoldDark to NightingaleBrown
}

private fun resolveGrammarRuleForChapter(
    chapter: CurriculumChapter,
    allGrammar: List<GrammarRuleLesson>
): GrammarRuleLesson? {
    // 1. Exact ID match if it exists in the catalog
    chapter.grammarRuleId?.let { gid ->
        allGrammar.firstOrNull { it.id == gid }?.let { return it }
    }
    if (allGrammar.isEmpty()) return null
    val key = "${chapter.topic} ${chapter.title(UiLanguage.AZ)} ${chapter.title(UiLanguage.EN)}".lowercase()
    val levelRules = allGrammar.filter { it.cefrLevel == chapter.cefrLevel }
    val pool = levelRules.ifEmpty { allGrammar }

    // 2. Semantic keyword scoring against candidate rules in the same CEFR level
    val best = pool.maxByOrNull { r ->
        val rText = "${r.title(UiLanguage.AZ)} ${r.title(UiLanguage.EN)} ${r.summary(UiLanguage.AZ)}".lowercase()
        var score = 0
        val checks = listOf(
            "to be" to listOf("to be", "am/is/are", "greet", "country", "national", "introduce", "salam", "ölkə", "milliyyət"),
            "question" to listOf("question", "sual", "how are", "necə", "spell"),
            "there is" to listOf("there is", "home", "room", "house", "city", "direction", "preposition", "yer", "ev", "otaq", "şəhər", "ünvan"),
            "much" to listOf("much", "many", "count", "food", "cafe", "restaurant", "shop", "price", "number", "sayılan", "yemək", "qiymət", "rəqəm", "supermarket"),
            "present" to listOf("verb", "routine", "daily", "language", "habit", "feil", "rutin", "gündəlik", "dil", "article", "artikl", "office", "ofis"),
            "past" to listOf("past", "yesterday", "history", "memory", "childhood", "keçmiş", "dünən", "xatirə", "tarix"),
            "compar" to listOf("compar", "weather", "movie", "film", "future", "plan", "müqayisə", "hava", "gələcək", "arzular"),
            "modal" to listOf("modal", "rule", "health", "advice", "work", "job", "qayda", "məsləhət", "sağlam"),
            "perfect" to listOf("experience", "recent", "təcrübə", "son hadisə"),
            "passive" to listOf("passive", "report", "news", "science", "media", "məchul", "hesabat", "elm"),
            "akkusativ" to listOf("shop", "buy", "order", "cafe", "food", "negat", "inkar", "alış", "sifariş"),
            "trennbar" to listOf("routine", "morning", "phone", "call", "time", "saat", "səhər", "telefon"),
            "dativ" to listOf("direction", "city", "help", "gift", "şəhər", "istiqamət", "yardım")
        )
        checks.forEach { (rHint, kHints) ->
            if (rText.contains(rHint)) {
                kHints.forEach { kh -> if (key.contains(kh)) score += 3 }
            }
        }
        score
    }
    return best
}

private fun subLessonStyle(kind: SubLessonKind): Pair<ImageVector, Color> = when (kind) {
    SubLessonKind.VOCABULARY, SubLessonKind.VOCAB_IN_CONTEXT -> Icons.AutoMirrored.Filled.MenuBook to EmeraldPrimary
    SubLessonKind.GRAMMAR, SubLessonKind.GRAMMAR_PRACTICE -> Icons.Default.School to SkyAzure
    SubLessonKind.LISTENING, SubLessonKind.DIALOGUE -> Icons.Default.Headphones to EmeraldDark
    SubLessonKind.READING -> Icons.AutoMirrored.Filled.MenuBook to SkyAzureDark
    SubLessonKind.PRONUNCIATION, SubLessonKind.SPEAKING_KP -> Icons.Default.RecordVoiceOver to SkyAzureDark
    SubLessonKind.WRITING -> Icons.Default.EditNote to RoyalPurple
    SubLessonKind.AI_CHAT_SI -> Icons.Default.Forum to RoyalPurple
    SubLessonKind.REVIEW, SubLessonKind.FLUENCY -> Icons.Default.AutoAwesome to FlameOrange
    SubLessonKind.CHAPTER_TEST -> Icons.Default.Quiz to AmberGoldDark
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusuuCourseRoadmapView(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    progress: LanguageProgressEntity,
    assessmentResults: List<AssessmentResultEntity> = emptyList(),
    sceneWatchHistory: List<SceneWatchEntity> = emptyList(),
    isGuest: Boolean,
    isOnline: Boolean,
    downloadingLevel: String?,
    downloadedModuleIds: Set<String> = emptySet(),
    adminModules: List<AdminModuleDoc>,
    onStartLesson: (CurriculumLesson) -> Unit,
    onStartChapterTest: (CurriculumChapter, CurriculumLesson) -> Unit,
    onStartChapterAiChat: (CurriculumChapter, CurriculumLesson) -> Unit,
    onStartCheckpoint: (CheckpointInfo) -> Unit = {},
    onStartCefrExam: (CefrLevel) -> Unit,
    onStartGrammarRule: (GrammarRuleLesson) -> Unit,
    onOpenChapterHub: (CurriculumChapter, GrammarRuleLesson?, List<MatchedSceneResult>) -> Unit = { _, _, _ -> },
    onOpenVideo: (VideoLessonItem) -> Unit,
    onOpenMovieScene: (MovieSceneItem, List<MatchedSceneResult>, List<String>, String) -> Unit = { _, _, _, _ -> },
    onDownloadLevel: (CefrLevel) -> Unit,
    onDownloadChapter: (CurriculumChapter) -> Unit = {},
    onGuestRestricted: () -> Unit,
    onLockedClick: () -> Unit
) {
    val allChapters = remember(learningLanguage) { CurriculumCatalog.getChaptersForLanguage(learningLanguage) }
    val allGrammar = remember(learningLanguage) { GrammarAndMediaCatalog.grammarForLanguage(learningLanguage) }
    val assessmentById = remember(assessmentResults) { assessmentResults.associateBy { it.id } }

    val completedIds = remember(progress.completedLessonIdsCsv) {
        progress.completedLessonIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    val passedExams = remember(progress.passedExamLevelsCsv) {
        progress.passedExamLevelsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }

    val defaultLevel = remember(learningLanguage, progress.currentLevel) {
        CefrLevel.fromCode(progress.currentLevel)
    }
    var selectedLevel by remember(learningLanguage, defaultLevel) { mutableStateOf(defaultLevel) }

    val levelChapters = remember(allChapters, selectedLevel) {
        allChapters.filter { it.cefrLevel == selectedLevel }
    }
    val completedChaptersCount = remember(levelChapters, completedIds) {
        levelChapters.count { it.isCompleted(completedIds) }
    }
    val frontierChapterIndex = remember(levelChapters, completedIds) {
        val idx = levelChapters.indexOfFirst { !it.isCompleted(completedIds) }
        if (idx == -1) levelChapters.lastIndex.coerceAtLeast(0) else idx
    }

    val expandedMap = remember(learningLanguage, selectedLevel) {
        mutableStateMapOf<String, Boolean>().apply {
            levelChapters.getOrNull(frontierChapterIndex)?.let { put(it.id, true) }
        }
    }

    val levelUnlocked = selectedLevel.index <= progress.highestUnlockedIndex
    val (accentColor, lipColor) = levelAccentPair(selectedLevel)
    val activeAccent = if (levelUnlocked) accentColor else MaterialTheme.colorScheme.outline
    val activeLip = if (levelUnlocked) lipColor else MaterialTheme.colorScheme.outline
    val isThisLevelDownloading = downloadingLevel == "${learningLanguage.code}_${selectedLevel.code}"
    val examPassed = selectedLevel.code in passedExams

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // CEFR Level Selector Strip with Chapter Counts (A1=40, A2=30, B1=30, B2=30, C1=25, C2=20)
        item(key = "cefr_level_strip") {
            LazyRow(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CefrLevel.entries, key = { it.code }) { lvl ->
                    val unlocked = lvl.index <= progress.highestUnlockedIndex
                    val chCount = allChapters.count { it.cefrLevel == lvl }
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = lvl },
                        leadingIcon = if (!unlocked) {
                            {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = strings.lockedLevelHint,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        } else if (lvl.code in passedExams) {
                            {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = strings.completedLabel,
                                    modifier = Modifier.size(15.dp),
                                    tint = EmeraldPrimary
                                )
                            }
                        } else null,
                        label = {
                            val lvlIcon = when (lvl) {
                                CefrLevel.A1 -> "🌱"
                                CefrLevel.A2 -> "🚀"
                                CefrLevel.B1 -> "📚"
                                CefrLevel.B2 -> "⚡"
                                CefrLevel.C1 -> "🔥"
                                CefrLevel.C2 -> "👑"
                            }
                            Text(
                                text = "$lvlIcon ${lvl.code} ($chCount)",
                                fontWeight = FontWeight.ExtraBold
                            )
                        },
                        modifier = Modifier.testTag("roadmap_cefr_chip_${lvl.code}")
                    )
                }
            }
        }

        // Compact Lüğət-style Level Header Row + Slim Amber Progress Bar + Interactive Bülbül Mascot
        item(key = "level_hero_${selectedLevel.code}") {
            val pct = if (levelChapters.isEmpty()) 0f else completedChaptersCount.toFloat() / levelChapters.size.toFloat()
            val mascotEmotion = when (selectedLevel) {
                CefrLevel.A1 -> MascotEmotion.HAPPY_FLAP
                CefrLevel.A2 -> MascotEmotion.EXPLORER
                CefrLevel.B1 -> MascotEmotion.LOADING_READ
                CefrLevel.B2 -> MascotEmotion.SUPERHERO
                CefrLevel.C1 -> MascotEmotion.STREAK
                CefrLevel.C2 -> MascotEmotion.LEVEL_UP
            }
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BulbulMascot(emotion = mascotEmotion, size = 46.dp, showAura = false)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${TopicCatalogMeta.cefrTitleAz(selectedLevel.code)} • ${selectedLevel.code}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${learningLanguage.displayName(uiLanguage)} • $completedChaptersCount/${levelChapters.size} ${strings.chapterWord.lowercase()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    val lvlKey = selectedLevel.code.lowercase()
                    val isLevelDownloaded = ("${learningLanguage.code}_${lvlKey}_grammar" in downloadedModuleIds) &&
                        ("${learningLanguage.code}_${lvlKey}_listening" in downloadedModuleIds)
                    IconButton(
                        onClick = { if (!isThisLevelDownloading) onDownloadLevel(selectedLevel) },
                        modifier = Modifier.testTag("download_level_${selectedLevel.code}")
                    ) {
                        when {
                            isThisLevelDownloading -> CircularProgressIndicator(
                                color = AmberGold,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            isLevelDownloaded -> Icon(
                                Icons.Default.Check,
                                contentDescription = "${selectedLevel.code} yüklənib",
                                tint = EmeraldPrimary
                            )
                            else -> Icon(
                                Icons.Default.Download,
                                contentDescription = "${strings.downloadLevelBtn} ${selectedLevel.code}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${(pct * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BulbulSlimProgressBar(
                        progress = pct,
                        color = AmberGold,
                        height = 5.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (adminModules.isNotEmpty()) {
            item(key = "admin_modules") {
                BulbulCard(
                    modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                    borderColor = SkyAzure
                ) {
                    Text(
                        "Admin Curated Modules",
                        style = MaterialTheme.typography.titleMedium,
                        color = SkyAzure,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    adminModules.forEach { mod ->
                        Text(
                            "• [${mod.cefrLevel}] ${if (uiLanguage == UiLanguage.AZ) mod.titleAz else mod.titleEn}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Compact Pastel Topic-Style Lesson Cards (matching Lüğət layout!)
        items(levelChapters, key = { it.id }) { chapter ->
            val chapterIdx = chapter.chapterNumber - 1
            val prevChapter = if (chapterIdx > 0) levelChapters.getOrNull(chapterIdx - 1) else null
            val prevCompleted = prevChapter == null || prevChapter.isCompleted(completedIds) ||
                (selectedLevel.index < progress.highestUnlockedIndex)
            val chapterUnlocked = levelUnlocked && prevCompleted
            val chapterDone = chapter.isCompleted(completedIds)
            val doneSubCount = chapter.completedSubLessonsCount(completedIds)
            val subProgress = if (chapter.lessons.isEmpty()) 0f else (doneSubCount.toFloat() / chapter.lessons.size.toFloat()).coerceIn(0f, 1f)
            val visual = remember(chapter.id, chapter.topic) {
                TopicCatalogMeta.forChapter(chapter.topic, chapter.title(UiLanguage.AZ))
            }
            val linkedGrammar = remember(chapter.id, chapter.grammarRuleId, chapter.topic, chapter.cefrLevel, allGrammar) {
                resolveGrammarRuleForChapter(chapter, allGrammar)
            }
            val matchedScenes = remember(chapter.id, sceneWatchHistory) {
                EwaSceneMatcher.matchScenesForChapter(chapter, sceneWatchHistory, maxResults = 3)
            }
            val cardBg = if (chapterUnlocked) visual.cardColor else MaterialTheme.colorScheme.surfaceVariant
            val inkColor = if (chapterUnlocked) TopicInkDark else MaterialTheme.colorScheme.onSurfaceVariant

            // Lüğət-style large-icon pastel card — tap directly launches İnteraktiv Hub!
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cardBg,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable {
                        if (chapterUnlocked) {
                            onOpenChapterHub(chapter, linkedGrammar, matchedScenes)
                        } else {
                            onLockedClick()
                        }
                    }
                    .testTag("chapter_card_${chapter.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${chapter.chapterNumber}. ${chapter.title(uiLanguage)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = inkColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Crisp white counter pill (matching Lüğət "0/18 sözlər")
                            Surface(
                                color = if (chapterUnlocked) Color.White.copy(alpha = 0.94f) else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (chapterDone) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = strings.completedLabel,
                                                tint = EmeraldDark,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        } else if (!chapterUnlocked) {
                                            Icon(
                                                Icons.Default.Lock,
                                                contentDescription = strings.lockedLevelHint,
                                                tint = inkColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = when {
                                                chapterDone -> "Hazır"
                                                !chapterUnlocked -> "Kilidli"
                                                else -> "$doneSubCount/${chapter.lessons.size}"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (chapterDone) EmeraldDark else inkColor
                                        )
                                    }
                                    Text(
                                        text = when {
                                            chapterDone -> "tamamlandı"
                                            !chapterUnlocked -> "bölmə"
                                            else -> "dərslər"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (chapterDone) EmeraldDark.copy(alpha = 0.8f) else inkColor.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }

                        if (chapterUnlocked) {
                            val chModId = "${learningLanguage.code}_ch_${chapter.id}"
                            val chDownloaded = chModId in downloadedModuleIds
                            IconButton(
                                onClick = { onDownloadChapter(chapter) },
                                modifier = Modifier.testTag("download_chapter_${chapter.id}")
                            ) {
                                Icon(
                                    imageVector = if (chDownloaded) Icons.Default.Check else Icons.Default.Download,
                                    contentDescription = if (chDownloaded) "Bölmə oflayn yüklənib" else "Bölməni oflayn yüklə",
                                    tint = if (chDownloaded) EmeraldDark else inkColor.copy(alpha = 0.72f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        // Large circular icon badge (matching Lüğət bold visual style)
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    if (chapterUnlocked) Color.White.copy(alpha = 0.35f)
                                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (chapterUnlocked) visual.emoji else "🔒",
                                fontSize = 46.sp
                            )
                        }
                    }

                    BulbulSlimProgressBar(
                        progress = subProgress,
                        color = if (chapterDone) EmeraldDark else inkColor.copy(alpha = 0.75f),
                        trackColor = inkColor.copy(alpha = 0.16f),
                        height = 6.dp
                    )
                }
            }

            // Checkpoint Banner every 5 chapters (Busuu milestone checkpoint)
            if (chapter.chapterNumber % CurriculumCatalog.CHECKPOINT_CHAPTER_INTERVAL == 0) {
                val cpNum = chapter.chapterNumber / CurriculumCatalog.CHECKPOINT_CHAPTER_INTERVAL
                val cpStart = chapter.chapterNumber - CurriculumCatalog.CHECKPOINT_CHAPTER_INTERVAL + 1
                val cpInfo = CheckpointInfo(
                    id = "${learningLanguage.code}_${selectedLevel.code.lowercase()}_cp$cpNum",
                    checkpointNumber = cpNum,
                    startChapter = cpStart,
                    endChapter = chapter.chapterNumber,
                    cefrLevel = selectedLevel
                )
                val cpResult = assessmentById[cpInfo.id]
                val cpPassed = cpResult?.passed == true
                val cpUnlocked = chapterUnlocked && (chapterDone || selectedLevel.index < progress.highestUnlockedIndex)

                Spacer(Modifier.height(8.dp))
                BulbulCard(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .testTag("checkpoint_card_${cpInfo.id}"),
                    borderColor = if (cpPassed) EmeraldPrimary else RoyalPurple,
                    containerColor = if (cpPassed) EmeraldPrimary.copy(alpha = 0.08f) else RoyalPurple.copy(alpha = 0.08f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = if (cpPassed) EmeraldPrimary else RoyalPurple,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (cpPassed) Icons.Default.Check else Icons.Default.Flag,
                                    contentDescription = "Checkpoint $cpNum",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Yoxlama Məntəqəsi $cpNum (${selectedLevel.code} • Bölmə $cpStart–${chapter.chapterNumber})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (cpResult != null) {
                                    "Son nəticə: ${cpResult.scorePercent}% • 12 kompleks sual"
                                } else {
                                    "12 çoxbacarıqlı sual • Zəif mövzuları müəyyənləşdir"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (cpUnlocked) onStartCheckpoint(cpInfo) else onLockedClick()
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (cpPassed) "Təkrarla" else "Başla")
                        }
                    }
                }
            }
        }

        // End-of-Level 50-Question Hard Comprehensive CEFR Advancement Exam
        if (selectedLevel.index < 5) {
            item(key = "exam_cta_${selectedLevel.code}") {
                val nextLevel = CefrLevel.fromIndex(selectedLevel.index + 1)
                val allChaptersDone = levelChapters.isNotEmpty() && completedChaptersCount >= levelChapters.size
                val canTakeExam = levelUnlocked && (allChaptersDone || selectedLevel.index < progress.highestUnlockedIndex)
                BulbulCard(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    borderColor = if (examPassed) EmeraldPrimary else AmberGold,
                    containerColor = if (examPassed) EmeraldPrimary.copy(alpha = 0.08f) else AmberGold.copy(alpha = 0.08f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = if (examPassed) EmeraldPrimary else AmberGold,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = strings.hardCefrExamTitle,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedLevel.code} → ${nextLevel.code} • ${strings.hardCefrExamTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$completedChaptersCount / ${levelChapters.size} ${strings.chapterWord} • ${strings.hardExamPassNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    BulbulTactileButton(
                        text = "${strings.cefrExamBtn} (${selectedLevel.code} → ${nextLevel.code} • 50)",
                        containerColor = if (canTakeExam) AmberGold else MaterialTheme.colorScheme.surfaceVariant,
                        lipColor = if (canTakeExam) AmberGoldDark else MaterialTheme.colorScheme.outline,
                        contentColor = if (canTakeExam) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = {
                            if (canTakeExam) onStartCefrExam(selectedLevel) else onLockedClick()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("cefr_exam_${selectedLevel.code}"),
                        leadingIcon = {
                            if (!canTakeExam) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = strings.lockedLevelHint,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ChapterAiChatOverlay(
    chapter: CurriculumChapter,
    subLesson: CurriculumLesson,
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    aiViewModel: PracticeAiViewModel,
    onCompleted: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val state by aiViewModel.roleplayState.collectAsStateWithLifecycle()
    val summaryState by aiViewModel.roleplaySummaryState.collectAsStateWithLifecycle()
    val speechState by audioManager.speechState.collectAsStateWithLifecycle()
    var messageInput by remember(chapter.id, learningLanguage) { mutableStateOf("") }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            audioManager.startListening(learningLanguage) { spoken ->
                messageInput = spoken
            }
        }
    }

    LaunchedEffect(chapter.id, learningLanguage) {
        aiViewModel.resetRoleplay()
        aiViewModel.startScenario(chapter.aiScenario, learningLanguage)
    }

    val activeState = state as? RoleplayUiState.Active
    val userTurnsCount = activeState?.messages?.count { it.isUser } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("chapter_ai_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = strings.backBtn)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${chapter.cefrLevel.code} • ${strings.chapterWord} ${chapter.chapterNumber} • ${strings.aiChatBadge}",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalPurple,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = subLesson.title(uiLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalPurple.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "+${subLesson.xpReward} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalPurple,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            when (val st = state) {
                RoleplayUiState.Idle, RoleplayUiState.Loading -> {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RoyalPurple)
                    }
                }

                is RoleplayUiState.Active -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(st.messages) { msg ->
                            BulbulCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = if (msg.isUser) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                borderColor = if (msg.isUser) EmeraldPrimary else RoyalPurple.copy(alpha = 0.55f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        msg.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { audioManager.speak(msg.text, learningLanguage, 0.95f) }) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = strings.listenNormal,
                                            tint = EmeraldPrimary
                                        )
                                    }
                                }
                                if (msg.translation.isNotBlank()) {
                                    Text(
                                        msg.translation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (msg.correction.isNotBlank()) {
                                    Text(
                                        "✓ ${msg.correction}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SkyAzure
                                    )
                                }
                                if (msg.feedback.isNotBlank()) {
                                    Text(
                                        "💡 ${msg.feedback}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmberGoldDark
                                    )
                                }
                            }
                        }

                        // Structured Azerbaijani AI Session Summary Card
                        when (val sum = summaryState) {
                            RoleplaySummaryUiState.Idle -> Unit
                            RoleplaySummaryUiState.Loading -> {
                                item(key = "ai_sum_loading") {
                                    BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = RoyalPurple) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = RoyalPurple)
                                            Spacer(Modifier.width(10.dp))
                                            Text("AI söhbət təhlili hazırlanır...")
                                        }
                                    }
                                }
                            }
                            is RoleplaySummaryUiState.Error -> {
                                item(key = "ai_sum_err") {
                                    Text(sum.message, color = BerryCoral, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is RoleplaySummaryUiState.Success -> {
                                item(key = "ai_sum_card") {
                                    BulbulCard(
                                        modifier = Modifier.fillMaxWidth().testTag("ai_chat_summary_card"),
                                        borderColor = EmeraldPrimary,
                                        containerColor = EmeraldPrimary.copy(alpha = 0.08f)
                                    ) {
                                        val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
                                        Text(
                                            text = "${l.aiChatSummaryTitle} (${uiLanguage.code.uppercase()})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EmeraldPrimary
                                        )
                                        if (sum.data.mistakesAz.isNotEmpty()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(l.mistakesAndCorrections, style = MaterialTheme.typography.labelLarge, color = BerryCoral)
                                            sum.data.mistakesAz.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                        }
                                        if (sum.data.newWords.isNotEmpty()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(l.newWordsLabel, style = MaterialTheme.typography.labelLarge, color = SkyAzureDark)
                                            sum.data.newWords.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                        }
                                        if (sum.data.grammarNotesAz.isNotEmpty()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(l.grammarNotes, style = MaterialTheme.typography.labelLarge, color = RoyalPurple)
                                            sum.data.grammarNotesAz.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                        }
                                        if (sum.data.recommendationAz.isNotBlank()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                "${l.recommendationLabel}: ${sum.data.recommendationAz}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = EmeraldDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    st.error?.let { err ->
                        Text(
                            err,
                            color = BerryCoral,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    if (userTurnsCount == 0) {
                        Text(
                            text = strings.aiChatCompleteHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    audioManager.startListening(learningLanguage) { spoken ->
                                        messageInput = spoken
                                    }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.size(48.dp).testTag("chapter_ai_mic_btn")
                        ) {
                            Icon(
                                Icons.Default.Mic,
                                contentDescription = strings.tapToSpeak,
                                tint = if (speechState.isListening) BerryCoral else SkyAzure
                            )
                        }
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            label = {
                                Text(
                                    if (speechState.isListening) strings.listeningInProgress
                                    else strings.sendMessageHint
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("chapter_ai_input")
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                val txt = messageInput.trim()
                                if (txt.isNotEmpty()) {
                                    messageInput = ""
                                    aiViewModel.sendRoleplayMessage(txt, learningLanguage, uiLanguage)
                                }
                            },
                            modifier = Modifier.size(48.dp).testTag("chapter_ai_send_btn")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = strings.sendMessageHint,
                                tint = EmeraldPrimary
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (userTurnsCount >= 1) {
                            OutlinedButton(
                                onClick = { aiViewModel.requestRoleplaySummary(learningLanguage, uiLanguage) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("chapter_ai_summary_btn")
                            ) {
                                Icon(Icons.Default.Summarize, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("AI Hesabat", maxLines = 1)
                            }
                        }
                        BulbulTactileButton(
                            text = strings.completeAiChatBtn,
                            enabled = userTurnsCount >= 1,
                            containerColor = if (userTurnsCount >= 1) RoyalPurple else MaterialTheme.colorScheme.surfaceVariant,
                            lipColor = if (userTurnsCount >= 1) RoyalPurpleDark else MaterialTheme.colorScheme.outline,
                            contentColor = if (userTurnsCount >= 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = onCompleted,
                            modifier = Modifier.weight(1.3f).testTag("chapter_ai_complete_btn")
                        )
                    }
                }
            }
        }
    }
}
