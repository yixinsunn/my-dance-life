package com.yixinsunn.mydancelife.data

interface RestoreVideoStore {
    suspend fun clearVideos()
    suspend fun insertVideos(videos: List<VideoExport>): Int

    suspend fun restoreFull(snapshot: MetadataSnapshot) {
        clearVideos()
        insertVideos(snapshot.videos)
    }
}
