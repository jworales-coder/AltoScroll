package com.altoscroll.domain

object ConfigProtection {
    fun resolveActiveLockAfterConfigChange(
        currentLock: LockState?,
        @Suppress("UNUSED_PARAMETER") newSettings: Settings
    ): LockState? = currentLock
}
