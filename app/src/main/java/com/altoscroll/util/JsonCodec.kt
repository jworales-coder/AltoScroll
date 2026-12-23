package com.altoscroll.util

import com.altoscroll.domain.LockState
import com.altoscroll.domain.RestSchedule
import org.json.JSONArray
import org.json.JSONObject

object JsonCodec {
    fun encodeSchedules(list: List<RestSchedule>): String {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id); put("days", JSONArray(s.daysOfWeek.toList()))
                put("start", s.startMinute); put("end", s.endMinute); put("enabled", s.enabled)
            })
        }
        return arr.toString()
    }
    fun decodeSchedules(json: String?): List<RestSchedule> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json); buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val da = o.optJSONArray("days") ?: JSONArray()
                    val days = buildSet { for (j in 0 until da.length()) add(da.getInt(j)) }
                    add(RestSchedule(o.getString("id"), days, o.getInt("start"), o.getInt("end"), o.optBoolean("enabled", true)))
                }
            }
        }.getOrDefault(emptyList())
    }
    fun encodeLock(lock: LockState): String = when (lock) {
        is LockState.TimeExhausted -> JSONObject().apply { put("type", "time"); put("lockedAt", lock.lockedAtMillis) }.toString()
        is LockState.Rest -> JSONObject().apply { put("type", "rest"); put("scheduleId", lock.scheduleId); put("endMillis", lock.endMillis); put("lockedAt", lock.lockedAtMillis) }.toString()
    }
    fun decodeLock(json: String?): LockState? {
        if (json.isNullOrBlank()) return null
        return runCatching {
            val o = JSONObject(json)
            when (o.getString("type")) {
                "time" -> LockState.TimeExhausted(o.getLong("lockedAt"))
                "rest" -> LockState.Rest(o.getString("scheduleId"), o.getLong("endMillis"), o.getLong("lockedAt"))
                else -> null
            }
        }.getOrNull()
    }
}
