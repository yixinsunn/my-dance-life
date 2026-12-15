package com.yixinsunn.mydancelife.data

import android.media.MediaExtractor
import android.media.MediaFormat
import kotlin.math.abs

object KeyframeResolver {
    fun closestSyncFrameMs(videoPath: String, positionMs: Long): Long? {
        if (positionMs < 0L) return null
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(videoPath)
            val videoTrack = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index)
                    .getString(MediaFormat.KEY_MIME)
                    ?.startsWith("video/") == true
            } ?: return null
            extractor.selectTrack(videoTrack)
            val targetUs = positionMs.coerceAtMost(Long.MAX_VALUE / 1_000L) * 1_000L
            extractor.seekTo(targetUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            val previous = extractor.sampleTime.takeIf { it >= 0L }?.div(1_000L)
            extractor.seekTo(targetUs, MediaExtractor.SEEK_TO_NEXT_SYNC)
            val next = extractor.sampleTime.takeIf { it >= 0L }?.div(1_000L)
            when {
                previous == null -> next
                next == null -> previous
                abs(positionMs - previous) <= abs(next - positionMs) -> previous
                else -> next
            }
        } catch (_: Exception) {
            null
        } finally {
            extractor.release()
        }
    }
}
