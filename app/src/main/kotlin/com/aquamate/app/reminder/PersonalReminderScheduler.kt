package com.aquamate.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.aquamate.app.data.local.AquaMateDatabase
import com.aquamate.app.data.model.Reminder

object PersonalReminderScheduler {

    private const val BASE_REQUEST_CODE = 70000

    private fun pendingIntent(context: Context, id: Long, flags: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            (BASE_REQUEST_CODE + id).toInt(),
            Intent(context, ReminderAlarmReceiver::class.java).apply {
                putExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, id)
            },
            flags or PendingIntent.FLAG_IMMUTABLE
        )

    fun schedule(context: Context, reminder: Reminder) {
        val next = reminder.nextTriggerAfter(System.currentTimeMillis())
        if (next == null) {
            cancel(context, reminder.id)
            return
        }
        setAlarm(context, reminder.id, next)
    }

    fun snooze(context: Context, reminderId: Long, minutes: Int = 15) {
        setAlarm(context, reminderId, System.currentTimeMillis() + minutes * 60_000L)
    }

    fun cancel(context: Context, id: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        pendingIntent(context, id, PendingIntent.FLAG_NO_CREATE)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    /** Re-arms every active reminder (app start, boot, time change). Call off the main thread. */
    suspend fun scheduleAll(context: Context) {
        val dao = AquaMateDatabase.getDatabase(context).reminderDao()
        dao.getActiveOnce().forEach { schedule(context, it) }
    }

    private fun setAlarm(context: Context, id: Long, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = pendingIntent(context, id, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }
}
