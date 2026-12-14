package com.yixinsunn.mydancelife.ui.tags

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.domain.TagMutationResult
import com.yixinsunn.mydancelife.domain.TagUseCase
import kotlinx.coroutines.launch

@Composable
fun TagManagementRoute(onBack: () -> Unit = {}) {
    val app = LocalContext.current.applicationContext as App
    val useCase = remember { TagUseCase(app.database.tagDao()) }
    val tags by remember { useCase.observeAll() }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    TagManagementScreen(
        tags = tags,
        onCreate = { name ->
            scope.launch {
                feedbackMessage = when (useCase.create(name)) {
                    is TagMutationResult.Success -> null
                    TagMutationResult.NameConflict -> "标签已存在"
                    TagMutationResult.InvalidName -> "标签名需为 1–100 个字符"
                }
            }
        },
        onRename = { id, name ->
            scope.launch {
                feedbackMessage = if (useCase.rename(id, name)) {
                    null
                } else {
                    "标签已存在或名称无效"
                }
            }
        },
        onDelete = { id ->
            scope.launch {
                useCase.delete(id)
                feedbackMessage = null
            }
        },
        onBack = onBack,
        feedbackMessage = feedbackMessage
    )
}
