package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VideoDaoFlowTest {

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
    fun flowEmitsVideosSortedByTakenAtDescending() = runBlocking {
        val dao = database.videoDao()
        dao.insert(sampleVideo("older.mp4", takenAt = 1000))
        dao.insert(sampleVideo("newer.mp4", takenAt = 2000))

        val videos = dao.getAllFlow().first()

        assertEquals(listOf("newer.mp4", "older.mp4"), videos.map { it.originalName })
    }

    private fun sampleVideo(name: String, takenAt: Long) = VideoEntity(
        storedName = "$name.uuid",
        originalName = name,
        durationMs = 39_000,
        sizeBytes = 1024,
        mimeType = "video/mp4",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = takenAt,
        importedAt = takenAt,
        thumbPath = null
    )
}
