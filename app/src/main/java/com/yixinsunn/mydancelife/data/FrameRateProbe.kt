package com.yixinsunn.mydancelife.data

import android.media.MediaExtractor
import android.media.MediaFormat
import com.yixinsunn.mydancelife.domain.FrameRateAnalyzer
import java.io.File
import java.nio.ByteBuffer

object FrameRateProbe {

    data class Result(
        val mode: String,
        val deltasMs: List<Double>
    )

    fun probe(file: File): String = probeDetailed(file).mode

    fun probeDetailed(file: File): Result {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(file.absolutePath)
            val videoTrack = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index)
                    .getString(MediaFormat.KEY_MIME)
                    ?.startsWith("video/") == true
            } ?: return Result("UNKNOWN", emptyList())
            extractor.selectTrack(videoTrack)

            val frameTimesUs = mutableListOf<Long>()
            val buffer = ByteBuffer.allocateDirect(256 * 1024)
            while (frameTimesUs.size < 120 && extractor.readSampleData(buffer, 0) >= 0) {
                frameTimesUs += extractor.sampleTime
                extractor.advance()
            }
            val deltas = frameTimesUs.sorted().zipWithNext { a, b -> (b - a) / 1000.0 }
            Result(FrameRateAnalyzer.analyze(frameTimesUs).name, deltas)
        } catch (_: Exception) {
            Result("UNKNOWN", emptyList())
        } finally {
            extractor.release()
        }
    }
}
