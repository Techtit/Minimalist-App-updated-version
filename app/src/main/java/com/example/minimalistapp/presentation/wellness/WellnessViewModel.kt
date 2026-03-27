package com.example.minimalistapp.presentation.wellness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minimalistapp.data.local.FeedInsightEntity
import com.example.minimalistapp.domain.SleepStateHolder
import com.example.minimalistapp.domain.model.SleepSession
import com.example.minimalistapp.domain.repository.WellnessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WellnessViewModel @Inject constructor(
    wellnessRepository: WellnessRepository
) : ViewModel() {

    // ── Digital Diet ────────────────────────────────────────────────
    val latestInsight: StateFlow<FeedInsightEntity?> = wellnessRepository
        .getLatestInsight()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ── Sleep ───────────────────────────────────────────────────────
    val sleepSession: StateFlow<SleepSession?> = SleepStateHolder.latestSleep

    // ── Breathing ───────────────────────────────────────────────────
    private val _breathingActive = MutableStateFlow(false)
    val breathingActive: StateFlow<Boolean> = _breathingActive.asStateFlow()

    private val _breathingPhase = MutableStateFlow("Inhale")
    val breathingPhase: StateFlow<String> = _breathingPhase.asStateFlow()

    private val _breathingProgress = MutableStateFlow(0f)
    val breathingProgress: StateFlow<Float> = _breathingProgress.asStateFlow()

    private var breathingJob: Job? = null

    fun toggleBreathing() {
        if (_breathingActive.value) {
            stopBreathing()
        } else {
            startBreathing()
        }
    }

    private fun startBreathing() {
        _breathingActive.value = true
        breathingJob = viewModelScope.launch {
            // 4-7-8 breathing cycle (simplified as 4-4-4-4)
            while (_breathingActive.value) {
                animatePhase("Inhale", 4000)
                animatePhase("Hold", 4000)
                animatePhase("Exhale", 4000)
                animatePhase("Rest", 2000)
            }
        }
    }

    private suspend fun animatePhase(label: String, durationMs: Long) {
        if (!_breathingActive.value) return
        _breathingPhase.value = label
        val steps = 50
        val stepDelay = durationMs / steps
        for (i in 1..steps) {
            if (!_breathingActive.value) return
            _breathingProgress.value = i / steps.toFloat()
            delay(stepDelay)
        }
    }

    private fun stopBreathing() {
        _breathingActive.value = false
        _breathingPhase.value = "Inhale"
        _breathingProgress.value = 0f
        breathingJob?.cancel()
    }

    // ── Focus Timer ─────────────────────────────────────────────────
    private val _focusMinutes = MutableStateFlow(25)
    val focusMinutes: StateFlow<Int> = _focusMinutes.asStateFlow()

    private val _focusSecondsRemaining = MutableStateFlow(25 * 60)
    val focusSecondsRemaining: StateFlow<Int> = _focusSecondsRemaining.asStateFlow()

    private val _focusRunning = MutableStateFlow(false)
    val focusRunning: StateFlow<Boolean> = _focusRunning.asStateFlow()

    private var focusJob: Job? = null

    fun toggleFocus() {
        if (_focusRunning.value) {
            stopFocus()
        } else {
            startFocus()
        }
    }

    fun resetFocus() {
        stopFocus()
        _focusSecondsRemaining.value = _focusMinutes.value * 60
    }

    private fun startFocus() {
        _focusRunning.value = true
        focusJob = viewModelScope.launch {
            while (_focusRunning.value && _focusSecondsRemaining.value > 0) {
                delay(1000)
                _focusSecondsRemaining.value = (_focusSecondsRemaining.value - 1).coerceAtLeast(0)
            }
            if (_focusSecondsRemaining.value == 0) {
                _focusRunning.value = false
            }
        }
    }

    private fun stopFocus() {
        _focusRunning.value = false
        focusJob?.cancel()
    }

    val focusProgress: Float
        get() {
            val total = _focusMinutes.value * 60
            return if (total > 0) 1f - (_focusSecondsRemaining.value / total.toFloat()) else 0f
        }

    // ── Water Tracker ───────────────────────────────────────────────
    private val _waterGlasses = MutableStateFlow(0)
    val waterGlasses: StateFlow<Int> = _waterGlasses.asStateFlow()

    val waterGoal = 8

    fun addWater() {
        if (_waterGlasses.value < waterGoal) {
            _waterGlasses.value++
        }
    }

    fun removeWater() {
        if (_waterGlasses.value > 0) {
            _waterGlasses.value--
        }
    }
}
