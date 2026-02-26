package com.example.minimalistapp.domain

import android.util.Log
import com.example.minimalistapp.data.local.ConfigDao
import com.example.minimalistapp.data.local.ScreenEventDao
import com.example.minimalistapp.domain.model.SleepSession
import javax.inject.Inject

class SleepAnalyzer @Inject constructor(
    private val screenDao: ScreenEventDao,
    private val configDao: ConfigDao
) {

    suspend fun detectSleep(): SleepSession? {

        val config = configDao.get() ?: return null

        val windowStart =
            System.currentTimeMillis() - (config.analysisWindowMinutes * 60 * 1000)

        // only recent event
        val events = screenDao.getAll()
            .filter { it.timestamp >= windowStart }
            .sortedBy { it.timestamp }

        var lastScreenOff: Long? = null
        var bestGap = 0L
        var bestPair: Pair<Long, Long>? = null

        for (event in events) {

            when (event.type) {

                "SCREEN_OFF" -> lastScreenOff = event.timestamp

                "UNLOCK" -> {
                    if (lastScreenOff != null) {

                        val gap = event.timestamp - lastScreenOff
                        val minutes = gap / 60000

                        // qualify as possible sleep
                        if (minutes >= config.minSleepGapMinutes) {

                            // choose longest gap INSIDE this window
                            if (gap > bestGap) {
                                bestGap = gap
                                bestPair = lastScreenOff to event.timestamp
                            }
                        }

                        lastScreenOff = null
                    } else {
                        Log.d("SleepAnalyzer", "No screen off event found")
                    }
                }
            }
        }

        return bestPair?.let {
            SleepSession(
                start = it.first,
                end = it.second,
                durationMillis = bestGap
            )
        }
    }
}
