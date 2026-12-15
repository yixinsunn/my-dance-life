package com.yixinsunn.mydancelife.ui.video

import androidx.activity.compose.BackHandler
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
import com.yixinsunn.mydancelife.domain.InputLimits
import com.yixinsunn.mydancelife.domain.VideoListItem
import com.yixinsunn.mydancelife.domain.Album
import com.yixinsunn.mydancelife.domain.AlbumTreeFlattener

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoLibraryScreen(
    items: List<VideoListItem>,
    onImport: () -> Unit,
    onVideoClick: (Long) -> Unit,
    onVideoLongClick: (Long) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    title: String = "视频库",
    onBack: (() -> Unit)? = null,
    albums: List<Album> = emptyList(),
    selectedAlbumId: Long? = null,
    onAlbumSelected: (Long) -> Unit = {},
    onCreateAlbum: (String, Long?) -> Unit = { _, _ -> },
    onRenameAlbum: (Long, String) -> Unit = { _, _ -> },
    onDeleteAlbum: (Long, Boolean) -> Unit = { _, _ -> },
    onSearch: () -> Unit = {},
    albumOverview: Boolean = false,
    deleteMessage: String? = null
) {
    var showCreateAlbum by remember { mutableStateOf(false) }
    var showAlbumManager by remember { mutableStateOf(false) }
    var subAlbumParent by remember { mutableStateOf<Album?>(null) }
    var renamingAlbum by remember { mutableStateOf<Album?>(null) }
    var deletingAlbum by remember { mutableStateOf<Album?>(null) }
    var newAlbumName by remember { mutableStateOf("") }

    BackHandler(
        enabled = onBack != null ||
            showCreateAlbum ||
            showAlbumManager ||
            subAlbumParent != null ||
            renamingAlbum != null ||
            deletingAlbum != null
    ) {
        when {
            deletingAlbum != null -> deletingAlbum = null
            renamingAlbum != null -> renamingAlbum = null
            subAlbumParent != null -> subAlbumParent = null
            showAlbumManager -> showAlbumManager = false
            showCreateAlbum -> showCreateAlbum = false
            else -> onBack?.invoke()
        }
    }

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
        if (albumOverview) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "相簿",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { showCreateAlbum = true }) {
                    Text("新建相簿")
                }
                TextButton(onClick = { showAlbumManager = true }) {
                    Text("管理相簿")
                }
            }
        } else {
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
                AlbumTreeFlattener.flatten(albums).forEach { row ->
                    TextButton(onClick = { onAlbumSelected(row.album.id) }) {
                        Text("　".repeat(row.depth) + row.album.name)
                    }
                }
                TextButton(onClick = { showCreateAlbum = true }) {
                    Text("新建相簿")
                }
                TextButton(onClick = { showAlbumManager = true }) {
                    Text("管理相簿")
                }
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
            TextButton(onClick = onOpenSettings) {
                Text("设置")
            }
            Button(onClick = onImport) {
                Text("导入")
            }
        }
        if (deleteMessage != null) {
            Text(
                text = deleteMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (albumOverview) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item(key = "all-videos") {
                    Text(
                        text = "全部视频",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAlbumSelected(-1L) }
                            .padding(vertical = 12.dp)
                    )
                }
                items(AlbumTreeFlattener.flatten(albums), key = { it.album.id }) { row ->
                    Text(
                        text = row.album.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAlbumSelected(row.album.id) }
                            .padding(
                                start = 16.dp + (row.depth * 16).dp,
                                top = 12.dp,
                                bottom = 12.dp
                            )
                    )
                }
            }
        } else if (items.isEmpty()) {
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
                    isError = newAlbumName.length > InputLimits.NAME_MAX_LENGTH,
                    supportingText = {
                        Text("${newAlbumName.length}/${InputLimits.NAME_MAX_LENGTH}")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("album-name-input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newAlbumName.isNotBlank() &&
                        newAlbumName.length <= InputLimits.NAME_MAX_LENGTH,
                    onClick = {
                        onCreateAlbum(newAlbumName.trim(), null)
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

    if (showAlbumManager) {
        AlertDialog(
            onDismissRequest = { showAlbumManager = false },
            title = { Text("管理相簿") },
            text = {
                Column {
                    AlbumTreeFlattener.flatten(albums).forEach { row ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("　".repeat(row.depth) + row.album.name, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                subAlbumParent = row.album
                                newAlbumName = ""
                                showAlbumManager = false
                            }) { Text("子相簿") }
                            TextButton(onClick = {
                                renamingAlbum = row.album
                                newAlbumName = row.album.name
                                showAlbumManager = false
                            }) { Text("重命名") }
                            TextButton(onClick = {
                                deletingAlbum = row.album
                                showAlbumManager = false
                            }) { Text("删除") }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAlbumManager = false }) { Text("关闭") }
            }
        )
    }

    subAlbumParent?.let { parent ->
        AlertDialog(
            onDismissRequest = { subAlbumParent = null },
            title = { Text("新建子相簿") },
            text = {
                OutlinedTextField(
                    value = newAlbumName,
                    onValueChange = { newAlbumName = it },
                    label = { Text("相簿名称") },
                    isError = newAlbumName.length > InputLimits.NAME_MAX_LENGTH,
                    supportingText = {
                        Text("${newAlbumName.length}/${InputLimits.NAME_MAX_LENGTH}")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("album-name-input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newAlbumName.isNotBlank() &&
                        newAlbumName.length <= InputLimits.NAME_MAX_LENGTH,
                    onClick = {
                        onCreateAlbum(newAlbumName.trim(), parent.id)
                        newAlbumName = ""
                        subAlbumParent = null
                    }
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { subAlbumParent = null }) { Text("取消") }
            }
        )
    }

    renamingAlbum?.let { album ->
        AlertDialog(
            onDismissRequest = { renamingAlbum = null },
            title = { Text("重命名相簿") },
            text = {
                OutlinedTextField(
                    value = newAlbumName,
                    onValueChange = { newAlbumName = it },
                    label = { Text("相簿名称") },
                    isError = newAlbumName.length > InputLimits.NAME_MAX_LENGTH,
                    supportingText = {
                        Text("${newAlbumName.length}/${InputLimits.NAME_MAX_LENGTH}")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("album-name-input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newAlbumName.isNotBlank() &&
                        newAlbumName.length <= InputLimits.NAME_MAX_LENGTH,
                    onClick = {
                        onRenameAlbum(album.id, newAlbumName.trim())
                        newAlbumName = ""
                        renamingAlbum = null
                    }
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { renamingAlbum = null }) { Text("取消") }
            }
        )
    }

    deletingAlbum?.let { album ->
        AlertDialog(
            onDismissRequest = { deletingAlbum = null },
            title = { Text("删除相簿") },
            text = { Text("「${album.name}」要如何删除？视频本身不会被删除。") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteAlbum(album.id, true)
                    deletingAlbum = null
                }) { Text("连同子相簿") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDeleteAlbum(album.id, false)
                    deletingAlbum = null
                }) { Text("仅删此相簿") }
            }
        )
    }
}
