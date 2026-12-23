package com.altoscroll.domain

import org.junit.Assert.assertSame
import org.junit.Test

class ConfigProtectionTest {

    private val timeLock = LockState.TimeExhausted(1_000L)
    private val restLock = LockState.Rest("s1", 5_000L, 1_000L)

    @Test
    fun configChangeKeepsTimeLock() {
        val settings = Settings(dailyLimitMinutes = 999)
        val result = ConfigProtection.resolveActiveLockAfterConfigChange(timeLock, settings)
        assertSame(timeLock, result)
    }

    @Test
    fun disablingMonitoringKeepsActiveLock() {
        val settings = Settings(monitoringEnabled = false)
        val result = ConfigProtection.resolveActiveLockAfterConfigChange(restLock, settings)
        assertSame(restLock, result)
    }

    @Test
    fun increasingLimitKeepsActiveLock() {
        val settings = Settings(dailyLimitMinutes = 480)
        val result = ConfigProtection.resolveActiveLockAfterConfigChange(timeLock, settings)
        assertSame(timeLock, result)
    }

    @Test
    fun deletingScheduleKeepsActiveLock() {
        val settings = Settings(restSchedules = emptyList())
        val result = ConfigProtection.resolveActiveLockAfterConfigChange(restLock, settings)
        assertSame(restLock, result)
    }
}
