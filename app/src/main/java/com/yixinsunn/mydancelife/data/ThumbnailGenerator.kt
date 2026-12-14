package com.yixinsunn.mydancelife.data

import android.graphics.Bitmap
import android.graphics.Color
import android.media.MediaMetadataRetriever
import com.yixinsunn.mydancelife.domain.ThumbnailFramePolicy
import java.io.File

object ThumbnailGenerator {

    fun generate(videoFile: File, outputFile: File): Boolean {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(videoFile.absolutePath)
            val durationMs = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: return false

            var bitmap = retriever.getFrameAtTime(
                ThumbnailFramePolicy.primaryFrameTimeMs(durationMs) * 1000L,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
            )
            if (bitmap != null && ThumbnailFramePolicy.isNearBlack(averageLuma(bitmap))) {
                bitmap.recycle()
                bitmap = retriever.getFrameAtTime(
                    ThumbnailFramePolicy.retryFrameTimeMs(durationMs) * 1000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                )
            }
            if (bitmap == null) return false

            outputFile.parentFile?.mkdirs()
            val written = outputFile.outputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
            }
            bitmap.recycle()
            written
        } catch (_: Exception) {
            false
        } finally {
            retriever.release()
        }
    }

    fun averageLuma(bitmap: Bitmap): Double {
        val scaled = Bitmap.createScaledBitmap(bitmap, 64, 36, true)
        val width = scaled.width
        val height = scaled.height
        var sum = 0.0
        for (x in 0 until width) {
            for (y in 0 until height) {
                val color = scaled.getPixel(x, y)
                sum += 0.2126 * Color.red(color) +
                    0.7152 * Color.green(color) +
                    0.0722 * Color.blue(color)
            }
        }
        if (scaled !== bitmap) scaled.recycle()
        return sum / (width * height)
    }
}
