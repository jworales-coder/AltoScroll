package com.altoscroll.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage_logs")
data class UsageLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val startMillis: Long,
    val endMillis: Long,
    val durationMillis: Long,
    val dateEpochDay: Long
)

@Entity(tableName = "lock_events")
data class LockEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reason: String,
    val lockedAtMillis: Long,
    val endedAtMillis: Long? = null,
    val scheduleId: String? = null
)

@Entity(tableName = "error_logs")
data class ErrorLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val message: String,
    val stackTrace: String? = null
)
