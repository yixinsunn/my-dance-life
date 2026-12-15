package com.yixinsunn.mydancelife.domain

import kotlin.math.ceil

object SpacePolicy {

    const val DB_RESERVE_BYTES = 100L * 1024 * 1024
    const val SAFETY_FACTOR = 1.05

    fun canImport(requiredBytes: Long, availableBytes: Long): Boolean {
        if (requiredBytes <= 0 || availableBytes <= 0) return false
        val requiredWithMargin = ceil(requiredBytes * SAFETY_FACTOR).toLong()
        return availableBytes >= requiredWithMargin &&
            availableBytes - requiredBytes >= DB_RESERVE_BYTES
    }

    fun canImportFromSaf(requiredBytes: Long, availableBytes: Long): Boolean {
        if (requiredBytes <= 0 || availableBytes <= requiredBytes) return false
        return canImport(requiredBytes, availableBytes - requiredBytes)
    }
}
