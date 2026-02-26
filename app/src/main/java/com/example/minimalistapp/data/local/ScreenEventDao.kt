package com.example.minimalistapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ScreenEventDao {

    @Insert
    suspend fun insert(event: ScreenEventEntity)

    @Query("SELECT * FROM screen_events ORDER BY timestamp DESC")
    suspend fun getAll(): List<ScreenEventEntity>
}
