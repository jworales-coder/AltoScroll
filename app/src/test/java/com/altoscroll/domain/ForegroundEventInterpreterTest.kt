package com.altoscroll.domain
import org.junit.Assert.*
import org.junit.Test
class ForegroundEventInterpreterTest {
    @Test fun lastResumedWins() = assertEquals("app.b", ForegroundEventInterpreter.interpret(listOf(UsageEvent(1_000L, "app.a", EventType.RESUMED), UsageEvent(2_000L, "app.b", EventType.RESUMED)), null))
    @Test fun pausedClearsForeground() = assertNull(ForegroundEventInterpreter.interpret(listOf(UsageEvent(1_000L, "app.a", EventType.RESUMED), UsageEvent(2_000L, "app.a", EventType.PAUSED)), null))
    @Test fun pausedOtherDoesNotClear() = assertEquals("app.a", ForegroundEventInterpreter.interpret(listOf(UsageEvent(1_000L, "app.a", EventType.RESUMED), UsageEvent(2_000L, "app.b", EventType.PAUSED)), null))
    @Test fun emptyReturnsPrevious() = assertEquals("app.a", ForegroundEventInterpreter.interpret(emptyList(), "app.a"))
    @Test fun processesByTimestamp() = assertEquals("app.c", ForegroundEventInterpreter.interpret(listOf(UsageEvent(3_000L, "app.c", EventType.RESUMED), UsageEvent(1_000L, "app.a", EventType.RESUMED), UsageEvent(2_000L, "app.b", EventType.RESUMED)), null))
}
