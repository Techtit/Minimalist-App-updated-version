package com.example.minimalistapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "screen_events")
data class ScreenEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // SCREEN_OFF or UNLOCK
    val timestamp: Long
)
