package com.yixinsunn.mydancelife.ui.plans

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.yixinsunn.mydancelife.domain.Plan
import com.yixinsunn.mydancelife.domain.PlanPriority
import com.yixinsunn.mydancelife.domain.PlanStatus
import com.yixinsunn.mydancelife.domain.RichTextModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PlanScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val planA = Plan(1, "每天 30 分钟律动", RichTextModel("", emptyList()), PlanPriority.HIGH, PlanStatus.TODO, 0.0, null)
    private val planB = Plan(2, "周六 battle 练习", RichTextModel("", emptyList()), PlanPriority.MEDIUM, PlanStatus.DOING, 1.0, null)

    @Test
    fun rendersPlansWithPriorityAndStatus() {
        composeRule.setContent {
            PlanScreen(
                plans = listOf(planA, planB),
                onCreate = {},
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, _ -> },
                onReorder = {},
                onDelete = {}
            )
        }

        composeRule.onNodeWithText("每天 30 分钟律动").assertIsDisplayed()
        composeRule.onNodeWithText("高").assertIsDisplayed()
        composeRule.onNodeWithText("待办").assertIsDisplayed()
        composeRule.onNodeWithText("进行中").assertIsDisplayed()
    }

    @Test
    fun createPlanDialogReportsTitle() {
        var createdTitle = ""
        composeRule.setContent {
            PlanScreen(
                plans = emptyList(),
                onCreate = { createdTitle = it },
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, _ -> },
                onReorder = {},
                onDelete = {}
            )
        }

        composeRule.onNodeWithText("新建计划").performClick()
        composeRule.onNodeWithTag("plan-title-input").performTextInput("每天 30 分钟律动")
        composeRule.onNodeWithText("保存").performClick()

        assertEquals("每天 30 分钟律动", createdTitle)
    }

    @Test
    fun markDoneReportsStatusChange() {
        var changedId = 0L
        var changedStatus: PlanStatus? = null
        composeRule.setContent {
            PlanScreen(
                plans = listOf(planA),
                onCreate = {},
                onPriorityChange = { _, _ -> },
                onStatusChange = { id, status ->
                    changedId = id
                    changedStatus = status
                },
                onReorder = {},
                onDelete = {}
            )
        }

        composeRule.onNodeWithText("标记完成").performClick()

        assertEquals(1L, changedId)
        assertEquals(PlanStatus.DONE, changedStatus)
    }

    @Test
    fun draggingHandleUpReportsReorderedIds() {
        var reordered: List<Long>? = null
        composeRule.setContent {
            PlanScreen(
                plans = listOf(planA, planB),
                onCreate = {},
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, _ -> },
                onReorder = { reordered = it },
                onDelete = {}
            )
        }

        composeRule.onNodeWithTag("drag-handle-2").performTouchInput {
            swipeUp(startY = centerY, endY = centerY - 300f, durationMillis = 200)
        }

        assertEquals(listOf(2L, 1L), reordered)
    }
}
