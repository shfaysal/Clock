package com.example.clock.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.clock.R
import com.example.clock.alarm.AlarmScheduler
import com.example.clock.data.AlarmRepository
import com.example.clock.data.ChallengeType
import com.example.clock.ui.AlarmRingingActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AlarmService : Service() {
    @Inject lateinit var repository: AlarmRepository
    @Inject lateinit var scheduler: AlarmScheduler

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var crescendoJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_ALARM

        when (action) {
            ACTION_START_ALARM -> {
                val alarmId = intent?.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L) ?: -1L
                val label = intent?.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Alarm"
                val soundUri = intent?.getStringExtra(AlarmScheduler.EXTRA_ALARM_SOUND_URI)
                val vibrate = intent?.getBooleanExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, true) ?: true
                val snoozeMinutes = intent?.getIntExtra(AlarmScheduler.EXTRA_ALARM_SNOOZE_MINUTES, 10) ?: 10
                val challengeType = intent?.getStringExtra(AlarmScheduler.EXTRA_ALARM_CHALLENGE_TYPE) ?: ChallengeType.NONE.name
                val crescendo = intent?.getBooleanExtra(AlarmScheduler.EXTRA_ALARM_CRESCENDO, false) ?: false

                startForegroundNotification(alarmId, label, soundUri, vibrate, snoozeMinutes, challengeType, crescendo)
                startRingtoneAndVibration(soundUri, vibrate, crescendo)
            }
            ACTION_STOP_ALARM -> {
                val alarmId = intent?.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L) ?: -1L
                handleDismiss(alarmId)
                stopSelf()
            }
            ACTION_SNOOZE_ALARM -> {
                val alarmId = intent?.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L) ?: -1L
                val label = intent?.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Alarm"
                val soundUri = intent?.getStringExtra(AlarmScheduler.EXTRA_ALARM_SOUND_URI)
                val vibrate = intent?.getBooleanExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, true) ?: true
                val snoozeMinutes = intent?.getIntExtra(AlarmScheduler.EXTRA_ALARM_SNOOZE_MINUTES, 10) ?: 10

                handleSnooze(alarmId, label, soundUri, vibrate, snoozeMinutes)
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private fun handleDismiss(alarmId: Long) {
        if (alarmId != -1L) {
            val alarm = repository.getAlarmById(alarmId)
            if (alarm != null && alarm.daysOfWeek.isEmpty()) {
                repository.toggleAlarm(alarmId, false)
            }
        }
    }

    private fun handleSnooze(
        alarmId: Long,
        label: String,
        soundUri: String?,
        vibrate: Boolean,
        snoozeMinutes: Int
    ) {
        scheduler.scheduleSnooze(alarmId, label, soundUri, vibrate, snoozeMinutes)
    }

    private fun startForegroundNotification(
        alarmId: Long,
        label: String,
        soundUri: String?,
        vibrate: Boolean,
        snoozeMinutes: Int,
        challengeType: String,
        crescendo: Boolean
    ) {
        createNotificationChannel()

        val ringingIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_ALARM_SOUND_URI, soundUri)
            putExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, vibrate)
            putExtra(AlarmScheduler.EXTRA_ALARM_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(AlarmScheduler.EXTRA_ALARM_CHALLENGE_TYPE, challengeType)
            putExtra(AlarmScheduler.EXTRA_ALARM_CRESCENDO, crescendo)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            0,
            ringingIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_STOP_ALARM
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
        }
        val dismissPendingIntent = PendingIntent.getService(
            this,
            1,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_SNOOZE_ALARM
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_ALARM_SOUND_URI, soundUri)
            putExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, vibrate)
            putExtra(AlarmScheduler.EXTRA_ALARM_SNOOZE_MINUTES, snoozeMinutes)
        }
        val snoozePendingIntent = PendingIntent.getService(
            this,
            2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Alarm Ringing: $label")
            .setContentText("Tap to open or dismiss")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(0, "Dismiss", dismissPendingIntent)
            .addAction(0, "Snooze (${snoozeMinutes}m)", snoozePendingIntent)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun startRingtoneAndVibration(soundUriString: String?, vibrate: Boolean, crescendo: Boolean) {
        stopMediaAndVibration()

        try {
            val uri: Uri = if (!soundUriString.isNullOrEmpty()) {
                Uri.parse(soundUriString)
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }

            mediaPlayer = MediaPlayer().apply {
                setDataSource(applicationContext, uri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                isLooping = true
                if (crescendo) {
                    setVolume(0.1f, 0.1f)
                }
                prepare()
                start()
            }

            if (crescendo) {
                crescendoJob = serviceScope.launch {
                    val steps = 30
                    for (i in 1..steps) {
                        delay(1000L)
                        val vol = 0.1f + (0.9f * (i.toFloat() / steps))
                        mediaPlayer?.setVolume(vol, vol)
                    }
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (vibrate) {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            val pattern = longArrayOf(0, 1000, 1000)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        }
    }

    private fun stopMediaAndVibration() {
        crescendoJob?.cancel()
        crescendoJob = null

        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            vibrator?.cancel()
            vibrator = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Notification",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Foreground channel for active alarm triggers"
                setSound(null, null)
                enableVibration(false)
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        stopMediaAndVibration()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ALARM = "com.example.clock.ACTION_START_ALARM"
        const val ACTION_STOP_ALARM = "com.example.clock.ACTION_STOP_ALARM"
        const val ACTION_SNOOZE_ALARM = "com.example.clock.ACTION_SNOOZE_ALARM"

        const val CHANNEL_ID = "alarm_ringing_channel"
        const val NOTIFICATION_ID = 2001
    }
}
