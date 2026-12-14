package com.yixinsunn.mydancelife

import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppMetadataExportGateTest {

    @Test
    fun requestMetadataExportDoesNothingWhileDatabaseHealthIsUnknown() {
        val app = ApplicationProvider.getApplicationContext<App>()
        val backupDirectory = File(app.filesDir, "backup")
        waitUntil(5_000L) { app.databaseHealthy.value != null }
        waitForStableBackupDirectory(backupDirectory)
        val before = backupDirectory.listFiles()?.map { it.name }?.toSet().orEmpty()
        val previousHealth = app.databaseHealthy.value

        try {
            app.databaseHealthy.value = null
            app.requestMetadataExport()

            val deadline = SystemClock.elapsedRealtime() + 1_000L
            var backupChanged = false
            while (SystemClock.elapsedRealtime() < deadline) {
                val after = backupDirectory.listFiles()?.map { it.name }?.toSet().orEmpty()
                if (after != before) {
                    backupChanged = true
                    break
                }
                Thread.sleep(20L)
            }

            assertFalse("数据库健康状态未知时不应启动元数据导出", backupChanged)
        } finally {
            app.databaseHealthy.value = previousHealth
        }
    }

    private fun waitForStableBackupDirectory(directory: File) {
        var last = directory.listFiles()?.map { it.name }?.toSet().orEmpty()
        val deadline = SystemClock.elapsedRealtime() + 1_000L
        while (SystemClock.elapsedRealtime() < deadline) {
            Thread.sleep(100L)
            val current = directory.listFiles()?.map { it.name }?.toSet().orEmpty()
            if (current == last) return
            last = current
        }
        assertTrue("备份目录未在预期时间内稳定", false)
    }

    private fun waitUntil(timeoutMs: Long, condition: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + timeoutMs
        while (SystemClock.elapsedRealtime() < deadline) {
            if (condition()) return
            Thread.sleep(20L)
        }
        assertTrue("等待条件超时", condition())
    }
}
