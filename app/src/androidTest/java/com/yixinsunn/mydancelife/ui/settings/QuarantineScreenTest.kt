package com.yixinsunn.mydancelife.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class QuarantineScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsQuarantinedFileNames() {
        composeRule.setContent {
            QuarantineScreen(
                entries = listOf("videos/orphan.mp4", "thumbnails/orphan.jpg"),
                onClear = {},
                onBack = {}
            )
        }

        composeRule.onNodeWithText("videos/orphan.mp4").assertIsDisplayed()
        composeRule.onNodeWithText("thumbnails/orphan.jpg").assertIsDisplayed()
    }

    @Test
    fun clearRequiresConfirmation() {
        var cleared = false
        composeRule.setContent {
            QuarantineScreen(
                entries = listOf("videos/orphan.mp4"),
                onClear = { cleared = true },
                onBack = {}
            )
        }

        composeRule.onNodeWithText("清空隔离区").performClick()
        composeRule.onNodeWithText("确认清除").performClick()

        assertTrue(cleared)
    }

    @Test
    fun emptyStateIsShown() {
        composeRule.setContent {
            QuarantineScreen(entries = emptyList(), onClear = {}, onBack = {})
        }

        composeRule.onNodeWithText("隔离区为空").assertIsDisplayed()
    }
}
