package com.yixinsunn.mydancelife

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.yixinsunn.mydancelife.data.PlanEntity
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class PlanSearchNavigationActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun planSearchHitNavigatesToMatchingPlanInPracticeTab() {
        val app = ApplicationProvider.getApplicationContext<App>()
        val suffix = System.nanoTime()
        val planTitle = "周六 battle 练习-$suffix"
        val detailText = "音乐性练习-$suffix"
        var planId = 0L
        try {
            runBlocking {
                planId = app.database.planDao().insert(
                    PlanEntity(
                        title = planTitle,
                        detail = "",
                        detailPlain = detailText,
                        priority = "HIGH",
                        status = "TODO",
                        sortOrder = 0.0,
                        completedAt = null
                    )
                )
            }

            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithText("笔记").fetchSemanticsNodes().isNotEmpty()
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText("笔记").performClick()
            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithText("搜索").fetchSemanticsNodes().isNotEmpty()
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText("搜索").performClick()
            composeRule.onNodeWithTag("notes-search-input").performTextInput(detailText)

            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithText(planTitle).fetchSemanticsNodes().isNotEmpty()
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText(planTitle).performClick()

            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithTag("plan-edit-title")
                        .fetchSemanticsNodes()
                        .isNotEmpty()
                }.getOrDefault(false)
            }
            composeRule.onNodeWithTag("plan-edit-title").assertTextContains(planTitle)

            composeRule.onNodeWithText("取消").performClick()
            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithTag("plan-item-$planId")
                        .fetchSemanticsNodes()
                        .isNotEmpty()
                }.getOrDefault(false)
            }
        } finally {
            runBlocking {
                app.database.planDao().getById(planId)?.let {
                    app.database.planDao().delete(it)
                }
            }
        }
    }
}
