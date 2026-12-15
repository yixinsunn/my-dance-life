package com.yixinsunn.mydancelife.domain

object ThumbnailFramePolicy {

    const val NEAR_BLACK_THRESHOLD = 12.0

    fun primaryFrameTimeMs(durationMs: Long): Long =
        durationMs.coerceAtLeast(0L) / 10L

    fun retryFrameTimeMs(durationMs: Long): Long =
        durationMs.coerceAtLeast(0L) * 3L / 10L

    fun isNearBlack(luma: Double): Boolean = luma < NEAR_BLACK_THRESHOLD
}
