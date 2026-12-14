package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface TimelineNoteRepository {
    fun observe(videoId: Long): Flow<List<TimelineNote>>
}

class StubTimelineNoteRepository(
    private val notes: List<TimelineNote>
) : TimelineNoteRepository {
    override fun observe(videoId: Long): Flow<List<TimelineNote>> =
        flowOf(notes.filter { it.videoId == videoId })
}
