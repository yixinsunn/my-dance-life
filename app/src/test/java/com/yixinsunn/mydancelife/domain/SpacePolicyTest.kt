package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpacePolicyTest {

    private val mb = 1024L * 1024L

    @Test
    fun allowsImportWithMarginAndDatabaseReserve() {
        assertTrue(SpacePolicy.canImport(requiredBytes = 500 * mb, availableBytes = 626 * mb))
    }

    @Test
    fun rejectsWhenFivePercentMarginMissing() {
        assertFalse(SpacePolicy.canImport(requiredBytes = 500 * mb, availableBytes = 520 * mb))
    }

    @Test
    fun rejectsWhenDatabaseReserveWouldBeConsumed() {
        assertFalse(SpacePolicy.canImport(requiredBytes = 500 * mb, availableBytes = 550 * mb))
    }

    @Test
    fun rejectsNonPositiveRequiredBytes() {
        assertFalse(SpacePolicy.canImport(requiredBytes = 0, availableBytes = 10_000 * mb))
    }

    @Test
    fun safImportAccountsForCacheAndTargetCopies() {
        assertTrue(SpacePolicy.canImportFromSaf(500 * mb, 1_100 * mb))
        assertFalse(SpacePolicy.canImportFromSaf(500 * mb, 1_099 * mb))
        assertFalse(SpacePolicy.canImportFromSaf(500 * mb, 626 * mb))
    }
}
