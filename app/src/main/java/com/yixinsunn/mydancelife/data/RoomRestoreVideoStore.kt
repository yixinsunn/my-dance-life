package com.yixinsunn.mydancelife.data

class RoomRestoreVideoStore(private val videoDao: VideoDao) : RestoreVideoStore {

    override suspend fun clearVideos() {
        videoDao.deleteAll()
    }

    override suspend fun insertVideos(videos: List<VideoExport>): Int {
        videoDao.insertAll(
            videos.map { video ->
                VideoEntity(
                    id = video.id,
                    storedName = video.storedName,
                    originalName = video.originalName,
                    durationMs = video.durationMs,
                    sizeBytes = video.sizeBytes,
                    mimeType = video.mimeType,
                    codec = video.codec,
                    frameRate = video.frameRate,
                    frameRateMode = video.frameRateMode,
                    takenAt = video.takenAt,
                    importedAt = video.importedAt,
                    thumbPath = video.thumbPath
                )
            }
        )
        return videos.size
    }
}
