package com.yixinsunn.mydancelife.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DetailFrameLoaderTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun reusesCachedDetailFrameWithoutRegenerating() {
        val cacheDir = tempFolder.newFolder("detailFrames")
        val cached = File(cacheDir, "stored.mp4.jpg").apply { writeText("jpeg") }
        var generatorCalls = 0
        val loader = DetailFrameLoader(cacheDir) { _, _ ->
            generatorCalls++
            true
        }

        val result = loader.loadOrGenerate(
            videoFile = tempFolder.newFile("stored.mp4"),
            storedName = "stored.mp4"
        )

        assertEquals(cached.absolutePath, result?.absolutePath)
        assertEquals(0, generatorCalls)
    }

    @Test
    fun generatesAndReturnsFileWhenCacheMissing() {
        val cacheDir = File(tempFolder.root, "detailFrames")
        var generatorCalls = 0
        val loader = DetailFrameLoader(cacheDir) { _, output ->
            generatorCalls++
            output.parentFile?.mkdirs()
            output.writeText("jpeg")
            true
        }

        val result = loader.loadOrGenerate(
            videoFile = tempFolder.newFile("stored.mp4"),
            storedName = "stored.mp4"
        )

        assertNotNull(result)
        assertTrue(result!!.exists())
        assertEquals(1, generatorCalls)
    }

    @Test
    fun returnsNullWhenGenerationFails() {
        val loader = DetailFrameLoader(File(tempFolder.root, "detailFrames")) { _, _ -> false }

        assertNull(
            loader.loadOrGenerate(
                videoFile = tempFolder.newFile("bad.mp4"),
                storedName = "bad.mp4"
            )
        )
    }
}
