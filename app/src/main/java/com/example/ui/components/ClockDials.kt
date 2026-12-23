package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberOrange
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NightBlue
import com.example.ui.theme.ObsidianElevated
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MiniAnalogClock(
    hour24: Int,
    minute: Int,
    second: Int,
    isDaytime: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val dialTint = if (isDaytime) ObsidianElevated else Color(0xFF151822)
    val rimColor = if (isDaytime) HairlineOutline else NightBlue.copy(alpha = 0.25f)
    val handColor = IvoryText

    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(color = dialTint, radius = radius, center = center)
        drawCircle(
            color = rimColor,
            radius = radius - 1.dp.toPx(),
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Subtle cardinal ticks
        for (i in 0 until 12) {
            val angleRad = (i * 30.0 - 90.0) * (PI / 180.0)
            val isMajor = i % 3 == 0
            val innerR = radius * if (isMajor) 0.72f else 0.80f
            val outerR = radius * 0.89f
            drawLine(
                color = if (isMajor) IvoryText.copy(alpha = 0.65f) else IvoryText.copy(alpha = 0.25f),
                start = Offset(
                    center.x + (cos(angleRad) * innerR).toFloat(),
                    center.y + (sin(angleRad) * innerR).toFloat()
                ),
                end = Offset(
                    center.x + (cos(angleRad) * outerR).toFloat(),
                    center.y + (sin(angleRad) * outerR).toFloat()
                ),
                strokeWidth = if (isMajor) 1.5.dp.toPx() else 0.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Hour hand
        val hourAngle = ((hour24 % 12) + minute / 60f) * 30f
        rotate(degrees = hourAngle, pivot = center) {
            drawLine(
                color = handColor,
                start = center,
                end = Offset(center.x, center.y - radius * 0.44f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Minute hand
        val minuteAngle = (minute + second / 60f) * 6f
        rotate(degrees = minuteAngle, pivot = center) {
            drawLine(
                color = handColor,
                start = center,
                end = Offset(center.x, center.y - radius * 0.66f),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Amber second hand
        val secondAngle = second * 6f
        rotate(degrees = secondAngle, pivot = center) {
            drawLine(
                color = AmberOrange,
                start = Offset(center.x, center.y + radius * 0.14f),
                end = Offset(center.x, center.y - radius * 0.72f),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        drawCircle(color = AmberOrange, radius = 2.dp.toPx(), center = center)
    }
}

@Composable
fun PrecisionDialRing(
    progress: Float,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    showTicks: Boolean = true,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 110),
        label = "dial_progress"
    )

    Canvas(modifier = modifier) {
        val diameter = size.minDimension
        val strokeWidth = (diameter * 0.032f).coerceIn(5.dp.toPx(), 10.dp.toPx())
        val pad = strokeWidth + 10.dp.toPx()
        val arcSize = Size(diameter - pad * 2f, diameter - pad * 2f)
        val topLeft = Offset((size.width - arcSize.width) / 2f, (size.height - arcSize.height) / 2f)
        val center = Offset(size.width / 2f, size.height / 2f)
        val ringRadius = arcSize.width / 2f

        if (showTicks) {
            val tickOuter = ringRadius + strokeWidth * 1.15f + 2.dp.toPx()
            for (i in 0 until 60) {
                val isMajor = i % 5 == 0
                val tickInner = tickOuter - if (isMajor) 7.dp.toPx() else 3.5.dp.toPx()
                val rad = (i * 6.0 - 90.0) * (PI / 180.0)
                val lit = (i / 60f) <= animatedProgress && animatedProgress > 0f
                drawLine(
                    color = when {
                        lit -> accentColor.copy(alpha = if (isMajor) 0.9f else 0.55f)
                        isMajor -> IvoryText.copy(alpha = 0.25f)
                        else -> IvoryText.copy(alpha = 0.10f)
                    },
                    start = Offset(
                        center.x + (cos(rad) * tickInner).toFloat(),
                        center.y + (sin(rad) * tickInner).toFloat()
                    ),
                    end = Offset(
                        center.x + (cos(rad) * tickOuter).toFloat(),
                        center.y + (sin(rad) * tickOuter).toFloat()
                    ),
                    strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Base track ring
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        if (animatedProgress > 0.001f) {
            val sweep = animatedProgress * 360f
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.72f),
                        accentColor,
                        accentColor
                    ),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Glowing indicator dot at tip
            val tipRad = (sweep - 90.0) * (PI / 180.0)
            val tip = Offset(
                center.x + (cos(tipRad) * ringRadius).toFloat(),
                center.y + (sin(tipRad) * ringRadius).toFloat()
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.30f),
                radius = strokeWidth * 1.15f,
                center = tip
            )
            drawCircle(
                color = IvoryText,
                radius = strokeWidth * 0.42f,
                center = tip
            )
        }
    }
}
