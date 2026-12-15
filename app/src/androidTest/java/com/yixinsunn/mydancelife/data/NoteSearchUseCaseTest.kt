package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.NoteSearchUseCase
import com.yixinsunn.mydancelife.domain.RichTextModel
import com.yixinsunn.mydancelife.domain.RichTextSpan
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NoteSearchUseCaseTest {

    private lateinit var database: AppDatabase
    private lateinit var useCase: NoteSearchUseCase

    @Before
    fun setUp() = runBlocking {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        val dao = database.freeNoteDao()
        val first = dao.insert(
            FreeNoteEntity(
                content = "<b>赛事</b>",
                contentPlain = "12/10 XX杯 32强 负于 XX 裁判评 100% 努力",
                createdAt = 1,
                updatedAt = 2
            )
        )
        dao.insert(
            FreeNoteEntity(
                content = "想法",
                contentPlain = "今天练了 popping 律动",
                createdAt = 1,
                updatedAt = 1
            )
        )
        useCase = NoteSearchUseCase(dao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun findsFreeNoteByPlainTextKeyword() = runBlocking {
        val results = useCase.search("XX杯")

        assertEquals(1, results.size)
        assertEquals(2L, results.first().updatedAt)
    }

    @Test
    fun escapesWildcardCharacters() = runBlocking {
        val percentResults = useCase.search("100%")
        val wildcardOnly = useCase.search("100_")

        assertEquals(1, percentResults.size)
        assertTrue(wildcardOnly.isEmpty())
    }

    @Test
    fun blankKeywordReturnsEmptyList() = runBlocking {
        assertTrue(useCase.search("   ").isEmpty())
    }

    @Test
    fun searchAllFindsMatchingPlansAlongsideNotes() = runBlocking {
        database.planDao().insert(
            PlanEntity(
                title = "每天 30 分钟律动",
                detail = "",
                detailPlain = "重点练 XX杯 用到的律动",
                priority = "HIGH",
                status = "TODO",
                sortOrder = 1.0,
                completedAt = null
            )
        )
        val fullUseCase = NoteSearchUseCase(
            freeNoteDao = database.freeNoteDao(),
            planDao = database.planDao()
        )

        val results = fullUseCase.searchAll("XX杯")

        assertEquals(1, results.notes.size)
        assertEquals(1, results.plans.size)
        assertEquals("每天 30 分钟律动", results.plans.first().title)
    }
}
