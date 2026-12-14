package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.VideoSearchUseCase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VideoSearchUseCaseTest {

    private lateinit var database: AppDatabase
    private lateinit var useCase: VideoSearchUseCase
    private var v1 = 0L
    private var v2 = 0L

    @Before
    fun setUp() = runBlocking {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        v1 = database.videoDao().insert(sampleVideo("battle.mp4", takenAt = 2))
        v2 = database.videoDao().insert(sampleVideo("other.mp4", takenAt = 1))
        val sqlite = database.openHelper.writableDatabase
        sqlite.execSQL(
            "INSERT INTO global_notes (videoId, content, contentPlain, updatedAt) " +
                "VALUES ($v1, '<b>总结</b>', '这场输在音乐性 100% 纯度', 1)"
        )
        sqlite.execSQL(
            "INSERT INTO timeline_notes (videoId, positionMs, content, createdAt, updatedAt) " +
                "VALUES ($v2, 39000, '这里没接住', 1, 1)"
        )
        sqlite.execSQL("INSERT INTO tags (id, name, createdAt) VALUES (10, 'popping', 1)")
        sqlite.execSQL("INSERT INTO video_tags (videoId, tagId) VALUES ($v1, 10)")
        useCase = VideoSearchUseCase(database.videoSearchDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun findsVideoByGlobalNoteContent() = runBlocking {
        val result = useCase.search("音乐性")

        assertEquals(listOf(v1), result.matchedVideos.map { it.id })
    }

    @Test
    fun findsTimelineNoteHits() = runBlocking {
        val result = useCase.search("没接住")

        assertEquals(1, result.timelineNoteHits.size)
        assertEquals(v2, result.timelineNoteHits.first().videoId)
    }

    @Test
    fun findsVideoByNameAndTags() = runBlocking {
        val byName = useCase.search("battle")
        val byTag = useCase.search(keyword = "", requiredTags = setOf("popping"))

        assertEquals(listOf(v1), byName.matchedVideos.map { it.id })
        assertEquals(listOf(v1), byTag.matchedVideos.map { it.id })
    }

    @Test
    fun escapesWildcardCharactersInKeyword() = runBlocking {
        val exactPercent = useCase.search("100%")
        val underscoreDoesNotMatchWildcard = useCase.search("100_")

        assertEquals(listOf(v1), exactPercent.matchedVideos.map { it.id })
        assertTrue(underscoreDoesNotMatchWildcard.matchedVideos.isEmpty())
    }

    private fun sampleVideo(name: String, takenAt: Long) = VideoEntity(
        storedName = "$name.stored",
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
