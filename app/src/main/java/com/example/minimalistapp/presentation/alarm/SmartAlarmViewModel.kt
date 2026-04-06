package com.example.minimalistapp.presentation.alarm

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minimalistapp.BuildConfig
import com.example.minimalistapp.data.alarm.SmartAlarmScheduler
import com.example.minimalistapp.data.preferences.AlarmPreferences
import com.example.minimalistapp.data.remote.ElevenLabsService
import com.example.minimalistapp.data.remote.GeminiContent
import com.example.minimalistapp.data.remote.GeminiPart
import com.example.minimalistapp.data.remote.GeminiRequest
import com.example.minimalistapp.data.remote.GeminiService
import com.example.minimalistapp.data.remote.TtsRequest
import com.example.minimalistapp.data.remote.VoiceAddResponse
import com.example.minimalistapp.data.remote.extractText
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SmartAlarmViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val alarmPreferences: AlarmPreferences,
    private val alarmScheduler: SmartAlarmScheduler,
    private val elevenLabsService: ElevenLabsService,
    private val geminiService: GeminiService
) : ViewModel() {

    val alarmEnabled: StateFlow<Boolean> = alarmPreferences.enabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), false
    )

    val alarmHour: StateFlow<Int> = alarmPreferences.hour.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), 7
    )

    val alarmMinute: StateFlow<Int> = alarmPreferences.minute.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), 0
    )

    val voiceId: StateFlow<String?> = alarmPreferences.voiceId.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), null
    )

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private val _previewState = MutableStateFlow<PreviewState>(PreviewState.Idle)
    val previewState: StateFlow<PreviewState> = _previewState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null

    fun toggleAlarm(enabled: Boolean) {
        viewModelScope.launch {
            alarmPreferences.setEnabled(enabled)
            if (enabled) {
                alarmScheduler.schedule(alarmHour.value, alarmMinute.value)
            } else {
                alarmScheduler.cancel()
            }
        }
    }

    fun setTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            alarmPreferences.setTime(hour, minute)
            if (alarmEnabled.value) {
                alarmScheduler.schedule(hour, minute)
            }
        }
    }

    fun uploadVoiceFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _uploadState.value = UploadState.Loading
            try {
                val bytes = appContext.contentResolver.openInputStream(uri)?.readBytes()
                    ?: throw Exception("Cannot read file")
                val body = bytes.toRequestBody("audio/mpeg".toMediaType())
                val part = MultipartBody.Part.createFormData("files", "voice.mp3", body)
                val nameBody = "mornin_voice".toRequestBody("text/plain".toMediaType())
                val response = elevenLabsService.addVoice(
                    apiKey = BuildConfig.ELEVENLABS_API_KEY,
                    name = nameBody,
                    files = part
                )
                alarmPreferences.setVoiceId(response.voiceId)
                _uploadState.value = UploadState.Success(response.voiceId)
            } catch (e: Exception) {
                _uploadState.value = UploadState.Error(e.message ?: "Upload failed")
            }
        }
    }

    fun uploadVoiceFromRecording(audioFile: File) {
        viewModelScope.launch(Dispatchers.IO) {
            _uploadState.value = UploadState.Loading
            try {
                val bytes = audioFile.readBytes()
                val body = bytes.toRequestBody("audio/mpeg".toMediaType())
                val part = MultipartBody.Part.createFormData("files", audioFile.name, body)
                val nameBody = "mornin_voice".toRequestBody("text/plain".toMediaType())
                val response = elevenLabsService.addVoice(
                    apiKey = BuildConfig.ELEVENLABS_API_KEY,
                    name = nameBody,
                    files = part
                )
                alarmPreferences.setVoiceId(response.voiceId)
                _uploadState.value = UploadState.Success(response.voiceId)
            } catch (e: Exception) {
                _uploadState.value = UploadState.Error(e.message ?: "Upload failed")
            }
        }
    }

    fun previewAlarm() {
        viewModelScope.launch(Dispatchers.IO) {
            _previewState.value = PreviewState.Loading
            try {
                val currentVoiceId = voiceId.value
                    ?: run {
                        _previewState.value = PreviewState.Error("No voice added yet")
                        return@launch
                    }

                val prompt = "Generate a short, soft, caring, human-like wake up message. " +
                        "Keep it under 2 sentences. Be warm and gentle. Do not use emojis."
                val request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(parts = listOf(GeminiPart(text = prompt)))
                    )
                )
                val geminiResponse = geminiService.generateContent(
                    apiKey = BuildConfig.GEMINI_API_KEY,
                    request = request
                )
                val message = geminiResponse.extractText()

                val audioResponse = elevenLabsService.textToSpeech(
                    apiKey = BuildConfig.ELEVENLABS_API_KEY,
                    voiceId = currentVoiceId,
                    request = TtsRequest(text = message)
                )
                val audioBytes = audioResponse.bytes()

                val tempFile = File(appContext.cacheDir, "preview_alarm.mp3")
                tempFile.writeBytes(audioBytes)

                mediaPlayer?.release()
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(tempFile.absolutePath)
                    prepare()
                    setOnCompletionListener {
                        it.release()
                        mediaPlayer = null
                        tempFile.delete()
                        _previewState.value = PreviewState.Idle
                    }
                    start()
                }
                _previewState.value = PreviewState.Playing(message)
            } catch (e: Exception) {
                _previewState.value = PreviewState.Error(e.message ?: "Preview failed")
            }
        }
    }

    override fun onCleared() {
        mediaPlayer?.release()
        mediaPlayer = null
        super.onCleared()
    }
}

sealed interface UploadState {
    data object Idle : UploadState
    data object Loading : UploadState
    data class Success(val voiceId: String) : UploadState
    data class Error(val message: String) : UploadState
}

sealed interface PreviewState {
    data object Idle : PreviewState
    data object Loading : PreviewState
    data class Playing(val message: String) : PreviewState
    data class Error(val message: String) : PreviewState
}
