package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.PlanPriority
import com.yixinsunn.mydancelife.domain.PlanStatus
import com.yixinsunn.mydancelife.domain.PlanUseCase
import com.yixinsunn.mydancelife.domain.RichTextModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlanUseCaseTest {

    private lateinit var database: AppDatabase
    private lateinit var useCase: PlanUseCase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        var now = 1_000L
        useCase = PlanUseCase(database.planDao(), now = { now++ })
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun createsPlansInOrderAndPersistsPriorityStatusAndReorder() = runBlocking {
        val first = useCase.create("每天 30 分钟律动", RichTextModel("热身", emptyList()))
        val second = useCase.create("周六 battle 练习", RichTextModel("", emptyList()))
        assertEquals(
            listOf("每天 30 分钟律动", "周六 battle 练习"),
            useCase.observeAll().first().map { it.title }
        )

        useCase.setPriority(first, PlanPriority.HIGH)
        useCase.setStatus(first, PlanStatus.DOING)
        assertNull(useCase.observeAll().first().first { it.id == first }.completedAt)
        useCase.setStatus(first, PlanStatus.DONE)
        assertNotNull(useCase.observeAll().first().first { it.id == first }.completedAt)
        assertEquals(PlanPriority.HIGH, useCase.observeAll().first().first { it.id == first }.priority)

        useCase.reorder(listOf(second, first))
        assertEquals(
            listOf(second, first),
            useCase.observeAll().first().map { it.id }
        )

        useCase.delete(second)
        assertEquals(listOf("每天 30 分钟律动"), useCase.observeAll().first().map { it.title })
    }

    @Test
    fun updatesPlanTitleAndRichTextDetail() = runBlocking {
        val id = useCase.create("旧标题", RichTextModel("旧详情", emptyList()))

        useCase.update(id, "新标题", RichTextModel("新详情", emptyList()))

        val updated = useCase.observeAll().first().first()
        assertEquals("新标题", updated.title)
        assertEquals("新详情", updated.detail.text)
    }
}
