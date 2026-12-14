package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LikeQueryTest {

    @Test
    fun escapesPercentUnderscoreAndBackslash() {
        assertEquals("100\\%", LikeQuery.escape("100%"))
        assertEquals("a\\_b", LikeQuery.escape("a_b"))
        assertEquals("a\\\\b", LikeQuery.escape("a\\b"))
    }

    @Test
    fun leavesPlainTextUnchanged() {
        assertEquals("音乐性炸", LikeQuery.escape("音乐性炸"))
    }
}
