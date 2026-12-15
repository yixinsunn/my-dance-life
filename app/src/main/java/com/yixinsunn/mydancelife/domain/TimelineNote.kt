package com.yixinsunn.mydancelife.domain

data class TimelineNote(
    val id: Long,
    val videoId: Long,
    val positionMs: Long,
    val content: String
)
