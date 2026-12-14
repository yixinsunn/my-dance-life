package com.yixinsunn.mydancelife.domain

import kotlin.math.roundToLong

object FrameStepPolicy {

    fun stepMs(frameRate: Double?): Long? =
        frameRate
            ?.takeIf { it > 0.0 }
            ?.let { rate -> (1000.0 / rate).roundToLong().coerceAtLeast(1L) }

    fun nextPosition(currentMs: Long, stepMs: Long): Long = currentMs + stepMs

    fun previousPosition(currentMs: Long, stepMs: Long): Long =
        (currentMs - stepMs).coerceAtLeast(0L)
}
