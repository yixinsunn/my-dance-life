package com.yixinsunn.mydancelife.ui.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.FreeNote
import com.yixinsunn.mydancelife.domain.RichTextModel
import com.yixinsunn.mydancelife.ui.editor.RichTextEditor

@Composable
fun FreeNotesScreen(
    notes: List<FreeNote>,
    onCreate: (RichTextModel) -> Unit,
    onUpdate: (Long, RichTextModel) -> Unit,
    onDelete: (Long) -> Unit,
    onSearch: () -> Unit = {},
    pendingEditNote: FreeNote? = null,
    onPendingEditConsumed: () -> Unit = {}
) {
    var showCreate by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<FreeNote?>(null) }

    LaunchedEffect(pendingEditNote?.id) {
        if (pendingEditNote != null) {
            editing = pendingEditNote
            onPendingEditConsumed()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("笔记", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onSearch) { Text("搜索") }
            Button(onClick = { showCreate = true }) {
                Text("新建笔记")
            }
        }
        if (notes.isEmpty()) {
            Text("还没有笔记", modifier = Modifier.padding(top = 24.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes, key = { it.id }) { note ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = note.model.text,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { editing = note }) { Text("编辑") }
                        TextButton(onClick = { onDelete(note.id) }) { Text("删除") }
                    }
                }
            }
        }
    }

    if (showCreate) {
        NoteEditorDialog(
            initialModel = RichTextModel("", emptyList()),
            onSave = { model ->
                onCreate(model)
                showCreate = false
            },
            onDismiss = { showCreate = false }
        )
    }

    editing?.let { note ->
        NoteEditorDialog(
            initialModel = note.model,
            onSave = { model ->
                onUpdate(note.id, model)
                editing = null
            },
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    initialModel: RichTextModel,
    onSave: (RichTextModel) -> Unit,
    onDismiss: () -> Unit
) {
    var latest by remember { mutableStateOf(initialModel) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑笔记") },
        text = {
            RichTextEditor(
                initialModel = initialModel,
                onModelChange = { latest = it }
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(latest) }) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
