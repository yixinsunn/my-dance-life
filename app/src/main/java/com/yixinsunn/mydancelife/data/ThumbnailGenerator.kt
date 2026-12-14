package com.yixinsunn.mydancelife.data

import android.graphics.Bitmap
import android.graphics.Color
import android.media.MediaMetadataRetriever
import com.yixinsunn.mydancelife.domain.ThumbnailFramePolicy
import java.io.File
import kotlin.math.roundToInt

object ThumbnailGenerator {

    private const val MAX_DIMENSION = 320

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
            val scaled = scaleToMaxDimension(bitmap)
            if (scaled !== bitmap) bitmap.recycle()
            val written = outputFile.outputStream().use { output ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, output)
            }
            scaled.recycle()
            written
        } catch (_: Exception) {
            false
        } finally {
            retriever.release()
        }
    }

    private fun scaleToMaxDimension(bitmap: Bitmap): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= MAX_DIMENSION) return bitmap
        val scale = MAX_DIMENSION.toFloat() / largest
        val width = maxOf(1, (bitmap.width * scale).roundToInt())
        val height = maxOf(1, (bitmap.height * scale).roundToInt())
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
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
