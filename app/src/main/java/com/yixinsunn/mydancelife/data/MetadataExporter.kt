package com.yixinsunn.mydancelife.data

import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object MetadataExporter {

    private const val MAX_BACKUPS = 7
    private val backupFilePattern = Regex("metadata-\\d+\\.json")
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    fun export(snapshot: MetadataSnapshot, backupDirectory: File): File? {
        return try {
            backupDirectory.mkdirs()
            val file = File(backupDirectory, "metadata-${snapshot.exportedAt}.json")
            val temporaryFile = File(backupDirectory, "${file.name}.tmp")
            temporaryFile.writeText(json.encodeToString(MetadataSnapshot.serializer(), snapshot))
            if (!temporaryFile.renameTo(file)) {
                temporaryFile.delete()
                return null
            }
            pruneOldBackups(backupDirectory)
            file
        } catch (_: Throwable) {
            null
        }
    }

    private fun pruneOldBackups(backupDirectory: File) {
        val backups = backupDirectory
            .listFiles { file -> file.isFile && backupFilePattern.matches(file.name) }
            ?.sortedBy { it.name }
            ?: return
        if (backups.size <= MAX_BACKUPS) return
        backups.take(backups.size - MAX_BACKUPS).forEach { it.delete() }
    }
}
