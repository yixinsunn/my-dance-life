package com.yixinsunn.mydancelife.ui.video

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.yixinsunn.mydancelife.data.ThumbnailMemoryCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun VideoThumbnail(
    path: String?,
    modifier: Modifier
) {
    if (path == null) {
        PlaceholderThumbnail(modifier)
        return
    }

    var bitmap by remember(path) {
        mutableStateOf(ThumbnailMemoryCache.get(path))
    }
    LaunchedEffect(path) {
        if (bitmap == null) {
            bitmap = withContext(Dispatchers.IO) {
                BitmapFactory.decodeFile(path)?.also { decoded ->
                    ThumbnailMemoryCache.put(path, decoded)
                }
            }
        }
    }

    val current = bitmap
    if (current != null) {
        Image(
            bitmap = current.asImageBitmap(),
            contentDescription = "视频缩略图",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        PlaceholderThumbnail(modifier)
    }
}

@Composable
private fun PlaceholderThumbnail(modifier: Modifier) {
    Box {
        Surface(
            modifier = modifier,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {}
    }
}
