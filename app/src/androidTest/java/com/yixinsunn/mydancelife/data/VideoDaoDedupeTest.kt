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
class VideoDaoDedupeTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun findsVideoBySizeAndDuration() = runBlocking {
        val dao = database.videoDao()
        dao.insert(sampleVideo("a.mp4", size = 1000, duration = 39000))
        dao.insert(sampleVideo("b.mp4", size = 2000, duration = 39000))

        val matches = dao.findBySizeAndDuration(sizeBytes = 1000, durationMs = 39000)

        assertEquals(listOf("a.mp4"), matches.map { it.originalName })
    }

    private fun sampleVideo(name: String, size: Long, duration: Long) = VideoEntity(
        storedName = "$name.uuid",
        originalName = name,
        durationMs = duration,
        sizeBytes = size,
        mimeType = "video/mp4",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = 1000,
        importedAt = 1000,
        thumbPath = null
    )
}
