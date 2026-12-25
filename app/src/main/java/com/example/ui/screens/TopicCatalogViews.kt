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
    onOpenSubCategoryGamePicker: (sub: VocabSubCategoryUi, group: VocabCategoryGroupUi) -> Unit = { _, _ -> },
    onSwitchToClassicDictionary: () -> Unit,
    defaultCefrLevel: String = "A1",
    uiLanguage: UiLanguage = UiLanguage.AZ
) {
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    val safeDefaultLevel = remember(defaultCefrLevel) {
        if (defaultCefrLevel.isBlank()) "A1" else defaultCefrLevel
    }
    var selectedLevel by remember(learningLanguage, safeDefaultLevel) { mutableStateOf(safeDefaultLevel) }
    var showLevelPicker by remember { mutableStateOf(false) }
    var showFullTopicPacks by remember { mutableStateOf(false) }
    // Keep the first two beginner categories expanded by default so users immediately see crisp subcategories
    var expandedCategories by remember(learningLanguage, selectedLevel) {
        mutableStateOf(setOf("people_family", "greetings_comm", "food_drinks"))
    }

    val categories = remember(learningLanguage, uiLanguage, selectedLevel) {
        VocabSubCategoryCatalog.buildCategories(
            learningLanguage = learningLanguage,
            uiLanguage = uiLanguage,
            selectedCefr = selectedLevel
        )
    }

    val masteredTargets = remember(memoryRecords) {
        memoryRecords
            .filter { it.strength >= 50 }
            .map { it.displayTitle.trim().lowercase() }
            .toSet()
    }

    val totalCuratedWords = remember(categories) { categories.sumOf { it.totalWords } }
    val totalCuratedMastered = remember(categories, masteredTargets) {
        categories.sumOf { cat ->
            cat.subCategories.sumOf { sub -> sub.words.count { it.targetText.trim().lowercase() in masteredTargets } }
        }
    }

    val countsByTopicAndLevel = remember(topicLevelCounts) {
        topicLevelCounts
            .groupBy { TopicCatalogMeta.canonicalTopicForRaw(it.topic) }
            .mapValues { (_, list) ->
                list.groupBy { it.cefrLevel }.mapValues { (_, rows) -> rows.sumOf { it.wordCount } }
            }
    }

    val displayTopics = remember(countsByTopicAndLevel) {
        val dbKeys = countsByTopicAndLevel.keys.ifEmpty { TopicCatalogMeta.topics.map { it.dbTopic }.toSet() }
        TopicCatalogMeta.topics.filter { it.dbTopic in dbKeys }.ifEmpty {
            dbKeys.sorted().map { TopicCatalogMeta.forTopic(it) }
        }
    }

    val totalForSelectedLevel = remember(selectedLevel, levelWordCounts, vocabCount) {
        if (selectedLevel == "ALL") vocabCount
        else levelWordCounts.firstOrNull { it.cefrLevel == selectedLevel }?.wordCount ?: 0
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Slim welcoming header: Beginner-first level picker + overall bar + Search button
        item {
            Column(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            text = if (selectedLevel == "ALL") "${l.allLevels} • $totalCuratedWords ${l.wordSingular}"
                            else "${TopicCatalogMeta.cefrTitle(selectedLevel, uiLanguage)} • $selectedLevel",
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

                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                }

                val overallRatio = if (totalCuratedWords > 0) {
                    totalCuratedMastered.toFloat() / totalCuratedWords.toFloat()
                } else 0f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${(overallRatio * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BulbulSlimProgressBar(
                        progress = overallRatio,
                        color = AmberGold,
                        height = 5.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Segmented chip toggle: Structured Subcategories vs Full 12k Topic Packs
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = !showFullTopicPacks,
                            onClick = { showFullTopicPacks = false },
                            label = {
                                Text(
                                    text = when (uiLanguage) {
                                        UiLanguage.AZ, UiLanguage.TR -> "Altbölmələr ($totalCuratedWords)"
                                        UiLanguage.RU -> "Подтемы ($totalCuratedWords)"
                                        UiLanguage.DE -> "Unterthemen ($totalCuratedWords)"
                                        else -> "Subtopics ($totalCuratedWords)"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("vocab_mode_subtopics_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = showFullTopicPacks,
                            onClick = { showFullTopicPacks = true },
                            label = {
                                Text(
                                    text = when (uiLanguage) {
                                        UiLanguage.AZ, UiLanguage.TR -> "Böyük lüğət ($totalForSelectedLevel)"
                                        UiLanguage.RU -> "Весь словарь ($totalForSelectedLevel)"
                                        UiLanguage.DE -> "Großes Lexikon ($totalForSelectedLevel)"
                                        else -> "Full pack ($totalForSelectedLevel)"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("vocab_mode_fullpack_chip")
                        )
                    }
                }

                if (vocabCount < 11_500) {
                    Spacer(Modifier.height(2.dp))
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

        if (!showFullTopicPacks) {
            // Video-inspired Gradient Category Hero Cards + clickable Sub-Category rows right underneath!
            items(categories, key = { it.id }) { group ->
                val groupMastered = group.subCategories.sumOf { sub ->
                    sub.words.count { it.targetText.trim().lowercase() in masteredTargets }
                }
                val groupProg = if (group.totalWords > 0) {
                    (groupMastered.toFloat() / group.totalWords.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val isExpanded = group.id in expandedCategories

                Column(
                    modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Colorful gradient Hero Category Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(group.startColor, group.endColor)
                                )
                            )
                            .clickable {
                                expandedCategories = if (isExpanded) expandedCategories - group.id
                                else expandedCategories + group.id
                            }
                            .testTag("vocab_group_card_${group.id}")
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
                                        text = group.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TopicInkDark
                                    )
                                    Text(
                                        text = group.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TopicInkDark.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    // Crisp white counter pill (matching video "0/18 sözlər")
                                    Surface(
                                        color = Color.White.copy(alpha = 0.94f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "$groupMastered/${group.totalWords}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = TopicInkDark
                                            )
                                            Text(
                                                text = l.words,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TopicInkDark.copy(alpha = 0.72f)
                                            )
                                        }
                                    }
                                }

                                // Soft circular badge showing bold category icon + emoji + expand chevron
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.30f),
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = group.emoji, fontSize = 38.sp)
                                        }
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (isExpanded) l.close else l.open,
                                        tint = TopicInkDark.copy(alpha = 0.78f)
                                    )
                                }
                            }

                            BulbulSlimProgressBar(
                                progress = groupProg,
                                color = Color.White.copy(alpha = 0.92f),
                                trackColor = TopicInkDark.copy(alpha = 0.16f),
                                height = 6.dp
                            )
                        }
                    }

                    // Visible clickable Sub-Category rows ("Altbölmələr")
                    AnimatedVisibility(visible = isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            group.subCategories.forEach { sub ->
                                val subMastered = sub.words.count {
                                    it.targetText.trim().lowercase() in masteredTargets
                                }
                                val subProg = if (sub.words.isNotEmpty()) {
                                    (subMastered.toFloat() / sub.words.size.toFloat()).coerceIn(0f, 1f)
                                } else 0f
                                val levelTag = if (selectedLevel == "ALL") "${sub.cefrLevel.code} • " else ""
                                SubCategoryRow(
                                    emoji = sub.emoji,
                                    badgeColor = group.startColor,
                                    title = sub.title,
                                    subtitle = "$levelTag${sub.words.size} ${l.wordSingular}",
                                    progress = subProg,
                                    openDesc = l.open,
                                    onClick = { onOpenSubCategoryGamePicker(sub, group) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Full 12,000+ Topic Packs (preserved completely so nothing is lost!)
            items(displayTopics, key = { it.dbTopic }) { meta ->
                val levelMap = countsByTopicAndLevel[meta.dbTopic].orEmpty()
                val topicTotal = if (selectedLevel == "ALL") levelMap.values.sum()
                else levelMap[selectedLevel] ?: 0
                val mastered = memoryRecords.count {
                    it.strength >= 50 && TopicCatalogMeta.canonicalTopicForRaw(it.topic) == meta.dbTopic
                }
                val prog = if (topicTotal > 0) (mastered.toFloat() / topicTotal.toFloat()).coerceIn(0f, 1f) else 0f
                SubCategoryRow(
                    emoji = meta.emoji,
                    badgeColor = meta.cardColor,
                    title = meta.title(uiLanguage),
                    subtitle = "$mastered/$topicTotal ${l.words} • ${l.learningGames8}",
                    progress = prog,
                    openDesc = l.open,
                    onClick = { onOpenTopicGamePicker(meta, selectedLevel) }
                )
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
 * Upgraded "Cümlələr" tab following a clean, beginner-first Category -> Sub-Category hierarchy:
 * - Level selector (`Başlanğıc 1 >`) + overall % progress bar
 * - Vibrant gradient Category Hero Cards with white `0/XX cümlələr` pill + slim progress bar
 * - Clickable Sub-Category rows underneath each category with quick audio & 8-mode game launch!
 */
@Composable
fun SentencesCatalogView(
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    memoryRecords: List<MemoryRecordEntity> = emptyList(),
    defaultCefrLevel: String = "A1",
    onOpenSentenceGamePicker: (titleAz: String, level: CefrLevel, items: List<TopicStudyItem>) -> Unit
) {
    val l = remember(uiLanguage) { UiLocalizer.labels(uiLanguage) }
    val safeDefault = remember(defaultCefrLevel) {
        if (defaultCefrLevel.isBlank()) "A1" else defaultCefrLevel
    }
    var selectedLevel by remember(learningLanguage, safeDefault) { mutableStateOf(safeDefault) }
    var showLevelPicker by remember { mutableStateOf(false) }
    // Expand the first beginner categories by default so sub-categories are immediately discoverable
    var expandedGroups by remember(learningLanguage, selectedLevel) {
        mutableStateOf(setOf("simple_sentences", "general_chat", "making_friends"))
    }

    val categories = remember(learningLanguage, uiLanguage, selectedLevel) {
        SentenceSubCategoryCatalog.buildCategories(
            learningLanguage = learningLanguage,
            uiLanguage = uiLanguage,
            selectedCefr = selectedLevel
        )
    }

    val masteredTexts = remember(memoryRecords) {
        memoryRecords
            .filter { it.strength >= 50 }
            .map { it.displayTitle.trim().lowercase().trimEnd('.', '!', '?') }
            .toSet()
    }

    val totalSentences = remember(categories) { categories.sumOf { it.totalSentences } }
    val totalMastered = remember(categories, masteredTexts) {
        categories.sumOf { g ->
            g.subCategories.sumOf { sub ->
                sub.sentences.count { it.targetText.trim().lowercase().trimEnd('.', '!', '?') in masteredTexts }
            }
        }
    }
    val sentencesPlural = when (uiLanguage) {
        UiLanguage.AZ -> "cümlələr"
        UiLanguage.TR -> "cümleler"
        UiLanguage.RU -> "фразы"
        UiLanguage.DE -> "Sätze"
        else -> "sentences"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Slim beginner-first level selector + overall progress bar
        item {
            Column(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            .testTag("sentences_level_selector_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedLevel == "ALL") "${l.allLevels} • $totalSentences $sentencesPlural"
                            else "${TopicCatalogMeta.cefrTitle(selectedLevel, uiLanguage)} • $selectedLevel",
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

                    Text(
                        text = "$totalMastered/$totalSentences",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val overallRatio = if (totalSentences > 0) {
                    (totalMastered.toFloat() / totalSentences.toFloat()).coerceIn(0f, 1f)
                } else 0f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${(overallRatio * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BulbulSlimProgressBar(
                        progress = overallRatio,
                        color = AmberGold,
                        height = 5.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        items(categories, key = { it.id }) { group ->
            val groupMastered = group.subCategories.sumOf { sub ->
                sub.sentences.count { it.targetText.trim().lowercase().trimEnd('.', '!', '?') in masteredTexts }
            }
            val groupProg = if (group.totalSentences > 0) {
                (groupMastered.toFloat() / group.totalSentences.toFloat()).coerceIn(0f, 1f)
            } else 0f
            val isExpanded = group.id in expandedGroups

            Column(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Vibrant gradient Hero Category Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(group.startColor, group.endColor)
                            )
                        )
                        .clickable {
                            expandedGroups = if (isExpanded) expandedGroups - group.id
                            else expandedGroups + group.id
                        }
                        .testTag("sentence_group_card_${group.id}")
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
                                    text = group.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TopicInkDark
                                )
                                Text(
                                    text = group.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TopicInkDark.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                // Crisp white counter pill (e.g., "0/24 cümlələr")
                                Surface(
                                    color = Color.White.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "$groupMastered/${group.totalSentences}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TopicInkDark
                                        )
                                        Text(
                                            text = sentencesPlural,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TopicInkDark.copy(alpha = 0.72f)
                                        )
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.30f),
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = group.emoji, fontSize = 36.sp)
                                    }
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) l.close else l.open,
                                    tint = TopicInkDark.copy(alpha = 0.78f)
                                )
                            }
                        }

                        BulbulSlimProgressBar(
                            progress = groupProg,
                            color = Color.White.copy(alpha = 0.92f),
                            trackColor = TopicInkDark.copy(alpha = 0.16f),
                            height = 6.dp
                        )
                    }
                }

                // Visible clickable Sub-Category rows
                AnimatedVisibility(visible = isExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        group.subCategories.forEach { sub ->
                            val subMastered = sub.sentences.count {
                                it.targetText.trim().lowercase().trimEnd('.', '!', '?') in masteredTexts
                            }
                            val subProg = if (sub.sentences.isNotEmpty()) {
                                (subMastered.toFloat() / sub.sentences.size.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                            val levelTag = if (selectedLevel == "ALL") "${sub.cefrLevel.code} • " else ""
                            BulbulCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sentence_sub_row_${sub.id}"),
                                borderColor = group.startColor.copy(alpha = 0.45f),
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                onClick = {
                                    onOpenSentenceGamePicker(
                                        sub.title,
                                        sub.cefrLevel,
                                        sub.sentences
                                    )
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = group.startColor.copy(alpha = 0.24f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(sub.emoji, fontSize = 20.sp)
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = sub.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$levelTag${sub.sentences.size} $sentencesPlural • ${sub.sentences.first().targetText}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        BulbulSlimProgressBar(
                                            progress = subProg,
                                            color = group.startColor,
                                            height = 5.dp
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            audioManager.speak(sub.sentences.first().targetText, learningLanguage, 0.95f)
                                        }
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = l.listen,
                                            tint = EmeraldPrimary
                                        )
                                    }
                                }
                            }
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
                        subtitle = "$sentencesPlural • ${l.allLevelsOpen}",
                        selected = selectedLevel == "ALL",
                        onClick = {
                            selectedLevel = "ALL"
                            showLevelPicker = false
                        }
                    )
                    CefrLevel.entries.forEach { lvl ->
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
                            subtitle = lvl.code,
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

