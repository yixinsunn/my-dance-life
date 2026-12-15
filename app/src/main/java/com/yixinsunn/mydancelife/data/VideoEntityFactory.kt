package com.yixinsunn.mydancelife.data

import com.yixinsunn.mydancelife.domain.TakenAtPolicy

object VideoEntityFactory {

    fun create(
        raw: RawVideoMetadata,
        storedName: String,
        originalName: String,
        sizeBytes: Long,
        mimeType: String,
        codec: String,
        importedAt: Long,
        now: Long
    ): VideoEntity = VideoEntity(
        storedName = storedName,
        originalName = originalName,
        durationMs = raw.durationMs,
        sizeBytes = sizeBytes,
        mimeType = mimeType,
        codec = codec,
        frameRate = raw.frameRate,
        frameRateMode = raw.frameRateMode,
        takenAt = TakenAtPolicy.resolve(raw.takenAtCandidate, importedAt, now),
        importedAt = importedAt,
        thumbPath = null
    )
}
