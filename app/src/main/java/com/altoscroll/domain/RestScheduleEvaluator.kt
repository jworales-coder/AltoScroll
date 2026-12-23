package com.altoscroll.domain

import java.time.Instant
import java.time.ZoneId

object RestScheduleEvaluator {

    data class ActiveRest(
        val scheduleId: String,
        val endMillis: Long
    )

    fun findActive(
        schedules: List<RestSchedule>,
        nowMillis: Long,
        zone: ZoneId = ZoneId.systemDefault()
    ): ActiveRest? {
        val zdt = Instant.ofEpochMilli(nowMillis).atZone(zone)
        val day = zdt.dayOfWeek.value
        val minute = zdt.hour * 60 + zdt.minute

        for (schedule in schedules) {
            if (!schedule.enabled) continue

            val start = schedule.startMinute.coerceIn(0, 1439)
            val end = schedule.endMinute.coerceIn(0, 1439)

            if (start == end) {
                if (day in schedule.daysOfWeek) {
                    val endDateTime = zdt.toLocalDate()
                        .plusDays(1)
                        .atTime(end / 60, end % 60)
                    return ActiveRest(
                        schedule.id,
                        endDateTime.atZone(zone).toInstant().toEpochMilli()
                    )
                }
                continue
            }

            if (start < end) {
                if (day in schedule.daysOfWeek && minute >= start && minute < end) {
                    val endDateTime = zdt.toLocalDate()
                        .atTime(end / 60, end % 60)
                    return ActiveRest(
                        schedule.id,
                        endDateTime.atZone(zone).toInstant().toEpochMilli()
                    )
                }
            } else {
                val previousDay = ((day + 5) % 7) + 1
                val active =
                    (day in schedule.daysOfWeek && minute >= start) ||
                        (previousDay in schedule.daysOfWeek && minute < end)

                if (active) {
                    val endDate = if (minute >= start) {
                        zdt.toLocalDate().plusDays(1)
                    } else {
                        zdt.toLocalDate()
                    }
                    val endDateTime = endDate.atTime(end / 60, end % 60)
                    return ActiveRest(
                        schedule.id,
                        endDateTime.atZone(zone).toInstant().toEpochMilli()
                    )
                }
            }
        }
        return null
    }
}
