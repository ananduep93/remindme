package com.aquamate.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aquamate.app.AquaMateApp
import com.aquamate.app.data.model.Medicine
import com.aquamate.app.data.model.MedicineDoseLog
import com.aquamate.app.data.model.Reminder
import com.aquamate.app.data.model.WaterIntake
import com.aquamate.app.data.preferences.UserPreferences
import com.aquamate.app.data.repository.MedicineScheduleItem
import com.aquamate.app.data.repository.WeeklySummary
import com.aquamate.app.reminder.MedicineNotificationHelper
import com.aquamate.app.reminder.MedicineScheduler
import com.aquamate.app.reminder.NotificationHelper
import com.aquamate.app.reminder.PersonalReminderScheduler
import com.aquamate.app.reminder.ReminderNotificationHelper
import com.aquamate.app.reminder.ReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as AquaMateApp
    private val waterRepository = app.waterRepository
    private val preferencesRepository = app.preferencesRepository
    private val medicineRepository = app.medicineRepository

    val userPreferences: StateFlow<UserPreferences> = preferencesRepository.userPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    private val reminderRepository = app.reminderRepository

    /** Emits today's date (yyyy-MM-dd) and re-emits when the day rolls over, so "today" never goes stale. */
    private val todayKey: kotlinx.coroutines.flow.Flow<String> = flow {
        while (true) {
            emit(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
            delay(30_000)
        }
    }.distinctUntilChanged()

    val todayIntakes: StateFlow<List<WaterIntake>> = todayKey
        .flatMapLatest { waterRepository.getTodayIntakes() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayTotalMl: StateFlow<Int> = todayIntakes.map { list ->
        list.sumOf { it.amountMl }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val allIntakes: StateFlow<List<WaterIntake>> = waterRepository.getAllIntakes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val weeklySummary: StateFlow<WeeklySummary> = combine(allIntakes, userPreferences) { intakes, prefs ->
        waterRepository.calculateWeeklyStats(intakes, prefs.dailyTargetMl)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeeklySummary(emptyList(), 0, 0, 0, 0)
    )

    // Medicine StateFlows
    val allMedicines: StateFlow<List<Medicine>> = medicineRepository.allMedicines
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeMedicines: StateFlow<List<Medicine>> = medicineRepository.activeMedicines
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayMedicineLogs: StateFlow<List<MedicineDoseLog>> = todayKey
        .flatMapLatest { medicineRepository.getTodayLogs() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allMedicineLogs: StateFlow<List<MedicineDoseLog>> = medicineRepository.getAllLogs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayScheduleItems: StateFlow<List<MedicineScheduleItem>> = combine(
        activeMedicines,
        todayMedicineLogs,
        todayKey
    ) { medicines, logs, _ ->
        val currentDayIso = Medicine.getCurrentDayOfWeekIso()
        val todayMeds = medicines.filter { it.isScheduledForDay(currentDayIso) }
        todayMeds.flatMap { med ->
            med.slots.map { slot ->
                val log = logs.firstOrNull { it.medicineId == med.id && it.slot == slot }
                MedicineScheduleItem(med, slot, log)
            }
        }.sortedWith(compareBy({ it.slot }, { it.medicine.name }))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Personal reminders
    val allReminders: StateFlow<List<Reminder>> = reminderRepository.allReminders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** Current day string; Today screen uses it to decide what is done / due. */
    val today: StateFlow<String> = todayKey
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Reminder.todayString()
        )

    private val _lastUndoEvent = MutableStateFlow<String?>(null)
    val lastUndoEvent: StateFlow<String?> = _lastUndoEvent.asStateFlow()

    fun addIntake(amountMl: Int, container: String = "Glass") {
        viewModelScope.launch {
            waterRepository.logIntake(amountMl, container)
            // Push reminder further since user just drank water
            ReminderScheduler.scheduleNextReminder(app)
        }
    }

    fun undoLastIntake() {
        viewModelScope.launch {
            val undone = waterRepository.undoLastIntake()
            if (undone != null) {
                _lastUndoEvent.value = "Removed ${undone.amountMl} ml"
            }
        }
    }

    fun clearUndoEvent() {
        _lastUndoEvent.value = null
    }

    fun deleteIntake(intake: WaterIntake) {
        viewModelScope.launch {
            waterRepository.deleteIntake(intake)
        }
    }

    fun updateDailyTarget(targetMl: Int) {
        viewModelScope.launch {
            preferencesRepository.updateDailyTarget(targetMl)
        }
    }

    fun updateGlassSize(glassSizeMl: Int) {
        viewModelScope.launch {
            preferencesRepository.updateGlassSize(glassSizeMl)
        }
    }

    fun updateReminderInterval(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.updateReminderInterval(minutes)
            ReminderScheduler.scheduleNextReminder(app)
        }
    }

    fun toggleReminders(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setRemindersEnabled(enabled)
            if (enabled) {
                ReminderScheduler.scheduleNextReminder(app)
            } else {
                ReminderScheduler.cancelReminder(app)
                NotificationHelper.dismissNotification(app)
            }
        }
    }

    fun updateWakeTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.updateWakeTime(hour, minute)
            ReminderScheduler.scheduleNextReminder(app)
        }
    }

    fun updateSleepTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.updateSleepTime(hour, minute)
            ReminderScheduler.scheduleNextReminder(app)
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSoundEnabled(enabled)
            val prefs = preferencesRepository.getUserPreferences()
            NotificationHelper.createNotificationChannel(
                app,
                soundEnabled = enabled,
                vibrationEnabled = prefs.vibrationEnabled
            )
        }
    }

    fun toggleVibration(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setVibrationEnabled(enabled)
            val prefs = preferencesRepository.getUserPreferences()
            NotificationHelper.createNotificationChannel(
                app,
                soundEnabled = prefs.soundEnabled,
                vibrationEnabled = enabled
            )
        }
    }

    fun sendTestNotification() {
        viewModelScope.launch {
            val prefs = preferencesRepository.getUserPreferences()
            NotificationHelper.createNotificationChannel(
                app,
                soundEnabled = prefs.soundEnabled,
                vibrationEnabled = prefs.vibrationEnabled
            )
            NotificationHelper.showHydrationReminder(
                context = app,
                title = "Time to hydrate! 💧",
                message = "This is a test notification from AquaMate. Your hydration rhythm is on track!",
                glassSizeMl = prefs.glassSizeMl
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            waterRepository.clearAllData()
            preferencesRepository.resetToDefaults()
            ReminderScheduler.scheduleNextReminder(app)
        }
    }

    // Medicine Actions
    fun addMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val id = medicineRepository.insertMedicine(medicine)
            val inserted = medicine.copy(id = id)
            MedicineScheduler.scheduleMedicine(app, inserted)
        }
    }

    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            medicineRepository.updateMedicine(medicine)
            MedicineScheduler.scheduleMedicine(app, medicine)
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            MedicineScheduler.cancelMedicine(app, medicine.id)
            MedicineNotificationHelper.dismissNotification(app, medicine.id)
            medicineRepository.deleteMedicine(medicine)
            _lastUndoEvent.value = "Deleted ${medicine.name}"
        }
    }

    fun toggleMedicineActive(medicine: Medicine, isActive: Boolean) {
        viewModelScope.launch {
            val updated = medicine.copy(isActive = isActive)
            medicineRepository.updateMedicine(updated)
            if (isActive) {
                MedicineScheduler.scheduleMedicine(app, updated)
            } else {
                MedicineScheduler.cancelMedicine(app, updated.id)
                MedicineNotificationHelper.dismissNotification(app, updated.id)
            }
        }
    }

    fun logMedicineTaken(medicine: Medicine, slot: String) {
        viewModelScope.launch {
            medicineRepository.logDose(medicine, MedicineDoseLog.STATUS_TAKEN, slot)
            MedicineNotificationHelper.dismissNotification(app, medicine.id)
            MedicineScheduler.scheduleMedicine(app, medicine)
            _lastUndoEvent.value = "Marked ${medicine.name} as taken"
        }
    }

    fun logMedicineSkipped(medicine: Medicine, slot: String) {
        viewModelScope.launch {
            medicineRepository.logDose(medicine, MedicineDoseLog.STATUS_SKIPPED, slot)
            MedicineNotificationHelper.dismissNotification(app, medicine.id)
            MedicineScheduler.scheduleMedicine(app, medicine)
            _lastUndoEvent.value = "Marked ${medicine.name} as skipped"
        }
    }

    fun undoMedicineDose(medicineId: Long, slot: String) {
        viewModelScope.launch {
            medicineRepository.undoDose(medicineId, slot)
            _lastUndoEvent.value = "Undid today's dose status"
        }
    }

    fun sendTestMedicineNotification(medicine: Medicine) {
        MedicineNotificationHelper.showMedicineReminder(app, medicine)
    }

    // Personal reminder actions
    fun addReminder(reminder: Reminder) {
        viewModelScope.launch {
            val id = reminderRepository.add(reminder)
            PersonalReminderScheduler.schedule(app, reminder.copy(id = id))
        }
    }

    fun updateReminder(reminder: Reminder) {
        viewModelScope.launch {
            reminderRepository.update(reminder)
            PersonalReminderScheduler.schedule(app, reminder)
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            PersonalReminderScheduler.cancel(app, reminder.id)
            ReminderNotificationHelper.dismiss(app, reminder.id)
            reminderRepository.delete(reminder)
            _lastUndoEvent.value = "Deleted ${reminder.title}"
        }
    }

    fun setReminderDone(reminder: Reminder, done: Boolean) {
        viewModelScope.launch {
            val updated = reminderRepository.markDone(reminder, done)
            ReminderNotificationHelper.dismiss(app, reminder.id)
            PersonalReminderScheduler.schedule(app, updated)
        }
    }

    fun toggleReminderActive(reminder: Reminder, active: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(isActive = active)
            reminderRepository.update(updated)
            if (active) PersonalReminderScheduler.schedule(app, updated)
            else {
                PersonalReminderScheduler.cancel(app, reminder.id)
                ReminderNotificationHelper.dismiss(app, reminder.id)
            }
        }
    }
}
