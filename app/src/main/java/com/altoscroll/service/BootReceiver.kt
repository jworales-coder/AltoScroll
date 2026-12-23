package com.altoscroll.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.altoscroll.AltoScrollApp
import com.altoscroll.domain.BootRecoveryPolicy
import com.altoscroll.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as AltoScrollApp
                val settings = app.container.settingsRepository.getSettings()
                val shouldStart = BootRecoveryPolicy.shouldStartService(
                    monitoringEnabled = settings.monitoringEnabled,
                    hasUsagePermission = PermissionUtils.hasUsageStatsPermission(context),
                    hasAccessibility = PermissionUtils.isAccessibilityServiceEnabled(context),
                    bootCompleted = true
                )
                if (shouldStart) {
                    MonitoringService.start(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
