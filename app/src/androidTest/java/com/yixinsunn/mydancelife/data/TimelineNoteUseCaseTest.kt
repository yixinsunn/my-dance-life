package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.TimelineNoteUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TimelineNoteUseCaseTest {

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
    fun createsUpdatesAndDeletesTimelineNote() = runBlocking {
        database.videoDao().insert(sampleVideo())
        var now = 1_000L
        val useCase = TimelineNoteUseCase(
            dao = database.timelineNoteDao(),
            now = { now }
        )
        val noteId = requireNotNull(
            useCase.create(videoId = 1, positionMs = 39_000, content = "没接住")
        )
        assertEquals(1, database.timelineNoteDao().observeForVideo(1).first().size)

        now = 2_000L
        useCase.update(noteId = noteId, videoId = 1, positionMs = 40_000, content = "这里其实接住了")
        val updated = database.timelineNoteDao().observeForVideo(1).first().first()
        assertEquals("这里其实接住了", updated.content)
        assertEquals(40_000L, updated.positionMs)
        assertEquals(2_000L, updated.updatedAt)
        assertEquals(1_000L, updated.createdAt)

        useCase.delete(noteId)
        assertEquals(0, database.timelineNoteDao().observeForVideo(1).first().size)
    }

    @Test
    fun rejectsOverlongTimelineNoteOnCreateAndUpdate() = runBlocking {
        database.videoDao().insert(sampleVideo())
        val useCase = TimelineNoteUseCase(dao = database.timelineNoteDao(), now = { 1_000L })
        val oversized = "x".repeat(2_001)

        assertNull(useCase.create(videoId = 1, positionMs = 1_000, content = oversized))

        val existing = requireNotNull(
            useCase.create(videoId = 1, positionMs = 1_000, content = "保留内容")
        )
        useCase.update(noteId = existing, videoId = 1, positionMs = 2_000, content = oversized)

        val notes = database.timelineNoteDao().observeForVideo(1).first()
        assertEquals(1, notes.size)
        assertEquals("保留内容", notes.single().content)
        assertTrue(notes.single().positionMs == 1_000L)
    }

    private fun sampleVideo() = VideoEntity(
        id = 1,
        storedName = "video.mp4",
        originalName = "video.mp4",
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
