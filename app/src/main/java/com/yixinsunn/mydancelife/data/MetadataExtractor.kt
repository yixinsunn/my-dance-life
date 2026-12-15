package com.yixinsunn.mydancelife.data

import android.media.MediaMetadataRetriever
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object MetadataExtractor {

    fun extract(file: File): RawVideoMetadata? {
        if (!file.exists()) return null
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val durationMs = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: return null
            val frameRate = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)
                ?.toDoubleOrNull()
            val takenAt = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE)
                ?.let(::parseMetadataDate)
            RawVideoMetadata(
                durationMs = durationMs,
                frameRate = frameRate,
                takenAtCandidate = takenAt,
                frameRateMode = FrameRateProbe.probe(file)
            )
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    private fun parseMetadataDate(value: String): Long? = try {
        SimpleDateFormat("yyyyMMdd'T'HHmmss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(value)?.time
    } catch (_: Exception) {
        null
    }
}
