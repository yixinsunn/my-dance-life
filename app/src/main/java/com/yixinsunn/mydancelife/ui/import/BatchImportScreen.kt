package com.yixinsunn.mydancelife.ui.import

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.BatchUiState

@Composable
fun BatchImportScreen(
    state: BatchUiState,
    onCancel: () -> Unit,
    onDone: () -> Unit
) {
    BackHandler {
        if (state.finished) onDone() else onCancel()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.finished) {
            Text(text = "导入完成", style = MaterialTheme.typography.headlineSmall)
            Text(text = "成功 ${state.successCount} · 失败 ${state.failures.size}")
            state.failures.forEach { failure ->
                Text(text = "${failure.displayName}：${failure.reason}")
            }
            Button(onClick = onDone) {
                Text(text = "完成")
            }
        } else {
            Text(text = "正在导入 ${state.currentIndex}/${state.total}")
            state.currentName?.let { Text(text = it) }
            LinearProgressIndicator(
                progress = {
                    state.currentIndex.toFloat() / state.total.coerceAtLeast(1)
                }
            )
            Button(onClick = onCancel) {
                Text(text = "取消")
            }
        }
    }
}
