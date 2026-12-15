package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.PlanPriority
import com.yixinsunn.mydancelife.domain.PlanStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseContentProbeTest {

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
    fun emptyDatabaseHasNoContent() = runBlocking {
        assertFalse(DatabaseContentProbe.hasAnyContent(database))
    }

    @Test
    fun freeNoteCountsAsContent() = runBlocking {
        database.freeNoteDao().insert(
            FreeNoteEntity(
                content = "note",
                contentPlain = "note",
                createdAt = 1,
                updatedAt = 1
            )
        )
        assertTrue(DatabaseContentProbe.hasAnyContent(database))
    }

    @Test
    fun videoCountsAsContent() = runBlocking {
        database.videoDao().insert(sampleVideo())
        assertTrue(DatabaseContentProbe.hasAnyContent(database))
    }

    @Test
    fun tagAndAlbumCountAsContent() = runBlocking {
        database.tagDao().insert(TagEntity(name = "popping", createdAt = 1))
        database.albumDao().insert(AlbumEntity(name = "赛事", parentId = null, sortOrder = 0))
        assertTrue(DatabaseContentProbe.hasAnyContent(database))
    }

    @Test
    fun planCountsAsContent() = runBlocking {
        database.planDao().insert(
            PlanEntity(
                title = "练习",
                detail = "",
                detailPlain = "",
                priority = PlanPriority.MEDIUM.name,
                status = PlanStatus.TODO.name,
                sortOrder = 0.0,
                completedAt = null
            )
        )
        assertTrue(DatabaseContentProbe.hasAnyContent(database))
    }

    private fun sampleVideo() = VideoEntity(
        storedName = "content-probe.mp4",
        originalName = "content-probe.mp4",
        durationMs = 1_000,
        sizeBytes = 1_024,
        mimeType = "video/avc",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = 1,
        importedAt = 1,
        thumbPath = null
    )
}
