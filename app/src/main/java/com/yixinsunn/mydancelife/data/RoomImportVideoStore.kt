package com.yixinsunn.mydancelife.data

import com.yixinsunn.mydancelife.domain.ImportVideoStore

class RoomImportVideoStore(private val videoDao: VideoDao) : ImportVideoStore {

    override suspend fun findDuplicates(sizeBytes: Long, durationMs: Long): List<VideoEntity> =
        videoDao.findBySizeAndDuration(sizeBytes, durationMs)

    override suspend fun record(
        raw: RawVideoMetadata,
        storedName: String,
        originalName: String,
        sizeBytes: Long,
        mimeType: String,
        codec: String,
        importedAt: Long,
        now: Long
    ): Long = videoDao.insert(
        VideoEntityFactory.create(
            raw = raw,
            storedName = storedName,
            originalName = originalName,
            sizeBytes = sizeBytes,
            mimeType = mimeType,
            codec = codec,
            importedAt = importedAt,
            now = now
        )
    )

    override suspend fun updateThumbPath(videoId: Long, thumbPath: String) {
        videoDao.updateThumbPath(videoId, thumbPath)
    }
}
