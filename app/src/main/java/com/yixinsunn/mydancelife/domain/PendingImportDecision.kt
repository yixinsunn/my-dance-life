package com.yixinsunn.mydancelife.domain

import kotlinx.coroutines.CompletableDeferred

class PendingImportDecision {
    private var pending: CompletableDeferred<Boolean>? = null

    fun request(): CompletableDeferred<Boolean> =
        CompletableDeferred<Boolean>().also { pending = it }

    fun resolve(allow: Boolean) {
        pending?.complete(allow)
        pending = null
    }

    fun cancel() {
        pending?.complete(false)
        pending = null
    }
}
