package com.yixinsunn.mydancelife.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.DatabaseRecoveryCoordinator
import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseRecoveryCoordinatorTest {

    @Test
    fun recoveryReplacesCorruptFileWithRestoredDatabase() = runBlocking {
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
        val coordinator = DatabaseRecoveryCoordinator(
            openFreshDatabase = {
                DatabaseFactory.create(context, freshName)
            },
            backupDirectory = backupDirectory,
            closeFreshDatabase = { it.close() },
            cleanupFreshDatabase = { context.deleteDatabase(freshName) },
            promoteFreshDatabase = {
                DatabasePromoter.promote(context.getDatabasePath(freshName), corrupt)
            }
        )

        val result = coordinator.recover()

        assertTrue(result is RestoreResult.Success)
        assertTrue(IntegrityChecker.check(corrupt))
        assertFalse(context.getDatabasePath(freshName).exists())
        SQLiteDatabase.openDatabase(
            corrupt.path,
            null,
            SQLiteDatabase.OPEN_READONLY
        ).use { database ->
            database.rawQuery("SELECT originalName FROM videos", null).use { cursor ->
                cursor.moveToFirst()
                assertEquals("battle.mp4", cursor.getString(0))
            }
        }
        context.deleteDatabase(sourceName)
        context.deleteDatabase(freshName)
        corrupt.delete()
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
        val coordinator = DatabaseRecoveryCoordinator(
            openFreshDatabase = {
                error("不应在无可恢复备份时打开新数据库")
            },
            backupDirectory = backupDirectory
        )

        val result = coordinator.recover()

        assertTrue(result is RestoreResult.NoBackup)
        assertTrue(corrupt.exists())
        corrupt.delete()
        Unit
    }

    @Test
    fun restoreWriteFailureLeavesCorruptDatabaseUntouched() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val corrupt = File(context.cacheDir, "coord-corrupt-write-fail.db").apply {
            writeText("this is not a sqlite database")
        }
        val backupDirectory = File(context.cacheDir, "coord-invalid-relations").apply { mkdirs() }
        val invalidSnapshot = MetadataSnapshot(
            schemaVersion = 3,
            exportedAt = 1_000L,
            timelineNotes = listOf(
                TimelineNoteExport(
                    id = 1,
                    videoId = 999,
                    positionMs = 1_000,
                    content = "orphan note",
                    createdAt = 1,
                    updatedAt = 1
                )
            )
        )
        File(backupDirectory, "metadata-1000.json").writeText(
            Json.encodeToString(MetadataSnapshot.serializer(), invalidSnapshot)
        )
        val candidateName = "coord-candidate.db"
        context.deleteDatabase(candidateName)
        val candidate = DatabaseFactory.create(context, candidateName)
        val coordinator = DatabaseRecoveryCoordinator(
            openFreshDatabase = { candidate },
            backupDirectory = backupDirectory,
            closeFreshDatabase = { it.close() },
            cleanupFreshDatabase = { context.deleteDatabase(candidateName) }
        )

        val result = coordinator.recover()

        assertTrue(result is RestoreResult.Failure)
        assertTrue(corrupt.exists())
        corrupt.delete()
        Unit
    }

    @Test
    fun promotionFailureLeavesCorruptDatabaseAndRecoveredCandidateUntouched() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val corrupt = File(context.cacheDir, "coord-corrupt-promotion-fail.db").apply {
            writeText("this is not a sqlite database")
        }
        val backupDirectory = File(context.cacheDir, "coord-promotion-fail-backup").apply {
            mkdirs()
        }
        val snapshot = MetadataSnapshot(
            schemaVersion = 3,
            exportedAt = 1_000L,
            videos = listOf(
                VideoExport(
                    id = 1,
                    storedName = "restored.mp4",
                    originalName = "battle.mp4",
                    durationMs = 39_000,
                    sizeBytes = 1024,
                    takenAt = 1,
                    importedAt = 1
                )
            )
        )
        File(backupDirectory, "metadata-1000.json").writeText(
            Json.encodeToString(MetadataSnapshot.serializer(), snapshot)
        )
        val candidateName = "coord-promotion-candidate.db"
        context.deleteDatabase(candidateName)
        val candidate = DatabaseFactory.create(context, candidateName)
        var promotionAttempted = false
        val coordinator = DatabaseRecoveryCoordinator(
            openFreshDatabase = { candidate },
            backupDirectory = backupDirectory,
            closeFreshDatabase = { it.close() },
            cleanupFreshDatabase = { context.deleteDatabase(candidateName) },
            promoteFreshDatabase = {
                promotionAttempted = true
                error("simulated promotion failure")
            }
        )

        val result = coordinator.recover()

        assertTrue(result is RestoreResult.Failure)
        assertTrue(promotionAttempted)
        assertTrue(corrupt.exists())
        assertTrue(context.getDatabasePath(candidateName).exists())
        corrupt.delete()
        context.deleteDatabase(candidateName)
        Unit
    }
}
