package com.example.clock.ui.stopwatch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopwatchScreen(
    viewModel: StopwatchViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val elapsedMillis by viewModel.elapsedMillis.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val laps by viewModel.laps.collectAsState()

    val formattedTime = remember(elapsedMillis) {
        LapRecord.formatMillis(elapsedMillis)
    }

    val fastestLapMillis = remember(laps) {
        if (laps.size < 2) null else laps.minOf { it.lapTimeMillis }
    }
    val slowestLapMillis = remember(laps) {
        if (laps.size < 2) null else laps.maxOf { it.lapTimeMillis }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stopwatch", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main Digital Stopwatch Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formattedTime,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Controls (Start, Pause, Lap, Reset)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset / Lap button
                IconButton(
                    onClick = {
                        if (isRunning) {
                            viewModel.recordLap()
                        } else {
                            viewModel.reset()
                        }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Flag else Icons.Default.Refresh,
                        contentDescription = if (isRunning) "Lap" else "Reset",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Play / Pause main button
                IconButton(
                    onClick = {
                        if (isRunning) viewModel.pause() else viewModel.start()
                    },
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(
                            if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start",
                        tint = if (isRunning) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Lap Records Table
            if (laps.isNotEmpty()) {
                Text(
                    text = "Laps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                )

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(laps, key = { it.lapNumber }) { lap ->
                        val isFastest = (fastestLapMillis != null && lap.lapTimeMillis == fastestLapMillis)
                        val isSlowest = (slowestLapMillis != null && lap.lapTimeMillis == slowestLapMillis)

                        val textColor = when {
                            isFastest -> Color(0xFF2E7D32) // Green
                            isSlowest -> Color(0xFFD32F2F) // Red
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isFastest -> Color(0xFFE8F5E9)
                                    isSlowest -> Color(0xFFFFEBEE)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Lap ${lap.lapNumber}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFastest || isSlowest) textColor else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = lap.getFormattedLapTime(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isFastest || isSlowest) textColor else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = lap.getFormattedTotalTime(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
