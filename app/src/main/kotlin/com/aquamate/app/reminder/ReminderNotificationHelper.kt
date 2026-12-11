package com.aquamate.app.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.aquamate.app.MainActivity
import com.aquamate.app.R
import com.aquamate.app.data.model.Reminder

/** Notifications for general personal reminders (not water / medicine). */
object ReminderNotificationHelper {

    const val CHANNEL_ID = "aquamate_personal_reminders_channel"

    const val ACTION_DONE = "com.aquamate.app.ACTION_REMINDER_DONE"
    const val ACTION_SNOOZE = "com.aquamate.app.ACTION_REMINDER_SNOOZE"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"

    private fun notificationId(id: Long) = (7000 + id).toInt()

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Personal Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Appointments, bills, birthdays and other personal reminders"
                enableVibration(true)
            }
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }

    fun show(context: Context, reminder: Reminder) {
        createNotificationChannel(context)
        val nid = notificationId(reminder.id)

        val open = PendingIntent.getActivity(
            context, nid,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun action(act: String, offset: Int): PendingIntent = PendingIntent.getBroadcast(
            context, nid * 10 + offset,
            Intent(context, ReminderActionReceiver::class.java).apply {
                action = act
                putExtra(EXTRA_REMINDER_ID, reminder.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = buildString {
            append(reminder.category)
            append(" • ").append(reminder.formattedTime)
            if (reminder.notes.isNotBlank()) append("\n").append(reminder.notes)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(reminder.title)
            .setContentText(text.lineSequence().first())
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(
                if (reminder.isHighPriority) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH
            )
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(open)
            .addAction(android.R.drawable.checkbox_on_background, "Done", action(ACTION_DONE, 1))
            .addAction(android.R.drawable.ic_lock_idle_alarm, "Snooze (15m)", action(ACTION_SNOOZE, 2))

        try {
            NotificationManagerCompat.from(context).notify(nid, builder.build())
        } catch (_: SecurityException) {
            // Notification permission revoked
        }
    }

    fun dismiss(context: Context, reminderId: Long) {
        NotificationManagerCompat.from(context).cancel(notificationId(reminderId))
    }
}
