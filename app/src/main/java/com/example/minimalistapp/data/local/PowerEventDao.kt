package com.example.minimalistapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PowerEventDao {

    @Insert
    suspend fun insert(event: PowerEventEntity)

    @Query("SELECT * FROM power_events ORDER BY timestamp DESC")
    suspend fun getAll(): List<PowerEventEntity>
}
