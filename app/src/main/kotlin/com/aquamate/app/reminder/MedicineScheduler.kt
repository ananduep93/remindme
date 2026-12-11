package com.aquamate.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.aquamate.app.data.local.AquaMateDatabase
import com.aquamate.app.data.model.Medicine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

object MedicineScheduler {

    const val BASE_MEDICINE_REQUEST_CODE = 50000

    fun scheduleMedicine(context: Context, medicine: Medicine) {
        if (!medicine.isActive) {
            cancelMedicine(context, medicine.id)
            return
        }

        val (triggerAtMillis, slot) = calculateNextTrigger(medicine)
        setAlarm(context, medicine.id, triggerAtMillis, slot)
    }

    fun scheduleSnooze(context: Context, medicineId: Long, slot: String, snoozeMinutes: Int = 15) {
        val triggerAtMillis = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)
        setAlarm(context, medicineId, triggerAtMillis, slot)
    }

    fun cancelMedicine(context: Context, medicineId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, MedicineReminderReceiver::class.java)
        val requestCode = (BASE_MEDICINE_REQUEST_CODE + medicineId).toInt()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun scheduleAllMedicines(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AquaMateDatabase.getDatabase(context)
            val medicines = db.medicineDao().getActiveMedicines().first()
            for (med in medicines) {
                scheduleMedicine(context, med)
            }
        }
    }

    private fun setAlarm(context: Context, medicineId: Long, triggerAtMillis: Long, slot: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, MedicineReminderReceiver::class.java).apply {
            putExtra(MedicineNotificationHelper.EXTRA_MEDICINE_ID, medicineId)
            putExtra(MedicineNotificationHelper.EXTRA_SLOT, slot)
        }
        val requestCode = (BASE_MEDICINE_REQUEST_CODE + medicineId).toInt()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    /** Next dose across all of the medicine's daily times: (trigger millis, "HH:mm" slot). */
    fun calculateNextTrigger(medicine: Medicine): Pair<Long, String> {
        val now = System.currentTimeMillis()
        for (offset in 0..7) {
            val day = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            val dayOfWeekIso = when (day.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                else -> 7
            }
            if (!medicine.isScheduledForDay(dayOfWeekIso)) continue
            for (slot in medicine.slots) {
                val candidate = (day.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, slot.substringBefore(":").toInt())
                    set(Calendar.MINUTE, slot.substringAfter(":").toInt())
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                if (candidate > now) return candidate to slot
            }
        }
        // No matching day in the next week (e.g. no repeat days): fall back to tomorrow at the main time.
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, medicine.hour)
            set(Calendar.MINUTE, medicine.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis to medicine.primarySlot
    }
}
