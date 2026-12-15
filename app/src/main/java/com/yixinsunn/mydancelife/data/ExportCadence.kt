package com.yixinsunn.mydancelife.data

import java.io.File
import java.time.Instant
import java.time.ZoneId

object ExportCadence {

    private val backupFilePattern = Regex("metadata-(\\d+)\\.json")

    fun shouldExportToday(
        backupDirectory: File,
        now: Long,
        zone: ZoneId = ZoneId.systemDefault()
    ): Boolean {
        val latestExportAt = backupDirectory
            .listFiles()
            ?.mapNotNull { file ->
                backupFilePattern.matchEntire(file.name)?.groupValues?.getOrNull(1)?.toLongOrNull()
            }
            ?.maxOrNull()
            ?: return true

        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val latestDate = Instant.ofEpochMilli(latestExportAt).atZone(zone).toLocalDate()
        return latestDate != today
    }
}
