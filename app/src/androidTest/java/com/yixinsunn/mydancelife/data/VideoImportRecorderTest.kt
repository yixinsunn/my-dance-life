package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VideoImportRecorderTest {

    private lateinit var database: AppDatabase
    private lateinit var recorder: VideoImportRecorder

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        recorder = VideoImportRecorder(database.videoDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun recordsImportedVideoIntoDatabase() = runBlocking {
        val id = recorder.record(
            raw = RawVideoMetadata(
                durationMs = 39_000,
                frameRate = 60.0,
                takenAtCandidate = 15_000
            ),
            storedName = "uuid.mp4",
            originalName = "final.mp4",
            sizeBytes = 2048,
            mimeType = "video/mp4",
            codec = "video/hevc",
            importedAt = 10_000,
            now = 20_000
        )

        val stored = database.videoDao().getById(id)

        assertEquals("final.mp4", stored?.originalName)
        assertEquals("uuid.mp4", stored?.storedName)
        assertEquals(15_000L, stored?.takenAt)
    }
}
