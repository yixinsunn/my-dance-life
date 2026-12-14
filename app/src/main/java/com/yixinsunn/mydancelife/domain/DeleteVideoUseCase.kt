package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.VideoEntity
import java.io.File

sealed class DeleteVideoResult {
    data object Deleted : DeleteVideoResult()
    data object NotFound : DeleteVideoResult()
    data class Quarantined(val path: String) : DeleteVideoResult()
    data class Failure(val reason: String) : DeleteVideoResult()
}

class DeleteVideoUseCase(
    private val findVideo: suspend (Long) -> VideoEntity?,
    private val deleteRow: suspend (Long) -> Unit,
    private val videoFile: (VideoEntity) -> File,
    private val quarantineDirectory: File,
    private val deleteFile: (File) -> Boolean = File::delete,
    private val relatedFiles: (VideoEntity) -> List<File> = { emptyList() }
) {

    suspend fun delete(videoId: Long): DeleteVideoResult {
        val video = findVideo(videoId) ?: return DeleteVideoResult.NotFound

        try {
            deleteRow(videoId)
        } catch (throwable: Throwable) {
            return DeleteVideoResult.Failure("删除记录失败：${throwable.message}")
        }

        val failures = mutableListOf<String>()
        var quarantinedPath: String? = null
        val mainFile = videoFile(video)
        if (mainFile.exists() && !deleteFile(mainFile)) {
            val target = File(quarantineDirectory, mainFile.name)
            if (moveToQuarantine(mainFile, target)) {
                quarantinedPath = target.absolutePath
            } else {
                failures += mainFile.name
            }
        }

        relatedFiles(video).filter { it.exists() }.forEach { file ->
            if (deleteFile(file)) return@forEach
            val typeDirectory = file.parentFile?.name ?: "files"
            val target = File(
                File(quarantineDirectory, "related/$typeDirectory"),
                file.name
            )
            if (moveToQuarantine(file, target)) {
                if (quarantinedPath == null) quarantinedPath = target.absolutePath
            } else {
                failures += file.name
            }
        }

        return when {
            failures.isNotEmpty() -> DeleteVideoResult.Failure(
                "删除失败且无法移入隔离区：${failures.joinToString()}"
            )
            quarantinedPath != null -> DeleteVideoResult.Quarantined(quarantinedPath)
            else -> DeleteVideoResult.Deleted
        }
    }

    private fun moveToQuarantine(file: File, target: File): Boolean = try {
        target.parentFile?.mkdirs()
        file.renameTo(target)
    } catch (_: Throwable) {
        false
    }
}
