package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FrameRateProbeTest {

    @Test
    fun realSampleIsDetectedAsConstantFrameRate() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val source = File(context.cacheDir, "frame-rate-probe.mp4")
        assets.open("sample.mp4").use { input ->
            source.outputStream().use { output -> input.copyTo(output) }
        }

        val result = FrameRateProbe.probeDetailed(source)

        assertEquals(
            "帧间隔: ${result.deltasMs}",
            "CFR",
            result.mode
        )
    }
}
