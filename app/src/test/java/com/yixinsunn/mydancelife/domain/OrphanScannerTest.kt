package com.yixinsunn.mydancelife.domain

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class OrphanScannerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun keepsKnownFilesAndQuarantinesOrphans() {
        val videos = tempFolder.newFolder("videos")
        val thumbnails = tempFolder.newFolder("thumbnails")
        val quarantine = File(tempFolder.root, "quarantine")
        File(videos, "known.mp4").writeText("known")
        File(videos, "orphan.mp4").writeText("orphan")
        File(thumbnails, "known.mp4.jpg").writeText("known-thumb")
        File(thumbnails, "orphan.mp4.jpg").writeText("orphan-thumb")

        val report = OrphanScanner.scan(
            videosDirectory = videos,
            thumbnailsDirectory = thumbnails,
            knownVideoNames = setOf("known.mp4"),
            quarantineDirectory = quarantine
        )

        assertTrue(File(videos, "known.mp4").exists())
        assertFalse(File(videos, "orphan.mp4").exists())
        assertTrue(File(quarantine, "videos/orphan.mp4").exists())
        assertTrue(File(thumbnails, "known.mp4.jpg").exists())
        assertTrue(File(quarantine, "thumbnails/orphan.mp4.jpg").exists())
        assertEquals(1, report.quarantinedVideos.size)
        assertEquals(1, report.quarantinedThumbnails.size)
    }

    @Test
    fun deletesTemporaryFilesDuringScan() {
        val videos = tempFolder.newFolder("videos")
        val thumbnails = tempFolder.newFolder("thumbnails")
        File(videos, "unfinished.mp4.tmp").writeText("partial")
        File(videos, "known.mp4").writeText("known")

        val report = OrphanScanner.scan(
            videosDirectory = videos,
            thumbnailsDirectory = thumbnails,
            knownVideoNames = setOf("known.mp4"),
            quarantineDirectory = File(tempFolder.root, "quarantine")
        )

        assertFalse(File(videos, "unfinished.mp4.tmp").exists())
        assertEquals(1, report.deletedTemporaryFiles)
    }

    @Test
    fun handlesMissingDirectories() {
        val report = OrphanScanner.scan(
            videosDirectory = File(tempFolder.root, "missing-videos"),
            thumbnailsDirectory = File(tempFolder.root, "missing-thumbs"),
            knownVideoNames = emptySet(),
            quarantineDirectory = File(tempFolder.root, "quarantine")
        )

        assertTrue(report.quarantinedVideos.isEmpty())
        assertTrue(report.quarantinedThumbnails.isEmpty())
        assertEquals(0, report.deletedTemporaryFiles)
    }

    @Test
    fun quarantinesOrphanedDetailFrames() {
        val videos = tempFolder.newFolder("detail-scan-videos")
        val thumbnails = tempFolder.newFolder("detail-scan-thumbnails")
        val detailFrames = tempFolder.newFolder("detail-scan-frames")
        val quarantine = File(tempFolder.root, "detail-scan-quarantine")
        File(videos, "known.mp4").writeText("known")
        File(detailFrames, "known.mp4.jpg").writeText("known-frame")
        File(detailFrames, "orphan.mp4.jpg").writeText("orphan-frame")

        val report = OrphanScanner.scan(
            videosDirectory = videos,
            thumbnailsDirectory = thumbnails,
            knownVideoNames = setOf("known.mp4"),
            quarantineDirectory = quarantine,
            detailFramesDirectory = detailFrames
        )

        assertTrue(File(detailFrames, "known.mp4.jpg").exists())
        assertFalse(File(detailFrames, "orphan.mp4.jpg").exists())
        assertTrue(File(quarantine, "detailFrames/orphan.mp4.jpg").exists())
        assertEquals(listOf("orphan.mp4.jpg"), report.quarantinedDetailFrames)
    }
}
