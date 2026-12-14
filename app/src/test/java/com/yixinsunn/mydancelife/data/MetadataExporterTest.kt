package com.yixinsunn.mydancelife.data

import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class MetadataExporterTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun writesVideosIndexToJson() {
        val backupDirectory = tempFolder.newFolder("backup")
        val snapshot = MetadataSnapshot(
            schemaVersion = 1,
            exportedAt = 1_000L,
            videos = listOf(
                VideoExport(
                    id = 1,
                    storedName = "uuid.mp4",
                    originalName = "battle.mp4",
                    durationMs = 39_000,
                    sizeBytes = 1024,
                    takenAt = 500,
                    importedAt = 600
                )
            )
        )

        val file = MetadataExporter.export(snapshot, backupDirectory)

        assertTrue(file != null)
        val parsed = Json.decodeFromString(MetadataSnapshot.serializer(), file!!.readText())
        assertEquals(1, parsed.videos.size)
        assertEquals("battle.mp4", parsed.videos.first().originalName)
        assertTrue(parsed.schemaVersion >= 1)
        assertTrue(backupDirectory.listFiles()?.none { it.name.endsWith(".tmp") } == true)
    }

    @Test
    fun keepsOnlySevenNewestBackups() {
        val backupDirectory = tempFolder.newFolder("backup")
        repeat(9) { index ->
            MetadataExporter.export(
                snapshot = MetadataSnapshot(
                    schemaVersion = 1,
                    exportedAt = 1_000L + index,
                    videos = emptyList()
                ),
                backupDirectory = backupDirectory
            )
        }

        val files = backupDirectory.listFiles().orEmpty().sortedBy { it.name }

        assertEquals(7, files.size)
        assertFalse(files.any { it.name.contains("1000") })
    }

    @Test
    fun removesTemporaryFileWhenWritingFails() {
        val backupDirectory = tempFolder.newFolder("backup-write-fails")
        val snapshot = MetadataSnapshot(schemaVersion = 3, exportedAt = 1_000L)

        val result = MetadataExporter.export(snapshot, backupDirectory) { file, _ ->
            file.writeText("partial")
            error("disk full")
        }

        assertNull(result)
        assertTrue(backupDirectory.listFiles().orEmpty().isEmpty())
    }
}
