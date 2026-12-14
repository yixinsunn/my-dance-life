package com.yixinsunn.mydancelife.ui.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.yixinsunn.mydancelife.domain.AutoSaveController
import com.yixinsunn.mydancelife.domain.RichTextModel

@Composable
fun GlobalNoteEditor(
    initialModel: RichTextModel,
    onSave: suspend (RichTextModel) -> Unit,
    onDraftChange: (RichTextModel) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val controller = remember {
        AutoSaveController { model -> onSave(model) }
    }
    DisposableEffect(controller) {
        onDispose { controller.cancel() }
    }

    RichTextEditor(
        initialModel = initialModel,
        onModelChange = { updated ->
            onDraftChange(updated)
            controller.schedule(updated, scope)
        }
    )
}
