package com.altoscroll.domain
import org.junit.Assert.assertSame
import org.junit.Test
class ConfigProtectionTest {
    private val t = LockState.TimeExhausted(1_000L)
    private val r = LockState.Rest("s1", 5_000L, 1_000L)
    @Test fun keepsTimeLock() = assertSame(t, ConfigProtection.resolveActiveLockAfterConfigChange(t, Settings(dailyLimitMinutes = 999)))
    @Test fun keepsLockWhenDisabling() = assertSame(r, ConfigProtection.resolveActiveLockAfterConfigChange(r, Settings(monitoringEnabled = false)))
    @Test fun keepsLockWhenIncreasingLimit() = assertSame(t, ConfigProtection.resolveActiveLockAfterConfigChange(t, Settings(dailyLimitMinutes = 480)))
    @Test fun keepsLockWhenDeletingSchedule() = assertSame(r, ConfigProtection.resolveActiveLockAfterConfigChange(r, Settings(restSchedules = emptyList())))
}
