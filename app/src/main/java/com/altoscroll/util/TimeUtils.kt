package com.altoscroll.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object TimeUtils {
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    fun epochDay(nowMillis: Long): Long = Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
    fun formatDuration(millis: Long): String {
        val t = (millis / 1000).coerceAtLeast(0)
        return "%02d:%02d:%02d".format(t / 3600, (t % 3600) / 60, t % 60)
    }
    fun formatMinuteOfDay(m: Int): String { val s = m.coerceIn(0, 1439); return "%02d:%02d".format(s / 60, s % 60) }
    fun formatTime(e: Long): String = Instant.ofEpochMilli(e).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFmt)
    fun formatDateTime(e: Long): String = Instant.ofEpochMilli(e).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
}
