package com.aquamate.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aquamate.app.data.repository.DayIntakeStat
import com.aquamate.app.ui.theme.AquaCyan
import com.aquamate.app.ui.theme.AquaDeep
import com.aquamate.app.ui.theme.AquaPrimary
import com.aquamate.app.ui.theme.AquaSky
import com.aquamate.app.ui.theme.AquaSoft
import com.aquamate.app.ui.theme.SuccessGreen
import com.aquamate.app.ui.theme.SurfaceWhite
import com.aquamate.app.ui.theme.TextPrimary
import com.aquamate.app.ui.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale

@Composable
fun WeeklyBarChart(
    dayStats: List<DayIntakeStat>,
    dailyTarget: Int,
    modifier: Modifier = Modifier
) {
    var selectedDayIndex by remember { mutableStateOf<Int?>(null) }
    val maxMl = (dayStats.maxOfOrNull { it.totalMl } ?: dailyTarget).coerceAtLeast(dailyTarget)
    val numberFormatter = NumberFormat.getNumberInstance(Locale.getDefault())

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = SurfaceWhite,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Activity",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Target: ${numberFormatter.format(dailyTarget)} ml / day",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                // Selected day pill or legend
                if (selectedDayIndex != null && selectedDayIndex in dayStats.indices) {
                    val sel = dayStats[selectedDayIndex!!]
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AquaSoft,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Text(
                            text = "${sel.dayOfWeek}: ${numberFormatter.format(sel.totalMl)} ml",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AquaDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bars row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                dayStats.forEachIndexed { index, dayStat ->
                    val isSelected = selectedDayIndex == index
                    val rawFraction = if (maxMl > 0) (dayStat.totalMl.toFloat() / maxMl.toFloat()) else 0f
                    val animatedFraction by animateFloatAsState(
                        targetValue = rawFraction.coerceIn(0.04f, 1f),
                        animationSpec = tween(durationMillis = 800 + (index * 60)),
                        label = "bar_anim_$index"
                    )

                    val isGoalAchieved = dayStat.isGoalAchieved

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                selectedDayIndex = if (selectedDayIndex == index) null else index
                            }
                    ) {
                        // Goal reached mini check badge
                        if (isGoalAchieved) {
                            Surface(
                                shape = CircleShape,
                                color = SuccessGreen,
                                modifier = Modifier
                                    .padding(bottom = 4.dp)
                                    .size(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Goal met",
                                    tint = Color.White,
                                    modifier = Modifier.padding(2.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(18.dp))
                        }

                        // Bar Vessel
                        Box(
                            modifier = Modifier
                                .width(if (isSelected) 24.dp else 20.dp)
                                .weight(1f, fill = false)
                                .height((120 * animatedFraction).dp)
                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    brush = when {
                                        isGoalAchieved -> Brush.verticalGradient(
                                            listOf(AquaCyan, SuccessGreen)
                                        )
                                        isSelected -> Brush.verticalGradient(
                                            listOf(AquaSky, AquaPrimary)
                                        )
                                        dayStat.totalMl > 0 -> Brush.verticalGradient(
                                            listOf(AquaSky.copy(alpha = 0.85f), AquaPrimary.copy(alpha = 0.85f))
                                        )
                                        else -> Brush.verticalGradient(
                                            listOf(AquaSoft, AquaSoft)
                                        )
                                    }
                                )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Day of week label
                        Text(
                            text = dayStat.dayOfWeek,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected || isGoalAchieved) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) AquaPrimary else if (isGoalAchieved) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }
    }
}
