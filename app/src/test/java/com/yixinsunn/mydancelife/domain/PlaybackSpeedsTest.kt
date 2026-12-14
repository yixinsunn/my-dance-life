package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackSpeedsTest {

    @Test
    fun exposesExactlySixClosedGears() {
        assertEquals(
            listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f),
            PlaybackSpeeds.values
        )
    }

    @Test
    fun formatsLabelsConsistently() {
        assertEquals("0.5x", PlaybackSpeeds.label(0.5f))
        assertEquals("1.0x", PlaybackSpeeds.label(1.0f))
        assertEquals("1.25x", PlaybackSpeeds.label(1.25f))
        assertEquals("2.0x", PlaybackSpeeds.label(2.0f))
    }
}
