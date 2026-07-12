package com.example.stella.ui.workout.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stella.data.local.entity.WeightRecord
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WeightGraph(
    weightRecords: List<WeightRecord>,
    modifier: Modifier = Modifier
) {
    if (weightRecords.isEmpty()) return

    // Ensure unique dates (latest weight per day) to avoid duplicates
    val distinctRecords = weightRecords.groupBy { record ->
        val cal = Calendar.getInstance().apply { timeInMillis = record.date }
        "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }.map { it.value.last() }.sortedBy { it.date }

    val minWeight = distinctRecords.minOf { it.weight }
    val maxWeight = distinctRecords.maxOf { it.weight }
    
    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(220.dp).padding(horizontal = 32.dp, vertical = 16.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val padding = 20.dp.toPx()
                val graphHeight = size.height - padding * 2
                val graphWidth = size.width
                
                val weightRange = (maxWeight - minWeight).coerceAtLeast(1f)
                val firstDate = distinctRecords.first().date
                val lastDate = distinctRecords.last().date
                val timeRange = (lastDate - firstDate).coerceAtLeast(1L)
                
                val points = distinctRecords.map { record ->
                    val x = if (timeRange == 0L) 0f else {
                        (record.date - firstDate).toFloat() / timeRange * graphWidth
                    }
                    val y = graphHeight - (record.weight - minWeight) / weightRange * graphHeight + padding
                    Offset(x, y)
                }

                if (points.size > 1) {
                    val path = Path()
                    path.moveTo(points[0].x, points[0].y)
                    
                    for (i in 0 until points.size - 1) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        
                        // Control points for smooth curve
                        val cp1 = Offset(p0.x + (p1.x - p0.x) / 2f, p0.y)
                        val cp2 = Offset(p0.x + (p1.x - p0.x) / 2f, p1.y)
                        
                        path.cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, p1.x, p1.y)
                    }
                    
                    drawPath(
                        path = path,
                        color = Color(0xFF2196F3),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }

                // Draw dots
                points.forEach { point ->
                    drawCircle(
                        color = Color(0xFF2196F3),
                        radius = 4.dp.toPx(),
                        center = point
                    )
                }
            }
            
            // Y-axis labels
            Column(
                modifier = Modifier.fillMaxHeight().align(Alignment.CenterStart),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${maxWeight.toInt()} kg", fontSize = 10.sp, color = Color.Gray)
                Text("${minWeight.toInt()} kg", fontSize = 10.sp, color = Color.Gray)
            }
        }
        
        // X-axis labels
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val df = SimpleDateFormat("MMM dd", Locale.getDefault())
            Text(df.format(Date(distinctRecords.first().date)), fontSize = 10.sp, color = Color.Gray)
            if (distinctRecords.size > 1) {
                Text(df.format(Date(distinctRecords.last().date)), fontSize = 10.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        
        // Addons: Lightest and Heaviest
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Lightest", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text("${minWeight} kg", style = MaterialTheme.typography.bodyMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Heaviest", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text("${maxWeight} kg", style = MaterialTheme.typography.bodyMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }
    }
}
