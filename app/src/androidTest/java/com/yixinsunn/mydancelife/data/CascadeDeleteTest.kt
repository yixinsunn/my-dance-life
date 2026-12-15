package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.DeleteVideoUseCase
import com.yixinsunn.mydancelife.domain.DeleteVideoResult
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CascadeDeleteTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun deletingVideoCascadesRelatedRowsButKeepsFreeNotesAndAlbums() = runBlocking {
        val dao = database.videoDao()
        val videoId = dao.insert(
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
        val sqlite = database.openHelper.writableDatabase
        sqlite.execSQL("INSERT INTO tags (id, name, createdAt) VALUES (10, 'popping', 1)")
        sqlite.execSQL("INSERT INTO video_tags (videoId, tagId) VALUES ($videoId, 10)")
        sqlite.execSQL("INSERT INTO albums (id, name, parentId, sortOrder) VALUES (20, '决赛', NULL, 0)")
        sqlite.execSQL("INSERT INTO video_albums (videoId, albumId) VALUES ($videoId, 20)")
        sqlite.execSQL(
            "INSERT INTO timeline_notes (videoId, positionMs, content, createdAt, updatedAt) " +
                "VALUES ($videoId, 39000, '没接住', 1, 1)"
        )
        sqlite.execSQL(
            "INSERT INTO global_notes (videoId, content, contentPlain, updatedAt) " +
                "VALUES ($videoId, '<b>总结</b>', '总结', 1)"
        )
        sqlite.execSQL(
            "INSERT INTO free_notes (id, content, contentPlain, createdAt, updatedAt) " +
                "VALUES (30, '自由笔记', '自由笔记', 1, 1)"
        )

        val result = DeleteVideoUseCase(
            findVideo = { dao.getById(it) },
            deleteRow = { dao.deleteById(it) },
            videoFile = { File(context.cacheDir, "missing.mp4") },
            quarantineDirectory = File(context.cacheDir, "quarantine")
        ).delete(videoId)

        assertEquals(DeleteVideoResult.Deleted, result)
        assertEquals(0, count("video_tags"))
        assertEquals(0, count("video_albums"))
        assertEquals(0, count("timeline_notes"))
        assertEquals(0, count("global_notes"))
        assertEquals(1, count("tags"))
        assertEquals(1, count("albums"))
        assertEquals(1, count("free_notes"))
    }

    private fun count(table: String): Int =
        database.openHelper.writableDatabase
            .query("SELECT COUNT(*) FROM $table")
            .use { cursor ->
                cursor.moveToFirst()
                cursor.getInt(0)
            }
}
