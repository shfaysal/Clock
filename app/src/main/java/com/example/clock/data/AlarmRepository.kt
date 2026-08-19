package com.example.clock.data

import android.content.Context
import android.content.SharedPreferences
import com.example.clock.alarm.AlarmScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class AlarmRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scheduler: AlarmScheduler
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _alarms = MutableStateFlow<List<Alarm>>(emptyList())
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()

    init {
        loadAlarms()
    }

    private fun loadAlarms() {
        val jsonString = prefs.getString(KEY_ALARMS, null)
        val loadedList = mutableListOf<Alarm>()

        if (!jsonString.isNullOrEmpty()) {
            try {
                val jsonArray = JSONArray(jsonString)
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    loadedList.add(jsonToAlarm(obj))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Default initial alarm if list is completely empty
        if (loadedList.isEmpty()) {
            val defaultAlarm = Alarm(
                id = 1001L,
                hour = 7,
                minute = 0,
                label = "Morning Alarm",
                isEnabled = true,
                daysOfWeek = setOf(1, 2, 3, 4, 5),
                vibrate = true,
                snoozeDurationMinutes = 10
            )
            loadedList.add(defaultAlarm)
            saveAlarmsToPrefs(loadedList)
            scheduler.schedule(defaultAlarm)
        }

        _alarms.value = loadedList
    }

    private fun saveAlarmsToPrefs(list: List<Alarm>) {
        val jsonArray = JSONArray()
        for (alarm in list) {
            jsonArray.put(alarmToJson(alarm))
        }
        prefs.edit().putString(KEY_ALARMS, jsonArray.toString()).apply()
        _alarms.value = list
    }

    fun addAlarm(alarm: Alarm) {
        val currentList = _alarms.value.toMutableList()
        currentList.removeAll { it.id == alarm.id }
        currentList.add(alarm)
        saveAlarmsToPrefs(currentList)

        if (alarm.isEnabled) {
            scheduler.schedule(alarm)
        } else {
            scheduler.cancel(alarm)
        }
    }

    fun updateAlarm(alarm: Alarm) {
        addAlarm(alarm)
    }

    fun toggleAlarm(alarmId: Long, isEnabled: Boolean) {
        val currentList = _alarms.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == alarmId }
        if (index != -1) {
            val updated = currentList[index].copy(isEnabled = isEnabled)
            currentList[index] = updated
            saveAlarmsToPrefs(currentList)

            if (isEnabled) {
                scheduler.schedule(updated)
            } else {
                scheduler.cancel(updated)
            }
        }
    }

    fun deleteAlarm(alarm: Alarm) {
        val currentList = _alarms.value.toMutableList()
        if (currentList.removeIf { it.id == alarm.id }) {
            saveAlarmsToPrefs(currentList)
            scheduler.cancel(alarm)
        }
    }

    fun getAlarmById(alarmId: Long): Alarm? {
        return _alarms.value.find { it.id == alarmId }
    }

    fun rescheduleAllAlarms() {
        _alarms.value.filter { it.isEnabled }.forEach { alarm ->
            scheduler.schedule(alarm)
        }
    }

    private fun alarmToJson(alarm: Alarm): JSONObject {
        val obj = JSONObject()
        obj.put("id", alarm.id)
        obj.put("hour", alarm.hour)
        obj.put("minute", alarm.minute)
        obj.put("label", alarm.label)
        obj.put("isEnabled", alarm.isEnabled)
        obj.put("vibrate", alarm.vibrate)
        obj.put("soundUri", alarm.soundUri ?: "")
        obj.put("snoozeDurationMinutes", alarm.snoozeDurationMinutes)
        obj.put("challengeType", alarm.challengeType.name)
        obj.put("crescendo", alarm.crescendo)

        val daysArray = JSONArray()
        alarm.daysOfWeek.forEach { daysArray.put(it) }
        obj.put("daysOfWeek", daysArray)
        return obj
    }

    private fun jsonToAlarm(obj: JSONObject): Alarm {
        val daysSet = mutableSetOf<Int>()
        val daysArray = obj.optJSONArray("daysOfWeek")
        if (daysArray != null) {
            for (i in 0 until daysArray.length()) {
                daysSet.add(daysArray.getInt(i))
            }
        }

        val challengeName = obj.optString("challengeType", ChallengeType.NONE.name)
        val challengeType = try { ChallengeType.valueOf(challengeName) } catch (e: Exception) { ChallengeType.NONE }

        return Alarm(
            id = obj.getLong("id"),
            hour = obj.getInt("hour"),
            minute = obj.getInt("minute"),
            label = obj.optString("label", "Alarm"),
            isEnabled = obj.optBoolean("isEnabled", true),
            daysOfWeek = daysSet,
            vibrate = obj.optBoolean("vibrate", true),
            soundUri = obj.optString("soundUri").ifEmpty { null },
            snoozeDurationMinutes = obj.optInt("snoozeDurationMinutes", 10),
            challengeType = challengeType,
            crescendo = obj.optBoolean("crescendo", false)
        )
    }

    companion object {
        private const val PREFS_NAME = "clock_alarm_prefs"
        private const val KEY_ALARMS = "key_alarms"
    }
}
