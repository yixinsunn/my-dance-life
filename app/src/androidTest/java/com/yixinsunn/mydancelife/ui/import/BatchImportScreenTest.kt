package com.yixinsunn.mydancelife.ui.import

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yixinsunn.mydancelife.domain.BatchFailure
import com.yixinsunn.mydancelife.domain.BatchUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BatchImportScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsCurrentProgressAndFileName() {
        composeRule.setContent {
            BatchImportScreen(
                state = BatchUiState(
                    total = 5,
                    currentIndex = 2,
                    currentName = "battle.mp4",
                    successCount = 1,
                    failures = emptyList(),
                    finished = false
                ),
                onCancel = {},
                onDone = {}
            )
        }

        composeRule.onNodeWithText("正在导入 2/5").assertIsDisplayed()
        composeRule.onNodeWithText("battle.mp4").assertIsDisplayed()
    }

    @Test
    fun showsFinishedSummaryWithFailures() {
        var done = false
        composeRule.setContent {
            BatchImportScreen(
                state = BatchUiState(
                    total = 2,
                    currentIndex = 2,
                    currentName = null,
                    successCount = 1,
                    failures = listOf(BatchFailure("broken.mp4", "格式不支持")),
                    finished = true
                ),
                onCancel = {},
                onDone = { done = true }
            )
        }

        composeRule.onNodeWithText("导入完成").assertIsDisplayed()
        composeRule.onNodeWithText("成功 1 · 失败 1").assertIsDisplayed()
        composeRule.onNodeWithText("broken.mp4：格式不支持").assertIsDisplayed()
        composeRule.onNodeWithText("完成").performClick()
        assertTrue(done)
    }

    @Test
    fun cancelButtonReportsCancellation() {
        var cancelled = false
        composeRule.setContent {
            BatchImportScreen(
                state = BatchUiState(
                    total = 3,
                    currentIndex = 1,
                    currentName = "a.mp4",
                    successCount = 0,
                    failures = emptyList(),
                    finished = false
                ),
                onCancel = { cancelled = true },
                onDone = {}
            )
        }

        composeRule.onNodeWithText("取消").performClick()

        assertTrue(cancelled)
    }
}
