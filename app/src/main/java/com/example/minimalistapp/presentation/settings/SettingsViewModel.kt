package com.example.minimalistapp.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minimalistapp.data.preferences.PhasePreferences
import com.example.minimalistapp.presentation.theme.TimePhase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: PhasePreferences
) : ViewModel() {

    val autoMode: StateFlow<Boolean> = preferences.autoMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), true
    )

    val manualPhase: StateFlow<String?> = preferences.manualPhase.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), null
    )

    fun setAutoMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoMode(enabled) }
    }

    fun setManualPhase(phase: TimePhase) {
        viewModelScope.launch { preferences.setManualPhase(phase.key) }
    }
}
