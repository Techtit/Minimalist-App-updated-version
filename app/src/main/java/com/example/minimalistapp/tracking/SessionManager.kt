package com.example.minimalistapp.tracking

import android.util.Log
import com.example.minimalistapp.data.remote.dto.PostData

object SessionManager {
    private var isSessionActive = false
    private var currentAppName: String? = null
    private val sessionPosts = mutableListOf<PostData>()

    private var sessionId: String = ""
    private var sessionStartMs: Long = 0
    var lastCaptureTimeMs: Long = 0

    fun startSession(appName: String) {
        if (isSessionActive && currentAppName == appName) return
        endSession()

        isSessionActive = true
        currentAppName = appName
        sessionPosts.clear()

        sessionId = java.util.UUID.randomUUID().toString()
        sessionStartMs = System.currentTimeMillis()
        lastCaptureTimeMs = sessionStartMs
        Log.d("SessionManager", "Started session for $appName")
    }

    /** Add a text-only post scraped via AccessibilityService or OCR. */
    fun addTextPost(text: String, dwellTime: Float, source: String = "accessibility") {
        if (!isSessionActive) return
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
        if (!isSessionActive) return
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
            UploadManager.uploadSession(
                sessionId = sessionId,
                sessionStart = sessionStartMs,
                sessionEnd = sessionEndMs,
                posts = postsCopy
            )
        }

        isSessionActive = false
        currentAppName = null
        sessionPosts.clear()
    }
}
