package com.aquamate.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

enum class AquaNavScreen(
    val title: String,
    val icon: ImageVector
) {
    TODAY("Today", Icons.Rounded.Today),
    WATER("Water", Icons.Rounded.WaterDrop),
    MEDS("Meds", Icons.Rounded.Medication),
    REMINDERS("Reminders", Icons.Rounded.NotificationsActive),
    SETTINGS("Settings", Icons.Rounded.Settings)
}
