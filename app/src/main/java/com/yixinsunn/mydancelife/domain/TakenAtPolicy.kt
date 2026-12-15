package com.yixinsunn.mydancelife.domain

object TakenAtPolicy {

    const val FUTURE_TOLERANCE_MS = 24L * 60L * 60L * 1000L

    fun resolve(candidate: Long?, importedAt: Long, now: Long): Long {
        if (candidate == null || candidate <= 0 || candidate > now + FUTURE_TOLERANCE_MS) {
            return importedAt
        }
        return candidate
    }
}
