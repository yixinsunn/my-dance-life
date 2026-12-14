package com.yixinsunn.mydancelife.ui.albums

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.Album
import com.yixinsunn.mydancelife.domain.AlbumTreeFlattener

@Composable
fun AlbumBrowseScreen(
    albums: List<Album>,
    onAllVideos: () -> Unit,
    onAlbumClick: (Album) -> Unit,
    onImport: () -> Unit,
    onSearch: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("视频库", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onSearch) {
                Text("搜索")
            }
            Button(onClick = onImport) {
                Text("导入")
            }
        }
        LazyColumn {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onAllVideos)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("全部视频", style = MaterialTheme.typography.bodyLarge)
                }
            }
            items(AlbumTreeFlattener.flatten(albums), key = { it.album.id }) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAlbumClick(row.album) }
                        .padding(
                            start = 16.dp + (row.depth * 16).dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = 12.dp
                        )
                ) {
                    Text(row.album.name, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
