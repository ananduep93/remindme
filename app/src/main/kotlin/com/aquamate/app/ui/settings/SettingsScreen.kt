package com.aquamate.app.ui.settings

import android.app.TimePickerDialog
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aquamate.app.data.preferences.UserPreferences
import com.aquamate.app.ui.theme.AquaCyan
import com.aquamate.app.ui.theme.AquaDeep
import com.aquamate.app.ui.theme.AquaPrimary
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
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onUpdateDailyTarget: (Int) -> Unit,
    onUpdateGlassSize: (Int) -> Unit,
    onUpdateReminderInterval: (Int) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onUpdateWakeTime: (hour: Int, minute: Int) -> Unit,
    onUpdateSleepTime: (hour: Int, minute: Int) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onResetAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val numberFormatter = NumberFormat.getNumberInstance(Locale.getDefault())

    var showResetDialog by remember { mutableStateOf(false) }
    var targetSliderValue by remember(preferences.dailyTargetMl) {
        mutableStateOf(preferences.dailyTargetMl.toFloat())
    }

    val glassSizes = listOf(150, 200, 250, 300, 500)
    val intervals = listOf(
        30 to "30 min",
        60 to "1 hour",
        90 to "1.5 hours",
        120 to "2 hours",
        180 to "3 hours",
        240 to "4 hours"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWhite)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(20.dp))

            // Screen Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Settings",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Customize your hydration schedule & preferences",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = AquaSoft,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = AquaPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 1: Hydration Goals
            SectionHeader(title = "Hydration Target & Glass")

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Target",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${numberFormatter.format(targetSliderValue.toInt())} ml",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AquaPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = targetSliderValue,
                        onValueChange = { targetSliderValue = it },
                        onValueChangeFinished = {
                            onUpdateDailyTarget(targetSliderValue.toInt())
                        },
                        valueRange = 1000f..5000f,
                        steps = 39, // 100ml steps
                        colors = SliderDefaults.colors(
                            thumbColor = AquaPrimary,
                            activeTrackColor = AquaPrimary,
                            inactiveTrackColor = AquaSoft
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("1,000 ml", fontSize = 11.sp, color = TextTertiary)
                        Text("Default: 2,000 ml", fontSize = 11.sp, color = TextTertiary)
                        Text("5,000 ml", fontSize = 11.sp, color = TextTertiary)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = DividerBorder, thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Default Glass Size",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        glassSizes.forEach { size ->
                            val isSelected = preferences.glassSizeMl == size
                            FilterChip(
                                selected = isSelected,
                                onClick = { onUpdateGlassSize(size) },
                                label = { Text("$size ml", fontSize = 12.sp) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AquaPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = AquaSoft,
                                    labelColor = AquaDeep
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Smart Water Reminders
            SectionHeader(title = "Smart Water Reminders")

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Reminders Master Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hydration Reminders",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (preferences.remindersEnabled) "Reminding every ${preferences.reminderIntervalMinutes / 60}h" else "Reminders are currently paused",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }

                        Switch(
                            checked = preferences.remindersEnabled,
                            onCheckedChange = onToggleReminders,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AquaPrimary,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = TextTertiary
                            )
                        )
                    }

                    if (preferences.remindersEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = DividerBorder, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Reminder Interval
                        Text(
                            text = "Reminder Interval",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            intervals.take(3).forEach { (minutes, label) ->
                                val isSelected = preferences.reminderIntervalMinutes == minutes
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onUpdateReminderInterval(minutes) },
                                    label = { Text(label, fontSize = 11.sp) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AquaPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = AquaSoft,
                                        labelColor = AquaDeep
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            intervals.drop(3).forEach { (minutes, label) ->
                                val isSelected = preferences.reminderIntervalMinutes == minutes
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onUpdateReminderInterval(minutes) },
                                    label = { Text(label, fontSize = 11.sp) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AquaPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = AquaSoft,
                                        labelColor = AquaDeep
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = DividerBorder, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Active Reminder Window
                        Text(
                            text = "Active Reminder Window",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Water reminders will only notify you between wake and sleep hours",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TimeSettingCard(
                                title = "Wake Time",
                                hour = preferences.wakeHour,
                                minute = preferences.wakeMinute,
                                onClick = {
                                    TimePickerDialog(
                                        context,
                                        { _, h, m -> onUpdateWakeTime(h, m) },
                                        preferences.wakeHour,
                                        preferences.wakeMinute,
                                        false
                                    ).show()
                                },
                                modifier = Modifier.weight(1f)
                            )

                            TimeSettingCard(
                                title = "Sleep Time",
                                hour = preferences.sleepHour,
                                minute = preferences.sleepMinute,
                                onClick = {
                                    TimePickerDialog(
                                        context,
                                        { _, h, m -> onUpdateSleepTime(h, m) },
                                        preferences.sleepHour,
                                        preferences.sleepMinute,
                                        false
                                    ).show()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = DividerBorder, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Sound & Vibration Toggles
                        ToggleRow(
                            title = "Notification Sound",
                            icon = Icons.Rounded.VolumeUp,
                            checked = preferences.soundEnabled,
                            onCheckedChange = onToggleSound
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        ToggleRow(
                            title = "Vibration",
                            icon = Icons.Rounded.Vibration,
                            checked = preferences.vibrationEnabled,
                            onCheckedChange = onToggleVibration
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Test Notification Button
                        OutlinedButton(
                            onClick = onSendTestNotification,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = AquaPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Test Notification Now", fontSize = 13.sp, color = AquaPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 3: Reliability & Nothing Phone Optimization
            SectionHeader(title = "Nothing Phone & Battery Optimization")

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryAlert,
                            contentDescription = null,
                            tint = AquaPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Doze Mode & Reliability",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "For uninterrupted reminders when your Nothing Phone (3a) screen is off, set RemindMe to 'Unrestricted' battery usage in Nothing OS App Info settings.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Auto-reschedules on device reboot and app updates",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 4: Privacy & Security Guarantee
            SectionHeader(title = "Privacy & Security")

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = AquaSoft.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = AquaDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "100% Offline & Private",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AquaDeep
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "• No registration, account or login required\n• No cloud backend or remote servers\n• No advertisements, tracking or telemetry\n• All intake data stored strictly in your local device SQLite Room database",
                        fontSize = 12.sp,
                        color = TextPrimary,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 5: Reset All Data
            SectionHeader(title = "Data Management")

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reset Statistics & Data",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DangerRed
                            )
                            Text(
                                text = "Permanently erase all logged water history",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = { showResetDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.12f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset", color = DangerRed, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Confirmation Alert Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            shape = RoundedCornerShape(26.dp),
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Reset All History?",
                    fontWeight = FontWeight.Bold,
                    color = DangerRed
                )
            },
            text = {
                Text(
                    text = "This will permanently delete all water intake records and reset your streak, daily goal and water reminder settings. Medicines and personal reminders are not affected. This action cannot be undone.",
                    color = TextPrimary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Delete Everything", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showResetDialog = false },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp, start = 4.dp)
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.3.sp
        )
    }
}

@Composable
fun TimeSettingCard(
    title: String,
    hour: Int,
    minute: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPm = hour >= 12
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val displayTime = String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, if (isPm) "PM" else "AM")

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceVariant,
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.AccessTime,
                contentDescription = null,
                tint = AquaPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, fontSize = 11.sp, color = TextSecondary)
                Text(displayTime, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }
    }
}

@Composable
fun ToggleRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AquaDeep,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AquaPrimary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = TextTertiary
            )
        )
    }
}
