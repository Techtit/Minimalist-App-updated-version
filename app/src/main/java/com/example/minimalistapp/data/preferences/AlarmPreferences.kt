package com.example.minimalistapp.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.alarmDataStore by preferencesDataStore(name = "alarm_prefs")

@Singleton
class AlarmPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("alarm_enabled")
        private val KEY_HOUR = intPreferencesKey("alarm_hour")
        private val KEY_MINUTE = intPreferencesKey("alarm_minute")
        private val KEY_VOICE_ID = stringPreferencesKey("voice_id")
    }

    val enabled: Flow<Boolean> = context.alarmDataStore.data.map { it[KEY_ENABLED] ?: false }
    val hour: Flow<Int> = context.alarmDataStore.data.map { it[KEY_HOUR] ?: 7 }
    val minute: Flow<Int> = context.alarmDataStore.data.map { it[KEY_MINUTE] ?: 0 }
    val voiceId: Flow<String?> = context.alarmDataStore.data.map { it[KEY_VOICE_ID] }

    suspend fun setEnabled(enabled: Boolean) {
        context.alarmDataStore.edit { it[KEY_ENABLED] = enabled }
    }

    suspend fun setTime(hour: Int, minute: Int) {
        context.alarmDataStore.edit {
            it[KEY_HOUR] = hour
            it[KEY_MINUTE] = minute
        }
    }

    suspend fun setVoiceId(id: String) {
        context.alarmDataStore.edit { it[KEY_VOICE_ID] = id }
    }
}
