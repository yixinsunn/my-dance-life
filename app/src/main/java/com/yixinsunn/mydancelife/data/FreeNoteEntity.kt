package com.yixinsunn.mydancelife.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "free_notes")
data class FreeNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val contentPlain: String,
    val createdAt: Long,
    val updatedAt: Long
)
