package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.TimelineNoteDao
import com.yixinsunn.mydancelife.data.TimelineNoteEntity

class TimelineNoteUseCase(
    private val dao: TimelineNoteDao,
    private val now: () -> Long = System::currentTimeMillis
) {

    suspend fun create(videoId: Long, positionMs: Long, content: String): Long? {
        if (!InputValidation.isTimelineNoteValid(content)) return null
        val timestamp = now()
        return dao.insert(
            TimelineNoteEntity(
                videoId = videoId,
                positionMs = positionMs,
                content = content,
                createdAt = timestamp,
                updatedAt = timestamp
            )
        )
    }

    suspend fun update(noteId: Long, videoId: Long, positionMs: Long, content: String) {
        if (!InputValidation.isTimelineNoteValid(content)) return
        val existing = dao.getById(noteId) ?: return
        dao.update(
            existing.copy(
                videoId = videoId,
                positionMs = positionMs,
                content = content,
                updatedAt = now()
            )
        )
    }

    suspend fun delete(noteId: Long) {
        dao.getById(noteId)?.let { dao.delete(it) }
    }
}
