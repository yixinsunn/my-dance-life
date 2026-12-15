package com.yixinsunn.mydancelife.domain

data class Album(
    val id: Long,
    val name: String,
    val parentId: Long?,
    val sortOrder: Int
)
