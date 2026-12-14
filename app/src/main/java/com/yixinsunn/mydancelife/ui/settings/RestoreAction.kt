package com.yixinsunn.mydancelife.ui.settings

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.yixinsunn.mydancelife.domain.RestoreAvailability

@Composable
fun RestoreAction(
    availability: RestoreAvailability,
    onRestore: () -> Unit
) {
    if (availability !is RestoreAvailability.Available) return

    var showConfirm by remember { mutableStateOf(false) }
    TextButton(onClick = { showConfirm = true }) {
        Text("恢复元数据")
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("恢复元数据") },
            text = { Text("恢复将覆盖当前视频元数据，是否继续？") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onRestore()
                }) { Text("确认恢复") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("取消") }
            }
        )
    }
}
