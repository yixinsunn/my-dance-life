package com.yixinsunn.mydancelife.ui.plans

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.yixinsunn.mydancelife.domain.Plan
import com.yixinsunn.mydancelife.domain.PlanPriority
import com.yixinsunn.mydancelife.domain.PlanStatus
import com.yixinsunn.mydancelife.domain.RichTextModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
                onDelete = {},
                onUpdate = { _, _, _ -> }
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
                onDelete = {},
                onUpdate = { _, _, _ -> }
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
                onDelete = {},
                onUpdate = { _, _, _ -> }
            )
        }

        composeRule.onNodeWithText("标记完成").performClick()

        assertEquals(1L, changedId)
        assertEquals(PlanStatus.DONE, changedStatus)
    }

    @Test
    fun startButtonMovesTodoPlanToDoing() {
        var changedStatus: PlanStatus? = null
        composeRule.setContent {
            PlanScreen(
                plans = listOf(planA),
                onCreate = {},
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, status -> changedStatus = status },
                onReorder = {},
                onDelete = {},
                onUpdate = { _, _, _ -> }
            )
        }

        composeRule.onNodeWithText("开始").performClick()

        assertEquals(PlanStatus.DOING, changedStatus)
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
                onDelete = {},
                onUpdate = { _, _, _ -> }
            )
        }

        composeRule.onNodeWithTag("drag-handle-2").performTouchInput {
            swipeUp(startY = centerY, endY = centerY - 300f, durationMillis = 200)
        }

        assertEquals(listOf(2L, 1L), reordered)
    }

    @Test
    fun editDialogReportsUpdatedTitleAndDetail() {
        var updatedId = 0L
        var updatedTitle = ""
        var updatedDetail = ""
        composeRule.setContent {
            PlanScreen(
                plans = listOf(planA),
                onCreate = {},
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, _ -> },
                onReorder = {},
                onDelete = {},
                onUpdate = { id, title, model ->
                    updatedId = id
                    updatedTitle = title
                    updatedDetail = model.text
                }
            )
        }

        composeRule.onNodeWithText("编辑").performClick()
        composeRule.onNodeWithTag("plan-edit-title").performTextReplacement("新标题")
        composeRule.onNodeWithTag("rich-text-input").performTextInput("新详情")
        composeRule.onNodeWithText("保存").performClick()

        assertEquals(1L, updatedId)
        assertEquals("新标题", updatedTitle)
        assertEquals("新详情", updatedDetail)
    }

    @Test
    fun priorityAndStatusTextAreNotSqueezedByActionButtons() {
        composeRule.setContent {
            PlanScreen(
                plans = listOf(planA),
                onCreate = {},
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, _ -> },
                onReorder = {},
                onDelete = {},
                onUpdate = { _, _, _ -> }
            )
        }

        val statusBounds = composeRule.onNodeWithText("待办").fetchSemanticsNode().boundsInRoot
        val actionBounds = composeRule.onNodeWithText("标记完成").fetchSemanticsNode().boundsInRoot

        assertTrue(
            "操作按钮应位于文字下方而非同行挤压，statusBottom=${statusBounds.bottom}, actionTop=${actionBounds.top}",
            actionBounds.top >= statusBounds.bottom - 1f
        )
    }

    @Test
    fun draggingThirdPlanUpByOneRowHeightMovesExactlyOnePosition() {
        val planC = planB.copy(id = 3, title = "周日 cypher", sortOrder = 2.0)
        var reordered: List<Long>? = null
        composeRule.setContent {
            PlanScreen(
                plans = listOf(planA, planB, planC),
                onCreate = {},
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, _ -> },
                onReorder = { reordered = it },
                onDelete = {},
                onUpdate = { _, _, _ -> }
            )
        }
        val itemHeight = composeRule.onNodeWithTag("plan-item-3")
            .fetchSemanticsNode().boundsInRoot.height

        composeRule.onNodeWithTag("drag-handle-3").performTouchInput {
            swipeUp(startY = centerY, endY = centerY - itemHeight * 1.2f, durationMillis = 200)
        }

        assertEquals(listOf(1L, 3L, 2L), reordered)
    }

    @Test
    fun overlongPlanTitleCannotBeCreated() {
        var createdTitle: String? = null
        composeRule.setContent {
            PlanScreen(
                plans = emptyList(),
                onCreate = { createdTitle = it },
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, _ -> },
                onReorder = {},
                onDelete = {},
                onUpdate = { _, _, _ -> }
            )
        }

        composeRule.onNodeWithText("新建计划").performClick()
        composeRule.onNodeWithTag("plan-title-input").performTextInput("x".repeat(101))

        composeRule.onNodeWithText("101/100").assertExists()
        composeRule.onNodeWithText("保存").assertIsNotEnabled()
        assertNull(createdTitle)
    }

    @Test
    fun focusedPlanOpensMatchingPlanDetailForEditing() {
        val planC = planB.copy(
            id = 3,
            title = "周日 cypher",
            detail = RichTextModel("音乐性练习", emptyList()),
            sortOrder = 2.0
        )
        var consumed = false
        composeRule.setContent {
            PlanScreen(
                plans = listOf(planA, planB, planC),
                onCreate = {},
                onPriorityChange = { _, _ -> },
                onStatusChange = { _, _ -> },
                onReorder = {},
                onDelete = {},
                onUpdate = { _, _, _ -> },
                focusedPlanId = 3L,
                onFocusConsumed = { consumed = true }
            )
        }

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("plan-edit-title")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("plan-edit-title").assertTextContains("周日 cypher")
        composeRule.onNodeWithTag("rich-text-input").assertTextContains("音乐性练习")
        assertTrue(consumed)
    }
}
