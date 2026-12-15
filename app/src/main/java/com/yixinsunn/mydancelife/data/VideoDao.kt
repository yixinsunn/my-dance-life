package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Insert
    suspend fun insert(video: VideoEntity): Long

    @Query("SELECT * FROM videos WHERE id = :id")
    suspend fun getById(id: Long): VideoEntity?

    @Query("SELECT * FROM videos ORDER BY takenAt DESC")
    suspend fun getAll(): List<VideoEntity>

    @Query("SELECT * FROM videos ORDER BY takenAt DESC")
    fun getAllFlow(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE sizeBytes = :sizeBytes AND durationMs = :durationMs")
    suspend fun findBySizeAndDuration(sizeBytes: Long, durationMs: Long): List<VideoEntity>

    @Query("DELETE FROM videos WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE videos SET thumbPath = :thumbPath WHERE id = :id")
    suspend fun updateThumbPath(id: Long, thumbPath: String)

    @Query("DELETE FROM videos")
    suspend fun deleteAll()

    @Insert
    suspend fun insertAll(videos: List<VideoEntity>)
}
