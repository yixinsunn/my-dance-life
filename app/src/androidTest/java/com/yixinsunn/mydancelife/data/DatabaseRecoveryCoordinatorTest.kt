package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.DatabaseRecoveryCoordinator
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseRecoveryCoordinatorTest {

    @Test
    fun recoveryDeletesCorruptFileThenRestoresIntoFreshDatabase() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sourceName = "coord-source.db"
        context.deleteDatabase(sourceName)
        val sourceDb = DatabaseFactory.create(context, sourceName)
        sourceDb.videoDao().insert(
            VideoEntity(
                storedName = "restored.mp4",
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
        val snapshot = MetadataSnapshotFactory.build(sourceDb, exportedAt = 1_000L)
        sourceDb.close()
        val backupDirectory = File(context.cacheDir, "coord-backup").apply { mkdirs() }
        MetadataExporter.export(snapshot, backupDirectory)

        val corrupt = File(context.cacheDir, "coord-corrupt.db").apply {
            writeText("this is not a sqlite database")
        }
        assertFalse(IntegrityChecker.check(corrupt))

        val freshName = "coord-fresh.db"
        context.deleteDatabase(freshName)
        lateinit var freshDb: AppDatabase
        val coordinator = DatabaseRecoveryCoordinator(
            deleteCorruptDatabase = { corrupt.delete() },
            openFreshDatabase = {
                DatabaseFactory.create(context, freshName).also { freshDb = it }
            },
            backupDirectory = backupDirectory
        )

        val result = coordinator.recover()

        assertTrue(result is RestoreResult.Success)
        assertFalse(corrupt.exists())
        assertEquals("battle.mp4", freshDb.videoDao().getAll().first().originalName)
        freshDb.close()
        context.deleteDatabase(sourceName)
        context.deleteDatabase(freshName)
        Unit
    }

    @Test
    fun recoveryDoesNotDeleteCorruptFileWhenNoBackupCanBeDecoded() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val corrupt = File(context.cacheDir, "coord-corrupt-no-backup.db").apply {
            writeText("this is not a sqlite database")
        }
        val backupDirectory = File(context.cacheDir, "coord-no-backup").apply { mkdirs() }
        File(backupDirectory, "metadata-1000.json").writeText("{corrupt")
        var deleted = false
        val coordinator = DatabaseRecoveryCoordinator(
            deleteCorruptDatabase = {
                deleted = true
                corrupt.delete()
            },
            openFreshDatabase = {
                error("不应在无可恢复备份时打开新数据库")
            },
            backupDirectory = backupDirectory
        )

        val result = coordinator.recover()

        assertTrue(result is RestoreResult.NoBackup)
        assertFalse(deleted)
        assertTrue(corrupt.exists())
        corrupt.delete()
        Unit
    }
}
