package com.yixinsunn.mydancelife.ui.import

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun DedupeDialog(
    originalName: String,
    onSkip: () -> Unit,
    onImportAnyway: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onSkip,
        title = { Text("疑似重复") },
        text = { Text("「$originalName」可能已经导入过，是否仍要导入？") },
        confirmButton = {
            TextButton(onClick = onImportAnyway) { Text("仍导入") }
        },
        dismissButton = {
            TextButton(onClick = onSkip) { Text("跳过") }
        }
    )
}
