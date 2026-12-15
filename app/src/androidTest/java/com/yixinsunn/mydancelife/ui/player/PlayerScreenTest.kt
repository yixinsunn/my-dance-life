package com.yixinsunn.mydancelife.ui.player

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import com.yixinsunn.mydancelife.domain.TimelineNote
import com.yixinsunn.mydancelife.data.KeyframeResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun playPauseTogglesAndBackReportsClick() {
        val videoFile = copySampleVideo()
        var backClicked = false
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = { backClicked = true }
            )
        }

        composeRule.onNodeWithText("播放").assertIsDisplayed()
        composeRule.onNodeWithText("播放").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("暂停").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("暂停").assertIsDisplayed()

        composeRule.onNodeWithText("返回").performClick()

        assertTrue(backClicked)
    }

    @Test
    fun sliderSeeksAwayFromStartPosition() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(5_000) {
            val node = composeRule.onNodeWithTag("player-time").fetchSemanticsNode()
            val text = node.config[SemanticsProperties.Text].joinToString { it.text }
            !text.endsWith("/ 00:00")
        }

        composeRule.onNodeWithTag("player-slider").performSemanticsAction(
            SemanticsActions.SetProgress
        ) { setProgress ->
            setProgress(0.5f)
        }

        composeRule.waitUntil(5_000) {
            val node = composeRule.onNodeWithTag("player-time").fetchSemanticsNode()
            val text = node.config[SemanticsProperties.Text].joinToString { it.text }
            !text.startsWith("00:00")
        }
    }

    @Test
    fun speedChangeUpdatesLabelWithoutResettingPosition() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("播放").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("暂停").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(5_000) {
            positionSeconds() >= 1
        }
        val secondsBefore = positionSeconds()

        composeRule.onNodeWithText("1.5x").performClick()
        composeRule.waitForIdle()

        val speedText = composeRule.onNodeWithTag("current-speed")
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .joinToString { it.text }
        assertTrue(speedText.contains("1.5x"))
        assertTrue(positionSeconds() >= secondsBefore)
    }

    @Test
    fun frameSteppingAdvancesAndRewindsWhenPaused() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {}, frameRate = 30.0)
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }
        val initialPosition = positionMs()

        composeRule.onNodeWithText("下一帧").performClick()
        composeRule.waitUntil(2_000) { positionMs() > initialPosition }
        val afterNext = positionMs()
        assertTrue(afterNext - initialPosition in 20L..50L)

        composeRule.onNodeWithText("上一帧").performClick()
        composeRule.waitUntil(2_000) { positionMs() < afterNext }
        assertTrue(positionMs() <= initialPosition + 5L)
    }

    @Test
    fun frameSteppingIsDisabledWhenFrameRateUnknown() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("下一帧").assertIsNotEnabled()
        composeRule.onNodeWithText("上一帧").assertIsNotEnabled()
    }

    @Test
    fun sliderLandsOnFrameBoundaryWhileDragging() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {}, frameRate = 30.0)
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(5_000) {
            composeRule.onNodeWithTag("player-time")
                .fetchSemanticsNode()
                .config[SemanticsProperties.Text]
                .joinToString { it.text }
                .endsWith("/ 00:10")
        }

        composeRule.onNodeWithTag("player-slider").performSemanticsAction(
            SemanticsActions.SetProgress
        ) { setProgress ->
            setProgress(0.5f)
        }
        composeRule.waitUntil(2_000) { positionMs() > 0L }

        assertEquals(0L, positionMs() % 33L)
    }

    @Test
    fun vfrShowsNonExactWarningAndEnablesFallbackStepping() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                frameRate = null,
                frameRateMode = "VFR"
            )
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("非精确逐帧").assertIsDisplayed()
        composeRule.onNodeWithText("下一帧").assertIsEnabled()
    }

    @Test
    fun abLoopActivatesWithValidRangeAndClears() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {}, frameRate = 30.0)
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(5_000) {
            composeRule.onNodeWithTag("player-time")
                .fetchSemanticsNode()
                .config[SemanticsProperties.Text]
                .joinToString { it.text }
                .endsWith("/ 00:10")
        }

        composeRule.onNodeWithText("设置A").performClick()
        composeRule.onNodeWithTag("player-slider").performSemanticsAction(
            SemanticsActions.SetProgress
        ) { setProgress ->
            setProgress(0.5f)
        }
        composeRule.waitUntil(2_000) { positionMs() > 0L }
        composeRule.onNodeWithText("设置B").performClick()

        composeRule.onNodeWithText("A-B 循环中").assertIsDisplayed()
        composeRule.onNodeWithText("清除AB").performClick()
        composeRule.onNodeWithText("A-B 循环中").assertDoesNotExist()
    }

    @Test
    fun wholeVideoLoopToggles() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("整片循环：关").performClick()

        composeRule.onNodeWithText("整片循环：开").assertIsDisplayed()
    }

    @Test
    fun keyframeSnapToggleReflectsState() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("A点吸附关键帧：关").performClick()

        composeRule.onNodeWithText("A点吸附关键帧：开").assertIsDisplayed()
    }

    @Test
    fun horizontalSwipeSeeksForward() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(5_000) {
            composeRule.onNodeWithTag("player-time")
                .fetchSemanticsNode()
                .config[SemanticsProperties.Text]
                .joinToString { it.text }
                .endsWith("/ 00:10")
        }
        val before = positionMs()

        composeRule.onNodeWithTag("video-surface").performTouchInput { swipeRight() }

        composeRule.waitUntil(3_000) { positionMs() > before }
    }

    @Test
    fun rendersMarkersForTimelineNotes() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                timelineNotes = listOf(
                    TimelineNote(id = 1, videoId = 1, positionMs = 2_000, content = "音乐性炸"),
                    TimelineNote(id = 2, videoId = 1, positionMs = 5_000, content = "没接住")
                )
            )
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("timeline-marker-1").assertExists()
        composeRule.onNodeWithTag("timeline-marker-2").assertExists()
    }

    @Test
    fun showsBubbleWhenPlaybackPassesTimelineNote() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                timelineNotes = listOf(
                    TimelineNote(id = 1, videoId = 1, positionMs = 0, content = "开场音乐性炸")
                )
            )
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("播放").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("笔记：开场音乐性炸").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun deleteRequiresConfirmationBeforeReporting() {
        val videoFile = copySampleVideo()
        var deleteReported = false
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                onDelete = { deleteReported = true }
            )
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("删除视频").performClick()
        composeRule.onNodeWithText("删除").performClick()

        assertTrue(deleteReported)
    }

    @Test
    fun noteDialogCapturesPositionAndContent() {
        val videoFile = copySampleVideo()
        var savedPosition = -1L
        var savedContent = ""
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                onCreateNote = { position, content ->
                    savedPosition = position
                    savedContent = content
                }
            )
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("打笔记").performClick()
        composeRule.onNodeWithTag("note-input").performTextInput("这里没接住")
        composeRule.onNodeWithText("保存").performClick()

        assertEquals("这里没接住", savedContent)
        assertTrue(savedPosition >= 0L)
    }

    @Test
    fun showsErrorWhenVideoCannotBePlayed() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val missing = File(context.cacheDir, "qa-missing-video.mp4")
        composeRule.setContent {
            PlayerScreen(videoPath = missing.absolutePath, onBack = {})
        }

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放失败：视频无法播放").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun videoSurfaceFitsOriginalAspectRatioInsteadOfStretching() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(videoPath = videoFile.absolutePath, onBack = {})
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(5_000) {
            val bounds = composeRule.onNodeWithTag("video-surface")
                .fetchSemanticsNode().boundsInRoot
            bounds.height > 0f && bounds.width / bounds.height > 1.5f
        }

        val bounds = composeRule.onNodeWithTag("video-surface")
            .fetchSemanticsNode().boundsInRoot
        val ratio = bounds.width / bounds.height

        assertTrue("实际比例应接近 16:9，当前=$ratio", ratio in 1.6f..1.95f)
    }

    @Test
    fun noteListAllowsEditingAndDeletingNotes() {
        val videoFile = copySampleVideo()
        var updatedNote: TimelineNote? = null
        var updatedContent = ""
        var deletedNoteId = 0L
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                timelineNotes = listOf(
                    TimelineNote(id = 1, videoId = 1, positionMs = 39_000, content = "旧笔记")
                ),
                onUpdateNote = { note, content ->
                    updatedNote = note
                    updatedContent = content
                },
                onDeleteNote = { note -> deletedNoteId = note.id }
            )
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("笔记列表").performClick()
        composeRule.onNodeWithText("旧笔记").assertIsDisplayed()
        composeRule.onNodeWithText("编辑").performClick()
        composeRule.onNodeWithTag("note-edit-input").performTextReplacement("新笔记")
        composeRule.onNodeWithText("保存").performClick()
        assertEquals(1L, updatedNote?.id)
        assertEquals("新笔记", updatedContent)

        composeRule.onNodeWithText("笔记列表").performClick()
        composeRule.onNodeWithText("删除").performClick()
        assertEquals(1L, deletedNoteId)
    }

    @Test
    fun noteListJumpSeeksToNoteAndClosesDialog() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                timelineNotes = listOf(
                    TimelineNote(id = 7, videoId = 1, positionMs = 5_000, content = "音乐性炸")
                )
            )
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("播放").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("笔记列表").performClick()
        composeRule.onNodeWithTag("timeline-note-jump-7").performClick()

        composeRule.waitUntil(5_000) { positionMs() in 4_000L..6_000L }
        composeRule.onNodeWithText("笔记列表").assertExists()
    }

    @Test
    fun startsAtRequestedPositionForTimelineDeepLink() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                startPositionMs = 5_000L,
                autoPlay = false
            )
        }

        composeRule.waitUntil(5_000) { positionMs() in 4_000L..6_000L }
    }

    @Test
    fun keyframeSnapUpdatesAPositionToNearestSyncFrame() {
        val videoFile = copySampleVideo()
        composeRule.setContent {
            PlayerScreen(
                videoPath = videoFile.absolutePath,
                onBack = {},
                frameRate = 30.0,
                startPositionMs = 1_000L,
                autoPlay = false
            )
        }
        composeRule.waitUntil(5_000) { positionMs() >= 900L }
        composeRule.onNodeWithText("下一帧").performClick()
        composeRule.waitUntil(5_000) { positionMs() > 1_000L }
        val positionBeforeA = positionMs()
        val expectedSync = KeyframeResolver.closestSyncFrameMs(
            videoFile.absolutePath,
            positionBeforeA
        )
        assertNotNull(expectedSync)

        composeRule.onNodeWithText("A点吸附关键帧：关").performClick()
        composeRule.onNodeWithText("设置A").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("ab-a-position")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        val actualA = composeRule.onNodeWithTag("ab-a-position")
            .fetchSemanticsNode()
            .config[SemanticsProperties.StateDescription]
            .toLong()
        assertEquals(expectedSync, actualA)
        assertTrue("吸附后 A 点应离开原始精确位置", actualA != positionBeforeA)
    }

    private fun positionMs(): Long =
        composeRule.onNodeWithTag("player-time")
            .fetchSemanticsNode()
            .config[SemanticsProperties.StateDescription]
            .toLong()

    private fun positionSeconds(): Int {
        val text = composeRule.onNodeWithTag("player-time")
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .joinToString { it.text }
        val position = text.substringBefore("/").trim()
        val parts = position.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }

    private fun copySampleVideo(): File {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val target = File(context.cacheDir, "player-test.mp4")
        assets.open("sample.mp4").use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        return target
    }
}
