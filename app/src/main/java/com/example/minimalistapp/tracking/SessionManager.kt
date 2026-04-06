package com.example.minimalistapp.tracking

import android.util.Log
import com.example.minimalistapp.data.remote.dto.PostData
import kotlinx.coroutines.launch

object SessionManager {
    private var isSessionActive = false
    private var currentAppName: String? = null
    private val sessionPosts = mutableListOf<PostData>()

    private var sessionId: String = ""
    private var sessionStartMs: Long = 0
    var lastCaptureTimeMs: Long = 0

    private var flushJob: kotlinx.coroutines.Job? = null
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default)

    fun startSession(appName: String) {
        if (isSessionActive && currentAppName == appName) {
            resetFlushTimer()
            return
        }
        endSession()

        isSessionActive = true
        currentAppName = appName
        sessionPosts.clear()

        sessionId = java.util.UUID.randomUUID().toString()
        sessionStartMs = System.currentTimeMillis()
        lastCaptureTimeMs = sessionStartMs
        Log.d("SessionManager", "Started session for $appName")
        resetFlushTimer()
    }

    private fun resetFlushTimer() {
        flushJob?.cancel()
        flushJob = scope.launch {
            kotlinx.coroutines.delay(60_000L) // Auto-flush after 60s of no captures
            endSession()
        }
    }

    /** Add a text-only post scraped via AccessibilityService or OCR. */
    fun addTextPost(text: String, dwellTime: Float, source: String = "accessibility") {
        if (!isSessionActive) {
            startSession("AutoScraped")
        } else {
            resetFlushTimer()
        }
        
        sessionPosts.add(
            PostData(
                extractedText = text,
                screenshotBase64 = null,
                dwellTimeSeconds = dwellTime,
                source = source
            )
        )
        Log.d("SessionManager", "Added TEXT post ($source). Dwell: $dwellTime. Total: ${sessionPosts.size}")
    }

    /** Add a screenshot-based post (fallback when text extraction fails). */
    fun addScreenshot(base64Image: String) {
        if (!isSessionActive) {
            startSession("AutoScreenshot")
        } else {
            resetFlushTimer()
        }
        
        val now = System.currentTimeMillis()
        val dwellTime = (now - lastCaptureTimeMs) / 1000f
        lastCaptureTimeMs = now

        sessionPosts.add(
            PostData(
                extractedText = null,
                screenshotBase64 = base64Image,
                dwellTimeSeconds = dwellTime,
                source = "screenshot"
            )
        )
        Log.d("SessionManager", "Added SCREENSHOT post. Dwell: $dwellTime. Total: ${sessionPosts.size}")
    }

    /** Add a post where OCR extracted text from a screenshot on-device. */
    fun addOcrPost(text: String, dwellTime: Float) {
        addTextPost(text, dwellTime, source = "ocr")
    }

    fun endSession() {
        if (!isSessionActive) return
        Log.d("SessionManager", "Ended session for $currentAppName. Bundling ${sessionPosts.size} posts.")

        val sessionEndMs = System.currentTimeMillis()

        if (sessionPosts.isNotEmpty()) {
            val postsCopy = sessionPosts.toList()
            val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }
            UploadManager.uploadSession(
                sessionId = sessionId,
                sessionStart = dateFormat.format(java.util.Date(sessionStartMs)),
                sessionEnd = dateFormat.format(java.util.Date(sessionEndMs)),
                circadianScore = computeCircadianScore(),
                posts = postsCopy
            )
        }

        isSessionActive = false
        currentAppName = null
        sessionPosts.clear()
    }

    /**
     * Compute a circadian wellness score (0.0–1.0) based on current hour.
     * Late-night social media usage (11 PM – 5 AM) → low score (~0.2).
     * Early morning / daytime usage → high score (~0.8–1.0).
     */
    private fun computeCircadianScore(): Float {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 6..9   -> 1.0f   // morning — healthy
            in 10..17 -> 0.9f   // daytime — fine
            in 18..21 -> 0.7f   // evening — moderate
            in 22..22 -> 0.4f   // late evening — poor
            in 23..23 -> 0.2f   // late night — bad
            in 0..5   -> 0.15f  // midnight–5am — worst
            else      -> 0.5f
        }
    }
}

