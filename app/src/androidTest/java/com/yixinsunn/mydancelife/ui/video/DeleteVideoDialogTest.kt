package com.yixinsunn.mydancelife.ui.video

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DeleteVideoDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun confirmReportsDeletion() {
        var confirmed = false
        composeRule.setContent {
            DeleteVideoDialog(videoName = "battle.mp4", onConfirm = { confirmed = true }, onCancel = {})
        }

        composeRule.onNodeWithText("删除").performClick()

        assertTrue(confirmed)
    }

    @Test
    fun cancelReportsCancellation() {
        var cancelled = false
        composeRule.setContent {
            DeleteVideoDialog(videoName = "battle.mp4", onConfirm = {}, onCancel = { cancelled = true })
        }

        composeRule.onNodeWithText("取消").performClick()

        assertTrue(cancelled)
    }
}
