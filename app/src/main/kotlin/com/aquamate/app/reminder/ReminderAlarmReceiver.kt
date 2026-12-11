package com.aquamate.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aquamate.app.data.local.AquaMateDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Fires when a personal reminder is due: shows the notification and arms the next occurrence. */
class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, -1L)
        if (id == -1L) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val reminder = AquaMateDatabase.getDatabase(context).reminderDao().getById(id)
                if (reminder != null && reminder.isActive && !reminder.isCompleted(com.aquamate.app.data.model.Reminder.todayString())) {
                    ReminderNotificationHelper.show(context, reminder)
                }
                if (reminder != null) PersonalReminderScheduler.schedule(context, reminder)
            } finally {
                pending.finish()
            }
        }
    }
}
