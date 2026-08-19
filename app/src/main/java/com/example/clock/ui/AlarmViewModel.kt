package com.example.clock.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.clock.data.Alarm
import com.example.clock.data.AlarmRepository
import com.example.clock.data.ChallengeType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AlarmRepository(application)

    val alarms: StateFlow<List<Alarm>> = repository.alarms

    private val _selectedAlarm = MutableStateFlow<Alarm?>(null)
    val selectedAlarm: StateFlow<Alarm?> = _selectedAlarm.asStateFlow()

    private val _isAddEditSheetOpen = MutableStateFlow(false)
    val isAddEditSheetOpen: StateFlow<Boolean> = _isAddEditSheetOpen.asStateFlow()

    fun openAddAlarmDialog() {
        _selectedAlarm.value = null
        _isAddEditSheetOpen.value = true
    }

    fun openEditAlarmDialog(alarm: Alarm) {
        _selectedAlarm.value = alarm
        _isAddEditSheetOpen.value = true
    }

    fun closeAddEditDialog() {
        _isAddEditSheetOpen.value = false
        _selectedAlarm.value = null
    }

    fun saveAlarm(
        id: Long?,
        hour: Int,
        minute: Int,
        label: String,
        daysOfWeek: Set<Int>,
        vibrate: Boolean,
        soundUri: String?,
        snoozeDurationMinutes: Int,
        challengeType: ChallengeType = ChallengeType.NONE,
        crescendo: Boolean = false
    ) {
        val newOrUpdated = Alarm(
            id = id ?: System.currentTimeMillis(),
            hour = hour,
            minute = minute,
            label = label.ifBlank { "Alarm" },
            isEnabled = true,
            daysOfWeek = daysOfWeek,
            vibrate = vibrate,
            soundUri = soundUri,
            snoozeDurationMinutes = snoozeDurationMinutes,
            challengeType = challengeType,
            crescendo = crescendo
        )
        repository.addAlarm(newOrUpdated)
        closeAddEditDialog()
    }

    fun toggleAlarm(alarm: Alarm, isEnabled: Boolean) {
        repository.toggleAlarm(alarm.id, isEnabled)
    }

    fun deleteAlarm(alarm: Alarm) {
        repository.deleteAlarm(alarm)
    }
}
