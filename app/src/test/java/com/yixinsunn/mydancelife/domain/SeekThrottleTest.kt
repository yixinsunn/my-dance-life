package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeekThrottleTest {

    @Test
    fun firstSeekIsAllowed() {
        val throttle = SeekThrottle(intervalMs = 100)

        assertTrue(throttle.shouldSeek(nowMs = 1_000))
    }

    @Test
    fun seekIsSuppressedWithinInterval() {
        val throttle = SeekThrottle(intervalMs = 100)
        throttle.shouldSeek(nowMs = 1_000)

        assertFalse(throttle.shouldSeek(nowMs = 1_050))
    }

    @Test
    fun seekIsAllowedAfterInterval() {
        val throttle = SeekThrottle(intervalMs = 100)
        throttle.shouldSeek(nowMs = 1_000)

        assertTrue(throttle.shouldSeek(nowMs = 1_100))
    }

    @Test
    fun suppressedSeekDoesNotExtendTheWindow() {
        val throttle = SeekThrottle(intervalMs = 100)
        throttle.shouldSeek(nowMs = 1_000)
        assertFalse(throttle.shouldSeek(nowMs = 1_050))

        assertTrue(throttle.shouldSeek(nowMs = 1_100))
    }
}
