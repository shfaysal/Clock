package com.example.clock.ui.stopwatch

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class LapRecord(
    val lapNumber: Int,
    val lapTimeMillis: Long,
    val totalTimeMillis: Long
) {
    fun getFormattedLapTime(): String = formatMillis(lapTimeMillis)
    fun getFormattedTotalTime(): String = formatMillis(totalTimeMillis)

    companion object {
        fun formatMillis(millis: Long): String {
            val minutes = (millis / 1000) / 60
            val seconds = (millis / 1000) % 60
            val hundredths = (millis % 1000) / 10
            return String.format(Locale.getDefault(), "%02d:%02d.%02d", minutes, seconds, hundredths)
        }
    }
}

@HiltViewModel
class StopwatchViewModel @Inject constructor() : ViewModel() {
    private val _elapsedMillis = MutableStateFlow(0L)
    val elapsedMillis: StateFlow<Long> = _elapsedMillis.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _laps = MutableStateFlow<List<LapRecord>>(emptyList())
    val laps: StateFlow<List<LapRecord>> = _laps.asStateFlow()

    private var startTimeRealtime = 0L
    private var accumulatedTimeMillis = 0L
    private var lastLapTimeMillis = 0L

    fun start() {
        if (_isRunning.value) return
        _isRunning.value = true
        startTimeRealtime = SystemClock.elapsedRealtime()

        viewModelScope.launch {
            while (_isRunning.value) {
                val now = SystemClock.elapsedRealtime()
                _elapsedMillis.value = accumulatedTimeMillis + (now - startTimeRealtime)
                delay(10L)
            }
        }
    }

    fun pause() {
        if (!_isRunning.value) return
        _isRunning.value = false
        val now = SystemClock.elapsedRealtime()
        accumulatedTimeMillis += (now - startTimeRealtime)
        _elapsedMillis.value = accumulatedTimeMillis
    }

    fun reset() {
        _isRunning.value = false
        accumulatedTimeMillis = 0L
        startTimeRealtime = 0L
        lastLapTimeMillis = 0L
        _elapsedMillis.value = 0L
        _laps.value = emptyList()
    }

    fun recordLap() {
        val total = _elapsedMillis.value
        val lapTime = total - lastLapTimeMillis
        lastLapTimeMillis = total

        val newLap = LapRecord(
            lapNumber = _laps.value.size + 1,
            lapTimeMillis = lapTime,
            totalTimeMillis = total
        )
        _laps.value = listOf(newLap) + _laps.value
    }
}
