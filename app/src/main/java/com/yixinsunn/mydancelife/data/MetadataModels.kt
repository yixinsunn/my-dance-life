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
    val importedAt: Long,
    val mimeType: String = "",
    val codec: String = "",
    val frameRate: Double? = null,
    val frameRateMode: String = "UNKNOWN",
    val thumbPath: String? = null
)

@Serializable
data class MetadataSnapshot(
    val schemaVersion: Int,
    val exportedAt: Long,
    val videos: List<VideoExport> = emptyList(),
    val tags: List<TagExport> = emptyList(),
    val videoTags: List<VideoTagExport> = emptyList(),
    val albums: List<AlbumExport> = emptyList(),
    val videoAlbums: List<VideoAlbumExport> = emptyList(),
    val timelineNotes: List<TimelineNoteExport> = emptyList(),
    val globalNotes: List<GlobalNoteExport> = emptyList(),
    val freeNotes: List<FreeNoteExport> = emptyList(),
    val plans: List<PlanExport> = emptyList()
)

@Serializable
data class TagExport(val id: Long, val name: String, val createdAt: Long)

@Serializable
data class VideoTagExport(val videoId: Long, val tagId: Long)

@Serializable
data class AlbumExport(val id: Long, val name: String, val parentId: Long?, val sortOrder: Int)

@Serializable
data class VideoAlbumExport(val videoId: Long, val albumId: Long)

@Serializable
data class TimelineNoteExport(
    val id: Long,
    val videoId: Long,
    val positionMs: Long,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class GlobalNoteExport(
    val id: Long,
    val videoId: Long,
    val content: String,
    val contentPlain: String,
    val updatedAt: Long
)

@Serializable
data class FreeNoteExport(
    val id: Long,
    val content: String,
    val contentPlain: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class PlanExport(
    val id: Long,
    val title: String,
    val detail: String,
    val detailPlain: String,
    val priority: String,
    val status: String,
    val sortOrder: Double,
    val completedAt: Long?
)
