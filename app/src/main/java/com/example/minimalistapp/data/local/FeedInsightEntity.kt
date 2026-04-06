package com.example.minimalistapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_insights")
data class FeedInsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestampMs: Long,
    val toxicityScore: Float,
    val addictivenessScore: Float,
    val positivityScore: Float,
    val emotionalIntensity: Float,
    val circadianScore: Float,
    val wellnessIndex: Float,
    val recommendation: String,
    val insights: List<String> = emptyList(),
    val attentionSummary: String? = null
)
