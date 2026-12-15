package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BatchImportCoordinator(
    private val importOne: suspend (ImportSource, Boolean) -> ImportResult,
    private val duplicateDecision: suspend (ImportSource) -> Boolean,
    private val batchImportUseCase: BatchImportUseCase = BatchImportUseCase(),
    private val onItemFinished: suspend (ImportSource) -> Unit = {}
) {

    fun run(sources: List<ImportSource>): Flow<BatchUiState> =
        batchImportUseCase.run(
            sources.map { source ->
                BatchItem(displayName = source.displayName) {
                    try {
                        resolveOutcome(source)
                    } finally {
                        onItemFinished(source)
                    }
                }
            }
        ).map { progress ->
            BatchUiState(
                total = progress.total,
                currentIndex = progress.currentIndex,
                currentName = progress.currentName,
                successCount = progress.successCount,
                failures = progress.failures,
                finished = progress.finished
            )
        }

    private suspend fun resolveOutcome(source: ImportSource): BatchImportOutcome {
        return when (val first = importOne(source, false)) {
            is ImportResult.Success -> BatchImportOutcome.Success(first.videoId)
            is ImportResult.Duplicate -> {
                if (!duplicateDecision(source)) {
                    BatchImportOutcome.Failure("疑似重复，已跳过")
                } else {
                    when (val confirmed = importOne(source, true)) {
                        is ImportResult.Success -> BatchImportOutcome.Success(confirmed.videoId)
                        is ImportResult.Failure -> BatchImportOutcome.Failure(confirmed.message())
                        is ImportResult.Duplicate -> BatchImportOutcome.Failure("疑似重复，已跳过")
                    }
                }
            }
            is ImportResult.Failure -> BatchImportOutcome.Failure(first.message())
        }
    }

    private fun ImportResult.Failure.message(): String =
        detail ?: when (reason) {
            ImportFailureReason.SOURCE_MISSING -> "源文件不存在"
            ImportFailureReason.UNSUPPORTED_FORMAT -> "格式不支持"
            ImportFailureReason.INSUFFICIENT_SPACE -> "存储空间不足"
            ImportFailureReason.METADATA_FAILED -> "无法读取视频信息"
            ImportFailureReason.COPY_FAILED -> "复制失败"
            ImportFailureReason.RECORD_FAILED -> "保存失败"
        }
}
