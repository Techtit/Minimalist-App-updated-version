package com.example.minimalistapp.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ElevenLabsService {

    @Multipart
    @POST("v1/voices/add")
    suspend fun addVoice(
        @Header("xi-api-key") apiKey: String,
        @Part("name") name: RequestBody,
        @Part files: MultipartBody.Part
    ): VoiceAddResponse

    @POST("v1/text-to-speech/{voice_id}")
    suspend fun textToSpeech(
        @Header("xi-api-key") apiKey: String,
        @Path("voice_id") voiceId: String,
        @Body request: TtsRequest
    ): ResponseBody

    companion object {
        const val BASE_URL = "https://api.elevenlabs.io/"
    }
}

@Serializable
data class VoiceAddResponse(
    @SerialName("voice_id") val voiceId: String
)

@Serializable
data class TtsRequest(
    val text: String,
    @SerialName("model_id") val modelId: String = "eleven_multilingual_v2",
    @SerialName("voice_settings") val voiceSettings: VoiceSettings = VoiceSettings()
)

@Serializable
data class VoiceSettings(
    val stability: Float = 0.5f,
    @SerialName("similarity_boost") val similarityBoost: Float = 0.75f,
    val style: Float = 0.0f,
    @SerialName("use_speaker_boost") val useSpeakerBoost: Boolean = true
)
