package com.yixinsunn.mydancelife.ui.settings

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.MainActivity
import com.yixinsunn.mydancelife.waitForText
import java.io.File
import android.os.SystemClock
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RestoreFailureFeedbackTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun invalidBackupShowsFailureFeedbackInsteadOfSilentlyContinuing() {
        val app = ApplicationProvider.getApplicationContext<App>()
        waitUntil(5_000L) { app.databaseHealthy.value != null }
        composeRule.waitForText("全部视频")
        val backupDirectory = File(app.filesDir, "backup").apply { mkdirs() }
        Thread.sleep(500L)
        val heldDirectory = File(app.filesDir, "backup-test-hold-${System.nanoTime()}").apply { mkdirs() }
        val heldFiles = backupDirectory.listFiles()?.filter { it.isFile }.orEmpty()
        heldFiles.forEach { it.renameTo(File(heldDirectory, it.name)) }

        try {
            File(backupDirectory, "metadata-1.json").writeText("{corrupt")
            composeRule.waitForIdle()

            composeRule.onNodeWithText("设置").performClick()
            composeRule.waitForText("恢复元数据")
            composeRule.onNodeWithText("恢复元数据").performClick()
            composeRule.waitForText("确认恢复")
            composeRule.onNodeWithText("确认恢复").performClick()
            composeRule.waitForText("没有可用的元数据备份")
            composeRule.onNodeWithText("没有可用的元数据备份").assertExists()
        } finally {
            backupDirectory.listFiles()?.filter { it.name == "metadata-1.json" }
                ?.forEach { it.renameTo(File(heldDirectory, it.name)) }
            heldFiles.forEach { file ->
                File(heldDirectory, file.name).renameTo(File(backupDirectory, file.name))
            }
        }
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
