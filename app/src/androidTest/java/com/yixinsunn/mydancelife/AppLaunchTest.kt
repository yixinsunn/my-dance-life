package com.yixinsunn.mydancelife

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesAndShowsReadyState() {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("全部视频").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("全部视频").assertIsDisplayed()
    }
}
