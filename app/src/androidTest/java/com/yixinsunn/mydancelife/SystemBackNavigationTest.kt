package com.yixinsunn.mydancelife

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.yixinsunn.mydancelife.domain.BatchUiState
import com.yixinsunn.mydancelife.domain.RestoreAvailability
import com.yixinsunn.mydancelife.ui.detail.VideoDetailScreen
import com.yixinsunn.mydancelife.ui.detail.VideoDetailUi
import com.yixinsunn.mydancelife.ui.import.BatchImportScreen
import com.yixinsunn.mydancelife.ui.notes.NotesSearchScreen
import com.yixinsunn.mydancelife.ui.player.PlayerScreen
import com.yixinsunn.mydancelife.ui.search.VideoSearchScreen
import com.yixinsunn.mydancelife.ui.settings.QuarantineScreen
import com.yixinsunn.mydancelife.ui.settings.SettingsScreen
import com.yixinsunn.mydancelife.ui.tags.TagManagementScreen
import com.yixinsunn.mydancelife.ui.video.VideoLibraryScreen
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SystemBackNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun playerSystemBackInvokesOnBack() {
        var backed = false
        composeRule.setContent {
            PlayerScreen(
                videoPath = sampleVideo().absolutePath,
                onBack = { backed = true }
            )
        }
        waitForText("返回")

        pressSystemBack()

        assertTrue(backed)
    }

    @Test
    fun videoDetailSystemBackInvokesOnBack() {
        var backed = false
        composeRule.setContent {
            VideoDetailScreen(
                detail = VideoDetailUi(
                    id = 1,
                    displayName = "battle.mp4",
                    durationMs = 1_000,
                    thumbPath = null,
                    tags = emptyList(),
                    albums = emptyList(),
                    globalNoteText = ""
                ),
                onBack = { backed = true },
                onPlay = {}
            )
        }
        waitForText("视频详情")

        pressSystemBack()

        assertTrue(backed)
    }

    @Test
    fun videoSearchSystemBackInvokesOnBack() {
        var backed = false
        composeRule.setContent {
            VideoSearchScreen(
                query = "",
                onQueryChange = {},
                result = null,
                videoNames = emptyMap(),
                onVideoClick = {},
                onTimelineHitClick = { _, _ -> },
                onBack = { backed = true }
            )
        }
        waitForText("搜索")

        pressSystemBack()

        assertTrue(backed)
    }

    @Test
    fun notesSearchSystemBackInvokesOnBack() {
        var backed = false
        composeRule.setContent {
            NotesSearchScreen(
                query = "",
                onQueryChange = {},
                results = null,
                onNoteClick = {},
                onBack = { backed = true }
            )
        }
        waitForText("搜索")

        pressSystemBack()

        assertTrue(backed)
    }

    @Test
    fun settingsSystemBackInvokesOnBack() {
        var backed = false
        composeRule.setContent {
            SettingsScreen(
                quarantineCount = 0,
                restoreAvailability = RestoreAvailability.Unavailable.NoBackup,
                onOpenQuarantine = {},
                onRestoreMetadata = {},
                onBack = { backed = true }
            )
        }
        waitForText("设置")

        pressSystemBack()

        assertTrue(backed)
    }

    @Test
    fun tagManagementSystemBackInvokesOnBack() {
        var backed = false
        composeRule.setContent {
            TagManagementScreen(
                tags = emptyList(),
                onCreate = {},
                onRename = { _, _ -> },
                onDelete = {},
                onBack = { backed = true }
            )
        }
        waitForText("标签管理")

        pressSystemBack()

        assertTrue(backed)
    }

    @Test
    fun quarantineSystemBackInvokesOnBack() {
        var backed = false
        composeRule.setContent {
            QuarantineScreen(
                entries = emptyList(),
                onClear = {},
                onBack = { backed = true }
            )
        }
        waitForText("隔离区")

        pressSystemBack()

        assertTrue(backed)
    }

    @Test
    fun videoLibraryAlbumContentSystemBackInvokesOnBack() {
        var backed = false
        composeRule.setContent {
            VideoLibraryScreen(
                items = emptyList(),
                onImport = {},
                onVideoClick = {},
                onBack = { backed = true },
                albumOverview = false
            )
        }
        waitForText("返回")

        pressSystemBack()

        assertTrue(backed)
    }

    @Test
    fun runningBatchImportSystemBackCancels() {
        var cancelled = false
        composeRule.setContent {
            BatchImportScreen(
                state = BatchUiState(
                    total = 1,
                    currentIndex = 1,
                    currentName = "battle.mp4",
                    successCount = 0,
                    failures = emptyList(),
                    finished = false
                ),
                onCancel = { cancelled = true },
                onDone = {}
            )
        }
        waitForText("正在导入 1/1")

        pressSystemBack()

        assertTrue(cancelled)
    }

    private fun pressSystemBack() {
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
            }.getOrDefault(false)
        }
    }

    private fun sampleVideo(): File {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val target = File(context.cacheDir, "system-back-sample.mp4")
        if (!target.exists()) {
            val assets = InstrumentationRegistry.getInstrumentation().context.assets
            assets.open("sample.mp4").use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        return target
    }
}
