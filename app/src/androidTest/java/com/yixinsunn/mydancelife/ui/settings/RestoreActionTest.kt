package com.yixinsunn.mydancelife.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yixinsunn.mydancelife.domain.RestoreAvailability
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RestoreActionTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hidesActionWhenUnavailable() {
        composeRule.setContent {
            RestoreAction(
                availability = RestoreAvailability.Unavailable.NormalState,
                onRestore = {}
            )
        }

        composeRule.onNodeWithText("恢复元数据").assertDoesNotExist()
    }

    @Test
    fun confirmRequiresDialogInteraction() {
        var restored = false
        composeRule.setContent {
            RestoreAction(
                availability = RestoreAvailability.Available.DatabaseEmpty,
                onRestore = { restored = true }
            )
        }

        composeRule.onNodeWithText("恢复元数据").performClick()
        composeRule.onNodeWithText("确认恢复").assertIsDisplayed()
        composeRule.onNodeWithText("确认恢复").performClick()

        assertTrue(restored)
    }
}
