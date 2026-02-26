package com.example.minimalistapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "config")
data class ConfigEntity(
    @PrimaryKey
    val id: Int = 1,
    val analysisWindowMinutes: Int,
    val microWakeThresholdSec: Int,
    val minSleepGapMinutes: Int
)
