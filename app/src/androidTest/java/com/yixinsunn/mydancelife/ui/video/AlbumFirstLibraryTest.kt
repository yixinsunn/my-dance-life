package com.yixinsunn.mydancelife.ui.video

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.MainActivity
import com.yixinsunn.mydancelife.data.AlbumEntity
import com.yixinsunn.mydancelife.data.VideoEntity
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class AlbumFirstLibraryTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun libraryOpensInAlbumOverviewBeforeShowingVideos() {
        val app = ApplicationProvider.getApplicationContext<App>()
        val suffix = System.nanoTime()
        val albumName = "album-$suffix"
        val videoName = "video-$suffix.mp4"
        var albumId = 0L
        var videoId = 0L
        try {
            runBlocking {
                albumId = app.database.albumDao().insert(
                    AlbumEntity(name = albumName, parentId = null, sortOrder = 0)
                )
                videoId = app.database.videoDao().insert(
                    VideoEntity(
                        storedName = "stored-$suffix.mp4",
                        originalName = videoName,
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
                )
            }
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithText(albumName).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.waitForIdle()

            composeRule.onNodeWithText(albumName).assertIsDisplayed()
            composeRule.onNodeWithText(videoName).assertDoesNotExist()

            composeRule.onNodeWithText("全部视频").performClick()
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithText(videoName).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(videoName).assertIsDisplayed()
        } finally {
            runBlocking {
                if (videoId > 0L) app.database.videoDao().deleteById(videoId)
                if (albumId > 0L) app.database.albumDao().deleteById(albumId)
            }
        }
    }
}
