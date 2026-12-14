package com.yixinsunn.mydancelife.data

import java.io.File

object FileCopier {

    sealed class Result {
        data class Success(val file: File) : Result()
        data class Failure(val reason: String, val cause: Throwable? = null) : Result()
    }

    fun copy(source: File, targetDirectory: File, storedName: String): Result {
        if (!source.exists() || !source.isFile) {
            return Result.Failure("源文件不存在")
        }
        if (storedName.isBlank()) {
            return Result.Failure("目标文件名为空")
        }
        if (targetDirectory.exists() && !targetDirectory.isDirectory) {
            return Result.Failure("目标目录不可用")
        }

        var temporaryFile: File? = null
        return try {
            if (!targetDirectory.exists() && !targetDirectory.mkdirs()) {
                return Result.Failure("无法创建目标目录")
            }
            temporaryFile = File(targetDirectory, "$storedName.tmp")
            source.inputStream().use { input ->
                temporaryFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (temporaryFile.length() != source.length()) {
                temporaryFile.delete()
                return Result.Failure("复制后文件大小不一致")
            }
            val target = File(targetDirectory, storedName)
            if (target.exists()) {
                temporaryFile.delete()
                return Result.Failure("目标文件已存在")
            }
            if (!temporaryFile.renameTo(target)) {
                temporaryFile.delete()
                return Result.Failure("目标文件落盘失败")
            }
            Result.Success(target)
        } catch (throwable: Throwable) {
            temporaryFile?.delete()
            Result.Failure("复制失败：${throwable.message}", throwable)
        }
    }
}
