package com.yixinsunn.mydancelife.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VideoEntityFactoryTest {

    @Test
    fun mapsRawMetadataIntoVideoEntity() {
        val entity = VideoEntityFactory.create(
            raw = RawVideoMetadata(
                durationMs = 39_000,
                frameRate = 30.0,
                takenAtCandidate = 15_000
            ),
            storedName = "abc.mp4",
            originalName = "battle.mp4",
            sizeBytes = 1_048_576,
            mimeType = "video/mp4",
            codec = "video/avc",
            importedAt = 10_000,
            now = 20_000
        )

        assertEquals("abc.mp4", entity.storedName)
        assertEquals("battle.mp4", entity.originalName)
        assertEquals(39_000L, entity.durationMs)
        assertEquals(30.0, entity.frameRate)
        assertEquals("UNKNOWN", entity.frameRateMode)
        assertEquals(15_000L, entity.takenAt)
        assertNull(entity.thumbPath)
    }

    @Test
    fun keepsUnknownFrameRateAsNull() {
        val entity = VideoEntityFactory.create(
            raw = RawVideoMetadata(
                durationMs = 1_000,
                frameRate = null,
                takenAtCandidate = null
            ),
            storedName = "b.mp4",
            originalName = "b.mp4",
            sizeBytes = 10,
            mimeType = "video/mp4",
            codec = "video/hevc",
            importedAt = 10_000,
            now = 20_000
        )

        assertNull(entity.frameRate)
        assertEquals(10_000L, entity.takenAt)
    }
}
