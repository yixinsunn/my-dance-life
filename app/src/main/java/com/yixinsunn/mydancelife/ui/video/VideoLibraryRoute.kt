package com.yixinsunn.mydancelife.ui.video

import android.os.StatFs
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.data.ContentUriResolver
import com.yixinsunn.mydancelife.data.RoomImportVideoStore
import com.yixinsunn.mydancelife.data.RoomRestoreVideoStore
import com.yixinsunn.mydancelife.data.MetadataRestorer
import com.yixinsunn.mydancelife.data.RoomTimelineNoteRepository
import com.yixinsunn.mydancelife.domain.BatchImportCoordinator
import com.yixinsunn.mydancelife.domain.BatchUiState
import com.yixinsunn.mydancelife.domain.DeleteVideoUseCase
import com.yixinsunn.mydancelife.domain.ImportSource
import com.yixinsunn.mydancelife.domain.ImportUseCase
import com.yixinsunn.mydancelife.domain.QuarantineManager
import com.yixinsunn.mydancelife.domain.RestoreGate
import com.yixinsunn.mydancelife.domain.TimelineNoteUseCase
import com.yixinsunn.mydancelife.domain.VideoListItem
import com.yixinsunn.mydancelife.data.VideoEntity
import com.yixinsunn.mydancelife.ui.import.BatchImportScreen
import com.yixinsunn.mydancelife.ui.import.DedupeDialog
import com.yixinsunn.mydancelife.ui.settings.QuarantineScreen
import com.yixinsunn.mydancelife.ui.player.PlayerScreen
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flowOf

@Composable
fun VideoLibraryRoute() {
    val context = LocalContext.current
    val app = context.applicationContext as App
    val videoFlow = remember { app.database.videoDao().getAllFlow() }
    val videos by videoFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val resolver = remember { ContentUriResolver(context) }
    val importUseCase = remember {
        ImportUseCase(
            videosDirectory = File(app.filesDir, "videos"),
            availableBytesProvider = { StatFs(app.filesDir.path).availableBytes },
            store = RoomImportVideoStore(app.database.videoDao()),
            thumbnailsDirectory = File(app.filesDir, "thumbnails")
        )
    }
    val deleteUseCase = remember {
        DeleteVideoUseCase(
            findVideo = { videoId -> app.database.videoDao().getById(videoId) },
            deleteRow = { videoId -> app.database.videoDao().deleteById(videoId) },
            videoFile = { video -> File(File(app.filesDir, "videos"), video.storedName) },
            quarantineDirectory = File(app.filesDir, "quarantine")
        )
    }
    val timelineNoteRepository = remember {
        RoomTimelineNoteRepository(app.database.timelineNoteDao())
    }
    val timelineNoteUseCase = remember {
        TimelineNoteUseCase(app.database.timelineNoteDao())
    }

    var batchState by remember { mutableStateOf<BatchUiState?>(null) }
    var pendingDelete by remember { mutableStateOf<VideoEntity?>(null) }
    var playingVideo by remember { mutableStateOf<VideoEntity?>(null) }
    var showQuarantine by remember { mutableStateOf(false) }
    var quarantineEntries by remember { mutableStateOf(emptyList<String>()) }
    var pendingDuplicate by remember { mutableStateOf<ImportSource?>(null) }
    var pendingDecision by remember { mutableStateOf<CompletableDeferred<Boolean>?>(null) }
    var importJob by remember { mutableStateOf<Job?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (!uris.isNullOrEmpty()) {
            importJob = scope.launch {
                val sources = resolver.resolve(uris)
                if (sources.isNotEmpty()) {
                    val coordinator = BatchImportCoordinator(
                        importOne = { source, allowDuplicate ->
                            importUseCase.import(
                                source = source.file,
                                originalName = source.displayName,
                                allowDuplicate = allowDuplicate
                            )
                        },
                        duplicateDecision = { source ->
                            val decision = CompletableDeferred<Boolean>()
                            pendingDuplicate = source
                            pendingDecision = decision
                            decision.await().also {
                                pendingDuplicate = null
                                pendingDecision = null
                            }
                        }
                    )
                    coordinator.run(sources).collect { state ->
                        batchState = state
                        if (state.finished) {
                            app.requestMetadataExport()
                        }
                    }
                }
            }
        }
    }

    val quarantineDirectory = remember { File(app.filesDir, "quarantine") }
    val backupDirectory = remember { File(app.filesDir, "backup") }
    val currentBatchState = batchState
    val currentPlayingVideo = playingVideo
    if (currentPlayingVideo != null) {
        val timelineNotes by remember(currentPlayingVideo.id) {
            timelineNoteRepository.observe(currentPlayingVideo.id)
        }.collectAsState(initial = emptyList())
        PlayerScreen(
            videoPath = File(
                File(app.filesDir, "videos"),
                currentPlayingVideo.storedName
            ).absolutePath,
            onBack = { playingVideo = null },
            frameRate = currentPlayingVideo.frameRate,
            frameRateMode = currentPlayingVideo.frameRateMode,
            timelineNotes = timelineNotes,
            onCreateNote = { positionMs, content ->
                scope.launch {
                    timelineNoteUseCase.create(
                        videoId = currentPlayingVideo.id,
                        positionMs = positionMs,
                        content = content
                    )
                }
            },
            onDelete = {
                scope.launch {
                    deleteUseCase.delete(currentPlayingVideo.id)
                    app.requestMetadataExport()
                    playingVideo = null
                }
            }
        )
    } else if (showQuarantine) {
        QuarantineScreen(
            entries = quarantineEntries,
            onClear = {
                QuarantineManager.clear(quarantineDirectory)
                quarantineEntries = emptyList()
            },
            onBack = { showQuarantine = false }
        )
    } else if (currentBatchState != null) {
        BatchImportScreen(
            state = currentBatchState,
            onCancel = {
                importJob?.cancel()
                batchState = null
            },
            onDone = { batchState = null }
        )
    } else {
        VideoLibraryScreen(
            items = videos.map { video ->
                VideoListItem(
                    id = video.id,
                    displayName = video.originalName,
                    durationMs = video.durationMs,
                    thumbPath = video.thumbPath
                )
            },
            onImport = { launcher.launch(arrayOf("video/*")) },
            onVideoClick = { videoId ->
                playingVideo = videos.find { it.id == videoId }
            },
            onVideoLongClick = { videoId ->
                pendingDelete = videos.find { it.id == videoId }
            },
            onOpenQuarantine = {
                quarantineEntries = QuarantineManager.list(quarantineDirectory)
                showQuarantine = true
            },
            restoreAvailability = RestoreGate.evaluate(
                databaseHealthy = app.databaseHealthy,
                videoCount = videos.size,
                hasBackup = backupDirectory.listFiles()?.isNotEmpty() == true
            ),
            onRestoreMetadata = {
                scope.launch {
                    MetadataRestorer.restore(
                        backupDirectory = backupDirectory,
                        store = RoomRestoreVideoStore(app.database.videoDao())
                    )
                    app.markDatabaseHealthy()
                    app.requestMetadataExport()
                }
            }
        )
    }

    pendingDuplicate?.let { source ->
        DedupeDialog(
            originalName = source.displayName,
            onSkip = { pendingDecision?.complete(false) },
            onImportAnyway = { pendingDecision?.complete(true) }
        )
    }

    pendingDelete?.let { video ->
        DeleteVideoDialog(
            videoName = video.originalName,
            onConfirm = {
                scope.launch {
                    deleteUseCase.delete(video.id)
                    app.requestMetadataExport()
                    pendingDelete = null
                }
            },
            onCancel = { pendingDelete = null }
        )
    }
}
