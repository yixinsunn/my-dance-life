package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AutoSaveController(
    private val debounceMs: Long = DEFAULT_DEBOUNCE_MS,
    private val waitForDebounce: suspend (Long) -> Unit = { delay(it) },
    private val save: suspend (RichTextModel) -> Unit
) {

    companion object {
        const val DEFAULT_DEBOUNCE_MS = 3_000L
    }

    private var job: Job? = null

    fun schedule(model: RichTextModel, scope: CoroutineScope) {
        job?.cancel()
        job = scope.launch {
            waitForDebounce(debounceMs)
            save(model)
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}
