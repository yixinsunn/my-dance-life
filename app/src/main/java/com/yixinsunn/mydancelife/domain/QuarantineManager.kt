package com.yixinsunn.mydancelife.domain

import java.io.File

object QuarantineManager {

    fun list(quarantineDirectory: File): List<String> =
        quarantineDirectory.walkTopDown()
            .filter { it.isFile }
            .map { it.relativeTo(quarantineDirectory).path }
            .sorted()
            .toList()

    fun clear(quarantineDirectory: File): Int =
        quarantineDirectory.walkTopDown()
            .filter { it.isFile }
            .count { it.delete() }
}
