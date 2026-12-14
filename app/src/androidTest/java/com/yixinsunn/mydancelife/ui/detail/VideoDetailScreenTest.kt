package com.yixinsunn.mydancelife.ui.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yixinsunn.mydancelife.domain.Album
import com.yixinsunn.mydancelife.domain.Tag
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VideoDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val detail = VideoDetailUi(
        id = 1,
        displayName = "battle.mp4",
        durationMs = 39_000,
        thumbPath = null,
        tags = listOf(Tag(1, "popping"), Tag(2, "决赛")),
        albums = listOf(Album(10, "2026 上海", null, 0)),
        globalNoteText = "这场输在音乐性"
    )

    @Test
    fun rendersAllDetailInformation() {
        composeRule.setContent {
            VideoDetailScreen(detail = detail, onBack = {}, onPlay = {})
        }

        composeRule.onNodeWithText("battle.mp4").assertIsDisplayed()
        composeRule.onNodeWithText("00:39").assertIsDisplayed()
        composeRule.onNodeWithText("popping").assertIsDisplayed()
        composeRule.onNodeWithText("决赛").assertIsDisplayed()
        composeRule.onNodeWithText("2026 上海").assertIsDisplayed()
        composeRule.onNodeWithText("这场输在音乐性").assertIsDisplayed()
    }

    @Test
    fun playAndBackReportCallbacks() {
        var played = false
        var backed = false
        composeRule.setContent {
            VideoDetailScreen(
                detail = detail,
                onBack = { backed = true },
                onPlay = { played = true }
            )
        }

        composeRule.onNodeWithText("播放").performClick()
        composeRule.onNodeWithText("返回").performClick()

        assertTrue(played)
        assertTrue(backed)
    }
}
