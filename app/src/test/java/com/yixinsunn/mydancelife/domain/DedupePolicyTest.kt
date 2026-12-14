package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DedupePolicyTest {

    @Test
    fun sameSizeAndDurationIsDuplicate() {
        assertTrue(DedupePolicy.isDuplicate(1_000L, 39_000L, 1_000L, 39_000L))
    }

    @Test
    fun differentSizeIsNotDuplicate() {
        assertFalse(DedupePolicy.isDuplicate(1_000L, 39_000L, 1_001L, 39_000L))
    }

    @Test
    fun differentDurationIsNotDuplicate() {
        assertFalse(DedupePolicy.isDuplicate(1_000L, 39_000L, 1_000L, 39_001L))
    }
}
