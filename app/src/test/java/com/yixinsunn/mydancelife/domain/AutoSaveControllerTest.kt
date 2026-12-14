package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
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
        val controller = AutoSaveController(debounceMs = 50L) { model ->
            saved += model.text
        }

        controller.schedule(RichTextModel("这里是重点", emptyList()), this)
        delay(80L)

        assertEquals(listOf("这里是重点"), saved)
    }

    @Test
    fun reschedulingCancelsPreviousSave() = runBlocking {
        val saved = mutableListOf<String>()
        val controller = AutoSaveController(debounceMs = 50L) { model ->
            saved += model.text
        }

        controller.schedule(RichTextModel("旧内容", emptyList()), this)
        delay(20L)
        controller.schedule(RichTextModel("新内容", emptyList()), this)
        delay(80L)

        assertEquals(listOf("新内容"), saved)
    }

    @Test
    fun cancelPreventsPendingSave() = runBlocking {
        val saved = mutableListOf<String>()
        val controller = AutoSaveController(debounceMs = 50L) { model ->
            saved += model.text
        }

        controller.schedule(RichTextModel("不应保存", emptyList()), this)
        delay(20L)
        controller.cancel()
        delay(80L)

        assertEquals(emptyList<String>(), saved)
    }
}
