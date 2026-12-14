package com.yixinsunn.mydancelife.ui.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.yixinsunn.mydancelife.App
import com.yixinsunn.mydancelife.domain.FreeNoteUseCase
import com.yixinsunn.mydancelife.domain.FreeNote
import com.yixinsunn.mydancelife.domain.NoteSearchUseCase
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

@Composable
fun FreeNotesRoute() {
    val app = LocalContext.current.applicationContext as App
    val useCase = remember { FreeNoteUseCase(app.database.freeNoteDao()) }
    val notesFlow = remember { useCase.observeAll() }
    val notes by notesFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val searchUseCase = remember { NoteSearchUseCase(app.database.freeNoteDao()) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<FreeNote>?>(null) }
    var pendingEdit by remember { mutableStateOf<FreeNote?>(null) }

    if (searching) {
        NotesSearchScreen(
            query = query,
            onQueryChange = { updated ->
                query = updated
                if (updated.isBlank()) {
                    results = null
                } else {
                    scope.launch { results = searchUseCase.search(updated) }
                }
            },
            results = results,
            onNoteClick = { noteId ->
                pendingEdit = notes.find { it.id == noteId }
                searching = false
            },
            onBack = { searching = false }
        )
    } else {
        FreeNotesScreen(
            notes = notes,
            onCreate = { model -> scope.launch { useCase.create(model) } },
            onUpdate = { id, model -> scope.launch { useCase.update(id, model) } },
            onDelete = { id -> scope.launch { useCase.delete(id) } },
            onSearch = {
                query = ""
                results = null
                searching = true
            },
            pendingEditNote = pendingEdit,
            onPendingEditConsumed = { pendingEdit = null }
        )
    }
}
