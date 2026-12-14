package com.yixinsunn.mydancelife.ui.video

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.DurationFormatter
import com.yixinsunn.mydancelife.domain.VideoListItem
import com.yixinsunn.mydancelife.domain.Album
import com.yixinsunn.mydancelife.domain.RestoreAvailability
import com.yixinsunn.mydancelife.ui.settings.RestoreAction

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoLibraryScreen(
    items: List<VideoListItem>,
    onImport: () -> Unit,
    onVideoClick: (Long) -> Unit,
    onVideoLongClick: (Long) -> Unit = {},
    onOpenQuarantine: () -> Unit = {},
    restoreAvailability: RestoreAvailability = RestoreAvailability.Unavailable.Checking,
    onRestoreMetadata: () -> Unit = {},
    title: String = "视频库",
    onBack: (() -> Unit)? = null,
    albums: List<Album> = emptyList(),
    selectedAlbumId: Long? = null,
    onAlbumSelected: (Long) -> Unit = {},
    onCreateAlbum: (String) -> Unit = {},
    onSearch: () -> Unit = {}
) {
    var showCreateAlbum by remember { mutableStateOf(false) }
    var newAlbumName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("搜索视频、标签或笔记") },
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(onClick = onSearch)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { onAlbumSelected(-1L) }) {
                Text("全部视频", color = MaterialTheme.colorScheme.primary)
            }
            albums.forEach { album ->
                TextButton(onClick = { onAlbumSelected(album.id) }) {
                    Text(album.name)
                }
            }
            TextButton(onClick = { showCreateAlbum = true }) {
                Text("新建相簿")
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                TextButton(onClick = onBack) {
                    Text("返回")
                }
            }
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.width(12.dp))
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onOpenQuarantine) {
                Text("隔离区")
            }
            RestoreAction(
                availability = restoreAvailability,
                onRestore = onRestoreMetadata
            )
            Button(onClick = onImport) {
                Text("导入")
            }
        }
        if (items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("还没有视频")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { onVideoClick(item.id) },
                                onLongClick = { onVideoLongClick(item.id) }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VideoThumbnail(
                            path = item.thumbPath,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = item.displayName,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = DurationFormatter.format(item.durationMs),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateAlbum) {
        AlertDialog(
            onDismissRequest = { showCreateAlbum = false },
            title = { Text("新建相簿") },
            text = {
                OutlinedTextField(
                    value = newAlbumName,
                    onValueChange = { newAlbumName = it },
                    label = { Text("相簿名称") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("album-name-input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newAlbumName.isNotBlank(),
                    onClick = {
                        onCreateAlbum(newAlbumName.trim())
                        newAlbumName = ""
                        showCreateAlbum = false
                    }
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateAlbum = false }) { Text("取消") }
            }
        )
    }
}
