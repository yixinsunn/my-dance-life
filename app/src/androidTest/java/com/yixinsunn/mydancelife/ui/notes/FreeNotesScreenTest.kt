package com.yixinsunn.mydancelife.ui.notes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.yixinsunn.mydancelife.domain.FreeNote
import com.yixinsunn.mydancelife.domain.RichTextModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FreeNotesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsEmptyState() {
        composeRule.setContent {
            FreeNotesScreen(
                notes = emptyList(),
                onCreate = {},
                onUpdate = { _, _ -> },
                onDelete = {}
            )
        }

        composeRule.onNodeWithText("还没有笔记").assertIsDisplayed()
    }

    @Test
    fun rendersNotePreview() {
        composeRule.setContent {
            FreeNotesScreen(
                notes = listOf(
                    FreeNote(1, RichTextModel("12/10 XX杯 32强", emptyList()), 1_000)
                ),
                onCreate = {},
                onUpdate = { _, _ -> },
                onDelete = {}
            )
        }

        composeRule.onNodeWithText("12/10 XX杯 32强").assertIsDisplayed()
    }

    @Test
    fun createDialogReportsRichTextModel() {
        var createdText = ""
        composeRule.setContent {
            FreeNotesScreen(
                notes = emptyList(),
                onCreate = { model -> createdText = model.text },
                onUpdate = { _, _ -> },
                onDelete = {}
            )
        }

        composeRule.onNodeWithText("新建笔记").performClick()
        composeRule.onNodeWithTag("rich-text-input").performTextInput("新的想法")
        composeRule.onNodeWithText("保存").performClick()

        assertEquals("新的想法", createdText)
    }
}
