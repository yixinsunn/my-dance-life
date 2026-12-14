package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class FrameRateAnalyzerTest {

    @Test
    fun detectsConstantFrameRateFromEvenDeltas() {
        val timesUs = listOf(0L, 33_000L, 66_000L, 99_000L, 132_000L)

        assertEquals(FrameRateMode.CFR, FrameRateAnalyzer.analyze(timesUs))
    }

    @Test
    fun detectsVariableFrameRateFromUnevenDeltas() {
        val timesUs = listOf(0L, 16_000L, 49_000L, 99_000L, 132_000L)

        assertEquals(FrameRateMode.VFR, FrameRateAnalyzer.analyze(timesUs))
    }

    @Test
    fun returnsUnknownWhenTooFewFrames() {
        assertEquals(FrameRateMode.UNKNOWN, FrameRateAnalyzer.analyze(emptyList()))
        assertEquals(FrameRateMode.UNKNOWN, FrameRateAnalyzer.analyze(listOf(0L, 33_000L)))
    }

    @Test
    fun toleratesRareEndOfStreamOutliers() {
        val timesUs = mutableListOf<Long>()
        var time = 0L
        repeat(20) {
            timesUs += time
            time += 33_333L
        }
        timesUs += time + 100_000L

        assertEquals(FrameRateMode.CFR, FrameRateAnalyzer.analyze(timesUs))
    }
}
