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
    private val deleteFile: (File) -> Boolean = File::delete
) {

    suspend fun delete(videoId: Long): DeleteVideoResult {
        val video = findVideo(videoId) ?: return DeleteVideoResult.NotFound

        try {
            deleteRow(videoId)
        } catch (throwable: Throwable) {
            return DeleteVideoResult.Failure("删除记录失败：${throwable.message}")
        }

        val file = videoFile(video)
        if (!file.exists()) return DeleteVideoResult.Deleted
        if (deleteFile(file)) return DeleteVideoResult.Deleted

        return try {
            quarantineDirectory.mkdirs()
            val quarantineTarget = File(quarantineDirectory, file.name)
            if (file.renameTo(quarantineTarget)) {
                DeleteVideoResult.Quarantined(quarantineTarget.absolutePath)
            } else {
                DeleteVideoResult.Failure("文件删除失败且无法移入隔离区")
            }
        } catch (throwable: Throwable) {
            DeleteVideoResult.Failure("隔离失败：${throwable.message}")
        }
    }
}
