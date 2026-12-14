package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Test

class AutoSaveControllerTest {

    @Test
    fun defaultDebounceIsThreeSeconds() {
        assertEquals(3_000L, AutoSaveController.DEFAULT_DEBOUNCE_MS)
    }

    @Test
    fun savesAfterDebounceWindow() = runBlocking {
        val saved = mutableListOf<String>()
        val gate = CompletableDeferred<Unit>()
        val controller = AutoSaveController(
            debounceMs = 50L,
            waitForDebounce = { gate.await() }
        ) { model -> saved += model.text }

        controller.schedule(RichTextModel("这里是重点", emptyList()), this)
        gate.complete(Unit)
        yield()

        assertEquals(listOf("这里是重点"), saved)
    }

    @Test
    fun reschedulingCancelsPreviousSave() = runBlocking {
        val saved = mutableListOf<String>()
        val gate = CompletableDeferred<Unit>()
        val controller = AutoSaveController(
            debounceMs = 50L,
            waitForDebounce = { gate.await() }
        ) { model -> saved += model.text }

        controller.schedule(RichTextModel("旧内容", emptyList()), this)
        controller.schedule(RichTextModel("新内容", emptyList()), this)
        gate.complete(Unit)
        yield()

        assertEquals(listOf("新内容"), saved)
    }

    @Test
    fun cancelPreventsPendingSave() = runBlocking {
        val saved = mutableListOf<String>()
        val gate = CompletableDeferred<Unit>()
        val controller = AutoSaveController(
            debounceMs = 50L,
            waitForDebounce = { gate.await() }
        ) { model -> saved += model.text }

        controller.schedule(RichTextModel("不应保存", emptyList()), this)
        controller.cancel()
        gate.complete(Unit)
        yield()

        assertEquals(emptyList<String>(), saved)
    }
}
