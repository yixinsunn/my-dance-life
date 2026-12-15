package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.TagMutationResult
import com.yixinsunn.mydancelife.domain.TagUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TagUseCaseTest {

    private lateinit var database: AppDatabase
    private lateinit var useCase: TagUseCase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        var now = 1_000L
        useCase = TagUseCase(dao = database.tagDao(), now = { now++ })
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun rejectsDuplicateTagName() = runBlocking {
        assertTrue(useCase.create("popping") is TagMutationResult.Success)

        val result = useCase.create("popping")

        assertTrue(result is TagMutationResult.NameConflict)
    }

    @Test
    fun renameRejectsConflictWithExistingTag() = runBlocking {
        val first = (useCase.create("popping") as TagMutationResult.Success).id
        useCase.create("hiphop")

        assertFalse(useCase.rename(first, "hiphop"))
        assertTrue(useCase.rename(first, "popping2"))
        assertEquals(
            listOf("hiphop", "popping2"),
            useCase.observeAll().first().map { it.name }.sorted()
        )
    }

    @Test
    fun rejectsBlankAndOverlongTagNames() = runBlocking {
        useCase.create("   ")
        useCase.create("x".repeat(101))

        assertTrue(useCase.observeAll().first().isEmpty())
    }

    @Test
    fun deletingTagCascadesVideoRelations() = runBlocking {
        val videoId = database.videoDao().insert(sampleVideo("v1", 1))
        val tagId = (useCase.create("popping") as TagMutationResult.Success).id
        useCase.addTagToVideo(videoId, tagId)

        useCase.delete(tagId)

        assertEquals(0, database.tagDao().observeAll().first().size)
        assertEquals(0, count("video_tags"))
    }

    @Test
    fun andQueryReturnsOnlyVideosHavingAllTags() = runBlocking {
        val v1 = database.videoDao().insert(sampleVideo("v1", 1))
        val v2 = database.videoDao().insert(sampleVideo("v2", 2))
        val v3 = database.videoDao().insert(sampleVideo("v3", 3))
        val popping = (useCase.create("popping") as TagMutationResult.Success).id
        val final = (useCase.create("决赛") as TagMutationResult.Success).id
        useCase.addTagToVideo(v1, popping)
        useCase.addTagToVideo(v1, final)
        useCase.addTagToVideo(v2, popping)
        useCase.addTagToVideo(v3, final)

        val result = useCase.observeVideosWithAllTags(setOf("popping", "决赛")).first()

        assertEquals(listOf("v1"), result.map { it.originalName })
    }

    private fun count(table: String): Int =
        database.openHelper.writableDatabase
            .query("SELECT COUNT(*) FROM $table")
            .use { it.moveToFirst(); it.getInt(0) }

    private fun sampleVideo(name: String, takenAt: Long) = VideoEntity(
        storedName = "$name.mp4",
        originalName = name,
        durationMs = 39_000,
        sizeBytes = 1024,
        mimeType = "video/avc",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = takenAt,
        importedAt = takenAt,
        thumbPath = null
    )
}
