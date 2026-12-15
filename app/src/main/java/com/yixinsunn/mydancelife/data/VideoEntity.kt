package com.yixinsunn.mydancelife.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storedName: String,
    val originalName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val mimeType: String,
    val codec: String,
    val frameRate: Double?,
    val frameRateMode: String,
    val takenAt: Long,
    val importedAt: Long,
    val thumbPath: String?
)
