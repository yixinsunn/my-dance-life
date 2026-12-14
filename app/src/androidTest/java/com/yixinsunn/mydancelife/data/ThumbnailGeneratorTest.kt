package com.yixinsunn.mydancelife.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThumbnailGeneratorTest {

    @Test
    fun averageLumaOfBlackBitmapIsZero() {
        val bitmap = Bitmap.createBitmap(64, 36, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.BLACK)
        }

        assertEquals(0.0, ThumbnailGenerator.averageLuma(bitmap), 0.5)
    }

    @Test
    fun averageLumaOfWhiteBitmapIsMax() {
        val bitmap = Bitmap.createBitmap(64, 36, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.WHITE)
        }

        assertEquals(255.0, ThumbnailGenerator.averageLuma(bitmap), 0.5)
    }

    @Test
    fun returnsFalseForNonVideoFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val source = File(context.cacheDir, "not-video-thumb.mp4").apply {
            writeText("not a video")
        }
        val output = File(context.cacheDir, "thumb-out.jpg")

        assertFalse(ThumbnailGenerator.generate(source, output))
    }
}
