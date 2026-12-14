package com.yixinsunn.mydancelife.domain

class StartupCoordinator(
    private val integrityCheck: suspend () -> Boolean,
    private val loadKnownVideos: suspend () -> Set<String>,
    private val scanOrphans: suspend (Set<String>) -> Unit,
    private val exportIfNeeded: suspend () -> Unit
) {

    suspend fun run(): Boolean {
        val healthy = integrityCheck()
        if (!healthy) return false
        val knownVideos = loadKnownVideos()
        scanOrphans(knownVideos)
        exportIfNeeded()
        return true
    }
}
