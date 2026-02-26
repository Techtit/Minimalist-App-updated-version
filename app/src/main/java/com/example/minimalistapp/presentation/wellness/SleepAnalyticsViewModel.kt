package com.example.minimalistapp.presentation.wellness

import com.example.minimalistapp.data.local.ScreenEventDao
import com.example.minimalistapp.data.local.ConfigDao
import com.example.minimalistapp.domain.SleepStateHolder
import com.example.minimalistapp.domain.model.SleepSession
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * Holds one day's sleep summary for the 7-day trend chart.
 */
data class DaySleep(
    val dayLabel: String,     // "Mon", "Tue", …
    val hoursSlept: Float     // 0.0 … 12+
)

/**
 * Aggregated weekly averages.
 */
data class WeeklyAverage(
    val efficiencyPct: Int,
    val deepSleepPct: Int,
    val remSleepPct: Int,
    val qualityLabel: String
)

@HiltViewModel
class SleepAnalyticsViewModel @Inject constructor(
    private val screenDao: ScreenEventDao,
    private val configDao: ConfigDao
) : ViewModel() {

    // ── Last night ──────────────────────────────────────────────────
    val lastNight: StateFlow<SleepSession?> = SleepStateHolder.latestSleep

    val lastNightEfficiency: Int get() = lastNight.value?.let { effPct(it.durationMillis) } ?: 0
    val lastNightDeep: Int get() = lastNight.value?.let { deepPct(it.durationMillis) } ?: 0
    val lastNightRem: Int get() = lastNight.value?.let { remPct(it.durationMillis) } ?: 0
    val lastNightQuality: String get() = qualityLabel(lastNightEfficiency)

    // ── 7-day trend ─────────────────────────────────────────────────
    private val _weekTrend = MutableStateFlow<List<DaySleep>>(emptyList())
    val weekTrend: StateFlow<List<DaySleep>> = _weekTrend.asStateFlow()

    // ── Weekly averages ─────────────────────────────────────────────
    private val _weeklyAverage = MutableStateFlow(WeeklyAverage(0, 0, 0, "N/A"))
    val weeklyAverage: StateFlow<WeeklyAverage> = _weeklyAverage.asStateFlow()

    init {
        loadWeekData()
    }

    private fun loadWeekData() {
        viewModelScope.launch {
            val config = configDao.get()
            val minGapMs = (config?.minSleepGapMinutes ?: 60) * 60_000L

            val allEvents = screenDao.getAll().sortedBy { it.timestamp }

            // Build sleep sessions per day for the last 7 days
            val cal = Calendar.getInstance()
            val today = dayIndex(cal)

            val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val dayHours = mutableMapOf<Int, Float>()  // dayOfWeek (1=Mon..7=Sun) → hours

            // Go back 7 days
            for (offset in 6 downTo 0) {
                val c = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -offset)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val dayStart = c.timeInMillis
                c.add(Calendar.DAY_OF_YEAR, 1)
                val dayEnd = c.timeInMillis

                val dayDow = dayOfWeekMondayBased(c.apply { add(Calendar.DAY_OF_YEAR, -1) })

                // Find longest screen-off gap in this day
                val dayEvents = allEvents.filter { it.timestamp in dayStart until dayEnd }
                val longestGap = findLongestSleepGap(dayEvents, minGapMs)

                dayHours[dayDow] = longestGap / 3_600_000f
            }

            // Build the trend list (Mon..Sun)
            val trend = (1..7).map { dow ->
                DaySleep(
                    dayLabel = dayLabels[dow - 1],
                    hoursSlept = dayHours[dow] ?: 0f
                )
            }
            _weekTrend.value = trend

            // Averages
            val nonZero = trend.filter { it.hoursSlept > 0f }
            if (nonZero.isNotEmpty()) {
                val avgMs = (nonZero.map { it.hoursSlept }.average() * 3_600_000).toLong()
                _weeklyAverage.value = WeeklyAverage(
                    efficiencyPct = effPct(avgMs),
                    deepSleepPct = deepPct(avgMs),
                    remSleepPct = remPct(avgMs),
                    qualityLabel = qualityLabel(effPct(avgMs))
                )
            }
        }
    }

    // ── helpers ──────────────────────────────────────────────────────

    private fun findLongestSleepGap(
        events: List<com.example.minimalistapp.data.local.ScreenEventEntity>,
        minGapMs: Long
    ): Long {
        var lastOff: Long? = null
        var best = 0L
        for (e in events.sortedBy { it.timestamp }) {
            when (e.type) {
                "SCREEN_OFF" -> lastOff = e.timestamp
                "UNLOCK" -> {
                    if (lastOff != null) {
                        val gap = e.timestamp - lastOff
                        if (gap >= minGapMs && gap > best) best = gap
                        lastOff = null
                    }
                }
            }
        }
        return best
    }

    private fun dayIndex(c: Calendar): Int = c.get(Calendar.DAY_OF_YEAR)

    private fun dayOfWeekMondayBased(c: Calendar): Int {
        val dow = c.get(Calendar.DAY_OF_WEEK) // Sun=1 … Sat=7
        return if (dow == Calendar.SUNDAY) 7 else dow - 1
    }

    private fun effPct(ms: Long): Int = ((ms / 3_600_000.0) / 8.0 * 100).toInt().coerceIn(0, 100)
    private fun deepPct(ms: Long): Int = ((ms / 3_600_000.0) * 2.8).toInt().coerceIn(0, 100)
    private fun remPct(ms: Long): Int = ((ms / 3_600_000.0) * 3.1).toInt().coerceIn(0, 100)

    private fun qualityLabel(eff: Int): String = when {
        eff >= 80 -> "Great"
        eff >= 60 -> "Good"
        eff >= 40 -> "Fair"
        eff > 0   -> "Poor"
        else      -> "N/A"
    }
}
