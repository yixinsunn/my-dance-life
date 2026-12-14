package com.yixinsunn.mydancelife.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.yixinsunn.mydancelife.domain.ImportSource
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContentUriResolver(private val context: Context) {

    suspend fun resolve(uris: List<Uri>): List<ImportSource> = withContext(Dispatchers.IO) {
        uris.mapNotNull { uri ->
            runCatching { resolveOne(uri) }.getOrNull()
        }
    }

    fun cleanup(sources: List<ImportSource>): Int =
        sources.count { source -> source.file.exists() && source.file.delete() }

    private fun resolveOne(uri: Uri): ImportSource? {
        val displayName = queryDisplayName(uri)
            ?: "video-${UUID.randomUUID()}.mp4"
        val extension = displayName
            .substringAfterLast('.', "")
            .takeIf { it.isNotBlank() }
            ?: "mp4"
        val cacheFile = File(context.cacheDir, "import-${UUID.randomUUID()}.$extension")
        val copied = context.contentResolver.openInputStream(uri)?.use { input ->
            cacheFile.outputStream().use { output ->
                input.copyTo(output)
            }
            true
        } ?: false
        return if (copied) ImportSource(displayName, cacheFile) else null
    }

    private fun queryDisplayName(uri: Uri): String? =
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
}
