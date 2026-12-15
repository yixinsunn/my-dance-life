package com.yixinsunn.mydancelife.ui.notes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.yixinsunn.mydancelife.domain.FreeNote
import com.yixinsunn.mydancelife.domain.Plan
import com.yixinsunn.mydancelife.domain.PlanPriority
import com.yixinsunn.mydancelife.domain.PlanStatus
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

    @Test
    fun rendersPlanResultsAndReportsPlanClick() {
        var clickedPlanId = 0L
        composeRule.setContent {
            NotesSearchScreen(
                query = "律动",
                onQueryChange = {},
                results = emptyList(),
                onNoteClick = {},
                onBack = {},
                planResults = listOf(
                    Plan(
                        id = 9,
                        title = "每天 30 分钟律动",
                        detail = RichTextModel("", emptyList()),
                        priority = PlanPriority.HIGH,
                        status = PlanStatus.TODO,
                        sortOrder = 0.0,
                        completedAt = null
                    )
                ),
                onPlanClick = { clickedPlanId = it }
            )
        }

        composeRule.onNodeWithText("每天 30 分钟律动").performClick()

        assertEquals(9L, clickedPlanId)
    }

    @Test
    fun longSearchResultsCanScrollToLastNote() {
        val notes = (1..30).map { index ->
            FreeNote(
                id = index.toLong(),
                model = RichTextModel("note-$index", emptyList()),
                updatedAt = index.toLong()
            )
        }
        composeRule.setContent {
            NotesSearchScreen(
                query = "note",
                onQueryChange = {},
                results = notes,
                onNoteClick = {},
                onBack = {}
            )
        }

        composeRule.onNodeWithTag("notes-search-results")
            .performScrollToNode(hasText("note-30"))
        composeRule.onNodeWithText("note-30").assertIsDisplayed()
    }
}
