package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.TimelineNoteEntity
import com.yixinsunn.mydancelife.data.VideoEntity
import com.yixinsunn.mydancelife.data.VideoSearchDao

data class VideoSearchResult(
    val matchedVideos: List<VideoEntity>,
    val timelineNoteHits: List<TimelineNoteEntity>
)

class VideoSearchUseCase(private val dao: VideoSearchDao) {

    suspend fun search(
        keyword: String,
        requiredTags: Set<String> = emptySet()
    ): VideoSearchResult {
        val trimmed = keyword.trim()
        val pattern = LikeQuery.escape(trimmed)
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }

        val byName = if (trimmed.isNotEmpty()) dao.searchByName(pattern) else emptyList()
        val byGlobalNote = if (trimmed.isNotEmpty()) {
            val notes = dao.searchGlobalNotes(pattern)
            if (notes.isEmpty()) emptyList()
            else dao.getVideosByIds(notes.map { it.videoId }.distinct())
        } else {
            emptyList()
        }
        val byTags = if (requiredTags.isNotEmpty()) {
            dao.searchVideosByTags(requiredTags.toList(), requiredTags.size)
        } else {
            emptyList()
        }
        val byTagName = if (trimmed.isNotEmpty()) {
            dao.searchVideosByTagName(pattern)
        } else {
            emptyList()
        }
        val byTagTokensAnd = if (tokens.size > 1) {
            dao.searchVideosByTags(tokens, tokens.size)
        } else {
            emptyList()
        }
        val timelineHits = if (trimmed.isNotEmpty()) {
            dao.searchTimelineNotes(pattern)
        } else {
            emptyList()
        }

        return VideoSearchResult(
            matchedVideos = (byName + byGlobalNote + byTags + byTagName + byTagTokensAnd)
                .distinctBy { it.id }
                .sortedByDescending { it.takenAt },
            timelineNoteHits = timelineHits
        )
    }
}
