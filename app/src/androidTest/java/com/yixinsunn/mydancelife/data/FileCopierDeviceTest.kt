package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FileCopierDeviceTest {

    @Test
    fun copiesFiveHundredMegabyteFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val workDir = File(context.cacheDir, "copy-500mb").apply {
            deleteRecursively()
            mkdirs()
        }
        val source = File(workDir, "source.bin")
        val targetDirectory = File(workDir, "videos").apply { mkdirs() }

        try {
            FileOutputStream(source).use { output ->
                val buffer = ByteArray(8 * 1024 * 1024)
                repeat(62) { output.write(buffer) }
                output.write(ByteArray(4 * 1024 * 1024))
            }

            val result = FileCopier.copy(source, targetDirectory, "copied.bin")

            assertTrue(result is FileCopier.Result.Success)
            val copied = (result as FileCopier.Result.Success).file
            assertEquals(500L * 1024 * 1024, copied.length())
        } finally {
            workDir.deleteRecursively()
        }
    }
}
