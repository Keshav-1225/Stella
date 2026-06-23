package com.example.stella.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_config")
data class UserConfig(
    @PrimaryKey val id: Int = 1,
    val name: String = "User",
    val themePreference: String = "System"
)
