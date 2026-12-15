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
class RoomImportVideoStoreTest {

    private lateinit var database: AppDatabase
    private lateinit var store: RoomImportVideoStore

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        store = RoomImportVideoStore(database.videoDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun recordsVideoAndFindsItAsDuplicateBySizeAndDuration() = runBlocking {
        store.record(
            raw = RawVideoMetadata(39_000, 30.0, 1000),
            storedName = "stored.mp4",
            originalName = "battle.mp4",
            sizeBytes = 2048,
            mimeType = "video/avc",
            codec = "video/avc",
            importedAt = 10_000,
            now = 20_000
        )

        val duplicates = store.findDuplicates(sizeBytes = 2048, durationMs = 39_000)

        assertEquals(1, duplicates.size)
        assertEquals("stored.mp4", duplicates.first().storedName)
    }
}
