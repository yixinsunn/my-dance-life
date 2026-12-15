package com.yixinsunn.mydancelife.data

import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ExportCadenceTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val zone = ZoneId.of("Asia/Shanghai")

    @Test
    fun exportsWhenNoBackupExists() {
        val backupDirectory = tempFolder.newFolder("backup")

        assertTrue(ExportCadence.shouldExportToday(backupDirectory, now = 1_000L, zone = zone))
    }

    @Test
    fun skipsWhenBackupExistsForSameDay() {
        val backupDirectory = tempFolder.newFolder("backup")
        val now = timestampFor(LocalDate.of(2026, 12, 14))
        File(backupDirectory, "metadata-$now.json").writeText("{}")

        assertFalse(ExportCadence.shouldExportToday(backupDirectory, now, zone))
    }

    @Test
    fun exportsWhenLatestBackupIsFromPreviousDay() {
        val backupDirectory = tempFolder.newFolder("backup")
        val yesterday = timestampFor(LocalDate.of(2026, 12, 13))
        File(backupDirectory, "metadata-$yesterday.json").writeText("{}")

        assertTrue(
            ExportCadence.shouldExportToday(
                backupDirectory,
                timestampFor(LocalDate.of(2026, 12, 14)),
                zone
            )
        )
    }

    private fun timestampFor(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()
}
