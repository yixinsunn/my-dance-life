package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceReadTest {

    @Test
    fun readsVideoFromFreshDatabaseInstance() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "persistence-read-test.db"
        context.deleteDatabase(databaseName)
        val database = DatabaseFactory.create(context, databaseName)
        database.videoDao().insert(
            VideoEntity(
                id = 999002L,
                storedName = "persistence-read.mp4",
                originalName = "persistence-read.mp4",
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
        database.close()

        val reopened = DatabaseFactory.create(context, databaseName)
        val stored = reopened.videoDao().getById(999002L)
        reopened.close()
        context.deleteDatabase(databaseName)

        assertEquals("persistence-read.mp4", stored?.storedName)
    }
}
