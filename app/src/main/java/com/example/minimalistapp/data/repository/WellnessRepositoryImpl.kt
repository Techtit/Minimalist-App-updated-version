package com.example.minimalistapp.data.repository

import android.util.Log
import com.example.minimalistapp.data.local.FeedInsightDao
import com.example.minimalistapp.data.local.FeedInsightEntity
import com.example.minimalistapp.data.remote.WellnessApi
import com.example.minimalistapp.data.remote.dto.AnalyzeRequest
import com.example.minimalistapp.domain.repository.WellnessRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class WellnessRepositoryImpl @Inject constructor(
    private val api: WellnessApi,
    private val dao: FeedInsightDao
) : WellnessRepository {

    override suspend fun analyzeAndSaveSession(request: AnalyzeRequest) {
        try {
            Log.d("WellnessRepo", "Uploading session with ${request.posts.size} posts")
            val response = api.analyzeSession(request)
            Log.d("WellnessRepo", "Received analysis: Grade ${response.wellnessIndex}")
            
            val entity = FeedInsightEntity(
                timestampMs = System.currentTimeMillis(),
                toxicityScore = response.toxicityScore,
                addictivenessScore = response.addictivenessScore,
                positivityScore = response.positivityScore,
                emotionalIntensity = response.emotionalIntensity,
                circadianScore = response.circadianScore,
                wellnessIndex = response.wellnessIndex,
                recommendation = response.recommendation
            )
            dao.insertInsight(entity)
            Log.d("WellnessRepo", "Saved insight to DB")
        } catch (e: Exception) {
            Log.e("WellnessRepo", "Error analyzing session", e)
        }
    }

    override fun getLatestInsight(): Flow<FeedInsightEntity?> {
        return dao.getLatestInsight()
    }

    override fun getAllInsights(): Flow<List<FeedInsightEntity>> {
        return dao.getAllInsights()
    }
}
