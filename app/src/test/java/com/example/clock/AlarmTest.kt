package com.example.clock

import com.example.clock.data.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class AlarmTest {

    @Test
    fun test12HourTimeFormattingMorning() {
        val alarm = Alarm(hour = 7, minute = 30)
        assertEquals("07:30", alarm.getFormattedTime12Hour())
        assertEquals("AM", alarm.getAmPm())
    }

    @Test
    fun test12HourTimeFormattingEvening() {
        val alarm = Alarm(hour = 19, minute = 45)
        assertEquals("07:45", alarm.getFormattedTime12Hour())
        assertEquals("PM", alarm.getAmPm())
    }

    @Test
    fun test12HourTimeFormattingMidnightAndNoon() {
        val midnight = Alarm(hour = 0, minute = 0)
        assertEquals("12:00", midnight.getFormattedTime12Hour())
        assertEquals("AM", midnight.getAmPm())

        val noon = Alarm(hour = 12, minute = 15)
        assertEquals("12:15", noon.getFormattedTime12Hour())
        assertEquals("PM", noon.getAmPm())
    }

    @Test
    fun testDaysStringFormatting() {
        val onceAlarm = Alarm(hour = 8, minute = 0, daysOfWeek = emptySet())
        assertEquals("Once", onceAlarm.getDaysString())

        val everydayAlarm = Alarm(hour = 8, minute = 0, daysOfWeek = setOf(1, 2, 3, 4, 5, 6, 7))
        assertEquals("Everyday", everydayAlarm.getDaysString())

        val weekdayAlarm = Alarm(hour = 8, minute = 0, daysOfWeek = setOf(1, 2, 3, 4, 5))
        assertEquals("Weekdays", weekdayAlarm.getDaysString())

        val weekendAlarm = Alarm(hour = 8, minute = 0, daysOfWeek = setOf(6, 7))
        assertEquals("Weekends", weekendAlarm.getDaysString())

        val customDays = Alarm(hour = 8, minute = 0, daysOfWeek = setOf(1, 3, 5))
        assertEquals("Mon, Wed, Fri", customDays.getDaysString())
    }

    @Test
    fun testCalculateNextTriggerTimeFuture() {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.HOUR_OF_DAY, 2)
        }

        val alarm = Alarm(
            hour = calendar.get(Calendar.HOUR_OF_DAY),
            minute = calendar.get(Calendar.MINUTE)
        )

        val triggerTime = alarm.calculateNextTriggerTime(fromMillis = now)
        assertTrue(triggerTime >= now)
    }
}
