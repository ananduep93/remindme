package com.aquamate.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aquamate.app.data.model.Medicine
import com.aquamate.app.data.model.MedicineDoseLog
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {

    // Medicines CRUD
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicineById(id: Long)

    @Query("SELECT * FROM medicines ORDER BY hour ASC, minute ASC")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE isActive = 1 ORDER BY hour ASC, minute ASC")
    fun getActiveMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun getMedicineById(id: Long): Medicine?

    @Query("UPDATE medicines SET stockCount = CASE WHEN stockCount > 0 THEN stockCount - 1 ELSE 0 END WHERE id = :id")
    suspend fun decrementStock(id: Long)

    @Query("UPDATE medicines SET stockCount = stockCount + 1 WHERE id = :id")
    suspend fun incrementStock(id: Long)

    @Query("SELECT * FROM medicine_dose_logs WHERE medicineId = :medicineId AND dateString = :dateString AND slot = :slot LIMIT 1")
    suspend fun getLogForDate(medicineId: Long, dateString: String, slot: String): MedicineDoseLog?

    // Dose Logs
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoseLog(log: MedicineDoseLog): Long

    @Delete
    suspend fun deleteDoseLog(log: MedicineDoseLog)

    @Query("DELETE FROM medicine_dose_logs WHERE medicineId = :medicineId AND dateString = :dateString AND slot = :slot")
    suspend fun deleteDoseForDate(medicineId: Long, dateString: String, slot: String)

    @Query("SELECT * FROM medicine_dose_logs WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getLogsForDate(dateString: String): Flow<List<MedicineDoseLog>>

    @Query("SELECT * FROM medicine_dose_logs WHERE medicineId = :medicineId ORDER BY timestamp DESC")
    fun getLogsForMedicine(medicineId: Long): Flow<List<MedicineDoseLog>>

    @Query("SELECT * FROM medicine_dose_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<MedicineDoseLog>>

    @Query("DELETE FROM medicine_dose_logs")
    suspend fun clearAllDoseLogs()
}
