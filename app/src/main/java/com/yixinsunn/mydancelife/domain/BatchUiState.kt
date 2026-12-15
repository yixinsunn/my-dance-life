package com.yixinsunn.mydancelife.domain

data class BatchUiState(
    val total: Int,
    val currentIndex: Int,
    val currentName: String?,
    val successCount: Int,
    val failures: List<BatchFailure>,
    val finished: Boolean
)
