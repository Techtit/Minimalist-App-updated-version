package com.example.minimalistapp.domain.repository

import com.example.minimalistapp.data.local.FeedInsightEntity
import com.example.minimalistapp.data.remote.dto.AnalyzeRequest
import kotlinx.coroutines.flow.Flow

interface WellnessRepository {
    suspend fun analyzeAndSaveSession(request: AnalyzeRequest)
    fun getLatestInsight(): Flow<FeedInsightEntity?>
    fun getAllInsights(): Flow<List<FeedInsightEntity>>
}
