package com.example.clock.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class CityTime(
    val id: String,
    val cityName: String,
    val countryName: String,
    val timeZoneId: String
) {
    fun getFormattedTime(): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
        return sdf.format(Date())
    }

    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
        return sdf.format(Date())
    }

    fun getTimeDifferenceString(): String {
        val localOffset = TimeZone.getDefault().getOffset(System.currentTimeMillis())
        val cityOffset = TimeZone.getTimeZone(timeZoneId).getOffset(System.currentTimeMillis())

        val diffMillis = cityOffset - localOffset
        val diffHours = diffMillis / (1000 * 60 * 60)
        val diffMins = Math.abs((diffMillis / (1000 * 60)) % 60)

        if (diffMillis == 0) return "Same time as local"

        val direction = if (diffMillis > 0) "ahead" else "behind"
        val hoursAbs = Math.abs(diffHours)

        return if (diffMins > 0) {
            "${hoursAbs}h ${diffMins}m $direction"
        } else {
            "${hoursAbs}h $direction"
        }
    }

    fun isDayTime(): Boolean {
        val cal = java.util.Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
        val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
        return hour in 6..18
    }

    companion object {
        val ALL_CITIES = listOf(
            CityTime("london", "London", "United Kingdom", "Europe/London"),
            CityTime("new_york", "New York", "United States", "America/New_York"),
            CityTime("tokyo", "Tokyo", "Japan", "Asia/Tokyo"),
            CityTime("paris", "Paris", "France", "Europe/Paris"),
            CityTime("sydney", "Sydney", "Australia", "Australia/Sydney"),
            CityTime("dubai", "Dubai", "United Arab Emirates", "Asia/Dubai"),
            CityTime("singapore", "Singapore", "Singapore", "Asia/Singapore"),
            CityTime("los_angeles", "Los Angeles", "United States", "America/Los_Angeles"),
            CityTime("dhaka", "Dhaka", "Bangladesh", "Asia/Dhaka"),
            CityTime("toronto", "Toronto", "Canada", "America/Toronto"),
            CityTime("berlin", "Berlin", "Germany", "Europe/Berlin"),
            CityTime("beijing", "Beijing", "China", "Asia/Shanghai"),
            CityTime("seoul", "Seoul", "South Korea", "Asia/Seoul"),
            CityTime("cairo", "Cairo", "Egypt", "Africa/Cairo"),
            CityTime("rio", "Rio de Janeiro", "Brazil", "America/Sao_Paulo")
        )
    }
}
