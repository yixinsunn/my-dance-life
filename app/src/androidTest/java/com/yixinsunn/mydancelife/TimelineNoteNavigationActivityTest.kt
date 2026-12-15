package com.yixinsunn.mydancelife

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.yixinsunn.mydancelife.data.TimelineNoteEntity
import com.yixinsunn.mydancelife.data.VideoEntity
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TimelineNoteNavigationActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun timelineNoteClickInDetailOpensPlayerAtNotePosition() {
        val app = ApplicationProvider.getApplicationContext<App>()
        val suffix = System.nanoTime()
        val videoName = "timeline-video-$suffix.mp4"
        val storedName = "timeline-stored-$suffix.mp4"
        val videoFile = File(File(app.filesDir, "videos").apply { mkdirs() }, storedName)
        var videoId = 0L
        var noteId = 0L
        try {
            val assets = InstrumentationRegistry.getInstrumentation().context.assets
            assets.open("sample.mp4").use { input ->
                videoFile.outputStream().use { output -> input.copyTo(output) }
            }
            runBlocking {
                videoId = app.database.videoDao().insert(
                    VideoEntity(
                        storedName = storedName,
                        originalName = videoName,
                        durationMs = 6_000,
                        sizeBytes = videoFile.length(),
                        mimeType = "video/avc",
                        codec = "video/avc",
                        frameRate = 30.0,
                        frameRateMode = "CFR",
                        takenAt = 1,
                        importedAt = 1,
                        thumbPath = null
                    )
                )
                noteId = app.database.timelineNoteDao().insert(
                    TimelineNoteEntity(
                        videoId = videoId,
                        positionMs = 5_000,
                        content = "这里音乐性炸",
                        createdAt = 1,
                        updatedAt = 1
                    )
                )
            }

            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithText("全部视频").fetchSemanticsNodes().isNotEmpty()
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText("全部视频").performClick()
            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithText(videoName).fetchSemanticsNodes().isNotEmpty()
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText(videoName).performClick()
            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithText("视频详情").fetchSemanticsNodes().isNotEmpty()
                }.getOrDefault(false)
            }

            composeRule.onNodeWithTag("timeline-note-$noteId")
                .performScrollTo()
                .performClick()
            composeRule.waitUntil(5_000) {
                runCatching {
                    composeRule.onAllNodesWithTag("player-time")
                        .fetchSemanticsNodes()
                        .isNotEmpty()
                }.getOrDefault(false)
            }
            composeRule.waitUntil(2_000) {
                runCatching {
                    val position = composeRule.onNodeWithTag("player-time")
                        .fetchSemanticsNode()
                        .config[SemanticsProperties.StateDescription]
                        .toLong()
                    position in 4_000L..6_500L
                }.getOrDefault(false)
            }

            val position = composeRule.onNodeWithTag("player-time")
                .fetchSemanticsNode()
                .config[SemanticsProperties.StateDescription]
                .toLong()
            assertTrue("实际跳转位置=$position", position in 4_000L..6_500L)
        } finally {
            runBlocking {
                if (videoId > 0L) app.database.videoDao().deleteById(videoId)
            }
            if (videoFile.exists()) videoFile.delete()
        }
    }
}
