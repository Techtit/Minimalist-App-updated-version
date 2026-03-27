package com.example.minimalistapp.tracking

import android.content.Context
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
        sessionStart: Long,
        sessionEnd: Long,
        posts: List<PostData>
    ) {
        val context = appContext ?: return
        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            UploadManagerEntryPoint::class.java
        )
        val repository = entryPoint.wellnessRepository()
        val supabase = entryPoint.supabaseClient()

        // Get the real authenticated user ID, or fall back
        val userId = supabase.auth.currentUserOrNull()?.id ?: "anonymous"

        scope.launch {
            val request = AnalyzeRequest(
                userId = userId,
                sessionId = sessionId,
                sessionStart = sessionStart,
                sessionEnd = sessionEnd,
                postCount = posts.size,
                posts = posts
            )
            repository.analyzeAndSaveSession(request)
        }
    }
}
