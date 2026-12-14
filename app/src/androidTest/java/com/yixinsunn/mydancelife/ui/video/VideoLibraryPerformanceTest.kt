package com.yixinsunn.mydancelife.ui.video

import android.os.SystemClock
import androidx.compose.ui.test.junit4.createComposeRule
import com.yixinsunn.mydancelife.domain.VideoListItem
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VideoLibraryPerformanceTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersHundredVideosWithinFiveHundredMilliseconds() {
        val items = (1L..100L).map { index ->
            VideoListItem(
                id = index,
                displayName = "video-$index.mp4",
                durationMs = 39_000
            )
        }

        val startedAt = SystemClock.elapsedRealtime()
        composeRule.setContent {
            VideoLibraryScreen(items = items, onImport = {}, onVideoClick = {})
        }
        composeRule.waitForIdle()
        val elapsedMs = SystemClock.elapsedRealtime() - startedAt

        assertTrue("首屏耗时 ${elapsedMs}ms，超过 500ms", elapsedMs < 500)
    }
}
