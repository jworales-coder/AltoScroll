package com.altoscroll.util

import com.altoscroll.domain.LockState
import com.altoscroll.domain.RestSchedule
import org.json.JSONArray
import org.json.JSONObject

object JsonCodec {

    fun encodeSchedules(schedules: List<RestSchedule>): String {
        val array = JSONArray()
        schedules.forEach { schedule ->
            array.put(
                JSONObject().apply {
                    put("id", schedule.id)
                    put("days", JSONArray(schedule.daysOfWeek.toList()))
                    put("start", schedule.startMinute)
                    put("end", schedule.endMinute)
                    put("enabled", schedule.enabled)
                }
            )
        }
        return array.toString()
    }

    fun decodeSchedules(json: String?): List<RestSchedule> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val daysArray = obj.optJSONArray("days") ?: JSONArray()
                    val days = buildSet {
                        for (j in 0 until daysArray.length()) {
                            add(daysArray.getInt(j))
                        }
                    }
                    add(
                        RestSchedule(
                            id = obj.getString("id"),
                            daysOfWeek = days,
                            startMinute = obj.getInt("start"),
                            endMinute = obj.getInt("end"),
                            enabled = obj.optBoolean("enabled", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeLock(lock: LockState): String {
        return when (lock) {
            is LockState.TimeExhausted -> JSONObject().apply {
                put("type", "time")
                put("lockedAt", lock.lockedAtMillis)
            }.toString()

            is LockState.Rest -> JSONObject().apply {
                put("type", "rest")
                put("scheduleId", lock.scheduleId)
                put("endMillis", lock.endMillis)
                put("lockedAt", lock.lockedAtMillis)
            }.toString()
        }
    }

    fun decodeLock(json: String?): LockState? {
        if (json.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(json)
            when (obj.getString("type")) {
                "time" -> LockState.TimeExhausted(obj.getLong("lockedAt"))
                "rest" -> LockState.Rest(
                    scheduleId = obj.getString("scheduleId"),
                    endMillis = obj.getLong("endMillis"),
                    lockedAtMillis = obj.getLong("lockedAt")
                )
                else -> null
            }
        }.getOrNull()
    }
}
