package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportFormatPolicyTest {

    @Test
    fun acceptsMp4ContainerWithH264() {
        assertTrue(ImportFormatPolicy.isSupported("mp4", "video/avc"))
    }

    @Test
    fun acceptsMovContainerWithHevc() {
        assertTrue(ImportFormatPolicy.isSupported("mov", "video/hevc"))
    }

    @Test
    fun rejectsM4vBecauseClosedListOnlyCoversMp4AndMov() {
        assertFalse(ImportFormatPolicy.isSupported("M4V", "video/mp4v-es"))
    }

    @Test
    fun rejectsUnsupportedContainer() {
        assertFalse(ImportFormatPolicy.isSupported("avi", "video/avc"))
    }

    @Test
    fun rejectsUnsupportedCodec() {
        assertFalse(ImportFormatPolicy.isSupported("mp4", "video/vp9"))
    }

    @Test
    fun rejectsMissingCodec() {
        assertFalse(ImportFormatPolicy.isSupported("mp4", null))
    }
}
