package com.yixinsunn.mydancelife.data

data class RawVideoMetadata(
    val durationMs: Long,
    val frameRate: Double?,
    val takenAtCandidate: Long?,
    val frameRateMode: String = "UNKNOWN"
)
