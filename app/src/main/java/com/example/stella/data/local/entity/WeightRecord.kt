package com.example.stella.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_records")
data class WeightRecord(
    @PrimaryKey val date: Long, // Date at start of day (timestamp)
    val weight: Float
)
