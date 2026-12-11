package com.aquamate.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * A general personal reminder (appointment, bill, birthday, task, ...).
 * Water and medicine reminders have their own dedicated models.
 */
@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val notes: String = "",
    val category: String = CATEGORY_PERSONAL,
    /** Date of the first occurrence, as epoch millis (any time of that day). */
    val startDateMillis: Long = System.currentTimeMillis(),
    val hour: Int = 9,
    val minute: Int = 0,
    val repeat: String = REPEAT_NONE,
    val isHighPriority: Boolean = false,
    val isActive: Boolean = true,
    /** One-time reminders: true once completed. */
    val isDone: Boolean = false,
    /** Repeating reminders: yyyy-MM-dd of the last day the user marked it done. */
    val lastDoneDate: String = ""
) {
    val formattedTime: String
        get() {
            val isPm = hour >= 12
            val displayHour = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            return String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, if (isPm) "PM" else "AM")
        }

    val formattedStartDate: String
        get() = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(startDateMillis))

    val repeatLabel: String
        get() = when (repeat) {
            REPEAT_DAILY -> "Every day"
            REPEAT_WEEKLY -> "Every week"
            REPEAT_MONTHLY -> "Every month"
            REPEAT_YEARLY -> "Every year"
            else -> "Once"
        }

    /** Done for the current day/occurrence? */
    fun isCompleted(todayString: String): Boolean =
        if (repeat == REPEAT_NONE) isDone else lastDoneDate == todayString

    /** Next time (millis) this reminder should fire after [after], or null if never again. */
    fun nextTriggerAfter(after: Long): Long? {
        if (!isActive) return null
        if (repeat == REPEAT_NONE) {
            if (isDone) return null
            val t = occurrence(startDateMillis)
            return if (t > after) t else null
        }
        val start = occurrence(startDateMillis)
        if (start > after) return start
        // Walk forward from the start date. Bounded search keeps this cheap.
        val cal = Calendar.getInstance().apply { timeInMillis = startDateMillis }
        val startDay = cal.get(Calendar.DAY_OF_MONTH)
        for (i in 1..4000) {
            when (repeat) {
                REPEAT_DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
                REPEAT_WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                REPEAT_MONTHLY -> {
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    cal.add(Calendar.MONTH, 1)
                    cal.set(Calendar.DAY_OF_MONTH, startDay.coerceAtMost(cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
                }
                REPEAT_YEARLY -> {
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    cal.add(Calendar.YEAR, 1)
                    cal.set(Calendar.DAY_OF_MONTH, startDay.coerceAtMost(cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
                }
                else -> return null
            }
            val t = occurrence(cal.timeInMillis)
            if (t > after) return t
        }
        return null
    }

    /** Does this reminder occur on the calendar day containing [dayMillis]? */
    fun occursOn(dayMillis: Long): Boolean {
        if (!isActive) return false
        val day = Calendar.getInstance().apply { timeInMillis = dayMillis }
        val start = Calendar.getInstance().apply { timeInMillis = startDateMillis }
        val dayKey = day.get(Calendar.YEAR) * 1000 + day.get(Calendar.DAY_OF_YEAR)
        val startKey = start.get(Calendar.YEAR) * 1000 + start.get(Calendar.DAY_OF_YEAR)
        if (dayKey < startKey) return false
        return when (repeat) {
            REPEAT_NONE -> dayKey == startKey
            REPEAT_DAILY -> true
            REPEAT_WEEKLY -> day.get(Calendar.DAY_OF_WEEK) == start.get(Calendar.DAY_OF_WEEK)
            REPEAT_MONTHLY -> {
                val target = start.get(Calendar.DAY_OF_MONTH).coerceAtMost(day.getActualMaximum(Calendar.DAY_OF_MONTH))
                day.get(Calendar.DAY_OF_MONTH) == target
            }
            REPEAT_YEARLY -> {
                val sameMonth = day.get(Calendar.MONTH) == start.get(Calendar.MONTH)
                val target = start.get(Calendar.DAY_OF_MONTH).coerceAtMost(day.getActualMaximum(Calendar.DAY_OF_MONTH))
                sameMonth && day.get(Calendar.DAY_OF_MONTH) == target
            }
            else -> false
        }
    }

    private fun occurrence(dayMillis: Long): Long =
        Calendar.getInstance().apply {
            timeInMillis = dayMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    companion object {
        const val CATEGORY_PERSONAL = "Personal"
        const val CATEGORY_WORK = "Work"
        const val CATEGORY_HEALTH = "Health"
        const val CATEGORY_EXERCISE = "Exercise"
        const val CATEGORY_BILLS = "Bills"
        const val CATEGORY_APPOINTMENT = "Appointment"
        const val CATEGORY_BIRTHDAY = "Birthday"
        const val CATEGORY_SHOPPING = "Shopping"

        val CATEGORIES = listOf(
            CATEGORY_PERSONAL, CATEGORY_WORK, CATEGORY_HEALTH, CATEGORY_EXERCISE,
            CATEGORY_BILLS, CATEGORY_APPOINTMENT, CATEGORY_BIRTHDAY, CATEGORY_SHOPPING
        )

        const val REPEAT_NONE = "NONE"
        const val REPEAT_DAILY = "DAILY"
        const val REPEAT_WEEKLY = "WEEKLY"
        const val REPEAT_MONTHLY = "MONTHLY"
        const val REPEAT_YEARLY = "YEARLY"

        val REPEATS = listOf(
            REPEAT_NONE to "Once",
            REPEAT_DAILY to "Daily",
            REPEAT_WEEKLY to "Weekly",
            REPEAT_MONTHLY to "Monthly",
            REPEAT_YEARLY to "Yearly"
        )

        fun todayString(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}
