package com.example.stella.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long, // Timestamp
    val muscleGroups: String, // Comma separated list like "Back, Biceps"
    val bodyWeight: Float,
    val currentStep: Int = 1,
    val isFinished: Boolean = false
)
