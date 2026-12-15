package com.yixinsunn.mydancelife.ui.notes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.FreeNote
import com.yixinsunn.mydancelife.domain.Plan

@Composable
fun NotesSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    results: List<FreeNote>?,
    onNoteClick: (Long) -> Unit,
    onBack: () -> Unit,
    planResults: List<Plan> = emptyList(),
    onPlanClick: (Long) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("返回") }
            Text("搜索", style = MaterialTheme.typography.titleLarge)
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("搜索笔记与练习计划") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("notes-search-input")
        )
        if (results == null) {
            Text("输入关键词搜索")
            return@Column
        }
        if (results.isEmpty() && planResults.isEmpty()) {
            Text("没有找到匹配内容")
            return@Column
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("notes-search-results"),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(results, key = { "note-${it.id}" }) { note ->
                Text(
                    text = note.model.text,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNoteClick(note.id) }
                        .padding(vertical = 8.dp)
                )
            }
            if (planResults.isNotEmpty()) {
                item(key = "plans-header") {
                    Text("练习计划", style = MaterialTheme.typography.titleSmall)
                }
                items(planResults, key = { "plan-${it.id}" }) { plan ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlanClick(plan.id) }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(plan.title)
                        Text("${plan.priority.label} · ${plan.status.label}")
                    }
                }
            }
        }
    }
}
