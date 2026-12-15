package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.RawVideoMetadata
import com.yixinsunn.mydancelife.data.VideoEntity

interface ImportVideoStore {
    suspend fun findDuplicates(sizeBytes: Long, durationMs: Long): List<VideoEntity>

    suspend fun record(
        raw: RawVideoMetadata,
        storedName: String,
        originalName: String,
        sizeBytes: Long,
        mimeType: String,
        codec: String,
        importedAt: Long,
        now: Long
    ): Long

    suspend fun updateThumbPath(videoId: Long, thumbPath: String)
}
