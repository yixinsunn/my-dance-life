package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerPollingPolicyTest {

    @Test
    fun loopPollsAtDesignIntervalOfFiftyMilliseconds() {
        assertEquals(50L, PlayerPollingPolicy.POLL_INTERVAL_MS)
    }
}
