package com.example.minimalistapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnalyzeRequest(
    @SerialName("user_id") val userId: String,
    @SerialName("session_id") val sessionId: String,
    @SerialName("session_start_utc") val sessionStart: String,
    @SerialName("session_end_utc") val sessionEnd: String,
    @SerialName("circadian_score") val circadianScore: Float,
    @SerialName("post_count") val postCount: Int,
    val posts: List<PostData>
)

@Serializable
data class PostData(
    @SerialName("extracted_text") val extractedText: String? = null,
    @SerialName("image_base64") val screenshotBase64: String? = null,
    @SerialName("dwell_time_seconds") val dwellTimeSeconds: Float,
    val source: String   // "accessibility", "ocr", "screenshot"
)

@Serializable
data class AttentionPerPostDto(
    @SerialName("post_id") val postId: String,
    @SerialName("dwell_seconds") val dwellSeconds: Float,
    @SerialName("attention_level") val attentionLevel: String,
    @SerialName("attention_label") val attentionLabel: String,
    @SerialName("pct_of_session") val pctOfSession: Float
)

@Serializable
data class AttentionSpanDto(
    @SerialName("total_session_seconds") val totalSessionSeconds: Float,
    @SerialName("avg_dwell_seconds") val avgDwellSeconds: Float,
    @SerialName("max_dwell_seconds") val maxDwellSeconds: Float,
    @SerialName("min_dwell_seconds") val minDwellSeconds: Float,
    @SerialName("dwell_std_dev") val dwellStdDev: Float,
    @SerialName("attention_health") val attentionHealth: String,
    @SerialName("attention_summary") val attentionSummary: String,
    @SerialName("scroll_speed_posts_per_min") val scrollSpeedPostsPerMin: Float,
    @SerialName("per_post") val perPost: List<AttentionPerPostDto>
)

@Serializable
data class AnalyzeResponse(
    @SerialName("toxicity_score") val toxicityScore: Float,
    @SerialName("addictiveness_score") val addictivenessScore: Float,
    @SerialName("positivity_score") val positivityScore: Float,
    @SerialName("emotional_intensity") val emotionalIntensity: Float,
    @SerialName("circadian_score") val circadianScore: Float,
    @SerialName("wellness_index") val wellnessIndex: Float,
    val recommendation: String,
    val insights: List<String> = emptyList(),
    @SerialName("attention_span") val attentionSpan: AttentionSpanDto? = null
)
