package com.yixinsunn.mydancelife.ui.tags

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.domain.TagUseCase
import kotlinx.coroutines.launch

@Composable
fun TagManagementRoute(onBack: () -> Unit = {}) {
    val app = LocalContext.current.applicationContext as App
    val useCase = remember { TagUseCase(app.database.tagDao()) }
    val tags by remember { useCase.observeAll() }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    TagManagementScreen(
        tags = tags,
        onCreate = { name -> scope.launch { useCase.create(name) } },
        onRename = { id, name -> scope.launch { useCase.rename(id, name) } },
        onDelete = { id -> scope.launch { useCase.delete(id) } },
        onBack = onBack
    )
}
