package com.yixinsunn.mydancelife.domain

import kotlin.math.abs

object BubbleTriggerPolicy {

    const val WINDOW_MS = 1000L

    fun notesInWindow(
        positionMs: Long,
        notes: List<TimelineNote>,
        alreadyShown: Set<Long>
    ): List<TimelineNote> =
        notes
            .filter { note ->
                note.id !in alreadyShown &&
                    abs(note.positionMs - positionMs) <= WINDOW_MS
            }
            .sortedBy { it.positionMs }
}
