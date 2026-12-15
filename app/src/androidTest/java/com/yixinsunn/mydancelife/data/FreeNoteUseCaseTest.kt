package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.FreeNoteUseCase
import com.yixinsunn.mydancelife.domain.RichTextModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FreeNoteUseCaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun createsOrdersUpdatesAndDeletesFreeNotes() = runBlocking {
        var now = 1_000L
        val useCase = FreeNoteUseCase(dao = database.freeNoteDao(), now = { now })
        val firstId = requireNotNull(useCase.create(RichTextModel("第一条", emptyList())))
        now = 2_000L
        useCase.create(RichTextModel("第二条", emptyList()))

        assertEquals(
            listOf("第二条", "第一条"),
            useCase.observeAll().first().map { it.model.text }
        )

        now = 3_000L
        useCase.update(firstId, RichTextModel("第一条已修改", emptyList()))
        val ordered = useCase.observeAll().first()
        assertEquals("第一条已修改", ordered.first().model.text)

        useCase.delete(firstId)
        assertEquals(listOf("第二条"), useCase.observeAll().first().map { it.model.text })
    }

    @Test
    fun rejectsOverlongContentOnCreateAndUpdate() = runBlocking {
        val useCase = FreeNoteUseCase(dao = database.freeNoteDao(), now = { 1_000L })
        val oversized = RichTextModel("x".repeat(10_001), emptyList())

        assertNull(useCase.create(oversized))

        val existing = requireNotNull(useCase.create(RichTextModel("保留内容", emptyList())))
        useCase.update(existing, oversized)
        assertEquals("保留内容", useCase.observeAll().first().single().model.text)
    }
}
