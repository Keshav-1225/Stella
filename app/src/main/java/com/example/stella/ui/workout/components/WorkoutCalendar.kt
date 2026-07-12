package com.example.stella.ui.workout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stella.data.local.entity.WorkoutSession
import java.util.*

@Composable
fun WorkoutCalendar(
    sessions: List<WorkoutSession>,
    onDateClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val calendar = Calendar.getInstance()
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)
    
    // Simple calendar for the current month
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    val days = (1..daysInMonth).toList()
    val paddedDays = List(firstDayOfWeek) { -1 } + days

    Column(modifier = modifier) {
        Text(
            text = java.text.SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(8.dp)
        )
        
        // Days of week header
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).padding(4.dp)) {
                    Text(it, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
        
        // Calendar days
        val chunks = paddedDays.chunked(7)
        chunks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    if (day != -1) {
                        val date = Calendar.getInstance().apply {
                            set(Calendar.YEAR, currentYear)
                            set(Calendar.MONTH, currentMonth)
                            set(Calendar.DAY_OF_MONTH, day)
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                        
                        val session = sessions.find { isSameDay(it.date, date) }
                        val highlightColor = getHighlightColor(session?.muscleGroups ?: "")

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(4.dp)
                                .background(highlightColor, CircleShape)
                                .clickable { onDateClick(date) }
                        ) {
                            Text(
                                text = day.toString(),
                                color = if (highlightColor != Color.Transparent) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                    }
                }
                // Pad the last row if needed
                if (week.size < 7) {
                    repeat(7 - week.size) {
                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
        }
    }
}

private fun isSameDay(t1: Long, t2: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
    val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
           c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}

private fun getHighlightColor(muscleGroups: String): Color {
    return when {
        muscleGroups.contains("Chest", ignoreCase = true) -> Color(0xFF2196F3) // Blue
        muscleGroups.contains("Back", ignoreCase = true) -> Color(0xFFF44336) // Red
        muscleGroups.contains("Legs", ignoreCase = true) || muscleGroups.contains("Shoulders", ignoreCase = true) -> Color(0xFF4CAF50) // Green
        else -> Color.Transparent
    }
}
