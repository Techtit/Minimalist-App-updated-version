package com.example.minimalistapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnalyzeRequest(
    @SerialName("user_id") val userId: String,
    @SerialName("session_id") val sessionId: String,
    @SerialName("session_start") val sessionStart: Long,
    @SerialName("session_end") val sessionEnd: Long,
    @SerialName("post_count") val postCount: Int,
    val posts: List<PostData>
)

@Serializable
data class PostData(
    @SerialName("extracted_text") val extractedText: String? = null,
    @SerialName("screenshot_base64") val screenshotBase64: String? = null,
    @SerialName("dwell_time_seconds") val dwellTimeSeconds: Float,
    val source: String   // "accessibility", "ocr", "screenshot"
)

@Serializable
data class AnalyzeResponse(
    @SerialName("toxicity_score") val toxicityScore: Float,
    @SerialName("addictiveness_score") val addictivenessScore: Float,
    @SerialName("positivity_score") val positivityScore: Float,
    @SerialName("emotional_intensity") val emotionalIntensity: Float,
    @SerialName("circadian_score") val circadianScore: Float,
    @SerialName("wellness_index") val wellnessIndex: Float,
    val recommendation: String
)
