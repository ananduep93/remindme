package com.aquamate.app.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.aquamate.app.MainActivity
import com.aquamate.app.R

object NotificationHelper {

    const val CHANNEL_ID = "aquamate_hydration_reminders_channel"
    const val NOTIFICATION_ID = 1001

    const val ACTION_DRANK_WATER = "com.aquamate.app.ACTION_DRANK_WATER"
    const val ACTION_SNOOZE = "com.aquamate.app.ACTION_SNOOZE"
    const val EXTRA_AMOUNT_ML = "extra_amount_ml"

    fun createNotificationChannel(
        context: Context,
        soundEnabled: Boolean = true,
        vibrationEnabled: Boolean = true
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Hydration Reminders"
            val descriptionText = "Gentle scheduled reminders to stay hydrated throughout the day"
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableLights(true)
                lightColor = Color.CYAN
                enableVibration(vibrationEnabled)
                if (vibrationEnabled) {
                    vibrationPattern = longArrayOf(0, 250, 150, 250)
                } else {
                    vibrationPattern = longArrayOf(0)
                }

                if (soundEnabled) {
                    val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val audioAttributes = AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build()
                    setSound(defaultSoundUri, audioAttributes)
                } else {
                    setSound(null, null)
                }
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showHydrationReminder(
        context: Context,
        title: String = "Time to hydrate! 💧",
        message: String = "Keep your body fresh and energized. Drink a glass of water now!",
        glassSizeMl: Int = 250
    ) {
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // "Drank water" action
        val drankIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_DRANK_WATER
            putExtra(EXTRA_AMOUNT_ML, glassSizeMl)
        }
        val drankPendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            drankIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // "Snooze" action
        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(com.aquamate.app.R.drawable.ic_stat_reminder)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                android.R.drawable.ic_input_add,
                "Drank $glassSizeMl ml",
                drankPendingIntent
            )
            .addAction(
                android.R.drawable.ic_lock_idle_alarm,
                "Snooze (30m)",
                snoozePendingIntent
            )

        val notificationManager = NotificationManagerCompat.from(context)
        try {
            notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build())
        } catch (_: SecurityException) {
            // Permission might have been revoked
        }
    }

    fun dismissNotification(context: Context) {
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancel(NOTIFICATION_ID)
    }
}
