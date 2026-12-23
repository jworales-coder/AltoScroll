package com.altoscroll.domain
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
class RestScheduleEvaluatorTest {
    private val utc = ZoneId.of("UTC")
    private fun s(id: String = "s1", days: Set<Int> = setOf(1,2,3,4,5), start: Int = 9*60, end: Int = 22*60, enabled: Boolean = true) = RestSchedule(id, days, start, end, enabled)
    private fun e(t: String) = Instant.parse(t).toEpochMilli()
    @Test fun activeWithinSameDay() { val a = RestScheduleEvaluator.findActive(listOf(s()), e("2024-01-01T10:00:00Z"), utc); assertNotNull(a); assertEquals("s1", a?.scheduleId) }
    @Test fun inactiveBeforeStart() = assertNull(RestScheduleEvaluator.findActive(listOf(s()), e("2024-01-01T08:59:00Z"), utc))
    @Test fun inactiveAfterEnd() = assertNull(RestScheduleEvaluator.findActive(listOf(s()), e("2024-01-01T22:01:00Z"), utc))
    @Test fun activeAtStartBoundary() = assertNotNull(RestScheduleEvaluator.findActive(listOf(s()), e("2024-01-01T09:00:00Z"), utc))
    @Test fun inactiveAtEndBoundary() = assertNull(RestScheduleEvaluator.findActive(listOf(s()), e("2024-01-01T22:00:00Z"), utc))
    @Test fun overnightBeforeMidnight() { val a = RestScheduleEvaluator.findActive(listOf(s(days=setOf(1), start=22*60, end=6*60)), e("2024-01-01T23:00:00Z"), utc); assertNotNull(a); assertEquals(e("2024-01-02T06:00:00Z"), a?.endMillis) }
    @Test fun overnightAfterMidnight() { val a = RestScheduleEvaluator.findActive(listOf(s(days=setOf(1), start=22*60, end=6*60)), e("2024-01-02T05:00:00Z"), utc); assertNotNull(a); assertEquals(e("2024-01-02T06:00:00Z"), a?.endMillis) }
    @Test fun overnightInactiveAfterEnd() = assertNull(RestScheduleEvaluator.findActive(listOf(s(days=setOf(1), start=22*60, end=6*60)), e("2024-01-02T07:00:00Z"), utc))
    @Test fun disabledIgnored() = assertNull(RestScheduleEvaluator.findActive(listOf(s(enabled=false)), e("2024-01-01T10:00:00Z"), utc))
    @Test fun wrongDayIgnored() = assertNull(RestScheduleEvaluator.findActive(listOf(s(days=setOf(2,3))), e("2024-01-01T10:00:00Z"), utc))
    @Test fun fullDayActive() = assertNotNull(RestScheduleEvaluator.findActive(listOf(s(days=setOf(1), start=0, end=0)), e("2024-01-01T12:00:00Z"), utc))
}
