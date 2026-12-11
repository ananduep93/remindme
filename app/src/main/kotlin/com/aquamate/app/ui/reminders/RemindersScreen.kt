package com.aquamate.app.ui.reminders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aquamate.app.data.model.Reminder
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
import java.util.Calendar
import java.util.TimeZone

fun categoryColor(category: String): Color = when (category) {
    Reminder.CATEGORY_WORK -> Color(0xFF6366F1)
    Reminder.CATEGORY_HEALTH -> Color(0xFFEF4444)
    Reminder.CATEGORY_EXERCISE -> Color(0xFF10B981)
    Reminder.CATEGORY_BILLS -> Color(0xFFF59E0B)
    Reminder.CATEGORY_APPOINTMENT -> Color(0xFF8B5CF6)
    Reminder.CATEGORY_BIRTHDAY -> Color(0xFFEC4899)
    Reminder.CATEGORY_SHOPPING -> Color(0xFF14B8A6)
    else -> AquaPrimary
}

private enum class ReminderFilter(val label: String) { UPCOMING("Upcoming"), DONE("Completed"), ALL("All") }

@Composable
fun RemindersScreen(
    reminders: List<Reminder>,
    today: String,
    onAdd: (Reminder) -> Unit,
    onUpdate: (Reminder) -> Unit,
    onDelete: (Reminder) -> Unit,
    onSetDone: (Reminder, Boolean) -> Unit,
    onToggleActive: (Reminder, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(ReminderFilter.UPCOMING) }
    var editing by remember { mutableStateOf<Reminder?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Reminder?>(null) }

    val visible = reminders.filter {
        when (filter) {
            ReminderFilter.UPCOMING -> !it.isCompleted(today)
            ReminderFilter.DONE -> it.isCompleted(today)
            ReminderFilter.ALL -> true
        }
    }

    Box(modifier = modifier.fillMaxSize().background(BackgroundWhite)) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(20.dp))
            Text("Reminders", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(
                "Appointments, bills, birthdays, anything you don't want to forget",
                fontSize = 13.sp, color = TextSecondary
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReminderFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AquaSoft,
                            selectedLabelColor = AquaPrimary
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            if (visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.NotificationsActive, null, tint = TextTertiary, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (filter == ReminderFilter.DONE) "Nothing completed yet" else "No reminders yet",
                            color = TextSecondary, fontWeight = FontWeight.Medium
                        )
                        if (filter != ReminderFilter.DONE) {
                            Text("Tap “New reminder” to add one", color = TextTertiary, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp, top = 4.dp)
                ) {
                    items(visible, key = { it.id }) { r ->
                        ReminderCard(
                            reminder = r,
                            today = today,
                            onClick = { editing = r; showDialog = true },
                            onToggleDone = { onSetDone(r, !r.isCompleted(today)) },
                            onToggleActive = { onToggleActive(r, it) },
                            onDelete = { pendingDelete = r }
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { editing = null; showDialog = true },
            containerColor = AquaPrimary,
            contentColor = Color.White,
            icon = { Icon(Icons.Rounded.Add, null) },
            text = { Text("New reminder") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        )
    }

    if (showDialog) {
        ReminderEditDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { r ->
                if (editing == null) onAdd(r) else onUpdate(r)
                showDialog = false
            }
        )
    }

    pendingDelete?.let { r ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete reminder?") },
            text = { Text("“${r.title}” will be removed and its alarm cancelled.") },
            confirmButton = {
                TextButton(onClick = { onDelete(r); pendingDelete = null }) { Text("Delete", color = DangerRed) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ReminderCard(
    reminder: Reminder,
    today: String,
    onClick: () -> Unit,
    onToggleDone: () -> Unit,
    onToggleActive: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val done = reminder.isCompleted(today)
    val color = categoryColor(reminder.category)
    val overdue = !done && reminder.repeat == Reminder.REPEAT_NONE && reminder.isActive &&
        reminder.nextTriggerAfter(0L)?.let { it < System.currentTimeMillis() } == true

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, DividerBorder)
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleDone) {
                Icon(
                    if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (done) "Mark not done" else "Mark done",
                    tint = if (done) SuccessGreen else color,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(
                    reminder.title,
                    fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                    color = if (done || !reminder.isActive) TextTertiary else TextPrimary,
                    textDecoration = if (done) TextDecoration.LineThrough else null
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${reminder.formattedStartDate} • ${reminder.formattedTime}",
                        fontSize = 12.sp, color = if (overdue) DangerRed else TextSecondary
                    )
                    if (reminder.repeat != Reminder.REPEAT_NONE) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.Repeat, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(reminder.repeatLabel, fontSize = 12.sp, color = TextSecondary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) { Text(reminder.category, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium) }
                    if (reminder.isHighPriority) {
                        Spacer(Modifier.width(6.dp))
                        Text("High priority", fontSize = 11.sp, color = WarningOrange, fontWeight = FontWeight.Medium)
                    }
                    if (overdue) {
                        Spacer(Modifier.width(6.dp))
                        Text("Overdue", fontSize = 11.sp, color = DangerRed, fontWeight = FontWeight.Medium)
                    }
                }
                if (reminder.notes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(reminder.notes, fontSize = 12.sp, color = TextSecondary, maxLines = 2)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(checked = reminder.isActive, onCheckedChange = onToggleActive, modifier = Modifier.padding(end = 4.dp))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = TextTertiary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderEditDialog(
    initial: Reminder?,
    onDismiss: () -> Unit,
    onSave: (Reminder) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: Reminder.CATEGORY_PERSONAL) }
    var repeat by remember { mutableStateOf(initial?.repeat ?: Reminder.REPEAT_NONE) }
    var highPriority by remember { mutableStateOf(initial?.isHighPriority ?: false) }
    var dateMillis by remember { mutableStateOf(initial?.startDateMillis ?: System.currentTimeMillis()) }
    var hour by remember { mutableStateOf(initial?.hour ?: (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) + 1).coerceAtMost(23)) }
    var minute by remember { mutableStateOf(initial?.minute ?: 0) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }

    val preview = Reminder(title = title, startDateMillis = dateMillis, hour = hour, minute = minute)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New reminder" else "Edit reminder") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it; titleError = false },
                    label = { Text("What should I remind you?") },
                    isError = titleError,
                    supportingText = if (titleError) ({ Text("Please enter a title") }) else null,
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showDate = true }, modifier = Modifier.weight(1f)) {
                        Text(preview.formattedStartDate, maxLines = 1)
                    }
                    OutlinedButton(onClick = { showTime = true }, modifier = Modifier.weight(1f)) {
                        Text(preview.formattedTime)
                    }
                }
                Text("Repeat", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                ChipRow(Reminder.REPEATS.map { it.second }, Reminder.REPEATS.indexOfFirst { it.first == repeat }) {
                    repeat = Reminder.REPEATS[it].first
                }
                Text("Category", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                ChipRow(Reminder.CATEGORIES, Reminder.CATEGORIES.indexOf(category)) { category = Reminder.CATEGORIES[it] }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("High priority", Modifier.weight(1f))
                    Switch(checked = highPriority, onCheckedChange = { highPriority = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) { titleError = true; return@TextButton }
                val base = initial ?: Reminder(title = "")
                onSave(
                    base.copy(
                        title = title.trim(), notes = notes.trim(), category = category,
                        startDateMillis = dateMillis, hour = hour, minute = minute,
                        repeat = repeat, isHighPriority = highPriority,
                        // Rescheduling a finished item re-opens it
                        isDone = if (initial != null && (initial.startDateMillis != dateMillis ||
                                initial.hour != hour || initial.minute != minute)) false else base.isDone
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showDate) {
        // DatePicker works in UTC midnight; convert to/from the local calendar day.
        val local = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val utcInitial = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
        val state = rememberDatePickerState(initialSelectedDateMillis = utcInitial)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { utc ->
                        val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utc }
                        dateMillis = Calendar.getInstance().apply {
                            clear()
                            set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH), 12, 0)
                        }.timeInMillis
                    }
                    showDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    if (showTime) {
        val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showTime = false },
            title = { Text("Set time") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = { hour = state.hour; minute = state.minute; showTime = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ChipRow(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(options.size) { i ->
            FilterChip(
                selected = i == selectedIndex,
                onClick = { onSelect(i) },
                label = { Text(options[i]) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AquaSoft, selectedLabelColor = AquaPrimary
                )
            )
        }
    }
}
