package com.altoscroll.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BootRecoveryPolicyTest {

    @Test
    fun startsWhenEnabledAndPermissionsGranted() {
        assertTrue(
            BootRecoveryPolicy.shouldStartService(
                monitoringEnabled = true,
                hasUsagePermission = true,
                hasAccessibility = true,
                bootCompleted = true
            )
        )
    }

    @Test
    fun doesNotStartWhenMonitoringDisabled() {
        assertFalse(
            BootRecoveryPolicy.shouldStartService(
                monitoringEnabled = false,
                hasUsagePermission = true,
                hasAccessibility = true,
                bootCompleted = true
            )
        )
    }

    @Test
    fun doesNotStartWithoutUsagePermission() {
        assertFalse(
            BootRecoveryPolicy.shouldStartService(
                monitoringEnabled = true,
                hasUsagePermission = false,
                hasAccessibility = true,
                bootCompleted = true
            )
        )
    }

    @Test
    fun doesNotStartWithoutAccessibility() {
        assertFalse(
            BootRecoveryPolicy.shouldStartService(
                monitoringEnabled = true,
                hasUsagePermission = true,
                hasAccessibility = false,
                bootCompleted = true
            )
        )
    }

    @Test
    fun doesNotStartWhenBootNotCompleted() {
        assertFalse(
            BootRecoveryPolicy.shouldStartService(
                monitoringEnabled = true,
                hasUsagePermission = true,
                hasAccessibility = true,
                bootCompleted = false
            )
        )
    }
}
