package com.altoscroll.domain
import org.junit.Assert.assertEquals
import org.junit.Test
class SharedCounterTest {
    private val monitored = setOf("com.instagram.android", "com.zhiliaoapp.musically")
    @Test fun countsWhenMonitoredAndUnlocked() = assertEquals(2_000L, SharedCounter.computeDelta("com.instagram.android", monitored, 1_000L, 3_000L, false))
    @Test fun returnsZeroWhenAppIsNotMonitored() = assertEquals(0L, SharedCounter.computeDelta("com.android.chrome", monitored, 1_000L, 3_000L, false))
    @Test fun returnsZeroWhenForegroundIsNull() = assertEquals(0L, SharedCounter.computeDelta(null, monitored, 1_000L, 3_000L, false))
    @Test fun returnsZeroWhenLockIsActive() = assertEquals(0L, SharedCounter.computeDelta("com.instagram.android", monitored, 1_000L, 3_000L, true))
    @Test fun capsHugeTickGap() = assertEquals(5_000L, SharedCounter.computeDelta("com.instagram.android", monitored, 1_000L, 100_000L, false))
    @Test fun returnsZeroForNegativeElapsed() = assertEquals(0L, SharedCounter.computeDelta("com.instagram.android", monitored, 5_000L, 3_000L, false))
}
