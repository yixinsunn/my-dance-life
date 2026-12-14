package com.yixinsunn.mydancelife.data

import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File

data class VideoFormat(
    val containerExtension: String,
    val videoMime: String
)

object FormatProbe {

    fun probe(file: File): VideoFormat? {
        if (!file.exists()) return null
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(file.absolutePath)
            var videoMime: String? = null
            for (index in 0 until extractor.trackCount) {
                val mime = extractor.getTrackFormat(index)
                    .getString(MediaFormat.KEY_MIME)
                    ?: continue
                if (mime.startsWith("video/")) {
                    videoMime = mime
                    break
                }
            }
            videoMime?.let { VideoFormat(file.extension.lowercase(), it) }
        } catch (_: Exception) {
            null
        } finally {
            extractor.release()
        }
    }
}
