package com.yixinsunn.mydancelife.domain

object PlaybackSpeeds {

    val values: List<Float> = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    fun label(speed: Float): String = when (speed) {
        0.5f -> "0.5x"
        0.75f -> "0.75x"
        1.0f -> "1.0x"
        1.25f -> "1.25x"
        1.5f -> "1.5x"
        2.0f -> "2.0x"
        else -> "${speed}x"
    }
}
