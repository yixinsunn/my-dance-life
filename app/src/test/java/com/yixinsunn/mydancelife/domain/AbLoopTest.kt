package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AbLoopTest {

    @Test
    fun activeOnlyWhenEndIsAfterStart() {
        assertTrue(AbLoop(1_000L, 2_000L).isActive)
        assertFalse(AbLoop(2_000L, 2_000L).isActive)
        assertFalse(AbLoop(null, 2_000L).isActive)
    }

    @Test
    fun returnsStartWhenPositionReachesEnd() {
        val loop = AbLoop(1_000L, 2_000L)

        assertEquals(1_000L, loop.replayTarget(2_000L))
        assertEquals(1_000L, loop.replayTarget(2_050L))
    }

    @Test
    fun returnsNullBeforeEndOrWhenInactive() {
        assertNull(AbLoop(1_000L, 2_000L).replayTarget(1_500L))
        assertNull(AbLoop(null, null).replayTarget(1_500L))
    }
}
