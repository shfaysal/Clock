package com.example.clock.data

import java.util.Calendar
import java.util.Locale

enum class ChallengeType {
    NONE,
    MATH,
    SHAKE
}

data class Alarm(
    val id: Long = System.currentTimeMillis(),
    val hour: Int,
    val minute: Int,
    val label: String = "Alarm",
    val isEnabled: Boolean = true,
    val daysOfWeek: Set<Int> = emptySet(), // 1 = Mon, 2 = Tue, 3 = Wed, 4 = Thu, 5 = Fri, 6 = Sat, 7 = Sun
    val vibrate: Boolean = true,
    val soundUri: String? = null,
    val snoozeDurationMinutes: Int = 10,
    val challengeType: ChallengeType = ChallengeType.NONE,
    val crescendo: Boolean = false
) {
    fun getFormattedTime12Hour(): String {
        val calendarHour = if (hour % 12 == 0) 12 else hour % 12
        return String.format(Locale.getDefault(), "%02d:%02d", calendarHour, minute)
    }

    fun getAmPm(): String {
        return if (hour < 12) "AM" else "PM"
    }

    fun getFormattedTime24Hour(): String {
        return String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
    }

    fun getDaysString(): String {
        if (daysOfWeek.isEmpty()) return "Once"
        if (daysOfWeek.size == 7) return "Everyday"
        if (daysOfWeek == setOf(1, 2, 3, 4, 5)) return "Weekdays"
        if (daysOfWeek == setOf(6, 7)) return "Weekends"

        val dayNames = mapOf(
            1 to "Mon",
            2 to "Tue",
            3 to "Wed",
            4 to "Thu",
            5 to "Fri",
            6 to "Sat",
            7 to "Sun"
        )
        return daysOfWeek.sorted().mapNotNull { dayNames[it] }.joinToString(", ")
    }

    /**
     * Calculates the target execution time in milliseconds.
     */
    fun calculateNextTriggerTime(fromMillis: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = fromMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (daysOfWeek.isEmpty()) {
            // One-time alarm
            if (calendar.timeInMillis <= fromMillis) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            return calendar.timeInMillis
        }

        // Repeating alarm: find closest future matching day
        for (i in 0..7) {
            val checkTime = calendar.timeInMillis
            val currentCalendarDay = calendar.get(Calendar.DAY_OF_WEEK)
            val convertedDay = when (currentCalendarDay) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                Calendar.SUNDAY -> 7
                else -> 1
            }

            if (daysOfWeek.contains(convertedDay) && checkTime > fromMillis) {
                return checkTime
            }
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        return calendar.timeInMillis
    }
}
