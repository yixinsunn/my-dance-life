package com.yixinsunn.mydancelife.data

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DetailFrameGeneratorTest {

    @Test
    fun generatesDecodableDetailFrameFromRealVideo() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val video = File(context.cacheDir, "detail-frame-source.mp4")
        assets.open("sample.mp4").use { input ->
            video.outputStream().use { output -> input.copyTo(output) }
        }
        val output = File(context.cacheDir, "detail-frame-out.jpg")

        assertTrue(DetailFrameGenerator.generate(video, output))
        assertNotNull(BitmapFactory.decodeFile(output.absolutePath))
    }

    @Test
    fun returnsFalseForNonVideoFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val invalid = File(context.cacheDir, "not-video-detail.mp4").apply {
            writeText("not a video")
        }

        assertFalse(DetailFrameGenerator.generate(invalid, File(context.cacheDir, "none.jpg")))
    }
}
