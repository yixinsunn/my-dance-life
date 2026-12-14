package com.yixinsunn.mydancelife.domain

object LikeQuery {

    fun escape(keyword: String): String =
        keyword
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
}
