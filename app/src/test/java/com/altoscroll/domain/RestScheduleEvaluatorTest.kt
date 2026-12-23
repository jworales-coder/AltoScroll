package com.altoscroll.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class RestScheduleEvaluatorTest {

    private val utc = ZoneId.of("UTC")

    private fun schedule(
        id: String = "s1",
        days: Set<Int> = setOf(1, 2, 3, 4, 5),
        start: Int = 9 * 60,
        end: Int = 22 * 60,
        enabled: Boolean = true
    ) = RestSchedule(id, days, start, end, enabled)

    private fun epoch(text: String): Long = Instant.parse(text).toEpochMilli()

    @Test
    fun activeWithinSameDaySchedule() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule()),
            epoch("2024-01-01T10:00:00Z"),
            utc
        )
        assertNotNull(active)
        assertEquals("s1", active?.scheduleId)
    }

    @Test
    fun inactiveBeforeStart() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule()),
            epoch("2024-01-01T08:59:00Z"),
            utc
        )
        assertNull(active)
    }

    @Test
    fun inactiveAfterEnd() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule()),
            epoch("2024-01-01T22:01:00Z"),
            utc
        )
        assertNull(active)
    }

    @Test
    fun activeAtStartBoundaryInclusive() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule(start = 9 * 60, end = 22 * 60)),
            epoch("2024-01-01T09:00:00Z"),
            utc
        )
        assertNotNull(active)
    }

    @Test
    fun inactiveAtEndBoundaryExclusive() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule(start = 9 * 60, end = 22 * 60)),
            epoch("2024-01-01T22:00:00Z"),
            utc
        )
        assertNull(active)
    }

    @Test
    fun overnightActiveBeforeMidnight() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule(days = setOf(1), start = 22 * 60, end = 6 * 60)),
            epoch("2024-01-01T23:00:00Z"),
            utc
        )
        assertNotNull(active)
        assertEquals(epoch("2024-01-02T06:00:00Z"), active?.endMillis)
    }

    @Test
    fun overnightActiveAfterMidnight() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule(days = setOf(1), start = 22 * 60, end = 6 * 60)),
            epoch("2024-01-02T05:00:00Z"),
            utc
        )
        assertNotNull(active)
        assertEquals(epoch("2024-01-02T06:00:00Z"), active?.endMillis)
    }

    @Test
    fun overnightInactiveAfterEnd() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule(days = setOf(1), start = 22 * 60, end = 6 * 60)),
            epoch("2024-01-02T07:00:00Z"),
            utc
        )
        assertNull(active)
    }

    @Test
    fun disabledScheduleIsIgnored() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule(enabled = false)),
            epoch("2024-01-01T10:00:00Z"),
            utc
        )
        assertNull(active)
    }

    @Test
    fun wrongDayIsIgnored() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule(days = setOf(2, 3))),
            epoch("2024-01-01T10:00:00Z"),
            utc
        )
        assertNull(active)
    }

    @Test
    fun fullDayScheduleStartEqualsEndIsActive() {
        val active = RestScheduleEvaluator.findActive(
            listOf(schedule(days = setOf(1), start = 0, end = 0)),
            epoch("2024-01-01T12:00:00Z"),
            utc
        )
        assertNotNull(active)
    }
}
