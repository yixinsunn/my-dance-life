package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FullExportRestoreTest {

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
    fun exportsAndRestoresAllNineTables() = runBlocking {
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
        sqlite.execSQL(
            "INSERT INTO plans (id, title, detail, detailPlain, priority, status, sortOrder, completedAt) " +
                "VALUES (40, '每天 30 分钟律动', '', '', 'HIGH', 'TODO', 0.0, NULL)"
        )

        val snapshot = MetadataSnapshotFactory.build(database, exportedAt = 1_000L)
        assertEquals(1, snapshot.tags.size)
        assertEquals(1, snapshot.albums.size)
        assertEquals(1, snapshot.timelineNotes.size)
        assertEquals(1, snapshot.globalNotes.size)
        assertEquals(1, snapshot.freeNotes.size)
        assertEquals(1, snapshot.plans.size)

        val backupDir = File(ApplicationProvider.getApplicationContext<android.content.Context>().cacheDir, "full-backup")
        assertTrue(MetadataExporter.export(snapshot, backupDir) != null)

        RoomRestoreVideoStore(database).restoreFull(snapshot)

        assertEquals("battle.mp4", database.videoDao().getAll().first().originalName)
        assertEquals(1, count("tags"))
        assertEquals(1, count("video_tags"))
        assertEquals(1, count("albums"))
        assertEquals(1, count("video_albums"))
        assertEquals(1, count("timeline_notes"))
        assertEquals(1, count("global_notes"))
        assertEquals(1, count("free_notes"))
        assertEquals("每天 30 分钟律动", database.planDao().getAll().first().title)
    }

    @Test
    fun restoresNestedAlbumsRegardlessOfParentOrder() = runBlocking {
        val snapshot = MetadataSnapshot(
            schemaVersion = 3,
            exportedAt = 1_000L,
            albums = listOf(
                AlbumExport(id = 22, name = "子相簿", parentId = 21, sortOrder = 0),
                AlbumExport(id = 21, name = "根相簿", parentId = null, sortOrder = 0)
            )
        )

        RoomRestoreVideoStore(database).restoreFull(snapshot)

        val albums = database.albumDao().getAll()
        assertEquals(2, albums.size)
        assertEquals(21L, albums.first { it.id == 22L }.parentId)
    }

    private fun count(table: String): Int =
        database.openHelper.writableDatabase
            .query("SELECT COUNT(*) FROM $table")
            .use { it.moveToFirst(); it.getInt(0) }
}
