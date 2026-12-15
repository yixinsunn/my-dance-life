package com.yixinsunn.mydancelife.ui.tags

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.yixinsunn.mydancelife.domain.Tag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class TagManagementScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersTagsAndCreatesNewTag() {
        var createdName = ""
        composeRule.setContent {
            TagManagementScreen(
                tags = listOf(Tag(1, "popping")),
                onCreate = { createdName = it },
                onRename = { _, _ -> },
                onDelete = {}
            )
        }

        composeRule.onNodeWithText("popping").assertIsDisplayed()
        composeRule.onNodeWithTag("tag-name-input").performTextInput("hiphop")
        composeRule.onNodeWithText("新建标签").performClick()

        assertEquals("hiphop", createdName)
    }

    @Test
    fun deleteReportsTagId() {
        var deletedId = 0L
        composeRule.setContent {
            TagManagementScreen(
                tags = listOf(Tag(7, "决赛")),
                onCreate = {},
                onRename = { _, _ -> },
                onDelete = { deletedId = it }
            )
        }

        composeRule.onNodeWithText("删除").performClick()

        assertEquals(7L, deletedId)
    }

    @Test
    fun overlongTagNameShowsValidationAndCannotBeCreated() {
        var createdName: String? = null
        composeRule.setContent {
            TagManagementScreen(
                tags = emptyList(),
                onCreate = { createdName = it },
                onRename = { _, _ -> },
                onDelete = {}
            )
        }

        composeRule.onNodeWithTag("tag-name-input").performTextInput("x".repeat(101))

        composeRule.onNodeWithText("101/100").assertExists()
        composeRule.onNodeWithText("新建标签").assertIsNotEnabled()
        assertNull(createdName)
    }
}
