package com.yixinsunn.mydancelife.domain

object PlaybackLoopResetPolicy {
    private const val REWIND_THRESHOLD_MS = 500L

    fun shouldResetBubbles(
        previousPositionMs: Long,
        currentPositionMs: Long,
        abLoopReplayed: Boolean
    ): Boolean =
        abLoopReplayed ||
            (previousPositionMs > 0L &&
                currentPositionMs + REWIND_THRESHOLD_MS < previousPositionMs)
}
