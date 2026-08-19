package com.example.clock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.clock.ui.AlarmListScreen
import com.example.clock.ui.AlarmViewModel
import com.example.clock.ui.navigation.ClockScreen
import com.example.clock.ui.stopwatch.StopwatchScreen
import com.example.clock.ui.theme.ClockTheme
import com.example.clock.ui.timer.TimerScreen
import com.example.clock.ui.worldclock.WorldClockScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val alarmViewModel: AlarmViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClockTheme {
                var currentTab by remember { mutableStateOf(ClockScreen.ALARMS) }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            ClockScreen.entries.forEach { screen ->
                                NavigationBarItem(
                                    selected = (currentTab == screen),
                                    onClick = { currentTab = screen },
                                    icon = { Icon(screen.icon, contentDescription = screen.title) },
                                    label = { Text(screen.title) }
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    when (currentTab) {
                        ClockScreen.ALARMS -> AlarmListScreen(viewModel = alarmViewModel, modifier = modifier)
                        ClockScreen.WORLD_CLOCK -> WorldClockScreen(modifier = modifier)
                        ClockScreen.STOPWATCH -> StopwatchScreen(modifier = modifier)
                        ClockScreen.TIMER -> TimerScreen(modifier = modifier)
                    }
                }
            }
        }
    }
}