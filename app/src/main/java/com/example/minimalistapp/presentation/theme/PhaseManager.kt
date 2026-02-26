package com.example.minimalistapp.presentation.theme

import com.example.minimalistapp.data.preferences.PhasePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhaseManager @Inject constructor(
    private val preferences: PhasePreferences
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _currentPhase = MutableStateFlow(TimePhase.fromHour(LocalTime.now().hour))
    val currentPhase: StateFlow<TimePhase> = _currentPhase.asStateFlow()

    /** Emits the current hour every 30 seconds so phase transitions are smooth */
    private val hourTicker = flow {
        while (true) {
            emit(LocalTime.now().hour)
            delay(30_000)
        }
    }

    init {
        scope.launch {
            combine(
                hourTicker,
                preferences.autoMode,
                preferences.manualPhase
            ) { hour, autoMode, manualPhaseKey ->
                if (autoMode) {
                    TimePhase.fromHour(hour)
                } else {
                    manualPhaseKey?.let { TimePhase.fromKey(it) }
                        ?: TimePhase.fromHour(hour)
                }
            }.collectLatest { phase ->
                _currentPhase.value = phase
            }
        }
    }
}
