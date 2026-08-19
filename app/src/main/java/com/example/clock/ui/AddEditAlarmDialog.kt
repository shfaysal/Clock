package com.example.clock.ui

import android.media.RingtoneManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clock.data.Alarm
import com.example.clock.data.ChallengeType
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAlarmDialog(
    alarm: Alarm?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long?,
        hour: Int,
        minute: Int,
        label: String,
        daysOfWeek: Set<Int>,
        vibrate: Boolean,
        soundUri: String?,
        snoozeDurationMinutes: Int,
        challengeType: ChallengeType,
        crescendo: Boolean
    ) -> Unit
) {
    val initialCalendar = Calendar.getInstance()
    var selectedHour by remember { mutableIntStateOf(alarm?.hour ?: initialCalendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableIntStateOf(alarm?.minute ?: initialCalendar.get(Calendar.MINUTE)) }
    var isAm by remember { mutableStateOf(selectedHour < 12) }

    var label by remember { mutableStateOf(alarm?.label ?: "") }
    var selectedDays by remember { mutableStateOf(alarm?.daysOfWeek ?: emptySet()) }
    var vibrate by remember { mutableStateOf(alarm?.vibrate ?: true) }
    var snoozeMinutes by remember { mutableIntStateOf(alarm?.snoozeDurationMinutes ?: 10) }
    var selectedSoundUri by remember { mutableStateOf(alarm?.soundUri) }
    var challengeType by remember { mutableStateOf(alarm?.challengeType ?: ChallengeType.NONE) }
    var crescendo by remember { mutableStateOf(alarm?.crescendo ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (alarm == null) "Add Alarm" else "Edit Alarm",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Time Picker Section
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            // Hour selector
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                TextButton(onClick = {
                                    selectedHour = (selectedHour + 1) % 24
                                    isAm = selectedHour < 12
                                }) {
                                    Text("▲", fontSize = 18.sp)
                                }
                                val displayHour = if (selectedHour % 12 == 0) 12 else selectedHour % 12
                                Text(
                                    text = String.format(Locale.getDefault(), "%02d", displayHour),
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = {
                                    selectedHour = if (selectedHour == 0) 23 else selectedHour - 1
                                    isAm = selectedHour < 12
                                }) {
                                    Text("▼", fontSize = 18.sp)
                                }
                            }

                            Text(
                                text = ":",
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            // Minute selector
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                TextButton(onClick = {
                                    selectedMinute = (selectedMinute + 5) % 60
                                }) {
                                    Text("▲", fontSize = 18.sp)
                                }
                                Text(
                                    text = String.format(Locale.getDefault(), "%02d", selectedMinute),
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = {
                                    selectedMinute = if (selectedMinute < 5) 55 else selectedMinute - 5
                                }) {
                                    Text("▼", fontSize = 18.sp)
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // AM/PM Toggle
                            Column {
                                FilterChip(
                                    selected = isAm,
                                    onClick = {
                                        if (!isAm) {
                                            selectedHour = if (selectedHour >= 12) selectedHour - 12 else selectedHour
                                            isAm = true
                                        }
                                    },
                                    label = { Text("AM") }
                                )
                                FilterChip(
                                    selected = !isAm,
                                    onClick = {
                                        if (isAm) {
                                            selectedHour = if (selectedHour < 12) selectedHour + 12 else selectedHour
                                            isAm = false
                                        }
                                    },
                                    label = { Text("PM") }
                                )
                            }
                        }
                    }
                }

                // Label Input
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Alarm Label") },
                    placeholder = { Text("e.g. Morning Workout") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Alarm, contentDescription = null) }
                )

                // Days Selection (Mon..Sun)
                Text(
                    text = "Repeat Days",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                val daysMap = listOf(
                    1 to "M",
                    2 to "T",
                    3 to "W",
                    4 to "T",
                    5 to "F",
                    6 to "S",
                    7 to "S"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    daysMap.forEach { (dayInt, dayLabel) ->
                        val isSelected = selectedDays.contains(dayInt)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedDays = if (isSelected) {
                                    selectedDays - dayInt
                                } else {
                                    selectedDays + dayInt
                                }
                            },
                            label = {
                                Text(
                                    text = dayLabel,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }

                HorizontalDivider()

                // Wake-Up Challenge Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Extension, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Wake-Up Challenge", fontWeight = FontWeight.Medium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = (challengeType == ChallengeType.NONE),
                        onClick = { challengeType = ChallengeType.NONE },
                        label = { Text("None") }
                    )
                    FilterChip(
                        selected = (challengeType == ChallengeType.MATH),
                        onClick = { challengeType = ChallengeType.MATH },
                        label = { Text("Math Puzzle") }
                    )
                    FilterChip(
                        selected = (challengeType == ChallengeType.SHAKE),
                        onClick = { challengeType = ChallengeType.SHAKE },
                        label = { Text("Shake Phone") }
                    )
                }

                HorizontalDivider()

                // Snooze Duration Choice
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Snooze, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Snooze Duration", fontWeight = FontWeight.Medium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 15, 30).forEach { mins ->
                        FilterChip(
                            selected = (snoozeMinutes == mins),
                            onClick = { snoozeMinutes = mins },
                            label = { Text("${mins}m") }
                        )
                    }
                }

                HorizontalDivider()

                // Volume Crescendo Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Volume Crescendo (Fade-in)", fontWeight = FontWeight.Medium)
                    }
                    Switch(
                        checked = crescendo,
                        onCheckedChange = { crescendo = it }
                    )
                }

                HorizontalDivider()

                // Sound Option
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Ringtone Sound", fontWeight = FontWeight.Medium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = (selectedSoundUri == null),
                        onClick = { selectedSoundUri = null },
                        label = { Text("Default Alarm") }
                    )
                    FilterChip(
                        selected = (selectedSoundUri == RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION).toString()),
                        onClick = { selectedSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION).toString() },
                        label = { Text("Notification") }
                    )
                }

                HorizontalDivider()

                // Vibration Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Vibrate on Alarm", fontWeight = FontWeight.Medium)
                    }
                    Switch(
                        checked = vibrate,
                        onCheckedChange = { vibrate = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        alarm?.id,
                        selectedHour,
                        selectedMinute,
                        label,
                        selectedDays,
                        vibrate,
                        selectedSoundUri,
                        snoozeMinutes,
                        challengeType,
                        crescendo
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
