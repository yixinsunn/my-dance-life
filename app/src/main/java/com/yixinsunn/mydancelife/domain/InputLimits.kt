package com.yixinsunn.mydancelife.domain

object InputLimits {
    const val NAME_MAX_LENGTH = 100
    const val TIMELINE_NOTE_MAX_LENGTH = 2_000
    const val RICH_NOTE_MAX_LENGTH = 10_000
}

object InputValidation {
    fun trimmedNameOrNull(value: String): String? =
        value.trim().takeIf {
            it.isNotEmpty() && it.length <= InputLimits.NAME_MAX_LENGTH
        }

    fun isTimelineNoteValid(value: String): Boolean =
        value.isNotBlank() && value.length <= InputLimits.TIMELINE_NOTE_MAX_LENGTH

    fun isRichNoteValid(text: String): Boolean =
        text.length <= InputLimits.RICH_NOTE_MAX_LENGTH
}
