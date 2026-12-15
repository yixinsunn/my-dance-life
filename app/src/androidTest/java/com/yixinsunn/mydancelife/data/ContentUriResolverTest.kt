package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContentUriResolverTest {

    @Test
    fun resolvesContentUriToCachedImportSource() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val source = File(context.cacheDir, "picked-video.mp4").apply {
            writeBytes(ByteArray(2048) { it.toByte() })
        }
        val uri = FileProvider.getUriForFile(
            context,
            "com.yixinsunn.mydancelife.debug.fileprovider",
            source
        )
        val before = importCacheFiles(context)

        val resolved = ContentUriResolver(context).resolve(listOf(uri))

        assertEquals(before, importCacheFiles(context))
        assertEquals(1, resolved.size)
        assertEquals("picked-video.mp4", resolved.first().displayName)
        assertEquals(2048L, resolved.first().file.length())
        assertTrue(resolved.first().file.name.endsWith(".mp4"))
    }

    @Test
    fun invalidUriDoesNotFailReadableSiblingOrLeaveCacheFile() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val source = File(context.cacheDir, "sibling-video.mp4").apply {
            writeBytes(ByteArray(2048) { it.toByte() })
        }
        val validUri = FileProvider.getUriForFile(
            context,
            "com.yixinsunn.mydancelife.debug.fileprovider",
            source
        )
        val missing = android.net.Uri.parse("content://invalid/missing")
        val before = importCacheFiles(context)
        val resolver = ContentUriResolver(context)

        val resolved = resolver.resolve(listOf(missing, validUri))

        assertEquals(2, resolved.size)
        assertTrue(runCatching { resolved.first().file }.isFailure)
        assertEquals(2048L, resolved.last().file.length())
        assertEquals(1, resolver.cleanup(resolved))
        assertEquals(before, importCacheFiles(context))
    }

    @Test
    fun cleanupDeletesResolvedCacheFiles() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val source = File(context.cacheDir, "cleanup-video.mp4").apply {
            writeBytes(ByteArray(1024))
        }
        val uri = FileProvider.getUriForFile(
            context,
            "com.yixinsunn.mydancelife.debug.fileprovider",
            source
        )
        val resolver = ContentUriResolver(context)
        val resolved = resolver.resolve(listOf(uri))
        assertTrue(resolved.first().file.exists())

        val deleted = resolver.cleanup(resolved)

        assertEquals(1, deleted)
        assertFalse(resolved.first().file.exists())
    }

    @Test
    fun sanitizesUnsafelyNamespacedExtensionBeforeCreatingCacheFile() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val source = File(context.cacheDir, "picked.mp4;bad").apply {
            writeBytes(ByteArray(1024))
        }
        val uri = FileProvider.getUriForFile(
            context,
            "com.yixinsunn.mydancelife.debug.fileprovider",
            source
        )

        val resolved = ContentUriResolver(context).resolve(listOf(uri))

        assertEquals(1, resolved.size)
        assertEquals("bin", resolved.first().file.extension)
    }

    @Test
    fun rejectsSafCopyWhenCacheAndTargetCopiesCannotBothFit() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val source = File(context.cacheDir, "space-check.mp4").apply {
            writeBytes(ByteArray(2048))
        }
        val uri = FileProvider.getUriForFile(
            context,
            "com.yixinsunn.mydancelife.debug.fileprovider",
            source
        )
        val before = importCacheFiles(context)
        val resolver = ContentUriResolver(
            context,
            availableBytesProvider = { 100L * 1024 * 1024 }
        )

        val resolved = resolver.resolve(listOf(uri))
        val error = runCatching { resolved.first().file }.exceptionOrNull()

        assertTrue(error is InsufficientSpaceException)
        assertEquals(before, importCacheFiles(context))
    }

    private fun importCacheFiles(context: Context): Set<String> =
        context.cacheDir.listFiles()
            ?.filter { it.name.startsWith("import-") }
            ?.map { it.name }
            ?.toSet()
            .orEmpty()
}
