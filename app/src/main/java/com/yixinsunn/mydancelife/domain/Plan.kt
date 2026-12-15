package com.yixinsunn.mydancelife.domain

enum class PlanPriority(val label: String) {
    HIGH("高"),
    MEDIUM("中"),
    LOW("低")
}

enum class PlanStatus(val label: String) {
    TODO("待办"),
    DOING("进行中"),
    DONE("已完成")
}

data class Plan(
    val id: Long,
    val title: String,
    val detail: RichTextModel,
    val priority: PlanPriority,
    val status: PlanStatus,
    val sortOrder: Double,
    val completedAt: Long?
)
