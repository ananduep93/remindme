package com.aquamate.app.data.repository

import com.aquamate.app.data.local.ReminderDao
import com.aquamate.app.data.model.Reminder
import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val dao: ReminderDao) {

    val allReminders: Flow<List<Reminder>> = dao.getAll()

    suspend fun add(reminder: Reminder): Long = dao.insert(reminder)

    suspend fun update(reminder: Reminder) = dao.update(reminder)

    suspend fun delete(reminder: Reminder) = dao.delete(reminder)

    suspend fun getById(id: Long): Reminder? = dao.getById(id)

    suspend fun markDone(reminder: Reminder, done: Boolean): Reminder {
        val updated = if (reminder.repeat == Reminder.REPEAT_NONE) {
            reminder.copy(isDone = done)
        } else {
            reminder.copy(lastDoneDate = if (done) Reminder.todayString() else "")
        }
        dao.update(updated)
        return updated
    }
}
