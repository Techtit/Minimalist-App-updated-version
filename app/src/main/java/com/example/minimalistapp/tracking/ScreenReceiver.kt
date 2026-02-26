package com.example.minimalistapp.tracking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.minimalistapp.data.local.ScreenEventEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ScreenReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val service = context as BehaviorTrackingService

        val type = when (intent.action) {
            Intent.ACTION_SCREEN_OFF -> "SCREEN_OFF"
            Intent.ACTION_USER_PRESENT -> "UNLOCK"
            else -> return
        }

        CoroutineScope(Dispatchers.IO).launch {
            service.screenDao.insert(
                ScreenEventEntity(
                    type = type,
                    timestamp = System.currentTimeMillis()
                )
            )
        }

    }
}