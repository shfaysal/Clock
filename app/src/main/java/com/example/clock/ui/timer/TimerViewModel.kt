package com.example.clock.ui.timer

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clock.service.TimerService
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

@HiltViewModel
class TimerViewModel @Inject constructor() : ViewModel() {
    private val _totalSeconds = MutableStateFlow(300) // Default 5 mins
    val totalSeconds: StateFlow<Int> = _totalSeconds.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(300)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var timerJob: Job? = null

    fun setDuration(seconds: Int) {
        if (_isRunning.value) return
        _totalSeconds.value = seconds
        _remainingSeconds.value = seconds
    }

    fun start(context: Context) {
        if (_isRunning.value || _remainingSeconds.value <= 0) return
        _isRunning.value = true

        timerJob = viewModelScope.launch {
            while (_remainingSeconds.value > 0 && _isRunning.value) {
                delay(1000L)
                _remainingSeconds.value -= 1
            }

            if (_remainingSeconds.value <= 0 && _isRunning.value) {
                _isRunning.value = false
                // Trigger Timer Alert Service
                val serviceIntent = Intent(context, TimerService::class.java).apply {
                    putExtra(TimerService.EXTRA_TIMER_LABEL, "Countdown Timer")
                }
                context.startService(serviceIntent)
            }
        }
    }

    fun pause() {
        _isRunning.value = false
        timerJob?.cancel()
        timerJob = null
    }

    fun reset() {
        pause()
        _remainingSeconds.value = _totalSeconds.value
    }

    fun getFormattedTime(): String {
        val totalSecs = _remainingSeconds.value
        val hours = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60
        val secs = totalSecs % 60

        return if (hours > 0) {
            String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
        }
    }

    fun getProgress(): Float {
        val total = _totalSeconds.value
        if (total <= 0) return 0f
        return _remainingSeconds.value.toFloat() / total.toFloat()
    }
}
