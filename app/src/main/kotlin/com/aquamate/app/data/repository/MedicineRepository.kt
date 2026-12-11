package com.aquamate.app.data.repository

import com.aquamate.app.data.local.MedicineDao
import com.aquamate.app.data.model.Medicine
import com.aquamate.app.data.model.MedicineDoseLog
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One dose time ([slot], "HH:mm") of a medicine on a given day, with its log if already handled. */
data class MedicineScheduleItem(
    val medicine: Medicine,
    val slot: String,
    val todayLog: MedicineDoseLog? = null
) {
    val timeLabel: String get() = Medicine.formatSlot(slot)

    val isTaken: Boolean
        get() = todayLog?.status == MedicineDoseLog.STATUS_TAKEN

    val isSkipped: Boolean
        get() = todayLog?.status == MedicineDoseLog.STATUS_SKIPPED

    val isPending: Boolean
        get() = todayLog == null
}

class MedicineRepository(private val dao: MedicineDao) {

    val allMedicines: Flow<List<Medicine>> = dao.getAllMedicines()
    val activeMedicines: Flow<List<Medicine>> = dao.getActiveMedicines()

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun getTodayLogs(): Flow<List<MedicineDoseLog>> {
        return dao.getLogsForDate(getTodayDateString())
    }

    fun getAllLogs(): Flow<List<MedicineDoseLog>> {
        return dao.getAllLogs()
    }

    suspend fun insertMedicine(medicine: Medicine): Long {
        return dao.insertMedicine(medicine)
    }

    suspend fun updateMedicine(medicine: Medicine) {
        dao.updateMedicine(medicine)
    }

    suspend fun deleteMedicine(medicine: Medicine) {
        dao.deleteMedicine(medicine)
    }

    suspend fun deleteMedicineById(id: Long) {
        dao.deleteMedicineById(id)
    }

    suspend fun getMedicineById(id: Long): Medicine? {
        return dao.getMedicineById(id)
    }

    /** Records a dose for one time slot today (replacing any earlier entry for that slot). */
    suspend fun logDose(
        medicine: Medicine,
        status: String = MedicineDoseLog.STATUS_TAKEN,
        slot: String = medicine.primarySlot
    ): Long {
        val todayStr = getTodayDateString()
        val previous = dao.getLogForDate(medicine.id, todayStr, slot)
        dao.deleteDoseForDate(medicine.id, todayStr, slot)
        // Keep stock consistent when a status is changed (e.g. Taken -> Skipped, Taken -> Taken)
        if (previous?.status == MedicineDoseLog.STATUS_TAKEN && status != MedicineDoseLog.STATUS_TAKEN) {
            dao.incrementStock(medicine.id)
        }

        val log = MedicineDoseLog(
            medicineId = medicine.id,
            medicineName = medicine.name,
            dosage = medicine.dosage,
            scheduledTime = Medicine.formatSlot(slot),
            status = status,
            dateString = todayStr,
            timestamp = System.currentTimeMillis(),
            slot = slot
        )

        if (status == MedicineDoseLog.STATUS_TAKEN && previous?.status != MedicineDoseLog.STATUS_TAKEN) {
            dao.decrementStock(medicine.id)
        }

        return dao.insertDoseLog(log)
    }

    suspend fun undoDose(medicineId: Long, slot: String) {
        val todayStr = getTodayDateString()
        val previous = dao.getLogForDate(medicineId, todayStr, slot)
        dao.deleteDoseForDate(medicineId, todayStr, slot)
        if (previous?.status == MedicineDoseLog.STATUS_TAKEN) {
            dao.incrementStock(medicineId)
        }
    }
}
