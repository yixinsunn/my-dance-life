package com.yixinsunn.mydancelife.data

import java.io.File

class DetailFrameLoader(
    private val detailFramesDirectory: File,
    private val generate: (File, File) -> Boolean = DetailFrameGenerator::generate
) {

    fun cachedFile(storedName: String): File =
        File(detailFramesDirectory, "$storedName.jpg")

    fun loadOrGenerate(videoFile: File, storedName: String): File? {
        val cached = cachedFile(storedName)
        if (cached.exists() && cached.length() > 0L) return cached
        detailFramesDirectory.mkdirs()
        return if (generate(videoFile, cached)) cached else null
    }
}
