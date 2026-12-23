package com.altoscroll.domain

object ServiceRestartPolicy {
    private const val BASE_DELAY_MILLIS = 1_000L
    private const val MAX_DELAY_MILLIS = 60_000L

    fun nextDelay(errorCount: Int): Long {
        if (errorCount <= 0) return BASE_DELAY_MILLIS
        val exponent = (errorCount - 1).coerceAtMost(6)
        return (BASE_DELAY_MILLIS shl exponent).coerceAtMost(MAX_DELAY_MILLIS)
    }
}
