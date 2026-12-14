package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class BatchItem(
    val displayName: String,
    val importAction: suspend () -> BatchImportOutcome
)

sealed class BatchImportOutcome {
    data class Success(val videoId: Long) : BatchImportOutcome()
    data class Failure(val reason: String) : BatchImportOutcome()
}

data class BatchFailure(
    val displayName: String,
    val reason: String
)

data class BatchProgress(
    val currentIndex: Int,
    val total: Int,
    val currentName: String?,
    val successCount: Int,
    val failures: List<BatchFailure>,
    val finished: Boolean
)

class BatchImportUseCase {

    fun run(items: List<BatchItem>): Flow<BatchProgress> = flow {
        val failures = mutableListOf<BatchFailure>()
        var successCount = 0

        items.forEachIndexed { index, item ->
            currentCoroutineContext().ensureActive()
            emit(
                BatchProgress(
                    currentIndex = index + 1,
                    total = items.size,
                    currentName = item.displayName,
                    successCount = successCount,
                    failures = failures.toList(),
                    finished = false
                )
            )
            when (val outcome = item.importAction()) {
                is BatchImportOutcome.Success -> successCount++
                is BatchImportOutcome.Failure ->
                    failures += BatchFailure(item.displayName, outcome.reason)
            }
        }

        emit(
            BatchProgress(
                currentIndex = items.size,
                total = items.size,
                currentName = null,
                successCount = successCount,
                failures = failures.toList(),
                finished = true
            )
        )
    }
}
