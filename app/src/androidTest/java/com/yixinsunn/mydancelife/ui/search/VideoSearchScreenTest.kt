package com.yixinsunn.mydancelife.ui.search

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.yixinsunn.mydancelife.data.TimelineNoteEntity
import com.yixinsunn.mydancelife.data.VideoEntity
import com.yixinsunn.mydancelife.domain.VideoSearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VideoSearchScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val battle = VideoEntity(
        id = 1,
        storedName = "stored.mp4",
        originalName = "battle.mp4",
        durationMs = 39_000,
        sizeBytes = 1024,
        mimeType = "video/avc",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = 1,
        importedAt = 1,
        thumbPath = null
    )

    private val result = VideoSearchResult(
        matchedVideos = listOf(battle),
        timelineNoteHits = listOf(
            TimelineNoteEntity(id = 1, videoId = 1, positionMs = 39_000, content = "没接住", createdAt = 1, updatedAt = 1)
        )
    )

    @Test
    fun rendersMatchedVideosAndTimelineHits() {
        composeRule.setContent {
            VideoSearchScreen(
                query = "音乐性",
                onQueryChange = {},
                result = result,
                videoNames = mapOf(1L to "battle.mp4"),
                onVideoClick = {},
                onTimelineHitClick = { _, _ -> },
                onBack = {}
            )
        }

        composeRule.onNodeWithText("battle.mp4").assertIsDisplayed()
        composeRule.onNodeWithText("没接住").assertIsDisplayed()
    }

    @Test
    fun clicksReportVideoAndTimelineTargets() {
        var clickedVideo = 0L
        var noteVideo = 0L
        var notePosition = 0L
        composeRule.setContent {
            VideoSearchScreen(
                query = "音乐性",
                onQueryChange = {},
                result = result,
                videoNames = mapOf(1L to "battle.mp4"),
                onVideoClick = { clickedVideo = it },
                onTimelineHitClick = { videoId, position ->
                    noteVideo = videoId
                    notePosition = position
                },
                onBack = {}
            )
        }

        composeRule.onNodeWithText("没接住").performClick()
        assertEquals(1L, noteVideo)
        assertEquals(39_000L, notePosition)
    }

    @Test
    fun queryInputReportsChanges() {
        var query = ""
        composeRule.setContent {
            VideoSearchScreen(
                query = query,
                onQueryChange = { query = it },
                result = null,
                videoNames = emptyMap(),
                onVideoClick = {},
                onTimelineHitClick = { _, _ -> },
                onBack = {}
            )
        }

        composeRule.onNodeWithTag("video-search-input").performTextInput("音乐性")

        assertTrue(query == "音乐性")
    }

    @Test
    fun longResultListCanScrollToLastVideo() {
        val many = (1..30).map { index ->
            battle.copy(
                id = index.toLong(),
                storedName = "stored-$index.mp4",
                originalName = "video-$index.mp4"
            )
        }
        composeRule.setContent {
            VideoSearchScreen(
                query = "视频",
                onQueryChange = {},
                result = VideoSearchResult(many, emptyList()),
                videoNames = many.associate { it.id to it.originalName },
                onVideoClick = {},
                onTimelineHitClick = { _, _ -> },
                onBack = {}
            )
        }

        composeRule.onNodeWithTag("video-search-results")
            .performScrollToNode(hasText("video-30.mp4"))
        composeRule.onNodeWithText("video-30.mp4").assertIsDisplayed()
    }
}
