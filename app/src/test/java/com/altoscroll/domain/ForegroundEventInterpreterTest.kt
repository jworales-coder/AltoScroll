package com.altoscroll.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForegroundEventInterpreterTest {

    @Test
    fun lastResumedEventWins() {
        val events = listOf(
            UsageEvent(1_000L, "app.a", EventType.RESUMED),
            UsageEvent(2_000L, "app.b", EventType.RESUMED)
        )
        assertEquals("app.b", ForegroundEventInterpreter.interpret(events, null))
    }

    @Test
    fun pausedCurrentAppClearsForeground() {
        val events = listOf(
            UsageEvent(1_000L, "app.a", EventType.RESUMED),
            UsageEvent(2_000L, "app.a", EventType.PAUSED)
        )
        assertNull(ForegroundEventInterpreter.interpret(events, null))
    }

    @Test
    fun pausedOtherAppDoesNotClearForeground() {
        val events = listOf(
            UsageEvent(1_000L, "app.a", EventType.RESUMED),
            UsageEvent(2_000L, "app.b", EventType.PAUSED)
        )
        assertEquals("app.a", ForegroundEventInterpreter.interpret(events, null))
    }

    @Test
    fun emptyEventsReturnPreviousForeground() {
        assertEquals("app.a", ForegroundEventInterpreter.interpret(emptyList(), "app.a"))
    }

    @Test
    fun eventsAreProcessedInTimestampOrder() {
        val events = listOf(
            UsageEvent(3_000L, "app.c", EventType.RESUMED),
            UsageEvent(1_000L, "app.a", EventType.RESUMED),
            UsageEvent(2_000L, "app.b", EventType.RESUMED)
        )
        assertEquals("app.c", ForegroundEventInterpreter.interpret(events, null))
    }
}
