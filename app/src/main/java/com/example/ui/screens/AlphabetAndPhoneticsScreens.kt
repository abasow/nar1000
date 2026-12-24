package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.AudioSpeechManager
import com.example.data.content.AlphabetAndPhoneticsCatalog
import com.example.data.content.AlphabetLetterInfo
import com.example.data.content.PhoneticExample
import com.example.data.content.PhoneticRuleGroup
import com.example.data.content.PhoneticRuleItem
import com.example.i18n.LearningLanguage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TopicAmber
import com.example.ui.theme.TopicGold
import com.example.ui.theme.TopicInkDark
import com.example.ui.theme.TopicLavender
import com.example.ui.theme.TopicPeriwinkle

private const val PHONETICS_PREFS = "bulbul_phonetics_prefs"

@Immutable
private data class PhoneticsProgressState(
    val learnedLetters: Set<String>,
    val learnedRules: Set<String>
)

@Composable
private fun rememberPhoneticsProgress(language: LearningLanguage): Triple<
    PhoneticsProgressState,
    (String) -> Unit,
    (String) -> Unit
> {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(PHONETICS_PREFS, Context.MODE_PRIVATE)
    }
    val letterKey = "letters_${language.code}"
    val ruleKey = "rules_${language.code}"

    var state by remember(language) {
        mutableStateOf(
            PhoneticsProgressState(
                learnedLetters = prefs.getStringSet(letterKey, emptySet())?.toSet().orEmpty(),
                learnedRules = prefs.getStringSet(ruleKey, emptySet())?.toSet().orEmpty()
            )
        )
    }

    val markLetter: (String) -> Unit = remember(prefs, letterKey) {
        { letter ->
            val updated = state.learnedLetters + letter
            state = state.copy(learnedLetters = updated)
            prefs.edit().putStringSet(letterKey, updated).apply()
        }
    }

    val markRule: (String) -> Unit = remember(prefs, ruleKey) {
        { ruleId ->
            val updated = state.learnedRules + ruleId
            state = state.copy(learnedRules = updated)
            prefs.edit().putStringSet(ruleKey, updated).apply()
        }
    }

    return Triple(state, markLetter, markRule)
}

/**
 * Full-featured "Əlifba" tab matching the sleek pastel Hərflər + Qaydalar experience
 * across English (26), German (30 incl. ä/ö/ü/ß), and Russian (33).
 */
@Composable
fun AlphabetAndRulesTabView(
    learningLanguage: LearningLanguage,
    audioManager: AudioSpeechManager,
    onOpenLetterGamePicker: (letter: String) -> Unit,
    uiLanguage: com.example.i18n.UiLanguage = com.example.i18n.UiLanguage.AZ
) {
    val l = remember(uiLanguage) { com.example.i18n.UiLocalizer.labels(uiLanguage) }
    val letters = remember(learningLanguage) { AlphabetAndPhoneticsCatalog.lettersFor(learningLanguage) }
    val ruleGroups = remember(learningLanguage) { AlphabetAndPhoneticsCatalog.ruleGroupsFor(learningLanguage) }
    val totalRules = remember(ruleGroups) { ruleGroups.sumOf { it.rules.size } }

    val (progress, markLetterDone, markRuleDone) = rememberPhoneticsProgress(learningLanguage)

    var expandLetters by rememberSaveable(learningLanguage) { mutableStateOf(false) }
    var expandRules by rememberSaveable(learningLanguage) { mutableStateOf(false) }

    var activeLetterIndex by remember(learningLanguage) { mutableStateOf<Int?>(null) }
    var activeRuleGroup by remember(learningLanguage) { mutableStateOf<PhoneticRuleGroup?>(null) }
    var activeRuleIndex by remember(learningLanguage) { mutableStateOf<Int?>(null) }

    val learnedLettersCount = remember(letters, progress.learnedLetters) {
        letters.count { it.letter in progress.learnedLetters }
    }
    val learnedRulesCount = remember(ruleGroups, progress.learnedRules) {
        ruleGroups.sumOf { g -> g.rules.count { it.id in progress.learnedRules } }
    }

    val lettersFraction = if (letters.isEmpty()) 0f else learnedLettersCount.toFloat() / letters.size
    val rulesFraction = if (totalRules == 0) 0f else learnedRulesCount.toFloat() / totalRules
    val totalItems = letters.size + totalRules
    val totalDone = learnedLettersCount + learnedRulesCount
    val overallFraction = if (totalItems == 0) 0f else totalDone.toFloat() / totalItems
    val overallPercent = (overallFraction * 100f).toInt()

    val heroGlyph = remember(learningLanguage) {
        when (learningLanguage) {
            LearningLanguage.EN -> "A"
            LearningLanguage.DE -> "Ä"
            LearningLanguage.RU -> "А"
            LearningLanguage.TR -> "Ğ"
            LearningLanguage.ES -> "Ñ"
            LearningLanguage.IT -> "C"
            LearningLanguage.EL -> "Ω"
            LearningLanguage.FR -> "É"
            LearningLanguage.AR -> "ض"
        }
    }

    // Active full-screen Letter Study overlay
    val currentLetterIdx = activeLetterIndex
    if (currentLetterIdx != null && currentLetterIdx in letters.indices) {
        Dialog(
            onDismissRequest = { activeLetterIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            LetterStudyOverlay(
                letters = letters,
                currentIndex = currentLetterIdx,
                language = learningLanguage,
                isLearned = letters[currentLetterIdx].letter in progress.learnedLetters,
                audioManager = audioManager,
                onMarkLearned = { markLetterDone(letters[currentLetterIdx].letter) },
                onNavigate = { nextIdx ->
                    if (nextIdx in letters.indices) activeLetterIndex = nextIdx
                },
                onOpenGames = { letter ->
                    activeLetterIndex = null
                    onOpenLetterGamePicker(letter)
                },
                onClose = { activeLetterIndex = null }
            )
        }
    }

    // Active full-screen Rule Group (2-column IPA cards) or Rule Study overlay
    val currentGroup = activeRuleGroup
    if (currentGroup != null) {
        val currentRuleIdx = activeRuleIndex
        Dialog(
            onDismissRequest = {
                if (currentRuleIdx != null) activeRuleIndex = null else activeRuleGroup = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
        ) {
            if (currentRuleIdx != null && currentRuleIdx in currentGroup.rules.indices) {
                PhoneticsRuleStudyOverlay(
                    group = currentGroup,
                    currentIndex = currentRuleIdx,
                    language = learningLanguage,
                    isLearned = currentGroup.rules[currentRuleIdx].id in progress.learnedRules,
                    audioManager = audioManager,
                    onMarkLearned = { markRuleDone(currentGroup.rules[currentRuleIdx].id) },
                    onNavigate = { nextIdx ->
                        if (nextIdx in currentGroup.rules.indices) activeRuleIndex = nextIdx
                    },
                    onClose = { activeRuleIndex = null }
                )
            } else {
                PhoneticsRuleGroupOverlay(
                    group = currentGroup,
                    learnedRuleIds = progress.learnedRules,
                    audioManager = audioManager,
                    language = learningLanguage,
                    onSelectRule = { idx -> activeRuleIndex = idx },
                    onClose = { activeRuleGroup = null }
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Slim top progress bar matching IMG_2968
        item(key = "overall_progress") {
            Row(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "$overallPercent%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SlimProgressTrack(
                    fraction = overallFraction,
                    trackColor = AmberGold.copy(alpha = 0.22f),
                    fillColor = AmberGold,
                    height = 8.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Card 1: "Hərflər" (Warm Amber/Gold Pastel Card)
        item(key = "letters_hero_card") {
            PhoneticsHeroCard(
                title = l.alphabet,
                count = letters.size,
                countSubtitle = l.alphabet.lowercase(),
                progress = lettersFraction,
                gradientStart = TopicAmber,
                gradientEnd = TopicGold,
                isExpanded = expandLetters,
                testTag = "alpha_letters_card",
                onClick = {
                    expandLetters = !expandLetters
                    if (expandLetters) expandRules = false
                },
                illustration = {
                    LettersHeroIllustration(
                        glyph = heroGlyph,
                        modifier = Modifier.size(width = 146.dp, height = 112.dp)
                    )
                }
            )
        }

        // Expanded letters list ("Aa", "Bb", "Cc"...) matching IMG_2969
        if (expandLetters) {
            itemsIndexed(letters, key = { _, item -> "letter_${item.letter}" }) { idx, item ->
                val isDone = item.letter in progress.learnedLetters
                Surface(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { activeLetterIndex = idx }
                        .testTag("alpha_letter_row_${item.letter}"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isDone) EmeraldPrimary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (item.upper == item.lower) item.upper else "${item.upper}${item.lower}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.ipa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isDone) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "Öyrənilib",
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { audioManager.speak(item.examples.firstOrNull()?.word ?: item.letter, learningLanguage) },
                                    modifier = Modifier.testTag("alpha_letter_speak_${item.letter}")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Səsləndir",
                                        tint = SkyAzure,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        SlimProgressTrack(
                            fraction = if (isDone) 1f else 0f,
                            trackColor = SlateSurfaceVariant,
                            fillColor = AmberGold,
                            height = 7.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Card 2: "Qaydalar" (Lavender/Periwinkle Pastel Card)
        item(key = "rules_hero_card") {
            PhoneticsHeroCard(
                title = l.rules,
                count = totalRules,
                countSubtitle = l.rules.lowercase(),
                progress = rulesFraction,
                gradientStart = TopicLavender,
                gradientEnd = TopicPeriwinkle,
                isExpanded = expandRules,
                testTag = "alpha_rules_card",
                onClick = {
                    expandRules = !expandRules
                    if (expandRules) expandLetters = false
                },
                illustration = {
                    RulesHeroIllustration(
                        modifier = Modifier.size(width = 146.dp, height = 112.dp)
                    )
                }
            )
        }

        // Expanded rules list ("A / 9 qayda", "B / 2 qayda"...) matching IMG_2971
        if (expandRules) {
            items(ruleGroups, key = { "rule_group_${it.key}" }) { group ->
                val doneCount = group.rules.count { it.id in progress.learnedRules }
                val groupFrac = if (group.rules.isEmpty()) 0f else doneCount.toFloat() / group.rules.size
                Surface(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            activeRuleGroup = group
                            activeRuleIndex = null
                        }
                        .testTag("alpha_rule_group_${group.key}"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (doneCount == group.rules.size && group.rules.isNotEmpty()) {
                            EmeraldPrimary.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = group.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (doneCount > 0) "$doneCount / ${group.rules.size} qayda" else "${group.rules.size} qayda",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Mini preview of first IPA symbols
                                val preview = group.rules.take(2).joinToString("  ") { it.ipa }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = TopicLavender.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = preview,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TopicLavender,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Qaydaları aç",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        SlimProgressTrack(
                            fraction = groupFrac,
                            trackColor = SlateSurfaceVariant,
                            fillColor = TopicLavender,
                            height = 7.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun PhoneticsHeroCard(
    title: String,
    count: Int,
    countSubtitle: String,
    progress: Float,
    gradientStart: Color,
    gradientEnd: Color,
    isExpanded: Boolean,
    testTag: String,
    onClick: () -> Unit,
    illustration: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .widthIn(max = 620.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = TopicInkDark
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "Bağla" else "Aç",
                                tint = TopicInkDark.copy(alpha = 0.65f),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Crisp white rounded counter badge matching IMG_2968
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            shadowElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$count",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AmberGoldDark,
                                    lineHeight = 28.sp
                                )
                                Text(
                                    text = countSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TopicInkDark
                                )
                            }
                        }
                    }

                    illustration()
                }

                SlimProgressTrack(
                    fraction = progress,
                    trackColor = TopicInkDark.copy(alpha = 0.16f),
                    fillColor = Color.White.copy(alpha = 0.92f),
                    height = 8.dp,
                    modifier = Modifier.fillMaxWidth(0.72f)
                )
            }
        }
    }
}

/**
 * Full-screen "Hərfi öyrənin" overlay matching IMG_2970.
 */
@Composable
private fun LetterStudyOverlay(
    letters: List<AlphabetLetterInfo>,
    currentIndex: Int,
    language: LearningLanguage,
    isLearned: Boolean,
    audioManager: AudioSpeechManager,
    onMarkLearned: () -> Unit,
    onNavigate: (Int) -> Unit,
    onOpenGames: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val item = letters[currentIndex]
    var exampleIdx by remember(item.letter) { mutableIntStateOf(0) }
    val example = item.examples.getOrElse(exampleIdx) { item.examples.first() }
    val progressFrac = (currentIndex + 1).toFloat() / letters.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal top bar: <  ====progress====  ...
        Row(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("letter_study_back_btn")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Geri",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(30.dp)
                )
            }
            SlimProgressTrack(
                fraction = progressFrac,
                trackColor = AmberGold.copy(alpha = 0.24f),
                fillColor = AmberGold,
                height = 9.dp,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { onOpenGames(item.letter) },
                modifier = Modifier.testTag("letter_study_games_icon_btn")
            ) {
                Icon(
                    Icons.Filled.MoreHoriz,
                    contentDescription = "8 oyunla məşq et",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Hərfi öyrənin",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Large rounded slate card displaying "A a" cleanly
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        audioManager.speak(example.word, language, rate = 0.88f)
                    }
                    .testTag("letter_pair_card"),
                shape = RoundedCornerShape(24.dp),
                color = SlateSurfaceVariant
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (item.upper == item.lower) item.upper else "${item.upper}  ${item.lower}",
                        fontSize = 92.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFFEBF2FA),
                        letterSpacing = 4.sp
                    )
                }
            }

            // IPA + blue circular speaker button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = item.ipa,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = { audioManager.speak(example.word, language, rate = 0.82f) },
                    modifier = Modifier.testTag("letter_ipa_speak_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(SkyAzure, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Tələffüzü dinlə",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Text(
                text = item.shortTypeTagAz,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            // Example word visual white card with left/right chevrons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = {
                        exampleIdx = if (exampleIdx > 0) exampleIdx - 1 else item.examples.lastIndex
                    },
                    enabled = item.examples.size > 1,
                    modifier = Modifier.testTag("letter_example_prev")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Əvvəlki nümunə",
                        tint = if (item.examples.size > 1) MaterialTheme.colorScheme.onSurfaceVariant else Color.Transparent
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(204.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { audioManager.speak(example.word, language) },
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFFFAF9F7),
                    shadowElevation = 6.dp
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = example.emoji,
                            fontSize = 104.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                IconButton(
                    onClick = {
                        exampleIdx = (exampleIdx + 1) % item.examples.size
                    },
                    enabled = item.examples.size > 1,
                    modifier = Modifier.testTag("letter_example_next")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Növbəti nümunə",
                        tint = if (item.examples.size > 1) MaterialTheme.colorScheme.onSurfaceVariant else Color.Transparent
                    )
                }
            }

            // Example word + blue speaker button + AZ meaning
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = highlightWordText(example.word, example.highlightPattern, SkyAzure),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = { audioManager.speak(example.word, language) },
                    modifier = Modifier.testTag("letter_example_speak_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(SkyAzure, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Sözü dinlə",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = example.translationAz,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Helpful AZ phonetic tip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.tipAz,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Bottom CTAs: "8 oyun" + primary "Öyrəndim / Növbəti hərf"
        Row(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { onOpenGames(item.letter) },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("letter_open_games_btn")
            ) {
                Icon(
                    Icons.Filled.Gamepad,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "8 oyun",
                    color = AmberGold,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    onMarkLearned()
                    if (currentIndex < letters.lastIndex) {
                        onNavigate(currentIndex + 1)
                    } else {
                        onClose()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLearned) EmeraldPrimary else SkyAzure,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("letter_next_btn")
            ) {
                Text(
                    text = when {
                        currentIndex < letters.lastIndex && isLearned -> "Növbəti hərf"
                        currentIndex < letters.lastIndex -> "Öyrəndim • Növbəti"
                        else -> "Tamamla ✓"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Full-screen 2-column lavender IPA Rule Picker matching IMG_2972.
 */
@Composable
private fun PhoneticsRuleGroupOverlay(
    group: PhoneticRuleGroup,
    learnedRuleIds: Set<String>,
    audioManager: AudioSpeechManager,
    language: LearningLanguage,
    onSelectRule: (Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val doneCount = group.rules.count { it.id in learnedRuleIds }
    val groupFrac = if (group.rules.isEmpty()) 0f else doneCount.toFloat() / group.rules.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal top bar
        Row(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("rule_group_back_btn")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Geri",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(30.dp)
                )
            }
            SlimProgressTrack(
                fraction = groupFrac,
                trackColor = TopicLavender.copy(alpha = 0.25f),
                fillColor = TopicLavender,
                height = 9.dp,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
        }

        Text(
            text = group.label,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Öyrənmək istədiyin qaydanı seç",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val indexedRules = group.rules.mapIndexed { idx, rule -> idx to rule }
            items(indexedRules.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { (idx, rule) ->
                        val isDone = rule.id in learnedRuleIds
                        PhoneticRuleTileCard(
                            rule = rule,
                            isDone = isDone,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rule_tile_${rule.id}"),
                            onClick = {
                                rule.examples.firstOrNull()?.word?.let {
                                    audioManager.speak(it, language, rate = 0.9f)
                                }
                                onSelectRule(idx)
                            }
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneticRuleTileCard(
    rule: PhoneticRuleItem,
    isDone: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .aspectRatio(0.92f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(TopicPeriwinkle, TopicLavender)))
                .padding(10.dp)
        ) {
            if (isDone) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(22.dp)
                        .background(EmeraldPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Öyrənilib",
                        tint = TopicInkDark,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(2.dp))

                // Soft translucent circular IPA badge matching IMG_2972
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .background(Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rule.ipa,
                        fontSize = when {
                            rule.ipa.length <= 2 -> 38.sp
                            rule.ipa.length <= 4 -> 26.sp
                            else -> 20.sp
                        },
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1
                    )
                }

                // Slim progress bar
                SlimProgressTrack(
                    fraction = if (isDone) 1f else 0f,
                    trackColor = TopicInkDark.copy(alpha = 0.16f),
                    fillColor = Color.White,
                    height = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                )

                // White rounded pill with blue-highlighted target letters
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = buildHighlightedExamplesLine(rule.examples.take(3), SkyAzure),
                        style = MaterialTheme.typography.bodySmall,
                        color = TopicInkDark,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

/**
 * Interactive Rule Study Overlay with audio playback, AZ explanation, and example word list.
 */
@Composable
private fun PhoneticsRuleStudyOverlay(
    group: PhoneticRuleGroup,
    currentIndex: Int,
    language: LearningLanguage,
    isLearned: Boolean,
    audioManager: AudioSpeechManager,
    onMarkLearned: () -> Unit,
    onNavigate: (Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val rule = group.rules[currentIndex]
    val progressFrac = (currentIndex + 1).toFloat() / group.rules.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("rule_study_back_btn")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Geri",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(30.dp)
                )
            }
            SlimProgressTrack(
                fraction = progressFrac,
                trackColor = TopicLavender.copy(alpha = 0.25f),
                fillColor = TopicLavender,
                height = 9.dp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${currentIndex + 1}/${group.rules.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 6.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = rule.titleAz,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            // Big lavender IPA badge card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        rule.examples.firstOrNull()?.word?.let {
                            audioManager.speak(it, language, rate = 0.78f)
                        }
                    },
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(TopicPeriwinkle, TopicLavender)))
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (rule.ipa.startsWith("/") || rule.ipa.startsWith("[")) rule.ipa else "/${rule.ipa.trim('/')}/",
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            color = TopicInkDark
                        )
                        Text(
                            text = "Qrup: ${group.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TopicInkDark.copy(alpha = 0.72f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Səsi dinlə",
                            tint = SkyAzure,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // AZ explanation card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Text(
                    text = rule.explanationAz,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Example word cards with individual audio & highlighted graphemes
            Text(
                text = "Nümunə sözlər",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )

            rule.examples.forEach { ex ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { audioManager.speak(ex.word, language, rate = 0.90f) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = ex.emoji, fontSize = 24.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = highlightWordText(ex.word, ex.highlightPattern, SkyAzure),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = ex.translationAz,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (ex.ipa.isNotBlank()) {
                                    Text(
                                        text = ex.ipa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TopicLavender
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = { audioManager.speak(ex.word, language, rate = 0.80f) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(SkyAzure, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = "Səsləndir",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                onMarkLearned()
                if (currentIndex < group.rules.lastIndex) {
                    onNavigate(currentIndex + 1)
                } else {
                    onClose()
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isLearned) EmeraldPrimary else SkyAzure,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 18.dp)
                .height(52.dp)
                .testTag("rule_study_done_btn")
        ) {
            Text(
                text = when {
                    currentIndex < group.rules.lastIndex && isLearned -> "Növbəti qayda"
                    currentIndex < group.rules.lastIndex -> "Öyrəndim • Növbəti"
                    else -> "Qaydanı tamamla ✓"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SlimProgressTrack(
    fraction: Float,
    trackColor: Color,
    fillColor: Color,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 360),
        label = "phonetics_progress"
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        if (animated > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated.coerceAtLeast(0.03f))
                    .height(height)
                    .clip(CircleShape)
                    .background(fillColor)
            )
        }
    }
}

private fun highlightWordText(word: String, pattern: String, highlightColor: Color): AnnotatedString {
    if (pattern.isBlank()) return AnnotatedString(word)
    val startIdx = word.indexOf(pattern, ignoreCase = true)
    if (startIdx < 0) return AnnotatedString(word)
    return buildAnnotatedString {
        append(word)
        addStyle(
            style = SpanStyle(color = highlightColor, fontWeight = FontWeight.ExtraBold),
            start = startIdx,
            end = (startIdx + pattern.length).coerceAtMost(word.length)
        )
    }
}

private fun buildHighlightedExamplesLine(
    examples: List<PhoneticExample>,
    highlightColor: Color
): AnnotatedString = buildAnnotatedString {
    examples.forEachIndexed { idx, ex ->
        if (idx > 0) append(", ")
        val startOffset = length
        append(ex.word)
        if (ex.highlightPattern.isNotBlank()) {
            val matchIdx = ex.word.indexOf(ex.highlightPattern, ignoreCase = true)
            if (matchIdx >= 0) {
                addStyle(
                    style = SpanStyle(color = highlightColor, fontWeight = FontWeight.ExtraBold),
                    start = startOffset + matchIdx,
                    end = startOffset + (matchIdx + ex.highlightPattern.length).coerceAtMost(ex.word.length)
                )
            }
        }
    }
}

/**
 * Clean custom Canvas spot illustration for the "Hərflər" card:
 * Stylized crisp white letter "A" (or Ä/А) with a playful azure pencil & golden sparkles.
 */
@Composable
private fun LettersHeroIllustration(
    glyph: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft glowing circle backdrop behind the glyph
            drawCircle(
                color = Color.White.copy(alpha = 0.24f),
                radius = h * 0.48f,
                center = Offset(w * 0.62f, h * 0.50f)
            )

            // Playful pencil angled toward the letter
            rotate(degrees = -28f, pivot = Offset(w * 0.26f, h * 0.62f)) {
                val px = w * 0.14f
                val py = h * 0.55f
                val pw = w * 0.30f
                val ph = h * 0.13f

                // Pencil body (SkyAzure)
                drawRoundRect(
                    color = SkyAzure,
                    topLeft = Offset(px, py),
                    size = Size(pw, ph),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Eraser cap
                drawRoundRect(
                    color = Color(0xFFFF7A90),
                    topLeft = Offset(px - pw * 0.14f, py),
                    size = Size(pw * 0.16f, ph),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Wooden tip triangle
                val tip = Path().apply {
                    moveTo(px + pw, py)
                    lineTo(px + pw + ph * 1.15f, py + ph * 0.5f)
                    lineTo(px + pw, py + ph)
                    close()
                }
                drawPath(tip, Color(0xFFFDE6C4))
                val lead = Path().apply {
                    moveTo(px + pw + ph * 0.72f, py + ph * 0.30f)
                    lineTo(px + pw + ph * 1.15f, py + ph * 0.5f)
                    lineTo(px + pw + ph * 0.72f, py + ph * 0.70f)
                    close()
                }
                drawPath(lead, TopicInkDark)
            }

            // Sparkle accents
            drawSparkle(Offset(w * 0.32f, h * 0.22f), 8f, Color.White.copy(alpha = 0.9f))
            drawSparkle(Offset(w * 0.90f, h * 0.26f), 6f, Color.White.copy(alpha = 0.8f))
            drawCircle(
                color = Color.White.copy(alpha = 0.7f),
                radius = 4f,
                center = Offset(w * 0.86f, h * 0.74f)
            )
        }

        // Bold clean white hero glyph overlapping the right side
        Text(
            text = glyph,
            fontSize = 86.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.padding(start = 36.dp)
        )
    }
}

/**
 * Clean custom Canvas spot illustration for the "Qaydalar" card:
 * Open warm golden book with crisp white pages, phonetic accent lines & sparkles.
 */
@Composable
private fun RulesHeroIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = h * 0.48f,
            center = Offset(w * 0.58f, h * 0.52f)
        )

        val cx = w * 0.58f
        val cy = h * 0.58f
        val pageW = w * 0.30f
        val pageH = h * 0.54f

        // Golden book cover shadow/back
        drawRoundRect(
            color = AmberGoldDark,
            topLeft = Offset(cx - pageW - 5f, cy - pageH * 0.5f + 6f),
            size = Size(pageW * 2f + 10f, pageH + 4f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = AmberGold,
            topLeft = Offset(cx - pageW - 6f, cy - pageH * 0.5f + 2f),
            size = Size(pageW * 2f + 12f, pageH + 2f),
            cornerRadius = CornerRadius(14f, 14f)
        )

        // Left white page
        val leftPage = Path().apply {
            moveTo(cx, cy - pageH * 0.46f)
            quadraticTo(cx - pageW * 0.5f, cy - pageH * 0.56f, cx - pageW, cy - pageH * 0.42f)
            lineTo(cx - pageW, cy + pageH * 0.42f)
            quadraticTo(cx - pageW * 0.5f, cy + pageH * 0.30f, cx, cy + pageH * 0.42f)
            close()
        }
        drawPath(leftPage, Color(0xFFFFFCF6))

        // Right white page
        val rightPage = Path().apply {
            moveTo(cx, cy - pageH * 0.46f)
            quadraticTo(cx + pageW * 0.5f, cy - pageH * 0.56f, cx + pageW, cy - pageH * 0.42f)
            lineTo(cx + pageW, cy + pageH * 0.42f)
            quadraticTo(cx + pageW * 0.5f, cy + pageH * 0.30f, cx, cy + pageH * 0.42f)
            close()
        }
        drawPath(rightPage, Color(0xFFF6F2EA))

        // Spine line
        drawLine(
            color = TopicInkDark.copy(alpha = 0.25f),
            start = Offset(cx, cy - pageH * 0.45f),
            end = Offset(cx, cy + pageH * 0.42f),
            strokeWidth = 3f
        )

        // Subtle text lines on pages (with SkyAzure accent bar!)
        val lineStroke = Stroke(width = 4.5f, cap = StrokeCap.Round)
        drawLine(SkyAzure, Offset(cx - pageW * 0.78f, cy - pageH * 0.22f), Offset(cx - pageW * 0.24f, cy - pageH * 0.24f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(TopicInkDark.copy(alpha = 0.22f), Offset(cx - pageW * 0.78f, cy - pageH * 0.04f), Offset(cx - pageW * 0.20f, cy - pageH * 0.06f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(TopicInkDark.copy(alpha = 0.22f), Offset(cx - pageW * 0.78f, cy + pageH * 0.14f), Offset(cx - pageW * 0.36f, cy + pageH * 0.12f), strokeWidth = 4f, cap = StrokeCap.Round)

        drawLine(TopicInkDark.copy(alpha = 0.22f), Offset(cx + pageW * 0.20f, cy - pageH * 0.24f), Offset(cx + pageW * 0.76f, cy - pageH * 0.22f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(AmberGoldDark, Offset(cx + pageW * 0.20f, cy - pageH * 0.06f), Offset(cx + pageW * 0.70f, cy - pageH * 0.04f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(TopicInkDark.copy(alpha = 0.22f), Offset(cx + pageW * 0.20f, cy + pageH * 0.12f), Offset(cx + pageW * 0.62f, cy + pageH * 0.14f), strokeWidth = 4f, cap = StrokeCap.Round)

        // Sound wave arcs & sparkles floating above book
        drawArc(
            color = Color.White.copy(alpha = 0.85f),
            startAngle = 210f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(cx - 26f, h * 0.08f),
            size = Size(52f, 34f),
            style = lineStroke
        )
        drawSparkle(Offset(w * 0.22f, h * 0.24f), 8f, Color.White.copy(alpha = 0.92f))
        drawSparkle(Offset(w * 0.88f, h * 0.20f), 7f, Color.White.copy(alpha = 0.88f))
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius * 1.4f)
        quadraticTo(center.x, center.y, center.x + radius * 1.4f, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius * 1.4f)
        quadraticTo(center.x, center.y, center.x - radius * 1.4f, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius * 1.4f)
        close()
    }
    drawPath(path, color)
}
