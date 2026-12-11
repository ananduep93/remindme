package com.aquamate.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aquamate.app.data.local.AquaMateDatabase
import com.aquamate.app.data.model.WaterIntake
import com.aquamate.app.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    NotificationHelper.ACTION_DRANK_WATER -> {
                        val repository = UserPreferencesRepository(context)
                        val preferences = repository.getUserPreferences()
                        val amountMl = intent.getIntExtra(NotificationHelper.EXTRA_AMOUNT_ML, preferences.glassSizeMl)

                        val db = AquaMateDatabase.getDatabase(context)
                        val now = System.currentTimeMillis()
                        val todayDateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(now))

                        db.waterIntakeDao().insertIntake(
                            WaterIntake(
                                amountMl = amountMl,
                                timestamp = now,
                                dateString = todayDateString,
                                containerType = "Glass"
                            )
                        )

                        repository.updateLastDrinkTimestamp(now)
                        NotificationHelper.dismissNotification(context)

                        // Reschedule next reminder starting from this drink
                        ReminderScheduler.scheduleNextReminder(context)
                    }

                    NotificationHelper.ACTION_SNOOZE -> {
                        NotificationHelper.dismissNotification(context)
                        // Snooze for 30 minutes
                        ReminderScheduler.scheduleSnooze(context, 30)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
