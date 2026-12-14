package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.FreeNoteDao

class NoteSearchUseCase(private val freeNoteDao: FreeNoteDao) {

    suspend fun search(keyword: String): List<FreeNote> {
        if (keyword.isBlank()) return emptyList()
        return freeNoteDao.searchByPlain(LikeQuery.escape(keyword.trim()))
            .map { entity ->
                FreeNote(
                    id = entity.id,
                    model = RichTextHtml.fromHtml(entity.content),
                    updatedAt = entity.updatedAt
                )
            }
    }
}
