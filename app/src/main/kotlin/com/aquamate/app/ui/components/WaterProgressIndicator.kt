package com.aquamate.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aquamate.app.ui.theme.AquaCyan
import com.aquamate.app.ui.theme.AquaDeep
import com.aquamate.app.ui.theme.AquaGlow
import com.aquamate.app.ui.theme.AquaPrimary
import com.aquamate.app.ui.theme.AquaSky
import com.aquamate.app.ui.theme.AquaSoft
import com.aquamate.app.ui.theme.SuccessGreen
import com.aquamate.app.ui.theme.TextPrimary
import com.aquamate.app.ui.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WaterProgressIndicator(
    currentMl: Int,
    targetMl: Int,
    modifier: Modifier = Modifier,
    size: Dp = 260.dp
) {
    val targetRatio = if (targetMl > 0) (currentMl.toFloat() / targetMl.toFloat()) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetRatio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "water_progress"
    )

    // Infinite wave shift animation
    val infiniteTransition = rememberInfiniteTransition(label = "wave_transition")
    val wavePhase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave1"
    )

    val wavePhase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave2"
    )

    val percentage = (targetRatio * 100).toInt()
    val isGoalAchieved = currentMl >= targetMl && targetMl > 0
    val numberFormatter = NumberFormat.getNumberInstance(Locale.getDefault())

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 16.dp,
                shape = CircleShape,
                ambientColor = AquaSky.copy(alpha = 0.2f),
                spotColor = AquaPrimary.copy(alpha = 0.25f)
            )
            .clip(CircleShape)
            .background(Color.White)
    ) {
        // Inner Canvas with circular clip and wave rendering
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = this.size.width
            val canvasHeight = this.size.height
            val radius = canvasWidth / 2f
            val strokeWidth = 14.dp.toPx()
            val innerRadius = radius - strokeWidth / 2f

            // 1. Draw outer background track ring
            drawCircle(
                color = AquaSoft.copy(alpha = 0.45f),
                radius = innerRadius,
                style = Stroke(width = strokeWidth)
            )

            // 2. Draw outer progress arc
            val sweepAngle = 360f * animatedProgress
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        AquaSky,
                        AquaCyan,
                        AquaPrimary,
                        AquaSky
                    )
                ),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 3. Circular clip path for inner water liquid
            val circlePath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = strokeWidth,
                        top = strokeWidth,
                        right = canvasWidth - strokeWidth,
                        bottom = canvasHeight - strokeWidth
                    )
                )
            }

            // Draw wave inside the circular clip
            clipPath(circlePath) {
                // Background subtle soft ice fill
                drawRect(color = Color(0xFFF0F9FF))

                val usableHeight = canvasHeight - (2 * strokeWidth)
                val waterLevelY = (canvasHeight - strokeWidth) - (usableHeight * animatedProgress)
                val waveAmplitude = 10.dp.toPx() * (1f - (animatedProgress - 0.5f).let { it * it * 4f }.coerceIn(0f, 0.8f))

                // Wave 1: Back secondary wave (lighter cyan)
                val wavePathBack = Path().apply {
                    moveTo(strokeWidth, canvasHeight)
                    lineTo(strokeWidth, waterLevelY)

                    var x = strokeWidth
                    while (x <= canvasWidth - strokeWidth) {
                        val relativeX = x - strokeWidth
                        val y = waterLevelY + waveAmplitude * sin((relativeX / usableHeight * 2 * PI.toFloat()) + wavePhase2)
                        lineTo(x, y)
                        x += 4f
                    }

                    lineTo(canvasWidth - strokeWidth, canvasHeight)
                    close()
                }

                drawPath(
                    path = wavePathBack,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AquaGlow.copy(alpha = 0.45f),
                            AquaSky.copy(alpha = 0.6f)
                        ),
                        startY = waterLevelY - waveAmplitude,
                        endY = canvasHeight
                    )
                )

                // Wave 2: Front wave (vibrant aqua blue)
                val wavePathFront = Path().apply {
                    moveTo(strokeWidth, canvasHeight)
                    lineTo(strokeWidth, waterLevelY)

                    var x = strokeWidth
                    while (x <= canvasWidth - strokeWidth) {
                        val relativeX = x - strokeWidth
                        val y = waterLevelY + waveAmplitude * 0.85f * sin((relativeX / usableHeight * 2 * PI.toFloat()) + wavePhase1)
                        lineTo(x, y)
                        x += 4f
                    }

                    lineTo(canvasWidth - strokeWidth, canvasHeight)
                    close()
                }

                drawPath(
                    path = wavePathFront,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AquaCyan.copy(alpha = 0.75f),
                            AquaPrimary.copy(alpha = 0.90f),
                            AquaDeep.copy(alpha = 0.95f)
                        ),
                        startY = waterLevelY - waveAmplitude,
                        endY = canvasHeight
                    )
                )
            }
        }

        // Center Typography & Information Overlay
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // Animated Droplet Badge
            Surface(
                shape = CircleShape,
                color = if (isGoalAchieved) SuccessGreen else AquaSoft,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isGoalAchieved) Icons.Rounded.CheckCircle else Icons.Rounded.WaterDrop,
                        contentDescription = "Hydration status",
                        tint = if (isGoalAchieved) Color.White else AquaPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Current amount
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = numberFormatter.format(currentMl),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = " ml",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            // Target description
            Text(
                text = "Target: ${numberFormatter.format(targetMl)} ml",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Percentage badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isGoalAchieved) SuccessGreen.copy(alpha = 0.15f) else AquaSoft,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = if (isGoalAchieved) "Goal Reached! 🎉" else "$percentage%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isGoalAchieved) SuccessGreen else AquaDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
