package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.GlobalNoteUseCase
import com.yixinsunn.mydancelife.domain.RichTextModel
import com.yixinsunn.mydancelife.domain.RichTextSize
import com.yixinsunn.mydancelife.domain.RichTextSpan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GlobalNoteUseCaseTest {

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
    fun savesAndReloadsRichTextWithPlainShadow() = runBlocking {
        database.videoDao().insert(sampleVideo())
        var now = 1_000L
        val useCase = GlobalNoteUseCase(
            dao = database.globalNoteDao(),
            now = { now }
        )
        val model = RichTextModel(
            text = "这场输在音乐性",
            spans = listOf(RichTextSpan(0, 7, bold = true, size = RichTextSize.LARGE))
        )

        useCase.save(videoId = 1, model = model)
        val loaded = useCase.load(videoId = 1)

        assertEquals("这场输在音乐性", loaded.text)
        assertTrue(loaded.spans.any { it.bold && it.size == RichTextSize.LARGE })
        val entity = database.globalNoteDao().getForVideo(1)
        assertEquals("这场输在音乐性", entity?.contentPlain)
        now = 2_000L
        useCase.save(videoId = 1, model = model.copy(text = "新总结"))
        assertEquals(1, database.openHelper.writableDatabase
            .query("SELECT COUNT(*) FROM global_notes")
            .use { it.moveToFirst(); it.getInt(0) })
        assertEquals("新总结", useCase.load(1).text)
    }

    @Test
    fun rejectsOverlongGlobalNote() = runBlocking {
        database.videoDao().insert(sampleVideo())
        val useCase = GlobalNoteUseCase(dao = database.globalNoteDao())

        useCase.save(videoId = 1, model = RichTextModel("x".repeat(10_001), emptyList()))

        assertNull(database.globalNoteDao().getForVideo(1))
    }

    @Test
    fun concurrentSavesLeaveSingleGlobalNote() = runBlocking {
        database.videoDao().insert(sampleVideo())
        val useCase = GlobalNoteUseCase(dao = database.globalNoteDao())

        coroutineScope {
            repeat(20) { index ->
                launch(Dispatchers.Default) {
                    useCase.save(1, RichTextModel("note-$index", emptyList()))
                }
            }
        }

        val count = database.openHelper.writableDatabase
            .query("SELECT COUNT(*) FROM global_notes WHERE videoId = 1")
            .use { cursor ->
                cursor.moveToFirst()
                cursor.getInt(0)
            }
        assertEquals(1, count)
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
