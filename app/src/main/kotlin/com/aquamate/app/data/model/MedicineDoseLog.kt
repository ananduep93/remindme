package com.aquamate.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "medicine_dose_logs")
data class MedicineDoseLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicineId: Long,
    val medicineName: String,
    val dosage: String,
    val scheduledTime: String, // e.g. "08:00 AM"
    val status: String = STATUS_TAKEN, // "TAKEN", "SKIPPED"
    val dateString: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val timestamp: Long = System.currentTimeMillis(),
    /** Which dose time of the day this entry is for, "HH:mm". */
    @ColumnInfo(defaultValue = "")
    val slot: String = ""
) {
    val formattedTime: String
        get() = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))

    companion object {
        const val STATUS_TAKEN = "TAKEN"
        const val STATUS_SKIPPED = "SKIPPED"
    }
}
