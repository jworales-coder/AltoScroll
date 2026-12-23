package com.altoscroll.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SharedCounterTest {

    private val monitored = setOf("com.instagram.android", "com.zhiliaoapp.musically")

    @Test
    fun countsWhenMonitoredAndUnlocked() {
        val delta = SharedCounter.computeDelta(
            foregroundPackage = "com.instagram.android",
            monitoredPackages = monitored,
            lastTickMillis = 1_000L,
            nowMillis = 3_000L,
            lockActive = false
        )
        assertEquals(2_000L, delta)
    }

    @Test
    fun returnsZeroWhenAppIsNotMonitored() {
        val delta = SharedCounter.computeDelta(
            foregroundPackage = "com.android.chrome",
            monitoredPackages = monitored,
            lastTickMillis = 1_000L,
            nowMillis = 3_000L,
            lockActive = false
        )
        assertEquals(0L, delta)
    }

    @Test
    fun returnsZeroWhenForegroundIsNull() {
        val delta = SharedCounter.computeDelta(
            foregroundPackage = null,
            monitoredPackages = monitored,
            lastTickMillis = 1_000L,
            nowMillis = 3_000L,
            lockActive = false
        )
        assertEquals(0L, delta)
    }

    @Test
    fun returnsZeroWhenLockIsActive() {
        val delta = SharedCounter.computeDelta(
            foregroundPackage = "com.instagram.android",
            monitoredPackages = monitored,
            lastTickMillis = 1_000L,
            nowMillis = 3_000L,
            lockActive = true
        )
        assertEquals(0L, delta)
    }

    @Test
    fun capsHugeTickGapToAvoidOvercounting() {
        val delta = SharedCounter.computeDelta(
            foregroundPackage = "com.instagram.android",
            monitoredPackages = monitored,
            lastTickMillis = 1_000L,
            nowMillis = 100_000L,
            lockActive = false
        )
        assertEquals(5_000L, delta)
    }

    @Test
    fun returnsZeroForNegativeElapsedTime() {
        val delta = SharedCounter.computeDelta(
            foregroundPackage = "com.instagram.android",
            monitoredPackages = monitored,
            lastTickMillis = 5_000L,
            nowMillis = 3_000L,
            lockActive = false
        )
        assertEquals(0L, delta)
    }
}
