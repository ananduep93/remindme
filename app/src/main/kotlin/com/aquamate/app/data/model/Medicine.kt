package com.aquamate.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar
import java.util.Locale

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val dosage: String = "1 tablet",
    val instructions: String = "Take with water after meal",
    val hour: Int = 8,
    val minute: Int = 0,
    val daysOfWeek: String = "1,2,3,4,5,6,7", // Comma-separated: 1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri, 6=Sat, 7=Sun
    val colorHex: String = "#0284C7", // Cyan/Blue, Green, Purple, Amber, Red
    val stockCount: Int = 30,
    val isActive: Boolean = true,
    /** Additional daily dose times, comma-separated "HH:mm" (the main time is hour/minute). */
    @ColumnInfo(defaultValue = "")
    val extraTimes: String = ""
) {
    /** Every dose time of the day as "HH:mm" keys, sorted, including the main time. */
    val slots: List<String>
        get() = (listOf(slotKey(hour, minute)) +
            extraTimes.split(",").map { it.trim() }.filter { SLOT_REGEX.matches(it) })
            .distinct().sorted()

    val primarySlot: String get() = slotKey(hour, minute)

    val formattedTimes: String get() = slots.joinToString(", ") { formatSlot(it) }

    val dosesPerDay: Int get() = slots.size

    val formattedTime: String
        get() {
            val isPm = hour >= 12
            val displayHour = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            return String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, if (isPm) "PM" else "AM")
        }

    val repeatScheduleDescription: String
        get() {
            val days = daysOfWeek.split(",").filter { it.isNotBlank() }.mapNotNull { it.toIntOrNull() }.toSet()
            return when {
                days.size == 7 -> "Daily"
                days == setOf(1, 2, 3, 4, 5) -> "Weekdays"
                days == setOf(6, 7) -> "Weekends"
                days.isEmpty() -> "No repeat"
                else -> {
                    val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    days.sorted().joinToString(", ") { names.getOrElse(it - 1) { "" } }
                }
            }
        }

    fun isScheduledForDay(dayOfWeekIso: Int): Boolean {
        val days = daysOfWeek.split(",").filter { it.isNotBlank() }.mapNotNull { it.toIntOrNull() }
        return days.contains(dayOfWeekIso)
    }

    companion object {
        private val SLOT_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

        fun slotKey(hour: Int, minute: Int): String = String.format(Locale.US, "%02d:%02d", hour, minute)

        fun formatSlot(slot: String): String {
            val h = slot.substringBefore(":").toIntOrNull() ?: return slot
            val m = slot.substringAfter(":").toIntOrNull() ?: return slot
            val displayHour = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
            return String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, m, if (h >= 12) "PM" else "AM")
        }

        fun getCurrentDayOfWeekIso(): Int {
            // Calendar.DAY_OF_WEEK: Sunday=1, Monday=2 ... Saturday=7
            val cal = Calendar.getInstance()
            return when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                Calendar.SUNDAY -> 7
                else -> 1
            }
        }
    }
}
