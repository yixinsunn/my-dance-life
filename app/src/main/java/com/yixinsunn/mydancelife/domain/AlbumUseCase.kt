package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.AlbumDao
import com.yixinsunn.mydancelife.data.AlbumEntity
import com.yixinsunn.mydancelife.data.VideoAlbumEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AlbumUseCase(private val dao: AlbumDao) {

    fun observeAll(): Flow<List<Album>> =
        dao.observeAll().map { entities ->
            entities.map { Album(it.id, it.name, it.parentId, it.sortOrder) }
        }

    suspend fun create(name: String, parentId: Long?): Long? {
        val normalized = InputValidation.trimmedNameOrNull(name) ?: return null
        return dao.insert(
            AlbumEntity(
                name = normalized,
                parentId = parentId,
                sortOrder = 0
            )
        )
    }

    suspend fun rename(id: Long, name: String) {
        val normalized = InputValidation.trimmedNameOrNull(name) ?: return
        dao.rename(id, normalized)
    }

    suspend fun move(id: Long, newParentId: Long?): Boolean {
        var cursor = newParentId
        while (cursor != null) {
            if (cursor == id) return false
            cursor = dao.getById(cursor)?.parentId
        }
        dao.updateParent(id, newParentId)
        return true
    }

    suspend fun delete(id: Long, recursive: Boolean) {
        if (recursive) {
            deleteSubtree(id)
        } else {
            val album = dao.getById(id) ?: return
            dao.getChildren(id).forEach { child ->
                dao.updateParent(child.id, album.parentId)
            }
            dao.deleteById(id)
        }
    }

    suspend fun addVideoToAlbum(videoId: Long, albumId: Long) {
        dao.addVideoToAlbum(VideoAlbumEntity(videoId, albumId))
    }

    suspend fun removeVideoFromAlbum(videoId: Long, albumId: Long) {
        dao.removeVideoFromAlbum(videoId, albumId)
    }

    fun observeAlbumsForVideo(videoId: Long): Flow<List<Album>> =
        dao.observeAlbumsForVideo(videoId).map { entities ->
            entities.map { Album(it.id, it.name, it.parentId, it.sortOrder) }
        }

    private suspend fun deleteSubtree(id: Long) {
        dao.getChildren(id).forEach { child -> deleteSubtree(child.id) }
        dao.deleteById(id)
    }
}
