package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.PrecisionDialRing
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonStop
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldStart
import com.example.ui.theme.SlateCircle
import com.example.util.TimeFormatUtils
import com.example.viewmodel.StopwatchLap
import com.example.viewmodel.StopwatchState

@Composable
fun StopwatchScreen(
    state: StopwatchState,
    onToggle: () -> Unit,
    onLapOrReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sweepProgress = ((state.elapsedMillis % 60_000L) / 60_000f)
    val fastestLapId = remember(state.laps) {
        if (state.laps.size >= 2) state.laps.minByOrNull { it.splitMillis }?.number else null
    }
    val slowestLapId = remember(state.laps) {
        if (state.laps.size >= 2) state.laps.maxByOrNull { it.splitMillis }?.number else null
    }
    val secondaryEnabled = state.isRunning || state.elapsedMillis > 0L

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = stringResource(R.string.tab_stopwatch),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dial + Monospaced Readout
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .widthIn(max = 290.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                PrecisionDialRing(
                    progress = sweepProgress,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxSize()
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = TimeFormatUtils.formatStopwatch(state.elapsedMillis),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = if (state.elapsedMillis >= 3_600_000L) 32.sp else 40.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        modifier = Modifier.testTag("stopwatch_display")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (state.isRunning) "RUNNING" else if (state.elapsedMillis > 0L) "PAUSED" else "READY",
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            state.isRunning -> MaterialTheme.colorScheme.primary
                            state.elapsedMillis > 0L -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        },
                        letterSpacing = 1.6.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Circular Dual Buttons matching SwiftUI reference
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularClockButton(
                    label = if (state.isRunning) stringResource(R.string.action_lap) else stringResource(R.string.action_reset),
                    containerColor = if (secondaryEnabled) SlateCircle else SlateCircle.copy(alpha = 0.45f),
                    contentColor = if (secondaryEnabled) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    },
                    ringColor = MaterialTheme.colorScheme.outline,
                    enabled = secondaryEnabled,
                    onClick = onLapOrReset,
                    testTag = "stopwatch_secondary_button"
                )

                CircularClockButton(
                    label = if (state.isRunning) stringResource(R.string.action_stop) else stringResource(R.string.action_start),
                    containerColor = if (state.isRunning) CrimsonContainer else EmeraldContainer,
                    contentColor = if (state.isRunning) CrimsonStop else EmeraldStart,
                    ringColor = if (state.isRunning) CrimsonStop.copy(alpha = 0.45f) else EmeraldStart.copy(alpha = 0.45f),
                    enabled = true,
                    onClick = onToggle,
                    testTag = "stopwatch_primary_button"
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Laps List
            if (state.laps.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 16.dp)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(22.dp)
                        )
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "LAP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row {
                                Text(
                                    text = "SPLIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(34.dp))
                                Text(
                                    text = "TOTAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            items(state.laps, key = { it.number }) { lap ->
                                LapRow(
                                    lap = lap,
                                    isFastest = lap.number == fastestLapId,
                                    isSlowest = lap.number == slowestLapId
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CircularClockButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    ringColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .border(width = 1.5.dp, color = ringColor, shape = CircleShape)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = containerColor,
            modifier = Modifier
                .fillMaxSize()
                .testTag(testTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
private fun LapRow(
    lap: StopwatchLap,
    isFastest: Boolean,
    isSlowest: Boolean
) {
    val labelColor = when {
        isFastest -> EmeraldStart
        isSlowest -> CrimsonStop
        else -> MaterialTheme.colorScheme.onBackground
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Lap ${lap.number}",
            style = MaterialTheme.typography.titleMedium,
            color = labelColor
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = TimeFormatUtils.formatStopwatch(lap.splitMillis),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 14.sp),
                color = labelColor
            )
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = TimeFormatUtils.formatStopwatch(lap.totalMillis),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
