package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.FreeNoteDao
import com.yixinsunn.mydancelife.data.FreeNoteEntity
import com.yixinsunn.mydancelife.data.PlanDao
import com.yixinsunn.mydancelife.data.PlanEntity

data class NoteSearchResults(
    val notes: List<FreeNote>,
    val plans: List<Plan>
)

class NoteSearchUseCase(
    private val freeNoteDao: FreeNoteDao,
    private val planDao: PlanDao? = null
) {

    suspend fun search(keyword: String): List<FreeNote> {
        if (keyword.isBlank()) return emptyList()
        return freeNoteDao.searchByPlain(LikeQuery.escape(keyword.trim()))
            .map { it.toDomain() }
    }

    suspend fun searchAll(keyword: String): NoteSearchResults {
        if (keyword.isBlank()) return NoteSearchResults(emptyList(), emptyList())
        val pattern = LikeQuery.escape(keyword.trim())
        val notes = freeNoteDao.searchByPlain(pattern).map { it.toDomain() }
        val plans = planDao?.searchByPlain(pattern)
            ?.map { it.toDomain() }
            .orEmpty()
        return NoteSearchResults(notes = notes, plans = plans)
    }

    private fun FreeNoteEntity.toDomain() = FreeNote(
        id = id,
        model = RichTextHtml.fromHtml(content),
        updatedAt = updatedAt
    )

    private fun PlanEntity.toDomain() = Plan(
        id = id,
        title = title,
        detail = RichTextHtml.fromHtml(detail),
        priority = PlanPriority.valueOf(priority),
        status = PlanStatus.valueOf(status),
        sortOrder = sortOrder,
        completedAt = completedAt
    )
}
