package com.yixinsunn.mydancelife

import android.app.Application
import com.yixinsunn.mydancelife.data.DatabaseFactory
import com.yixinsunn.mydancelife.data.IntegrityChecker
import com.yixinsunn.mydancelife.data.MetadataExporter
import com.yixinsunn.mydancelife.data.MetadataSnapshot
import com.yixinsunn.mydancelife.data.VideoExport
import com.yixinsunn.mydancelife.data.ExportCadence
import com.yixinsunn.mydancelife.domain.OrphanScanner
import com.yixinsunn.mydancelife.util.CrashLogger
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class App : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { DatabaseFactory.create(this) }

    @Volatile
    var databaseHealthy: Boolean? = null
        private set

    override fun onCreate() {
        super.onCreate()
        CrashLogger.install(File(filesDir, "logs"))
        applicationScope.launch {
            databaseHealthy = IntegrityChecker.check(
                getDatabasePath(DatabaseFactory.DEFAULT_NAME)
            )
            val knownVideos = database.videoDao().getAll().map { it.storedName }.toSet()
            OrphanScanner.scan(
                videosDirectory = File(filesDir, "videos"),
                thumbnailsDirectory = File(filesDir, "thumbnails"),
                knownVideoNames = knownVideos,
                quarantineDirectory = File(filesDir, "quarantine")
            )
            if (ExportCadence.shouldExportToday(File(filesDir, "backup"), System.currentTimeMillis())) {
                requestMetadataExport()
            }
        }
    }

    fun requestMetadataExport() {
        applicationScope.launch {
            val snapshot = MetadataSnapshot(
                schemaVersion = 1,
                exportedAt = System.currentTimeMillis(),
                videos = database.videoDao().getAll().map { video ->
                    VideoExport(
                        id = video.id,
                        storedName = video.storedName,
                        originalName = video.originalName,
                        durationMs = video.durationMs,
                        sizeBytes = video.sizeBytes,
                        takenAt = video.takenAt,
                        importedAt = video.importedAt,
                        mimeType = video.mimeType,
                        codec = video.codec,
                        frameRate = video.frameRate,
                        frameRateMode = video.frameRateMode,
                        thumbPath = video.thumbPath
                    )
                }
            )
            MetadataExporter.export(snapshot, File(filesDir, "backup"))
        }
    }

    fun markDatabaseHealthy() {
        databaseHealthy = true
    }
}
