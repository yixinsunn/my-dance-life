package com.yixinsunn.mydancelife.domain

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class QuarantineManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun listsAndClearsQuarantinedFiles() {
        val quarantine = File(tempFolder.root, "quarantine").apply { mkdirs() }
        File(quarantine, "videos").mkdirs()
        File(quarantine, "videos/a.mp4").writeText("a")
        File(quarantine, "b.mp4").writeText("b")

        val listed = QuarantineManager.list(quarantine)
        val cleared = QuarantineManager.clear(quarantine)

        assertEquals(2, listed.size)
        assertEquals(2, cleared)
        assertTrue(QuarantineManager.list(quarantine).isEmpty())
    }
}
