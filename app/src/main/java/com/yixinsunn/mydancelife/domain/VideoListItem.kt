package com.yixinsunn.mydancelife.domain

data class VideoListItem(
    val id: Long,
    val displayName: String,
    val durationMs: Long,
    val thumbPath: String? = null
)
