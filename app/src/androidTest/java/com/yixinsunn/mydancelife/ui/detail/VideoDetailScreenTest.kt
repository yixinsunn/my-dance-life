package com.yixinsunn.mydancelife.ui.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.yixinsunn.mydancelife.domain.Album
import com.yixinsunn.mydancelife.domain.Tag
import com.yixinsunn.mydancelife.domain.TimelineNote
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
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

    @Test
    fun tagDialogAddsAvailableTag() {
        var addedTagId = 0L
        composeRule.setContent {
            VideoDetailScreen(
                detail = detail,
                allTags = listOf(Tag(1, "popping"), Tag(3, "hiphop")),
                onBack = {},
                onPlay = {},
                onAddTag = { addedTagId = it }
            )
        }

        composeRule.onNodeWithText("管理标签").performClick()
        composeRule.onNodeWithText("添加 hiphop").performClick()

        assertEquals(3L, addedTagId)
    }

    @Test
    fun albumDialogAddsAvailableAlbum() {
        var addedAlbumId = 0L
        composeRule.setContent {
            VideoDetailScreen(
                detail = detail,
                allAlbums = listOf(Album(5, "2026 上海", null, 0)),
                onBack = {},
                onPlay = {},
                onAddToAlbum = { addedAlbumId = it }
            )
        }

        composeRule.onNodeWithText("管理相簿").performClick()
        composeRule.onNodeWithText("加入 2026 上海").performClick()

        assertEquals(5L, addedAlbumId)
    }

    @Test
    fun globalNoteDialogOpensRichTextEditor() {
        composeRule.setContent {
            VideoDetailScreen(detail = detail, onBack = {}, onPlay = {})
        }

        composeRule.onNodeWithText("编辑全局笔记").performClick()

        composeRule.onNodeWithTag("rich-text-input").assertExists()
    }

    @Test
    fun tagDialogCreatesNewTag() {
        var createdName = ""
        composeRule.setContent {
            VideoDetailScreen(
                detail = detail,
                onBack = {},
                onPlay = {},
                onCreateTag = { createdName = it }
            )
        }

        composeRule.onNodeWithText("管理标签").performClick()
        composeRule.onNodeWithTag("new-tag-input").performTextInput("hiphop")
        composeRule.onNodeWithText("新建标签").performClick()

        assertEquals("hiphop", createdName)
    }

    @Test
    fun rendersTimelineNotesSection() {
        composeRule.setContent {
            VideoDetailScreen(
                detail = detail.copy(
                    timelineNotes = listOf(
                        TimelineNote(id = 1, videoId = 1, positionMs = 39_000, content = "没接住")
                    )
                ),
                onBack = {},
                onPlay = {}
            )
        }

        composeRule.onNodeWithText("时间轴笔记").assertIsDisplayed()
        composeRule.onNodeWithText("没接住").assertIsDisplayed()
    }

    @Test
    fun timelineNoteClickReportsPositionTarget() {
        val note = TimelineNote(id = 7, videoId = 1, positionMs = 39_000, content = "没接住")
        var clicked: TimelineNote? = null
        composeRule.setContent {
            VideoDetailScreen(
                detail = detail.copy(timelineNotes = listOf(note)),
                onBack = {},
                onPlay = {},
                onTimelineNoteClick = { clicked = it }
            )
        }

        composeRule.onNodeWithTag("timeline-note-7").performScrollTo().performClick()

        assertEquals(note, clicked)
    }
}
