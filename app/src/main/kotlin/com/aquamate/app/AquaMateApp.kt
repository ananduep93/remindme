package com.aquamate.app

import android.app.Application
import com.aquamate.app.data.local.AquaMateDatabase
import com.aquamate.app.data.preferences.UserPreferencesRepository
import com.aquamate.app.data.repository.MedicineRepository
import com.aquamate.app.data.repository.ReminderRepository
import com.aquamate.app.data.repository.WaterRepository
import com.aquamate.app.reminder.PersonalReminderScheduler
import com.aquamate.app.reminder.ReminderNotificationHelper
import com.aquamate.app.reminder.MedicineNotificationHelper
import com.aquamate.app.reminder.MedicineScheduler
import com.aquamate.app.reminder.NotificationHelper
import com.aquamate.app.reminder.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AquaMateApp : Application() {

    lateinit var database: AquaMateDatabase
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var waterRepository: WaterRepository
        private set

    lateinit var medicineRepository: MedicineRepository
        private set

    lateinit var reminderRepository: ReminderRepository
        private set

    override fun onCreate() {
        super.onCreate()

        database = AquaMateDatabase.getDatabase(this)
        preferencesRepository = UserPreferencesRepository(this)
        waterRepository = WaterRepository(database.waterIntakeDao(), preferencesRepository)
        medicineRepository = MedicineRepository(database.medicineDao())
        reminderRepository = ReminderRepository(database.reminderDao())

        // Initialize notification channels and schedules
        MedicineNotificationHelper.createNotificationChannel(this)
        ReminderNotificationHelper.createNotificationChannel(this)

        CoroutineScope(Dispatchers.IO).launch {
            val prefs = preferencesRepository.getUserPreferences()
            NotificationHelper.createNotificationChannel(
                this@AquaMateApp,
                soundEnabled = prefs.soundEnabled,
                vibrationEnabled = prefs.vibrationEnabled
            )

            // Ensure background water reminders are active if enabled
            if (prefs.remindersEnabled) {
                ReminderScheduler.scheduleNextReminder(this@AquaMateApp)
            }

            // Ensure all active medicine reminders are scheduled
            MedicineScheduler.scheduleAllMedicines(this@AquaMateApp)
            PersonalReminderScheduler.scheduleAll(this@AquaMateApp)
        }
    }
}
