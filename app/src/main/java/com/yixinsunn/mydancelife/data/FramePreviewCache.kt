package com.yixinsunn.mydancelife.data

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.LruCache

object FramePreviewCache {

    private const val MAX_BYTES = 12 * 1024 * 1024

    private val cache = object : LruCache<String, Bitmap>(MAX_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun get(videoPath: String, positionMs: Long): Bitmap? {
        val key = "$videoPath@$positionMs"
        cache.get(key)?.let { return it }
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(videoPath)
            retriever.getFrameAtTime(
                positionMs * 1000L,
                MediaMetadataRetriever.OPTION_CLOSEST
            )?.also { bitmap -> cache.put(key, bitmap) }
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    fun clear() {
        cache.evictAll()
    }

    fun size(): Int = cache.size()
}
