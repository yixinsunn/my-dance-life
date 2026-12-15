package com.yixinsunn.mydancelife.domain

object DedupePolicy {

    fun isDuplicate(
        candidateSizeBytes: Long,
        candidateDurationMs: Long,
        existingSizeBytes: Long,
        existingDurationMs: Long
    ): Boolean = candidateSizeBytes == existingSizeBytes &&
        candidateDurationMs == existingDurationMs
}
