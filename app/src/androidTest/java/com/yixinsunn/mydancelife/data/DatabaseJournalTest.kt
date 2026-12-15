package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseJournalTest {

    @Test
    fun roomDatabaseUsesWalJournalMode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("wal-test.db")
        val database = DatabaseFactory.create(context, "wal-test.db")

        val mode = database.openHelper.writableDatabase
            .query("PRAGMA journal_mode")
            .use { cursor ->
                cursor.moveToFirst()
                cursor.getString(0)
            }
        database.close()
        context.deleteDatabase("wal-test.db")

        assertEquals("wal", mode.lowercase())
    }
}
