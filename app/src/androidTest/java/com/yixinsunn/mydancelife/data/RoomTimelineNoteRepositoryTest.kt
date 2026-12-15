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
class RoomTimelineNoteRepositoryTest {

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
    fun observesNotesForVideoInTimeOrderAndMapsToDomain() = runBlocking {
        database.videoDao().insert(sampleVideo(id = 1))
        database.videoDao().insert(sampleVideo(id = 2))
        val dao = database.timelineNoteDao()
        dao.insert(
            TimelineNoteEntity(
                videoId = 1,
                positionMs = 39_000,
                content = "没接住",
                createdAt = 1,
                updatedAt = 1
            )
        )
        dao.insert(
            TimelineNoteEntity(
                videoId = 1,
                positionMs = 12_000,
                content = "音乐性炸",
                createdAt = 1,
                updatedAt = 1
            )
        )
        dao.insert(
            TimelineNoteEntity(
                videoId = 2,
                positionMs = 1_000,
                content = "别的视频",
                createdAt = 1,
                updatedAt = 1
            )
        )
        val repository = RoomTimelineNoteRepository(dao)

        val notes = repository.observe(1).first()

        assertEquals(listOf("音乐性炸", "没接住"), notes.map { it.content })
        assertEquals(12_000L, notes.first().positionMs)
    }

    private fun sampleVideo(id: Long) = VideoEntity(
        id = id,
        storedName = "video-$id.mp4",
        originalName = "video-$id.mp4",
        durationMs = 39_000,
        sizeBytes = 1024,
        mimeType = "video/avc",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = 1,
        importedAt = 1,
        thumbPath = null
    )
}
