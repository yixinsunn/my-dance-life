package com.yixinsunn.mydancelife.ui.detail

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.Album
import com.yixinsunn.mydancelife.domain.DurationFormatter
import com.yixinsunn.mydancelife.domain.InputLimits
import com.yixinsunn.mydancelife.domain.Tag
import com.yixinsunn.mydancelife.domain.TimelineNote
import com.yixinsunn.mydancelife.domain.RichTextModel
import com.yixinsunn.mydancelife.ui.video.VideoThumbnail
import com.yixinsunn.mydancelife.ui.editor.GlobalNoteEditor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

data class VideoDetailUi(
    val id: Long,
    val displayName: String,
    val durationMs: Long,
    val thumbPath: String?,
    val tags: List<Tag>,
    val albums: List<Album>,
    val globalNoteText: String,
    val timelineNotes: List<TimelineNote> = emptyList()
)

@Composable
fun VideoDetailScreen(
    detail: VideoDetailUi,
    allTags: List<Tag> = emptyList(),
    allAlbums: List<Album> = emptyList(),
    initialGlobalNote: RichTextModel = RichTextModel("", emptyList()),
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onAddTag: (Long) -> Unit = {},
    onRemoveTag: (Long) -> Unit = {},
    onAddToAlbum: (Long) -> Unit = {},
    onRemoveFromAlbum: (Long) -> Unit = {},
    onSaveGlobalNote: suspend (RichTextModel) -> Unit = {},
    onCreateTag: (String) -> Unit = {},
    onTimelineNoteClick: (TimelineNote) -> Unit = {},
    tagFeedback: String? = null
) {
    var showTagDialog by remember { mutableStateOf(false) }
    var showAlbumDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var newTagName by remember { mutableStateOf("") }
    var latestNoteModel by remember(initialGlobalNote) { mutableStateOf(initialGlobalNote) }
    val scope = rememberCoroutineScope()

    BackHandler {
        when {
            showNoteDialog -> showNoteDialog = false
            showAlbumDialog -> showAlbumDialog = false
            showTagDialog -> showTagDialog = false
            else -> onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text("返回")
            }
            Text("视频详情", style = MaterialTheme.typography.titleLarge)
        }
        VideoThumbnail(
            path = detail.thumbPath,
            modifier = Modifier.size(160.dp)
        )
        Text(detail.displayName, style = MaterialTheme.typography.titleMedium)
        Text(DurationFormatter.format(detail.durationMs))

        Text("标签", style = MaterialTheme.typography.titleSmall)
        if (detail.tags.isEmpty()) {
            Text("暂无标签")
        } else {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                detail.tags.forEach { tag ->
                    Text(text = tag.name, modifier = Modifier.padding(end = 12.dp))
                }
            }
        }
        TextButton(onClick = { showTagDialog = true }) {
            Text("管理标签")
        }

        Text("相簿", style = MaterialTheme.typography.titleSmall)
        if (detail.albums.isEmpty()) {
            Text("未加入相簿")
        } else {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                detail.albums.forEach { album ->
                    Text(text = album.name, modifier = Modifier.padding(end = 12.dp))
                }
            }
        }
        TextButton(onClick = { showAlbumDialog = true }) {
            Text("管理相簿")
        }

        Text("全局笔记", style = MaterialTheme.typography.titleSmall)
        Text(
            if (detail.globalNoteText.isBlank()) "还没有全局笔记"
            else detail.globalNoteText
        )
        TextButton(onClick = { showNoteDialog = true }) {
            Text("编辑全局笔记")
        }

        Text("时间轴笔记", style = MaterialTheme.typography.titleSmall)
        if (detail.timelineNotes.isEmpty()) {
            Text("暂无时间轴笔记")
        } else {
            detail.timelineNotes.forEach { note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTimelineNoteClick(note) }
                        .testTag("timeline-note-${note.id}")
                ) {
                    Text(DurationFormatter.format(note.positionMs))
                    Text(" · ")
                    Text(note.content, modifier = Modifier.weight(1f))
                    Text("跳转", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Button(onClick = onPlay) {
            Text("播放")
        }
    }

    if (showTagDialog) {
        AlertDialog(
            onDismissRequest = { showTagDialog = false },
            title = { Text("管理标签") },
            text = {
                Column {
                    allTags.forEach { tag ->
                        val selected = detail.tags.any { it.id == tag.id }
                        TextButton(
                            onClick = {
                                if (selected) onRemoveTag(tag.id) else onAddTag(tag.id)
                            }
                        ) {
                            Text(if (selected) "移除 ${tag.name}" else "添加 ${tag.name}")
                        }
                    }
                    OutlinedTextField(
                        value = newTagName,
                        onValueChange = { newTagName = it },
                        label = { Text("新标签名") },
                        isError = newTagName.length > InputLimits.NAME_MAX_LENGTH,
                        supportingText = {
                            Text("${newTagName.length}/${InputLimits.NAME_MAX_LENGTH}")
                        },
                        modifier = Modifier.testTag("new-tag-input")
                    )
                    if (tagFeedback != null) {
                        Text(
                            text = tagFeedback,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    TextButton(
                        enabled = newTagName.isNotBlank() &&
                            newTagName.length <= InputLimits.NAME_MAX_LENGTH,
                        onClick = {
                            onCreateTag(newTagName.trim())
                            newTagName = ""
                        }
                    ) {
                        Text("新建标签")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTagDialog = false }) { Text("关闭") }
            }
        )
    }

    if (showAlbumDialog) {
        AlertDialog(
            onDismissRequest = { showAlbumDialog = false },
            title = { Text("管理相簿") },
            text = {
                Column {
                    allAlbums.forEach { album ->
                        val selected = detail.albums.any { it.id == album.id }
                        TextButton(
                            onClick = {
                                if (selected) onRemoveFromAlbum(album.id)
                                else onAddToAlbum(album.id)
                            }
                        ) {
                            Text(if (selected) "移出 ${album.name}" else "加入 ${album.name}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAlbumDialog = false }) { Text("关闭") }
            }
        )
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("全局笔记") },
            text = {
                GlobalNoteEditor(
                    initialModel = initialGlobalNote,
                    onSave = onSaveGlobalNote,
                    onDraftChange = { latestNoteModel = it }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch { onSaveGlobalNote(latestNoteModel) }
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
}
