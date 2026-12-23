package com.altoscroll.domain
object ServiceRestartPolicy {
    private const val BASE = 1_000L
    private const val MAX = 60_000L
    fun nextDelay(errorCount: Int): Long {
        if (errorCount <= 0) return BASE
        val exp = (errorCount - 1).coerceAtMost(6)
        return (BASE shl exp).coerceAtMost(MAX)
    }
}
