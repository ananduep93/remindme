package com.aquamate.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aquamate_preferences")

data class UserPreferences(
    val dailyTargetMl: Int = 2000,
    val glassSizeMl: Int = 250,
    val reminderIntervalMinutes: Int = 120, // 2 hours
    val remindersEnabled: Boolean = true,
    val wakeHour: Int = 7,
    val wakeMinute: Int = 0,
    val sleepHour: Int = 21,
    val sleepMinute: Int = 0,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val lastDrinkTimestamp: Long = 0L
)

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val DAILY_TARGET = intPreferencesKey("daily_target_ml")
        val GLASS_SIZE = intPreferencesKey("glass_size_ml")
        val REMINDER_INTERVAL = intPreferencesKey("reminder_interval_minutes")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val WAKE_HOUR = intPreferencesKey("wake_hour")
        val WAKE_MINUTE = intPreferencesKey("wake_minute")
        val SLEEP_HOUR = intPreferencesKey("sleep_hour")
        val SLEEP_MINUTE = intPreferencesKey("sleep_minute")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val LAST_DRINK_TIMESTAMP = longPreferencesKey("last_drink_timestamp")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserPreferences(
                dailyTargetMl = preferences[PreferencesKeys.DAILY_TARGET] ?: 2000,
                glassSizeMl = preferences[PreferencesKeys.GLASS_SIZE] ?: 250,
                reminderIntervalMinutes = preferences[PreferencesKeys.REMINDER_INTERVAL] ?: 120,
                remindersEnabled = preferences[PreferencesKeys.REMINDERS_ENABLED] ?: true,
                wakeHour = preferences[PreferencesKeys.WAKE_HOUR] ?: 7,
                wakeMinute = preferences[PreferencesKeys.WAKE_MINUTE] ?: 0,
                sleepHour = preferences[PreferencesKeys.SLEEP_HOUR] ?: 21,
                sleepMinute = preferences[PreferencesKeys.SLEEP_MINUTE] ?: 0,
                vibrationEnabled = preferences[PreferencesKeys.VIBRATION_ENABLED] ?: true,
                soundEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: true,
                lastDrinkTimestamp = preferences[PreferencesKeys.LAST_DRINK_TIMESTAMP] ?: 0L
            )
        }

    suspend fun getUserPreferences(): UserPreferences = userPreferencesFlow.first()

    suspend fun updateDailyTarget(targetMl: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DAILY_TARGET] = targetMl.coerceIn(500, 10000)
        }
    }

    suspend fun updateGlassSize(glassSizeMl: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GLASS_SIZE] = glassSizeMl.coerceIn(50, 2000)
        }
    }

    suspend fun updateReminderInterval(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.REMINDER_INTERVAL] = minutes.coerceIn(15, 720)
        }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.REMINDERS_ENABLED] = enabled
        }
    }

    suspend fun updateWakeTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WAKE_HOUR] = hour.coerceIn(0, 23)
            preferences[PreferencesKeys.WAKE_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun updateSleepTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SLEEP_HOUR] = hour.coerceIn(0, 23)
            preferences[PreferencesKeys.SLEEP_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun updateLastDrinkTimestamp(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_DRINK_TIMESTAMP] = timestamp
        }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
