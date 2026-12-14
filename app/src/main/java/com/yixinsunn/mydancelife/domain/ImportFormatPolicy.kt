package com.yixinsunn.mydancelife.domain

object ImportFormatPolicy {

    private val supportedExtensions = setOf("mp4", "mov", "m4v")
    private val supportedVideoMimes = setOf(
        "video/avc",
        "video/hevc",
        "video/mp4v-es"
    )

    fun isSupported(extension: String, videoMime: String?): Boolean =
        extension.lowercase() in supportedExtensions && videoMime in supportedVideoMimes
}
