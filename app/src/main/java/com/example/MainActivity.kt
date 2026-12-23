package com.example

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AlarmsScreen
import com.example.ui.screens.StopwatchScreen
import com.example.ui.screens.TimersScreen
import com.example.ui.screens.WorldClockScreen
import com.example.ui.theme.ClockTheme
import com.example.viewmodel.ClockViewModel

enum class ClockTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    WORLD_CLOCK(
        labelRes = R.string.tab_world_clock,
        selectedIcon = Icons.Rounded.Public,
        unselectedIcon = Icons.Outlined.Public,
        testTag = "tab_world_clock"
    ),
    ALARMS(
        labelRes = R.string.tab_alarms,
        selectedIcon = Icons.Rounded.Alarm,
        unselectedIcon = Icons.Outlined.Alarm,
        testTag = "tab_alarms"
    ),
    STOPWATCH(
        labelRes = R.string.tab_stopwatch,
        selectedIcon = Icons.Rounded.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "tab_stopwatch"
    ),
    TIMERS(
        labelRes = R.string.tab_timers,
        selectedIcon = Icons.Rounded.HourglassBottom,
        unselectedIcon = Icons.Outlined.HourglassEmpty,
        testTag = "tab_timers"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            ClockTheme {
                ClockApp()
            }
        }
    }
}

@Composable
private fun ClockApp(viewModel: ClockViewModel = viewModel()) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(ClockTab.WORLD_CLOCK) }

    val cities by viewModel.cities.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val stopwatchState by viewModel.stopwatch.collectAsStateWithLifecycle()
    val timerState by viewModel.timer.collectAsStateWithLifecycle()
    val timerCompleteEvent by viewModel.timerCompleteEvent.collectAsStateWithLifecycle()

    LaunchedEffect(timerCompleteEvent) {
        if (timerCompleteEvent > 0L) {
            triggerTimerFeedback(context)
        }
    }

    // Back returns to World Clock from secondary tabs
    BackHandler(enabled = selectedTab != ClockTab.WORLD_CLOCK) {
        selectedTab = ClockTab.WORLD_CLOCK
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    ClockBottomBar(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    ClockNavigationRail(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it }
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = selectedTab,
                        label = "clock_tab_transition"
                    ) { tab ->
                        when (tab) {
                            ClockTab.WORLD_CLOCK -> WorldClockScreen(
                                cities = cities,
                                nowMillis = nowMillis,
                                onAddCity = viewModel::addCity,
                                onRemoveCity = viewModel::removeCity
                            )

                            ClockTab.ALARMS -> AlarmsScreen(
                                alarms = alarms,
                                nowMillis = nowMillis,
                                onSaveAlarm = viewModel::saveAlarm,
                                onToggleAlarm = viewModel::toggleAlarm,
                                onDeleteAlarm = viewModel::deleteAlarm
                            )

                            ClockTab.STOPWATCH -> StopwatchScreen(
                                state = stopwatchState,
                                onToggle = viewModel::toggleStopwatch,
                                onLapOrReset = viewModel::recordLapOrResetStopwatch
                            )

                            ClockTab.TIMERS -> TimersScreen(
                                state = timerState,
                                onSetDuration = viewModel::setTimerDuration,
                                onToggle = viewModel::toggleTimer,
                                onReset = viewModel::resetTimer,
                                onDismissComplete = viewModel::dismissTimerCompleted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockBottomBar(
    selectedTab: ClockTab,
    onSelectTab: (ClockTab) -> Unit
) {
    androidx.compose.foundation.layout.Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 0.dp
        ) {
            ClockTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val label = stringResource(tab.labelRes)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = label
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(tab.testTag)
                )
            }
        }
    }
}

@Composable
private fun ClockNavigationRail(
    selectedTab: ClockTab,
    onSelectTab: (ClockTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        ClockTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val label = stringResource(tab.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = { Text(text = label, maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}

private fun triggerTimerFeedback(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 220, 120, 220), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 220, 120, 220), -1)
            }
        }
    } catch (_: Exception) {
        // Ignore if vibrator unavailable
    }

    try {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                tone.release()
            } catch (_: Exception) {
            }
        }, 450L)
    } catch (_: Exception) {
        // Ignore if audio unavailable
    }
}
