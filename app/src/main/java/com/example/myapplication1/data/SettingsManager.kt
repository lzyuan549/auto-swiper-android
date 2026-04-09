package com.example.myapplication1.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication1.utils.TimerUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auto_swipe_settings")

class SettingsManager(private val context: Context) {

    companion object {
        private val IS_SERVICE_RUNNING = booleanPreferencesKey("is_service_running")
        private val MIN_INTERVAL_SECONDS = intPreferencesKey("min_interval_seconds")
        private val MAX_INTERVAL_SECONDS = intPreferencesKey("max_interval_seconds")
        private val SWIPE_COUNT = longPreferencesKey("swipe_count")
        private val TIMER_ENABLED = booleanPreferencesKey("timer_enabled")
        private val TIMER_DURATION_MINUTES = intPreferencesKey("timer_duration_minutes")
        private val TIMER_END_TIMESTAMP = longPreferencesKey("timer_end_timestamp")
        private val TIMER_ACTIVE = booleanPreferencesKey("timer_active")

        // Default values
        const val DEFAULT_MIN_INTERVAL = 5
        const val DEFAULT_MAX_INTERVAL = 10
    }

    // Flow to observe service running state
    val isServiceRunning: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_SERVICE_RUNNING] ?: false
    }

    // Flow to observe min interval
    val minInterval: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[MIN_INTERVAL_SECONDS] ?: DEFAULT_MIN_INTERVAL
    }

    // Flow to observe max interval
    val maxInterval: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[MAX_INTERVAL_SECONDS] ?: DEFAULT_MAX_INTERVAL
    }

    // Flow to observe swipe count
    val swipeCount: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[SWIPE_COUNT] ?: 0L
    }

    val timerEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[TIMER_ENABLED] ?: false
    }

    val timerDurationMinutes: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[TIMER_DURATION_MINUTES] ?: TimerUtils.DEFAULT_TIMER_DURATION_MINUTES
    }

    val timerEndTimestamp: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[TIMER_END_TIMESTAMP] ?: 0L
    }

    val timerActive: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[TIMER_ACTIVE] ?: false
    }

    // Set service running state
    suspend fun setServiceRunning(isRunning: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_SERVICE_RUNNING] = isRunning
        }
    }

    // Set time interval range
    suspend fun setIntervalRange(minSeconds: Int, maxSeconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[MIN_INTERVAL_SECONDS] = minSeconds
            preferences[MAX_INTERVAL_SECONDS] = maxSeconds
        }
    }

    suspend fun setTimerConfig(enabled: Boolean, durationMinutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[TIMER_ENABLED] = enabled
            preferences[TIMER_DURATION_MINUTES] = durationMinutes
        }
    }

    suspend fun startTimer(endTimestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[TIMER_END_TIMESTAMP] = endTimestamp
            preferences[TIMER_ACTIVE] = true
        }
    }

    suspend fun clearTimerState() {
        context.dataStore.edit { preferences ->
            preferences[TIMER_END_TIMESTAMP] = 0L
            preferences[TIMER_ACTIVE] = false
        }
    }

    suspend fun isTimerEnabled(): Boolean {
        return timerEnabled.first()
    }

    suspend fun getTimerDurationMinutes(): Int {
        return timerDurationMinutes.first()
    }

    // Increment swipe count
    suspend fun incrementSwipeCount() {
        context.dataStore.edit { preferences ->
            val currentCount = preferences[SWIPE_COUNT] ?: 0L
            preferences[SWIPE_COUNT] = currentCount + 1
        }
    }

    // Reset swipe count
    suspend fun resetSwipeCount() {
        context.dataStore.edit { preferences ->
            preferences[SWIPE_COUNT] = 0L
        }
    }

    // Get current settings as a snapshot
    suspend fun getCurrentSettings(): SwipeSettings {
        val preferences = context.dataStore.data.first()
        return SwipeSettings(
            minInterval = preferences[MIN_INTERVAL_SECONDS] ?: DEFAULT_MIN_INTERVAL,
            maxInterval = preferences[MAX_INTERVAL_SECONDS] ?: DEFAULT_MAX_INTERVAL,
            isRunning = preferences[IS_SERVICE_RUNNING] ?: false,
            timerEnabled = preferences[TIMER_ENABLED] ?: false,
            timerDurationMinutes = preferences[TIMER_DURATION_MINUTES] ?: TimerUtils.DEFAULT_TIMER_DURATION_MINUTES,
            timerEndTimestamp = preferences[TIMER_END_TIMESTAMP] ?: 0L,
            timerActive = preferences[TIMER_ACTIVE] ?: false,
        )
    }
}

data class SwipeSettings(
    val minInterval: Int = SettingsManager.DEFAULT_MIN_INTERVAL,
    val maxInterval: Int = SettingsManager.DEFAULT_MAX_INTERVAL,
    val isRunning: Boolean = false,
    val timerEnabled: Boolean = false,
    val timerDurationMinutes: Int = TimerUtils.DEFAULT_TIMER_DURATION_MINUTES,
    val timerEndTimestamp: Long = 0L,
    val timerActive: Boolean = false,
)
