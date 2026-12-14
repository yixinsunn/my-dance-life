package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class RestoreGateTest {

    @Test
    fun availableWhenDatabaseIsCorrupt() {
        val gate = RestoreGate.evaluate(databaseHealthy = false, videoCount = 0, hasBackup = true)

        assertEquals(RestoreAvailability.Available.DatabaseCorrupt, gate)
    }

    @Test
    fun availableWhenDatabaseIsEmptyAndBackupExists() {
        val gate = RestoreGate.evaluate(databaseHealthy = true, videoCount = 0, hasBackup = true)

        assertEquals(RestoreAvailability.Available.DatabaseEmpty, gate)
    }

    @Test
    fun unavailableWhenDatabaseHasVideos() {
        val gate = RestoreGate.evaluate(databaseHealthy = true, videoCount = 3, hasBackup = true)

        assertEquals(RestoreAvailability.Unavailable.NormalState, gate)
    }

    @Test
    fun unavailableWhenDatabaseIsEmptyButNoBackupExists() {
        val gate = RestoreGate.evaluate(databaseHealthy = true, videoCount = 0, hasBackup = false)

        assertEquals(RestoreAvailability.Unavailable.NoBackup, gate)
    }

    @Test
    fun unavailableWhileIntegrityIsStillUnknown() {
        val gate = RestoreGate.evaluate(databaseHealthy = null, videoCount = 0, hasBackup = true)

        assertEquals(RestoreAvailability.Unavailable.Checking, gate)
    }
}
