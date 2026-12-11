package com.aquamate.app.data.repository

import com.aquamate.app.data.local.WaterIntakeDao
import com.aquamate.app.data.model.WaterIntake
import com.aquamate.app.data.preferences.UserPreferences
import com.aquamate.app.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DayIntakeStat(
    val dateString: String,
    val dayOfWeek: String, // "Mon", "Tue", etc.
    val totalMl: Int,
    val targetMl: Int,
    val isGoalAchieved: Boolean
)

data class WeeklySummary(
    val dayStats: List<DayIntakeStat>,
    val averageMl: Int,
    val totalMl: Int,
    val daysGoalMet: Int,
    val currentStreak: Int
)

class WaterRepository(
    private val dao: WaterIntakeDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    val userPreferencesFlow: Flow<UserPreferences> = preferencesRepository.userPreferencesFlow

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun getTodayIntakes(): Flow<List<WaterIntake>> {
        return dao.getIntakesForDate(getTodayDateString())
    }

    fun getTodayTotalMl(): Flow<Int?> {
        return dao.getTotalIntakeForDate(getTodayDateString())
    }

    fun getAllIntakes(): Flow<List<WaterIntake>> {
        return dao.getAllIntakes()
    }

    suspend fun logIntake(amountMl: Int, containerType: String = "Glass"): Long {
        val now = System.currentTimeMillis()
        val intake = WaterIntake(
            amountMl = amountMl,
            timestamp = now,
            dateString = getTodayDateString(),
            containerType = containerType
        )
        preferencesRepository.updateLastDrinkTimestamp(now)
        return dao.insertIntake(intake)
    }

    suspend fun undoLastIntake(): WaterIntake? {
        val latest = dao.getLatestIntake()
        if (latest != null) {
            dao.deleteIntake(latest)
            return latest
        }
        return null
    }

    suspend fun deleteIntake(intake: WaterIntake) {
        dao.deleteIntake(intake)
    }

    suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAllData() {
        dao.clearAll()
    }

    // Helper to calculate 7-day stats from raw list
    fun calculateWeeklyStats(
        allIntakes: List<WaterIntake>,
        dailyTarget: Int
    ): WeeklySummary {
        return WaterStatsCalculator.calculateWeeklyStats(allIntakes, dailyTarget)
    }
}

object WaterStatsCalculator {
    fun calculateWeeklyStats(
        allIntakes: List<WaterIntake>,
        dailyTarget: Int
    ): WeeklySummary {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayNameFormat = SimpleDateFormat("EEE", Locale.getDefault())

        val dayStats = mutableListOf<DayIntakeStat>()

        // Look at the past 7 days (today included)
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val dateStr = dateFormat.format(cal.time)
            val dayName = dayNameFormat.format(cal.time)

            val totalForDay = allIntakes
                .filter { it.dateString == dateStr }
                .sumOf { it.amountMl }

            dayStats.add(
                DayIntakeStat(
                    dateString = dateStr,
                    dayOfWeek = dayName,
                    totalMl = totalForDay,
                    targetMl = dailyTarget,
                    isGoalAchieved = totalForDay >= dailyTarget
                )
            )
        }

        val totalMl = dayStats.sumOf { it.totalMl }
        val averageMl = if (dayStats.isNotEmpty()) totalMl / dayStats.size else 0
        val daysGoalMet = dayStats.count { it.isGoalAchieved }

        // Calculate consecutive streak going back from today (or yesterday if today not reached yet)
        var streak = 0
        val sortedDates = allIntakes.groupBy { it.dateString }
            .mapValues { entry -> entry.value.sumOf { it.amountMl } }

        val checkCal = Calendar.getInstance()
        val todayStr = dateFormat.format(checkCal.time)
        val todayAchieved = (sortedDates[todayStr] ?: 0) >= dailyTarget

        if (todayAchieved) {
            streak++
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
        } else {
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        while (true) {
            val dStr = dateFormat.format(checkCal.time)
            val dayTotal = sortedDates[dStr] ?: 0
            if (dayTotal >= dailyTarget) {
                streak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        return WeeklySummary(
            dayStats = dayStats,
            averageMl = averageMl,
            totalMl = totalMl,
            daysGoalMet = daysGoalMet,
            currentStreak = streak
        )
    }
}
