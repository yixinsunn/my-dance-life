package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TakenAtPolicyTest {

    private val importedAt = 10_000L
    private val now = 20_000L

    @Test
    fun usesCandidateWhenValid() {
        assertEquals(15_000L, TakenAtPolicy.resolve(15_000L, importedAt, now))
    }

    @Test
    fun fallsBackWhenCandidateMissing() {
        assertEquals(importedAt, TakenAtPolicy.resolve(null, importedAt, now))
    }

    @Test
    fun fallsBackWhenCandidateIsEpochOrBefore() {
        assertEquals(importedAt, TakenAtPolicy.resolve(0L, importedAt, now))
        assertEquals(importedAt, TakenAtPolicy.resolve(-5L, importedAt, now))
    }

    @Test
    fun fallsBackWhenCandidateIsMoreThanOneDayInFuture() {
        val beyondOneDay = now + TakenAtPolicy.FUTURE_TOLERANCE_MS + 1
        assertEquals(importedAt, TakenAtPolicy.resolve(beyondOneDay, importedAt, now))
    }

    @Test
    fun acceptsCandidateWithinOneDayInFutureTolerance() {
        val withinTolerance = now + TakenAtPolicy.FUTURE_TOLERANCE_MS
        assertEquals(withinTolerance, TakenAtPolicy.resolve(withinTolerance, importedAt, now))
    }
}
