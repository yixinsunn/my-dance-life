package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SwipeSeekPolicyTest {

    @Test
    fun halfScreenSwipeSeeksFiveSecondsForward() {
        assertEquals(10_000L, SwipeSeekPolicy.targetPosition(5_000L, 39_000L, 0.5))
    }

    @Test
    fun leftSwipeSeeksBackwardAndClampsAtZero() {
        assertEquals(0L, SwipeSeekPolicy.targetPosition(3_000L, 39_000L, -0.5))
    }

    @Test
    fun clampsAtVideoDuration() {
        assertEquals(39_000L, SwipeSeekPolicy.targetPosition(35_000L, 39_000L, 1.0))
    }

    @Test
    fun handlesZeroDuration() {
        assertEquals(0L, SwipeSeekPolicy.targetPosition(5_000L, 0L, 0.5))
    }
}
