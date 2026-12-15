package com.yixinsunn.mydancelife.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yixinsunn.mydancelife.waitForText
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsVideoLibraryTabByDefault() {
        composeRule.setContent {
            MyDanceLifeApp(
                videoLibraryContent = { FakeVideoLibrary() },
                freeNotesContent = { Text("还没有笔记") }
            )
        }

        composeRule.waitForText("搜索视频、标签或笔记")
        composeRule.onNodeWithText("搜索视频、标签或笔记").assertIsDisplayed()
        composeRule.onNodeWithText("还没有视频").assertIsDisplayed()
    }

    @Test
    fun switchesToNotesTab() {
        composeRule.setContent {
            MyDanceLifeApp(
                videoLibraryContent = { FakeVideoLibrary() },
                freeNotesContent = { Text("还没有笔记") }
            )
        }

        composeRule.waitForText("搜索视频、标签或笔记")
        composeRule.onNodeWithText("笔记").performClick()

        composeRule.waitForText("还没有笔记")
        composeRule.onNodeWithText("还没有笔记").assertIsDisplayed()
    }

    @Test
    fun selectedTabSurvivesStateRestoration() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            MyDanceLifeApp(
                videoLibraryContent = { FakeVideoLibrary() },
                freeNotesContent = { Text("还没有笔记") }
            )
        }

        composeRule.waitForText("搜索视频、标签或笔记")
        composeRule.onNodeWithText("笔记").performClick()
        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.waitForText("还没有笔记")
        composeRule.onNodeWithText("还没有笔记").assertIsDisplayed()
    }
}

@androidx.compose.runtime.Composable
private fun FakeVideoLibrary() {
    Column {
        Text("搜索视频、标签或笔记")
        Text("还没有视频")
    }
}
