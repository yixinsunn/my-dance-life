package com.yixinsunn.mydancelife.ui.tags

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.domain.TagUseCase
import com.yixinsunn.mydancelife.waitForText
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class TagManagementRouteTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsFeedbackWhenCreatingDuplicateTag() {
        val app = ApplicationProvider.getApplicationContext<App>()
        val tagName = "duplicate-${System.nanoTime()}"
        runBlocking { TagUseCase(app.database.tagDao()).create(tagName) }

        composeRule.setContent {
            TagManagementRoute()
        }

        composeRule.waitForText("标签管理")
        composeRule.onNodeWithTag("tag-name-input").performTextInput(tagName)
        composeRule.onNodeWithText("新建标签").performClick()
        composeRule.waitForText("标签已存在")

        composeRule.onNodeWithText("标签已存在").assertIsDisplayed()
    }
}
