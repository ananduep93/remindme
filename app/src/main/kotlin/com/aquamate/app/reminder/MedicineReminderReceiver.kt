package com.aquamate.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aquamate.app.data.local.AquaMateDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MedicineReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getLongExtra(MedicineNotificationHelper.EXTRA_MEDICINE_ID, -1L)
        if (medicineId == -1L) return

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AquaMateDatabase.getDatabase(context)
                val medicine = db.medicineDao().getMedicineById(medicineId)

                if (medicine != null && medicine.isActive) {
                    val slot = intent.getStringExtra(MedicineNotificationHelper.EXTRA_SLOT)
                        ?.takeIf { it in medicine.slots } ?: medicine.primarySlot
                    MedicineNotificationHelper.showMedicineReminder(context, medicine, slot)
                    // Schedule next occurrence for this medicine
                    MedicineScheduler.scheduleMedicine(context, medicine)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
