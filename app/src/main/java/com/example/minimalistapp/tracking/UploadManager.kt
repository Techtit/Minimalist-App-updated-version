package com.example.minimalistapp.tracking

import android.content.Context
import android.util.Log
import com.example.minimalistapp.data.remote.dto.AnalyzeRequest
import com.example.minimalistapp.data.remote.dto.PostData
import com.example.minimalistapp.domain.repository.WellnessRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object UploadManager {

    private const val TAG = "UploadManager"

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface UploadManagerEntryPoint {
        fun wellnessRepository(): WellnessRepository
        fun supabaseClient(): SupabaseClient
    }

    private var appContext: Context? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun uploadSession(
        sessionId: String,
        sessionStart: String,
        sessionEnd: String,
        circadianScore: Float,
        posts: List<PostData>
    ) {
        val context = appContext ?: run {
            Log.e(TAG, "Context not initialised — call UploadManager.init() first")
            return
        }

        Log.d(TAG, "Uploading session $sessionId with ${posts.size} posts")

        val entryPoint = try {
            EntryPointAccessors.fromApplication(
                context,
                UploadManagerEntryPoint::class.java
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get Hilt entry point", e)
            return
        }

        val repository = entryPoint.wellnessRepository()

        // Supabase auth is optional — don't let it kill the upload
        val userId = try {
            val supabase = entryPoint.supabaseClient()
            supabase.auth.currentUserOrNull()?.id ?: "anonymous"
        } catch (e: Exception) {
            Log.w(TAG, "Supabase auth unavailable, using anonymous", e)
            "anonymous"
        }

        scope.launch {
            try {
                val request = AnalyzeRequest(
                    userId = userId,
                    sessionId = sessionId,
                    sessionStart = sessionStart,
                    sessionEnd = sessionEnd,
                    circadianScore = circadianScore,
                    postCount = posts.size,
                    posts = posts
                )
                repository.analyzeAndSaveSession(request)
                Log.d(TAG, "Session $sessionId uploaded successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to upload session $sessionId", e)
            }
        }
    }
}
