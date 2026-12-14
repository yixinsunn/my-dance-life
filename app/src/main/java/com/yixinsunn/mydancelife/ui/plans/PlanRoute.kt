package com.yixinsunn.mydancelife.ui.plans

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.domain.PlanStatus
import com.yixinsunn.mydancelife.domain.PlanUseCase
import com.yixinsunn.mydancelife.domain.RichTextModel
import kotlinx.coroutines.launch

@Composable
fun PlanRoute() {
    val app = LocalContext.current.applicationContext as App
    val useCase = remember { PlanUseCase(app.database.planDao()) }
    val plans by remember { useCase.observeAll() }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    PlanScreen(
        plans = plans,
        onCreate = { title ->
            scope.launch { useCase.create(title, RichTextModel("", emptyList())) }
        },
        onPriorityChange = { id, priority ->
            scope.launch { useCase.setPriority(id, priority) }
        },
        onStatusChange = { id, status ->
            scope.launch { useCase.setStatus(id, status) }
        },
        onReorder = { ids ->
            scope.launch { useCase.reorder(ids) }
        },
        onDelete = { id ->
            scope.launch { useCase.delete(id) }
        },
        onUpdate = { id, title, detail ->
            scope.launch { useCase.update(id, title, detail) }
        }
    )
}
