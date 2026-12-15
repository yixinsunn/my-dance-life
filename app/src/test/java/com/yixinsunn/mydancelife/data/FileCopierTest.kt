package com.yixinsunn.mydancelife.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileCopierTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun copiesFileWithMatchingSizeAndNoTemporaryRemainder() {
        val source = tempFolder.newFile("source.mp4").apply {
            writeBytes(ByteArray(1024) { it.toByte() })
        }
        val targetDirectory = tempFolder.newFolder("videos")

        val result = FileCopier.copy(source, targetDirectory, "abc.mp4")

        assertTrue(result is FileCopier.Result.Success)
        val target = (result as FileCopier.Result.Success).file
        assertEquals(source.length(), target.length())
        assertFalse(File(targetDirectory, "abc.mp4.tmp").exists())
    }

    @Test
    fun failureLeavesNoTemporaryFile() {
        val source = tempFolder.newFile("source.mp4").apply { writeText("data") }
        val notADirectory = tempFolder.newFile("videos")

        val result = FileCopier.copy(source, notADirectory, "abc.mp4")

        assertTrue(result is FileCopier.Result.Failure)
        assertFalse(File(notADirectory, "abc.mp4.tmp").exists())
    }

    @Test
    fun rejectsMissingSource() {
        val targetDirectory = tempFolder.newFolder("videos")

        val result = FileCopier.copy(
            File(tempFolder.root, "missing.mp4"),
            targetDirectory,
            "abc.mp4"
        )

        assertTrue(result is FileCopier.Result.Failure)
    }
}
