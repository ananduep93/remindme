package com.aquamate.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aquamate.app.data.local.AquaMateDatabase
import com.aquamate.app.data.repository.ReminderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Handles the Done / Snooze buttons on a personal reminder notification. */
class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, -1L)
        if (id == -1L) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderNotificationHelper.dismiss(context, id)
                val repo = ReminderRepository(AquaMateDatabase.getDatabase(context).reminderDao())
                val reminder = repo.getById(id) ?: return@launch
                when (intent.action) {
                    ReminderNotificationHelper.ACTION_DONE -> {
                        val updated = repo.markDone(reminder, true)
                        PersonalReminderScheduler.schedule(context, updated)
                    }
                    ReminderNotificationHelper.ACTION_SNOOZE ->
                        PersonalReminderScheduler.snooze(context, id, 15)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
