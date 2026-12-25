package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AudioSpeechManager
import com.example.data.content.CurriculumCatalog
import com.example.data.local.CefrWordCount
import com.example.data.local.MemoryRecordEntity
import com.example.data.local.TopicLevelCount
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.i18n.UiLocalizer
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulSlimProgressBar
import com.example.ui.components.BulbulTactileButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.TopicInkDark

/**
 * Pastel Topic Cards ("Sözlər") matching the clean compact reference layout:
 * Vibrant rounded cards with white counter pill ("0/951 sözlər"), slim progress bar,
 * and expandable sub-category CEFR rows that launch the 8-mode "Oyun seç" hub.
 */
@Composable
fun TopicWordsCatalogView(
    learningLanguage: LearningLanguage,
    vocabCount: Int,
    topicLevelCounts: List<TopicLevelCount>,
    levelWordCounts: List<CefrWordCount>,
    memoryRecords: List<MemoryRecordEntity>,
    isInstallingFullVocab: Boolean,
    onInstallAllVocab: () -> Unit,
    onOpenTopicGamePicker: (topicMeta: TopicVisualMeta, cefrFilter: String) -> Unit,
    onSwitchToClassicDictionary: () -> Unit,
    defaultCefrLevel: String = "A1",
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    val safeDefaultLevel = remember(defaultCefrLevel) {
        if (defaultCefrLevel.isBlank()) "A1" else defaultCefrLevel
    }
    var selectedLevel by remember(learningLanguage, safeDefaultLevel) { mutableStateOf(safeDefaultLevel) }
    var expandedTopic by remember(learningLanguage) { mutableStateOf<String?>(null) }
    var showLevelPicker by remember { mutableStateOf(false) }

    val masteredByTopic = remember(memoryRecords) {
        memoryRecords
            .filter { it.strength >= 50 }
            .groupBy { TopicCatalogMeta.canonicalTopicForRaw(it.topic) }
            .mapValues { it.value.size }
    }

    val countsByTopicAndLevel = remember(topicLevelCounts) {
        topicLevelCounts
            .groupBy { TopicCatalogMeta.canonicalTopicForRaw(it.topic) }
            .mapValues { (_, list) ->
                list.groupBy { it.cefrLevel }.mapValues { (_, rows) -> rows.sumOf { it.wordCount } }
            }
    }

    val totalForSelectedLevel = remember(selectedLevel, levelWordCounts, vocabCount) {
        if (selectedLevel == "ALL") vocabCount
        else levelWordCounts.firstOrNull { it.cefrLevel == selectedLevel }?.wordCount ?: 0
    }

    val displayTopics = remember(countsByTopicAndLevel, selectedLevel) {
        val dbKeys = countsByTopicAndLevel.keys.ifEmpty { TopicCatalogMeta.topics.map { it.dbTopic }.toSet() }
        TopicCatalogMeta.topics.filter { it.dbTopic in dbKeys }.ifEmpty {
            dbKeys.sorted().map { TopicCatalogMeta.forTopic(it) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Slim header row: Level selector + search icon to open classic 12,000 word dictionary
        item {
            Column(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showLevelPicker = true }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("vocab_level_selector_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedLevel == "ALL") "${l.allLevels} ($vocabCount ${l.wordSingular})"
                            else "${TopicCatalogMeta.cefrTitle(selectedLevel, uiLanguage)} • $selectedLevel ($totalForSelectedLevel ${l.wordSingular})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = l.selectLevels,
                            tint = AmberGold
                        )
                    }

                    IconButton(
                        onClick = onSwitchToClassicDictionary,
                        modifier = Modifier.testTag("vocab_open_search_btn")
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = l.searchWordsHint,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val overallMastered = masteredByTopic.values.sum()
                val overallRatio = if (vocabCount > 0) overallMastered.toFloat() / vocabCount.toFloat() else 0f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${(overallRatio * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BulbulSlimProgressBar(
                        progress = overallRatio,
                        color = AmberGold,
                        height = 5.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (vocabCount < 11_500) {
                    Spacer(Modifier.height(4.dp))
                    BulbulTactileButton(
                        text = if (isInstallingFullVocab) l.installingFullVocab else l.installFullVocab,
                        enabled = !isInstallingFullVocab,
                        containerColor = SkyAzure,
                        onClick = onInstallAllVocab,
                        modifier = Modifier.fillMaxWidth().testTag("topic_install_full_btn"),
                        leadingIcon = {
                            if (isInstallingFullVocab) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            } else null
                        }
                    )
                }
            }
        }

        // Colorful pastel Topic Cards with expandable CEFR sub-category rows
        items(displayTopics, key = { it.dbTopic }) { meta ->
            val levelMap = countsByTopicAndLevel[meta.dbTopic].orEmpty()
            val topicTotal = if (selectedLevel == "ALL") levelMap.values.sum()
            else levelMap[selectedLevel] ?: 0
            val mastered = masteredByTopic[meta.dbTopic] ?: 0
            val prog = if (topicTotal > 0) (mastered.toFloat() / topicTotal.toFloat()).coerceIn(0f, 1f) else 0f
            val isExpanded = expandedTopic == meta.dbTopic

            Column(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            expandedTopic = if (isExpanded) null else meta.dbTopic
                        }
                        .testTag("topic_card_${meta.dbTopic}"),
                    shape = RoundedCornerShape(22.dp),
                    color = meta.cardColor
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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = meta.title(uiLanguage),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TopicInkDark
                                )
                                // Crisp white counter pill
                                Surface(
                                    color = Color.White.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "$mastered/$topicTotal",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TopicInkDark
                                        )
                                        Text(
                                            text = l.words,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TopicInkDark.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = meta.emoji, fontSize = 48.sp)
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) l.close else l.open,
                                    tint = TopicInkDark.copy(alpha = 0.75f)
                                )
                            }
                        }

                        BulbulSlimProgressBar(
                            progress = prog,
                            color = TopicInkDark.copy(alpha = 0.72f),
                            trackColor = TopicInkDark.copy(alpha = 0.16f),
                            height = 6.dp
                        )
                    }
                }

                // Expandable sub-category rows: level-strict rows first, "Qarışıq" strictly at the very END when viewing all levels
                AnimatedVisibility(visible = isExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (selectedLevel == "ALL") {
                            CefrLevel.entries.forEach { lvl ->
                                val lvlCount = levelMap[lvl.code] ?: 0
                                if (lvlCount > 0) {
                                    SubCategoryRow(
                                        emoji = meta.emoji,
                                        badgeColor = meta.cardColor,
                                        title = "${lvl.code} • ${TopicCatalogMeta.cefrTitle(lvl.code, uiLanguage)}",
                                        subtitle = "$lvlCount ${l.wordSingular} • ${l.learningGames8}",
                                        progress = 0f,
                                        openDesc = l.open,
                                        onClick = { onOpenTopicGamePicker(meta, lvl.code) }
                                    )
                                }
                            }
                            SubCategoryRow(
                                emoji = meta.emoji,
                                badgeColor = meta.cardColor,
                                title = l.allLevelsMixed,
                                subtitle = "$topicTotal ${l.wordSingular} • ${l.learningGames8}",
                                progress = prog,
                                openDesc = l.open,
                                onClick = { onOpenTopicGamePicker(meta, "ALL") }
                            )
                        } else {
                            SubCategoryRow(
                                emoji = meta.emoji,
                                badgeColor = meta.cardColor,
                                title = "$selectedLevel • ${TopicCatalogMeta.cefrTitle(selectedLevel, uiLanguage)}",
                                subtitle = "$topicTotal ${l.wordSingular} • ${l.learningGames8}",
                                progress = prog,
                                openDesc = l.open,
                                onClick = { onOpenTopicGamePicker(meta, selectedLevel) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLevelPicker) {
        AlertDialog(
            onDismissRequest = { showLevelPicker = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(l.selectLevels, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LevelPickerRow(
                        badge = "★",
                        title = l.allLevels,
                        subtitle = "$vocabCount ${l.wordSingular} • ${l.allLevelsOpen}",
                        selected = selectedLevel == "ALL",
                        onClick = {
                            selectedLevel = "ALL"
                            showLevelPicker = false
                        }
                    )
                    CefrLevel.entries.forEach { lvl ->
                        val count = levelWordCounts.firstOrNull { it.cefrLevel == lvl.code }?.wordCount ?: 0
                        val lvlEmoji = when (lvl) {
                            CefrLevel.A1 -> "🌱"
                            CefrLevel.A2 -> "🚀"
                            CefrLevel.B1 -> "📚"
                            CefrLevel.B2 -> "⚡"
                            CefrLevel.C1 -> "🔥"
                            CefrLevel.C2 -> "👑"
                        }
                        LevelPickerRow(
                            badge = lvlEmoji,
                            title = "${TopicCatalogMeta.cefrTitle(lvl.code, uiLanguage)} (${lvl.code})",
                            subtitle = "$count ${l.wordSingular} • ${l.openWordLabel}",
                            selected = selectedLevel == lvl.code,
                            onClick = {
                                selectedLevel = lvl.code
                                showLevelPicker = false
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLevelPicker = false }) { Text(l.close) }
            }
        )
    }
}

@Composable
private fun SubCategoryRow(
    emoji: String,
    badgeColor: Color,
    title: String,
    subtitle: String,
    progress: Float,
    openDesc: String = "Open",
    onClick: () -> Unit
) {
    BulbulCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = badgeColor.copy(alpha = 0.45f),
        containerColor = MaterialTheme.colorScheme.surface,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeColor.copy(alpha = 0.24f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emoji, fontSize = 20.sp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                BulbulSlimProgressBar(progress = progress, color = badgeColor, height = 5.dp)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.PlayArrow, contentDescription = openDesc, tint = AmberGold)
        }
    }
}

@Composable
private fun LevelPickerRow(
    badge: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) AmberGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) AmberGold else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) AmberGold else MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selected) TopicInkDark else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * Compact "Əlifba" tab: clean letter tiles + quick audio + launch 8-mode games for any letter.
 */
@Composable
fun AlphabetTopicsView(
    learningLanguage: LearningLanguage,
    alphabet: List<String>,
    onOpenLetterGamePicker: (letter: String) -> Unit,
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = l.pickLetterHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth()
            )
        }
        items(alphabet.chunked(4)) { rowLetters ->
            Row(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowLetters.forEach { letter ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenLetterGamePicker(letter) }
                            .testTag("alpha_tile_$letter"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberGold
                            )
                            Text(
                                text = l.games8Short,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                repeat(4 - rowLetters.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Compact "Cümlələr" tab: real sentences extracted from all 525 chapters in CurriculumCatalog,
 * grouped by CEFR level & chapter with audio playback and direct 8-mode game launch!
 */
@Composable
fun SentencesCatalogView(
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onOpenSentenceGamePicker: (titleAz: String, level: CefrLevel, items: List<TopicStudyItem>) -> Unit
) {
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    var selectedCefr by remember(learningLanguage) { mutableStateOf(CefrLevel.A1) }
    val chapters = remember(learningLanguage, selectedCefr) {
        CurriculumCatalog.getChaptersForLanguage(learningLanguage)
            .filter { it.cefrLevel == selectedCefr }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            LazyRow(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CefrLevel.entries, key = { it.code }) { lvl ->
                    FilterChip(
                        selected = selectedCefr == lvl,
                        onClick = { selectedCefr = lvl },
                        label = { Text("${lvl.code} • ${TopicCatalogMeta.cefrTitle(lvl.code, uiLanguage)}", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        items(chapters, key = { it.id }) { chapter ->
            val sentenceItems = remember(chapter.id, uiLanguage) {
                chapter.lessons
                    .flatMap { it.exercises }
                    .mapNotNull { ex ->
                        val text = ex.audioText.trim()
                        val trans = ex.explanation(uiLanguage).trim()
                        if (text.length >= 6 && text.contains(" ") && trans.isNotBlank()) {
                            TopicStudyItem(
                                id = "${chapter.id}_${ex.id}",
                                targetText = text,
                                translationAz = trans,
                                cefrLevel = chapter.cefrLevel.code,
                                topic = chapter.topic
                            )
                        } else null
                    }
                    .distinctBy { it.targetText.lowercase() }
                    .take(24)
            }
            if (sentenceItems.isNotEmpty()) {
                val meta = remember(chapter.id, chapter.topic) {
                    TopicCatalogMeta.forChapter(chapter.topic, chapter.title(UiLanguage.AZ))
                }
                Surface(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            onOpenSentenceGamePicker(
                                chapter.title(uiLanguage),
                                chapter.cefrLevel,
                                sentenceItems
                            )
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, meta.cardColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = meta.cardColor,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(meta.emoji, fontSize = 24.sp)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${l.chapter} ${chapter.chapterNumber} • ${chapter.title(uiLanguage)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${sentenceItems.size} ${l.sentenceSingular} • ${l.learningGames8}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold
                            )
                            Text(
                                text = sentenceItems.first().targetText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { audioManager.speak(sentenceItems.first().targetText, learningLanguage, 0.95f) }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = l.listen, tint = EmeraldPrimary)
                        }
                    }
                }
            }
        }
    }
}
