package com.yixinsunn.mydancelife

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.yixinsunn.mydancelife.data.AlbumEntity
import com.yixinsunn.mydancelife.data.FreeNoteEntity
import com.yixinsunn.mydancelife.data.PlanEntity
import com.yixinsunn.mydancelife.data.VideoEntity
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class MainJourneyActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun navigatesAlbumDetailFreeNoteAndPracticePlan() {
        val app = ApplicationProvider.getApplicationContext<App>()
        val suffix = System.nanoTime()
        val albumName = "album-$suffix"
        val videoName = "video-$suffix.mp4"
        val noteText = "note-$suffix"
        val planTitle = "plan-$suffix"
        var albumId = 0L
        var videoId = 0L
        var noteId = 0L
        var planId = 0L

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
                app.database.albumDao().addVideoToAlbum(
                    com.yixinsunn.mydancelife.data.VideoAlbumEntity(videoId, albumId)
                )
                noteId = app.database.freeNoteDao().insert(
                    FreeNoteEntity(
                        content = noteText,
                        contentPlain = noteText,
                        createdAt = 1,
                        updatedAt = 1
                    )
                )
                planId = app.database.planDao().insert(
                    PlanEntity(
                        title = planTitle,
                        detail = "",
                        detailPlain = "",
                        priority = "MEDIUM",
                        status = "TODO",
                        sortOrder = 0.0,
                        completedAt = null
                    )
                )
            }
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithText(albumName).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(albumName).performClick()
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithText(videoName).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(videoName).performClick()
            composeRule.onNodeWithText("视频详情").assertIsDisplayed()
            composeRule.onNodeWithText("返回").performClick()

            composeRule.onNodeWithText("笔记").performClick()
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithText(noteText).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("练习计划").performClick()
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithText(planTitle).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(planTitle).assertIsDisplayed()
        } finally {
            runBlocking {
                if (noteId > 0L) app.database.freeNoteDao().getById(noteId)?.let {
                    app.database.freeNoteDao().delete(it)
                }
                if (planId > 0L) app.database.planDao().getById(planId)?.let {
                    app.database.planDao().delete(it)
                }
                if (videoId > 0L) app.database.videoDao().deleteById(videoId)
                if (albumId > 0L) app.database.albumDao().deleteById(albumId)
            }
        }
    }
}
