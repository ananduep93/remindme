package com.aquamate.app.ui.meds

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aquamate.app.data.model.Medicine
import com.aquamate.app.data.model.MedicineDoseLog
import com.aquamate.app.data.repository.MedicineScheduleItem
import com.aquamate.app.ui.theme.AquaCyan
import com.aquamate.app.ui.theme.AquaDeep
import com.aquamate.app.ui.theme.AquaPrimary
import com.aquamate.app.ui.theme.AquaSky
import com.aquamate.app.ui.theme.AquaSoft
import com.aquamate.app.ui.theme.AquaSurfaceTint
import com.aquamate.app.ui.theme.BackgroundWhite
import com.aquamate.app.ui.theme.DangerRed
import com.aquamate.app.ui.theme.DividerBorder
import com.aquamate.app.ui.theme.SuccessGreen
import com.aquamate.app.ui.theme.SurfaceVariant
import com.aquamate.app.ui.theme.SurfaceWhite
import com.aquamate.app.ui.theme.TextPrimary
import com.aquamate.app.ui.theme.TextSecondary
import com.aquamate.app.ui.theme.TextTertiary
import com.aquamate.app.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MedicineScreen(
    allMedicines: List<Medicine>,
    todayScheduleItems: List<MedicineScheduleItem>,
    allLogs: List<MedicineDoseLog>,
    onAddMedicine: (Medicine) -> Unit,
    onUpdateMedicine: (Medicine) -> Unit,
    onDeleteMedicine: (Medicine) -> Unit,
    onToggleActive: (Medicine, Boolean) -> Unit,
    onLogTaken: (Medicine, String) -> Unit,
    onLogSkipped: (Medicine, String) -> Unit,
    onUndoDose: (Long, String) -> Unit,
    onSendTestReminder: (Medicine) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingMedicine by remember { mutableStateOf<Medicine?>(null) }
    var medicineToDelete by remember { mutableStateOf<Medicine?>(null) }

    // Low stock items: active and stock <= 5
    val lowStockMedicines = remember(allMedicines) {
        allMedicines.filter { it.isActive && it.stockCount in 0..5 }
    }

    // Adherence calculations for today
    val totalToday = todayScheduleItems.size
    val takenToday = todayScheduleItems.count { it.isTaken }
    val skippedToday = todayScheduleItems.count { it.isSkipped }
    val pendingToday = todayScheduleItems.count { it.isPending }
    val adherencePercent = if (totalToday > 0) ((takenToday.toFloat() / totalToday) * 100).toInt() else 100

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }

            // Header Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Medicine Routine",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Daily schedule & treatment tracker",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AquaSoft,
                        modifier = Modifier.clickable {
                            editingMedicine = null
                            showAddEditDialog = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = AquaPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Add Med",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AquaPrimary
                            )
                        }
                    }
                }
            }

            // Disclaimer Banner (Safety compliance)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AquaSurfaceTint,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AquaSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = AquaPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "RemindMe is a personal schedule reminder only. Always follow the exact prescription given by your doctor or pharmacist.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Low Stock Warning Banner
            if (lowStockMedicines.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFFEF3C7), // Amber 100
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = WarningOrange,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Refill Reminder",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E)
                                )
                                Text(
                                    text = lowStockMedicines.joinToString(", ") { "${it.name} (${it.stockCount} left)" },
                                    fontSize = 12.sp,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                    }
                }
            }

            // Today's Adherence Summary Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    shadowElevation = 4.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, DividerBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Today's Adherence",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (totalToday > 0) "$takenToday of $totalToday doses taken" else "No doses scheduled today",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (adherencePercent == 100 && totalToday > 0) SuccessGreen.copy(alpha = 0.15f) else AquaSoft
                            ) {
                                Text(
                                    text = "$adherencePercent%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (adherencePercent == 100 && totalToday > 0) SuccessGreen else AquaPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val progressAnim by animateFloatAsState(
                            targetValue = if (totalToday > 0) takenToday.toFloat() / totalToday else 1f,
                            label = "adherence_progress"
                        )

                        LinearProgressIndicator(
                            progress = { progressAnim },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (adherencePercent == 100 && totalToday > 0) SuccessGreen else AquaPrimary,
                            trackColor = SurfaceVariant,
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            AdherenceStatChip("Taken", takenToday, SuccessGreen)
                            AdherenceStatChip("Pending", pendingToday, AquaSky)
                            AdherenceStatChip("Skipped", skippedToday, TextTertiary)
                        }
                    }
                }
            }

            // Tab Selector
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = AquaPrimary,
                                height = 3.dp
                            )
                        },
                        divider = {}
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Text(
                                    "Today ($totalToday)",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTab == 0) AquaPrimary else TextSecondary
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Text(
                                    "All Meds (${allMedicines.size})",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTab == 1) AquaPrimary else TextSecondary
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = {
                                Text(
                                    "History",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTab == 2) AquaPrimary else TextSecondary
                                )
                            }
                        )
                    }
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    // Today's Doses Tab
                    if (todayScheduleItems.isEmpty()) {
                        item {
                            EmptyDoseScheduleState(
                                onAddClick = {
                                    editingMedicine = null
                                    showAddEditDialog = true
                                }
                            )
                        }
                    } else {
                        items(todayScheduleItems, key = { "${it.medicine.id}-${it.slot}" }) { item ->
                            TodayDoseCard(
                                scheduleItem = item,
                                onTake = { onLogTaken(item.medicine, item.slot) },
                                onSkip = { onLogSkipped(item.medicine, item.slot) },
                                onUndo = { onUndoDose(item.medicine.id, item.slot) },
                                onTestReminder = { onSendTestReminder(item.medicine) }
                            )
                        }
                    }
                }

                1 -> {
                    // Manage All Medicines Tab
                    if (allMedicines.isEmpty()) {
                        item {
                            EmptyAllMedsState(
                                onAddClick = {
                                    editingMedicine = null
                                    showAddEditDialog = true
                                }
                            )
                        }
                    } else {
                        items(allMedicines, key = { it.id }) { medicine ->
                            MedicineManagementCard(
                                medicine = medicine,
                                onEdit = {
                                    editingMedicine = medicine
                                    showAddEditDialog = true
                                },
                                onDelete = { medicineToDelete = medicine },
                                onToggleActive = { active -> onToggleActive(medicine, active) },
                                onTestReminder = { onSendTestReminder(medicine) }
                            )
                        }
                    }
                }

                2 -> {
                    // History & Logs Tab
                    if (allLogs.isEmpty()) {
                        item {
                            EmptyHistoryState()
                        }
                    } else {
                        items(allLogs.take(50), key = { it.id }) { log ->
                            DoseHistoryCard(log = log)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = {
                editingMedicine = null
                showAddEditDialog = true
            },
            containerColor = AquaPrimary,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add Medicine",
                modifier = Modifier.size(28.dp)
            )
        }
    }

    // Add / Edit Medicine Dialog
    if (showAddEditDialog) {
        AddEditMedicineDialog(
            initialMedicine = editingMedicine,
            onDismiss = {
                showAddEditDialog = false
                editingMedicine = null
            },
            onSave = { savedMed ->
                if (editingMedicine == null) {
                    onAddMedicine(savedMed)
                } else {
                    onUpdateMedicine(savedMed)
                }
                showAddEditDialog = false
                editingMedicine = null
            }
        )
    }

    // Delete Confirmation Dialog
    medicineToDelete?.let { med ->
        AlertDialog(
            onDismissRequest = { medicineToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Delete ${med.name}?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "This will remove the scheduled reminder and stop future notifications for this medicine. Existing history logs are preserved.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMedicine(med)
                        medicineToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { medicineToDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = SurfaceWhite
        )
    }
}

@Composable
private fun AdherenceStatChip(
    label: String,
    count: Int,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextSecondary
        )
    }
}

@Composable
private fun TodayDoseCard(
    scheduleItem: MedicineScheduleItem,
    onTake: () -> Unit,
    onSkip: () -> Unit,
    onUndo: () -> Unit,
    onTestReminder: () -> Unit
) {
    val medicine = scheduleItem.medicine
    val pillColor = try {
        Color(android.graphics.Color.parseColor(medicine.colorHex))
    } catch (_: Exception) {
        AquaPrimary
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = when {
                scheduleItem.isTaken -> SuccessGreen.copy(alpha = 0.3f)
                scheduleItem.isSkipped -> DividerBorder
                else -> DividerBorder
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    // Pill Icon Badge
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(pillColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Medication,
                            contentDescription = null,
                            tint = pillColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = medicine.name,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (scheduleItem.isSkipped) TextTertiary else TextPrimary,
                            textDecoration = if (scheduleItem.isSkipped) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = medicine.dosage,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AquaDeep
                            )
                            if (medicine.instructions.isNotBlank()) {
                                Text(
                                    text = " • ${medicine.instructions}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Time Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = scheduleItem.timeLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action or Status row
            when {
                scheduleItem.isTaken -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessGreen.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Dose Taken",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                        }

                        TextButton(onClick = onUndo) {
                            Icon(
                                imageVector = Icons.Rounded.Undo,
                                contentDescription = "Undo",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Undo", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }

                scheduleItem.isSkipped -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceVariant
                        ) {
                            Text(
                                text = "Dose Skipped",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextTertiary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        TextButton(onClick = onUndo) {
                            Icon(
                                imageVector = Icons.Rounded.Undo,
                                contentDescription = "Undo",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Undo", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }

                else -> {
                    // Pending dose: Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Test reminder notification icon
                        IconButton(
                            onClick = onTestReminder,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Test Notification",
                                tint = AquaPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Skip button
                        OutlinedButton(
                            onClick = onSkip,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            Text("Skip", fontSize = 13.sp, color = TextSecondary)
                        }

                        // Take button
                        Button(
                            onClick = onTake,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Take Now", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicineManagementCard(
    medicine: Medicine,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleActive: (Boolean) -> Unit,
    onTestReminder: () -> Unit
) {
    val pillColor = try {
        Color(android.graphics.Color.parseColor(medicine.colorHex))
    } catch (_: Exception) {
        AquaPrimary
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, DividerBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(pillColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Medication,
                            contentDescription = null,
                            tint = pillColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = medicine.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${medicine.dosage} • ${medicine.formattedTimes}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Switch Active / Inactive
                Switch(
                    checked = medicine.isActive,
                    onCheckedChange = onToggleActive,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AquaPrimary,
                        uncheckedThumbColor = TextTertiary,
                        uncheckedTrackColor = SurfaceVariant
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metadata Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Repeat schedule chip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AquaSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = null,
                            tint = AquaPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = medicine.repeatScheduleDescription,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AquaPrimary
                        )
                    }
                }

                // Stock chip
                val isLowStock = medicine.stockCount in 0..5
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isLowStock) Color(0xFFFEF3C7) else SurfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = null,
                            tint = if (isLowStock) WarningOrange else TextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${medicine.stockCount} left",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isLowStock) Color(0xFF92400E) else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Edit / Delete / Test Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onTestReminder,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Test Notification",
                        tint = AquaPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DoseHistoryCard(log: MedicineDoseLog) {
    val isTaken = log.status == MedicineDoseLog.STATUS_TAKEN
    val dateDisplay = try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        val d = parser.parse(log.dateString)
        if (d != null) formatter.format(d) else log.dateString
    } catch (_: Exception) {
        log.dateString
    }

    val timeDisplay = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(log.timestamp))

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, DividerBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isTaken) SuccessGreen.copy(alpha = 0.12f) else SurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isTaken) Icons.Rounded.Check else Icons.Rounded.Close,
                        contentDescription = null,
                        tint = if (isTaken) SuccessGreen else TextTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = log.medicineName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${log.dosage} • $dateDisplay at $timeDisplay",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isTaken) SuccessGreen.copy(alpha = 0.12f) else SurfaceVariant
            ) {
                Text(
                    text = if (isTaken) "Taken" else "Skipped",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isTaken) SuccessGreen else TextTertiary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyDoseScheduleState(onAddClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, DividerBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(AquaSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Medication,
                    contentDescription = null,
                    tint = AquaPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No Medicines Scheduled Today",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "You don't have any treatments or supplements due today, or no medicines have been added yet.",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Your First Medicine", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EmptyAllMedsState(onAddClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, DividerBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(AquaSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Medication,
                    contentDescription = null,
                    tint = AquaPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Your Medicine Cabinet is Empty",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Add prescription pills, vitamins, or daily supplements with custom times, repeat schedules, and stock monitoring.",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Medicine", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EmptyHistoryState() {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, DividerBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Inventory2,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "No History Yet",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "As you take or skip doses, your daily logs and adherence records will appear here.",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }
    }
}
