package com.yixinsunn.mydancelife.data

class VideoImportRecorder(private val videoDao: VideoDao) {

    suspend fun record(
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
}
