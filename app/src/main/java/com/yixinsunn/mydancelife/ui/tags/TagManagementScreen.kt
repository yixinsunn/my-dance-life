package com.yixinsunn.mydancelife.ui.tags

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.InputLimits
import com.yixinsunn.mydancelife.domain.Tag

@Composable
fun TagManagementScreen(
    tags: List<Tag>,
    onCreate: (String) -> Unit,
    onRename: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit = {},
    feedbackMessage: String? = null
) {
    var newTagName by remember { mutableStateOf("") }
    var renamingTag by remember { mutableStateOf<Tag?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    BackHandler {
        if (renamingTag != null) renamingTag = null else onBack()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("返回") }
            Text("标签管理", style = MaterialTheme.typography.titleLarge)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newTagName,
                onValueChange = { newTagName = it },
                label = { Text("标签名") },
                isError = newTagName.length > InputLimits.NAME_MAX_LENGTH,
                supportingText = {
                    Text("${newTagName.length}/${InputLimits.NAME_MAX_LENGTH}")
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tag-name-input")
            )
            Button(
                enabled = newTagName.isNotBlank() &&
                    newTagName.length <= InputLimits.NAME_MAX_LENGTH,
                onClick = {
                    onCreate(newTagName.trim())
                    newTagName = ""
                }
            ) {
                Text("新建标签")
            }
        }
        if (feedbackMessage != null) {
            Text(
                text = feedbackMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(tags, key = { it.id }) { tag ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tag.name, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        renamingTag = tag
                        renameDraft = tag.name
                    }) {
                        Text("重命名")
                    }
                    TextButton(onClick = { onDelete(tag.id) }) {
                        Text("删除")
                    }
                }
            }
        }
    }

    renamingTag?.let { tag ->
        AlertDialog(
            onDismissRequest = { renamingTag = null },
            title = { Text("重命名标签") },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    isError = renameDraft.length > InputLimits.NAME_MAX_LENGTH,
                    supportingText = {
                        Text("${renameDraft.length}/${InputLimits.NAME_MAX_LENGTH}")
                    },
                    modifier = Modifier.testTag("rename-input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = renameDraft.isNotBlank() &&
                        renameDraft.length <= InputLimits.NAME_MAX_LENGTH,
                    onClick = {
                        onRename(tag.id, renameDraft.trim())
                        renamingTag = null
                    }
                ) {
                    Text("保存重命名")
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingTag = null }) { Text("取消") }
            }
        )
    }
}
