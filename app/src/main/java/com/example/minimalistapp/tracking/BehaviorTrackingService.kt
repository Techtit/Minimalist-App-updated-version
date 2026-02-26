package com.example.minimalistapp.tracking

import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.util.Log
import com.example.minimalistapp.data.local.ConfigDao
import com.example.minimalistapp.data.local.PowerEventDao
import com.example.minimalistapp.data.local.ScreenEventDao
import com.example.minimalistapp.domain.SleepAnalyzer
import com.example.minimalistapp.domain.SleepStateHolder
import com.example.minimalistapp.util.ConfigDefaults
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BehaviorTrackingService : Service() {

    @Inject lateinit var configDao: ConfigDao
    @Inject lateinit var screenDao: ScreenEventDao
    @Inject lateinit var powerDao: PowerEventDao
    @Inject lateinit var sleepAnalyzer: SleepAnalyzer

    private lateinit var screenReceiver: ScreenReceiver
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)



    override fun onCreate() {
        super.onCreate()
        Log.d("BehaviorService", "Service Created")

        val notification = NotificationHelper.createNotification(this)
        startForeground(1, notification)

        registerScreenTracking()
        startSleepAnalysisLoop()
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(screenReceiver)
        serviceScope.cancel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("BehaviorService", "Service Running")
        return START_STICKY
    }


    override fun onBind(intent: Intent?): IBinder? = null



    //------- PRIVATE ------//

    private fun registerScreenTracking() {
        screenReceiver = ScreenReceiver()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }

        registerReceiver(screenReceiver, filter)
        Log.d("BehaviorService", "Screen Receiver Registered")
    }


    private fun startSleepAnalysisLoop() {

        serviceScope.launch {

            while (true) {

                val config = configDao.get() ?: ConfigDefaults.DEFAULT
                val result = sleepAnalyzer.detectSleep()

                SleepStateHolder.update(result)


                result?.let {
                    Log.d(
                        "SleepResult",
                        "Sleep detected: ${(it.durationMillis / 60000)} min"
                    )
                } ?: Log.d("SleepResult", "No sleep detected yet")

                delay(config.analysisWindowMinutes * 60 * 1000L)
            }
        }
    }

}
