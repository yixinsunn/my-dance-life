package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface GlobalNoteDao {

    @Query("SELECT * FROM global_notes WHERE videoId = :videoId LIMIT 1")
    fun observeForVideo(videoId: Long): Flow<GlobalNoteEntity?>

    @Query("SELECT * FROM global_notes WHERE videoId = :videoId LIMIT 1")
    suspend fun getForVideo(videoId: Long): GlobalNoteEntity?

    @Query("DELETE FROM global_notes WHERE videoId = :videoId")
    suspend fun deleteForVideo(videoId: Long)

    @Insert
    suspend fun insert(note: GlobalNoteEntity): Long

    @Query("SELECT * FROM global_notes ORDER BY id ASC")
    suspend fun getAll(): List<GlobalNoteEntity>

    @Insert
    suspend fun insertAll(notes: List<GlobalNoteEntity>)

    @Transaction
    suspend fun replaceForVideo(note: GlobalNoteEntity) {
        deleteForVideo(note.videoId)
        insert(note)
    }
}
