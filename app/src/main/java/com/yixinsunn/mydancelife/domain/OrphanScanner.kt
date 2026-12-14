package com.yixinsunn.mydancelife.domain

import java.io.File

data class OrphanScanReport(
    val quarantinedVideos: List<String>,
    val quarantinedThumbnails: List<String>,
    val deletedTemporaryFiles: Int,
    val failedMoves: List<String>,
    val quarantinedDetailFrames: List<String> = emptyList()
)

object OrphanScanner {

    fun scan(
        videosDirectory: File,
        thumbnailsDirectory: File,
        knownVideoNames: Set<String>,
        quarantineDirectory: File,
        detailFramesDirectory: File? = null
    ): OrphanScanReport {
        val quarantinedVideos = mutableListOf<String>()
        val quarantinedThumbnails = mutableListOf<String>()
        val quarantinedDetailFrames = mutableListOf<String>()
        val failedMoves = mutableListOf<String>()
        var deletedTemporaryFiles = 0

        videosDirectory.listFiles()?.forEach { file ->
            if (!file.isFile) return@forEach
            when {
                file.name.endsWith(".tmp") -> {
                    if (file.delete()) deletedTemporaryFiles++
                }
                file.name !in knownVideoNames -> {
                    if (moveTo(file, File(quarantineDirectory, "videos"))) {
                        quarantinedVideos += file.name
                    } else {
                        failedMoves += file.name
                    }
                }
            }
        }

        val knownThumbnailNames = knownVideoNames.map { "$it.jpg" }.toSet()
        thumbnailsDirectory.listFiles()?.forEach { file ->
            if (!file.isFile) return@forEach
            if (file.name !in knownThumbnailNames) {
                if (moveTo(file, File(quarantineDirectory, "thumbnails"))) {
                    quarantinedThumbnails += file.name
                } else {
                    failedMoves += file.name
                }
            }
        }

        detailFramesDirectory?.listFiles()?.forEach { file ->
            if (!file.isFile) return@forEach
            if (file.name !in knownThumbnailNames) {
                if (moveTo(file, File(quarantineDirectory, "detailFrames"))) {
                    quarantinedDetailFrames += file.name
                } else {
                    failedMoves += file.name
                }
            }
        }

        return OrphanScanReport(
            quarantinedVideos = quarantinedVideos,
            quarantinedThumbnails = quarantinedThumbnails,
            deletedTemporaryFiles = deletedTemporaryFiles,
            failedMoves = failedMoves,
            quarantinedDetailFrames = quarantinedDetailFrames
        )
    }

    private fun moveTo(source: File, targetDirectory: File): Boolean {
        targetDirectory.mkdirs()
        return source.renameTo(File(targetDirectory, source.name))
    }
}
