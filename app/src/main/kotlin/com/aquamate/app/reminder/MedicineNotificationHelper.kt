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
import com.aquamate.app.data.model.Medicine

object MedicineNotificationHelper {

    const val CHANNEL_ID = "aquamate_medicines_channel"

    const val ACTION_MEDICINE_TAKEN = "com.aquamate.app.ACTION_MEDICINE_TAKEN"
    const val ACTION_MEDICINE_SKIPPED = "com.aquamate.app.ACTION_MEDICINE_SKIPPED"
    const val ACTION_MEDICINE_SNOOZE = "com.aquamate.app.ACTION_MEDICINE_SNOOZE"

    const val EXTRA_MEDICINE_ID = "extra_medicine_id"
    const val EXTRA_MEDICINE_NAME = "extra_medicine_name"
    const val EXTRA_SLOT = "extra_slot"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Medicine & Pill Reminders"
            val descriptionText = "Important reminders to take your prescribed medicines and supplements"
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableLights(true)
                lightColor = Color.MAGENTA
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 150, 300, 150, 300)

                val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val audioAttributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
                setSound(defaultSoundUri, audioAttributes)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showMedicineReminder(
        context: Context,
        medicine: Medicine,
        slot: String = medicine.primarySlot
    ) {
        createNotificationChannel(context)

        val notificationId = (3000 + medicine.id).toInt()

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Mark Taken
        val takenIntent = Intent(context, MedicineActionReceiver::class.java).apply {
            action = ACTION_MEDICINE_TAKEN
            putExtra(EXTRA_MEDICINE_ID, medicine.id)
            putExtra(EXTRA_MEDICINE_NAME, medicine.name)
            putExtra(EXTRA_SLOT, slot)
        }
        val takenPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 1,
            takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Snooze (15m)
        val snoozeIntent = Intent(context, MedicineActionReceiver::class.java).apply {
            action = ACTION_MEDICINE_SNOOZE
            putExtra(EXTRA_MEDICINE_ID, medicine.id)
            putExtra(EXTRA_MEDICINE_NAME, medicine.name)
            putExtra(EXTRA_SLOT, slot)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Skip
        val skipIntent = Intent(context, MedicineActionReceiver::class.java).apply {
            action = ACTION_MEDICINE_SKIPPED
            putExtra(EXTRA_MEDICINE_ID, medicine.id)
            putExtra(EXTRA_MEDICINE_NAME, medicine.name)
            putExtra(EXTRA_SLOT, slot)
        }
        val skipPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 3,
            skipIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val messageText = buildString {
            append("${Medicine.formatSlot(slot)} • Dosage: ${medicine.dosage}")
            if (medicine.instructions.isNotBlank()) {
                append(" • ${medicine.instructions}")
            }
            if (medicine.stockCount in 1..5) {
                append(" (Low stock: ${medicine.stockCount} left)")
            }
        }

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(com.aquamate.app.R.drawable.ic_stat_reminder)
            .setContentTitle("Time for Medicine: ${medicine.name} 💊")
            .setContentText(messageText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                android.R.drawable.checkbox_on_background,
                "Taken",
                takenPendingIntent
            )
            .addAction(
                android.R.drawable.ic_lock_idle_alarm,
                "Snooze (15m)",
                snoozePendingIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Skip",
                skipPendingIntent
            )

        val notificationManager = NotificationManagerCompat.from(context)
        try {
            notificationManager.notify(notificationId, notificationBuilder.build())
        } catch (_: SecurityException) {
            // Permission might have been revoked
        }
    }

    fun dismissNotification(context: Context, medicineId: Long) {
        val notificationId = (3000 + medicineId).toInt()
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancel(notificationId)
    }
}
