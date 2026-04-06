package com.example.minimalistapp.data.repository

import android.util.Log
import com.example.minimalistapp.data.local.FeedInsightDao
import com.example.minimalistapp.data.local.FeedInsightEntity
import com.example.minimalistapp.data.remote.WellnessApi
import com.example.minimalistapp.data.remote.dto.AnalyzeRequest
import com.example.minimalistapp.domain.repository.WellnessRepository
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import javax.inject.Inject

class WellnessRepositoryImpl @Inject constructor(
    private val api: WellnessApi,
    private val dao: FeedInsightDao
) : WellnessRepository {

    companion object {
        private const val TAG = "WellnessRepo"
    }

    override suspend fun analyzeAndSaveSession(request: AnalyzeRequest) {
        Log.d(TAG, "Uploading session with ${request.posts.size} posts to ${WellnessApi.BASE_URL}")

        val response = try {
            api.analyzeSession(request)
        } catch (e: IOException) {
            Log.e(TAG, "Network error calling Railway API — is the device online?", e)
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "API call failed (serialization or server error)", e)
            throw e
        }

        Log.d(TAG, "Received analysis: wellness=${response.wellnessIndex}, " +
                "toxicity=${response.toxicityScore}, positivity=${response.positivityScore}")

        val entity = FeedInsightEntity(
            timestampMs = System.currentTimeMillis(),
            toxicityScore = response.toxicityScore,
            addictivenessScore = response.addictivenessScore,
            positivityScore = response.positivityScore,
            emotionalIntensity = response.emotionalIntensity,
            circadianScore = response.circadianScore,
            wellnessIndex = response.wellnessIndex,
            recommendation = response.recommendation,
            insights = response.insights,
            attentionSummary = response.attentionSpan?.attentionSummary
        )

        try {
            dao.insertInsight(entity)
            Log.d(TAG, "Saved insight to Room DB (wellnessIndex=${entity.wellnessIndex})")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save insight to Room DB", e)
            throw e
        }
    }

    override fun getLatestInsight(): Flow<FeedInsightEntity?> {
        return dao.getLatestInsight()
    }

    override fun getAllInsights(): Flow<List<FeedInsightEntity>> {
        return dao.getAllInsights()
    }
}

