package com.altoscroll.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ServiceRestartPolicyTest {

    @Test
    fun firstErrorUsesBaseDelay() {
        assertEquals(1_000L, ServiceRestartPolicy.nextDelay(1))
    }

    @Test
    fun secondErrorDoublesDelay() {
        assertEquals(2_000L, ServiceRestartPolicy.nextDelay(2))
    }

    @Test
    fun delayIsCappedAtSixtySeconds() {
        assertEquals(60_000L, ServiceRestartPolicy.nextDelay(10))
    }
}
