package com.aquamate.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aquamate.app.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = UserPreferencesRepository(context)
                val preferences = repository.getUserPreferences()

                if (preferences.remindersEnabled) {
                    val now = Calendar.getInstance()
                    val currentHour = now.get(Calendar.HOUR_OF_DAY)
                    val currentMinute = now.get(Calendar.MINUTE)
                    val currentTotalMinutes = currentHour * 60 + currentMinute

                    val wakeTotalMinutes = preferences.wakeHour * 60 + preferences.wakeMinute
                    val sleepTotalMinutes = preferences.sleepHour * 60 + preferences.sleepMinute

                    val isWithinWindow = if (sleepTotalMinutes > wakeTotalMinutes) {
                        currentTotalMinutes in wakeTotalMinutes..sleepTotalMinutes
                    } else {
                        // Spans midnight
                        currentTotalMinutes >= wakeTotalMinutes || currentTotalMinutes <= sleepTotalMinutes
                    }

                    if (isWithinWindow) {
                        val messages = listOf(
                            "Drink a refreshing glass of water to keep your body fueled! 💧",
                            "Time for a hydration break! Stay focused and refreshed.",
                            "Your daily goal is waiting! A glass of water now does wonders.",
                            "Hydration check! Drink a cup of fresh water now. 🌊",
                            "Listen to your body — have a quick sip of water!"
                        )
                        val message = messages.random()

                        NotificationHelper.createNotificationChannel(
                            context = context,
                            soundEnabled = preferences.soundEnabled,
                            vibrationEnabled = preferences.vibrationEnabled
                        )

                        NotificationHelper.showHydrationReminder(
                            context = context,
                            title = "Time to hydrate! 💧",
                            message = message,
                            glassSizeMl = preferences.glassSizeMl
                        )
                    }

                    // Reschedule for next reminder interval
                    ReminderScheduler.scheduleNextReminder(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
