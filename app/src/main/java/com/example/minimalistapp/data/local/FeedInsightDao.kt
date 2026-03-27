package com.example.minimalistapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedInsightDao {
    @Insert
    suspend fun insertInsight(insight: FeedInsightEntity)

    @Query("SELECT * FROM feed_insights ORDER BY timestampMs DESC LIMIT 1")
    fun getLatestInsight(): Flow<FeedInsightEntity?>

    @Query("SELECT * FROM feed_insights ORDER BY timestampMs DESC")
    fun getAllInsights(): Flow<List<FeedInsightEntity>>
}
