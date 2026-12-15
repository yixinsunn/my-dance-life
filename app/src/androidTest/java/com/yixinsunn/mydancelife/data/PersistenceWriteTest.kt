package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceWriteTest {

    @Test
    fun writesVideoAndReadsItBackAfterDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "persistence-write-test.db"
        context.deleteDatabase(databaseName)
        val firstOpen = DatabaseFactory.create(context, databaseName)
        firstOpen.videoDao().insert(
            VideoEntity(
                id = 999001L,
                storedName = "persistence-check.mp4",
                originalName = "persistence-check.mp4",
                durationMs = 1000,
                sizeBytes = 1,
                mimeType = "video/avc",
                codec = "video/avc",
                frameRate = 30.0,
                frameRateMode = "CFR",
                takenAt = 1,
                importedAt = 1,
                thumbPath = null
            )
        )
        firstOpen.close()

        val secondOpen = DatabaseFactory.create(context, databaseName)
        val stored = secondOpen.videoDao().getById(999001L)
        secondOpen.close()
        context.deleteDatabase(databaseName)

        assertEquals("persistence-check.mp4", stored?.storedName)
    }
}
