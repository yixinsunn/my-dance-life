package com.yixinsunn.mydancelife.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yixinsunn.mydancelife.domain.RestoreAvailability
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun opensQuarantineWithFileCount() {
        var opened = false
        composeRule.setContent {
            SettingsScreen(
                quarantineCount = 2,
                restoreAvailability = RestoreAvailability.Unavailable.NormalState,
                onOpenQuarantine = { opened = true },
                onRestoreMetadata = {},
                onBack = {}
            )
        }

        composeRule.onNodeWithText("隔离区（2 个文件）").performClick()

        assertTrue(opened)
    }

    @Test
    fun restoreEntryOnlyVisibleWhenAvailable() {
        composeRule.setContent {
            SettingsScreen(
                quarantineCount = 0,
                restoreAvailability = RestoreAvailability.Available.DatabaseEmpty,
                onOpenQuarantine = {},
                onRestoreMetadata = {},
                onBack = {}
            )
        }

        composeRule.onNodeWithText("恢复元数据").assertIsDisplayed()
    }

    @Test
    fun opensTagManagement() {
        var opened = false
        composeRule.setContent {
            SettingsScreen(
                quarantineCount = 0,
                restoreAvailability = RestoreAvailability.Unavailable.NormalState,
                onOpenQuarantine = {},
                onOpenTagManagement = { opened = true },
                onRestoreMetadata = {},
                onBack = {}
            )
        }

        composeRule.onNodeWithText("标签管理").performClick()

        assertTrue(opened)
    }
}
