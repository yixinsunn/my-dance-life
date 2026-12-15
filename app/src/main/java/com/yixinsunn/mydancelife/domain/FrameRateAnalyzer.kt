package com.yixinsunn.mydancelife.domain

import kotlin.math.abs

enum class FrameRateMode {
    CFR,
    VFR,
    UNKNOWN
}

object FrameRateAnalyzer {

    const val TOLERANCE_MS = 2.0

    fun analyze(frameTimesUs: List<Long>): FrameRateMode {
        if (frameTimesUs.size < 3) return FrameRateMode.UNKNOWN
        val sortedTimes = frameTimesUs.sorted()
        val deltasMs = sortedTimes.zipWithNext { first, second ->
            (second - first) / 1000.0
        }
        val medianDelta = deltasMs.sorted()[deltasMs.size / 2]
        val consistentCount = deltasMs.count { delta ->
            abs(delta - medianDelta) <= TOLERANCE_MS
        }
        return if (consistentCount.toDouble() / deltasMs.size >= 0.95) {
            FrameRateMode.CFR
        } else {
            FrameRateMode.VFR
        }
    }
}
