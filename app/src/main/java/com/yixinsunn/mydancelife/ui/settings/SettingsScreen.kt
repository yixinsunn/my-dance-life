package com.yixinsunn.mydancelife.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.RestoreAvailability

@Composable
fun SettingsScreen(
    quarantineCount: Int,
    restoreAvailability: RestoreAvailability,
    onOpenQuarantine: () -> Unit,
    onOpenTagManagement: () -> Unit = {},
    onRestoreMetadata: () -> Unit,
    onBack: () -> Unit,
    restoreMessage: String? = null
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("返回") }
            Text("设置", style = MaterialTheme.typography.titleLarge)
        }
        TextButton(onClick = onOpenQuarantine) {
            Text("隔离区（$quarantineCount 个文件）")
        }
        TextButton(onClick = onOpenTagManagement) {
            Text("标签管理")
        }
        RestoreAction(
            availability = restoreAvailability,
            onRestore = onRestoreMetadata
        )
        if (restoreMessage != null) {
            Text(
                text = restoreMessage,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
