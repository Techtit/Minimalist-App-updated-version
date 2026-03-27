package com.example.minimalistapp

import android.app.Application
import com.example.minimalistapp.data.local.AppDatabase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class MinimalistApp: Application() {

    override fun onCreate() {
        super.onCreate()

        com.example.minimalistapp.tracking.UploadManager.init(this)
        val db = AppDatabase.get(this)

        // Keep one permanent observer so DB never closes
        CoroutineScope(Dispatchers.IO).launch {
            db.configDao().observe().collect {
                // no-op — just keeps connection open
            }
        }
    }

}