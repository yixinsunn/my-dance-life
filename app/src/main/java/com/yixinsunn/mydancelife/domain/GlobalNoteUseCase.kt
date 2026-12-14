package com.yixinsunn.mydancelife.domain

import com.yixinsunn.mydancelife.data.GlobalNoteDao
import com.yixinsunn.mydancelife.data.GlobalNoteEntity

class GlobalNoteUseCase(
    private val dao: GlobalNoteDao,
    private val now: () -> Long = System::currentTimeMillis
) {

    suspend fun load(videoId: Long): RichTextModel {
        val note = dao.getForVideo(videoId) ?: return RichTextModel("", emptyList())
        return RichTextHtml.fromHtml(note.content)
    }

    suspend fun save(videoId: Long, model: RichTextModel) {
        if (!InputValidation.isRichNoteValid(model.text)) return
        dao.deleteForVideo(videoId)
        dao.insert(
            GlobalNoteEntity(
                videoId = videoId,
                content = RichTextHtml.toHtml(model),
                contentPlain = model.text,
                updatedAt = now()
            )
        )
    }
}
