package com.yixinsunn.mydancelife.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CrashLoggerTest {

    @Test
    fun writesThrowableMessageToLogFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val logDir = File(context.cacheDir, "crash-test").apply {
            deleteRecursively()
            mkdirs()
        }

        val file = CrashLogger.log(RuntimeException("boom-marker"), logDir)

        assertTrue(file != null)
        assertTrue(file!!.readText().contains("boom-marker"))
    }
}
