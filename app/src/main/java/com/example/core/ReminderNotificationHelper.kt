package com.example.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.components.renderCryingOwlNotificationBitmap

object ReminderNotificationHelper {
    private const val TAG = "BulbulReminder"
    private const val CHANNEL_ID = "bulbul_study_reminders"
    private const val STREAK_CHANNEL_ID = "bulbul_streak_urgent"
    private const val NOTIFICATION_ID = 1001
    private const val STREAK_NOTIFICATION_ID = 1002

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val regular = NotificationChannel(
                CHANNEL_ID,
                "BÜLBÜL Study Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily language practice and streak reminders from BÜLBÜL"
            }
            val urgent = NotificationChannel(
                STREAK_CHANNEL_ID,
                "BÜLBÜL Seriya Xəbərdarlıqları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent streak-saving alerts featuring the crying BÜLBÜL mascot"
            }
            nm.createNotificationChannel(regular)
            nm.createNotificationChannel(urgent)
        }
    }

    private fun hasPostPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun buildOpenAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showReminderNow(
        context: Context,
        title: String,
        body: String,
        useCryingMascot: Boolean = false
    ) {
        if (useCryingMascot) {
            showCryingStreakReminder(context, title, body)
            return
        }
        ensureChannel(context)
        if (!hasPostPermission(context)) return

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(buildOpenAppPendingIntent(context))
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }.onFailure {
            Log.w(TAG, "Failed to post reminder notification: ${it.message}")
        }
    }

    /**
     * Posts a styled high-priority notification with a rendered bitmap of the
     * crying green owl mascot when the learner's streak is about to expire.
     */
    fun showCryingStreakReminder(
        context: Context,
        title: String,
        body: String
    ) {
        ensureChannel(context)
        if (!hasPostPermission(context)) return

        val cryingBitmap: Bitmap? = runCatching {
            renderCryingOwlNotificationBitmap(384)
        }.onFailure {
            Log.w(TAG, "Failed to render crying owl bitmap: ${it.message}")
        }.getOrNull()

        val builder = NotificationCompat.Builder(context, STREAK_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(buildOpenAppPendingIntent(context))
            .setAutoCancel(true)

        if (cryingBitmap != null) {
            builder.setLargeIcon(cryingBitmap)
            builder.setStyle(
                NotificationCompat.BigPictureStyle()
                    .bigPicture(cryingBitmap)
                    .bigLargeIcon(null as Bitmap?)
                    .setBigContentTitle(title)
                    .setSummaryText(body)
            )
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(body))
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(STREAK_NOTIFICATION_ID, builder.build())
        }.onFailure {
            Log.w(TAG, "Failed to post crying streak notification: ${it.message}")
        }
    }
}
