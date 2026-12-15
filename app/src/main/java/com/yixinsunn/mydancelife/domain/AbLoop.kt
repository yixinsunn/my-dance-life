package com.yixinsunn.mydancelife.domain

data class AbLoop(
    val startMs: Long?,
    val endMs: Long?
) {
    val isActive: Boolean
        get() = startMs != null && endMs != null && endMs > startMs

    fun replayTarget(positionMs: Long): Long? {
        if (!isActive) return null
        return if (positionMs >= endMs!!) startMs else null
    }
}
