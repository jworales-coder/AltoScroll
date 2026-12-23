package com.altoscroll.domain
import org.junit.Assert.*
import org.junit.Test
class BootRecoveryPolicyTest {
    @Test fun startsWhenAllTrue() = assertTrue(BootRecoveryPolicy.shouldStartService(true, true, true, true))
    @Test fun noStartDisabled() = assertFalse(BootRecoveryPolicy.shouldStartService(false, true, true, true))
    @Test fun noStartNoUsage() = assertFalse(BootRecoveryPolicy.shouldStartService(true, false, true, true))
    @Test fun noStartNoAccessibility() = assertFalse(BootRecoveryPolicy.shouldStartService(true, true, false, true))
    @Test fun noStartNoBoot() = assertFalse(BootRecoveryPolicy.shouldStartService(true, true, true, false))
}
