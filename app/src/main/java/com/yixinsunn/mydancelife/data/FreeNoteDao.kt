package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FreeNoteDao {

    @Query("SELECT * FROM free_notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<FreeNoteEntity>>

    @Query("SELECT * FROM free_notes WHERE id = :id")
    suspend fun getById(id: Long): FreeNoteEntity?

    @Insert
    suspend fun insert(note: FreeNoteEntity): Long

    @Update
    suspend fun update(note: FreeNoteEntity)

    @Delete
    suspend fun delete(note: FreeNoteEntity)

    @Query(
        "SELECT * FROM free_notes WHERE contentPlain LIKE '%' || :pattern || '%' " +
            "ESCAPE '\\' ORDER BY updatedAt DESC"
    )
    suspend fun searchByPlain(pattern: String): List<FreeNoteEntity>

    @Query("SELECT * FROM free_notes ORDER BY id ASC")
    suspend fun getAll(): List<FreeNoteEntity>

    @Insert
    suspend fun insertAll(notes: List<FreeNoteEntity>)
}
