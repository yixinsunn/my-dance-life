package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TimelineNoteDao {

    @Query("SELECT * FROM timeline_notes WHERE videoId = :videoId ORDER BY positionMs ASC")
    fun observeForVideo(videoId: Long): Flow<List<TimelineNoteEntity>>

    @Query("SELECT * FROM timeline_notes WHERE videoId = :videoId ORDER BY positionMs ASC")
    suspend fun getForVideo(videoId: Long): List<TimelineNoteEntity>

    @Query("SELECT * FROM timeline_notes WHERE id = :id")
    suspend fun getById(id: Long): TimelineNoteEntity?

    @Insert
    suspend fun insert(note: TimelineNoteEntity): Long

    @Update
    suspend fun update(note: TimelineNoteEntity)

    @Delete
    suspend fun delete(note: TimelineNoteEntity)

    @Query("SELECT * FROM timeline_notes ORDER BY id ASC")
    suspend fun getAll(): List<TimelineNoteEntity>

    @Insert
    suspend fun insertAll(notes: List<TimelineNoteEntity>)
}
