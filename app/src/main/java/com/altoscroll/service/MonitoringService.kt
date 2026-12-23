package com.altoscroll.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.altoscroll.AltoScrollApp
import com.altoscroll.R
import com.altoscroll.data.db.ErrorLogEntity
import com.altoscroll.data.db.LockEventEntity
import com.altoscroll.data.db.UsageLogEntity
import com.altoscroll.domain.LockState
import com.altoscroll.domain.ServiceRestartPolicy
import com.altoscroll.domain.SharedCounter
import com.altoscroll.ui.screens.LockScreenActivity
import com.altoscroll.util.TimeUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.ZoneId

class MonitoringService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pollingJob: Job? = null
    private var lastTickMillis = 0L
    private var currentSessionPackage: String? = null
    private var currentSessionStart = 0L
    private var consecutiveErrors = 0

    private val container by lazy { (application as AltoScrollApp).container }

    override fun onCreate() {
        super.onCreate()
        instance = this
        isRunning.value = true
        createChannel()
        startForegroundCompat()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (pollingJob == null || pollingJob?.isActive != true) {
            pollingJob = scope.launch { pollLoop() }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        ContextCompat.startForegroundService(this, Intent(this, MonitoringService::class.java))
    }

    override fun onDestroy() {
        isRunning.value = false
        pollingJob?.cancel()
        scope.cancel()
        instance = null
        super.onDestroy()
    }

    private suspend fun pollLoop() {
        lastTickMillis = container.timeProvider.now()
        while (scope.isActive) {
            val nextDelay = try {
                performTick()
                consecutiveErrors = 0
                1_000L
            } catch (throwable: Throwable) {
                consecutiveErrors++
                container.errorLogDao.insert(
                    ErrorLogEntity(
                        timestamp = container.timeProvider.now(),
                        message = throwable.message ?: "Error en MonitoringService",
                        stackTrace = throwable.stackTraceToString()
                    )
                )
                ServiceRestartPolicy.nextDelay(consecutiveErrors)
            }
            delay(nextDelay)
        }
    }

    private suspend fun performTick() {
        val now = container.timeProvider.now()
        val settings = container.settingsRepository.getSettings()
        var runtime = container.settingsRepository.getRuntime()
        val epochDay = TimeUtils.epochDay(now)
        val dailyLimitMillis = settings.dailyLimitMinutes * 60_000L

        if (epochDay != runtime.lastResetEpochDay) {
            runtime = runtime.copy(
                usedMillis = 0L,
                lastResetEpochDay = epochDay,
                activeLock = if (runtime.activeLock is LockState.TimeExhausted) {
                    null
                } else {
                    runtime.activeLock
                }
            )
            container.settingsRepository.updateRuntime { runtime }
        }

        val forced = forcedPackage
        forcedPackage = null
        val foreground = forced ?: container.foregroundDetector.currentForegroundPackage(now)
        val lockBefore = runtime.activeLock
        val monitored = settings.monitoredPackages

        var usedMillis = runtime.usedMillis
        if (settings.monitoringEnabled && lockBefore == null && foreground != null && foreground in monitored) {
            val delta = SharedCounter.computeDelta(
                foregroundPackage = foreground,
                monitoredPackages = monitored,
                lastTickMillis = lastTickMillis,
                nowMillis = now,
                lockActive = lockBefore != null
            )
            if (delta > 0L) {
                usedMillis += delta
                container.settingsRepository.updateRuntime { it.copy(usedMillis = usedMillis) }
            }
        }

        trackUsageSession(foreground, monitored, lockBefore, now, settings.monitoringEnabled)

        val evaluation = container.lockManager.evaluate(
            currentLock = lockBefore,
            usedMillis = usedMillis,
            dailyLimitMillis = dailyLimitMillis,
            schedules = settings.restSchedules,
            nowMillis = now,
            epochDay = epochDay,
            lastResetEpochDay = runtime.lastResetEpochDay,
            zone = ZoneId.systemDefault()
        )

        if (evaluation.newLock != lockBefore) {
            container.settingsRepository.updateRuntime { it.copy(activeLock = evaluation.newLock) }
            container.lockEventDao.closeOpenLocks(now)
            evaluation.newLock?.let { lock ->
                container.lockEventDao.insert(
                    LockEventEntity(
                        reason = when (lock) {
                            is LockState.TimeExhausted -> "TIME_EXHAUSTED"
                            is LockState.Rest -> "REST"
                        },
                        lockedAtMillis = now,
                        scheduleId = (lock as? LockState.Rest)?.scheduleId
                    )
                )
            }
        }

        val activeLock = evaluation.newLock
        if (activeLock != null && foreground in monitored) {
            showLockScreen(activeLock)
        } else if (activeLock == null) {
            sendDismissLock()
        }

        container.settingsRepository.updateRuntime { it.copy(lastHeartbeatMillis = now) }
        lastTickMillis = now
    }

    private suspend fun trackUsageSession(
        foreground: String?,
        monitored: Set<String>,
        lock: LockState?,
        now: Long,
        monitoringEnabled: Boolean
    ) {
        val shouldTrack = monitoringEnabled && lock == null && foreground != null && foreground in monitored
        if (currentSessionPackage == foreground && shouldTrack) return

        flushSession(now)
        if (shouldTrack) {
            currentSessionPackage = foreground
            currentSessionStart = now
        }
    }

    private suspend fun flushSession(now: Long) {
        val packageName = currentSessionPackage ?: return
        val start = currentSessionStart
        val duration = now - start
        if (duration > 0L) {
            container.usageLogDao.insert(
                UsageLogEntity(
                    packageName = packageName,
                    startMillis = start,
                    endMillis = now,
                    durationMillis = duration,
                    dateEpochDay = TimeUtils.epochDay(start)
                )
            )
        }
        currentSessionPackage = null
        currentSessionStart = 0L
    }

    private fun showLockScreen(lock: LockState) {
        val intent = LockScreenActivity.createIntent(this, lock).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        }
        Handler(Looper.getMainLooper()).post {
            try {
                startActivity(intent)
            } catch (throwable: Throwable) {
                scope.launch {
                    container.errorLogDao.insert(
                        ErrorLogEntity(
                            timestamp = container.timeProvider.now(),
                            message = "No se pudo mostrar la pantalla de bloqueo: ${throwable.message}",
                            stackTrace = throwable.stackTraceToString()
                        )
                    )
                }
            }
        }
    }

    private fun sendDismissLock() {
        sendBroadcast(Intent(ACTION_DISMISS_LOCK).setPackage(packageName))
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.monitor_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.monitor_channel_description)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun startForegroundCompat() {
        val notification = buildNotification()
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.monitor_notification_title))
            .setContentText(getString(R.string.monitor_notification_text))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun triggerImmediateCheck(packageName: String?) {
        forcedPackage = packageName
        scope.launch { performTick() }
    }

    companion object {
        const val ACTION_DISMISS_LOCK = "com.altoscroll.action.DISMISS_LOCK"
        const val CHANNEL_ID = "alto_scroll_monitor"
        const val NOTIFICATION_ID = 1001

        val isRunning = MutableStateFlow(false)

        @Volatile
        private var instance: MonitoringService? = null

        @Volatile
        private var forcedPackage: String? = null

        fun start(context: Context) {
            val intent = Intent(context, MonitoringService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun requestCheck(packageName: String?) {
            instance?.triggerImmediateCheck(packageName)
        }
    }
}
