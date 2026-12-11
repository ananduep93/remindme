package com.aquamate.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.aquamate.app.data.preferences.UserPreferences
import com.aquamate.app.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object ReminderScheduler {

    const val REQUEST_CODE_REMINDER = 2001

    fun scheduleNextReminder(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val repository = UserPreferencesRepository(context)
            val preferences = repository.getUserPreferences()

            if (!preferences.remindersEnabled) {
                cancelReminder(context)
                return@launch
            }

            val nextTriggerMillis = calculateNextTriggerTime(preferences)
            setAlarm(context, nextTriggerMillis)
        }
    }

    fun scheduleSnooze(context: Context, snoozeMinutes: Int = 30) {
        val triggerAtMillis = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)
        setAlarm(context, triggerAtMillis)
    }

    private fun setAlarm(context: Context, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            // Fallback for strict permission environments
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancelReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_REMINDER,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun calculateNextTriggerTime(preferences: UserPreferences): Long {
        val now = Calendar.getInstance()

        val todayWake = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, preferences.wakeHour)
            set(Calendar.MINUTE, preferences.wakeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val todaySleep = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, preferences.sleepHour)
            set(Calendar.MINUTE, preferences.sleepMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Check if sleep time is numerically less than wake time (e.g. night owl 1 AM sleep, 8 AM wake)
        if (todaySleep.before(todayWake)) {
            todaySleep.add(Calendar.DAY_OF_YEAR, 1)
        }

        val intervalMillis = preferences.reminderIntervalMinutes * 60 * 1000L

        return when {
            // Case 1: Early morning before wake time -> trigger at wake time
            now.before(todayWake) -> {
                todayWake.timeInMillis
            }
            // Case 2: Past sleep time -> trigger tomorrow at wake time
            now.after(todaySleep) -> {
                val tomorrowWake = (todayWake.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                tomorrowWake.timeInMillis
            }
            // Case 3: Currently in active wake window
            else -> {
                val candidateTime = if (preferences.lastDrinkTimestamp > 0 &&
                    (now.timeInMillis - preferences.lastDrinkTimestamp) < intervalMillis
                ) {
                    // Respect recent drink!
                    preferences.lastDrinkTimestamp + intervalMillis
                } else {
                    now.timeInMillis + intervalMillis
                }

                if (candidateTime >= todaySleep.timeInMillis) {
                    val tomorrowWake = (todayWake.clone() as Calendar).apply {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                    tomorrowWake.timeInMillis
                } else {
                    candidateTime
                }
            }
        }
    }
}
