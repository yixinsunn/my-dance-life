package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.RawVideoMetadata
import com.yixinsunn.mydancelife.data.VideoEntity
import com.yixinsunn.mydancelife.data.VideoFormat
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ImportUseCaseTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val megabyte = 1024L * 1024L
    private val store = FakeStore()

    @Test
    fun importsSupportedFileAndRecordsIt() = runBlocking {
        val source = tempFolder.newFile("battle.mp4").apply { writeBytes(ByteArray(1024)) }
        val useCase = createUseCase()

        val result = useCase.import(source, "battle.mp4")

        assertTrue(result is ImportResult.Success)
        assertEquals(1, store.recordedCount)
        assertTrue(File(videosDirectory(), (result as ImportResult.Success).storedName).exists())
    }

    @Test
    fun rejectsUnsupportedFormatWithoutCopying() = runBlocking {
        val source = tempFolder.newFile("bad.mp4").apply { writeBytes(ByteArray(1024)) }
        val useCase = createUseCase(probe = { VideoFormat("mp4", "video/vp9") })

        val result = useCase.import(source, "bad.mp4")

        assertEquals(ImportFailureReason.UNSUPPORTED_FORMAT, (result as ImportResult.Failure).reason)
        assertFalse(videosDirectory().listFiles()?.isNotEmpty() == true)
    }

    @Test
    fun rejectsWhenAvailableSpaceIsInsufficient() = runBlocking {
        val source = tempFolder.newFile("large.mp4").apply { writeBytes(ByteArray(1024)) }
        val useCase = createUseCase(availableBytes = { 1024L })

        val result = useCase.import(source, "large.mp4")

        assertEquals(ImportFailureReason.INSUFFICIENT_SPACE, (result as ImportResult.Failure).reason)
    }

    @Test
    fun returnsDuplicateWithoutCopyingUntilUserConfirms() = runBlocking {
        val source = tempFolder.newFile("dup.mp4").apply { writeBytes(ByteArray(1024)) }
        store.duplicates = listOf(sampleVideo())
        val useCase = createUseCase()

        val result = useCase.import(source, "dup.mp4")

        assertTrue(result is ImportResult.Duplicate)
        assertEquals(1, (result as ImportResult.Duplicate).existingCount)
        assertFalse(videosDirectory().listFiles()?.isNotEmpty() == true)
    }

    @Test
    fun allowsDuplicateImportWhenUserConfirms() = runBlocking {
        val source = tempFolder.newFile("dup.mp4").apply { writeBytes(ByteArray(1024)) }
        store.duplicates = listOf(sampleVideo())
        val useCase = createUseCase()

        val result = useCase.import(source, "dup.mp4", allowDuplicate = true)

        assertTrue(result is ImportResult.Success)
    }

    @Test
    fun failsWhenMetadataCannotBeRead() = runBlocking {
        val source = tempFolder.newFile("broken.mp4").apply { writeBytes(ByteArray(1024)) }
        val useCase = createUseCase(extractMetadata = { null })

        val result = useCase.import(source, "broken.mp4")

        assertEquals(ImportFailureReason.METADATA_FAILED, (result as ImportResult.Failure).reason)
    }

    @Test
    fun deletesCopiedFileWhenRecordingFails() = runBlocking {
        val source = tempFolder.newFile("db-fail.mp4").apply { writeBytes(ByteArray(1024)) }
        store.failOnRecord = true
        val useCase = createUseCase()

        val result = useCase.import(source, "db-fail.mp4")

        assertEquals(ImportFailureReason.RECORD_FAILED, (result as ImportResult.Failure).reason)
        assertFalse(videosDirectory().listFiles()?.isNotEmpty() == true)
    }

    @Test
    fun updatesThumbPathWhenThumbnailGenerationSucceeds() = runBlocking {
        val source = tempFolder.newFile("thumb.mp4").apply { writeBytes(ByteArray(1024)) }
        val thumbnails = File(tempFolder.root, "thumbnails")
        val useCase = createUseCase(
            thumbnailsDirectory = thumbnails,
            thumbnailGenerator = { _, output ->
                output.writeText("jpeg")
                true
            }
        )

        val result = useCase.import(source, "thumb.mp4")

        assertTrue(result is ImportResult.Success)
        assertTrue(store.updatedThumbPath?.startsWith(thumbnails.absolutePath) == true)
    }

    @Test
    fun thumbnailFailureDoesNotFailImport() = runBlocking {
        val source = tempFolder.newFile("thumb-fail.mp4").apply { writeBytes(ByteArray(1024)) }
        val useCase = createUseCase(
            thumbnailsDirectory = File(tempFolder.root, "thumbnails"),
            thumbnailGenerator = { _, _ -> false }
        )

        val result = useCase.import(source, "thumb-fail.mp4")

        assertTrue(result is ImportResult.Success)
        assertEquals(null, store.updatedThumbPath)
    }

    @Test
    fun runsBlockingImportPipelineOffCallerThread() = runBlocking {
        val source = tempFolder.newFile("io-thread.mp4").apply { writeBytes(ByteArray(1024)) }
        val callerThread = Thread.currentThread().name
        var probeThread = ""
        val useCase = createUseCase(
            probe = {
                probeThread = Thread.currentThread().name
                VideoFormat("mp4", "video/avc")
            }
        )

        useCase.import(source, "io-thread.mp4")

        assertNotEquals(callerThread, probeThread)
    }

    @Test
    fun concurrentImportsOfSameFileAreSerializedSoOnlyOneSucceeds() = runBlocking {
        val source = tempFolder.newFile("race.mp4").apply { writeBytes(ByteArray(1024)) }
        val recorded = AtomicInteger(0)
        val racingStore = object : ImportVideoStore {
            override suspend fun findDuplicates(sizeBytes: Long, durationMs: Long): List<VideoEntity> {
                delay(50)
                return if (recorded.get() > 0) listOf(sampleVideo()) else emptyList()
            }

            override suspend fun record(
                raw: RawVideoMetadata,
                storedName: String,
                originalName: String,
                sizeBytes: Long,
                mimeType: String,
                codec: String,
                importedAt: Long,
                now: Long
            ): Long {
                recorded.incrementAndGet()
                return 1L
            }

            override suspend fun updateThumbPath(videoId: Long, thumbPath: String) = Unit
        }
        val useCase = ImportUseCase(
            videosDirectory = File(tempFolder.root, "race-videos"),
            availableBytesProvider = { 1024L * megabyte },
            store = racingStore,
            probe = { VideoFormat("mp4", "video/avc") },
            extractMetadata = { RawVideoMetadata(durationMs = 39_000, frameRate = 30.0, takenAtCandidate = 1000) },
            importedAtProvider = { 10_000 },
            now = { 20_000 },
            storedNameFactory = { extension -> "race-stored.$extension" }
        )

        val results = coroutineScope {
            val first = async(Dispatchers.Default) { useCase.import(source, "a.mp4") }
            val second = async(Dispatchers.Default) { useCase.import(source, "b.mp4") }
            listOf(first.await(), second.await())
        }

        assertEquals(1, recorded.get())
        assertEquals(1, results.count { it is ImportResult.Success })
        assertEquals(1, results.count { it is ImportResult.Duplicate })
    }

    private fun createUseCase(
        availableBytes: () -> Long = { 1024 * megabyte },
        probe: (File) -> VideoFormat? = { VideoFormat("mp4", "video/avc") },
        extractMetadata: (File) -> RawVideoMetadata? = {
            RawVideoMetadata(durationMs = 39_000, frameRate = 30.0, takenAtCandidate = 1000)
        },
        thumbnailsDirectory: File? = null,
        thumbnailGenerator: (File, File) -> Boolean = { _, _ -> false }
    ) = ImportUseCase(
        videosDirectory = videosDirectory(),
        availableBytesProvider = availableBytes,
        store = store,
        probe = probe,
        extractMetadata = extractMetadata,
        importedAtProvider = { 10_000 },
        now = { 20_000 },
        thumbnailsDirectory = thumbnailsDirectory,
        thumbnailGenerator = thumbnailGenerator,
        storedNameFactory = { extension -> "stored.$extension" }
    )

    private fun videosDirectory() = File(tempFolder.root, "videos")

    private fun sampleVideo() = VideoEntity(
        storedName = "existing.mp4",
        originalName = "existing.mp4",
        durationMs = 39_000,
        sizeBytes = 1024,
        mimeType = "video/mp4",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = 1000,
        importedAt = 1000,
        thumbPath = null
    )

    private class FakeStore : ImportVideoStore {
        var duplicates: List<VideoEntity> = emptyList()
        var failOnRecord = false
        var recordedCount = 0
        var updatedThumbPath: String? = null

        override suspend fun findDuplicates(sizeBytes: Long, durationMs: Long): List<VideoEntity> =
            duplicates

        override suspend fun record(
            raw: RawVideoMetadata,
            storedName: String,
            originalName: String,
            sizeBytes: Long,
            mimeType: String,
            codec: String,
            importedAt: Long,
            now: Long
        ): Long {
            if (failOnRecord) throw IllegalStateException("db failure")
            recordedCount++
            return 42L
        }

        override suspend fun updateThumbPath(videoId: Long, thumbPath: String) {
            updatedThumbPath = thumbPath
        }
    }
}
