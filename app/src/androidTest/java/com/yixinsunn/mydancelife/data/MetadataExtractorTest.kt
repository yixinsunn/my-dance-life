package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MetadataExtractorTest {

    @Test
    fun returnsNullForNonVideoFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.cacheDir, "not-a-video-metadata.mp4").apply {
            writeText("not a video")
        }

        assertNull(MetadataExtractor.extract(file))
    }

    @Test
    fun returnsNullForMissingFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertNull(MetadataExtractor.extract(File(context.cacheDir, "missing-metadata.mp4")))
    }
}
