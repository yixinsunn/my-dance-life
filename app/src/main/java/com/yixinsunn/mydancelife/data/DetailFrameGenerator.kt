package com.yixinsunn.mydancelife.data

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import com.yixinsunn.mydancelife.domain.ThumbnailFramePolicy
import java.io.File

object DetailFrameGenerator {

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
            if (bitmap != null && ThumbnailFramePolicy.isNearBlack(ThumbnailGenerator.averageLuma(bitmap))) {
                bitmap.recycle()
                bitmap = retriever.getFrameAtTime(
                    ThumbnailFramePolicy.retryFrameTimeMs(durationMs) * 1000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                )
            }
            if (bitmap == null) return false

            outputFile.parentFile?.mkdirs()
            val written = outputFile.outputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
            }
            bitmap.recycle()
            written
        } catch (_: Exception) {
            false
        } finally {
            retriever.release()
        }
    }
}
