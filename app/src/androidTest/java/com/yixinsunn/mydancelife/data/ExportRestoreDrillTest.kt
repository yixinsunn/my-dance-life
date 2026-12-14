package com.yixinsunn.mydancelife.data

import android.content.Context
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
class ExportRestoreDrillTest {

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
    fun exportThenRestoreRebuildsVideoMetadata() = runBlocking {
        val dao = database.videoDao()
        dao.insert(
            VideoEntity(
                storedName = "drill.mp4",
                originalName = "drill.mp4",
                durationMs = 10_000,
                sizeBytes = 1000,
                mimeType = "video/avc",
                codec = "video/avc",
                frameRate = 30.0,
                frameRateMode = "CFR",
                takenAt = 500,
                importedAt = 600,
                thumbPath = "/tmp/thumb.jpg"
            )
        )
        val backupDirectory = File(context.cacheDir, "drill-backup")
        val videos = dao.getAll().map { video ->
            VideoExport(
                id = video.id,
                storedName = video.storedName,
                originalName = video.originalName,
                durationMs = video.durationMs,
                sizeBytes = video.sizeBytes,
                takenAt = video.takenAt,
                importedAt = video.importedAt,
                mimeType = video.mimeType,
                codec = video.codec,
                frameRate = video.frameRate,
                frameRateMode = video.frameRateMode,
                thumbPath = video.thumbPath
            )
        }
        val snapshot = MetadataSnapshot(schemaVersion = 1, exportedAt = 1_000L, videos = videos)
        assertTrue(MetadataExporter.export(snapshot, backupDirectory) != null)

        dao.deleteAll()
        val restoreResult = MetadataRestorer.restore(
            backupDirectory = backupDirectory,
            store = RoomRestoreVideoStore(database)
        )

        assertTrue(restoreResult is RestoreResult.Success)
        assertEquals("drill.mp4", dao.getAll().first().originalName)
        assertEquals("/tmp/thumb.jpg", dao.getAll().first().thumbPath)
    }
}
