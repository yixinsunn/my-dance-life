package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.TagDao
import com.yixinsunn.mydancelife.data.TagEntity
import com.yixinsunn.mydancelife.data.VideoEntity
import com.yixinsunn.mydancelife.data.VideoTagEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

sealed class TagMutationResult {
    data class Success(val id: Long) : TagMutationResult()
    data object NameConflict : TagMutationResult()
}

class TagUseCase(
    private val dao: TagDao,
    private val now: () -> Long = System::currentTimeMillis
) {

    fun observeAll(): Flow<List<Tag>> =
        dao.observeAll().map { entities ->
            entities.map { Tag(it.id, it.name) }
        }

    suspend fun create(name: String): TagMutationResult {
        if (dao.getByName(name) != null) return TagMutationResult.NameConflict
        return TagMutationResult.Success(
            dao.insert(TagEntity(name = name, createdAt = now()))
        )
    }

    suspend fun rename(id: Long, name: String): Boolean {
        val existing = dao.getByName(name)
        if (existing != null && existing.id != id) return false
        dao.rename(id, name)
        return true
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun addTagToVideo(videoId: Long, tagId: Long) {
        dao.addVideoTag(VideoTagEntity(videoId, tagId))
    }

    suspend fun removeTagFromVideo(videoId: Long, tagId: Long) {
        dao.removeVideoTag(videoId, tagId)
    }

    fun observeVideosWithAllTags(tags: Set<String>): Flow<List<VideoEntity>> =
        if (tags.isEmpty()) flowOf(emptyList())
        else dao.observeVideosWithAllTags(tags.toList(), tags.size)
}
