package com.example.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlarmEntity
import com.example.data.CityOption
import com.example.data.ClockDatabase
import com.example.data.ClockRepository
import com.example.data.WorldCityEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class StopwatchLap(
    val number: Int,
    val splitMillis: Long,
    val totalMillis: Long
)

data class StopwatchState(
    val elapsedMillis: Long = 0L,
    val isRunning: Boolean = false,
    val laps: List<StopwatchLap> = emptyList()
)

data class TimerState(
    val initialSeconds: Int = 60,
    val remainingSeconds: Int = 60,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false
) {
    val progress: Float
        get() = if (initialSeconds <= 0) 0f else (remainingSeconds.toFloat() / initialSeconds.toFloat()).coerceIn(0f, 1f)
}

class ClockViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ClockRepository

    val alarms: StateFlow<List<AlarmEntity>>
    val cities: StateFlow<List<WorldCityEntity>>

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _stopwatch = MutableStateFlow(StopwatchState())
    val stopwatch: StateFlow<StopwatchState> = _stopwatch.asStateFlow()

    private val _timer = MutableStateFlow(TimerState())
    val timer: StateFlow<TimerState> = _timer.asStateFlow()

    private val _timerCompleteEvent = MutableStateFlow(0L)
    val timerCompleteEvent: StateFlow<Long> = _timerCompleteEvent.asStateFlow()

    private var stopwatchJob: Job? = null
    private var stopwatchStartRealtime = 0L
    private var stopwatchAccumulated = 0L
    private var lastLapTotalMillis = 0L

    private var timerJob: Job? = null
    private var timerEndRealtime = 0L

    init {
        val db = ClockDatabase.getInstance(application)
        repository = ClockRepository(db.alarmDao(), db.worldCityDao())

        alarms = repository.alarms.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
        cities = repository.cities.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            repository.seedDefaultsIfEmpty()
        }

        // World Clock live ticker aligned to seconds
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                val delayMs = (1000L - (now % 1000L)).coerceAtLeast(100L)
                delay(delayMs)
            }
        }
    }

    // --- World Clock actions ---
    fun addCity(option: CityOption) {
        viewModelScope.launch {
            repository.addCity(option)
        }
    }

    fun removeCity(zoneId: String) {
        viewModelScope.launch {
            repository.removeCity(zoneId)
        }
    }

    // --- Alarm actions ---
    fun saveAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.saveAlarm(alarm)
        }
    }

    fun toggleAlarm(id: Int, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleAlarm(id, enabled)
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.deleteAlarm(alarm)
        }
    }

    // --- Stopwatch actions ---
    fun toggleStopwatch() {
        val current = _stopwatch.value
        if (current.isRunning) {
            stopwatchAccumulated = current.elapsedMillis
            stopwatchJob?.cancel()
            stopwatchJob = null
            _stopwatch.update { it.copy(isRunning = false) }
        } else {
            stopwatchStartRealtime = SystemClock.elapsedRealtime()
            _stopwatch.update { it.copy(isRunning = true) }
            stopwatchJob?.cancel()
            stopwatchJob = viewModelScope.launch {
                while (isActive) {
                    val elapsed = stopwatchAccumulated + (SystemClock.elapsedRealtime() - stopwatchStartRealtime)
                    _stopwatch.update { it.copy(elapsedMillis = elapsed) }
                    delay(16L)
                }
            }
        }
    }

    fun recordLapOrResetStopwatch() {
        val current = _stopwatch.value
        if (current.isRunning) {
            val total = current.elapsedMillis
            val split = (total - lastLapTotalMillis).coerceAtLeast(0L)
            lastLapTotalMillis = total
            val lap = StopwatchLap(
                number = current.laps.size + 1,
                splitMillis = split,
                totalMillis = total
            )
            _stopwatch.update { it.copy(laps = listOf(lap) + it.laps) }
        } else {
            stopwatchJob?.cancel()
            stopwatchJob = null
            stopwatchAccumulated = 0L
            lastLapTotalMillis = 0L
            _stopwatch.value = StopwatchState()
        }
    }

    // --- Timer actions ---
    fun setTimerDuration(seconds: Int) {
        val safeSeconds = seconds.coerceIn(1, 23 * 3600 + 59 * 60 + 59)
        timerJob?.cancel()
        timerJob = null
        _timer.value = TimerState(
            initialSeconds = safeSeconds,
            remainingSeconds = safeSeconds,
            isRunning = false,
            isCompleted = false
        )
    }

    fun toggleTimer() {
        val current = _timer.value
        if (current.isRunning) {
            timerJob?.cancel()
            timerJob = null
            _timer.update { it.copy(isRunning = false) }
        } else {
            val startSeconds = if (current.remainingSeconds <= 0) current.initialSeconds else current.remainingSeconds
            if (startSeconds <= 0) return
            timerEndRealtime = SystemClock.elapsedRealtime() + startSeconds * 1000L
            _timer.update {
                it.copy(
                    remainingSeconds = startSeconds,
                    isRunning = true,
                    isCompleted = false
                )
            }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (isActive) {
                    val remainingMs = timerEndRealtime - SystemClock.elapsedRealtime()
                    if (remainingMs <= 0L) {
                        _timer.update {
                            it.copy(remainingSeconds = 0, isRunning = false, isCompleted = true)
                        }
                        _timerCompleteEvent.value = System.currentTimeMillis()
                        break
                    }
                    val remainingSec = ((remainingMs + 999L) / 1000L).toInt()
                    _timer.update {
                        if (it.remainingSeconds != remainingSec) it.copy(remainingSeconds = remainingSec) else it
                    }
                    delay(120L)
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null
        _timer.update {
            it.copy(
                remainingSeconds = it.initialSeconds,
                isRunning = false,
                isCompleted = false
            )
        }
    }

    fun dismissTimerCompleted() {
        resetTimer()
    }

    override fun onCleared() {
        stopwatchJob?.cancel()
        timerJob?.cancel()
        super.onCleared()
    }
}
