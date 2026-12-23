package com.altoscroll.domain

data class RestSchedule(
    val id: String,
    val daysOfWeek: Set<Int>,
    val startMinute: Int,
    val endMinute: Int,
    val enabled: Boolean = true
)

sealed interface LockState {
    data class TimeExhausted(val lockedAtMillis: Long) : LockState
    data class Rest(val scheduleId: String, val endMillis: Long, val lockedAtMillis: Long) : LockState
}

data class Settings(
    val monitoredPackages: Set<String> = emptySet(),
    val dailyLimitMinutes: Int = 60,
    val restSchedules: List<RestSchedule> = emptyList(),
    val monitoringEnabled: Boolean = false,
    val pinHash: String? = null
)

data class RuntimeState(
    val usedMillis: Long = 0L,
    val lastResetEpochDay: Long = 0L,
    val activeLock: LockState? = null,
    val lastHeartbeatMillis: Long = 0L
)

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: android.graphics.drawable.Drawable?
)
