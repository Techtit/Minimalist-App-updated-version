package com.example.minimalistapp.data.remote

import com.example.minimalistapp.data.remote.dto.AnalyzeRequest
import com.example.minimalistapp.data.remote.dto.AnalyzeResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface WellnessApi {
    @POST("/api/analyze")
    suspend fun analyzeSession(@Body request: AnalyzeRequest): AnalyzeResponse

    companion object {
        // We'll use a placeholder until you provide the exact Railway URL
        // or you can configure this in your dependency injection module
        const val BASE_URL = "https://wellnees-engine-production-20e7.up.railway.app/" 
    }
}
