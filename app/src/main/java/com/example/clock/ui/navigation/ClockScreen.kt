package com.example.clock.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

enum class ClockScreen(val title: String, val icon: ImageVector) {
    ALARMS("Alarms", Icons.Default.Alarm),
    WORLD_CLOCK("World Clock", Icons.Default.Language),
    STOPWATCH("Stopwatch", Icons.Default.Timer),
    TIMER("Timer", Icons.Default.HourglassBottom)
}
