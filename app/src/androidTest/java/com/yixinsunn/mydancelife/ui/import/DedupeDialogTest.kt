package com.yixinsunn.mydancelife.ui.import

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DedupeDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun skipButtonReportsSkipDecision() {
        var skipped = false
        composeRule.setContent {
            DedupeDialog(
                originalName = "battle.mp4",
                onSkip = { skipped = true },
                onImportAnyway = {}
            )
        }

        composeRule.onNodeWithText("跳过").performClick()

        assertTrue(skipped)
    }

    @Test
    fun importAnywayButtonReportsImportDecision() {
        var importedAnyway = false
        composeRule.setContent {
            DedupeDialog(
                originalName = "battle.mp4",
                onSkip = {},
                onImportAnyway = { importedAnyway = true }
            )
        }

        composeRule.onNodeWithText("仍导入").performClick()

        assertTrue(importedAnyway)
    }
}
