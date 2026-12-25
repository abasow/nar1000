package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AudioSpeechManager
import com.example.data.content.JsonCourseAssetsLoader
import com.example.data.local.CefrWordCount
import java.util.Locale
import com.example.data.local.MemoryRecordEntity
import com.example.data.local.TopicLevelCount
import com.example.data.local.VocabEntity
import com.example.domain.FlashcardRating
import com.example.domain.MemoryAnalytics
import com.example.domain.MemoryBand
import com.example.domain.MemoryStrengthEngine
import com.example.i18n.AppStrings
import com.example.i18n.CefrLevel
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.MascotEmotion
import com.example.ui.components.NaturalAudioControlBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import com.example.viewmodel.PracticeAiViewModel
import com.example.viewmodel.VocabFilterState
import com.example.viewmodel.WordAiState

@Composable
fun VocabularyMemoryScreen(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    vocabCount: Int,
    filteredCount: Int,
    vocabList: List<VocabEntity>,
    filter: VocabFilterState,
    memoryRecords: List<MemoryRecordEntity>,
    memoryAnalytics: MemoryAnalytics,
    audioManager: AudioSpeechManager,
    aiViewModel: PracticeAiViewModel,
    isInstallingFullVocab: Boolean,
    onInstallAllVocab: () -> Unit,
    onFilterChange: (String?, String?, String?, String?) -> Unit,
    onPageChange: (Int) -> Unit,
    onOpenOfflineManager: () -> Unit,
    onRateFlashcard: (MemoryRecordEntity, FlashcardRating) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit = { _, _ -> },
    onToggleDifficult: (String, Boolean) -> Unit = { _, _ -> },
    onSaveVocabToMemory: (VocabEntity, Boolean, Boolean) -> Unit = { _, _, _ -> },
    topicLevelCounts: List<TopicLevelCount> = emptyList(),
    levelWordCounts: List<CefrWordCount> = emptyList(),
    onOpenTopicGamePicker: (topicMeta: TopicVisualMeta, cefrFilter: String) -> Unit = { _, _ -> },
    onOpenSubCategoryGamePicker: (sub: VocabSubCategoryUi, group: VocabCategoryGroupUi) -> Unit = { _, _ -> },
    onOpenLetterGamePicker: (letter: String) -> Unit = {},
    onOpenSentenceGamePicker: (titleAz: String, level: CefrLevel, items: List<TopicStudyItem>) -> Unit = { _, _, _ -> },
    defaultCefrLevel: String = "A1"
) {
    var tabIndex by remember { mutableIntStateOf(0) } // Default directly to "Sözlər" (Əlifba now lives on Home!)
    var showClassicDict by remember { mutableStateOf(false) }
    var selectedWord by remember(learningLanguage) { mutableStateOf<VocabEntity?>(null) }
    var showFlashcardReview by remember(learningLanguage) { mutableStateOf(false) }

    val currentWord = selectedWord
    if (currentWord != null) {
        val currentMemRecord = memoryRecords.firstOrNull { it.itemId == currentWord.id }
        WordDetailModal(
            word = currentWord,
            memoryRecord = currentMemRecord,
            strings = strings,
            uiLanguage = uiLanguage,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            aiViewModel = aiViewModel,
            onToggleFavorite = { onSaveVocabToMemory(currentWord, true, false) },
            onToggleDifficult = { onSaveVocabToMemory(currentWord, false, true) },
            onClose = {
                aiViewModel.resetWordAi()
                selectedWord = null
            }
        )
        return
    }

    if (showFlashcardReview && memoryRecords.isNotEmpty()) {
        FlashcardReviewOverlay(
            records = memoryRecords,
            strings = strings,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            onRate = onRateFlashcard,
            onClose = { showFlashcardReview = false }
        )
        return
    }

    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
    val tabs = listOf(l.words.replaceFirstChar { it.uppercase() }, l.sentences, strings.memoryTitle)

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = AmberGold
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = {
                        tabIndex = idx
                        if (idx != 0) showClassicDict = false
                    },
                    selectedContentColor = MaterialTheme.colorScheme.onBackground,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = {
                        Text(
                            title,
                            fontWeight = if (tabIndex == idx) FontWeight.ExtraBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("vocab_tab_$idx")
                )
            }
        }

        when (tabIndex) {
            0 -> if (showClassicDict) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showClassicDict = false }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = l.backToTopics)
                        }
                        Text(
                            text = l.backToTopics,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = AmberGold,
                            modifier = Modifier.clickable { showClassicDict = false }
                        )
                    }
                    DictionaryView(
                        strings = strings,
                        uiLanguage = uiLanguage,
                        learningLanguage = learningLanguage,
                        vocabCount = vocabCount,
                        filteredCount = filteredCount,
                        vocabList = vocabList,
                        filter = filter,
                        memoryRecords = memoryRecords,
                        audioManager = audioManager,
                        isInstallingFullVocab = isInstallingFullVocab,
                        onInstallAllVocab = onInstallAllVocab,
                        onFilterChange = onFilterChange,
                        onPageChange = onPageChange,
                        onOpenOfflineManager = onOpenOfflineManager,
                        onSelectWord = { selectedWord = it }
                    )
                }
            } else {
                TopicWordsCatalogView(
                    learningLanguage = learningLanguage,
                    vocabCount = vocabCount,
                    topicLevelCounts = topicLevelCounts,
                    levelWordCounts = levelWordCounts,
                    memoryRecords = memoryRecords,
                    isInstallingFullVocab = isInstallingFullVocab,
                    onInstallAllVocab = onInstallAllVocab,
                    onOpenTopicGamePicker = onOpenTopicGamePicker,
                    onOpenSubCategoryGamePicker = onOpenSubCategoryGamePicker,
                    onSwitchToClassicDictionary = { showClassicDict = true },
                    defaultCefrLevel = defaultCefrLevel,
                    uiLanguage = uiLanguage
                )
            }
            1 -> SentencesCatalogView(
                uiLanguage = uiLanguage,
                learningLanguage = learningLanguage,
                audioManager = audioManager,
                memoryRecords = memoryRecords,
                defaultCefrLevel = defaultCefrLevel,
                onOpenSentenceGamePicker = onOpenSentenceGamePicker
            )
            else -> MemoryDashboardView(
                strings = strings,
                uiLanguage = uiLanguage,
                learningLanguage = learningLanguage,
                memoryRecords = memoryRecords,
                analytics = memoryAnalytics,
                onToggleFavorite = onToggleFavorite,
                onToggleDifficult = onToggleDifficult,
                onStartFlashcards = { showFlashcardReview = true }
            )
        }
    }
}

private fun alphabetForLanguage(lang: LearningLanguage): List<String> = when (lang) {
    LearningLanguage.EN -> ('A'..'Z').map { it.toString() }
    LearningLanguage.DE -> ('A'..'Z').map { it.toString() } + listOf("Ä", "Ö", "Ü")
    LearningLanguage.RU -> listOf(
        "А", "Б", "В", "Г", "Д", "Е", "Ё", "Ж", "З", "И", "Й",
        "К", "Л", "М", "Н", "О", "П", "Р", "С", "Т", "У", "Ф",
        "Х", "Ц", "Ч", "Ш", "Щ", "Э", "Ю", "Я"
    )
    LearningLanguage.TR -> listOf(
        "A", "B", "C", "Ç", "D", "E", "F", "G", "H", "I", "İ",
        "J", "K", "L", "M", "N", "O", "Ö", "P", "R", "S", "Ş",
        "T", "U", "Ü", "V", "Y", "Z"
    )
    LearningLanguage.ES -> ('A'..'Z').map { it.toString() } + listOf("Ñ")
    LearningLanguage.IT -> listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "Z")
    LearningLanguage.EL -> listOf(
        "Α", "Β", "Γ", "Δ", "Ε", "Ζ", "Η", "Θ", "Ι", "Κ", "Λ", "Μ",
        "Ν", "Ξ", "Ο", "Π", "Ρ", "Σ", "Τ", "Υ", "Φ", "Χ", "Ψ", "Ω"
    )
    LearningLanguage.FR -> ('A'..'Z').map { it.toString() } + listOf("Ç", "É", "È", "Ê", "Œ")
    LearningLanguage.AR -> listOf(
        "ا", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص",
        "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "ه", "و", "ي"
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DictionaryView(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    vocabCount: Int,
    filteredCount: Int,
    vocabList: List<VocabEntity>,
    filter: VocabFilterState,
    memoryRecords: List<MemoryRecordEntity>,
    audioManager: AudioSpeechManager,
    isInstallingFullVocab: Boolean,
    onInstallAllVocab: () -> Unit,
    onFilterChange: (String?, String?, String?, String?) -> Unit,
    onPageChange: (Int) -> Unit,
    onOpenOfflineManager: () -> Unit,
    onSelectWord: (VocabEntity) -> Unit
) {
    var cardMode by remember { mutableStateOf(false) }
    var cardIndex by remember(filter.page, filter.letter, filter.cefr, filter.query, learningLanguage) {
        mutableIntStateOf(0)
    }
    var cardRevealed by remember(cardIndex, filter.page, learningLanguage) { mutableStateOf(false) }

    val strengthByWordId = remember(memoryRecords) {
        memoryRecords.associate { it.itemId to MemoryStrengthEngine.effectiveStrength(it) }
    }
    val alphabet = remember(learningLanguage) { alphabetForLanguage(learningLanguage) }
    val totalPages = maxOf(1, (filteredCount + filter.pageSize - 1) / filter.pageSize)
    val currentPage = filter.page.coerceIn(0, totalPages - 1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            BulbulCard(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        val totalPackTarget = remember(learningLanguage) {
                            JsonCourseAssetsLoader.totalPackVocabCount(learningLanguage)
                        }
                        val formattedTotal = remember(totalPackTarget) {
                            String.format(Locale.US, "%,d", totalPackTarget)
                        }
                        val formattedCurrent = remember(vocabCount) {
                            String.format(Locale.US, "%,d", vocabCount)
                        }
                        Text(
                            text = "${learningLanguage.displayName(uiLanguage)} • $formattedCurrent / $formattedTotal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (vocabCount < totalPackTarget) {
                            Text(
                                text = strings.noDownloadedWordsBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    AssistChip(
                        onClick = onOpenOfflineManager,
                        label = { Text(strings.offlineManagerTitle) },
                        leadingIcon = { Icon(Icons.Default.Download, null, Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("vocab_open_offline_chip")
                    )
                }
                val totalPackTargetForBtn = JsonCourseAssetsLoader.totalPackVocabCount(learningLanguage)
                if (vocabCount < totalPackTargetForBtn) {
                    Spacer(Modifier.height(10.dp))
                    BulbulTactileButton(
                        text = if (isInstallingFullVocab) strings.mascotLoading else strings.downloadAllWordsBtn,
                        enabled = !isInstallingFullVocab,
                        onClick = onInstallAllVocab,
                        modifier = Modifier.fillMaxWidth().testTag("vocab_install_all_btn"),
                        leadingIcon = {
                            if (isInstallingFullVocab) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Download, null, tint = Color.White)
                            }
                        }
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = { onFilterChange(it, null, null, null) },
                    label = { Text(strings.searchWordsHint) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("vocab_search_input")
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = filter.cefr == "ALL",
                        onClick = { onFilterChange(null, "ALL", null, null) },
                        label = { Text(strings.allLevels) }
                    )
                    CefrLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = filter.cefr == lvl.code,
                            onClick = { onFilterChange(null, lvl.code, null, null) },
                            label = { Text(lvl.code) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                // Alphabet A-Z / А-Я Letter Filter Strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().testTag("vocab_letter_bar")
                ) {
                    item {
                        FilterChip(
                            selected = filter.letter == "ALL",
                            onClick = { onFilterChange(null, null, null, "ALL") },
                            label = { Text(strings.allTopics) }
                        )
                    }
                    items(alphabet.size) { i ->
                        val ch = alphabet[i]
                        FilterChip(
                            selected = filter.letter.equals(ch, ignoreCase = true),
                            onClick = { onFilterChange(null, null, null, ch) },
                            label = { Text(ch, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("vocab_letter_$ch")
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                // View Mode Toggle (List vs Card) + Page Summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !cardMode,
                            onClick = { cardMode = false },
                            label = { Text(strings.listViewLabel) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ViewList, null, Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("vocab_view_list")
                        )
                        FilterChip(
                            selected = cardMode,
                            onClick = { cardMode = true },
                            label = { Text(strings.cardViewLabel) },
                            leadingIcon = { Icon(Icons.Default.Style, null, Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("vocab_view_cards")
                        )
                    }
                    Text(
                        text = "$filteredCount • ${currentPage + 1}/$totalPages",
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyAzureDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (vocabList.isEmpty()) {
            item {
                BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BulbulMascot(emotion = MascotEmotion.THINKING, size = 64.dp, showAura = false)
                        Spacer(Modifier.width(10.dp))
                        Text(strings.noDownloadedWordsBody, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else if (cardMode) {
            item {
                val safeCardIdx = cardIndex.coerceIn(0, vocabList.lastIndex)
                val word = vocabList[safeCardIdx]
                val localizedTrans = when (uiLanguage) {
                    UiLanguage.AZ, UiLanguage.TR -> word.translationAz
                    UiLanguage.EN, UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> word.translationEn.ifBlank { word.translationAz }
                    UiLanguage.RU -> word.translationRu.ifBlank { word.translationAz }
                    UiLanguage.DE -> word.translationDe.ifBlank { word.translationAz }
                }
                Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    BulbulCard(
                        modifier = Modifier.fillMaxWidth().height(260.dp).testTag("vocab_study_card"),
                        borderColor = if (cardRevealed) EmeraldPrimary else SkyAzure,
                        onClick = { cardRevealed = !cardRevealed }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text(word.cefrLevel, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("${safeCardIdx + 1} / ${vocabList.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(14.dp))
                            val cardForms = com.example.core.ReadablePronunciation.resolveForms(word.word, word.forms, word.usageNote, learningLanguage)
                            val cardDisplay = com.example.core.ReadablePronunciation.formatDisplayWithArticle(word.word, cardForms, learningLanguage)
                            Text(
                                text = cardDisplay,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            val reading = com.example.core.ReadablePronunciation.format(word.word, word.ipa, learningLanguage)
                            if (reading.isNotBlank()) {
                                val cardPos = com.example.i18n.UiLocalizer.localizePartOfSpeech(word.partOfSpeech, uiLanguage, cardForms)
                                Text("$reading • $cardPos", style = MaterialTheme.typography.bodySmall, color = SkyAzure)
                            }
                            Spacer(Modifier.height(12.dp))
                            if (cardRevealed) {
                                val cardMeaning = com.example.domain.MeaningFormatter.format(
                                    rawTranslation = localizedTrans,
                                    targetWord = word.word,
                                    learningLanguage = learningLanguage,
                                    uiLanguage = uiLanguage
                                )
                                Text(
                                    text = cardMeaning.primary,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                if (cardMeaning.secondaryNote != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = cardMeaning.secondaryNote,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SkyAzure,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                Text(
                                    text = strings.tapToFlipLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (safeCardIdx > 0) cardIndex = safeCardIdx - 1 },
                            enabled = safeCardIdx > 0,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null)
                            Text(strings.backBtn)
                        }
                        IconButton(
                            onClick = { audioManager.speak(word.word, learningLanguage, 0.9f) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak", tint = EmeraldPrimary)
                        }
                        IconButton(
                            onClick = { onSelectWord(word) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = strings.aiDeepDive, tint = RoyalPurple)
                        }
                        OutlinedButton(
                            onClick = { if (safeCardIdx < vocabList.lastIndex) cardIndex = safeCardIdx + 1 },
                            enabled = safeCardIdx < vocabList.lastIndex,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(strings.continueBtn)
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                        }
                    }
                }
            }
        } else {
            items(vocabList, key = { it.id }) { word ->
                val memStrength = strengthByWordId[word.id]
                val localizedTrans = when (uiLanguage) {
                    UiLanguage.AZ, UiLanguage.TR -> word.translationAz
                    UiLanguage.EN, UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> word.translationEn.ifBlank { word.translationAz }
                    UiLanguage.RU -> word.translationRu.ifBlank { word.translationAz }
                    UiLanguage.DE -> word.translationDe.ifBlank { word.translationAz }
                }
                BulbulCard(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    onClick = { onSelectWord(word) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            val rowForms = com.example.core.ReadablePronunciation.resolveForms(word.word, word.forms, word.usageNote, learningLanguage)
                            val rowDisplay = com.example.core.ReadablePronunciation.formatDisplayWithArticle(word.word, rowForms, learningLanguage)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(rowDisplay, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        word.cefrLevel,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (memStrength != null) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "$memStrength%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (memStrength >= 70) EmeraldPrimary else FlameOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            val rowReading = com.example.core.ReadablePronunciation.format(word.word, word.ipa, learningLanguage)
                            if (rowReading.isNotBlank()) {
                                val rowPos = com.example.i18n.UiLocalizer.localizePartOfSpeech(word.partOfSpeech, uiLanguage, rowForms)
                                Text("$rowReading • $rowPos", style = MaterialTheme.typography.bodySmall, color = SkyAzure)
                            }
                            val rowMeaning = com.example.domain.MeaningFormatter.format(
                                rawTranslation = localizedTrans,
                                targetWord = word.word,
                                learningLanguage = learningLanguage,
                                uiLanguage = uiLanguage
                            )
                            Text(rowMeaning.primary, style = MaterialTheme.typography.bodyMedium)
                            if (rowMeaning.secondaryNote != null) {
                                Text(
                                    text = rowMeaning.secondaryNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyAzure,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        IconButton(onClick = { audioManager.speak(word.word, learningLanguage, 1.0f) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak", tint = EmeraldPrimary)
                        }
                    }
                }
            }
        }

        if (totalPages > 1) {
            item {
                Row(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onPageChange(currentPage - 1) },
                        enabled = currentPage > 0,
                        modifier = Modifier.height(48.dp).testTag("vocab_prev_page")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null)
                        Text(strings.backBtn)
                    }
                    Text(
                        text = "${currentPage + 1} / $totalPages",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    OutlinedButton(
                        onClick = { onPageChange(currentPage + 1) },
                        enabled = currentPage + 1 < totalPages,
                        modifier = Modifier.height(48.dp).testTag("vocab_next_page")
                    ) {
                        Text(strings.continueBtn)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordDetailModal(
    word: VocabEntity,
    memoryRecord: MemoryRecordEntity?,
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    aiViewModel: PracticeAiViewModel,
    onToggleFavorite: () -> Unit,
    onToggleDifficult: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val wordAiState by aiViewModel.wordAiState.collectAsStateWithLifecycle()
    val isFav = memoryRecord?.isFavorite == true
    val isDiff = memoryRecord?.isDifficult == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 620.dp)) {
            val detailForms = com.example.core.ReadablePronunciation.resolveForms(word.word, word.forms, word.usageNote, learningLanguage)
            val detailDisplay = com.example.core.ReadablePronunciation.formatDisplayWithArticle(word.word, detailForms, learningLanguage)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = strings.backBtn) }
                Text(detailDisplay, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("word_detail_favorite_btn")
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Sevimli söz",
                        tint = if (isFav) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleDifficult,
                    modifier = Modifier.testTag("word_detail_difficult_btn")
                ) {
                    Icon(
                        imageVector = if (isDiff) Icons.Default.WarningAmber else Icons.Default.Flag,
                        contentDescription = "Çətin söz",
                        tint = if (isDiff) BerryCoral else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(word.cefrLevel, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            val detailReading = com.example.core.ReadablePronunciation.format(word.word, word.ipa, learningLanguage)
            if (detailReading.isNotBlank()) {
                val detailPos = com.example.i18n.UiLocalizer.localizePartOfSpeech(word.partOfSpeech, uiLanguage, detailForms)
                Text("$detailReading • $detailPos • ${word.topic}", style = MaterialTheme.typography.titleSmall, color = SkyAzure)
            }
            Spacer(Modifier.height(10.dp))

            // Natural Human Voice Audio Bar (Edge TTS + Slow + Word-by-Word)
            NaturalAudioControlBar(
                textToSpeak = word.word,
                learningLanguage = learningLanguage,
                audioManager = audioManager,
                strings = strings
            )

            Spacer(Modifier.height(12.dp))
            val primaryTranslation = when (uiLanguage) {
                UiLanguage.AZ, UiLanguage.TR -> word.translationAz
                UiLanguage.EN, UiLanguage.FR, UiLanguage.ES, UiLanguage.IT -> word.translationEn.ifBlank { word.translationAz }
                UiLanguage.RU -> word.translationRu.ifBlank { word.translationAz }
                UiLanguage.DE -> word.translationDe.ifBlank { word.translationAz }
            }
            val formattedDetail = com.example.domain.MeaningFormatter.format(
                rawTranslation = primaryTranslation,
                targetWord = word.word,
                learningLanguage = learningLanguage,
                uiLanguage = uiLanguage
            )
            BulbulCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "${uiLanguage.code.uppercase()}: ${formattedDetail.primary}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (formattedDetail.secondaryNote != null) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SkyAzure.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = formattedDetail.secondaryNote,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = SkyAzure,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (uiLanguage.code == learningLanguage.code && word.translationAz.isNotBlank() && word.translationAz != primaryTranslation) {
                    Spacer(Modifier.height(4.dp))
                    Text("AZ: ${word.translationAz}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (word.exampleSentence.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                BulbulCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.examplesLabel, style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(word.exampleSentence, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        IconButton(onClick = { audioManager.speak(word.exampleSentence, learningLanguage, 0.9f) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = EmeraldPrimary)
                        }
                    }
                    if (word.exampleTranslationAz.isNotBlank()) {
                        Text(word.exampleTranslationAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (word.synonyms.isNotBlank() || word.antonyms.isNotBlank() || word.forms.isNotBlank() || word.usageNote.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                BulbulCard(modifier = Modifier.fillMaxWidth()) {
                    if (word.forms.isNotBlank()) Text("${strings.formsLabel}: ${word.forms}", style = MaterialTheme.typography.bodyMedium)
                    if (word.synonyms.isNotBlank()) Text("${strings.synonymsLabel}: ${word.synonyms}", style = MaterialTheme.typography.bodyMedium)
                    if (word.antonyms.isNotBlank()) Text("${strings.antonymsLabel}: ${word.antonyms}", style = MaterialTheme.typography.bodyMedium)
                    if (word.usageNote.isNotBlank()) Text("${strings.usageNoteLabel}: ${word.usageNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(14.dp))
            BulbulTactileButton(
                text = strings.aiDeepDive,
                containerColor = RoyalPurple,
                lipColor = Color(0xFF6D28D9),
                onClick = { aiViewModel.explainWord(word.word, word.cefrLevel, learningLanguage, uiLanguage) },
                modifier = Modifier.fillMaxWidth().testTag("word_ai_deep_dive_button"),
                leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = Color.White) }
            )

            Spacer(Modifier.height(12.dp))
            when (val st = wordAiState) {
                WordAiState.Idle -> Unit
                WordAiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                        CircularProgressIndicator(Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(strings.mascotLoading)
                    }
                }
                is WordAiState.Error -> {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(st.message, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                    }
                }
                is WordAiState.Success -> {
                    BulbulCard(modifier = Modifier.fillMaxWidth(), borderColor = RoyalPurple) {
                        Text(st.data.meaningSummary, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(6.dp))
                        st.data.polysemySenses.forEach { s -> Text("• $s", style = MaterialTheme.typography.bodyMedium) }
                        if (st.data.collocations.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(st.data.collocations.joinToString("  •  "), style = MaterialTheme.typography.labelLarge, color = SkyAzure)
                        }
                        Spacer(Modifier.height(6.dp))
                        st.data.examplesWithTranslations.forEach { ex -> Text("→ $ex", style = MaterialTheme.typography.bodySmall) }
                        if (st.data.memoryTip.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text("💡 ${st.data.memoryTip}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = EmeraldPrimary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemoryDashboardView(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    memoryRecords: List<MemoryRecordEntity>,
    analytics: MemoryAnalytics,
    onToggleFavorite: (String, Boolean) -> Unit,
    onToggleDifficult: (String, Boolean) -> Unit,
    onStartFlashcards: () -> Unit
) {
    var bandFilter by remember(learningLanguage) { mutableStateOf<MemoryBand?>(null) }
    var srsTagFilter by remember(learningLanguage) { mutableStateOf("ALL") } // ALL, DUE, FAVORITE, DIFFICULT
    val nowMs = remember(memoryRecords) { System.currentTimeMillis() }

    val filteredRecords = remember(memoryRecords, bandFilter, srsTagFilter) {
        memoryRecords.filter { rec ->
            val bandOk = bandFilter == null || MemoryBand.fromStrength(MemoryStrengthEngine.effectiveStrength(rec)) == bandFilter
            val tagOk = when (srsTagFilter) {
                "DUE" -> rec.nextReviewAtMs <= nowMs
                "FAVORITE" -> rec.isFavorite
                "DIFFICULT" -> rec.isDifficult
                else -> true
            }
            bandOk && tagOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BulbulMascot(emotion = MascotEmotion.MEMORY, size = 76.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${strings.averageStrength}: ${analytics.averageStrength}%", style = MaterialTheme.typography.headlineSmall, color = EmeraldPrimary)
                        Text("${strings.dueForReview}: ${analytics.dueNow} • ${strings.masteredCount}: ${analytics.masteredCount}", style = MaterialTheme.typography.bodyMedium)
                        Text("${strings.weakCount}: ${analytics.weakCount}", style = MaterialTheme.typography.bodySmall, color = FlameOrange)
                    }
                }
                Spacer(Modifier.height(12.dp))
                // 6-band Memory distribution bars
                MemoryBand.entries.forEach { band ->
                    val count = analytics.bandCounts[band] ?: 0
                    val ratio = if (analytics.totalTracked == 0) 0f else count.toFloat() / analytics.totalTracked.toFloat()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { bandFilter = if (bandFilter == band) null else band }
                            .padding(vertical = 3.dp)
                    ) {
                        Text(
                            band.label(uiLanguage),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.width(118.dp),
                            color = if (bandFilter == band) SkyAzure else MaterialTheme.colorScheme.onSurface
                        )
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = when (band) {
                                MemoryBand.VERY_WEAK, MemoryBand.WEAK -> BerryCoral
                                MemoryBand.DEVELOPING -> AmberGold
                                else -> EmeraldPrimary
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("$count", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(Modifier.height(10.dp))
                // SRS Smart Filter Chips: All / Due / Favorites / Difficult
                val favCount = memoryRecords.count { it.isFavorite }
                val diffCount = memoryRecords.count { it.isDifficult }
                val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = srsTagFilter == "ALL",
                        onClick = { srsTagFilter = "ALL" },
                        label = { Text("${l.all} (${memoryRecords.size})") },
                        modifier = Modifier.testTag("srs_filter_all")
                    )
                    FilterChip(
                        selected = srsTagFilter == "DUE",
                        onClick = { srsTagFilter = "DUE" },
                        label = { Text("${l.dueForReview} (${analytics.dueNow})") },
                        modifier = Modifier.testTag("srs_filter_due")
                    )
                    FilterChip(
                        selected = srsTagFilter == "FAVORITE",
                        onClick = { srsTagFilter = "FAVORITE" },
                        label = { Text("${l.favorites} ($favCount)") },
                        leadingIcon = { Icon(Icons.Default.Star, null, Modifier.size(16.dp), tint = AmberGold) },
                        modifier = Modifier.testTag("srs_filter_favorite")
                    )
                    FilterChip(
                        selected = srsTagFilter == "DIFFICULT",
                        onClick = { srsTagFilter = "DIFFICULT" },
                        label = { Text("${l.difficult} ($diffCount)") },
                        leadingIcon = { Icon(Icons.Default.WarningAmber, null, Modifier.size(16.dp), tint = BerryCoral) },
                        modifier = Modifier.testTag("srs_filter_difficult")
                    )
                }

                Spacer(Modifier.height(12.dp))
                BulbulTactileButton(
                    text = "Flashcard (${analytics.totalTracked})",
                    enabled = memoryRecords.isNotEmpty(),
                    onClick = onStartFlashcards,
                    containerColor = SkyAzure,
                    lipColor = SkyAzureDark,
                    modifier = Modifier.fillMaxWidth().testTag("memory_start_flashcards"),
                    leadingIcon = { Icon(Icons.Default.Flip, null, tint = Color.White) }
                )
            }
        }

        if (filteredRecords.isEmpty()) {
            item {
                BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, null, tint = SkyAzure)
                        Spacer(Modifier.width(10.dp))
                        Text("Dərs və ya test tamamlayaraq şəxsi yaddaş qrafikinizi qurun.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(filteredRecords, key = { it.id }) { rec ->
                val eff = MemoryStrengthEngine.effectiveStrength(rec)
                BulbulCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.displayTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(rec.translationAz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (rec.exampleSentence.isNotBlank() && rec.exampleSentence != rec.displayTitle) {
                                Text(
                                    rec.exampleSentence,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyAzure,
                                    maxLines = 1
                                )
                            }
                        }
                        IconButton(
                            onClick = { onToggleFavorite(rec.id, !rec.isFavorite) },
                            modifier = Modifier.testTag("srs_fav_${rec.id}")
                        ) {
                            Icon(
                                imageVector = if (rec.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Sevimli",
                                tint = if (rec.isFavorite) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onToggleDifficult(rec.id, !rec.isDifficult) },
                            modifier = Modifier.testTag("srs_diff_${rec.id}")
                        ) {
                            Icon(
                                imageVector = if (rec.isDifficult) Icons.Default.WarningAmber else Icons.Default.Flag,
                                contentDescription = "Çətin",
                                tint = if (rec.isDifficult) BerryCoral else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "$eff%",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (eff >= 70) EmeraldPrimary else if (eff >= 40) AmberGold else BerryCoral,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { eff / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = if (eff >= 70) EmeraldPrimary else if (eff >= 40) AmberGold else BerryCoral
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashcardReviewOverlay(
    records: List<MemoryRecordEntity>,
    strings: AppStrings,
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onRate: (MemoryRecordEntity, FlashcardRating) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    var idx by remember(learningLanguage) { mutableIntStateOf(0) }
    var flipped by remember(learningLanguage) { mutableStateOf(false) }
    var practiceSentence by remember(idx, learningLanguage) { mutableStateOf("") }
    var practiceFeedback by remember(idx, learningLanguage) { mutableStateOf<String?>(null) }

    val card = records.getOrNull(idx)
    if (card == null) {
        onClose()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = strings.backBtn) }
            Text("Flashcards (${idx + 1}/${records.size})", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp)) {
                Text(card.cefrLevel, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }

        BulbulCard(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .height(240.dp)
                .testTag("flashcard_main_card"),
            borderColor = if (flipped) EmeraldPrimary else SkyAzure,
            onClick = { flipped = !flipped }
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (flipped) card.translationAz.ifBlank { card.displayTitle } else card.displayTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (flipped && card.exampleSentence.isNotBlank() && card.exampleSentence != card.displayTitle) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = card.exampleSentence,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkyAzure,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "${MemoryStrengthEngine.effectiveStrength(card)}% • ${strings.tapToFlipLabel}",
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldPrimary
                    )
                }
            }
        }

        // Natural Audio Bar for the flashcard word/sentence
        NaturalAudioControlBar(
            textToSpeak = if (card.exampleSentence.isNotBlank()) card.exampleSentence else card.displayTitle,
            learningLanguage = learningLanguage,
            audioManager = audioManager,
            strings = strings,
            modifier = Modifier.widthIn(max = 560.dp)
        )

        // Context Sentence Practice Box (shown after flip so it never spoils the recall check)
        if (flipped) {
            BulbulCard(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ) {
            Text(
                "Kontekst cümlə məşqi (istəyə bağlı)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SkyAzure
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = practiceSentence,
                onValueChange = {
                    practiceSentence = it
                    practiceFeedback = null
                },
                label = { Text("\"${card.displayTitle}\" sözü ilə qısa cümlə yazın") },
                singleLine = false,
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("flashcard_context_input")
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val trimmed = practiceSentence.trim()
                        val keyToken = card.displayTitle.trim().split(" ").firstOrNull().orEmpty().lowercase()
                        practiceFeedback = when {
                            trimmed.split(Regex("\\s+")).size < 3 -> "Ən azı 3 sözlük tam cümlə yazmağa çalışın."
                            keyToken.length >= 2 && trimmed.lowercase().contains(keyToken) -> "Əla! Hədəf sözü kontekstdə düzgün işlətdiniz."
                            else -> "Yaxşı cəhddir — \"${card.displayTitle}\" sözünü də cümləyə daxil edin."
                        }
                    },
                    enabled = practiceSentence.isNotBlank(),
                    modifier = Modifier.height(48.dp).testTag("flashcard_context_check_btn")
                ) {
                    Icon(Icons.Default.CheckCircle, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cümləni yoxla")
                }
                val feedbackMsg = practiceFeedback
                if (feedbackMsg != null) {
                    Text(
                        text = feedbackMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        }

        Row(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                FlashcardRating.AGAIN to strings.flashcardAgain,
                FlashcardRating.HARD to strings.flashcardHard,
                FlashcardRating.GOOD to strings.flashcardGood,
                FlashcardRating.EASY to strings.flashcardEasy
            ).forEach { (rating, label) ->
                OutlinedButton(
                    onClick = {
                        onRate(card, rating)
                        flipped = false
                        if (idx + 1 < records.size) idx++ else onClose()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

private fun formatIpaDisplay(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    return if (
        (trimmed.startsWith("/") && trimmed.endsWith("/")) ||
        (trimmed.startsWith("[") && trimmed.endsWith("]"))
    ) {
        trimmed
    } else {
        "/${trimmed.trim('/')}/"
    }
}

