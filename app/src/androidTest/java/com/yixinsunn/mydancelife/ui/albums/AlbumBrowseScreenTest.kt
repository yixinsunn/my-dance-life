package com.yixinsunn.mydancelife.ui.albums

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yixinsunn.mydancelife.domain.Album
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AlbumBrowseScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsVirtualAllVideosAndNestedAlbums() {
        composeRule.setContent {
            AlbumBrowseScreen(
                albums = listOf(
                    Album(1, "全部赛事", parentId = null, sortOrder = 0),
                    Album(2, "2026 上海", parentId = 1, sortOrder = 0)
                ),
                onAllVideos = {},
                onAlbumClick = {},
                onImport = {}
            )
        }

        composeRule.onNodeWithText("全部视频").assertIsDisplayed()
        composeRule.onNodeWithText("全部赛事").assertIsDisplayed()
        composeRule.onNodeWithText("2026 上海").assertIsDisplayed()
    }

    @Test
    fun allVideosEntryReportsClick() {
        var opened = false
        composeRule.setContent {
            AlbumBrowseScreen(
                albums = emptyList(),
                onAllVideos = { opened = true },
                onAlbumClick = {},
                onImport = {}
            )
        }

        composeRule.onNodeWithText("全部视频").performClick()

        assertTrue(opened)
    }

    @Test
    fun albumClickReportsAlbum() {
        var clickedId = 0L
        composeRule.setContent {
            AlbumBrowseScreen(
                albums = listOf(Album(7, "决赛", parentId = null, sortOrder = 0)),
                onAllVideos = {},
                onAlbumClick = { clickedId = it.id },
                onImport = {}
            )
        }

        composeRule.onNodeWithText("决赛").performClick()

        assertEquals(7L, clickedId)
    }
}
