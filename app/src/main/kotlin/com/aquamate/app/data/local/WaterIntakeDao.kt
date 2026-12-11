package com.aquamate.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aquamate.app.data.model.WaterIntake
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterIntakeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntake(intake: WaterIntake): Long

    @Delete
    suspend fun deleteIntake(intake: WaterIntake)

    @Query("DELETE FROM water_intake_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM water_intake_logs ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestIntake(): WaterIntake?

    @Query("SELECT * FROM water_intake_logs WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getIntakesForDate(dateString: String): Flow<List<WaterIntake>>

    @Query("SELECT SUM(amountMl) FROM water_intake_logs WHERE dateString = :dateString")
    fun getTotalIntakeForDate(dateString: String): Flow<Int?>

    @Query("SELECT * FROM water_intake_logs WHERE dateString >= :startDate AND dateString <= :endDate ORDER BY timestamp ASC")
    fun getIntakesBetweenDates(startDate: String, endDate: String): Flow<List<WaterIntake>>

    @Query("SELECT * FROM water_intake_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentIntakes(limit: Int = 100): Flow<List<WaterIntake>>

    @Query("SELECT * FROM water_intake_logs ORDER BY timestamp DESC")
    fun getAllIntakes(): Flow<List<WaterIntake>>

    @Query("DELETE FROM water_intake_logs")
    suspend fun clearAll()
}
