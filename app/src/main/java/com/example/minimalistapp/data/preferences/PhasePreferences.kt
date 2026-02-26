package com.example.minimalistapp.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "phase_prefs")

@Singleton
class PhasePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private val KEY_AUTO_MODE = booleanPreferencesKey("auto_mode")
        private val KEY_MANUAL_PHASE = stringPreferencesKey("manual_phase")
    }

    val autoMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_MODE] ?: true
    }

    val manualPhase: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_MANUAL_PHASE]
    }

    suspend fun setAutoMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTO_MODE] = enabled
        }
    }

    suspend fun setManualPhase(phase: String?) {
        context.dataStore.edit { prefs ->
            if (phase != null) {
                prefs[KEY_MANUAL_PHASE] = phase
            } else {
                prefs.remove(KEY_MANUAL_PHASE)
            }
        }
    }
}
