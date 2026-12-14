package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackLoopResetPolicyTest {

    @Test
    fun forwardPlaybackDoesNotResetBubbles() {
        assertFalse(
            PlaybackLoopResetPolicy.shouldResetBubbles(
                previousPositionMs = 1_000L,
                currentPositionMs = 1_050L,
                abLoopReplayed = false
            )
        )
    }

    @Test
    fun loopRewindResetsBubbles() {
        assertTrue(
            PlaybackLoopResetPolicy.shouldResetBubbles(
                previousPositionMs = 9_900L,
                currentPositionMs = 100L,
                abLoopReplayed = false
            )
        )
    }

    @Test
    fun abLoopReplayResetsBubbles() {
        assertTrue(
            PlaybackLoopResetPolicy.shouldResetBubbles(
                previousPositionMs = 4_990L,
                currentPositionMs = 4_995L,
                abLoopReplayed = true
            )
        )
    }
}
