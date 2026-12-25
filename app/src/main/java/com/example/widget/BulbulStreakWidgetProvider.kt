package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.PreferencesManager
import com.example.ui.components.OwlMove
import com.example.ui.components.renderOwlBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Duolingo-style Android home screen streak widget.
 * - Earned today (`streak > 0 && lastStudyDate == todayIso`): happy green owl + emerald glow card.
 * - At risk (`streak > 0 && lastStudyDate != todayIso`): crying green owl + urgent coral warning card.
 * - Zero streak (`streak == 0`): friendly waving owl inviting Day 1.
 */
class BulbulStreakWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                pushUpdate(appContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        updateAll(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> updateAll(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.example.widget.ACTION_REFRESH_STREAK_WIDGET"

        fun updateAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, BulbulStreakWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return

            CoroutineScope(Dispatchers.IO).launch {
                runCatching { pushUpdate(appContext, manager, ids) }
            }
        }

        private suspend fun pushUpdate(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val prefs = PreferencesManager(context).prefsFlow.first()
            val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val streak = prefs.streak.coerceAtLeast(0)
            val isEarnedToday = streak > 0 && prefs.lastStudyDate == todayIso
            val isAtRisk = streak > 0 && prefs.lastStudyDate.isNotBlank() && prefs.lastStudyDate != todayIso
            val copy = widgetCopyFor(prefs.uiLanguage, streak, isEarnedToday, isAtRisk)

            val owlMove: OwlMove
            val owlFrame: Float
            val owlTime: Float
            val cardBgRes: Int
            val pillBgRes: Int
            val pillTextColor: Int
            val countTextColor: Int
            val subtitleColor: Int
            val flameAlpha: Int

            when {
                isAtRisk -> {
                    owlMove = OwlMove.CRYING
                    owlFrame = 18f
                    owlTime = 0.65f
                    cardBgRes = R.drawable.bg_widget_streak_risk
                    pillBgRes = R.drawable.bg_widget_pill_risk
                    pillTextColor = Color.parseColor("#FFFF9275")
                    countTextColor = Color.parseColor("#FFFFFFFF")
                    subtitleColor = Color.parseColor("#F0FFE4DD")
                    flameAlpha = 255
                }
                isEarnedToday -> {
                    owlMove = OwlMove.HAPPY_JUMP
                    owlFrame = 18f
                    owlTime = 0.6f
                    cardBgRes = R.drawable.bg_widget_streak_normal
                    pillBgRes = R.drawable.bg_widget_pill_normal
                    pillTextColor = Color.parseColor("#FF74F7A0")
                    countTextColor = Color.parseColor("#FFFFFFFF")
                    subtitleColor = Color.parseColor("#E6E6F7EC")
                    flameAlpha = 255
                }
                else -> {
                    owlMove = OwlMove.HELLO
                    owlFrame = 18f
                    owlTime = 0.6f
                    cardBgRes = R.drawable.bg_widget_streak_idle
                    pillBgRes = R.drawable.bg_widget_pill_idle
                    pillTextColor = Color.parseColor("#FF80D2FF")
                    countTextColor = Color.parseColor("#FFFFFFFF")
                    subtitleColor = Color.parseColor("#E6E3F0FB")
                    flameAlpha = 180
                }
            }

            // Sized for crisp display while staying safely within RemoteViews Binder limits
            val owlBitmap = renderOwlBitmap(
                move = owlMove,
                sizePx = 256,
                localFrame = owlFrame,
                globalTimeSec = owlTime,
                drawBackdropCircle = false,
                showEffects = true
            )

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                4042,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_bulbul_streak).apply {
                    setInt(R.id.widget_root, "setBackgroundResource", cardBgRes)
                    setInt(R.id.widget_status_pill, "setBackgroundResource", pillBgRes)
                    setTextViewText(R.id.widget_status_pill, copy.badge)
                    setTextColor(R.id.widget_status_pill, pillTextColor)
                    setTextViewText(R.id.widget_streak_count, copy.countText)
                    setTextColor(R.id.widget_streak_count, countTextColor)
                    setTextViewText(R.id.widget_subtitle, copy.subtitle)
                    setTextColor(R.id.widget_subtitle, subtitleColor)
                    setImageViewBitmap(R.id.widget_owl_image, owlBitmap)
                    setInt(R.id.widget_flame_icon, "setImageAlpha", flameAlpha)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                }
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}

private data class StreakWidgetCopy(
    val badge: String,
    val countText: String,
    val subtitle: String
)

private fun widgetCopyFor(
    langCode: String,
    streak: Int,
    isEarnedToday: Boolean,
    isAtRisk: Boolean
): StreakWidgetCopy {
    return when (langCode.lowercase(Locale.ROOT)) {
        "az" -> when {
            isAtRisk -> StreakWidgetCopy(
                badge = "SERİYA TƏHLÜKƏDƏ",
                countText = "$streak gün",
                subtitle = "Bülbül ağlayır! Bu gün dərs et"
            )
            isEarnedToday -> StreakWidgetCopy(
                badge = "BU GÜN TAMAMLANDI",
                countText = "$streak gün",
                subtitle = "Əla! Günlük seriyan qorundu"
            )
            else -> StreakWidgetCopy(
                badge = "GÜNLÜK SERİYA",
                countText = "0 gün",
                subtitle = "1-ci gün seriyasını başlat!"
            )
        }
        "tr" -> when {
            isAtRisk -> StreakWidgetCopy(
                badge = "SERİ TEHLİKEDE",
                countText = "$streak gün",
                subtitle = "Bülbül ağlıyor! Bugün çalış"
            )
            isEarnedToday -> StreakWidgetCopy(
                badge = "BUGÜN TAMAM",
                countText = "$streak gün",
                subtitle = "Harika! Günlük serin güvende"
            )
            else -> StreakWidgetCopy(
                badge = "GÜNLÜK SERİ",
                countText = "0 gün",
                subtitle = "1. gün serini hemen başlat!"
            )
        }
        "ru" -> when {
            isAtRisk -> StreakWidgetCopy(
                badge = "СЕРИЯ ПОД УГРОЗОЙ",
                countText = "$streak дн.",
                subtitle = "Совёнок плачет! Позанимайся"
            )
            isEarnedToday -> StreakWidgetCopy(
                badge = "СЕГОДНЯ ГОТОВО",
                countText = "$streak дн.",
                subtitle = "Супер! Серия сохранена"
            )
            else -> StreakWidgetCopy(
                badge = "СЕРИЯ ДНЕЙ",
                countText = "0 дн.",
                subtitle = "Начни свой первый день!"
            )
        }
        "de" -> when {
            isAtRisk -> StreakWidgetCopy(
                badge = "SERIE IN GEFAHR",
                countText = "$streak Tage",
                subtitle = "Lerne heute, rette deine Serie!"
            )
            isEarnedToday -> StreakWidgetCopy(
                badge = "HEUTE GESCHAFFT",
                countText = "$streak Tage",
                subtitle = "Stark! Deine Serie bleibt sicher"
            )
            else -> StreakWidgetCopy(
                badge = "TAGESSERIE",
                countText = "0 Tage",
                subtitle = "Starte heute Tag 1!"
            )
        }
        else -> when {
            isAtRisk -> StreakWidgetCopy(
                badge = "STREAK AT RISK",
                countText = "$streak day${if (streak == 1) "" else "s"}",
                subtitle = "Practice now to save it!"
            )
            isEarnedToday -> StreakWidgetCopy(
                badge = "DONE FOR TODAY",
                countText = "$streak day${if (streak == 1) "" else "s"}",
                subtitle = "Awesome! Streak kept alive"
            )
            else -> StreakWidgetCopy(
                badge = "DAILY STREAK",
                countText = "0 days",
                subtitle = "Start your Day 1 streak!"
            )
        }
    }
}
