package com.yixinsunn.mydancelife.domain

class FramePositionCache(private val capacity: Int = 10) {

    init {
        require(capacity > 0) { "capacity must be positive" }
    }

    private val positions = ArrayDeque<Long>()

    fun push(position: Long) {
        if (positions.lastOrNull() == position) return
        if (positions.size >= capacity) positions.removeFirst()
        positions.addLast(position)
    }

    fun previousBefore(current: Long): Long? =
        positions.lastOrNull { it < current }

    fun snapshot(): List<Long> = positions.toList()
}
