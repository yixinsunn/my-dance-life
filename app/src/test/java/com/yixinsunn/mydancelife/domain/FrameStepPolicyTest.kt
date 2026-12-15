package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FrameStepPolicyTest {

    @Test
    fun computesStepFor30Fps() {
        assertEquals(33L, FrameStepPolicy.stepMs(30.0))
    }

    @Test
    fun computesStepFor60Fps() {
        assertEquals(17L, FrameStepPolicy.stepMs(60.0))
    }

    @Test
    fun returnsNullForUnknownOrInvalidFrameRate() {
        assertNull(FrameStepPolicy.stepMs(null))
        assertNull(FrameStepPolicy.stepMs(0.0))
        assertNull(FrameStepPolicy.stepMs(-30.0))
    }

    @Test
    fun nextPositionAdvancesByOneFrame() {
        assertEquals(1_033L, FrameStepPolicy.nextPosition(1_000L, 33L))
    }

    @Test
    fun previousPositionNeverGoesBelowZero() {
        assertEquals(0L, FrameStepPolicy.previousPosition(20L, 33L))
    }

    @Test
    fun snapsPositionToNearestFrameBoundary() {
        assertEquals(990L, FrameStepPolicy.snapToFrame(1_000L, 33L))
        assertEquals(1_023L, FrameStepPolicy.snapToFrame(1_017L, 33L))
    }
}
