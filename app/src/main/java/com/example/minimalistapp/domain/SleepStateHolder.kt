package com.example.minimalistapp.domain

import com.example.minimalistapp.domain.model.SleepSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object SleepStateHolder {

    private val _latestSleep = MutableStateFlow<SleepSession?>(null)
    val latestSleep: StateFlow<SleepSession?> = _latestSleep

    fun update(session: SleepSession?) {
        _latestSleep.value = session
    }
}
