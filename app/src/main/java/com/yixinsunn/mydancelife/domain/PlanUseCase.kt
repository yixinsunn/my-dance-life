package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.PlanDao
import com.yixinsunn.mydancelife.data.PlanEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlanUseCase(
    private val dao: PlanDao,
    private val now: () -> Long = System::currentTimeMillis
) {

    fun observeAll(): Flow<List<Plan>> =
        dao.observeAll().map { entities ->
            entities.map { entity ->
                Plan(
                    id = entity.id,
                    title = entity.title,
                    detail = RichTextHtml.fromHtml(entity.detail),
                    priority = PlanPriority.valueOf(entity.priority),
                    status = PlanStatus.valueOf(entity.status),
                    sortOrder = entity.sortOrder,
                    completedAt = entity.completedAt
                )
            }
        }

    suspend fun create(title: String, detail: RichTextModel): Long? {
        val normalized = InputValidation.trimmedNameOrNull(title) ?: return null
        if (!InputValidation.isRichNoteValid(detail.text)) return null
        return dao.insert(
            PlanEntity(
                title = normalized,
                detail = RichTextHtml.toHtml(detail),
                detailPlain = detail.text,
                priority = PlanPriority.MEDIUM.name,
                status = PlanStatus.TODO.name,
                sortOrder = dao.maxSortOrder() + 1.0,
                completedAt = null
            )
        )
    }

    suspend fun setPriority(id: Long, priority: PlanPriority) {
        val existing = dao.getById(id) ?: return
        dao.update(existing.copy(priority = priority.name))
    }

    suspend fun setStatus(id: Long, status: PlanStatus) {
        val existing = dao.getById(id) ?: return
        dao.update(
            existing.copy(
                status = status.name,
                completedAt = if (status == PlanStatus.DONE) now() else null
            )
        )
    }

    suspend fun updateDetail(id: Long, detail: RichTextModel) {
        if (!InputValidation.isRichNoteValid(detail.text)) return
        val existing = dao.getById(id) ?: return
        dao.update(
            existing.copy(
                detail = RichTextHtml.toHtml(detail),
                detailPlain = detail.text
            )
        )
    }

    suspend fun update(id: Long, title: String, detail: RichTextModel) {
        val normalized = InputValidation.trimmedNameOrNull(title) ?: return
        if (!InputValidation.isRichNoteValid(detail.text)) return
        val existing = dao.getById(id) ?: return
        dao.update(
            existing.copy(
                title = normalized,
                detail = RichTextHtml.toHtml(detail),
                detailPlain = detail.text
            )
        )
    }

    suspend fun reorder(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id ->
            dao.getById(id)?.let { existing ->
                dao.update(existing.copy(sortOrder = index.toDouble()))
            }
        }
    }

    suspend fun delete(id: Long) {
        dao.getById(id)?.let { dao.delete(it) }
    }
}
