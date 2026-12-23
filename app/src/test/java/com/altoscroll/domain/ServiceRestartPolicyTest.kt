package com.altoscroll.domain
import org.junit.Assert.assertEquals
import org.junit.Test
class ServiceRestartPolicyTest {
    @Test fun firstErrorBase() = assertEquals(1_000L, ServiceRestartPolicy.nextDelay(1))
    @Test fun secondErrorDouble() = assertEquals(2_000L, ServiceRestartPolicy.nextDelay(2))
    @Test fun cappedAtSixty() = assertEquals(60_000L, ServiceRestartPolicy.nextDelay(10))
}
