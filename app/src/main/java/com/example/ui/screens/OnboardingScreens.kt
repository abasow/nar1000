package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AuthManager
import com.example.data.remote.AuthResultState
import com.example.i18n.AppStrings
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulSlimProgressBar
import com.example.ui.components.GoldSpeechBubble
import com.example.ui.components.MascotEmotion
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.SkyAzure
import kotlinx.coroutines.launch

private fun languageCardPalette(lang: LearningLanguage): Pair<Color, Color> = when (lang) {
    LearningLanguage.EN -> Color(0xFF1A438A) to Color(0xFF3E6CB5)
    LearningLanguage.DE -> Color(0xFFD99A00) to Color(0xFFF2B705)
    LearningLanguage.RU -> Color(0xFF9F311B) to Color(0xFFC94426)
    LearningLanguage.TR -> Color(0xFFB83E10) to Color(0xFFE0591C)
    LearningLanguage.ES -> Color(0xFF7B3FA0) to Color(0xFFAB6FD3)
    LearningLanguage.IT -> Color(0xFF0F7A4D) to Color(0xFF28A76E)
    LearningLanguage.EL -> Color(0xFF155A9C) to Color(0xFF3B8AF7)
    LearningLanguage.FR -> Color(0xFF26408B) to Color(0xFF4F6FD6)
    LearningLanguage.AR -> Color(0xFF0B6E4F) to Color(0xFF219E76)
}

private fun languageFlagEmoji(lang: LearningLanguage): String = when (lang) {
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

@Composable
private fun OnboardingPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SkyAzure,
            contentColor = Color.White
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun MascotSpeechRow(
    emotion: MascotEmotion,
    bubbleText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BulbulMascot(emotion = emotion, size = 72.dp, showAura = false)
        GoldSpeechBubble(
            message = bubbleText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SignalStrengthBars(filledBars: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.width(28.dp).height(22.dp)
    ) {
        for (bar in 1..4) {
            val active = bar <= filledBars
            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .height((7 + bar * 3.5).dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (active) SkyAzure else MaterialTheme.colorScheme.outline
                    )
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    onSelectUiLang: (UiLanguage) -> Unit,
    onSelectLearningLang: (LearningLanguage) -> Unit,
    onContinue: () -> Unit
) {
    val ob = remember(uiLanguage) { OnboardingCopy.forLanguage(uiLanguage) }
    var showLangMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier.fillMaxSize().systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Compact top-right interface language switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = AmberGold,
                        letterSpacing = 1.5.sp
                    )
                    Box {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showLangMenu = true }
                                .testTag("welcome_ui_lang_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Translate, null, tint = SkyAzure, modifier = Modifier.size(18.dp))
                                Text(
                                    text = uiLanguage.code.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        DropdownMenu(expanded = showLangMenu, onDismissRequest = { showLangMenu = false }) {
                            UiLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text("${lang.flagEmoji}  ${lang.nativeName}") },
                                    onClick = {
                                        onSelectUiLang(lang)
                                        showLangMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                GoldSpeechBubble(
                    message = ob.introBubble,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                )
                Spacer(Modifier.height(22.dp))
                BulbulMascot(emotion = MascotEmotion.HAPPY_FLAP, size = 164.dp, showAura = true)
                Spacer(Modifier.height(20.dp))
                Text(
                    text = strings.welcomeTagline,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.weight(1.2f))

                OnboardingPillButton(
                    text = strings.continueBtn,
                    onClick = onContinue,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("welcome_start_button")
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun AuthSignInScreen(
    strings: AppStrings,
    onSignedIn: () -> Unit,
    onSkipGuest: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier.fillMaxSize().systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BulbulMascot(emotion = MascotEmotion.IDLE, size = 132.dp, showAura = true)
                Spacer(Modifier.height(18.dp))
                Text(
                    text = strings.signInTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.signInSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))

                if (isLoading) {
                    CircularProgressIndicator(color = SkyAzure)
                } else {
                    Button(
                        onClick = {
                            val act = context as? Activity ?: return@Button
                            isLoading = true
                            errorMsg = null
                            scope.launch {
                                when (val res = AuthManager.signInWithGoogleInteractive(act)) {
                                    is AuthResultState.Success -> {
                                        isLoading = false
                                        onSignedIn()
                                    }
                                    is AuthResultState.Error -> {
                                        isLoading = false
                                        errorMsg = res.message
                                    }
                                    is AuthResultState.Cancelled -> {
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyAzure, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("auth_google_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Login, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.signInWithGoogle, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                    }

                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onSkipGuest,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("auth_skip_guest_button")
                    ) {
                        Icon(Icons.Default.PersonOutline, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.skipAsGuest, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }

                errorMsg?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = strings.guestWarningNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun GoalAndLangSetupScreen(
    strings: AppStrings,
    currentUiLang: UiLanguage,
    currentLearningLang: LearningLanguage,
    onUiLangChanged: (UiLanguage) -> Unit,
    onCompleted: (LearningLanguage, String, Int) -> Unit
) {
    val ob = remember(currentUiLang) { OnboardingCopy.forLanguage(currentUiLang) }
    var step by remember { mutableIntStateOf(0) } // 0..7
    var selectedLearnLang by remember(currentLearningLang) { mutableStateOf(currentLearningLang) }
    var showAllNativeLangs by remember { mutableStateOf(false) }
    var selectedLevelIdx by remember { mutableIntStateOf(0) }
    var selectedMinutes by remember { mutableIntStateOf(10) }
    val selectedReasons = remember { mutableStateListOf("travel") }

    val totalSteps = 8
    val progress = (step + 1).toFloat() / totalSteps.toFloat()

    if (step > 0) {
        BackHandler { step-- }
    }

    val reasonOptions = remember(strings) {
        listOf(
            Triple("travel", "✈️", strings.goalTravel),
            Triple("career", "💼", strings.goalCareer),
            Triple("study", "🎓", strings.goalStudy),
            Triple("daily", "💬", strings.goalDaily)
        )
    }

    val levelOptions = remember(ob) {
        listOf(
            0 to ob.levelZero,
            1 to ob.levelBasics,
            2 to ob.levelSimple,
            3 to ob.levelConfident,
            4 to ob.levelFluent
        )
    }

    val goalOptions = remember(ob) {
        listOf(
            5 to ob.goalRelaxed,
            10 to ob.goalStandard,
            15 to ob.goalSerious,
            20 to ob.goalIntensive
        )
    }

    val weeklyWords = when (selectedMinutes) {
        5 -> 25
        10 -> 50
        15 -> 75
        else -> 100
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier.fillMaxSize().systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                // Top back + warm amber progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (step > 0) step-- },
                        enabled = step > 0,
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = strings.backBtn,
                            tint = if (step > 0) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    BulbulSlimProgressBar(
                        progress = progress,
                        color = AmberGold,
                        height = 8.dp,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (step) {
                        // Step 0: Which language do you want to learn?
                        0 -> {
                            MascotSpeechRow(MascotEmotion.IDLE, ob.whichLangBubble)
                            Spacer(Modifier.height(4.dp))
                            LearningLanguage.entries.forEach { lang ->
                                val (c1, c2) = languageCardPalette(lang)
                                val isSel = lang == selectedLearnLang
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        width = if (isSel) 2.5.dp else 1.dp,
                                        color = if (isSel) AmberGold else MaterialTheme.colorScheme.outline
                                    ),
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { selectedLearnLang = lang }
                                        .testTag("onboarding_learn_lang_${lang.code}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .background(Brush.horizontalGradient(listOf(c1, c2)))
                                            .padding(horizontal = 18.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(languageFlagEmoji(lang), fontSize = 30.sp)
                                        Spacer(Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = lang.displayName(currentUiLang),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = ob.courseMeta(lang),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White.copy(alpha = 0.88f)
                                            )
                                        }
                                        if (isSel) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(AmberGold),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Check, null, tint = Color(0xFF1A1400), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Step 1: What is your native / interface language?
                        1 -> {
                            MascotSpeechRow(MascotEmotion.IDLE, ob.nativeLangBubble)
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(2.dp, AmberGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(currentUiLang.flagEmoji, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AmberGold)
                                    Spacer(Modifier.width(14.dp))
                                    Text(
                                        text = currentUiLang.nativeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Default.Check, null, tint = AmberGold)
                                }
                            }

                            OutlinedButton(
                                onClick = { showAllNativeLangs = !showAllNativeLangs },
                                shape = RoundedCornerShape(24.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text(
                                    text = if (showAllNativeLangs) ob.hideNativeLangs else ob.seeAllNativeLangs,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyAzure
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    if (showAllNativeLangs) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = SkyAzure
                                )
                            }

                            if (showAllNativeLangs) {
                                UiLanguage.entries.forEach { lang ->
                                    val isSel = lang == currentUiLang
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSel) SkyAzure.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            if (isSel) 2.dp else 1.dp,
                                            if (isSel) SkyAzure else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onUiLangChanged(lang) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(lang.code.uppercase(), fontWeight = FontWeight.ExtraBold, color = AmberGold)
                                            Spacer(Modifier.width(12.dp))
                                            Text(lang.nativeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            if (isSel) Icon(Icons.Default.Check, null, tint = SkyAzure)
                                        }
                                    }
                                }
                            }
                        }

                        // Step 2: How well do you know [Language]? (signal bars)
                        2 -> {
                            MascotSpeechRow(
                                MascotEmotion.THINKING,
                                ob.levelQuestionBubble(selectedLearnLang.displayName(currentUiLang))
                            )
                            Spacer(Modifier.height(4.dp))
                            levelOptions.forEach { (bars, label) ->
                                val isSel = selectedLevelIdx == bars
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSel) SkyAzure.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        if (isSel) 2.dp else 1.dp,
                                        if (isSel) SkyAzure else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { selectedLevelIdx = bars }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SignalStrengthBars(filledBars = bars)
                                        Spacer(Modifier.width(16.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Step 3: Daily goal (5/10/15/20 min/day)
                        3 -> {
                            MascotSpeechRow(MascotEmotion.IDLE, ob.dailyGoalBubble)
                            Spacer(Modifier.height(4.dp))
                            goalOptions.forEach { (mins, label) ->
                                val isSel = selectedMinutes == mins
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSel) SkyAzure.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        if (isSel) 2.dp else 1.dp,
                                        if (isSel) SkyAzure else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { selectedMinutes = mins }
                                        .testTag("onboarding_minutes_$mins")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Timer,
                                            null,
                                            tint = if (isSel) SkyAzure else AmberGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(Modifier.width(14.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = ob.minutesShort(mins),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isSel) SkyAzure else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Step 4: Why are you learning [Language]? (multi-select)
                        4 -> {
                            MascotSpeechRow(
                                MascotEmotion.HAPPY_FLAP,
                                ob.reasonBubble(selectedLearnLang.displayName(currentUiLang))
                            )
                            Spacer(Modifier.height(4.dp))
                            reasonOptions.forEach { (key, emoji, title) ->
                                val isSel = key in selectedReasons
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSel) SkyAzure.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        if (isSel) 2.dp else 1.dp,
                                        if (isSel) SkyAzure else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            if (isSel && selectedReasons.size > 1) selectedReasons.remove(key)
                                            else if (!isSel) selectedReasons.add(key)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(emoji, fontSize = 24.sp)
                                        Spacer(Modifier.width(14.dp))
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSel) SkyAzure else MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSel) {
                                                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Step 5: Level-adaptive confirmation bubble
                        5 -> {
                            Spacer(Modifier.height(48.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                GoldSpeechBubble(
                                    message = ob.planReadyBubble(selectedLevelIdx),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                                )
                                Spacer(Modifier.height(26.dp))
                                BulbulMascot(emotion = MascotEmotion.HAPPY_FLAP, size = 156.dp, showAura = true)
                            }
                        }

                        // Step 6: Dynamic words-per-week milestone bubble
                        6 -> {
                            Spacer(Modifier.height(48.dp))
                            val raw = ob.weekWordsBubble(weeklyWords)
                            val highlight = ob.weekWordsHighlight(weeklyWords)
                            val annotated = buildAnnotatedString {
                                val start = raw.indexOf(highlight)
                                if (start >= 0) {
                                    append(raw.substring(0, start))
                                    withStyle(SpanStyle(color = AmberGold, fontWeight = FontWeight.ExtraBold)) {
                                        append(highlight)
                                    }
                                    append(raw.substring(start + highlight.length))
                                } else {
                                    append(raw)
                                }
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(2.dp, AmberGold),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = annotated,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
                                    )
                                }
                                Spacer(Modifier.height(26.dp))
                                BulbulMascot(emotion = MascotEmotion.CELEBRATE, size = 156.dp, showAura = true)
                            }
                        }

                        // Step 7: 3-month milestones
                        else -> {
                            MascotSpeechRow(MascotEmotion.CELEBRATE, ob.threeMonthsBubble)
                            Spacer(Modifier.height(8.dp))
                            val milestones = listOf(
                                Triple(Icons.Default.RecordVoiceOver, ob.milestone1Title, ob.milestone1Sub),
                                Triple(Icons.Default.AutoAwesome, ob.milestone2Title, ob.milestone2Sub),
                                Triple(Icons.Default.LocalFireDepartment, ob.milestone3Title, ob.milestone3Sub)
                            )
                            milestones.forEachIndexed { idx, (icon, title, sub) ->
                                val tint = when (idx) {
                                    0 -> SkyAzure
                                    1 -> EmeraldPrimary
                                    else -> FlameOrange
                                }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(tint.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp))
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                            Spacer(Modifier.height(2.dp))
                                            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                OnboardingPillButton(
                    text = strings.continueBtn,
                    onClick = {
                        if (step < totalSteps - 1) {
                            step++
                        } else {
                            onCompleted(
                                selectedLearnLang,
                                selectedReasons.firstOrNull() ?: "travel",
                                selectedMinutes
                            )
                        }
                    },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("onboarding_continue_button")
                )
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
fun PlacementOrZeroScreen(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    onSpeak: (String, Float) -> Unit,
    onStartPlacementTest: () -> Unit,
    onStartFromZero: () -> Unit
) {
    val ob = remember(uiLanguage) { OnboardingCopy.forLanguage(uiLanguage) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier.fillMaxSize().systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BulbulSlimProgressBar(
                    progress = 1f,
                    color = AmberGold,
                    height = 8.dp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                )

                Spacer(Modifier.weight(0.6f))
                GoldSpeechBubble(
                    message = ob.startPlaceBubble,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                )
                Spacer(Modifier.height(20.dp))
                BulbulMascot(emotion = MascotEmotion.HAPPY_FLAP, size = 140.dp, showAura = true)
                Spacer(Modifier.height(28.dp))

                // Recommended: Start from Zero (A1)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SkyAzure.copy(alpha = 0.14f),
                    border = BorderStroke(2.dp, SkyAzure),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onStartFromZero() }
                        .testTag("start_zero_a1_button")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.RocketLaunch, null, tint = SkyAzure, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = strings.startFromZero,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkyAzure
                            ) {
                                Text(
                                    text = ob.recommendedBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = ob.startFromZeroSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Placement test option
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onStartPlacementTest() }
                        .testTag("placement_start_button")
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Quiz, null, tint = AmberGold, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.takePlacementTest,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = ob.placementSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))
            }
        }
    }
}
