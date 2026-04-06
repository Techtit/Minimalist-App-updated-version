package com.example.minimalistapp.data.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import com.example.minimalistapp.BuildConfig
import com.example.minimalistapp.R
import com.example.minimalistapp.data.preferences.AlarmPreferences
import com.example.minimalistapp.data.remote.ElevenLabsService
import com.example.minimalistapp.data.remote.GeminiContent
import com.example.minimalistapp.data.remote.GeminiPart
import com.example.minimalistapp.data.remote.GeminiRequest
import com.example.minimalistapp.data.remote.GeminiService
import com.example.minimalistapp.data.remote.TtsRequest
import com.example.minimalistapp.data.remote.extractText
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class SmartAlarmService : Service() {

    @Inject lateinit var geminiService: GeminiService
    @Inject lateinit var elevenLabsService: ElevenLabsService
    @Inject lateinit var alarmPreferences: AlarmPreferences

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mediaPlayer: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        scope.launch {
            try {
                val message = generateWakeUpMessage()
                val voiceId = alarmPreferences.voiceId.firstOrNull()
                if (voiceId != null) {
                    val audioBytes = synthesizeSpeech(voiceId, message)
                    playAudio(audioBytes)
                } else {
                    stopSelf()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private suspend fun generateWakeUpMessage(): String {
        val prompt = "Generate a short, soft, caring, human-like wake up message. " +
                "Keep it under 2 sentences. Be warm and gentle. Do not use emojis."
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            )
        )
        val response = geminiService.generateContent(
            apiKey = BuildConfig.GEMINI_API_KEY,
            request = request
        )
        return response.extractText()
    }

    private suspend fun synthesizeSpeech(voiceId: String, text: String): ByteArray {
        val response = elevenLabsService.textToSpeech(
            apiKey = BuildConfig.ELEVENLABS_API_KEY,
            voiceId = voiceId,
            request = TtsRequest(text = text)
        )
        return response.bytes()
    }

    private fun playAudio(audioBytes: ByteArray) {
        val tempFile = File(cacheDir, "alarm_audio.mp3")
        tempFile.writeBytes(audioBytes)

        mediaPlayer = MediaPlayer().apply {
            setDataSource(tempFile.absolutePath)
            prepare()
            setOnCompletionListener {
                it.release()
                mediaPlayer = null
                tempFile.delete()
                stopSelf()
            }
            start()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Smart Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Mornin' smart alarm notification"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Mornin'")
            .setContentText("Your gentle wake-up is playing…")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
    }

    override fun onDestroy() {
        mediaPlayer?.release()
        mediaPlayer = null
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "smart_alarm_channel"
        private const val NOTIFICATION_ID = 9002
    }
}
