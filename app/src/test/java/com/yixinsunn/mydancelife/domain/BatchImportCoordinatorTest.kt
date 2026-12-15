package com.yixinsunn.mydancelife.domain

import java.io.File
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BatchImportCoordinatorTest {

    @Test
    fun duplicateSkippedByUserIsReportedAsFailure() = runBlocking {
        val calls = mutableListOf<Boolean>()
        val coordinator = coordinator(
            importOne = { _, allowDuplicate ->
                calls += allowDuplicate
                ImportResult.Duplicate(existingCount = 1)
            },
            duplicateDecision = { false }
        )

        val finalState = coordinator.run(listOf(source("dup.mp4"))).toList().last()

        assertEquals(listOf(false), calls)
        assertEquals(1, finalState.failures.size)
        assertTrue(finalState.failures.first().reason.contains("疑似重复"))
    }

    @Test
    fun duplicateConfirmedByUserImportsAnyway() = runBlocking {
        val calls = mutableListOf<Boolean>()
        val coordinator = coordinator(
            importOne = { _, allowDuplicate ->
                calls += allowDuplicate
                if (allowDuplicate) {
                    ImportResult.Success(videoId = 9, storedName = "stored.mp4")
                } else {
                    ImportResult.Duplicate(existingCount = 1)
                }
            },
            duplicateDecision = { true }
        )

        val finalState = coordinator.run(listOf(source("dup.mp4"))).toList().last()

        assertEquals(listOf(false, true), calls)
        assertEquals(1, finalState.successCount)
        assertTrue(finalState.failures.isEmpty())
    }

    @Test
    fun continuesAfterFailureAndSummarizes() = runBlocking {
        var index = 0
        val coordinator = coordinator(
            importOne = { _, _ ->
                index++
                when (index) {
                    1 -> ImportResult.Success(1, "a.mp4")
                    2 -> ImportResult.Failure(ImportFailureReason.UNSUPPORTED_FORMAT, "格式不支持")
                    else -> ImportResult.Success(3, "c.mp4")
                }
            },
            duplicateDecision = { false }
        )

        val finalState = coordinator.run(
            listOf(source("a.mp4"), source("b.mp4"), source("c.mp4"))
        ).toList().last()

        assertEquals(2, finalState.successCount)
        assertEquals(1, finalState.failures.size)
        assertEquals("格式不支持", finalState.failures.first().reason)
    }

    @Test
    fun onItemFinishedRunsOnlyAfterDuplicateDecisionAndConfirmedImport() = runBlocking {
        val events = mutableListOf<String>()
        val coordinator = BatchImportCoordinator(
            importOne = { _, allowDuplicate ->
                if (allowDuplicate) {
                    events += "confirmed-import"
                    ImportResult.Success(videoId = 1, storedName = "stored.mp4")
                } else {
                    events += "first-import"
                    ImportResult.Duplicate(existingCount = 1)
                }
            },
            duplicateDecision = {
                events += "duplicate-decision"
                true
            },
            onItemFinished = { events += "finished" }
        )

        val finalState = coordinator.run(listOf(source("dup.mp4"))).toList().last()

        assertEquals(1, finalState.successCount)
        assertEquals(
            listOf("first-import", "duplicate-decision", "confirmed-import", "finished"),
            events
        )
    }

    private fun coordinator(
        importOne: suspend (ImportSource, Boolean) -> ImportResult,
        duplicateDecision: suspend (ImportSource) -> Boolean
    ) = BatchImportCoordinator(
        importOne = importOne,
        duplicateDecision = duplicateDecision
    )

    private fun source(name: String) = ImportSource(
        displayName = name,
        file = File(name)
    )
}
