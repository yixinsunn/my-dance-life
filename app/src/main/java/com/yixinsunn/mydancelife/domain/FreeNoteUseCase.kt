package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.FreeNoteDao
import com.yixinsunn.mydancelife.data.FreeNoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FreeNoteUseCase(
    private val dao: FreeNoteDao,
    private val now: () -> Long = System::currentTimeMillis
) {

    fun observeAll(): Flow<List<FreeNote>> =
        dao.observeAll().map { entities ->
            entities.map { entity ->
                FreeNote(
                    id = entity.id,
                    model = RichTextHtml.fromHtml(entity.content),
                    updatedAt = entity.updatedAt
                )
            }
        }

    suspend fun create(model: RichTextModel): Long? {
        if (!InputValidation.isRichNoteValid(model.text)) return null
        val timestamp = now()
        return dao.insert(
            FreeNoteEntity(
                content = RichTextHtml.toHtml(model),
                contentPlain = model.text,
                createdAt = timestamp,
                updatedAt = timestamp
            )
        )
    }

    suspend fun update(id: Long, model: RichTextModel) {
        if (!InputValidation.isRichNoteValid(model.text)) return
        val existing = dao.getById(id) ?: return
        dao.update(
            existing.copy(
                content = RichTextHtml.toHtml(model),
                contentPlain = model.text,
                updatedAt = now()
            )
        )
    }

    suspend fun delete(id: Long) {
        dao.getById(id)?.let { dao.delete(it) }
    }
}
