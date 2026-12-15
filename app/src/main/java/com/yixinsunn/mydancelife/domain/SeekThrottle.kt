package com.yixinsunn.mydancelife.domain

class SeekThrottle(private val intervalMs: Long = 100L) {

    private var lastSeekAt: Long? = null

    fun shouldSeek(nowMs: Long): Boolean {
        val last = lastSeekAt
        if (last != null && nowMs - last < intervalMs) return false
        lastSeekAt = nowMs
        return true
    }
}
