package com.yixinsunn.mydancelife.ui.video

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.domain.VideoListItem

@Composable
fun VideoLibraryRoute() {
    val app = LocalContext.current.applicationContext as App
    val videoFlow = remember { app.database.videoDao().getAllFlow() }
    val videos by videoFlow.collectAsState(initial = emptyList())

    VideoLibraryScreen(
        items = videos.map { video ->
            VideoListItem(
                id = video.id,
                displayName = video.originalName,
                durationMs = video.durationMs
            )
        },
        onImport = {},
        onVideoClick = {}
    )
}
