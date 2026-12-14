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
class RoomRestoreVideoStoreTest {

    private lateinit var database: AppDatabase
    private lateinit var store: RoomRestoreVideoStore

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        store = RoomRestoreVideoStore(database.videoDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun clearsAndRestoresVideosWithExplicitIds() = runBlocking {
        database.videoDao().insert(
            VideoEntity(
                storedName = "old.mp4",
                originalName = "old.mp4",
                durationMs = 1,
                sizeBytes = 1,
                mimeType = "video/avc",
                codec = "video/avc",
                frameRate = 30.0,
                frameRateMode = "CFR",
                takenAt = 1,
                importedAt = 1,
                thumbPath = null
            )
        )

        store.clearVideos()
        val inserted = store.insertVideos(
            listOf(
                VideoExport(
                    id = 42,
                    storedName = "restored.mp4",
                    originalName = "restored.mp4",
                    durationMs = 39_000,
                    sizeBytes = 2048,
                    takenAt = 500,
                    importedAt = 600,
                    mimeType = "video/avc",
                    codec = "video/avc",
                    frameRate = 60.0,
                    frameRateMode = "CFR",
                    thumbPath = "/tmp/thumb.jpg"
                )
            )
        )

        val stored = database.videoDao().getById(42)
        assertEquals(1, inserted)
        assertEquals("restored.mp4", stored?.storedName)
    }
}
