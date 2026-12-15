package com.yixinsunn.mydancelife.data

import androidx.room.withTransaction
import com.yixinsunn.mydancelife.domain.PlanPriority
import com.yixinsunn.mydancelife.domain.PlanStatus

class RoomRestoreVideoStore(
    private val database: AppDatabase
) : RestoreVideoStore {

    private val videoDao: VideoDao = database.videoDao()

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
                    durationMs = video.durationMs.coerceAtLeast(0L),
                    sizeBytes = video.sizeBytes.coerceAtLeast(0L),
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

    override suspend fun restoreFull(snapshot: MetadataSnapshot) {
        database.withTransaction {
            val sqlite = database.openHelper.writableDatabase
            sqlite.execSQL("DELETE FROM video_tags")
            sqlite.execSQL("DELETE FROM video_albums")
            sqlite.execSQL("DELETE FROM timeline_notes")
            sqlite.execSQL("DELETE FROM global_notes")
            sqlite.execSQL("DELETE FROM videos")
            sqlite.execSQL("DELETE FROM tags")
            sqlite.execSQL("DELETE FROM albums")
            sqlite.execSQL("DELETE FROM free_notes")
            sqlite.execSQL("DELETE FROM plans")

            insertVideos(snapshot.videos)
            database.tagDao().insertAll(
                snapshot.tags.map { TagEntity(it.id, it.name, it.createdAt) }
            )
            database.albumDao().insertAll(
                snapshot.albums.map { AlbumEntity(it.id, it.name, it.parentId, it.sortOrder) }
            )
            database.freeNoteDao().insertAll(
                snapshot.freeNotes.map {
                    FreeNoteEntity(it.id, it.content, it.contentPlain, it.createdAt, it.updatedAt)
                }
            )
            database.planDao().insertAll(
                snapshot.plans.map {
                    PlanEntity(
                        it.id, it.title, it.detail, it.detailPlain,
                        priority = it.priority.takeIf { p -> p in validPriorities }
                            ?: PlanPriority.MEDIUM.name,
                        status = it.status.takeIf { s -> s in validStatuses }
                            ?: PlanStatus.TODO.name,
                        sortOrder = it.sortOrder.takeIf { v -> v.isFinite() } ?: 0.0,
                        completedAt = it.completedAt?.takeIf { ts -> ts > 0L }
                    )
                }
            )
            database.timelineNoteDao().insertAll(
                snapshot.timelineNotes.map {
                    TimelineNoteEntity(
                        it.id, it.videoId, it.positionMs.coerceAtLeast(0L),
                        it.content, it.createdAt, it.updatedAt
                    )
                }
            )
            val latestGlobalNotes = snapshot.globalNotes
                .groupBy { it.videoId }
                .map { (_, notes) ->
                    notes.maxWithOrNull(
                        compareBy<GlobalNoteExport> { it.updatedAt }.thenBy { it.id }
                    )!!
                }
            database.globalNoteDao().insertAll(
                latestGlobalNotes.map {
                    GlobalNoteEntity(it.id, it.videoId, it.content, it.contentPlain, it.updatedAt)
                }
            )
            database.tagDao().insertAllVideoTags(
                snapshot.videoTags.map { VideoTagEntity(it.videoId, it.tagId) }
            )
            database.albumDao().insertAllVideoAlbums(
                snapshot.videoAlbums.map { VideoAlbumEntity(it.videoId, it.albumId) }
            )
        }
    }

    private companion object {
        val validPriorities = setOf("HIGH", "MEDIUM", "LOW")
        val validStatuses = setOf("TODO", "DOING", "DONE")
    }
}
