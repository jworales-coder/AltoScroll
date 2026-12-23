package com.altoscroll.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class LockManagerTest {

    private val manager = LockManager()
    private val utc = ZoneId.of("UTC")
    private val monday10 = Instant.parse("2024-01-01T10:00:00Z").toEpochMilli()
    private val mondayEpochDay = 19723L
    private val limit = 60 * 60_000L

    @Test
    fun timeExhaustedWhenUsedReachesLimit() {
        val evaluation = manager.evaluate(
            currentLock = null,
            usedMillis = limit,
            dailyLimitMillis = limit,
            schedules = emptyList(),
            nowMillis = monday10,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay,
            zone = utc
        )
        assertTrue(evaluation.newLock is LockState.TimeExhausted)
    }

    @Test
    fun noLockWhenUsedBelowLimitAndNoRest() {
        val evaluation = manager.evaluate(
            currentLock = null,
            usedMillis = limit - 1,
            dailyLimitMillis = limit,
            schedules = emptyList(),
            nowMillis = monday10,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay,
            zone = utc
        )
        assertNull(evaluation.newLock)
    }

    @Test
    fun restLockWhenScheduleIsActive() {
        val schedule = RestSchedule("rest", setOf(1), 9 * 60, 22 * 60, true)
        val evaluation = manager.evaluate(
            currentLock = null,
            usedMillis = 0,
            dailyLimitMillis = limit,
            schedules = listOf(schedule),
            nowMillis = monday10,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay,
            zone = utc
        )
        assertTrue(evaluation.newLock is LockState.Rest)
    }

    @Test
    fun existingRestLockPersistsBeforeEnd() {
        val rest = LockState.Rest("rest", monday10 + 60_000L, monday10)
        val evaluation = manager.evaluate(
            currentLock = rest,
            usedMillis = 0,
            dailyLimitMillis = limit,
            schedules = emptyList(),
            nowMillis = monday10 + 30_000L,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay,
            zone = utc
        )
        assertEquals(rest, evaluation.newLock)
    }

    @Test
    fun restLockClearsAtEnd() {
        val rest = LockState.Rest("rest", monday10 - 1_000L, monday10 - 60_000L)
        val evaluation = manager.evaluate(
            currentLock = rest,
            usedMillis = 0,
            dailyLimitMillis = limit,
            schedules = emptyList(),
            nowMillis = monday10,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay,
            zone = utc
        )
        assertNull(evaluation.newLock)
        assertTrue(evaluation.restEnded)
    }

    @Test
    fun timeLockPersistsWhenLimitIsIncreased() {
        val timeLock = LockState.TimeExhausted(monday10)
        val evaluation = manager.evaluate(
            currentLock = timeLock,
            usedMillis = limit,
            dailyLimitMillis = limit * 2,
            schedules = emptyList(),
            nowMillis = monday10,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay,
            zone = utc
        )
        assertEquals(timeLock, evaluation.newLock)
    }

    @Test
    fun restLockPersistsWhenScheduleIsRemoved() {
        val rest = LockState.Rest("rest", monday10 + 60_000L, monday10)
        val evaluation = manager.evaluate(
            currentLock = rest,
            usedMillis = 0,
            dailyLimitMillis = limit,
            schedules = emptyList(),
            nowMillis = monday10 + 30_000L,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay,
            zone = utc
        )
        assertEquals(rest, evaluation.newLock)
    }

    @Test
    fun dailyResetClearsTimeLock() {
        val timeLock = LockState.TimeExhausted(monday10 - 86_400_000L)
        val evaluation = manager.evaluate(
            currentLock = timeLock,
            usedMillis = limit,
            dailyLimitMillis = limit,
            schedules = emptyList(),
            nowMillis = monday10,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay - 1,
            zone = utc
        )
        assertNull(evaluation.newLock)
        assertTrue(evaluation.dailyReset)
    }

    @Test
    fun dailyResetDoesNotClearRestLock() {
        val rest = LockState.Rest("rest", monday10 + 60_000L, monday10 - 60_000L)
        val evaluation = manager.evaluate(
            currentLock = rest,
            usedMillis = 0,
            dailyLimitMillis = limit,
            schedules = emptyList(),
            nowMillis = monday10,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay - 1,
            zone = utc
        )
        assertEquals(rest, evaluation.newLock)
        assertTrue(evaluation.dailyReset)
    }

    @Test
    fun timeExhaustedAfterRestEndsIfUsedReachedLimit() {
        val rest = LockState.Rest("rest", monday10 - 1_000L, monday10 - 60_000L)
        val evaluation = manager.evaluate(
            currentLock = rest,
            usedMillis = limit,
            dailyLimitMillis = limit,
            schedules = emptyList(),
            nowMillis = monday10,
            epochDay = mondayEpochDay,
            lastResetEpochDay = mondayEpochDay,
            zone = utc
        )
        assertTrue(evaluation.newLock is LockState.TimeExhausted)
        assertTrue(evaluation.restEnded)
    }
}
