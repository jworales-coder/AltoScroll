package com.altoscroll.domain

enum class EventType { RESUMED, PAUSED }
data class UsageEvent(val timestamp: Long, val packageName: String, val type: EventType)

object ForegroundEventInterpreter {
    fun interpret(events: List<UsageEvent>, previousForeground: String?): String? {
        var fg = previousForeground
        events.sortedBy { it.timestamp }.forEach { e ->
            when (e.type) {
                EventType.RESUMED -> fg = e.packageName
                EventType.PAUSED -> if (fg == e.packageName) fg = null
            }
        }
        return fg
    }
}
