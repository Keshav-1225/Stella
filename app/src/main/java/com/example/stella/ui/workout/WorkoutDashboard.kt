package com.example.stella.ui.workout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.stella.ui.workout.components.WeightGraph
import com.example.stella.ui.workout.components.WorkoutCalendar

@Composable
fun WorkoutDashboard(
    viewModel: WorkoutViewModel,
    onRecordWorkout: () -> Unit
) {
    val sessions by viewModel.allSessions.collectAsState()
    val weightRecords by viewModel.weightRecords.collectAsState()
    val selectedDateDetails by viewModel.selectedDateDetails.collectAsState()
    val unfinishedSession by viewModel.unfinishedSession.collectAsState()
    var showCalendar by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "Workout Dashboard",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (unfinishedSession != null) "Unfinished Session" else "Hit the gym today?", 
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRecordWorkout) {
                        Text(if (unfinishedSession != null) "Continue Recording" else "Record Session")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Weight Progress", style = MaterialTheme.typography.titleLarge)
            WeightGraph(
                weightRecords = weightRecords,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Calendar", 
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showCalendar = !showCalendar }) {
                    Icon(
                        imageVector = if (showCalendar) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle Calendar"
                    )
                }
            }
        }

        if (showCalendar) {
            item {
                WorkoutCalendar(
                    sessions = sessions,
                    onDateClick = { date -> 
                        viewModel.getSessionDetails(date)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (selectedDateDetails.isNotEmpty()) {
            item {
                Text(
                    text = "Session Details", 
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            items(selectedDateDetails) { exercise ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = exercise.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        exercise.sets.forEach { set ->
                            Text(
                                text = "Set ${set.setNumber}: ${set.reps} reps @ ${set.weight} kg",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        } else if (showCalendar) {
            item {
                Text(
                    text = "No workout recorded for this date",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
