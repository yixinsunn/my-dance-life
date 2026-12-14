package com.yixinsunn.mydancelife.ui.detail

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.Album
import com.yixinsunn.mydancelife.domain.DurationFormatter
import com.yixinsunn.mydancelife.domain.Tag
import com.yixinsunn.mydancelife.ui.video.VideoThumbnail

data class VideoDetailUi(
    val id: Long,
    val displayName: String,
    val durationMs: Long,
    val thumbPath: String?,
    val tags: List<Tag>,
    val albums: List<Album>,
    val globalNoteText: String
)

@Composable
fun VideoDetailScreen(
    detail: VideoDetailUi,
    onBack: () -> Unit,
    onPlay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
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

        Text("全局笔记", style = MaterialTheme.typography.titleSmall)
        Text(
            if (detail.globalNoteText.isBlank()) "还没有全局笔记"
            else detail.globalNoteText
        )

        Button(onClick = onPlay) {
            Text("播放")
        }
    }
}
