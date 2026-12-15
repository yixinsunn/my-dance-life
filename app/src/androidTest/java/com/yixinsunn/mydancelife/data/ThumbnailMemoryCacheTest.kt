package com.yixinsunn.mydancelife.data

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThumbnailMemoryCacheTest {

    @Before
    fun clearCache() {
        ThumbnailMemoryCache.clear()
    }

    @Test
    fun storesAndRetrievesBitmap() {
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.GRAY)
        }

        ThumbnailMemoryCache.put("a", bitmap)

        assertSame(bitmap, ThumbnailMemoryCache.get("a"))
    }

    @Test
    fun clearRemovesAllEntries() {
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        ThumbnailMemoryCache.put("a", bitmap)

        ThumbnailMemoryCache.clear()

        assertNull(ThumbnailMemoryCache.get("a"))
    }
}
