package com.altoscroll.domain
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
class LockManagerTest {
    private val m = LockManager()
    private val utc = ZoneId.of("UTC")
    private val mon10 = Instant.parse("2024-01-01T10:00:00Z").toEpochMilli()
    private val day = 19723L
    private val limit = 60 * 60_000L
    @Test fun timeExhaustedAtLimit() = assertTrue(m.evaluate(null, limit, limit, emptyList(), mon10, day, day, utc).newLock is LockState.TimeExhausted)
    @Test fun noLockBelowLimit() = assertNull(m.evaluate(null, limit - 1, limit, emptyList(), mon10, day, day, utc).newLock)
    @Test fun restLockActive() = assertTrue(m.evaluate(null, 0, limit, listOf(RestSchedule("rest", setOf(1), 9*60, 22*60, true)), mon10, day, day, utc).newLock is LockState.Rest)
    @Test fun restPersistsBeforeEnd() { val r = LockState.Rest("rest", mon10 + 60_000L, mon10); assertEquals(r, m.evaluate(r, 0, limit, emptyList(), mon10 + 30_000L, day, day, utc).newLock) }
    @Test fun restClearsAtEnd() { val r = LockState.Rest("rest", mon10 - 1_000L, mon10 - 60_000L); val ev = m.evaluate(r, 0, limit, emptyList(), mon10, day, day, utc); assertNull(ev.newLock); assertTrue(ev.restEnded) }
    @Test fun timeLockPersistsWhenLimitIncreased() { val t = LockState.TimeExhausted(mon10); assertEquals(t, m.evaluate(t, limit, limit * 2, emptyList(), mon10, day, day, utc).newLock) }
    @Test fun restPersistsWhenScheduleRemoved() { val r = LockState.Rest("rest", mon10 + 60_000L, mon10); assertEquals(r, m.evaluate(r, 0, limit, emptyList(), mon10 + 30_000L, day, day, utc).newLock) }
    @Test fun dailyResetClearsTimeLock() { val ev = m.evaluate(LockState.TimeExhausted(mon10 - 86_400_000L), limit, limit, emptyList(), mon10, day, day - 1, utc); assertNull(ev.newLock); assertTrue(ev.dailyReset) }
    @Test fun dailyResetKeepsRestLock() { val r = LockState.Rest("rest", mon10 + 60_000L, mon10 - 60_000L); val ev = m.evaluate(r, 0, limit, emptyList(), mon10, day, day - 1, utc); assertEquals(r, ev.newLock); assertTrue(ev.dailyReset) }
    @Test fun timeExhaustedAfterRestEnds() { val ev = m.evaluate(LockState.Rest("rest", mon10 - 1_000L, mon10 - 60_000L), limit, limit, emptyList(), mon10, day, day, utc); assertTrue(ev.newLock is LockState.TimeExhausted); assertTrue(ev.restEnded) }
}
