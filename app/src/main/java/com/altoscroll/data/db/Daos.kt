package com.altoscroll.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageLogDao {
    @Insert
    suspend fun insert(log: UsageLogEntity)

    @Query("SELECT * FROM usage_logs ORDER BY startMillis DESC LIMIT 200")
    fun observeRecent(): Flow<List<UsageLogEntity>>
}

@Dao
interface LockEventDao {
    @Insert
    suspend fun insert(event: LockEventEntity)

    @Query("UPDATE lock_events SET endedAtMillis = :now WHERE endedAtMillis IS NULL")
    suspend fun closeOpenLocks(now: Long)

    @Query("SELECT * FROM lock_events ORDER BY lockedAtMillis DESC LIMIT 100")
    fun observeRecent(): Flow<List<LockEventEntity>>
}

@Dao
interface ErrorLogDao {
    @Insert
    suspend fun insert(error: ErrorLogEntity)

    @Query("SELECT * FROM error_logs ORDER BY timestamp DESC LIMIT 50")
    fun observeRecent(): Flow<List<ErrorLogEntity>>

    @Query("SELECT COUNT(*) FROM error_logs")
    fun count(): Flow<Int>
}
