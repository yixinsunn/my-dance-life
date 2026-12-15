package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class RestoreGateTest {

    @Test
    fun availableWhenDatabaseIsCorrupt() {
        val gate = RestoreGate.evaluate(databaseHealthy = false, hasAnyContent = false, hasBackup = true)

        assertEquals(RestoreAvailability.Available.DatabaseCorrupt, gate)
    }

    @Test
    fun availableWhenDatabaseIsEmptyAndBackupExists() {
        val gate = RestoreGate.evaluate(databaseHealthy = true, hasAnyContent = false, hasBackup = true)

        assertEquals(RestoreAvailability.Available.DatabaseEmpty, gate)
    }

    @Test
    fun unavailableWhenDatabaseHasAnyContent() {
        val gate = RestoreGate.evaluate(databaseHealthy = true, hasAnyContent = true, hasBackup = true)

        assertEquals(RestoreAvailability.Unavailable.NormalState, gate)
    }

    @Test
    fun unavailableWhenDatabaseIsEmptyButNoBackupExists() {
        val gate = RestoreGate.evaluate(databaseHealthy = true, hasAnyContent = false, hasBackup = false)

        assertEquals(RestoreAvailability.Unavailable.NoBackup, gate)
    }

    @Test
    fun unavailableWhileIntegrityIsStillUnknown() {
        val gate = RestoreGate.evaluate(databaseHealthy = null, hasAnyContent = false, hasBackup = true)

        assertEquals(RestoreAvailability.Unavailable.Checking, gate)
    }

    @Test
    fun unavailableWhileDatabaseContentIsStillLoading() {
        val gate = RestoreGate.evaluate(
            databaseHealthy = true,
            hasAnyContent = false,
            hasBackup = true,
            contentLoaded = false
        )

        assertEquals(RestoreAvailability.Unavailable.Checking, gate)
    }
}
