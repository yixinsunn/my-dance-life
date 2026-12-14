package com.yixinsunn.mydancelife.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.yixinsunn.mydancelife.domain.ImportSource
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContentUriResolver(private val context: Context) {

    suspend fun resolve(uris: List<Uri>): List<ImportSource> = withContext(Dispatchers.IO) {
        uris.map { uri -> createSource(uri) }
    }

    fun cleanup(sources: List<ImportSource>): Int =
        sources.count { source ->
            source.existingFileOrNull()?.let { file -> file.exists() && file.delete() } == true
        }

    private fun createSource(uri: Uri): ImportSource {
        val metadata = queryMetadata(uri)
        val displayName = metadata?.displayName
            ?.takeIf { it.isNotBlank() }
            ?: "video-${UUID.randomUUID()}.mp4"
        return ImportSource(
            displayName = displayName,
            declaredSizeBytes = metadata?.sizeBytes
        ) {
            copyToCache(uri, displayName)
        }
    }

    private fun copyToCache(uri: Uri, displayName: String): File {
        val rawExtension = displayName
            .substringAfterLast('.', "")
            .lowercase()
        val extension = rawExtension
            .takeIf { SAFE_EXTENSION.matches(it) }
            ?: if (rawExtension.isBlank()) "mp4" else "bin"
        val cacheFile = File(context.cacheDir, "import-${UUID.randomUUID()}.$extension")
        try {
            val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                cacheFile.outputStream().use { output ->
                    input.copyTo(output)
                }
                true
            } ?: false
            if (!copied) throw IOException("无法打开文件")
            return cacheFile
        } catch (throwable: Throwable) {
            cacheFile.delete()
            throw throwable
        }
    }

    private fun queryMetadata(uri: Uri): UriMetadata? = try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            val name = cursor.getString(0)
            val size = cursor.getColumnIndex(OpenableColumns.SIZE)
                .takeIf { it >= 0 && !cursor.isNull(it) }
                ?.let { cursor.getLong(it) }
                ?.takeIf { it > 0L }
            UriMetadata(name, size)
        }
    } catch (_: Throwable) {
        null
    }

    private data class UriMetadata(
        val displayName: String?,
        val sizeBytes: Long?
    )

    private companion object {
        val SAFE_EXTENSION = Regex("[a-z0-9]{1,8}")
    }
}
