package com.yixinsunn.mydancelife.ui.plans

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.yixinsunn.mydancelife.domain.Plan
import com.yixinsunn.mydancelife.domain.PlanPriority
import com.yixinsunn.mydancelife.domain.PlanStatus
import kotlin.math.roundToInt

@Composable
fun PlanScreen(
    plans: List<Plan>,
    onCreate: (String) -> Unit,
    onPriorityChange: (Long, PlanPriority) -> Unit,
    onStatusChange: (Long, PlanStatus) -> Unit,
    onReorder: (List<Long>) -> Unit,
    onDelete: (Long) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    val rowHeightPx = with(LocalDensity.current) { 56.dp.toPx() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("练习计划", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { showCreate = true }) {
                Text("新建计划")
            }
        }
        if (plans.isEmpty()) {
            Text("还没有练习计划", modifier = Modifier.padding(top = 24.dp))
        } else {
            LazyColumn {
                items(plans, key = { it.id }) { plan ->
                    var dragY by remember { mutableFloatStateOf(0f) }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "≡",
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .testTag("drag-handle-${plan.id}")
                                .pointerInput(plan.id, plans) {
                                    detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragY += dragAmount.y
                                        },
                                        onDragEnd = {
                                            val offset = (dragY / rowHeightPx).roundToInt()
                                            dragY = 0f
                                            if (offset != 0) {
                                                val from = plans.indexOfFirst { it.id == plan.id }
                                                val to = (from + offset)
                                                    .coerceIn(0, plans.lastIndex)
                                                if (from != to) {
                                                    val reordered = plans.toMutableList()
                                                    reordered.add(to, reordered.removeAt(from))
                                                    onReorder(reordered.map { it.id })
                                                }
                                            }
                                        },
                                        onDragCancel = { dragY = 0f }
                                    )
                                }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.title)
                            Row {
                                Text(plan.priority.label)
                                Text(" · ")
                                Text(plan.status.label)
                            }
                        }
                        TextButton(
                            onClick = {
                                val next = when (plan.priority) {
                                    PlanPriority.HIGH -> PlanPriority.MEDIUM
                                    PlanPriority.MEDIUM -> PlanPriority.LOW
                                    PlanPriority.LOW -> PlanPriority.HIGH
                                }
                                onPriorityChange(plan.id, next)
                            }
                        ) {
                            Text("优先级")
                        }
                        TextButton(
                            onClick = {
                                val next = if (plan.status == PlanStatus.DONE) {
                                    PlanStatus.TODO
                                } else {
                                    PlanStatus.DONE
                                }
                                onStatusChange(plan.id, next)
                            }
                        ) {
                            Text(if (plan.status == PlanStatus.DONE) "已完成" else "标记完成")
                        }
                        TextButton(onClick = { onDelete(plan.id) }) {
                            Text("删除")
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("新建计划") },
            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("计划标题") },
                    modifier = Modifier.testTag("plan-title-input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newTitle.isNotBlank(),
                    onClick = {
                        onCreate(newTitle.trim())
                        newTitle = ""
                        showCreate = false
                    }
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("取消") }
            }
        )
    }
}
