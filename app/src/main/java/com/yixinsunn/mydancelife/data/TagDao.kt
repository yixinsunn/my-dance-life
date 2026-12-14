package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Query("SELECT * FROM tags ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): TagEntity?

    @Insert
    suspend fun insert(tag: TagEntity): Long

    @Query("UPDATE tags SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM tags WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addVideoTag(relation: VideoTagEntity)

    @Query("DELETE FROM video_tags WHERE videoId = :videoId AND tagId = :tagId")
    suspend fun removeVideoTag(videoId: Long, tagId: Long)

    @Query(
        "SELECT v.* FROM videos v " +
            "INNER JOIN video_tags vt ON v.id = vt.videoId " +
            "INNER JOIN tags t ON t.id = vt.tagId " +
            "WHERE t.name IN (:tagNames) " +
            "GROUP BY v.id HAVING COUNT(DISTINCT t.id) = :tagCount " +
            "ORDER BY v.takenAt DESC"
    )
    fun observeVideosWithAllTags(
        tagNames: List<String>,
        tagCount: Int
    ): Flow<List<VideoEntity>>

    @Query(
        "SELECT t.* FROM tags t INNER JOIN video_tags vt ON t.id = vt.tagId " +
            "WHERE vt.videoId = :videoId ORDER BY t.name ASC"
    )
    fun observeTagsForVideo(videoId: Long): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags ORDER BY id ASC")
    suspend fun getAll(): List<TagEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tags: List<TagEntity>)

    @Query("SELECT * FROM video_tags")
    suspend fun getAllVideoTags(): List<VideoTagEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllVideoTags(relations: List<VideoTagEntity>)

    @Query("DELETE FROM video_tags")
    suspend fun deleteAllVideoTags()
}
