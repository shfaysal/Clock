package com.example.clock

import com.example.clock.data.CityTime
import com.example.clock.ui.stopwatch.LapRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockSuiteTest {

    @Test
    fun testCityTimeFormatting() {
        val city = CityTime("london", "London", "United Kingdom", "Europe/London")
        assertNotNull(city.getFormattedTime())
        assertNotNull(city.getFormattedDate())
        assertNotNull(city.getTimeDifferenceString())
    }

    @Test
    fun testLapRecordFormatting() {
        val formatted = LapRecord.formatMillis(65430L) // 1 min, 5 sec, 43 hundredths
        assertEquals("01:05.43", formatted)
    }

    @Test
    fun testPreloadedWorldCities() {
        assertTrue(CityTime.ALL_CITIES.isNotEmpty())
        val london = CityTime.ALL_CITIES.find { it.cityName == "London" }
        assertNotNull(london)
    }
}
