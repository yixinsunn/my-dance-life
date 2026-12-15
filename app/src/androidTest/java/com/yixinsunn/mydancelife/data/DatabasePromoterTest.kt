package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabasePromoterTest {

    @Test
    fun promotesFreshDatabaseAndRemovesStaleSidecars() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val targetName = "promoter-target.db"
        context.deleteDatabase(targetName)
        val target = context.getDatabasePath(targetName)
        target.writeText("corrupt")
        val staleSidecars = listOf("-wal", "-shm", "-journal").map { suffix ->
            File(target.path + suffix).apply { writeText("stale") }
        }

        val candidateName = "promoter-candidate.db"
        context.deleteDatabase(candidateName)
        val candidateDb = DatabaseFactory.create(
            context,
            candidateName,
            RoomDatabase.JournalMode.TRUNCATE
        )
        candidateDb.videoDao().insert(
            VideoEntity(
                storedName = "fresh.mp4",
                originalName = "fresh.mp4",
                durationMs = 1_000,
                sizeBytes = 1024,
                mimeType = "video/mp4",
                codec = "video/avc",
                frameRate = 30.0,
                frameRateMode = "CFR",
                takenAt = 1,
                importedAt = 1,
                thumbPath = null
            )
        )
        candidateDb.close()
        val candidate = context.getDatabasePath(candidateName)

        DatabasePromoter.promote(candidate, target)

        assertFalse(candidate.exists())
        staleSidecars.forEach { assertFalse(it.exists()) }
        assertTrue(IntegrityChecker.check(target))
        val reopened = DatabaseFactory.create(context, targetName)
        try {
            assertTrue(reopened.videoDao().getAll().any { it.originalName == "fresh.mp4" })
        } finally {
            reopened.close()
            context.deleteDatabase(targetName)
        }
        Unit
    }

    @Test
    fun failedPromotionKeepsExistingTargetIntact() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val target = File(context.cacheDir, "promoter-missing-candidate-target.db").apply {
            writeText("corrupt")
        }
        val sidecar = File(target.path + "-wal").apply { writeText("stale") }
        val missingCandidate = File(context.cacheDir, "promoter-missing-candidate.db")

        assertThrows(IllegalStateException::class.java) {
            DatabasePromoter.promote(missingCandidate, target)
        }

        assertTrue(target.exists())
        assertTrue(sidecar.exists())
        target.delete()
        sidecar.delete()
    }
}
