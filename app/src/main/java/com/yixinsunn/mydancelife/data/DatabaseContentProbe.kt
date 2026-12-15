package com.yixinsunn.mydancelife.data

object DatabaseContentProbe {
    suspend fun hasAnyContent(database: AppDatabase): Boolean =
        database.videoDao().getAll().isNotEmpty() ||
            database.tagDao().getAll().isNotEmpty() ||
            database.albumDao().getAll().isNotEmpty() ||
            database.freeNoteDao().getAll().isNotEmpty() ||
            database.planDao().getAll().isNotEmpty()
}
