package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.AppDatabase
import com.yixinsunn.mydancelife.data.MetadataRestorer
import com.yixinsunn.mydancelife.data.RestoreResult
import com.yixinsunn.mydancelife.data.RoomRestoreVideoStore
import java.io.File

class DatabaseRecoveryCoordinator(
    private val deleteCorruptDatabase: () -> Unit,
    private val openFreshDatabase: () -> AppDatabase,
    private val backupDirectory: File
) {

    suspend fun recover(): RestoreResult {
        if (!MetadataRestorer.hasUsableBackup(backupDirectory)) {
            return RestoreResult.NoBackup
        }
        deleteCorruptDatabase()
        return MetadataRestorer.restore(
            backupDirectory = backupDirectory,
            store = RoomRestoreVideoStore(openFreshDatabase())
        )
    }
}
