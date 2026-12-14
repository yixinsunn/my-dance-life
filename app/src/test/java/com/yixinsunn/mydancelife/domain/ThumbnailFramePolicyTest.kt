package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThumbnailFramePolicyTest {

    @Test
    fun primaryFrameIsTenPercentOfDuration() {
        assertEquals(3_900L, ThumbnailFramePolicy.primaryFrameTimeMs(39_000))
    }

    @Test
    fun retryFrameIsThirtyPercentOfDuration() {
        assertEquals(11_700L, ThumbnailFramePolicy.retryFrameTimeMs(39_000))
    }

    @Test
    fun treatsLumaBelowTwelveAsNearBlack() {
        assertTrue(ThumbnailFramePolicy.isNearBlack(11.9))
    }

    @Test
    fun treatsLumaAtThresholdAsNotNearBlack() {
        assertFalse(ThumbnailFramePolicy.isNearBlack(12.0))
    }

    @Test
    fun handlesZeroDuration() {
        assertEquals(0L, ThumbnailFramePolicy.primaryFrameTimeMs(0))
        assertEquals(0L, ThumbnailFramePolicy.retryFrameTimeMs(0))
    }
}
