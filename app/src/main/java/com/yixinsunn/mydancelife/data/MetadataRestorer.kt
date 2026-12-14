package com.yixinsunn.mydancelife.data

import java.io.File
import kotlinx.serialization.json.Json

sealed class RestoreResult {
    data class Success(val videoCount: Int) : RestoreResult()
    data object NoBackup : RestoreResult()
    data class Failure(val reason: String) : RestoreResult()
}

object MetadataRestorer {

    private val backupFilePattern = Regex("metadata-(\\d+)\\.json")
    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun restore(
        backupDirectory: File,
        store: RestoreVideoStore
    ): RestoreResult {
        val backupFiles = backupDirectory
            .listFiles()
            ?.mapNotNull { file ->
                backupFilePattern.matchEntire(file.name)?.let { match ->
                    val timestamp = match.groupValues[1].toLongOrNull() ?: return@let null
                    timestamp to file
                }
            }
            ?.sortedByDescending { it.first }
            ?.map { it.second }
            ?: emptyList()

        for (file in backupFiles) {
            val snapshot = try {
                json.decodeFromString(MetadataSnapshot.serializer(), file.readText())
            } catch (_: Throwable) {
                continue
            }
            return try {
                store.clearVideos()
                RestoreResult.Success(store.insertVideos(snapshot.videos))
            } catch (throwable: Throwable) {
                RestoreResult.Failure("恢复写入失败：${throwable.message}")
            }
        }
        return RestoreResult.NoBackup
    }
}
