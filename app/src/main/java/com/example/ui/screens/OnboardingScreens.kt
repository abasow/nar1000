package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.remote.AuthManager
import com.example.data.remote.AuthResultState
import com.example.i18n.AppStrings
import com.example.i18n.LearningLanguage
import com.example.i18n.UiLanguage
import com.example.ui.components.BulbulCard
import com.example.ui.components.BulbulMascot
import com.example.ui.components.BulbulSlimProgressBar
import com.example.ui.components.BulbulTactileButton
import com.example.ui.components.GoldSpeechBubble
import com.example.ui.components.MascotEmotion
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import kotlinx.coroutines.launch

private fun languageCardPalette(lang: LearningLanguage): Pair<Color, Color> = when (lang) {
    LearningLanguage.EN -> Color(0xFF1D4ED8) to Color(0xFF3B82F6)
    LearningLanguage.DE -> Color(0xFFD97706) to Color(0xFFF59E0B)
    LearningLanguage.RU -> Color(0xFF7C3AED) to Color(0xFFA855F7)
}

private fun languageFlagEmoji(lang: LearningLanguage): String = when (lang) {
    LearningLanguage.EN -> "🇬🇧"
    LearningLanguage.DE -> "🇩🇪"
    LearningLanguage.RU -> "🇷🇺"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeScreen(
    strings: AppStrings,
    uiLanguage: UiLanguage,
    learningLanguage: LearningLanguage,
    onSelectUiLang: (UiLanguage) -> Unit,
    onSelectLearningLang: (LearningLanguage) -> Unit,
    onContinue: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal sleek top progress bar
            BulbulSlimProgressBar(
                progress = 0.25f,
                color = AmberGold,
                height = 5.dp,
                modifier = Modifier.padding(top = 6.dp, bottom = 14.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GoldSpeechBubble(
                    message = strings.mascotWelcome,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                )
                Spacer(Modifier.height(10.dp))
                BulbulMascot(
                    emotion = MascotEmotion.LOGO,
                    size = 132.dp,
                    showAura = true
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "BÜLBÜL",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.welcomeTagline,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                Spacer(Modifier.height(18.dp))

                // Sleek layered vibrant language cards
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.selectLearningLang,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LearningLanguage.entries.forEach { lang ->
                        val selected = lang == learningLanguage
                        val (cStart, cEnd) = languageCardPalette(lang)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        if (selected) listOf(cStart, cEnd)
                                        else listOf(cStart.copy(alpha = 0.72f), cEnd.copy(alpha = 0.58f))
                                    )
                                )
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) AmberGold else Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectLearningLang(lang) }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("welcome_learnlang_${lang.code}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = languageFlagEmoji(lang),
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lang.displayName(uiLanguage),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "A1–C2 • 12 000 söz • 175 bölmə",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                                if (selected) {
                                    Surface(
                                        shape = CircleShape,
                                        color = AmberGold,
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF14202C),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.selectUiLang,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UiLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = lang == uiLanguage,
                                onClick = { onSelectUiLang(lang) },
                                label = { Text(lang.nativeName, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface,
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = lang == uiLanguage,
                                    selectedBorderColor = AmberGold,
                                    borderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.testTag("welcome_uilang_${lang.code}")
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            BulbulTactileButton(
                text = strings.getStarted,
                onClick = onContinue,
                containerColor = SkyAzure,
                lipColor = SkyAzureDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("welcome_start_button"),
                leadingIcon = { Icon(Icons.Default.RocketLaunch, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
            )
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
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            BulbulSlimProgressBar(
                progress = 0.50f,
                color = AmberGold,
                height = 5.dp,
                modifier = Modifier.padding(top = 6.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center
            ) {
                GoldSpeechBubble(
                    message = strings.signInSubtitle,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                )
                Spacer(Modifier.height(12.dp))
                BulbulMascot(emotion = MascotEmotion.HAPPY_FLAP, size = 148.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = strings.signInTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = strings.guestGateBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (errorMsg != null) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BulbulTactileButton(
                    text = if (isLoading) "..." else strings.signInWithGoogle,
                    enabled = !isLoading,
                    containerColor = SkyAzure,
                    lipColor = SkyAzureDark,
                    onClick = {
                        val activity = context as? Activity
                        if (activity == null) {
                            errorMsg = "Activity context required."
                            return@BulbulTactileButton
                        }
                        isLoading = true
                        errorMsg = null
                        scope.launch {
                            when (val res = AuthManager.signInWithGoogleInteractive(activity)) {
                                is AuthResultState.Success -> {
                                    isLoading = false
                                    onSignedIn()
                                }
                                AuthResultState.Cancelled -> isLoading = false
                                is AuthResultState.Error -> {
                                    isLoading = false
                                    errorMsg = res.message
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("google_signin_button"),
                    leadingIcon = {
                        if (isLoading) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Login, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                )

                OutlinedButton(
                    onClick = onSkipGuest,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("skip_guest_button")
                ) {
                    Icon(Icons.Default.PersonOutline, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.skipAsGuest, fontWeight = FontWeight.Bold)
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalAndLangSetupScreen(
    strings: AppStrings,
    currentUiLang: UiLanguage,
    currentLearningLang: LearningLanguage,
    onUiLangChanged: (UiLanguage) -> Unit,
    onCompleted: (LearningLanguage, String, Int) -> Unit
) {
    var selectedLearning by remember(currentLearningLang) { mutableStateOf(currentLearningLang) }
    var selectedGoal by remember { mutableStateOf("daily") }
    var selectedMinutes by remember { mutableIntStateOf(15) }

    val goals = listOf(
        Triple("travel", strings.goalTravel, "✈️"),
        Triple("career", strings.goalCareer, "💼"),
        Triple("study", strings.goalStudy, "🎓"),
        Triple("daily", strings.goalDaily, "💬")
    )

    val minuteOptions = listOf(
        5 to "Yüngül",
        10 to "Normal",
        15 to "Ciddi",
        20 to "İntensiv"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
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
                progress = 0.75f,
                color = AmberGold,
                height = 5.dp,
                modifier = Modifier.padding(top = 6.dp, bottom = 14.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BulbulMascot(emotion = MascotEmotion.TEACHING, size = 68.dp, showAura = false)
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, AmberGold.copy(alpha = 0.78f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = strings.onboardingTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                // Compact learning language picker
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.selectLearningLang, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LearningLanguage.entries.forEach { lang ->
                            val selected = lang == selectedLearning
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedLearning = lang }
                                    .testTag("setup_learn_${lang.code}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) AmberGold else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(languageFlagEmoji(lang), style = MaterialTheme.typography.titleLarge)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        lang.displayName(currentUiLang),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact goal radio rows
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.selectGoal, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    goals.forEach { (id, title, emoji) ->
                        val isSel = selectedGoal == id
                        BulbulCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (isSel) AmberGold else MaterialTheme.colorScheme.outline,
                            containerColor = if (isSel) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSel) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            onClick = { selectedGoal = id }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(emoji, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSel) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 2.dp,
                                            color = if (isSel) AmberGold else MaterialTheme.colorScheme.outline,
                                            shape = CircleShape
                                        )
                                        .background(if (isSel) AmberGold else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSel) Icon(Icons.Default.Check, null, tint = Color(0xFF14202C), modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                // Compact daily minutes rows
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.dailyMinutesTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        minuteOptions.forEach { (min, label) ->
                            val sel = selectedMinutes == min
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedMinutes = min },
                                shape = RoundedCornerShape(14.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                contentColor = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(
                                    width = if (sel) 2.dp else 1.dp,
                                    color = if (sel) AmberGold else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.Timer,
                                        contentDescription = null,
                                        tint = if (sel) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "$min dəq",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (sel) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact UI Language strip
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UiLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = lang == currentUiLang,
                            onClick = { onUiLangChanged(lang) },
                            label = { Text(lang.nativeName, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = lang == currentUiLang,
                                selectedBorderColor = AmberGold,
                                borderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            BulbulTactileButton(
                text = strings.continueBtn,
                containerColor = SkyAzure,
                lipColor = SkyAzureDark,
                onClick = { onCompleted(selectedLearning, selectedGoal, selectedMinutes) },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("onboarding_continue_button")
            )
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
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onStartFromZero) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = strings.backBtn)
                }
                BulbulSlimProgressBar(
                    progress = 0.95f,
                    color = AmberGold,
                    height = 5.dp,
                    modifier = Modifier.weight(1f).padding(end = 16.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center
            ) {
                GoldSpeechBubble(
                    message = strings.placementChoiceTitle,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                )
                Spacer(Modifier.height(12.dp))
                BulbulMascot(emotion = MascotEmotion.EXPLORER, size = 144.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${languageFlagEmoji(learningLanguage)} ${learningLanguage.displayName(uiLanguage)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
                Spacer(Modifier.height(22.dp))

                BulbulCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("placement_start_button"),
                    borderColor = AmberGold,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentPadding = PaddingValues(16.dp),
                    onClick = onStartPlacementTest
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SkyAzure.copy(alpha = 0.18f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Quiz, null, tint = SkyAzure)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = AmberGold,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Tövsiyə olunur",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF14202C),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(strings.takePlacementTest, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                BulbulCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_zero_a1_button"),
                    borderColor = MaterialTheme.colorScheme.outline,
                    contentPadding = PaddingValues(16.dp),
                    onClick = onStartFromZero
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldPrimary.copy(alpha = 0.18f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.RocketLaunch, null, tint = EmeraldPrimary)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(strings.startFromZero, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
        }
    }
}
