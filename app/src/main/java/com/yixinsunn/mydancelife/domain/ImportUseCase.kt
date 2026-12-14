package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.FileCopier
import com.yixinsunn.mydancelife.data.FormatProbe
import com.yixinsunn.mydancelife.data.MetadataExtractor
import com.yixinsunn.mydancelife.data.RawVideoMetadata
import com.yixinsunn.mydancelife.data.ThumbnailGenerator
import com.yixinsunn.mydancelife.data.VideoFormat
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed class ImportResult {
    data class Success(val videoId: Long, val storedName: String) : ImportResult()
    data class Duplicate(val existingCount: Int) : ImportResult()
    data class Failure(
        val reason: ImportFailureReason,
        val detail: String? = null
    ) : ImportResult()
}

enum class ImportFailureReason {
    SOURCE_MISSING,
    UNSUPPORTED_FORMAT,
    INSUFFICIENT_SPACE,
    METADATA_FAILED,
    COPY_FAILED,
    RECORD_FAILED
}

class ImportUseCase(
    private val videosDirectory: File,
    private val availableBytesProvider: () -> Long,
    private val store: ImportVideoStore,
    private val probe: (File) -> VideoFormat? = FormatProbe::probe,
    private val extractMetadata: (File) -> RawVideoMetadata? = MetadataExtractor::extract,
    private val importedAtProvider: () -> Long = System::currentTimeMillis,
    private val now: () -> Long = System::currentTimeMillis,
    private val thumbnailsDirectory: File? = null,
    private val thumbnailGenerator: (File, File) -> Boolean = ThumbnailGenerator::generate,
    private val storedNameFactory: (String) -> String = { extension ->
        "${UUID.randomUUID()}.$extension"
    }
) {
    private val importMutex = Mutex()

    suspend fun import(
        source: File,
        originalName: String,
        allowDuplicate: Boolean = false
    ): ImportResult = importMutex.withLock {
        withContext(Dispatchers.IO) {
            importInternal(source, originalName, allowDuplicate)
        }
    }

    private suspend fun importInternal(
        source: File,
        originalName: String,
        allowDuplicate: Boolean
    ): ImportResult {
        if (!source.exists() || !source.isFile) {
            return ImportResult.Failure(ImportFailureReason.SOURCE_MISSING)
        }

        val format = probe(source)
            ?: return ImportResult.Failure(ImportFailureReason.UNSUPPORTED_FORMAT)
        if (!ImportFormatPolicy.isSupported(format.containerExtension, format.videoMime)) {
            return ImportResult.Failure(
                ImportFailureReason.UNSUPPORTED_FORMAT,
                "容器或编码不在支持清单内"
            )
        }

        val sizeBytes = source.length()
        if (!SpacePolicy.canImport(sizeBytes, availableBytesProvider())) {
            return ImportResult.Failure(ImportFailureReason.INSUFFICIENT_SPACE)
        }

        // 去重需要时长，因此在复制前从源文件读取元数据。
        val raw = extractMetadata(source)
            ?: return ImportResult.Failure(ImportFailureReason.METADATA_FAILED)
        val duplicates = store.findDuplicates(sizeBytes, raw.durationMs)
        if (duplicates.isNotEmpty() && !allowDuplicate) {
            return ImportResult.Duplicate(duplicates.size)
        }

        val storedName = storedNameFactory(format.containerExtension)
        val copiedFile = when (val copy = FileCopier.copy(source, videosDirectory, storedName)) {
            is FileCopier.Result.Success -> copy.file
            is FileCopier.Result.Failure -> return ImportResult.Failure(
                ImportFailureReason.COPY_FAILED,
                copy.reason
            )
        }

        return try {
            val videoId = store.record(
                raw = raw,
                storedName = storedName,
                originalName = originalName,
                sizeBytes = sizeBytes,
                mimeType = format.videoMime,
                codec = format.videoMime,
                importedAt = importedAtProvider(),
                now = now()
            )
            if (thumbnailsDirectory != null) {
                try {
                    thumbnailsDirectory.mkdirs()
                    val thumbFile = File(thumbnailsDirectory, "$storedName.jpg")
                    if (thumbnailGenerator(copiedFile, thumbFile)) {
                        store.updateThumbPath(videoId, thumbFile.absolutePath)
                    }
                } catch (_: Throwable) {
                    // 缩略图失败不阻塞导入
                }
            }
            ImportResult.Success(videoId, storedName)
        } catch (throwable: Throwable) {
            copiedFile.delete()
            ImportResult.Failure(ImportFailureReason.RECORD_FAILED, throwable.message)
        }
    }
}
