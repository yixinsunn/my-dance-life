package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface VideoDao {
    @Insert
    suspend fun insert(video: VideoEntity): Long

    @Query("SELECT * FROM videos WHERE id = :id")
    suspend fun getById(id: Long): VideoEntity?

    @Query("SELECT * FROM videos ORDER BY takenAt DESC")
    suspend fun getAll(): List<VideoEntity>

    @Query("DELETE FROM videos WHERE id = :id")
    suspend fun deleteById(id: Long)
}
