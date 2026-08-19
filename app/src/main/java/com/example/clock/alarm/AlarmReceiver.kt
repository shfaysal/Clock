package com.example.clock.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.clock.data.ChallengeType
import com.example.clock.service.AlarmService
import com.example.clock.ui.AlarmRingingActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == AlarmScheduler.ACTION_TRIGGER_ALARM) {
            val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
            val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Alarm"
            val soundUri = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_SOUND_URI)
            val vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, true)
            val snoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_SNOOZE_MINUTES, 10)
            val challengeType = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_CHALLENGE_TYPE) ?: ChallengeType.NONE.name
            val crescendo = intent.getBooleanExtra(AlarmScheduler.EXTRA_ALARM_CRESCENDO, false)

            // Start Foreground Ringing Service
            val serviceIntent = Intent(context, AlarmService::class.java).apply {
                action = AlarmService.ACTION_START_ALARM
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
                putExtra(AlarmScheduler.EXTRA_ALARM_SOUND_URI, soundUri)
                putExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, vibrate)
                putExtra(AlarmScheduler.EXTRA_ALARM_SNOOZE_MINUTES, snoozeMinutes)
                putExtra(AlarmScheduler.EXTRA_ALARM_CHALLENGE_TYPE, challengeType)
                putExtra(AlarmScheduler.EXTRA_ALARM_CRESCENDO, crescendo)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }

            // Launch Full Screen Ringing Activity
            val ringingIntent = Intent(context, AlarmRingingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
                putExtra(AlarmScheduler.EXTRA_ALARM_SOUND_URI, soundUri)
                putExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, vibrate)
                putExtra(AlarmScheduler.EXTRA_ALARM_SNOOZE_MINUTES, snoozeMinutes)
                putExtra(AlarmScheduler.EXTRA_ALARM_CHALLENGE_TYPE, challengeType)
                putExtra(AlarmScheduler.EXTRA_ALARM_CRESCENDO, crescendo)
            }
            context.startActivity(ringingIntent)
        }
    }
}
