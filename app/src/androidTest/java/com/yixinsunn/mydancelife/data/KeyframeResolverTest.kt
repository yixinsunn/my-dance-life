package com.yixinsunn.mydancelife.data

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KeyframeResolverTest {

    private lateinit var videoFile: File

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        videoFile = File(context.cacheDir, "keyframe-resolver-sample.mp4")
        assets.open("sample.mp4").use { input ->
            videoFile.outputStream().use { output -> input.copyTo(output) }
        }
    }

    @Test
    fun resolvesNearestSyncFrameAroundOffKeyframePosition() {
        val targetMs = 1_500L
        val (previousSync, nextSync) = syncFramesAround(videoFile, targetMs)
        val resolved = KeyframeResolver.closestSyncFrameMs(videoFile.absolutePath, targetMs)

        assertNotNull(resolved)
        assertTrue(
            "解析结果应落在相邻关键帧 $previousSync/$nextSync，实际=$resolved",
            resolved == previousSync || resolved == nextSync
        )
    }

    @Test
    fun returnsNullForMissingVideo() {
        assertNull(KeyframeResolver.closestSyncFrameMs("/missing/keyframe.mp4", 1_000L))
    }

    private fun syncFramesAround(file: File, positionMs: Long): Pair<Long?, Long?> {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(file.absolutePath)
            val videoTrack = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index)
                    .getString(MediaFormat.KEY_MIME)
                    ?.startsWith("video/") == true
            } ?: return null to null
            extractor.selectTrack(videoTrack)
            extractor.seekTo(positionMs * 1_000L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            val previous = extractor.sampleTime.takeIf { it >= 0 }?.div(1_000L)
            extractor.seekTo(positionMs * 1_000L, MediaExtractor.SEEK_TO_NEXT_SYNC)
            val next = extractor.sampleTime.takeIf { it >= 0 }?.div(1_000L)
            previous to next
        } finally {
            extractor.release()
        }
    }
}
