package com.yixinsunn.mydancelife.data

import java.io.File
import kotlinx.serialization.json.Json

sealed class RestoreResult {
    data class Success(val videoCount: Int) : RestoreResult()
    data object NoBackup : RestoreResult()
    data class Failure(val reason: String) : RestoreResult()
}

object MetadataRestorer {

    private const val CURRENT_SCHEMA_VERSION = 3
    private val backupFilePattern = Regex("metadata-(\\d+)\\.json")
    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun restore(
        backupDirectory: File,
        store: RestoreVideoStore
    ): RestoreResult {
        val backupFiles = findBackupFiles(backupDirectory)
        var lastWriteFailure: String? = null

        for (file in backupFiles) {
            val snapshot = decodeSupportedSnapshot(file) ?: continue
            try {
                store.restoreFull(snapshot)
                return RestoreResult.Success(snapshot.videos.size)
            } catch (throwable: Throwable) {
                lastWriteFailure = "恢复写入失败：${throwable.message}"
            }
        }
        return lastWriteFailure?.let { RestoreResult.Failure(it) } ?: RestoreResult.NoBackup
    }

    fun hasUsableBackup(backupDirectory: File): Boolean =
        findBackupFiles(backupDirectory).any { decodeSupportedSnapshot(it) != null }

    private fun decodeSupportedSnapshot(file: File): MetadataSnapshot? {
        val snapshot = try {
            json.decodeFromString(MetadataSnapshot.serializer(), file.readText())
        } catch (_: Throwable) {
            return null
        }
        if (snapshot.schemaVersion !in 1..CURRENT_SCHEMA_VERSION) return null
        if (snapshot.videos.any { !isSafeStoredName(it.storedName) }) return null
        return snapshot
    }

    private fun isSafeStoredName(name: String): Boolean =
        name.isNotBlank() &&
            name.length <= 255 &&
            name != "." &&
            name != ".." &&
            name.none { it == '/' || it == '\\' || it.code < 0x20 }

    private fun findBackupFiles(backupDirectory: File): List<File> =
        backupDirectory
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
}
