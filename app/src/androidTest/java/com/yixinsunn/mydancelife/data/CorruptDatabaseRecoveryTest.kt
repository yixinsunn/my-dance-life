package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.RestoreAvailability
import com.yixinsunn.mydancelife.domain.RestoreGate
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CorruptDatabaseRecoveryTest {

    @Test
    fun corruptDatabaseIsDetectedThenMetadataRestoresIntoFreshDatabase() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sourceDbName = "recovery-source.db"
        context.deleteDatabase(sourceDbName)
        val sourceDb = DatabaseFactory.create(context, sourceDbName)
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
        val backupDirectory = File(context.cacheDir, "recovery-backup").apply { mkdirs() }
        MetadataExporter.export(snapshot, backupDirectory)

        val corruptFile = File(context.cacheDir, "recovery-corrupt.db").apply {
            writeText("not a sqlite database")
        }
        assertFalse(IntegrityChecker.check(corruptFile))
        assertEquals(
            RestoreAvailability.Available.DatabaseCorrupt,
            RestoreGate.evaluate(databaseHealthy = false, hasAnyContent = false, hasBackup = true)
        )

        val freshDbName = "recovery-fresh.db"
        context.deleteDatabase(freshDbName)
        val freshDb = DatabaseFactory.create(context, freshDbName)
        val result = MetadataRestorer.restore(backupDirectory, RoomRestoreVideoStore(freshDb))

        assertTrue(result is RestoreResult.Success)
        assertEquals("battle.mp4", freshDb.videoDao().getAll().first().originalName)
        freshDb.close()
        context.deleteDatabase(sourceDbName)
        context.deleteDatabase(freshDbName)
        Unit
    }
}
