package com.yixinsunn.mydancelife.data

import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class MetadataRestorerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun restoresFromOlderBackupWhenLatestIsCorrupt() = runBlocking {
        val backupDirectory = tempFolder.newFolder("backup")
        val valid = MetadataSnapshot(
            schemaVersion = 1,
            exportedAt = 1_000L,
            videos = listOf(sampleExport())
        )
        File(backupDirectory, "metadata-1000.json").writeText(
            Json.encodeToString(MetadataSnapshot.serializer(), valid)
        )
        File(backupDirectory, "metadata-2000.json").writeText("{corrupt")
        val store = FakeStore()

        val result = MetadataRestorer.restore(backupDirectory, store)

        assertTrue(result is RestoreResult.Success)
        assertEquals(1, (result as RestoreResult.Success).videoCount)
        assertEquals(1, store.inserted.size)
        assertEquals("stored.mp4", store.inserted.first().storedName)
    }

    @Test
    fun reportsNoBackupWhenDirectoryIsEmpty() = runBlocking {
        val backupDirectory = tempFolder.newFolder("backup")

        val result = MetadataRestorer.restore(backupDirectory, FakeStore())

        assertEquals(RestoreResult.NoBackup, result)
    }

    @Test
    fun reportsNoBackupWhenAllFilesAreCorrupt() = runBlocking {
        val backupDirectory = tempFolder.newFolder("backup")
        File(backupDirectory, "metadata-1000.json").writeText("{corrupt")

        val result = MetadataRestorer.restore(backupDirectory, FakeStore())

        assertEquals(RestoreResult.NoBackup, result)
    }

    private fun sampleExport() = VideoExport(
        id = 1,
        storedName = "stored.mp4",
        originalName = "battle.mp4",
        durationMs = 39_000,
        sizeBytes = 1024,
        takenAt = 500,
        importedAt = 600,
        mimeType = "video/avc",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        thumbPath = "/tmp/thumb.jpg"
    )

    private class FakeStore : RestoreVideoStore {
        var inserted: List<VideoExport> = emptyList()
        var cleared = false

        override suspend fun clearVideos() {
            cleared = true
        }

        override suspend fun insertVideos(videos: List<VideoExport>): Int {
            inserted = videos
            return videos.size
        }
    }
}
