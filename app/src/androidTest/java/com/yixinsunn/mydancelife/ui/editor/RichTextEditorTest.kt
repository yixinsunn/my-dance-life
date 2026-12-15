package com.yixinsunn.mydancelife.ui.editor

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.yixinsunn.mydancelife.domain.RichTextModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RichTextEditorTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun applyingBoldWithoutSelectionStylesWholeText() {
        var latest: RichTextModel? = null
        composeRule.setContent {
            RichTextEditor(
                initialModel = RichTextModel(text = "音乐性炸", spans = emptyList()),
                onModelChange = { latest = it }
            )
        }

        composeRule.onNodeWithText("加粗").performClick()

        assertTrue(latest?.spans?.any { it.bold && it.start == 0 && it.end == 4 } == true)
    }

    @Test
    fun exposesClosedStyleToolbar() {
        composeRule.setContent {
            RichTextEditor(
                initialModel = RichTextModel(text = "", spans = emptyList()),
                onModelChange = {}
            )
        }

        composeRule.onNodeWithText("加粗").assertExists()
        composeRule.onNodeWithText("小").assertExists()
        composeRule.onNodeWithText("标准").assertExists()
        composeRule.onNodeWithText("大").assertExists()
    }

    @Test
    fun rejectsContentOverRichNoteLimitAndShowsCounter() {
        var latest: RichTextModel? = null
        composeRule.setContent {
            RichTextEditor(
                initialModel = RichTextModel(text = "", spans = emptyList()),
                onModelChange = { latest = it }
            )
        }

        composeRule.onNodeWithTag("rich-text-input").performTextReplacement("x".repeat(10_001))

        composeRule.onNodeWithText("0/10000").assertExists()
        assertTrue((latest?.text?.length ?: 0) <= 10_000)
    }
}
