package com.example.minimalistapp.tracking

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.*

class FeedTrackingAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "FeedTracking"
        private const val DWELL_THRESHOLD_MS = 3000L        // 3.0 seconds
        private const val MIN_TEXT_LENGTH = 20               // chars needed for text-only post
    }

    private val targetApps = mapOf(
        "com.instagram.android"       to "Instagram",
        "com.zhiliaoapp.musically"    to "TikTok",
        "com.reddit.frontpage"        to "Reddit",
        "com.twitter.android"         to "X",
        "twitter.android"             to "X"
    )

    private var currentApp: String? = null
    private var scrollJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.packageName == null) return
        val pkg = event.packageName.toString()

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                if (targetApps.containsKey(pkg)) {
                    if (currentApp != pkg) {
                        Log.d(TAG, "Target app opened: ${targetApps[pkg]} ($pkg)")
                        currentApp = pkg
                        SessionManager.startSession(pkg)
                        resetDwellTimer()
                    }
                } else if (!pkg.contains("systemui") && !pkg.contains("launcher")) {
                    if (currentApp != null) {
                        Log.d(TAG, "Target app exited: $currentApp")
                        SessionManager.endSession()
                        currentApp = null
                        scrollJob?.cancel()
                    }
                }
            }

            AccessibilityEvent.TYPE_VIEW_SCROLLED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                if (currentApp == pkg) {
                    resetDwellTimer()
                }
            }
        }
    }

    private fun resetDwellTimer() {
        scrollJob?.cancel()
        scrollJob = scope.launch {
            delay(DWELL_THRESHOLD_MS)
            Log.d(TAG, "Dwell > 3.0s. Scraping accessibility tree...")

            val scrapedText = scrapeNodeTree(rootInActiveWindow)
            Log.d(TAG, "Scraped ${scrapedText.length} chars: ${scrapedText.take(100)}...")

            if (scrapedText.length >= MIN_TEXT_LENGTH) {
                // Text-only post — no screenshot needed
                val now = System.currentTimeMillis()
                val dwell = (now - SessionManager.lastCaptureTimeMs) / 1000f
                SessionManager.lastCaptureTimeMs = now
                SessionManager.addTextPost(scrapedText, dwell)
                Log.d(TAG, "Added TEXT post (source: accessibility)")
            } else {
                // Visual-only post — fall back to screenshot + OCR
                Log.d(TAG, "Insufficient text. Triggering screenshot fallback...")
                val captureIntent = Intent(applicationContext, ScreenshotService::class.java).apply {
                    action = ScreenshotService.ACTION_CAPTURE
                }
                startService(captureIntent)
            }
        }
    }

    /**
     * Recursively traverse the AccessibilityNodeInfo tree and
     * extract all visible text (captions, usernames, hashtags).
     */
    private fun scrapeNodeTree(node: AccessibilityNodeInfo?): String {
        if (node == null) return ""

        val sb = StringBuilder()

        // Extract this node's text
        node.text?.let { text ->
            val t = text.toString().trim()
            if (t.isNotEmpty() && t.length > 2) {
                sb.append(t).append(" ")
            }
        }

        // Also check contentDescription (alt-text for images)
        node.contentDescription?.let { desc ->
            val d = desc.toString().trim()
            if (d.isNotEmpty() && d.length > 5) {
                sb.append(d).append(" ")
            }
        }

        // Recurse into children
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                sb.append(scrapeNodeTree(child))
                child.recycle()
            }
        }

        return sb.toString()
    }

    override fun onInterrupt() {
        Log.w(TAG, "Service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
