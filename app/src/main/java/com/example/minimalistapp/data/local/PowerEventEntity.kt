package com.example.minimalistapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "power_events")
data class PowerEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val type: String, // SHUTDOWN or BOOT
    val timestamp: Long
)

