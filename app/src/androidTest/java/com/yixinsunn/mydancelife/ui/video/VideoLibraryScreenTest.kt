package com.yixinsunn.mydancelife.ui.video

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import com.yixinsunn.mydancelife.domain.VideoListItem
import com.yixinsunn.mydancelife.domain.Album
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VideoLibraryScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsEmptyStateWhenNoVideos() {
        composeRule.setContent {
            VideoLibraryScreen(items = emptyList(), onImport = {}, onVideoClick = {})
        }

        composeRule.onNodeWithText("还没有视频").assertIsDisplayed()
        composeRule.onNodeWithText("导入").assertIsDisplayed()
    }

    @Test
    fun rendersNameAndFormattedDurationForEachVideo() {
        composeRule.setContent {
            VideoLibraryScreen(
                items = listOf(
                    VideoListItem(id = 1, displayName = "battle.mp4", durationMs = 39_000),
                    VideoListItem(id = 2, displayName = "cypher.mp4", durationMs = 65_000)
                ),
                onImport = {},
                onVideoClick = {}
            )
        }

        composeRule.onNodeWithText("battle.mp4").assertIsDisplayed()
        composeRule.onNodeWithText("00:39").assertIsDisplayed()
        composeRule.onNodeWithText("cypher.mp4").assertIsDisplayed()
        composeRule.onNodeWithText("01:05").assertIsDisplayed()
    }

    @Test
    fun importButtonReportsClick() {
        var imported = false
        composeRule.setContent {
            VideoLibraryScreen(items = emptyList(), onImport = { imported = true }, onVideoClick = {})
        }

        composeRule.onNodeWithText("导入").performClick()

        assertTrue(imported)
    }

    @Test
    fun videoClickReportsId() {
        var clickedId = 0L
        composeRule.setContent {
            VideoLibraryScreen(
                items = listOf(VideoListItem(id = 7, displayName = "battle.mp4", durationMs = 39_000)),
                onImport = {},
                onVideoClick = { clickedId = it }
            )
        }

        composeRule.onNodeWithText("battle.mp4").performClick()

        assertEquals(7L, clickedId)
    }

    @Test
    fun videoLongClickReportsDeleteRequest() {
        var longClickedId = 0L
        composeRule.setContent {
            VideoLibraryScreen(
                items = listOf(VideoListItem(id = 8, displayName = "battle.mp4", durationMs = 39_000)),
                onImport = {},
                onVideoClick = {},
                onVideoLongClick = { longClickedId = it }
            )
        }

        composeRule.onNodeWithText("battle.mp4").performTouchInput { longClick() }

        assertEquals(8L, longClickedId)
    }

    @Test
    fun createAlbumDialogReportsAlbumName() {
        var createdName = ""
        var createdParent: Long? = -2L
        composeRule.setContent {
            VideoLibraryScreen(
                items = emptyList(),
                onImport = {},
                onVideoClick = {},
                albums = listOf(Album(1, "决赛", null, 0)),
                onCreateAlbum = { name, parentId ->
                    createdName = name
                    createdParent = parentId
                }
            )
        }

        composeRule.onNodeWithText("新建相簿").performClick()
        composeRule.onNodeWithTag("album-name-input").performTextInput("2026 上海")
        composeRule.onNodeWithText("保存").performClick()

        assertEquals("2026 上海", createdName)
        assertEquals(null, createdParent)
    }

    @Test
    fun albumManagerCreatesChildAlbum() {
        var createdName = ""
        var parentId = -1L
        composeRule.setContent {
            VideoLibraryScreen(
                items = emptyList(),
                onImport = {},
                onVideoClick = {},
                albums = listOf(Album(1, "全部赛事", null, 0)),
                onCreateAlbum = { name, parent ->
                    createdName = name
                    parentId = parent ?: -1L
                }
            )
        }

        composeRule.onNodeWithText("管理相簿").performClick()
        composeRule.onNodeWithText("子相簿").performClick()
        composeRule.onNodeWithTag("album-name-input").performTextInput("2026 上海")
        composeRule.onNodeWithText("保存").performClick()

        assertEquals("2026 上海", createdName)
        assertEquals(1L, parentId)
    }

    @Test
    fun albumManagerRenamesAndDeletesRecursively() {
        var renamedTo = ""
        var deletedRecursive: Boolean? = null
        composeRule.setContent {
            VideoLibraryScreen(
                items = emptyList(),
                onImport = {},
                onVideoClick = {},
                albums = listOf(Album(1, "全部赛事", null, 0)),
                onRenameAlbum = { _, name -> renamedTo = name },
                onDeleteAlbum = { _, recursive -> deletedRecursive = recursive }
            )
        }

        composeRule.onNodeWithText("管理相簿").performClick()
        composeRule.onNodeWithText("重命名").performClick()
        composeRule.onNodeWithTag("album-name-input").performTextReplacement("赛事合集")
        composeRule.onNodeWithText("保存").performClick()
        assertEquals("赛事合集", renamedTo)

        composeRule.onNodeWithText("管理相簿").performClick()
        composeRule.onNodeWithText("删除").performClick()
        composeRule.onNodeWithText("连同子相簿").performClick()
        assertEquals(true, deletedRecursive)
    }

    @Test
    fun overlongAlbumNameCannotBeCreated() {
        var createdName: String? = null
        composeRule.setContent {
            VideoLibraryScreen(
                items = emptyList(),
                onImport = {},
                onVideoClick = {},
                onCreateAlbum = { name, _ -> createdName = name }
            )
        }

        composeRule.onNodeWithText("新建相簿").performClick()
        composeRule.onNodeWithTag("album-name-input").performTextInput("x".repeat(101))

        composeRule.onNodeWithText("101/100").assertExists()
        composeRule.onNodeWithText("保存").assertIsNotEnabled()
        assertNull(createdName)
    }

    @Test
    fun showsDeleteFailureMessage() {
        composeRule.setContent {
            VideoLibraryScreen(
                items = emptyList(),
                onImport = {},
                onVideoClick = {},
                deleteMessage = "删除记录失败：db down"
            )
        }

        composeRule.onNodeWithText("删除记录失败：db down").assertIsDisplayed()
    }
}
