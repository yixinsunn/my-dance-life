package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VideoDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: VideoDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        dao = database.videoDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndReadVideo() = runBlocking {
        val video = VideoEntity(
            storedName = "abc.mp4",
            originalName = "battle.mp4",
            durationMs = 39000,
            sizeBytes = 1048576,
            mimeType = "video/mp4",
            codec = "video/avc",
            frameRate = 30.0,
            frameRateMode = "CFR",
            takenAt = 1_700_000_000_000,
            importedAt = 1_700_000_100_000,
            thumbPath = null
        )

        val id = dao.insert(video)
        val stored = dao.getById(id)

        assertEquals("battle.mp4", stored?.originalName)
        assertEquals(39000L, stored?.durationMs)
    }

    @Test
    fun getAllReturnsVideosSortedByTakenAtDescending() = runBlocking {
        dao.insert(sampleVideo("older.mp4", takenAt = 1000))
        dao.insert(sampleVideo("newer.mp4", takenAt = 2000))

        val all = dao.getAll()

        assertEquals(listOf("newer.mp4", "older.mp4"), all.map { it.originalName })
    }

    @Test
    fun deleteRemovesVideo() = runBlocking {
        val id = dao.insert(sampleVideo("delete.mp4", takenAt = 1000))

        dao.deleteById(id)

        assertNull(dao.getById(id))
    }

    private fun sampleVideo(name: String, takenAt: Long) = VideoEntity(
        storedName = "$name.uuid",
        originalName = name,
        durationMs = 1000,
        sizeBytes = 100,
        mimeType = "video/mp4",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = takenAt,
        importedAt = takenAt,
        thumbPath = null
    )
}
