package com.aquamate.app.ui.stats

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aquamate.app.data.model.WaterIntake
import com.aquamate.app.data.repository.WeeklySummary
import com.aquamate.app.ui.components.WeeklyBarChart
import com.aquamate.app.ui.home.MetricCard
import com.aquamate.app.ui.theme.AquaCyan
import com.aquamate.app.ui.theme.AquaDeep
import com.aquamate.app.ui.theme.AquaPrimary
import com.aquamate.app.ui.theme.AquaSoft
import com.aquamate.app.ui.theme.BackgroundWhite
import com.aquamate.app.ui.theme.DangerRed
import com.aquamate.app.ui.theme.SuccessGreen
import com.aquamate.app.ui.theme.SurfaceWhite
import com.aquamate.app.ui.theme.TextPrimary
import com.aquamate.app.ui.theme.TextSecondary
import com.aquamate.app.ui.theme.TextTertiary
import com.aquamate.app.ui.theme.WarningOrange
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StatisticsScreen(
    weeklySummary: WeeklySummary,
    allIntakes: List<WaterIntake>,
    dailyTarget: Int,
    onDeleteIntake: (WaterIntake) -> Unit,
    modifier: Modifier = Modifier
) {
    val numberFormatter = NumberFormat.getNumberInstance(Locale.getDefault())

    // Group logs by date
    val groupedByDate = remember(allIntakes) {
        allIntakes.groupBy { it.dateString }
            .toList()
            .sortedByDescending { it.first }
    }

    // Calculate monthly stats (for current month)
    val currentMonthPrefix = remember {
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    }
    val currentMonthIntakes = remember(allIntakes) {
        allIntakes.filter { it.dateString.startsWith(currentMonthPrefix) }
    }
    val monthTotalMl = currentMonthIntakes.sumOf { it.amountMl }
    val monthDaysWithIntake = currentMonthIntakes.map { it.dateString }.distinct().size
    val monthDaysGoalMet = currentMonthIntakes.groupBy { it.dateString }
        .count { entry -> entry.value.sumOf { it.amountMl } >= dailyTarget }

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
                        text = "Statistics",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Track your hydration habits & consistency",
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
                            imageVector = Icons.Rounded.ShowChart,
                            contentDescription = null,
                            tint = AquaPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Key Highlights Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Current Streak",
                    value = "${weeklySummary.currentStreak} ${if (weeklySummary.currentStreak == 1) "day" else "days"}",
                    subtitle = if (weeklySummary.currentStreak > 0) "Keep it going! 🔥" else "Drink to start streak",
                    icon = Icons.Rounded.EmojiEvents,
                    iconTint = WarningOrange,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    title = "7-Day Average",
                    value = numberFormatter.format(weeklySummary.averageMl),
                    subtitle = "ml per day",
                    icon = Icons.Rounded.WaterDrop,
                    iconTint = AquaCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Highlights Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Goals Met (7 Days)",
                    value = "${weeklySummary.daysGoalMet} / 7",
                    subtitle = "Target: ${numberFormatter.format(dailyTarget)} ml",
                    icon = Icons.Rounded.CheckCircle,
                    iconTint = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    title = "Monthly Total",
                    value = "${(monthTotalMl / 1000f).let { String.format(Locale.getDefault(), "%.1f", it) }} L",
                    subtitle = "$monthDaysGoalMet goals reached this month",
                    icon = Icons.Rounded.CalendarMonth,
                    iconTint = AquaPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Weekly Interactive Bar Chart
            WeeklyBarChart(
                dayStats = weeklySummary.dayStats,
                dailyTarget = dailyTarget
            )

            Spacer(modifier = Modifier.height(28.dp))

            // History Log Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Intake History",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${allIntakes.size} total drinks",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (groupedByDate.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No history recorded yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Start logging your water intake on the Home tab!",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            groupedByDate.forEach { (dateStr, intakesForDay) ->
                val dayTotal = intakesForDay.sumOf { it.amountMl }
                val isGoalMet = dayTotal >= dailyTarget

                item(key = "header_$dateStr") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatFriendlyDate(dateStr),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isGoalMet) SuccessGreen.copy(alpha = 0.15f) else AquaSoft
                        ) {
                            Text(
                                text = "${numberFormatter.format(dayTotal)} ml ${if (isGoalMet) "✓" else ""}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isGoalMet) SuccessGreen else AquaDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                items(intakesForDay, key = { it.id }) { intake ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = AquaSoft,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalDrink,
                                            contentDescription = null,
                                            tint = AquaPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Text(
                                        text = "+${intake.amountMl} ml (${intake.containerType})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = intake.formattedTime,
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onDeleteIntake(intake) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete entry",
                                    tint = DangerRed.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

fun formatFriendlyDate(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = parser.parse(dateStr) ?: return dateStr

        val calendar = Calendar.getInstance()
        val todayStr = parser.format(calendar.time)

        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = parser.format(calendar.time)

        when (dateStr) {
            todayStr -> "Today"
            yesterdayStr -> "Yesterday"
            else -> SimpleDateFormat("EEE, MMM dd", Locale.getDefault()).format(date)
        }
    } catch (_: Exception) {
        dateStr
    }
}
