package com.yixinsunn.mydancelife.data

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object DatabasePromoter {

    private val sidecarSuffixes = listOf("-wal", "-shm", "-journal")

    fun promote(candidate: File, target: File) {
        check(candidate.isFile) { "恢复临时库不存在：${candidate.name}" }
        target.parentFile?.mkdirs()
        sidecarSuffixes.forEach { suffix ->
            val sidecar = File(target.path + suffix)
            if (sidecar.exists() && !sidecar.delete()) {
                error("无法清理旧数据库日志：${sidecar.name}")
            }
        }
        Files.move(
            candidate.toPath(),
            target.toPath(),
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING
        )
    }
}
