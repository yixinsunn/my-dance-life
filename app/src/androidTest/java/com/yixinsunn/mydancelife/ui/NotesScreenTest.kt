package com.yixinsunn.mydancelife.ui

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class NotesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun notesSubTabIsDefault() {
        composeRule.setContent {
            MyDanceLifeApp(
                videoLibraryContent = { Text("视频库占位") },
                freeNotesContent = { Text("还没有笔记") },
                practicePlanContent = { Text("练习计划为空") }
            )
        }

        composeRule.onNodeWithText("笔记").performClick()

        composeRule.onNodeWithText("还没有笔记").assertIsDisplayed()
    }

    @Test
    fun switchesToPracticePlanSubTab() {
        composeRule.setContent {
            MyDanceLifeApp(
                videoLibraryContent = { Text("视频库占位") },
                freeNotesContent = { Text("还没有笔记") },
                practicePlanContent = { Text("练习计划为空") }
            )
        }
        composeRule.onNodeWithText("笔记").performClick()

        composeRule.onNodeWithText("练习计划").performClick()

        composeRule.onNodeWithText("练习计划为空").assertIsDisplayed()
    }

    @Test
    fun selectedSubTabSurvivesStateRestoration() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            MyDanceLifeApp(
                videoLibraryContent = { Text("视频库占位") },
                freeNotesContent = { Text("还没有笔记") },
                practicePlanContent = { Text("练习计划为空") }
            )
        }
        composeRule.onNodeWithText("笔记").performClick()
        composeRule.onNodeWithText("练习计划").performClick()

        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("练习计划为空").assertIsDisplayed()
    }
}
