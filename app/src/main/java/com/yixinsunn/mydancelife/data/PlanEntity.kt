package com.yixinsunn.mydancelife.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plans")
data class PlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val detail: String,
    val detailPlain: String,
    val priority: String,
    val status: String,
    val sortOrder: Double,
    val completedAt: Long?
)
