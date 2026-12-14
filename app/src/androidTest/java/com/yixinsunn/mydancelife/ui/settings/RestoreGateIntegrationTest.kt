package com.yixinsunn.mydancelife.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.MainActivity
import com.yixinsunn.mydancelife.data.FreeNoteEntity
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class RestoreGateIntegrationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun restoreEntryIsHiddenWhenOnlyNonVideoDataExists() {
        val app = ApplicationProvider.getApplicationContext<App>()
        composeRule.waitForIdle()
        runBlocking {
            app.database.freeNoteDao().insert(
                FreeNoteEntity(
                    content = "只有一条自由笔记",
                    contentPlain = "只有一条自由笔记",
                    createdAt = 1L,
                    updatedAt = 1L
                )
            )
        }
        val backupDirectory = File(app.filesDir, "backup").apply { mkdirs() }
        File(backupDirectory, "metadata-1.json").writeText("{}")
        composeRule.waitForIdle()

        composeRule.onNodeWithText("设置").performClick()
        composeRule.onNodeWithText("恢复元数据").assertDoesNotExist()
        composeRule.onNodeWithText("隔离区（0 个文件）").assertIsDisplayed()
    }
}
