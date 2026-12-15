package com.yixinsunn.mydancelife.data

import com.yixinsunn.mydancelife.domain.TimelineNote
import com.yixinsunn.mydancelife.domain.TimelineNoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTimelineNoteRepository(
    private val dao: TimelineNoteDao
) : TimelineNoteRepository {

    override fun observe(videoId: Long): Flow<List<TimelineNote>> =
        dao.observeForVideo(videoId).map { entities ->
            entities.map { entity ->
                TimelineNote(
                    id = entity.id,
                    videoId = entity.videoId,
                    positionMs = entity.positionMs,
                    content = entity.content
                )
            }
        }
}
