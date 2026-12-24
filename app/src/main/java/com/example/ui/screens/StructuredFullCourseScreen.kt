package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.AudioSpeechManager
import com.example.data.content.CourseCatalogEntry
import com.example.data.content.StructuredChapter
import com.example.data.content.StructuredFullCourse
import com.example.data.content.StructuredGrammarLesson
import com.example.data.content.StructuredQuizItem
import com.example.data.content.StructuredVocabEntry
import com.example.ui.components.BulbulSlimProgressBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAzure

/**
 * Full interactive A1–C2 structured course screen (Phase 1: Turkish; reusable for FR/ES/IT/etc.).
 * Tracks completed chapters persistently in SharedPreferences.
 */
@Composable
fun StructuredFullCourseScreen(
    course: CourseCatalogEntry,
    data: StructuredFullCourse,
    audioManager: AudioSpeechManager,
    onBack: () -> Unit,
    uiLanguage: com.example.i18n.UiLanguage = com.example.i18n.UiLanguage.AZ
) {
    BackHandler { onBack() }
    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
    val context = LocalContext.current
    val prefs = remember(context, data.courseId) {
        context.getSharedPreferences("bulbul_structured_${data.courseId}", Context.MODE_PRIVATE)
    }
    var completedChapterIds by remember(data.courseId) {
        mutableStateOf(prefs.getStringSet("completed_chapters", emptySet())?.toSet() ?: emptySet())
    }
    var activeChapter by remember { mutableStateOf<StructuredChapter?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(l.lessons, l.skillGrammar, l.words.replaceFirstChar { it.uppercase() }, l.sentences, l.alphabet, l.rules, l.practice)

    fun markChapterDone(chapterId: String) {
        val next = completedChapterIds + chapterId
        completedChapterIds = next
        prefs.edit().putStringSet("completed_chapters", next).apply()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Colored header banner with live completion count
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(course.topColor)
                    .padding(horizontal = 6.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("structured_course_back")) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = l.back,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${course.flagEmoji} ${course.titleAz}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "A1–C2 • ${data.chapters.size} ${l.chapter.lowercase()} • ${data.vocabulary.size} ${l.wordSingular} • ${data.grammarLessons.size} ${l.skillGrammar.lowercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.Black.copy(alpha = 0.28f),
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Text(
                            text = "${completedChapterIds.size}/${data.chapters.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = AmberGold,
                indicator = { positions ->
                    if (selectedTab < positions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = AmberGold,
                            height = 3.dp
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selectedTab == idx) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (selectedTab == idx) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> StructuredChaptersTab(
                    chapters = data.chapters,
                    completedIds = completedChapterIds,
                    onOpenChapter = { activeChapter = it }
                )
                1 -> StructuredGrammarTab(data.grammarLessons, data.bcp47, audioManager)
                2 -> StructuredVocabularyTab(data.vocabulary, data.bcp47, audioManager)
                3 -> StructuredPhrasesTab(data.phrases, data.bcp47, audioManager)
                4 -> StructuredAlphabetTab(data.letters, data.bcp47, audioManager)
                5 -> StructuredRulesTab(data.rules, data.bcp47, audioManager)
                6 -> StructuredMultiQuizTab(data, audioManager)
            }
        }
    }

    val chapterToOpen = activeChapter
    if (chapterToOpen != null) {
        StructuredChapterDialog(
            chapter = chapterToOpen,
            bcp47 = data.bcp47,
            isCompleted = chapterToOpen.id in completedChapterIds,
            audioManager = audioManager,
            onMarkCompleted = { markChapterDone(chapterToOpen.id) },
            onDismiss = { activeChapter = null }
        )
    }
}

@Composable
private fun CefrFilterChipsRow(
    selectedLevel: String,
    onSelect: (String) -> Unit
) {
    val levels = listOf("Hamısı", "A1", "A2", "B1", "B2", "C1", "C2")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(levels, key = { it }) { lvl ->
            val selected = lvl == selectedLevel
            FilterChip(
                selected = selected,
                onClick = { onSelect(lvl) },
                label = { Text(lvl, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
private fun StructuredChaptersTab(
    chapters: List<StructuredChapter>,
    completedIds: Set<String>,
    onOpenChapter: (StructuredChapter) -> Unit
) {
    var selectedLevel by remember { mutableStateOf("Hamısı") }
    val filtered = remember(chapters, selectedLevel) {
        if (selectedLevel == "Hamısı") chapters else chapters.filter { it.cefrLevel == selectedLevel }
    }
    val progress = if (chapters.isEmpty()) 0f else completedIds.size.toFloat() / chapters.size.toFloat()

    Column(modifier = Modifier.fillMaxSize()) {
        CefrFilterChipsRow(selectedLevel) { selectedLevel = it }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ümumi irəliləyiş", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text("${(progress * 100).toInt()}% (${completedIds.size}/${chapters.size})", style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary, fontWeight = FontWeight.ExtraBold)
                        }
                        BulbulSlimProgressBar(
                            progress = progress,
                            color = EmeraldPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            height = 8.dp
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { ch ->
                val done = ch.id in completedIds
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, if (done) EmeraldPrimary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenChapter(ch) }
                        .testTag("structured_ch_${ch.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(ch.emoji, fontSize = 24.sp)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        text = ch.cefrLevel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text("Bölmə ${ch.order}", style = MaterialTheme.typography.labelSmall, color = AmberGold, fontWeight = FontWeight.Bold)
                            }
                            Text(ch.titleAz, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text(ch.objectiveAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        }
                        if (done) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Tamamlandı", tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StructuredChapterDialog(
    chapter: StructuredChapter,
    bcp47: String,
    isCompleted: Boolean,
    audioManager: AudioSpeechManager,
    onMarkCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    var answers by remember(chapter.id) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Bağla", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${chapter.emoji} ${chapter.titleAz}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text("${chapter.cefrLevel} • Bölmə ${chapter.order}", style = MaterialTheme.typography.labelSmall, color = AmberGold, fontWeight = FontWeight.Bold)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Məqsəd", style = MaterialTheme.typography.labelLarge, color = SkyAzure, fontWeight = FontWeight.ExtraBold)
                                Text(chapter.objectiveAz, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(4.dp))
                                Text("Qrammatika qeydi", style = MaterialTheme.typography.labelLarge, color = AmberGold, fontWeight = FontWeight.ExtraBold)
                                Text(chapter.grammarTipAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    item {
                        Text("Əsas sözlər və ifadələr", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(chapter.keyWords, key = { it }) { kw ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable {
                                        audioManager.speakWithBcp47(kw, bcp47, 0.9f)
                                    }
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(kw, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("Dialoq (Səsli dinləyin)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    }
                    items(chapter.dialogue) { line ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { audioManager.speakWithBcp47(line.text, bcp47, 0.9f) }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(line.speaker, style = MaterialTheme.typography.labelSmall, color = AmberGold, fontWeight = FontWeight.ExtraBold)
                                    Text(line.text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                    Text(line.translationAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { audioManager.speakWithBcp47(line.text, bcp47, 0.9f) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure)
                                }
                            }
                        }
                    }

                    item {
                        Text("Bölmə testi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    }
                    chapter.quiz.forEachIndexed { idx, q ->
                        item(key = "${chapter.id}_q_$idx") {
                            InlineStructuredQuizCard(
                                item = q,
                                selected = answers[idx],
                                onSelect = { choice -> answers = answers + (idx to choice) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Button(
                        onClick = {
                            onMarkCompleted()
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("structured_chapter_complete_btn"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) EmeraldPrimary else SkyAzure,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (isCompleted) "Tamamlanıb ✓ (Bağla)" else "Bölməni Tamamla ✓",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineStructuredQuizCard(
    item: StructuredQuizItem,
    selected: String?,
    onSelect: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(item.promptAz, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
            Text(item.targetText, style = MaterialTheme.typography.bodyMedium, color = SkyAzure, fontWeight = FontWeight.Bold)
            item.options.forEach { opt ->
                val answered = selected != null
                val isCorrect = opt == item.correctOption
                val isChosen = opt == selected
                val bg = when {
                    !answered -> MaterialTheme.colorScheme.surfaceVariant
                    isCorrect -> EmeraldPrimary.copy(alpha = 0.24f)
                    isChosen -> Color(0xFFE53935).copy(alpha = 0.24f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, if (answered && isCorrect) EmeraldPrimary else if (answered && isChosen) Color(0xFFE53935) else Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !answered) { onSelect(opt) }
                ) {
                    Text(opt, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), fontWeight = FontWeight.SemiBold)
                }
            }
            if (selected != null) {
                Text(item.explanationAz, style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun StructuredGrammarTab(
    lessons: List<StructuredGrammarLesson>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    var selectedLevel by remember { mutableStateOf("Hamısı") }
    var drillAnswers by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val filtered = remember(lessons, selectedLevel) {
        if (selectedLevel == "Hamısı") lessons else lessons.filter { it.cefrLevel == selectedLevel }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CefrFilterChipsRow(selectedLevel) { selectedLevel = it }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { g ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(g.cefrLevel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                            Text(g.titleAz, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        }
                        Text(g.summaryAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                            Text(g.formula, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(10.dp))
                        }
                        g.breakdown.forEach { (k, v) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(k, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = AmberGold)
                                Text(v, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        g.examples.forEach { (tr, az, note) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                                    audioManager.speakWithBcp47(tr, bcp47, 0.9f)
                                }
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tr, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        Text("$az ($note)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = SkyAzure, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        g.drills.forEachIndexed { idx, d ->
                            val key = "${g.id}_$idx"
                            InlineStructuredQuizCard(
                                item = d,
                                selected = drillAnswers[key],
                                onSelect = { drillAnswers = drillAnswers + (key to it) }
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StructuredVocabularyTab(
    vocabulary: List<StructuredVocabEntry>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    var selectedLevel by remember { mutableStateOf("Hamısı") }
    var query by remember { mutableStateOf("") }
    val filtered = remember(vocabulary, selectedLevel, query) {
        val q = query.trim().lowercase()
        vocabulary.filter { v ->
            (selectedLevel == "Hamısı" || v.cefrLevel == selectedLevel) &&
                (q.isEmpty() || v.word.lowercase().contains(q) || v.translationAz.lowercase().contains(q) || v.topicAz.lowercase().contains(q))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Söz, tərcümə və ya mövzu axtar...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
        )
        CefrFilterChipsRow(selectedLevel) { selectedLevel = it }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { "${it.cefrLevel}_${it.word}" }) { v ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { audioManager.speakWithBcp47(v.word, bcp47, 0.92f) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(v.emoji, fontSize = 26.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(v.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(v.cefrLevel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp))
                                    }
                                }
                                Text("${v.translationAz}  •  ${v.ipa}  •  ${v.topicAz}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { audioManager.speakWithBcp47(v.word, bcp47, 0.92f) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable {
                                audioManager.speakWithBcp47(v.exampleSentence, bcp47, 0.9f)
                            }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(v.exampleSentence, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(v.exampleAz, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StructuredPhrasesTab(
    phrases: List<com.example.data.content.StarterPhraseItem>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(phrases, key = { it.phrase }) { p ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable {
                    audioManager.speakWithBcp47(p.phrase, bcp47, 0.9f)
                }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(p.emoji, fontSize = 26.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.phrase, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        Text(p.translationAz, style = MaterialTheme.typography.bodyMedium, color = SkyAzure, fontWeight = FontWeight.SemiBold)
                        Text("${p.ipa}  •  ${p.noteAz}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { audioManager.speakWithBcp47(p.phrase, bcp47, 0.9f) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure)
                    }
                }
            }
        }
    }
}

@Composable
private fun StructuredAlphabetTab(
    letters: List<com.example.data.content.AlphabetLetterInfo>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(letters, key = { it.letter }) { info ->
            val example = info.examples.firstOrNull()
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable {
                    audioManager.speakWithBcp47(example?.word ?: info.upper, bcp47, 0.92f)
                }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (info.isVowel) Color(0xFF3E2D10) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${info.upper}${info.lower}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (info.isVowel) AmberGold else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(info.nameAz, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text(info.ipa, style = MaterialTheme.typography.labelMedium, color = SkyAzure, fontWeight = FontWeight.Bold)
                        }
                        Text(info.tipAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (example != null) {
                            Text("${example.emoji} ${example.word} — ${example.translationAz} ${example.ipa}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    IconButton(onClick = { audioManager.speakWithBcp47(example?.word ?: info.upper, bcp47, 0.9f) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure)
                    }
                }
            }
        }
    }
}

@Composable
private fun StructuredRulesTab(
    rules: List<com.example.data.content.PhoneticRuleItem>,
    bcp47: String,
    audioManager: AudioSpeechManager
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(rules, key = { it.id }) { rule ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                text = rule.ipa,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rule.titleAz, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text("Qrup: ${rule.groupKey}", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                        }
                    }
                    Text(rule.explanationAz, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    rule.examples.forEach { ex ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                                audioManager.speakWithBcp47(ex.word, bcp47, 0.92f)
                            }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(ex.emoji, fontSize = 20.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.word, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${ex.translationAz}  ${ex.ipa}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinlə", tint = SkyAzure, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StructuredMultiQuizTab(
    data: StructuredFullCourse,
    audioManager: AudioSpeechManager
) {
    var selectedLevel by remember { mutableStateOf("Hamısı") }
    var seed by remember { mutableIntStateOf(0) }
    val questions = remember(data, selectedLevel, seed) {
        val pool = if (selectedLevel == "Hamısı") data.vocabulary else data.vocabulary.filter { it.cefrLevel == selectedLevel }
        val vocabQs = pool.shuffled().take(8).mapNotNull { w ->
            val distractors = data.vocabulary
                .filter { it.translationAz != w.translationAz }
                .map { it.translationAz }
                .distinct()
                .shuffled()
                .take(3)
            if (distractors.size < 3) return@mapNotNull null
            StructuredQuizItem(
                promptAz = "Bu sözün mənası nədir? (${w.cefrLevel})",
                targetText = "${w.emoji} ${w.word}  ${w.ipa}",
                correctOption = w.translationAz,
                options = (distractors + w.translationAz).shuffled(),
                explanationAz = "${w.word} — ${w.translationAz}. Nümunə: ${w.exampleSentence}"
            ) to w.word
        }
        val grammarPool = if (selectedLevel == "Hamısı") data.grammarLessons else data.grammarLessons.filter { it.cefrLevel == selectedLevel }
        val grammarQs = grammarPool.flatMap { it.drills }.shuffled().take(4).map { it to it.correctOption }
        (vocabQs + grammarQs).shuffled()
    }
    var index by remember(seed, selectedLevel) { mutableIntStateOf(0) }
    var chosen by remember(seed, selectedLevel) { mutableStateOf<String?>(null) }
    var score by remember(seed, selectedLevel) { mutableIntStateOf(0) }
    var done by remember(seed, selectedLevel) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        CefrFilterChipsRow(selectedLevel) { selectedLevel = it }
        if (questions.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Bu səviyyə üçün sual tapılmadı.")
            }
            return@Column
        }
        if (done) {
            val pct = (score * 100) / questions.size
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(if (pct >= 70) "🎉" else "💪", fontSize = 56.sp)
                Spacer(Modifier.height(10.dp))
                Text(if (pct >= 70) "Əla nəticə!" else "Yaxşı cəhd!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("$score / ${questions.size} düzgün ($pct%)", style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { seed++ },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyAzure, contentColor = Color.White)
                ) {
                    Text("Yeni test başlat", fontWeight = FontWeight.ExtraBold)
                }
            }
            return@Column
        }
        val (q, spoken) = questions[index.coerceIn(0, questions.lastIndex)]
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Sual ${index + 1}/${questions.size}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Xal: $score", fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                }
                Spacer(Modifier.height(6.dp))
                BulbulSlimProgressBar(
                    progress = (index + 1).toFloat() / questions.size.toFloat(),
                    color = AmberGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    height = 7.dp
                )
            }
            item {
                InlineStructuredQuizCard(
                    item = q,
                    selected = chosen,
                    onSelect = { opt ->
                        chosen = opt
                        if (opt == q.correctOption) score++
                        audioManager.speakWithBcp47(spoken, data.bcp47, 0.9f)
                    }
                )
            }
            item {
                OutlinedButton(
                    onClick = { audioManager.speakWithBcp47(spoken, data.bcp47, 0.9f) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = SkyAzure)
                    Spacer(Modifier.width(8.dp))
                    Text("Səsi dinlə", fontWeight = FontWeight.Bold)
                }
            }
            if (chosen != null) {
                item {
                    Button(
                        onClick = {
                            if (index + 1 >= questions.size) done = true else {
                                index++
                                chosen = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyAzure, contentColor = Color.White)
                    ) {
                        Text(if (index + 1 >= questions.size) "Nəticəni gör" else "Növbəti sual", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
