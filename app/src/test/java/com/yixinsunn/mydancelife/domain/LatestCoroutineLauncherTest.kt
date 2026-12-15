package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Test

class LatestCoroutineLauncherTest {

    @Test
    fun newerRequestCancelsOlderAndOnlyLatestWritesResult() = runBlocking {
        val launcher = LatestCoroutineLauncher()
        val results = mutableListOf<String>()
        val gate = CompletableDeferred<Unit>()

        launcher.launch(this) {
            gate.await()
            results += "old"
        }
        launcher.launch(this) {
            results += "new"
        }
        gate.complete(Unit)
        yield()

        assertEquals(listOf("new"), results)
    }

    @Test
    fun cancelPreventsPendingRequestFromWritingResult() = runBlocking {
        val launcher = LatestCoroutineLauncher()
        val results = mutableListOf<String>()
        val gate = CompletableDeferred<Unit>()

        launcher.launch(this) {
            gate.await()
            results += "stale"
        }
        launcher.cancel()
        gate.complete(Unit)
        yield()

        assertEquals(emptyList<String>(), results)
    }
}
