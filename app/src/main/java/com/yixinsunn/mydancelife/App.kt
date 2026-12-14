package com.yixinsunn.mydancelife

import android.app.Application
import com.yixinsunn.mydancelife.data.DatabaseFactory
import com.yixinsunn.mydancelife.data.IntegrityChecker
import com.yixinsunn.mydancelife.data.MetadataExporter
import com.yixinsunn.mydancelife.data.MetadataSnapshot
import com.yixinsunn.mydancelife.data.MetadataSnapshotFactory
import com.yixinsunn.mydancelife.data.VideoExport
import com.yixinsunn.mydancelife.data.ExportCadence
import com.yixinsunn.mydancelife.domain.OrphanScanner
import com.yixinsunn.mydancelife.domain.StartupCoordinator
import com.yixinsunn.mydancelife.util.CrashLogger
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class App : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val exportMutex = Mutex()

    val database by lazy { DatabaseFactory.create(this) }

    val databaseHealthy = MutableStateFlow<Boolean?>(null)

    override fun onCreate() {
        super.onCreate()
        CrashLogger.install(File(filesDir, "logs"))
        applicationScope.launch {
            val healthy = StartupCoordinator(
                integrityCheck = {
                    IntegrityChecker.check(getDatabasePath(DatabaseFactory.DEFAULT_NAME))
                },
                loadKnownVideos = {
                    database.videoDao().getAll().map { it.storedName }.toSet()
                },
                scanOrphans = { knownVideos ->
                    OrphanScanner.scan(
                        videosDirectory = File(filesDir, "videos"),
                        thumbnailsDirectory = File(filesDir, "thumbnails"),
                        knownVideoNames = knownVideos,
                        quarantineDirectory = File(filesDir, "quarantine"),
                        detailFramesDirectory = File(filesDir, "detailFrames")
                    )
                },
                exportIfNeeded = {
                    if (ExportCadence.shouldExportToday(
                            File(filesDir, "backup"),
                            System.currentTimeMillis()
                        )
                    ) {
                        launchMetadataExport()
                    }
                }
            ).run()
            databaseHealthy.value = healthy
        }
    }

    fun requestMetadataExport() {
        if (databaseHealthy.value != true) return
        launchMetadataExport()
    }

    private fun launchMetadataExport() {
        applicationScope.launch {
            exportMutex.withLock {
                val snapshot = MetadataSnapshotFactory.build(
                    database = database,
                    exportedAt = System.currentTimeMillis()
                )
                MetadataExporter.export(snapshot, File(filesDir, "backup"))
            }
        }
    }

    fun markDatabaseHealthy() {
        databaseHealthy.value = true
    }
}
