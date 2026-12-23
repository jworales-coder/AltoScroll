package com.altoscroll.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.altoscroll.domain.RuntimeState
import com.altoscroll.domain.Settings
import com.altoscroll.util.JsonCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "alto_scroll_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val monitoredPackages = stringSetPreferencesKey("monitored_packages")
        val dailyLimitMinutes = intPreferencesKey("daily_limit_minutes")
        val restSchedules = stringPreferencesKey("rest_schedules")
        val monitoringEnabled = booleanPreferencesKey("monitoring_enabled")
        val pinHash = stringPreferencesKey("pin_hash")

        val usedMillis = longPreferencesKey("used_millis")
        val lastResetEpochDay = longPreferencesKey("last_reset_epoch_day")
        val activeLock = stringPreferencesKey("active_lock")
        val lastHeartbeatMillis = longPreferencesKey("last_heartbeat_millis")
    }

    val settingsFlow: Flow<Settings> = context.dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs -> prefs.toSettings() }

    val runtimeFlow: Flow<RuntimeState> = context.dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs -> prefs.toRuntime() }

    suspend fun getSettings(): Settings = settingsFlow.first()

    suspend fun getRuntime(): RuntimeState = runtimeFlow.first()

    suspend fun updateSettings(transform: (Settings) -> Settings) {
        context.dataStore.edit { prefs ->
            val current = prefs.toSettings()
            val updated = transform(current)

            prefs[Keys.monitoredPackages] = updated.monitoredPackages
            prefs[Keys.dailyLimitMinutes] = updated.dailyLimitMinutes
            prefs[Keys.restSchedules] = JsonCodec.encodeSchedules(updated.restSchedules)
            prefs[Keys.monitoringEnabled] = updated.monitoringEnabled
            if (updated.pinHash == null) {
                prefs.remove(Keys.pinHash)
            } else {
                prefs[Keys.pinHash] = updated.pinHash
            }
        }
    }

    suspend fun updateRuntime(transform: (RuntimeState) -> RuntimeState) {
        context.dataStore.edit { prefs ->
            val current = prefs.toRuntime()
            val updated = transform(current)

            prefs[Keys.usedMillis] = updated.usedMillis
            prefs[Keys.lastResetEpochDay] = updated.lastResetEpochDay
            prefs[Keys.lastHeartbeatMillis] = updated.lastHeartbeatMillis
            if (updated.activeLock == null) {
                prefs.remove(Keys.activeLock)
            } else {
                prefs[Keys.activeLock] = JsonCodec.encodeLock(updated.activeLock)
            }
        }
    }

    private fun Preferences.toSettings(): Settings {
        return Settings(
            monitoredPackages = this[Keys.monitoredPackages] ?: emptySet(),
            dailyLimitMinutes = this[Keys.dailyLimitMinutes] ?: 60,
            restSchedules = JsonCodec.decodeSchedules(this[Keys.restSchedules]),
            monitoringEnabled = this[Keys.monitoringEnabled] ?: false,
            pinHash = this[Keys.pinHash]
        )
    }

    private fun Preferences.toRuntime(): RuntimeState {
        return RuntimeState(
            usedMillis = this[Keys.usedMillis] ?: 0L,
            lastResetEpochDay = this[Keys.lastResetEpochDay] ?: 0L,
            activeLock = JsonCodec.decodeLock(this[Keys.activeLock]),
            lastHeartbeatMillis = this[Keys.lastHeartbeatMillis] ?: 0L
        )
    }
}
