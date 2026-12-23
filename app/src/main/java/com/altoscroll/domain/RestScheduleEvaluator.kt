package com.altoscroll.domain

import java.time.Instant
import java.time.ZoneId

object RestScheduleEvaluator {
    data class ActiveRest(val scheduleId: String, val endMillis: Long)
    fun findActive(schedules: List<RestSchedule>, nowMillis: Long, zone: ZoneId = ZoneId.systemDefault()): ActiveRest? {
        val zdt = Instant.ofEpochMilli(nowMillis).atZone(zone)
        val day = zdt.dayOfWeek.value
        val minute = zdt.hour * 60 + zdt.minute
        for (s in schedules) {
            if (!s.enabled) continue
            val start = s.startMinute.coerceIn(0, 1439)
            val end = s.endMinute.coerceIn(0, 1439)
            if (start == end) {
                if (day in s.daysOfWeek) {
                    val endDt = zdt.toLocalDate().plusDays(1).atTime(end / 60, end % 60)
                    return ActiveRest(s.id, endDt.atZone(zone).toInstant().toEpochMilli())
                }
                continue
            }
            if (start < end) {
                if (day in s.daysOfWeek && minute >= start && minute < end) {
                    val endDt = zdt.toLocalDate().atTime(end / 60, end % 60)
                    return ActiveRest(s.id, endDt.atZone(zone).toInstant().toEpochMilli())
                }
            } else {
                val prevDay = ((day + 5) % 7) + 1
                val active = (day in s.daysOfWeek && minute >= start) || (prevDay in s.daysOfWeek && minute < end)
                if (active) {
                    val endDate = if (minute >= start) zdt.toLocalDate().plusDays(1) else zdt.toLocalDate()
                    val endDt = endDate.atTime(end / 60, end % 60)
                    return ActiveRest(s.id, endDt.atZone(zone).toInstant().toEpochMilli())
                }
            }
        }
        return null
    }
}
