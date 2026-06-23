package com.example.stella.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.stella.domain.model.UserConfig

@Database(
    entities = [UserConfig::class],
    version = 1,
    exportSchema = false
)
abstract class StellaDatabase : RoomDatabase() {
    // DAOs will be added here
}
