package com.altoscroll.domain

object BootRecoveryPolicy {
    fun shouldStartService(
        monitoringEnabled: Boolean,
        hasUsagePermission: Boolean,
        hasAccessibility: Boolean,
        bootCompleted: Boolean
    ): Boolean {
        return monitoringEnabled && hasUsagePermission && hasAccessibility && bootCompleted
    }
}
