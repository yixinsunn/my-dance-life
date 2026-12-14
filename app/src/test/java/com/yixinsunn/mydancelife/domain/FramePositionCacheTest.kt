package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FramePositionCacheTest {

    @Test
    fun returnsMostRecentPositionBeforeCurrent() {
        val cache = FramePositionCache(capacity = 10)
        cache.push(0)
        cache.push(33)
        cache.push(66)

        assertEquals(66L, cache.previousBefore(67))
    }

    @Test
    fun evictsOldestWhenCapacityExceeded() {
        val cache = FramePositionCache(capacity = 3)
        cache.push(0)
        cache.push(33)
        cache.push(66)
        cache.push(99)

        assertEquals(listOf(33L, 66L, 99L), cache.snapshot())
    }

    @Test
    fun ignoresDuplicateConsecutivePositions() {
        val cache = FramePositionCache(capacity = 3)
        cache.push(33)
        cache.push(33)

        assertEquals(listOf(33L), cache.snapshot())
    }

    @Test
    fun returnsNullWhenNoEarlierPositionExists() {
        val cache = FramePositionCache(capacity = 3)
        cache.push(100)

        assertNull(cache.previousBefore(100))
    }
}
