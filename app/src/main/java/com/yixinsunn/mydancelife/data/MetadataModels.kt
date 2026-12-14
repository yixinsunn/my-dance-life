package com.yixinsunn.mydancelife.data

import kotlinx.serialization.Serializable

@Serializable
data class VideoExport(
    val id: Long,
    val storedName: String,
    val originalName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val takenAt: Long,
    val importedAt: Long
)

@Serializable
data class MetadataSnapshot(
    val schemaVersion: Int,
    val exportedAt: Long,
    val videos: List<VideoExport> = emptyList()
)
