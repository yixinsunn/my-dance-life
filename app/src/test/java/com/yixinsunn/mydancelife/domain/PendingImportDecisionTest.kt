package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingImportDecisionTest {

    @Test
    fun cancelResolvesPendingDecisionAsSkip() = runBlocking {
        val gate = PendingImportDecision()
        val decision = gate.request()

        gate.cancel()

        assertTrue(decision.isCompleted)
        assertFalse(decision.await())
    }
}
