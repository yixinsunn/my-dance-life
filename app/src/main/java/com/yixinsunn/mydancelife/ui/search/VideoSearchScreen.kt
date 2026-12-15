package com.yixinsunn.mydancelife.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.DurationFormatter
import com.yixinsunn.mydancelife.domain.VideoSearchResult

@Composable
fun VideoSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    result: VideoSearchResult?,
    videoNames: Map<Long, String>,
    onVideoClick: (Long) -> Unit,
    onTimelineHitClick: (Long, Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("返回") }
            Text("搜索", style = MaterialTheme.typography.titleLarge)
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("搜索视频、标签或笔记") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("video-search-input")
        )
        if (result == null) {
            Text("输入关键词搜索")
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("video-search-results"),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (result.matchedVideos.isNotEmpty()) {
                item(key = "videos-header") {
                    Text("视频", style = MaterialTheme.typography.titleSmall)
                }
                items(result.matchedVideos, key = { "video-${it.id}" }) { video ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onVideoClick(video.id) }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(video.originalName)
                        Text(DurationFormatter.format(video.durationMs))
                    }
                }
            }

            if (result.timelineNoteHits.isNotEmpty()) {
                item(key = "timeline-header") {
                    Text("时间轴笔记", style = MaterialTheme.typography.titleSmall)
                }
                items(result.timelineNoteHits, key = { "timeline-${it.id}" }) { hit ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTimelineHitClick(hit.videoId, hit.positionMs) }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "${videoNames[hit.videoId] ?: "视频 #${hit.videoId}"} · " +
                                DurationFormatter.format(hit.positionMs)
                        )
                        Text(hit.content)
                    }
                }
            }
        }
    }
}
