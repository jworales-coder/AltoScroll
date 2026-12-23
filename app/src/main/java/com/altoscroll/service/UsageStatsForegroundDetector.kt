package com.altoscroll.service

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import com.altoscroll.domain.EventType
import com.altoscroll.domain.ForegroundEventInterpreter
import com.altoscroll.domain.UsageEvent

interface ForegroundAppDetector {
    fun currentForegroundPackage(nowMillis: Long): String?
}

class UsageStatsForegroundDetector(private val context: Context) : ForegroundAppDetector {

    private var lastKnownForeground: String? = null

    override fun currentForegroundPackage(nowMillis: Long): String? {
        return runCatching {
            val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val usageEvents = manager.queryEvents(nowMillis - LOOKBACK_MILLIS, nowMillis)

            val events = buildList {
                val event = UsageEvents.Event()
                while (usageEvents.hasNextEvent()) {
                    usageEvents.getNextEvent(event)
                    val type = mapEventType(event.eventType) ?: continue
                    val packageName = event.packageName ?: continue
                    add(UsageEvent(event.timeStamp, packageName, type))
                }
            }

            ForegroundEventInterpreter.interpret(events, lastKnownForeground)
                .also { lastKnownForeground = it }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun mapEventType(eventType: Int): EventType? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when (eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> EventType.RESUMED
                UsageEvents.Event.ACTIVITY_PAUSED -> EventType.PAUSED
                else -> null
            }
        } else {
            when (eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> EventType.RESUMED
                UsageEvents.Event.MOVE_TO_BACKGROUND -> EventType.PAUSED
                else -> null
            }
        }
    }

    companion object {
        private const val LOOKBACK_MILLIS = 10_000L
    }
}
