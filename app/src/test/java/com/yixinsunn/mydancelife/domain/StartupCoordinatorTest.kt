package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupCoordinatorTest {

    @Test
    fun corruptDatabaseSkipsAllDatabaseWork() = runBlocking {
        var loadedVideos = 0
        var scans = 0
        var exports = 0
        val coordinator = StartupCoordinator(
            integrityCheck = { false },
            loadKnownVideos = {
                loadedVideos++
                setOf("a.mp4")
            },
            scanOrphans = { scans++ },
            exportIfNeeded = { exports++ }
        )

        val healthy = coordinator.run()

        assertFalse(healthy)
        assertEquals(0, loadedVideos)
        assertEquals(0, scans)
        assertEquals(0, exports)
    }

    @Test
    fun healthyDatabaseLoadsVideosScansOrphansAndExports() = runBlocking {
        var known: Set<String> = emptySet()
        var scans = 0
        var exports = 0
        val coordinator = StartupCoordinator(
            integrityCheck = { true },
            loadKnownVideos = { setOf("a.mp4") },
            scanOrphans = { videos ->
                known = videos
                scans++
            },
            exportIfNeeded = { exports++ }
        )

        val healthy = coordinator.run()

        assertTrue(healthy)
        assertEquals(setOf("a.mp4"), known)
        assertEquals(1, scans)
        assertEquals(1, exports)
    }

    @Test
    fun databaseReadFailureReturnsUnhealthyInsteadOfStayingInCheckingState() = runBlocking {
        val coordinator = StartupCoordinator(
            integrityCheck = { true },
            loadKnownVideos = { error("database read failed") },
            scanOrphans = {},
            exportIfNeeded = {}
        )

        assertFalse(coordinator.run())
    }

    @Test
    fun orphanScanAndExportFailureDoNotBlockHealthyDatabase() = runBlocking {
        var exportAttempts = 0
        val coordinator = StartupCoordinator(
            integrityCheck = { true },
            loadKnownVideos = { setOf("a.mp4") },
            scanOrphans = { error("scan failed") },
            exportIfNeeded = {
                exportAttempts++
                error("export failed")
            }
        )

        assertTrue(coordinator.run())
        assertEquals(1, exportAttempts)
    }
}
