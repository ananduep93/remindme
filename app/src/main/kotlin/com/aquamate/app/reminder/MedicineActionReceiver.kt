package com.aquamate.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aquamate.app.data.local.AquaMateDatabase
import com.aquamate.app.data.model.MedicineDoseLog
import com.aquamate.app.data.repository.MedicineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MedicineActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getLongExtra(MedicineNotificationHelper.EXTRA_MEDICINE_ID, -1L)
        if (medicineId == -1L) return

        val slot = intent.getStringExtra(MedicineNotificationHelper.EXTRA_SLOT)
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AquaMateDatabase.getDatabase(context)
                val repo = MedicineRepository(db.medicineDao())
                val medicine = repo.getMedicineById(medicineId)

                // Dismiss notification regardless
                MedicineNotificationHelper.dismissNotification(context, medicineId)

                when (intent.action) {
                    MedicineNotificationHelper.ACTION_MEDICINE_TAKEN -> {
                        if (medicine != null) {
                            repo.logDose(medicine, MedicineDoseLog.STATUS_TAKEN, slot ?: medicine.primarySlot)
                            // Reschedule next regular occurrence
                            MedicineScheduler.scheduleMedicine(context, medicine)
                        }
                    }

                    MedicineNotificationHelper.ACTION_MEDICINE_SKIPPED -> {
                        if (medicine != null) {
                            repo.logDose(medicine, MedicineDoseLog.STATUS_SKIPPED, slot ?: medicine.primarySlot)
                            // Reschedule next regular occurrence
                            MedicineScheduler.scheduleMedicine(context, medicine)
                        }
                    }

                    MedicineNotificationHelper.ACTION_MEDICINE_SNOOZE -> {
                        // Reschedule alarm in 15 minutes
                        MedicineScheduler.scheduleSnooze(context, medicineId, slot ?: medicine?.primarySlot ?: "", 15)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
