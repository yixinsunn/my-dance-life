package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.AppDatabase
import com.yixinsunn.mydancelife.data.MetadataRestorer
import com.yixinsunn.mydancelife.data.RestoreResult
import com.yixinsunn.mydancelife.data.RoomRestoreVideoStore
import java.io.File

class DatabaseRecoveryCoordinator(
    private val openFreshDatabase: () -> AppDatabase,
    private val backupDirectory: File,
    private val closeFreshDatabase: (AppDatabase) -> Unit = {},
    private val cleanupFreshDatabase: () -> Unit = {},
    private val promoteFreshDatabase: () -> Unit = {}
) {

    suspend fun recover(): RestoreResult {
        if (!MetadataRestorer.hasUsableBackup(backupDirectory)) {
            return RestoreResult.NoBackup
        }
        val fresh = try {
            openFreshDatabase()
        } catch (throwable: Throwable) {
            return RestoreResult.Failure("无法创建恢复临时库：${throwable.message}")
        }
        val result = MetadataRestorer.restore(
            backupDirectory = backupDirectory,
            store = RoomRestoreVideoStore(fresh)
        )
        if (result !is RestoreResult.Success) {
            runCatching { closeFreshDatabase(fresh) }
            runCatching { cleanupFreshDatabase() }
            return result
        }
        val closeResult = runCatching { closeFreshDatabase(fresh) }
        if (closeResult.isFailure) {
            return RestoreResult.Failure(
                "关闭恢复临时库失败：${closeResult.exceptionOrNull()?.message}"
            )
        }
        return try {
            promoteFreshDatabase()
            result
        } catch (throwable: Throwable) {
            RestoreResult.Failure("恢复库切换失败：${throwable.message}")
        }
    }
}
