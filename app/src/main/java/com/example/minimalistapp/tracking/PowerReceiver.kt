package com.example.minimalistapp.tracking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.minimalistapp.data.local.PowerEventDao
import com.example.minimalistapp.data.local.PowerEventEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PowerReceiver : BroadcastReceiver() {

    @Inject
    lateinit var powerDao: PowerEventDao

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onReceive(context: Context, intent: Intent) {

        val type = when (intent.action) {
            Intent.ACTION_SHUTDOWN -> "SHUTDOWN"
            Intent.ACTION_BOOT_COMPLETED -> "BOOT"
            else -> return
        }

        CoroutineScope(Dispatchers.IO).launch {
            powerDao.insert(
                PowerEventEntity(
                    type = type,
                    timestamp = System.currentTimeMillis()
                )
            )
        }

        if (type == "BOOT") {
            context.startForegroundService(
                Intent(context, BehaviorTrackingService::class.java)
            )
        }

    }
}
