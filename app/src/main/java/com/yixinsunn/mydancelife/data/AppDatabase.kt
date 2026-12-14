package com.yixinsunn.mydancelife.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        VideoEntity::class,
        TagEntity::class,
        VideoTagEntity::class,
        AlbumEntity::class,
        VideoAlbumEntity::class,
        TimelineNoteEntity::class,
        GlobalNoteEntity::class,
        FreeNoteEntity::class,
        PlanEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun timelineNoteDao(): TimelineNoteDao
    abstract fun globalNoteDao(): GlobalNoteDao
    abstract fun freeNoteDao(): FreeNoteDao
    abstract fun tagDao(): TagDao
    abstract fun albumDao(): AlbumDao
    abstract fun videoSearchDao(): VideoSearchDao
    abstract fun planDao(): PlanDao
}
