package com.yixinsunn.mydancelife.domain

class StartupCoordinator(
    private val integrityCheck: suspend () -> Boolean,
    private val loadKnownVideos: suspend () -> Set<String>,
    private val scanOrphans: suspend (Set<String>) -> Unit,
    private val exportIfNeeded: suspend () -> Unit
) {

    suspend fun run(): Boolean {
        val healthy = try {
            integrityCheck()
        } catch (_: Throwable) {
            false
        }
        if (!healthy) return false
        val knownVideos = try {
            loadKnownVideos()
        } catch (_: Throwable) {
            return false
        }
        try {
            scanOrphans(knownVideos)
        } catch (_: Throwable) {
            // 扫描失败不应阻断已经确认可用的数据库。
        }
        try {
            exportIfNeeded()
        } catch (_: Throwable) {
            // 导出是兜底能力，失败不应阻断启动。
        }
        return true
    }
}
