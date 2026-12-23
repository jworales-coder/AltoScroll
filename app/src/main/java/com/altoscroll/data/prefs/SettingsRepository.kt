package com.altoscroll.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.altoscroll.domain.RuntimeState
import com.altoscroll.domain.Settings
import com.altoscroll.util.JsonCodec
import kotlinx.coroutines.flow.*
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
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.toSettings() }

    val runtimeFlow: Flow<RuntimeState> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.toRuntime() }

    suspend fun getSettings(): Settings = settingsFlow.first()
    suspend fun getRuntime(): RuntimeState = runtimeFlow.first()

    suspend fun updateSettings(transform: (Settings) -> Settings) {
        context.dataStore.edit { p ->
            val u = transform(p.toSettings())
            p[Keys.monitoredPackages] = u.monitoredPackages
            p[Keys.dailyLimitMinutes] = u.dailyLimitMinutes
            p[Keys.restSchedules] = JsonCodec.encodeSchedules(u.restSchedules)
            p[Keys.monitoringEnabled] = u.monitoringEnabled
            if (u.pinHash == null) p.remove(Keys.pinHash) else p[Keys.pinHash] = u.pinHash
        }
    }

    suspend fun updateRuntime(transform: (RuntimeState) -> RuntimeState) {
        context.dataStore.edit { p ->
            val u = transform(p.toRuntime())
            p[Keys.usedMillis] = u.usedMillis
            p[Keys.lastResetEpochDay] = u.lastResetEpochDay
            p[Keys.lastHeartbeatMillis] = u.lastHeartbeatMillis
            if (u.activeLock == null) p.remove(Keys.activeLock) else p[Keys.activeLock] = JsonCodec.encodeLock(u.activeLock)
        }
    }

    private fun Preferences.toSettings() = Settings(
        monitoredPackages = this[Keys.monitoredPackages] ?: emptySet(),
        dailyLimitMinutes = this[Keys.dailyLimitMinutes] ?: 60,
        restSchedules = JsonCodec.decodeSchedules(this[Keys.restSchedules]),
        monitoringEnabled = this[Keys.monitoringEnabled] ?: false,
        pinHash = this[Keys.pinHash]
    )

    private fun Preferences.toRuntime() = RuntimeState(
        usedMillis = this[Keys.usedMillis] ?: 0L,
        lastResetEpochDay = this[Keys.lastResetEpochDay] ?: 0L,
        activeLock = JsonCodec.decodeLock(this[Keys.activeLock]),
        lastHeartbeatMillis = this[Keys.lastHeartbeatMillis] ?: 0L
    )
}
