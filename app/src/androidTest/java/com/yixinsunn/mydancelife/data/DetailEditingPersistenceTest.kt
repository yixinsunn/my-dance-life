package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.AlbumUseCase
import com.yixinsunn.mydancelife.domain.GlobalNoteUseCase
import com.yixinsunn.mydancelife.domain.RichTextModel
import com.yixinsunn.mydancelife.domain.TagMutationResult
import com.yixinsunn.mydancelife.domain.TagUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DetailEditingPersistenceTest {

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
    fun detailEditsPersistAndPropagateThroughObservedFlows() = runBlocking {
        val videoId = database.videoDao().insert(
            VideoEntity(
                storedName = "stored.mp4",
                originalName = "battle.mp4",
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
        )
        val tagUseCase = TagUseCase(database.tagDao())
        val albumUseCase = AlbumUseCase(database.albumDao())
        val globalNoteUseCase = GlobalNoteUseCase(database.globalNoteDao())

        val tagId = (tagUseCase.create("popping") as TagMutationResult.Success).id
        tagUseCase.addTagToVideo(videoId, tagId)
        val albumId = requireNotNull(albumUseCase.create("2026 上海", parentId = null))
        albumUseCase.addVideoToAlbum(videoId, albumId)
        globalNoteUseCase.save(videoId, RichTextModel("这场输在音乐性", emptyList()))

        assertEquals(
            listOf("popping"),
            database.tagDao().observeTagsForVideo(videoId).first().map { it.name }
        )
        assertEquals(
            listOf("2026 上海"),
            database.albumDao().observeAlbumsForVideo(videoId).first().map { it.name }
        )
        assertEquals(
            "这场输在音乐性",
            database.globalNoteDao().observeForVideo(videoId).first()?.contentPlain
        )
    }
}
