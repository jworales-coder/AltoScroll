package com.altoscroll.domain

object SharedCounter {
    private const val MAX_TICK_GAP_MILLIS = 5_000L

    fun computeDelta(
        foregroundPackage: String?,
        monitoredPackages: Set<String>,
        lastTickMillis: Long,
        nowMillis: Long,
        lockActive: Boolean
    ): Long {
        if (lockActive) return 0L
        if (foregroundPackage == null) return 0L
        if (foregroundPackage !in monitoredPackages) return 0L

        val elapsed = nowMillis - lastTickMillis
        if (elapsed <= 0L) return 0L
        return elapsed.coerceAtMost(MAX_TICK_GAP_MILLIS)
    }
}
