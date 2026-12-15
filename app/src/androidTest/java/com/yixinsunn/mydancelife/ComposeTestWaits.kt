package com.yixinsunn.mydancelife

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText

fun ComposeContentTestRule.waitForText(
    text: String,
    timeoutMs: Long = 5_000L,
    substring: Boolean = false
) {
    waitUntil(timeoutMs) {
        runCatching {
            onAllNodesWithText(text, substring = substring)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }.getOrDefault(false)
    }
}

fun ComposeContentTestRule.waitForTag(
    tag: String,
    timeoutMs: Long = 5_000L
) {
    waitUntil(timeoutMs) {
        runCatching {
            onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }.getOrDefault(false)
    }
}
