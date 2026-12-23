package com.altoscroll.di

import android.content.Context
import com.altoscroll.data.db.AppDatabase
import com.altoscroll.data.prefs.SettingsRepository
import com.altoscroll.domain.LockManager
import com.altoscroll.domain.SystemTimeProvider
import com.altoscroll.domain.TimeProvider
import com.altoscroll.service.ForegroundAppDetector
import com.altoscroll.service.UsageStatsForegroundDetector

class AppContainer(context: Context) {
    val database: AppDatabase = AppDatabase.getInstance(context)
    val usageLogDao = database.usageLogDao()
    val lockEventDao = database.lockEventDao()
    val errorLogDao = database.errorLogDao()
    val settingsRepository = SettingsRepository(context)
    val timeProvider: TimeProvider = SystemTimeProvider
    val lockManager = LockManager()
    val foregroundDetector: ForegroundAppDetector = UsageStatsForegroundDetector(context)
}
