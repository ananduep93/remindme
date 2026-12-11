package com.aquamate.app.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aquamate.app.data.model.Medicine
import com.aquamate.app.data.model.Reminder
import com.aquamate.app.data.preferences.UserPreferences
import com.aquamate.app.data.repository.MedicineScheduleItem
import com.aquamate.app.ui.reminders.categoryColor
import com.aquamate.app.ui.theme.AquaPrimary
import com.aquamate.app.ui.theme.AquaSoft
import com.aquamate.app.ui.theme.BackgroundWhite
import com.aquamate.app.ui.theme.DangerRed
import com.aquamate.app.ui.theme.DividerBorder
import com.aquamate.app.ui.theme.SuccessGreen
import com.aquamate.app.ui.theme.SurfaceWhite
import com.aquamate.app.ui.theme.TextPrimary
import com.aquamate.app.ui.theme.TextSecondary
import com.aquamate.app.ui.theme.TextTertiary
import com.aquamate.app.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** One-screen overview of everything due today: water, medicines and personal reminders. */
@Composable
fun TodayScreen(
    preferences: UserPreferences,
    todayTotalMl: Int,
    medicineItems: List<MedicineScheduleItem>,
    reminders: List<Reminder>,
    today: String,
    onAddWater: (Int) -> Unit,
    onMedicineTaken: (Medicine, String) -> Unit,
    onMedicineSkipped: (Medicine, String) -> Unit,
    onUndoMedicine: (Long, String) -> Unit,
    onSetReminderDone: (Reminder, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val now = remember(today) { System.currentTimeMillis() }
    val greeting = remember(today) {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Hello"
        }
    }
    val dateText = remember(today) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()) }

    // Today's reminders, plus one-time reminders that were missed on an earlier day.
    val dueReminders = reminders.filter { r ->
        r.isActive && (r.occursOn(now) ||
            (r.repeat == Reminder.REPEAT_NONE && !r.isDone && r.nextTriggerAfter(0L)?.let { it < now } == true))
    }.sortedWith(compareBy({ it.isCompleted(today) }, { it.startDateMillis }, { it.hour }, { it.minute }))

    val medsDone = medicineItems.count { !it.isPending }
    val remindersDone = dueReminders.count { it.isCompleted(today) }
    val totalTasks = medicineItems.size + dueReminders.size
    val doneTasks = medsDone + remindersDone
    val progress = if (preferences.dailyTargetMl > 0)
        (todayTotalMl.toFloat() / preferences.dailyTargetMl).coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = modifier.fillMaxSize().background(BackgroundWhite).padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(greeting, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(dateText, fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        }

        // Water
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AquaSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WaterDrop, null, tint = AquaPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Water", fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.weight(1f))
                        Text(
                            "$todayTotalMl / ${preferences.dailyTargetMl} ml",
                            fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = if (progress >= 1f) SuccessGreen else AquaPrimary,
                        trackColor = Color.White,
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { onAddWater(preferences.glassSizeMl) }) {
                        Text("+ ${preferences.glassSizeMl} ml glass")
                    }
                }
            }
        }

        // Summary
        if (totalTasks > 0) {
            item {
                Text(
                    "$doneTasks of $totalTasks done today",
                    fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium
                )
            }
        }

        // Medicines
        item { SectionTitle("Medicines", Icons.Rounded.Medication) }
        if (medicineItems.isEmpty()) {
            item { EmptyLine("No medicines scheduled today") }
        } else {
            items(medicineItems.size) { i ->
                val item = medicineItems[i]
                MedicineRow(item, onMedicineTaken, onMedicineSkipped, onUndoMedicine)
            }
        }

        // Reminders
        item { SectionTitle("Reminders", Icons.Rounded.NotificationsActive) }
        if (dueReminders.isEmpty()) {
            item { EmptyLine("Nothing else due today") }
        } else {
            items(dueReminders.size) { i ->
                val r = dueReminders[i]
                ReminderRow(r, today, onSetReminderDone)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
    }
}

@Composable
private fun EmptyLine(text: String) {
    Text(text, color = TextTertiary, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp))
}

@Composable
private fun MedicineRow(
    item: MedicineScheduleItem,
    onTaken: (Medicine, String) -> Unit,
    onSkipped: (Medicine, String) -> Unit,
    onUndo: (Long, String) -> Unit
) {
    val med = item.medicine
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, DividerBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    med.name, fontWeight = FontWeight.SemiBold, color = if (item.isPending) TextPrimary else TextTertiary,
                    textDecoration = if (item.isTaken) TextDecoration.LineThrough else null
                )
                Text("${item.timeLabel} • ${med.dosage}", fontSize = 12.sp, color = TextSecondary)
                if (med.stockCount in 0..5) {
                    Text(
                        if (med.stockCount == 0) "Out of stock – refill needed" else "Low stock: ${med.stockCount} left",
                        fontSize = 11.sp, color = WarningOrange, fontWeight = FontWeight.Medium
                    )
                }
            }
            when {
                item.isPending -> {
                    OutlinedButton(onClick = { onSkipped(med, item.slot) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("Skip") }
                    Spacer(Modifier.width(6.dp))
                    Button(onClick = { onTaken(med, item.slot) }, contentPadding = PaddingValues(horizontal = 14.dp)) { Text("Taken") }
                }
                else -> {
                    Text(
                        if (item.isTaken) "Taken" else "Skipped", fontSize = 12.sp,
                        color = if (item.isTaken) SuccessGreen else TextSecondary, fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(4.dp))
                    OutlinedButton(onClick = { onUndo(med.id, item.slot) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("Undo") }
                }
            }
        }
    }
}

@Composable
private fun ReminderRow(r: Reminder, today: String, onSetDone: (Reminder, Boolean) -> Unit) {
    val done = r.isCompleted(today)
    val missed = !done && r.repeat == Reminder.REPEAT_NONE &&
        (r.nextTriggerAfter(0L) ?: Long.MAX_VALUE) < System.currentTimeMillis()
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, DividerBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(start = 4.dp, end = 14.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onSetDone(r, !done) }) {
                Icon(
                    if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null,
                    tint = if (done) SuccessGreen else categoryColor(r.category), modifier = Modifier.size(26.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    r.title, fontWeight = FontWeight.SemiBold, color = if (done) TextTertiary else TextPrimary,
                    textDecoration = if (done) TextDecoration.LineThrough else null
                )
                Text(
                    if (missed) "Missed • ${r.formattedStartDate}, ${r.formattedTime}" else "${r.formattedTime} • ${r.category}",
                    fontSize = 12.sp, color = if (missed) DangerRed else TextSecondary
                )
            }
        }
    }
}
