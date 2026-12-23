package com.altoscroll.ui.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.altoscroll.AltoScrollApp
import com.altoscroll.domain.*
import com.altoscroll.service.MonitoringService
import com.altoscroll.util.PasswordUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class AltoScrollViewModel(application: Application) : AndroidViewModel(application) {
    private val app: AltoScrollApp = getApplication()
    private val container = app.container
    val settings: StateFlow<Settings> = container.settingsRepository.settingsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())
    val runtime: StateFlow<RuntimeState> = container.settingsRepository.runtimeFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RuntimeState())
    val usageLogs = container.usageLogDao.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val lockEvents = container.lockEventDao.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val errors = container.errorLogDao.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val serviceRunning: StateFlow<Boolean> = MonitoringService.isRunning

    init { loadInstalledApps() }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                val pm = app.packageManager
                val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                pm.queryIntentActivities(intent, 0).mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == app.packageName) return@mapNotNull null
                    AppInfo(pkg, info.loadLabel(pm).toString(), info.loadIcon(pm))
                }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
            }
            installedApps.value = apps
        }
    }

    fun toggleApp(packageName: String) {
        viewModelScope.launch {
            container.settingsRepository.updateSettings { current ->
                current.copy(monitoredPackages = if (packageName in current.monitoredPackages) current.monitoredPackages - packageName else current.monitoredPackages + packageName)
            }
        }
    }

    fun setMonitoringEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val runtimeState = container.settingsRepository.getRuntime()
            if (!enabled && runtimeState.activeLock != null) return@launch
            container.settingsRepository.updateSettings { it.copy(monitoringEnabled = enabled) }
            if (enabled) MonitoringService.start(app) else app.stopService(Intent(app, MonitoringService::class.java))
        }
    }

    fun setDailyLimit(minutes: Int) {
        viewModelScope.launch { container.settingsRepository.updateSettings { it.copy(dailyLimitMinutes = minutes.coerceIn(15, 480)) } }
    }

    fun addRestSchedule(days: Set<Int>, startMinute: Int, endMinute: Int) {
        if (days.isEmpty()) return
        viewModelScope.launch {
            val schedule = RestSchedule(UUID.randomUUID().toString(), days, startMinute.coerceIn(0, 1439), endMinute.coerceIn(0, 1439), true)
            container.settingsRepository.updateSettings { it.copy(restSchedules = it.restSchedules + schedule) }
        }
    }

    fun toggleRestSchedule(id: String) {
        viewModelScope.launch {
            container.settingsRepository.updateSettings { current ->
                current.copy(restSchedules = current.restSchedules.map { if (it.id == id) it.copy(enabled = !it.enabled) else it })
            }
        }
    }

    fun removeRestSchedule(id: String) {
        viewModelScope.launch { container.settingsRepository.updateSettings { it.copy(restSchedules = it.restSchedules.filterNot { s -> s.id == id }) } }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val current = container.settingsRepository.getSettings()
        val expected = current.pinHash ?: PasswordUtils.sha256("1234")
        return expected == PasswordUtils.sha256(pin)
    }

    suspend fun changePin(newPin: String): Boolean {
        if (newPin.length < 4) return false
        container.settingsRepository.updateSettings { it.copy(pinHash = PasswordUtils.sha256(newPin)) }
        return true
    }

    fun restartMonitoring() { MonitoringService.start(app) }
    fun refreshInstalledApps() { loadInstalledApps() }
}
