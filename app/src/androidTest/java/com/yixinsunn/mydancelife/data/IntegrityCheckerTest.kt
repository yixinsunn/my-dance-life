package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IntegrityCheckerTest {

    @Test
    fun healthyDatabasePassesIntegrityCheck() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("integrity-good.db")
        val database = DatabaseFactory.create(context, "integrity-good.db")
        database.openHelper.writableDatabase
        database.close()

        val result = IntegrityChecker.check(context.getDatabasePath("integrity-good.db"))

        assertTrue(result)
    }

    @Test
    fun corruptFileFailsIntegrityCheck() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val corruptFile = File(context.cacheDir, "corrupt.db").apply {
            writeText("this is not a sqlite database")
        }

        val result = IntegrityChecker.check(corruptFile)

        assertFalse(result)
    }
}
