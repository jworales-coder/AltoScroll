package com.altoscroll.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.altoscroll.data.db.AppDatabase
import com.altoscroll.data.db.ErrorLogEntity
import com.altoscroll.data.db.LockEventEntity
import com.altoscroll.data.db.UsageLogEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertsAndReadsUsageLog() = runTest {
        val dao = database.usageLogDao()
        dao.insert(
            UsageLogEntity(
                packageName = "com.instagram.android",
                startMillis = 1_000L,
                endMillis = 61_000L,
                durationMillis = 60_000L,
                dateEpochDay = 19_723L
            )
        )
        val logs = dao.observeRecent().first()
        assertEquals(1, logs.size)
        assertEquals("com.instagram.android", logs.first().packageName)
        assertEquals(60_000L, logs.first().durationMillis)
    }

    @Test
    fun closesOpenLockEvents() = runTest {
        val dao = database.lockEventDao()
        dao.insert(
            LockEventEntity(
                reason = "TIME_EXHAUSTED",
                lockedAtMillis = 1_000L
            )
        )
        dao.closeOpenLocks(5_000L)
        val events = dao.observeRecent().first()
        assertEquals(1, events.size)
        assertEquals(5_000L, events.first().endedAtMillis)
    }

    @Test
    fun insertsErrorLog() = runTest {
        val dao = database.errorLogDao()
        dao.insert(
            ErrorLogEntity(
                timestamp = 1_000L,
                message = "Error de prueba"
            )
        )
        val errors = dao.observeRecent().first()
        assertEquals(1, errors.size)
        assertEquals("Error de prueba", errors.first().message)
        assertNull(errors.first().stackTrace)
    }
}
