package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FramePreviewCacheTest {

    private lateinit var videoFile: File

    @Before
    fun setUp() {
        FramePreviewCache.clear()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        videoFile = File(context.cacheDir, "frame-cache-sample.mp4")
        assets.open("sample.mp4").use { input ->
            videoFile.outputStream().use { output -> input.copyTo(output) }
        }
    }

    @After
    fun tearDown() {
        FramePreviewCache.clear()
    }

    @Test
    fun cachesDecodedFrameAndReturnsSameBitmapInstance() {
        val first = FramePreviewCache.get(videoFile.absolutePath, 1_000L)
        val second = FramePreviewCache.get(videoFile.absolutePath, 1_000L)

        assertNotNull(first)
        assertSame(first, second)
        assertTrue(FramePreviewCache.size() >= 1)
    }

    @Test
    fun cacheUsesByteBudgetRatherThanTenEntryCap() {
        repeat(11) { index ->
            FramePreviewCache.get(videoFile.absolutePath, index * 500L)
        }

        assertTrue(FramePreviewCache.size() > 10)
    }
}
