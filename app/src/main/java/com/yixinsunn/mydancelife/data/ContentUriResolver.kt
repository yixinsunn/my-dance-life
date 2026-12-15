package com.yixinsunn.mydancelife.data

import android.content.Context
import android.net.Uri
import android.os.StatFs
import android.provider.OpenableColumns
import com.yixinsunn.mydancelife.domain.ImportSource
import com.yixinsunn.mydancelife.domain.SpacePolicy
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InsufficientSpaceException : IOException("存储空间不足")

class ContentUriResolver(
    private val context: Context,
    private val availableBytesProvider: () -> Long = {
        StatFs(context.cacheDir.path).availableBytes
    }
) {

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
        val declaredSizeBytes = metadata?.sizeBytes
        return ImportSource(
            displayName = displayName,
            declaredSizeBytes = declaredSizeBytes
        ) {
            copyToCache(uri, displayName, declaredSizeBytes)
        }
    }

    private fun copyToCache(
        uri: Uri,
        displayName: String,
        declaredSizeBytes: Long?
    ): File {
        if (declaredSizeBytes != null &&
            !SpacePolicy.canImportFromSaf(declaredSizeBytes, availableBytesProvider())
        ) {
            throw InsufficientSpaceException()
        }
        val rawExtension = displayName
            .substringAfterLast('.', "")
            .lowercase()
        val extension = rawExtension
            .takeIf { SAFE_EXTENSION.matches(it) }
            ?: if (rawExtension.isBlank()) "mp4" else "bin"
        val cacheFile = File(context.cacheDir, "import-${UUID.randomUUID()}.$extension")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                cacheFile.outputStream().use { output ->
                    val buffer = ByteArray(1024 * 1024)
                    var copied = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        if (read == 0) continue
                        val nextCopied = copied + read
                        val availableAfterChunk = availableBytesProvider() - read
                        if (!SpacePolicy.canImport(nextCopied, availableAfterChunk)) {
                            throw InsufficientSpaceException()
                        }
                        output.write(buffer, 0, read)
                        copied = nextCopied
                    }
                }
            } ?: throw IOException("无法打开文件")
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
