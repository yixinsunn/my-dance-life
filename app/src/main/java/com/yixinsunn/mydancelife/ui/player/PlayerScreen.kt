package com.yixinsunn.mydancelife.ui.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.annotation.OptIn
import androidx.activity.compose.BackHandler
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.common.Player.REPEAT_MODE_OFF
import androidx.media3.common.Player.REPEAT_MODE_ONE
import com.yixinsunn.mydancelife.domain.AbLoop
import com.yixinsunn.mydancelife.domain.BubbleTriggerPolicy
import com.yixinsunn.mydancelife.domain.DurationFormatter
import com.yixinsunn.mydancelife.domain.FramePositionCache
import com.yixinsunn.mydancelife.domain.FrameStepPolicy
import com.yixinsunn.mydancelife.domain.InputLimits
import com.yixinsunn.mydancelife.domain.PlaybackSpeeds
import com.yixinsunn.mydancelife.domain.PlaybackLoopResetPolicy
import com.yixinsunn.mydancelife.domain.PlayerPollingPolicy
import com.yixinsunn.mydancelife.domain.SeekThrottle
import com.yixinsunn.mydancelife.data.FramePreviewCache
import com.yixinsunn.mydancelife.data.KeyframeResolver
import com.yixinsunn.mydancelife.domain.SwipeSeekPolicy
import com.yixinsunn.mydancelife.domain.TimelineNote
import com.yixinsunn.mydancelife.ui.video.DeleteVideoDialog
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    videoPath: String,
    onBack: () -> Unit,
    frameRate: Double? = null,
    frameRateMode: String? = null,
    timelineNotes: List<TimelineNote> = emptyList(),
    onDelete: (() -> Unit)? = null,
    onCreateNote: ((positionMs: Long, content: String) -> Unit)? = null,
    onUpdateNote: ((TimelineNote, String) -> Unit)? = null,
    onDeleteNote: ((TimelineNote) -> Unit)? = null,
    startPositionMs: Long = 0L,
    autoPlay: Boolean = false
) {
    val context = LocalContext.current
    val player = remember(videoPath, startPositionMs) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(File(videoPath))))
            playWhenReady = autoPlay
            if (startPositionMs > 0L) seekTo(startPositionMs)
            prepare()
        }
    }
    var isPlaying by remember { mutableStateOf(false) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var isDragging by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var swipeStartMs by remember { mutableLongStateOf(0L) }
    var swipePreviewMs by remember { mutableStateOf<Long?>(null) }
    val shownNoteIds = remember { mutableSetOf<Long>() }
    var bubbleQueue by remember { mutableStateOf<List<TimelineNote>>(emptyList()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showNoteList by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<TimelineNote?>(null) }
    var editNoteText by remember { mutableStateOf("") }
    var noteDraft by remember { mutableStateOf("") }
    var notePositionMs by remember { mutableLongStateOf(0L) }
    var framePreview by remember { mutableStateOf<Bitmap?>(null) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var videoAspectRatio by remember { mutableFloatStateOf(1f) }
    val uiScope = rememberCoroutineScope()
    var loopEnabled by remember { mutableStateOf(false) }
    var snapAToKeyframe by remember { mutableStateOf(false) }
    var aPositionMs by remember { mutableStateOf<Long?>(null) }
    var bPositionMs by remember { mutableStateOf<Long?>(null) }
    var lastObservedPositionMs by remember { mutableLongStateOf(0L) }
    val abLoop = AbLoop(aPositionMs, bPositionMs)
    val abLoopState = rememberUpdatedState(abLoop)
    val draggingState = rememberUpdatedState(isDragging)
    val seekThrottle = remember { SeekThrottle(intervalMs = 100L) }
    val frameStepMs = FrameStepPolicy.stepMs(frameRate)
    val isVfr = frameRateMode == "VFR"
    val framePositionCache = remember { FramePositionCache(capacity = 10) }

    BackHandler {
        when {
            showDeleteConfirm -> showDeleteConfirm = false
            showNoteDialog -> showNoteDialog = false
            showNoteList -> showNoteList = false
            editingNote != null -> editingNote = null
            else -> onBack()
        }
    }

    fun jumpToNote(note: TimelineNote) {
        player.setSeekParameters(SeekParameters.EXACT)
        player.seekTo(note.positionMs)
        positionMs = note.positionMs
        shownNoteIds.remove(note.id)
        showNoteList = false
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError = "播放失败：视频无法播放"
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                val width = videoSize.width
                val height = videoSize.height
                if (width > 0 && height > 0) {
                    videoAspectRatio = (width * videoSize.pixelWidthHeightRatio) / height
                }
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(player) {
        while (true) {
            durationMs = player.duration.coerceAtLeast(0L)
            val currentPosition = player.currentPosition.coerceAtLeast(0L)
            val replayTarget = abLoopState.value.replayTarget(currentPosition)
            if (PlaybackLoopResetPolicy.shouldResetBubbles(
                    previousPositionMs = lastObservedPositionMs,
                    currentPositionMs = currentPosition,
                    abLoopReplayed = replayTarget != null
                )
            ) {
                shownNoteIds.clear()
            }
            lastObservedPositionMs = currentPosition
            if (!draggingState.value) {
                positionMs = currentPosition
            }
            replayTarget?.let { target ->
                player.seekTo(target)
                positionMs = target
            }
            val triggered = BubbleTriggerPolicy.notesInWindow(
                positionMs = currentPosition,
                notes = timelineNotes,
                alreadyShown = shownNoteIds
            )
            if (triggered.isNotEmpty()) {
                shownNoteIds.addAll(triggered.map { it.id })
                bubbleQueue = bubbleQueue + triggered
            }
            delay(PlayerPollingPolicy.POLL_INTERVAL_MS)
        }
    }

    val activeBubble = bubbleQueue.firstOrNull()
    LaunchedEffect(activeBubble?.id) {
        if (activeBubble != null) {
            delay(2_000L)
            bubbleQueue = bubbleQueue.drop(1)
        }
    }

    val activity = context.findActivity()
    DisposableEffect(activity) {
        if (activity == null) {
            onDispose { }
        } else {
            val controller = WindowCompat.getInsetsController(
                activity.window,
                activity.window.decorView
            )
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            onDispose {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val containerRatio = maxWidth.value / maxHeight.value
            val surfaceModifier = if (videoAspectRatio >= containerRatio) {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(videoAspectRatio)
            } else {
                Modifier
                    .fillMaxHeight()
                    .aspectRatio(videoAspectRatio)
            }
            AndroidView(
                factory = { viewContext ->
                    SurfaceView(viewContext).also { surfaceView ->
                        player.setVideoSurfaceView(surfaceView)
                    }
                },
                modifier = surfaceModifier
                    .testTag("video-surface")
                    .pointerInput(durationMs) {
                    var accumulatedDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = {
                            swipeStartMs = player.currentPosition
                            accumulatedDrag = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            accumulatedDrag += dragAmount
                            if (size.width > 0) {
                                swipePreviewMs = SwipeSeekPolicy.targetPosition(
                                    startMs = swipeStartMs,
                                    durationMs = durationMs,
                                    dragFraction = (accumulatedDrag / size.width).toDouble()
                                )
                            }
                        },
                        onDragEnd = {
                            swipePreviewMs?.let { target ->
                                player.setSeekParameters(SeekParameters.EXACT)
                                player.seekTo(target)
                                positionMs = target
                            }
                            swipePreviewMs = null
                        },
                        onDragCancel = { swipePreviewMs = null }
                    )
                    }
            )
        }
        framePreview?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            playbackError?.let { message ->
                Text(
                    text = message,
                    color = Color.Red,
                    modifier = Modifier.testTag("player-error")
                )
            }
            activeBubble?.let { note ->
                Text(
                    text = "笔记：${note.content}",
                    color = Color.White,
                    modifier = Modifier.testTag("note-bubble")
                )
            }
            swipePreviewMs?.let { preview ->
                Text(
                    text = "拖动定位到 ${DurationFormatter.format(preview)}",
                    color = Color.White
                )
            }
            Row {
                TextButton(
                    enabled = frameStepMs != null || isVfr,
                    onClick = {
                        player.pause()
                        val current = player.currentPosition
                        framePositionCache.push(current)
                        val target = framePositionCache.previousBefore(current)
                            ?: FrameStepPolicy.previousPosition(current, frameStepMs ?: 1L)
                        player.setSeekParameters(SeekParameters.EXACT)
                        player.seekTo(target)
                        positionMs = target
                        framePositionCache.push(target)
                        if (frameStepMs != null) {
                            uiScope.launch {
                                framePreview = withContext(Dispatchers.IO) {
                                    FramePreviewCache.get(videoPath, target)
                                }
                            }
                        }
                    }
                ) {
                    Text("上一帧", color = Color.White)
                }
                TextButton(
                    enabled = frameStepMs != null || isVfr,
                    onClick = {
                        player.pause()
                        framePositionCache.push(player.currentPosition)
                        val target = FrameStepPolicy.nextPosition(
                            player.currentPosition,
                            frameStepMs ?: 1L
                        )
                        player.setSeekParameters(SeekParameters.EXACT)
                        player.seekTo(target)
                        positionMs = target
                        framePositionCache.push(target)
                        if (frameStepMs != null) {
                            uiScope.launch {
                                framePreview = withContext(Dispatchers.IO) {
                                    FramePreviewCache.get(videoPath, target)
                                }
                            }
                        }
                    }
                ) {
                    Text("下一帧", color = Color.White)
                }
            }
            if (isVfr) {
                Text("非精确逐帧", color = Color.Yellow)
            }
            Text(
                text = "倍速 ${PlaybackSpeeds.label(playbackSpeed)}",
                color = Color.White,
                modifier = Modifier.testTag("current-speed")
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                TextButton(
                    onClick = {
                        val current = positionMs
                        if (snapAToKeyframe) {
                            aPositionMs = null
                            uiScope.launch {
                                val snapped = withContext(Dispatchers.IO) {
                                    KeyframeResolver.closestSyncFrameMs(videoPath, current)
                                } ?: current
                                withContext(Dispatchers.Main.immediate) {
                                    aPositionMs = snapped
                                    player.setSeekParameters(SeekParameters.EXACT)
                                    player.seekTo(snapped)
                                    positionMs = snapped
                                    val existingEnd = bPositionMs
                                    if (existingEnd != null && existingEnd <= snapped) {
                                        bPositionMs = null
                                    }
                                }
                            }
                        } else {
                            aPositionMs = current
                            player.setSeekParameters(SeekParameters.EXACT)
                            val existingEnd = bPositionMs
                            if (existingEnd != null && existingEnd <= current) {
                                bPositionMs = null
                            }
                        }
                    }
                ) {
                    Text("设置A", color = Color.White)
                }
                TextButton(
                    onClick = {
                        val start = aPositionMs
                        val current = positionMs
                        if (start != null && current > start) {
                            bPositionMs = current
                        }
                    }
                ) {
                    Text("设置B", color = Color.White)
                }
                TextButton(
                    onClick = {
                        aPositionMs = null
                        bPositionMs = null
                    }
                ) {
                    Text("清除AB", color = Color.White)
                }
                TextButton(
                    onClick = { snapAToKeyframe = !snapAToKeyframe }
                ) {
                    Text(
                        text = "A点吸附关键帧：${if (snapAToKeyframe) "开" else "关"}",
                        color = Color.White
                    )
                }
                TextButton(
                    onClick = {
                        loopEnabled = !loopEnabled
                        player.repeatMode = if (loopEnabled) REPEAT_MODE_ONE else REPEAT_MODE_OFF
                    }
                ) {
                    Text(
                        text = if (loopEnabled) "整片循环：开" else "整片循环：关",
                        color = Color.White
                    )
                }
            }
            aPositionMs?.let { position ->
                Text(
                    text = "A点：${DurationFormatter.format(position)}",
                    color = Color.White,
                    modifier = Modifier
                        .testTag("ab-a-position")
                        .semantics { stateDescription = position.toString() }
                )
            }
            if (abLoop.isActive) {
                Text("A-B 循环中", color = Color.Green)
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                PlaybackSpeeds.values.forEach { speed ->
                    TextButton(
                        onClick = {
                            player.playbackParameters = PlaybackParameters(speed)
                            playbackSpeed = speed
                        }
                    ) {
                        Text(PlaybackSpeeds.label(speed), color = Color.White)
                    }
                }
            }
            Text(
                text = "${DurationFormatter.format(positionMs)} / " +
                    DurationFormatter.format(durationMs),
                color = Color.White,
                modifier = Modifier
                    .testTag("player-time")
                    .semantics { stateDescription = positionMs.toString() }
            )
            BoxWithConstraints {
                Slider(
                    value = if (durationMs > 0) {
                        positionMs.toFloat() / durationMs.toFloat()
                    } else {
                        0f
                    },
                    onValueChange = { fraction ->
                        isDragging = true
                        framePreview = null
                        val rawPosition = (fraction * durationMs).toLong()
                        positionMs = frameStepMs
                            ?.let { step -> FrameStepPolicy.snapToFrame(rawPosition, step) }
                            ?: rawPosition
                        if (seekThrottle.shouldSeek(SystemClock.elapsedRealtime())) {
                            player.setSeekParameters(SeekParameters.CLOSEST_SYNC)
                            player.seekTo(positionMs)
                        }
                    },
                    onValueChangeFinished = {
                        player.setSeekParameters(SeekParameters.EXACT)
                        player.seekTo(positionMs)
                        isDragging = false
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.testTag("player-slider")
                )
                timelineNotes.forEach { note ->
                    val fraction = if (durationMs > 0L) {
                        (note.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = maxWidth * fraction - 3.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.Yellow)
                            .testTag("timeline-marker-${note.id}")
                    )
                }
            }
            Row {
                Button(
                    onClick = {
                        if (player.isPlaying) {
                            player.pause()
                        } else {
                            framePreview = null
                            player.play()
                        }
                    }
                ) {
                    Text(if (isPlaying) "暂停" else "播放")
                }
                TextButton(onClick = onBack) {
                    Text("返回")
                }
                if (onDelete != null) {
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Text("删除视频")
                    }
                }
                if (onCreateNote != null) {
                    TextButton(
                        onClick = {
                            player.pause()
                            notePositionMs = player.currentPosition
                            noteDraft = ""
                            showNoteDialog = true
                        }
                    ) {
                        Text("打笔记")
                    }
                }
                if (timelineNotes.isNotEmpty()) {
                    TextButton(onClick = { showNoteList = true }) {
                        Text("笔记列表")
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        DeleteVideoDialog(
            videoName = File(videoPath).name,
            onConfirm = {
                player.pause()
                showDeleteConfirm = false
                onDelete?.invoke()
            },
            onCancel = { showDeleteConfirm = false }
        )
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("打笔记") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("笔记内容") },
                    isError = noteDraft.length > InputLimits.TIMELINE_NOTE_MAX_LENGTH,
                    supportingText = {
                        Text("${noteDraft.length}/${InputLimits.TIMELINE_NOTE_MAX_LENGTH}")
                    },
                    modifier = Modifier.testTag("note-input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = noteDraft.isNotBlank() &&
                        noteDraft.length <= InputLimits.TIMELINE_NOTE_MAX_LENGTH,
                    onClick = {
                        onCreateNote?.invoke(notePositionMs, noteDraft)
                        showNoteDialog = false
                    }
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("取消") }
            }
        )
    }

    if (showNoteList) {
        AlertDialog(
            onDismissRequest = { showNoteList = false },
            title = { Text("时间轴笔记") },
            text = {
                Column {
                    timelineNotes.forEach { note ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(DurationFormatter.format(note.positionMs))
                                Text(note.content)
                            }
                            TextButton(
                                onClick = { jumpToNote(note) },
                                modifier = Modifier.testTag("timeline-note-jump-${note.id}")
                            ) {
                                Text("跳转")
                            }
                            if (onUpdateNote != null) {
                                TextButton(onClick = {
                                    editingNote = note
                                    editNoteText = note.content
                                    showNoteList = false
                                }) { Text("编辑") }
                            }
                            if (onDeleteNote != null) {
                                TextButton(onClick = { onDeleteNote(note) }) { Text("删除") }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNoteList = false }) { Text("关闭") }
            }
        )
    }

    editingNote?.let { note ->
        AlertDialog(
            onDismissRequest = { editingNote = null },
            title = { Text("编辑笔记") },
            text = {
                OutlinedTextField(
                    value = editNoteText,
                    onValueChange = { editNoteText = it },
                    isError = editNoteText.length > InputLimits.TIMELINE_NOTE_MAX_LENGTH,
                    supportingText = {
                        Text("${editNoteText.length}/${InputLimits.TIMELINE_NOTE_MAX_LENGTH}")
                    },
                    modifier = Modifier.testTag("note-edit-input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editNoteText.isNotBlank() &&
                        editNoteText.length <= InputLimits.TIMELINE_NOTE_MAX_LENGTH,
                    onClick = {
                        onUpdateNote?.invoke(note, editNoteText)
                        editingNote = null
                    }
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { editingNote = null }) { Text("取消") }
            }
        )
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}
