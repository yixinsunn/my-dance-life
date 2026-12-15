package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BubbleTriggerPolicyTest {

    private val notes = listOf(
        TimelineNote(1, 1, 2_000, "音乐性炸"),
        TimelineNote(2, 1, 4_000, "没接住"),
        TimelineNote(3, 1, 6_000, "对手回应强")
    )

    @Test
    fun triggersNotesWithinOneSecondWindow() {
        val triggered = BubbleTriggerPolicy.notesInWindow(2_500L, notes, emptySet())

        assertEquals(listOf(1L), triggered.map { it.id })
    }

    @Test
    fun doesNotTriggerOutsideWindow() {
        val triggered = BubbleTriggerPolicy.notesInWindow(500L, notes, emptySet())

        assertTrue(triggered.isEmpty())
    }

    @Test
    fun excludesAlreadyShownNotes() {
        val triggered = BubbleTriggerPolicy.notesInWindow(2_000L, notes, setOf(1L))

        assertTrue(triggered.isEmpty())
    }

    @Test
    fun returnsMultipleNotesInTimeOrder() {
        val denseNotes = listOf(
            TimelineNote(2, 1, 2_400, "后"),
            TimelineNote(1, 1, 2_100, "前")
        )

        val triggered = BubbleTriggerPolicy.notesInWindow(2_200L, denseNotes, emptySet())

        assertEquals(listOf(1L, 2L), triggered.map { it.id })
    }
}
