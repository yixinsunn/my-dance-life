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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NotesSearchScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersResultsAndReportsClicks() {
        var clickedId = 0L
        composeRule.setContent {
            NotesSearchScreen(
                query = "XX杯",
                onQueryChange = {},
                results = listOf(
                    FreeNote(7, RichTextModel("12/10 XX杯 32强", emptyList()), 1_000)
                ),
                onNoteClick = { clickedId = it },
                onBack = {}
            )
        }

        composeRule.onNodeWithText("12/10 XX杯 32强").assertIsDisplayed()
        composeRule.onNodeWithText("12/10 XX杯 32强").performClick()

        assertEquals(7L, clickedId)
    }

    @Test
    fun queryInputReportsChanges() {
        var query = ""
        composeRule.setContent {
            NotesSearchScreen(
                query = query,
                onQueryChange = { query = it },
                results = null,
                onNoteClick = {},
                onBack = {}
            )
        }

        composeRule.onNodeWithTag("notes-search-input").performTextInput("XX杯")

        assertTrue(query == "XX杯")
    }
}
