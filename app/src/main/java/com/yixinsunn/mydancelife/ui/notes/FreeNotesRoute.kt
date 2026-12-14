package com.yixinsunn.mydancelife.ui.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.domain.FreeNoteUseCase
import kotlinx.coroutines.launch

@Composable
fun FreeNotesRoute() {
    val app = LocalContext.current.applicationContext as App
    val useCase = remember { FreeNoteUseCase(app.database.freeNoteDao()) }
    val notesFlow = remember { useCase.observeAll() }
    val notes by notesFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    FreeNotesScreen(
        notes = notes,
        onCreate = { model -> scope.launch { useCase.create(model) } },
        onUpdate = { id, model -> scope.launch { useCase.update(id, model) } },
        onDelete = { id -> scope.launch { useCase.delete(id) } }
    )
}
