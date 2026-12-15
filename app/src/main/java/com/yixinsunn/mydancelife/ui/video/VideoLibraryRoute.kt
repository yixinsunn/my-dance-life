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
import com.yixinsunn.mydancelife.data.DatabaseContentProbe
import com.yixinsunn.mydancelife.data.RoomImportVideoStore
import com.yixinsunn.mydancelife.data.RoomRestoreVideoStore
import com.yixinsunn.mydancelife.data.MetadataRestorer
import com.yixinsunn.mydancelife.data.RoomTimelineNoteRepository
import com.yixinsunn.mydancelife.data.DetailFrameLoader
import com.yixinsunn.mydancelife.domain.BatchImportCoordinator
import com.yixinsunn.mydancelife.domain.BatchUiState
import com.yixinsunn.mydancelife.domain.Album
import com.yixinsunn.mydancelife.domain.AlbumTreeFlattener
import com.yixinsunn.mydancelife.domain.DeleteVideoUseCase
import com.yixinsunn.mydancelife.domain.DeleteVideoResult
import com.yixinsunn.mydancelife.domain.ImportSource
import com.yixinsunn.mydancelife.domain.ImportUseCase
import com.yixinsunn.mydancelife.domain.ImportFailureReason
import com.yixinsunn.mydancelife.domain.ImportResult
import com.yixinsunn.mydancelife.domain.LatestCoroutineLauncher
import com.yixinsunn.mydancelife.domain.PendingImportDecision
import com.yixinsunn.mydancelife.domain.QuarantineManager
import com.yixinsunn.mydancelife.domain.RestoreGate
import com.yixinsunn.mydancelife.domain.SpacePolicy
import com.yixinsunn.mydancelife.domain.TimelineNoteUseCase
import com.yixinsunn.mydancelife.domain.VideoListItem
import com.yixinsunn.mydancelife.domain.Tag
import com.yixinsunn.mydancelife.domain.RichTextHtml
import com.yixinsunn.mydancelife.domain.AlbumUseCase
import com.yixinsunn.mydancelife.domain.GlobalNoteUseCase
import com.yixinsunn.mydancelife.domain.TagUseCase
import com.yixinsunn.mydancelife.domain.TagMutationResult
import com.yixinsunn.mydancelife.domain.VideoSearchResult
import com.yixinsunn.mydancelife.domain.VideoSearchUseCase
import com.yixinsunn.mydancelife.data.VideoEntity
import com.yixinsunn.mydancelife.ui.import.BatchImportScreen
import com.yixinsunn.mydancelife.ui.import.DedupeDialog
import com.yixinsunn.mydancelife.ui.settings.QuarantineScreen
import com.yixinsunn.mydancelife.ui.settings.SettingsScreen
import com.yixinsunn.mydancelife.ui.tags.TagManagementRoute
import com.yixinsunn.mydancelife.ui.player.PlayerScreen
import com.yixinsunn.mydancelife.ui.albums.AlbumBrowseScreen
import com.yixinsunn.mydancelife.ui.detail.VideoDetailScreen
import com.yixinsunn.mydancelife.ui.detail.VideoDetailUi
import com.yixinsunn.mydancelife.ui.search.VideoSearchScreen
import java.io.File
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flowOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.yixinsunn.mydancelife.data.DatabaseFactory
import com.yixinsunn.mydancelife.data.DatabasePromoter
import com.yixinsunn.mydancelife.data.InsufficientSpaceException
import com.yixinsunn.mydancelife.data.RestoreResult
import com.yixinsunn.mydancelife.domain.DatabaseRecoveryCoordinator
import com.yixinsunn.mydancelife.ui.settings.RestoreAction
import androidx.room.RoomDatabase

@Composable
fun VideoLibraryRoute() {
    val context = LocalContext.current
    val app = context.applicationContext as App
    val healthy by app.databaseHealthy.collectAsState()
    when (healthy) {
        null -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("正在检查数据…")
        }
        false -> CorruptDatabaseRecoveryScreen(app)
        true -> VideoLibraryContent(app)
    }
}

@Composable
private fun CorruptDatabaseRecoveryScreen(app: App) {
    val scope = rememberCoroutineScope()
    val backupDirectory = remember { File(app.filesDir, "backup") }
    val hasBackup = remember { backupDirectory.listFiles()?.isNotEmpty() == true }
    var recoveryMessage by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("数据库已损坏", style = MaterialTheme.typography.titleLarge)
        if (hasBackup) {
            Text("可从最近的元数据备份恢复（视频文件本身不受影响）")
            RestoreAction(
                availability = RestoreGate.evaluate(
                    databaseHealthy = false,
                    hasAnyContent = false,
                    hasBackup = true
                ),
                onRestore = {
                    scope.launch {
                        val result = DatabaseRecoveryCoordinator(
                            openFreshDatabase = {
                                app.deleteDatabase(RECOVERY_DATABASE_NAME)
                                DatabaseFactory.create(
                                    app,
                                    RECOVERY_DATABASE_NAME,
                                    RoomDatabase.JournalMode.TRUNCATE
                                )
                            },
                            backupDirectory = backupDirectory,
                            closeFreshDatabase = { it.close() },
                            cleanupFreshDatabase = {
                                app.deleteDatabase(RECOVERY_DATABASE_NAME)
                            },
                            promoteFreshDatabase = {
                                DatabasePromoter.promote(
                                    candidate = app.getDatabasePath(RECOVERY_DATABASE_NAME),
                                    target = app.getDatabasePath(DatabaseFactory.DEFAULT_NAME)
                                )
                            }
                        ).recover()
                        recoveryMessage = when (result) {
                            is RestoreResult.Success -> {
                                app.markDatabaseHealthy()
                                app.requestMetadataExport()
                                null
                            }
                            RestoreResult.NoBackup -> "没有可用的元数据备份"
                            is RestoreResult.Failure -> result.reason
                        }
                    }
                }
            )
        } else {
            Text("没有可用的元数据备份，无法恢复")
        }
        if (recoveryMessage != null) {
            Text(
                text = recoveryMessage!!,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun VideoLibraryContent(app: App) {
    val context = LocalContext.current
    val databaseHealthy by app.databaseHealthy.collectAsState()
    val allVideosFlow = remember { app.database.videoDao().getAllFlow() }
    val allVideos by allVideosFlow.collectAsState(initial = emptyList())
    val albums by remember { app.database.albumDao().observeAll() }
        .collectAsState(initial = emptyList())
    var selectedAlbumId by remember { mutableStateOf<Long?>(null) }
    val videosFlow = remember(selectedAlbumId) {
        when (val albumId = selectedAlbumId) {
            null -> flowOf(emptyList())
            ALL_VIDEOS_ALBUM_ID -> app.database.videoDao().getAllFlow()
            else -> app.database.albumDao().observeVideosForAlbum(albumId)
        }
    }
    val videos by videosFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val searchLauncher = remember { LatestCoroutineLauncher() }
    val importDecision = remember { PendingImportDecision() }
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
            quarantineDirectory = File(app.filesDir, "quarantine"),
            relatedFiles = { video ->
                listOf(
                    File(File(app.filesDir, "thumbnails"), "${video.storedName}.jpg"),
                    File(File(app.filesDir, "detailFrames"), "${video.storedName}.jpg")
                )
            }
        )
    }
    val timelineNoteRepository = remember {
        RoomTimelineNoteRepository(app.database.timelineNoteDao())
    }
    val timelineNoteUseCase = remember {
        TimelineNoteUseCase(app.database.timelineNoteDao())
    }
    val tagUseCase = remember { TagUseCase(app.database.tagDao()) }
    val albumUseCase = remember { AlbumUseCase(app.database.albumDao()) }
    val globalNoteUseCase = remember { GlobalNoteUseCase(app.database.globalNoteDao()) }
    val detailFrameLoader = remember { DetailFrameLoader(File(app.filesDir, "detailFrames")) }
    val videoSearchUseCase = remember { VideoSearchUseCase(app.database.videoSearchDao()) }
    val allTags by remember { app.database.tagDao().observeAll() }
        .collectAsState(initial = emptyList())
    val freeNotes by remember { app.database.freeNoteDao().observeAll() }
        .collectAsState(initial = emptyList())
    val plans by remember { app.database.planDao().observeAll() }
        .collectAsState(initial = emptyList())

    var batchState by remember { mutableStateOf<BatchUiState?>(null) }
    var pendingDelete by remember { mutableStateOf<VideoEntity?>(null) }
    var playingVideo by remember { mutableStateOf<VideoEntity?>(null) }
    var selectedVideoId by remember { mutableStateOf<Long?>(null) }
    var showQuarantine by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showTagManagement by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<VideoSearchResult?>(null) }
    var pendingSeekMs by remember { mutableStateOf(0L) }
    var quarantineEntries by remember { mutableStateOf(emptyList<String>()) }
    var pendingDuplicate by remember { mutableStateOf<ImportSource?>(null) }
    var importJob by remember { mutableStateOf<Job?>(null) }
    var restoreMessage by remember { mutableStateOf<String?>(null) }
    var deleteMessage by remember { mutableStateOf<String?>(null) }
    var restoreContentLoaded by remember { mutableStateOf(false) }
    var restoreHasAnyContent by remember { mutableStateOf(false) }
    var restoreCheckGeneration by remember { mutableStateOf(0) }

    fun refreshRestoreState() {
        val generation = ++restoreCheckGeneration
        restoreContentLoaded = false
        scope.launch {
            val hasAnyContent = withContext(Dispatchers.IO) {
                DatabaseContentProbe.hasAnyContent(app.database)
            }
            withContext(Dispatchers.Main.immediate) {
                if (generation == restoreCheckGeneration) {
                    restoreHasAnyContent = hasAnyContent
                    restoreContentLoaded = true
                }
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (!uris.isNullOrEmpty()) {
            importJob = scope.launch {
                val sources = resolver.resolve(uris)
                if (sources.isNotEmpty()) {
                    val coordinator = BatchImportCoordinator(
                        importOne = importOne@{ source, allowDuplicate ->
                            val declaredSize = source.declaredSizeBytes
                            if (declaredSize != null && !SpacePolicy.canImportFromSaf(
                                    declaredSize,
                                    StatFs(app.filesDir.path).availableBytes
                                )
                            ) {
                                ImportResult.Failure(ImportFailureReason.INSUFFICIENT_SPACE)
                            } else {
                                val sourceFile = try {
                                    withContext(Dispatchers.IO) { source.file }
                                } catch (_: InsufficientSpaceException) {
                                    return@importOne ImportResult.Failure(
                                        ImportFailureReason.INSUFFICIENT_SPACE,
                                        "存储空间不足，无法缓存待导入视频"
                                    )
                                } catch (_: Throwable) {
                                    return@importOne ImportResult.Failure(
                                        ImportFailureReason.COPY_FAILED,
                                        "无法读取文件"
                                    )
                                }
                                importUseCase.import(
                                    source = sourceFile,
                                    originalName = source.displayName,
                                    allowDuplicate = allowDuplicate
                                )
                            }
                        },
                        duplicateDecision = { source ->
                            val decision = importDecision.request()
                            pendingDuplicate = source
                            decision.await().also {
                                pendingDuplicate = null
                            }
                        },
                        onItemFinished = { source ->
                            resolver.cleanup(listOf(source))
                        }
                    )
                    try {
                        coordinator.run(sources).collect { state ->
                            batchState = state
                            if (state.finished) {
                                app.requestMetadataExport()
                            }
                        }
                    } finally {
                        resolver.cleanup(sources)
                    }
                }
            }
        }
    }

    val quarantineDirectory = remember { File(app.filesDir, "quarantine") }
    val backupDirectory = remember { File(app.filesDir, "backup") }
    val currentBatchState = batchState
    val currentPlayingVideo = playingVideo
    val currentSelectedVideo = selectedVideoId?.let { id -> allVideos.find { it.id == id } }
    if (currentPlayingVideo != null) {
        val timelineNotes by remember(currentPlayingVideo.id) {
            timelineNoteRepository.observe(currentPlayingVideo.id)
        }.collectAsState(initial = emptyList())
        PlayerScreen(
            videoPath = File(
                File(app.filesDir, "videos"),
                currentPlayingVideo.storedName
            ).absolutePath,
            onBack = {
                playingVideo = null
                pendingSeekMs = 0L
            },
            frameRate = currentPlayingVideo.frameRate,
            frameRateMode = currentPlayingVideo.frameRateMode,
            timelineNotes = timelineNotes,
            startPositionMs = pendingSeekMs,
            autoPlay = true,
            onCreateNote = { positionMs, content ->
                scope.launch {
                    timelineNoteUseCase.create(
                        videoId = currentPlayingVideo.id,
                        positionMs = positionMs,
                        content = content
                    )
                }
            },
            onUpdateNote = { note, content ->
                scope.launch {
                    timelineNoteUseCase.update(
                        noteId = note.id,
                        videoId = currentPlayingVideo.id,
                        positionMs = note.positionMs,
                        content = content
                    )
                }
            },
            onDeleteNote = { note ->
                scope.launch { timelineNoteUseCase.delete(note.id) }
            },
            onDelete = {
                scope.launch {
                    deleteMessage = deleteFeedback(deleteUseCase.delete(currentPlayingVideo.id))
                    app.requestMetadataExport()
                    playingVideo = null
                    selectedVideoId = null
                }
            }
        )
    } else if (currentSelectedVideo != null) {
        val detailTags by remember(currentSelectedVideo.id) {
            app.database.tagDao().observeTagsForVideo(currentSelectedVideo.id)
        }.collectAsState(initial = emptyList())
        val detailAlbums by remember(currentSelectedVideo.id) {
            app.database.albumDao().observeAlbumsForVideo(currentSelectedVideo.id)
        }.collectAsState(initial = emptyList())
        val detailGlobalNote by remember(currentSelectedVideo.id) {
            app.database.globalNoteDao().observeForVideo(currentSelectedVideo.id)
        }.collectAsState(initial = null)
        val detailTimelineNotes by remember(currentSelectedVideo.id) {
            timelineNoteRepository.observe(currentSelectedVideo.id)
        }.collectAsState(initial = emptyList())
        var detailImagePath by remember(currentSelectedVideo.id) {
            mutableStateOf(currentSelectedVideo.thumbPath)
        }
        var detailTagFeedback by remember(currentSelectedVideo.id) {
            mutableStateOf<String?>(null)
        }
        LaunchedEffect(currentSelectedVideo.id) {
            detailImagePath = withContext(Dispatchers.IO) {
                detailFrameLoader.loadOrGenerate(
                    videoFile = File(
                        File(app.filesDir, "videos"),
                        currentSelectedVideo.storedName
                    ),
                    storedName = currentSelectedVideo.storedName
                )?.absolutePath ?: currentSelectedVideo.thumbPath
            }
        }
        VideoDetailScreen(
            detail = VideoDetailUi(
                id = currentSelectedVideo.id,
                displayName = currentSelectedVideo.originalName,
                durationMs = currentSelectedVideo.durationMs,
                thumbPath = detailImagePath,
                tags = detailTags.map { Tag(it.id, it.name) },
                albums = detailAlbums.map { Album(it.id, it.name, it.parentId, it.sortOrder) },
                globalNoteText = detailGlobalNote?.content
                    ?.let { RichTextHtml.fromHtml(it).text }
                    .orEmpty(),
                timelineNotes = detailTimelineNotes
            ),
            allTags = allTags.map { Tag(it.id, it.name) },
            allAlbums = albums.map { Album(it.id, it.name, it.parentId, it.sortOrder) },
            initialGlobalNote = RichTextHtml.fromHtml(detailGlobalNote?.content.orEmpty()),
            onBack = { selectedVideoId = null },
            onPlay = {
                pendingSeekMs = 0L
                playingVideo = currentSelectedVideo
            },
            onAddTag = { tagId ->
                scope.launch { tagUseCase.addTagToVideo(currentSelectedVideo.id, tagId) }
            },
            onRemoveTag = { tagId ->
                scope.launch { tagUseCase.removeTagFromVideo(currentSelectedVideo.id, tagId) }
            },
            onAddToAlbum = { albumId ->
                scope.launch { albumUseCase.addVideoToAlbum(currentSelectedVideo.id, albumId) }
            },
            onRemoveFromAlbum = { albumId ->
                scope.launch { albumUseCase.removeVideoFromAlbum(currentSelectedVideo.id, albumId) }
            },
            onTimelineNoteClick = { note ->
                pendingSeekMs = note.positionMs
                playingVideo = currentSelectedVideo
            },
            onSaveGlobalNote = { model ->
                globalNoteUseCase.save(currentSelectedVideo.id, model)
            },
            onCreateTag = { name ->
                scope.launch {
                    val result = tagUseCase.create(name)
                    detailTagFeedback = when (result) {
                        is TagMutationResult.Success -> {
                            tagUseCase.addTagToVideo(currentSelectedVideo.id, result.id)
                            null
                        }
                        TagMutationResult.NameConflict -> "标签已存在"
                        TagMutationResult.InvalidName -> "标签名需为 1–100 个字符"
                    }
                }
            },
            tagFeedback = detailTagFeedback
        )
    } else if (showSearch) {
        VideoSearchScreen(
            query = searchQuery,
            onQueryChange = { updated ->
                searchQuery = updated
                searchLauncher.cancel()
                if (updated.isBlank()) {
                    searchResult = null
                } else {
                    searchLauncher.launch(scope) {
                        searchResult = videoSearchUseCase.search(updated)
                    }
                }
            },
            result = searchResult,
            videoNames = allVideos.associate { it.id to it.originalName },
            onVideoClick = { videoId ->
                searchLauncher.cancel()
                selectedVideoId = videoId
                showSearch = false
            },
            onTimelineHitClick = { videoId, positionMs ->
                searchLauncher.cancel()
                pendingSeekMs = positionMs
                playingVideo = allVideos.find { it.id == videoId }
                showSearch = false
            },
            onBack = {
                searchLauncher.cancel()
                showSearch = false
            }
        )
    } else if (showTagManagement) {
        TagManagementRoute(onBack = { showTagManagement = false })
    } else if (showSettings) {
        SettingsScreen(
            quarantineCount = QuarantineManager.list(quarantineDirectory).size,
            restoreAvailability = RestoreGate.evaluate(
                databaseHealthy = databaseHealthy,
                hasAnyContent = restoreHasAnyContent,
                hasBackup = backupDirectory.listFiles()?.isNotEmpty() == true,
                contentLoaded = restoreContentLoaded
            ),
            onOpenQuarantine = {
                quarantineEntries = QuarantineManager.list(quarantineDirectory)
                showSettings = false
                showQuarantine = true
            },
            onOpenTagManagement = { showTagManagement = true },
            onRestoreMetadata = {
                scope.launch {
                    val result = MetadataRestorer.restore(
                        backupDirectory = backupDirectory,
                        store = RoomRestoreVideoStore(app.database)
                    )
                    restoreMessage = when (result) {
                        is RestoreResult.Success -> {
                            app.markDatabaseHealthy()
                            app.requestMetadataExport()
                            null
                        }
                        RestoreResult.NoBackup -> "没有可用的元数据备份"
                        is RestoreResult.Failure -> result.reason
                    }
                    refreshRestoreState()
                }
            },
            onBack = { showSettings = false },
            restoreMessage = restoreMessage
        )
    } else if (showQuarantine) {
        QuarantineScreen(
            entries = quarantineEntries,
            onClear = {
                QuarantineManager.clear(quarantineDirectory)
                quarantineEntries = emptyList()
            },
            onBack = {
                showQuarantine = false
                refreshRestoreState()
                showSettings = true
            }
        )
    } else if (currentBatchState != null) {
        BatchImportScreen(
            state = currentBatchState,
            onCancel = {
                importDecision.cancel()
                pendingDuplicate = null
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
                selectedVideoId = videoId
            },
            onVideoLongClick = { videoId ->
                pendingDelete = allVideos.find { it.id == videoId }
            },
            onOpenSettings = {
                refreshRestoreState()
                showSettings = true
            },
            albumOverview = selectedAlbumId == null,
            albums = albums.map { Album(it.id, it.name, it.parentId, it.sortOrder) },
            selectedAlbumId = selectedAlbumId,
            onAlbumSelected = { albumId -> selectedAlbumId = albumId },
            onCreateAlbum = { name, parentId ->
                scope.launch { albumUseCase.create(name, parentId) }
            },
            onRenameAlbum = { id, name ->
                scope.launch { albumUseCase.rename(id, name) }
            },
            onDeleteAlbum = { id, recursive ->
                scope.launch {
                    val removedIds = if (recursive) {
                        AlbumTreeFlattener.subtreeIds(
                            albums.map { Album(it.id, it.name, it.parentId, it.sortOrder) },
                            id
                        )
                    } else {
                        setOf(id)
                    }
                    albumUseCase.delete(id, recursive)
                    if (selectedAlbumId in removedIds) selectedAlbumId = null
                }
            },
            onSearch = {
                searchLauncher.cancel()
                searchQuery = ""
                searchResult = null
                showSearch = true
            },
            onBack = if (selectedAlbumId == null) {
                null
            } else {
                { selectedAlbumId = null }
            },
            title = when (selectedAlbumId) {
                null -> "视频库"
                ALL_VIDEOS_ALBUM_ID -> "全部视频"
                else -> albums.find { it.id == selectedAlbumId }?.name ?: "相簿"
            },
            deleteMessage = deleteMessage
        )
    }

    pendingDuplicate?.let { source ->
        DedupeDialog(
            originalName = source.displayName,
            onSkip = { importDecision.resolve(false) },
            onImportAnyway = { importDecision.resolve(true) }
        )
    }

    pendingDelete?.let { video ->
        DeleteVideoDialog(
            videoName = video.originalName,
            onConfirm = {
                scope.launch {
                    deleteMessage = deleteFeedback(deleteUseCase.delete(video.id))
                    app.requestMetadataExport()
                    pendingDelete = null
                }
            },
            onCancel = { pendingDelete = null }
        )
    }
}

private const val ALL_VIDEOS_ALBUM_ID = -1L
private const val RECOVERY_DATABASE_NAME = "my_dance_life.recovery.db"

private fun deleteFeedback(result: DeleteVideoResult): String? = when (result) {
    DeleteVideoResult.Deleted,
    DeleteVideoResult.NotFound -> null
    is DeleteVideoResult.Quarantined -> "视频文件无法删除，已移入隔离区"
    is DeleteVideoResult.Failure -> result.reason
}
