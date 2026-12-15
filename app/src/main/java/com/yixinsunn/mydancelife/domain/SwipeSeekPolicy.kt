package com.yixinsunn.mydancelife.domain

import kotlin.math.roundToLong

object SwipeSeekPolicy {

    const val FULL_WIDTH_MS = 10_000L

    fun targetPosition(
        startMs: Long,
        durationMs: Long,
        dragFraction: Double
    ): Long {
        if (durationMs <= 0L) return 0L
        return (startMs + dragFraction * FULL_WIDTH_MS)
            .roundToLong()
            .coerceIn(0L, durationMs)
    }
}
