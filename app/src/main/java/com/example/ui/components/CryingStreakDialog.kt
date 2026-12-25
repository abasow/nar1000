package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.UiLanguage
import com.example.ui.theme.FlameOrange

data class StreakWarningCopy(
    val notifTitle: String,
    val notifBody: String,
    val badgeText: String,
    val dialogTitle: String,
    val dialogBody: String,
    val ctaText: String,
    val dismissText: String
)

fun streakWarningCopy(uiLanguage: UiLanguage, streakDays: Int): StreakWarningCopy = when (uiLanguage) {
    UiLanguage.AZ -> StreakWarningCopy(
        notifTitle = "BÜLBÜL ağlayır! Seriyan bitmək üzrədir",
        notifBody = "$streakDays günlük seriyanı itirməmək üçün indi qısa bir dərs et!",
        badgeText = "$streakDays günlük seriya təhlükədədir",
        dialogTitle = "Seriyanı itirməyək!",
        dialogBody = "Bülbül səni gözləyib ağlayır... Cəmi 2 dəqiqəlik dərs edib $streakDays günlük seriyanı xilas et!",
        ctaText = "Seriyanı xilas et",
        dismissText = "Sonra"
    )
    UiLanguage.TR -> StreakWarningCopy(
        notifTitle = "BÜLBÜL ağlıyor! Serin bitmek üzere",
        notifBody = "$streakDays günlük serini kaybetmemek için hemen kısa bir ders yap!",
        badgeText = "$streakDays günlük seri tehlikede",
        dialogTitle = "Serini kaybetmeyelim!",
        dialogBody = "Bülbül seni bekleyip ağlıyor... Sadece 2 dakikalık bir dersle $streakDays günlük serini kurtar!",
        ctaText = "Seriyi kurtar",
        dismissText = "Sonra"
    )
    UiLanguage.RU -> StreakWarningCopy(
        notifTitle = "BÜLBÜL плачет! Серия под угрозой",
        notifBody = "Пройди короткий урок сейчас, чтобы сохранить серию из $streakDays дн.!",
        badgeText = "Серия $streakDays дн. под угрозой",
        dialogTitle = "Не теряй свою серию!",
        dialogBody = "Бюльбюль скучает и плачет... Всего 2 минуты практики спасут твою серию из $streakDays дн.!",
        ctaText = "Спасти серию",
        dismissText = "Позже"
    )
    UiLanguage.DE -> StreakWarningCopy(
        notifTitle = "BÜLBÜL weint! Deine Serie ist in Gefahr",
        notifBody = "Mach jetzt eine kurze Lektion, um deine $streakDays-Tage-Serie zu retten!",
        badgeText = "$streakDays-Tage-Serie in Gefahr",
        dialogTitle = "Rette deine Serie!",
        dialogBody = "Bülbül weint schon... Nur 2 Minuten Üben retten deine $streakDays-Tage-Serie!",
        ctaText = "Serie retten",
        dismissText = "Später"
    )
    else -> StreakWarningCopy(
        notifTitle = "BÜLBÜL is crying! Your streak is ending",
        notifBody = "Take a quick lesson now to keep your $streakDays-day streak alive!",
        badgeText = "$streakDays-day streak at risk",
        dialogTitle = "Don't lose your streak!",
        dialogBody = "Bülbül is crying for you... Just 2 minutes of practice will save your $streakDays-day streak!",
        ctaText = "Save my streak",
        dismissText = "Later"
    )
}

/**
 * Polished home-screen popup dialog featuring the live animated crying green owl mascot
 * when the user's active streak is about to expire today.
 */
@Composable
fun CryingStreakDialog(
    streakDays: Int,
    uiLanguage: UiLanguage,
    onSaveStreak: () -> Unit,
    onDismiss: () -> Unit
) {
    val copy = streakWarningCopy(uiLanguage, streakDays)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .testTag("crying_streak_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, Color(0xFF38B6FF).copy(alpha = 0.45f)),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cool misty-blue emotional header with live animated crying owl
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF38B6FF).copy(alpha = 0.22f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(top = 20.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BulbulMascot(
                        emotion = MascotEmotion.SAD_ENCOURAGE,
                        overrideMove = OwlMove.CRYING,
                        size = 156.dp,
                        showAura = true,
                        interactive = false
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = FlameOrange.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = FlameOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = copy.badgeText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = FlameOrange
                            )
                        }
                    }

                    Text(
                        text = copy.dialogTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = copy.dialogBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(4.dp))

                    BulbulTactileButton(
                        text = copy.ctaText,
                        onClick = onSaveStreak,
                        containerColor = FlameOrange,
                        lipColor = Color(0xFFB54100),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crying_streak_save_btn")
                    )

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("crying_streak_dismiss_btn")
                    ) {
                        Text(
                            text = copy.dismissText,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
