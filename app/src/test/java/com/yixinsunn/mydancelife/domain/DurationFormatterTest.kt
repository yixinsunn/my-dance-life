package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatterTest {

    @Test
    fun formatsZeroAsMinutesAndSeconds() {
        assertEquals("00:00", DurationFormatter.format(0))
    }

    @Test
    fun formatsUnderOneHour() {
        assertEquals("00:39", DurationFormatter.format(39_000))
        assertEquals("01:05", DurationFormatter.format(65_000))
    }

    @Test
    fun formatsOneHourOrMore() {
        assertEquals("1:01:05", DurationFormatter.format(3_665_000))
    }

    @Test
    fun floorsPartialSeconds() {
        assertEquals("00:01", DurationFormatter.format(1_999))
    }
}
