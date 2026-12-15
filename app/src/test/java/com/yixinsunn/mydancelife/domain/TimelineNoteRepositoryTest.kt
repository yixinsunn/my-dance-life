package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineNoteRepositoryTest {

    @Test
    fun stubRepositoryEmitsNotesForVideo() = runBlocking {
        val repository = StubTimelineNoteRepository(
            notes = listOf(
                TimelineNote(id = 1, videoId = 7, positionMs = 2_000, content = "音乐性炸"),
                TimelineNote(id = 2, videoId = 8, positionMs = 3_000, content = "没接住")
            )
        )

        val notes = repository.observe(videoId = 7).first()

        assertEquals(1, notes.size)
        assertEquals("音乐性炸", notes.first().content)
    }
}
