package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.VideoEntity
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DeleteVideoUseCaseTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun deletesRowAndFile() = runBlocking {
        val file = tempFolder.newFile("video.mp4")
        var rowDeleted = false
        val useCase = createUseCase(
            video = sampleVideo(),
            videoFile = file,
            deleteRow = { rowDeleted = true }
        )

        val result = useCase.delete(1L)

        assertEquals(DeleteVideoResult.Deleted, result)
        assertTrue(rowDeleted)
        assertFalse(file.exists())
    }

    @Test
    fun returnsNotFoundForMissingVideo() = runBlocking {
        val useCase = createUseCase(video = null, videoFile = tempFolder.newFile())

        assertEquals(DeleteVideoResult.NotFound, useCase.delete(99L))
    }

    @Test
    fun databaseFailureKeepsFile() = runBlocking {
        val file = tempFolder.newFile("keep.mp4")
        val useCase = createUseCase(
            video = sampleVideo(),
            videoFile = file,
            deleteRow = { throw IllegalStateException("db down") }
        )

        val result = useCase.delete(1L)

        assertTrue(result is DeleteVideoResult.Failure)
        assertTrue(file.exists())
    }

    @Test
    fun fileDeletionFailureMovesFileToQuarantine() = runBlocking {
        val file = tempFolder.newFile("stuck.mp4")
        val quarantine = File(tempFolder.root, "quarantine")
        val useCase = createUseCase(
            video = sampleVideo(),
            videoFile = file,
            deleteFile = { false },
            quarantineDirectory = quarantine
        )

        val result = useCase.delete(1L)

        assertTrue(result is DeleteVideoResult.Quarantined)
        assertFalse(file.exists())
        assertTrue(File(quarantine, "stuck.mp4").exists())
    }

    @Test
    fun missingFileStillDeletesRow() = runBlocking {
        val useCase = createUseCase(
            video = sampleVideo(),
            videoFile = File(tempFolder.root, "gone.mp4")
        )

        assertEquals(DeleteVideoResult.Deleted, useCase.delete(1L))
    }

    @Test
    fun deletesRelatedThumbnailAndDetailFrame() = runBlocking {
        val file = tempFolder.newFile("video-related.mp4")
        val thumbnail = tempFolder.newFile("video-related.mp4.jpg")
        val detailFrame = tempFolder.newFile("detail-related.jpg")
        val useCase = createUseCase(
            video = sampleVideo(),
            videoFile = file,
            relatedFiles = listOf(thumbnail, detailFrame)
        )

        val result = useCase.delete(1L)

        assertEquals(DeleteVideoResult.Deleted, result)
        assertFalse(thumbnail.exists())
        assertFalse(detailFrame.exists())
    }

    @Test
    fun relatedFileFailureMovesItToQuarantineUnderTypeDirectory() = runBlocking {
        val file = tempFolder.newFile("video-quarantine.mp4")
        val thumbnail = File(tempFolder.newFolder("thumbnails"), "video-quarantine.mp4.jpg").apply {
            writeText("thumb")
        }
        val useCase = createUseCase(
            video = sampleVideo(),
            videoFile = file,
            relatedFiles = listOf(thumbnail),
            deleteFile = { target ->
                if (target == thumbnail) false else target.delete()
            }
        )

        val result = useCase.delete(1L)

        assertTrue(result is DeleteVideoResult.Quarantined)
        assertFalse(thumbnail.exists())
        assertTrue(
            File(tempFolder.root, "quarantine/related/thumbnails/${thumbnail.name}").exists()
        )
    }

    private fun createUseCase(
        video: VideoEntity?,
        videoFile: File,
        quarantineDirectory: File = File(tempFolder.root, "quarantine"),
        deleteRow: suspend (Long) -> Unit = {},
        deleteFile: (File) -> Boolean = { it.delete() },
        relatedFiles: List<File> = emptyList()
    ) = DeleteVideoUseCase(
        findVideo = { video },
        deleteRow = deleteRow,
        videoFile = { videoFile },
        quarantineDirectory = quarantineDirectory,
        deleteFile = deleteFile,
        relatedFiles = { relatedFiles }
    )

    private fun sampleVideo() = VideoEntity(
        id = 1,
        storedName = "video.mp4",
        originalName = "video.mp4",
        durationMs = 1000,
        sizeBytes = 10,
        mimeType = "video/mp4",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = 1,
        importedAt = 1,
        thumbPath = null
    )
}
