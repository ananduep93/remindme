package com.aquamate.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aquamate.app.ui.home.HomeScreen
import com.aquamate.app.ui.meds.MedicineScreen
import com.aquamate.app.ui.navigation.AquaNavScreen
import com.aquamate.app.ui.reminders.RemindersScreen
import com.aquamate.app.ui.settings.SettingsScreen
import com.aquamate.app.ui.today.TodayScreen
import com.aquamate.app.ui.stats.StatisticsScreen
import com.aquamate.app.ui.theme.AquaDeep
import com.aquamate.app.ui.theme.AquaPrimary
import com.aquamate.app.ui.theme.AquaSoft
import com.aquamate.app.ui.theme.BackgroundWhite
import com.aquamate.app.ui.theme.SurfaceWhite
import com.aquamate.app.ui.theme.TextPrimary
import com.aquamate.app.ui.theme.TextSecondary
import com.aquamate.app.ui.theme.TextTertiary

@Composable
fun AquaMateMainApp(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(AquaNavScreen.TODAY) }
    var showWaterStats by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val userPreferences by viewModel.userPreferences.collectAsState()
    val todayIntakes by viewModel.todayIntakes.collectAsState()
    val todayTotalMl by viewModel.todayTotalMl.collectAsState()
    val allIntakes by viewModel.allIntakes.collectAsState()
    val weeklySummary by viewModel.weeklySummary.collectAsState()
    val undoMessage by viewModel.lastUndoEvent.collectAsState()

    val allMedicines by viewModel.allMedicines.collectAsState()
    val todayScheduleItems by viewModel.todayScheduleItems.collectAsState()
    val allMedicineLogs by viewModel.allMedicineLogs.collectAsState()
    val allReminders by viewModel.allReminders.collectAsState()
    val today by viewModel.today.collectAsState()

    // Notification Permission Handling for Android 13+
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }

    // Trigger permission request on launch if not granted
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Show undo snackbar
    LaunchedEffect(undoMessage) {
        undoMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUndoEvent()
        }
    }

    Scaffold(
        containerColor = BackgroundWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(
                color = SurfaceWhite,
                shadowElevation = 10.dp,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            ) {
                NavigationBar(
                    containerColor = SurfaceWhite,
                    tonalElevation = 0.dp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    AquaNavScreen.entries.forEach { screen ->
                        val selected = currentScreen == screen
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentScreen = screen },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AquaPrimary,
                                selectedTextColor = AquaPrimary,
                                unselectedIconColor = TextTertiary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = AquaSoft
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = currentScreen,
            label = "screen_crossfade",
            modifier = Modifier.padding(innerPadding)
        ) { screen ->
            when (screen) {
                AquaNavScreen.TODAY -> TodayScreen(
                    preferences = userPreferences,
                    todayTotalMl = todayTotalMl,
                    medicineItems = todayScheduleItems,
                    reminders = allReminders,
                    today = today,
                    onAddWater = { amount -> viewModel.addIntake(amount, "Glass") },
                    onMedicineTaken = { med, slot -> viewModel.logMedicineTaken(med, slot) },
                    onMedicineSkipped = { med, slot -> viewModel.logMedicineSkipped(med, slot) },
                    onUndoMedicine = { id, slot -> viewModel.undoMedicineDose(id, slot) },
                    onSetReminderDone = { r, done -> viewModel.setReminderDone(r, done) }
                )

                AquaNavScreen.WATER -> Column {
                    WaterTabSwitcher(showWaterStats) { showWaterStats = it }
                    if (showWaterStats) {
                        StatisticsScreen(
                            weeklySummary = weeklySummary,
                            allIntakes = allIntakes,
                            dailyTarget = userPreferences.dailyTargetMl,
                            onDeleteIntake = { intake -> viewModel.deleteIntake(intake) },
                            modifier = Modifier.weight(1f)
                        )
                    } else HomeScreen(modifier = Modifier.weight(1f),

                    todayIntakes = todayIntakes,
                    todayTotalMl = todayTotalMl,
                    preferences = userPreferences,
                    onAddIntake = { amount, container -> viewModel.addIntake(amount, container) },
                    onUndoLastIntake = { viewModel.undoLastIntake() },
                    onDeleteIntake = { intake -> viewModel.deleteIntake(intake) },
                    hasNotificationPermission = hasNotificationPermission,
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
                }

                AquaNavScreen.MEDS -> MedicineScreen(
                    allMedicines = allMedicines,
                    todayScheduleItems = todayScheduleItems,
                    allLogs = allMedicineLogs,
                    onAddMedicine = { med -> viewModel.addMedicine(med) },
                    onUpdateMedicine = { med -> viewModel.updateMedicine(med) },
                    onDeleteMedicine = { med -> viewModel.deleteMedicine(med) },
                    onToggleActive = { med, active -> viewModel.toggleMedicineActive(med, active) },
                    onLogTaken = { med, slot -> viewModel.logMedicineTaken(med, slot) },
                    onLogSkipped = { med, slot -> viewModel.logMedicineSkipped(med, slot) },
                    onUndoDose = { medId, slot -> viewModel.undoMedicineDose(medId, slot) },
                    onSendTestReminder = { med -> viewModel.sendTestMedicineNotification(med) }
                )

                AquaNavScreen.REMINDERS -> RemindersScreen(
                    reminders = allReminders,
                    today = today,
                    onAdd = { viewModel.addReminder(it) },
                    onUpdate = { viewModel.updateReminder(it) },
                    onDelete = { viewModel.deleteReminder(it) },
                    onSetDone = { r, done -> viewModel.setReminderDone(r, done) },
                    onToggleActive = { r, active -> viewModel.toggleReminderActive(r, active) }
                )

                AquaNavScreen.SETTINGS -> SettingsScreen(
                    preferences = userPreferences,
                    onUpdateDailyTarget = { target -> viewModel.updateDailyTarget(target) },
                    onUpdateGlassSize = { size -> viewModel.updateGlassSize(size) },
                    onUpdateReminderInterval = { interval -> viewModel.updateReminderInterval(interval) },
                    onToggleReminders = { enabled -> viewModel.toggleReminders(enabled) },
                    onUpdateWakeTime = { h, m -> viewModel.updateWakeTime(h, m) },
                    onUpdateSleepTime = { h, m -> viewModel.updateSleepTime(h, m) },
                    onToggleSound = { enabled -> viewModel.toggleSound(enabled) },
                    onToggleVibration = { enabled -> viewModel.toggleVibration(enabled) },
                    onSendTestNotification = { viewModel.sendTestNotification() },
                    onResetAllData = { viewModel.resetAllData() }
                )
            }
        }
    }
}

@Composable
private fun WaterTabSwitcher(showStats: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        listOf(false to "Today", true to "Stats").forEach { (stats, label) ->
            FilterChip(
                selected = showStats == stats,
                onClick = { onChange(stats) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AquaSoft,
                    selectedLabelColor = AquaPrimary
                )
            )
        }
    }
}
