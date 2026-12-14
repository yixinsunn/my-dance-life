package com.yixinsunn.mydancelife.data

import androidx.room.withTransaction

object MetadataSnapshotFactory {

    suspend fun build(database: AppDatabase, exportedAt: Long): MetadataSnapshot =
        database.withTransaction {
            MetadataSnapshot(
                schemaVersion = 3,
                exportedAt = exportedAt,
                videos = database.videoDao().getAll().map { video ->
                    VideoExport(
                        id = video.id,
                        storedName = video.storedName,
                        originalName = video.originalName,
                        durationMs = video.durationMs,
                        sizeBytes = video.sizeBytes,
                        takenAt = video.takenAt,
                        importedAt = video.importedAt,
                        mimeType = video.mimeType,
                        codec = video.codec,
                        frameRate = video.frameRate,
                        frameRateMode = video.frameRateMode,
                        thumbPath = video.thumbPath
                    )
                },
                tags = database.tagDao().getAll().map {
                    TagExport(it.id, it.name, it.createdAt)
                },
                videoTags = database.tagDao().getAllVideoTags().map {
                    VideoTagExport(it.videoId, it.tagId)
                },
                albums = database.albumDao().getAll().map {
                    AlbumExport(it.id, it.name, it.parentId, it.sortOrder)
                },
                videoAlbums = database.albumDao().getAllVideoAlbums().map {
                    VideoAlbumExport(it.videoId, it.albumId)
                },
                timelineNotes = database.timelineNoteDao().getAll().map {
                    TimelineNoteExport(
                        it.id,
                        it.videoId,
                        it.positionMs,
                        it.content,
                        it.createdAt,
                        it.updatedAt
                    )
                },
                globalNotes = database.globalNoteDao().getAll().map {
                    GlobalNoteExport(it.id, it.videoId, it.content, it.contentPlain, it.updatedAt)
                },
                freeNotes = database.freeNoteDao().getAll().map {
                    FreeNoteExport(it.id, it.content, it.contentPlain, it.createdAt, it.updatedAt)
                },
                plans = database.planDao().getAll().map {
                    PlanExport(
                        it.id,
                        it.title,
                        it.detail,
                        it.detailPlain,
                        it.priority,
                        it.status,
                        it.sortOrder,
                        it.completedAt
                    )
                }
            )
        }
}
