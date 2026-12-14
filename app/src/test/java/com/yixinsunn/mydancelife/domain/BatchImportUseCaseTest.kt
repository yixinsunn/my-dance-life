package com.yixinsunn.mydancelife.domain

import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BatchImportUseCaseTest {

    private val useCase = BatchImportUseCase()

    @Test
    fun continuesAfterFailureAndSummarizesResults() = runBlocking {
        val items = listOf(
            item("a.mp4") { BatchImportOutcome.Success(1) },
            item("b.mp4") { BatchImportOutcome.Failure("格式不支持") },
            item("c.mp4") { BatchImportOutcome.Success(3) }
        )

        val states = useCase.run(items).toList()
        val finalState = states.last()

        assertTrue(finalState.finished)
        assertEquals(2, finalState.successCount)
        assertEquals(1, finalState.failures.size)
        assertEquals("格式不支持", finalState.failures.first().reason)
    }

    @Test
    fun emitsProgressForEveryItemInOrder() = runBlocking {
        val items = listOf(
            item("a.mp4") { BatchImportOutcome.Success(1) },
            item("b.mp4") { BatchImportOutcome.Success(2) }
        )

        val progress = useCase.run(items).toList().filterNot { it.finished }

        assertEquals(listOf(1, 2), progress.map { it.currentIndex })
        assertEquals(listOf("a.mp4", "b.mp4"), progress.map { it.currentName })
    }

    @Test
    fun emptyQueueFinishesWithZeroCounts() = runBlocking {
        val finalState = useCase.run(emptyList()).toList().last()

        assertTrue(finalState.finished)
        assertEquals(0, finalState.successCount)
        assertTrue(finalState.failures.isEmpty())
        assertEquals(0, finalState.total)
    }

    @Test
    fun cancellationStopsRemainingImports() = runBlocking {
        val secondImportStarted = AtomicBoolean(false)
        val firstImportStarted = Channel<Unit>(1)
        val items = listOf(
            item("slow.mp4") {
                firstImportStarted.send(Unit)
                delay(10_000)
                BatchImportOutcome.Success(1)
            },
            item("next.mp4") {
                secondImportStarted.set(true)
                BatchImportOutcome.Success(2)
            }
        )

        val collection = launch {
            useCase.run(items).collect { }
        }
        firstImportStarted.receive()
        collection.cancelAndJoin()

        assertFalse(secondImportStarted.get())
    }

    private fun item(
        name: String,
        action: suspend () -> BatchImportOutcome
    ) = BatchItem(displayName = name, importAction = action)
}
