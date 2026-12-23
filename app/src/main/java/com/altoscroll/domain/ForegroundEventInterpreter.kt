package com.altoscroll.domain

enum class EventType { RESUMED, PAUSED }

data class UsageEvent(
    val timestamp: Long,
    val packageName: String,
    val type: EventType
)

object ForegroundEventInterpreter {

    fun interpret(
        events: List<UsageEvent>,
        previousForeground: String?
    ): String? {
        var foreground = previousForeground
        events.sortedBy { it.timestamp }.forEach { event ->
            when (event.type) {
                EventType.RESUMED -> foreground = event.packageName
                EventType.PAUSED -> {
                    if (foreground == event.packageName) {
                        foreground = null
                    }
                }
            }
        }
        return foreground
    }
}
