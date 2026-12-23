package com.altoscroll.domain

import java.time.ZoneId

class LockManager {

    data class LockEvaluation(
        val newLock: LockState?,
        val dailyReset: Boolean,
        val restEnded: Boolean
    )

    fun evaluate(
        currentLock: LockState?,
        usedMillis: Long,
        dailyLimitMillis: Long,
        schedules: List<RestSchedule>,
        nowMillis: Long,
        epochDay: Long,
        lastResetEpochDay: Long,
        zone: ZoneId = ZoneId.systemDefault()
    ): LockEvaluation {
        var lock = currentLock
        var dailyReset = false
        var restEnded = false
        var effectiveUsedMillis = usedMillis

        if (epochDay != lastResetEpochDay) {
            dailyReset = true
            effectiveUsedMillis = 0L
            if (lock is LockState.TimeExhausted) {
                lock = null
            }
        }

        if (lock is LockState.TimeExhausted) {
            return LockEvaluation(lock, dailyReset, restEnded)
        }

        if (lock is LockState.Rest && nowMillis >= lock.endMillis) {
            lock = null
            restEnded = true
        }

        if (lock == null) {
            if (dailyLimitMillis > 0 && effectiveUsedMillis >= dailyLimitMillis) {
                lock = LockState.TimeExhausted(lockedAtMillis = nowMillis)
            } else {
                val activeRest = RestScheduleEvaluator.findActive(schedules, nowMillis, zone)
                if (activeRest != null) {
                    lock = LockState.Rest(
                        scheduleId = activeRest.scheduleId,
                        endMillis = activeRest.endMillis,
                        lockedAtMillis = nowMillis
                    )
                }
            }
        }

        return LockEvaluation(lock, dailyReset, restEnded)
    }
}
