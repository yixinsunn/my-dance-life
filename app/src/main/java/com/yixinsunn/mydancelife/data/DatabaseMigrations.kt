package com.yixinsunn.mydancelife.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `tags` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)"
        )
        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_tags_name` ON `tags` (`name`)"
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `video_tags` " +
                "(`videoId` INTEGER NOT NULL, `tagId` INTEGER NOT NULL, " +
                "PRIMARY KEY(`videoId`, `tagId`), " +
                "FOREIGN KEY(`videoId`) REFERENCES `videos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`tagId`) REFERENCES `tags`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_video_tags_videoId` ON `video_tags` (`videoId`)"
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_video_tags_tagId` ON `video_tags` (`tagId`)"
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `albums` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `parentId` INTEGER, `sortOrder` INTEGER NOT NULL)"
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_albums_parentId` ON `albums` (`parentId`)"
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `video_albums` " +
                "(`videoId` INTEGER NOT NULL, `albumId` INTEGER NOT NULL, " +
                "PRIMARY KEY(`videoId`, `albumId`), " +
                "FOREIGN KEY(`videoId`) REFERENCES `videos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`albumId`) REFERENCES `albums`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_video_albums_videoId` ON `video_albums` (`videoId`)"
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_video_albums_albumId` ON `video_albums` (`albumId`)"
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `timeline_notes` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`videoId` INTEGER NOT NULL, `positionMs` INTEGER NOT NULL, " +
                "`content` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, " +
                "`updatedAt` INTEGER NOT NULL, " +
                "FOREIGN KEY(`videoId`) REFERENCES `videos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_timeline_notes_videoId_positionMs` " +
                "ON `timeline_notes` (`videoId`, `positionMs`)"
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `global_notes` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`videoId` INTEGER NOT NULL, `content` TEXT NOT NULL, " +
                "`contentPlain` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, " +
                "FOREIGN KEY(`videoId`) REFERENCES `videos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_global_notes_videoId` ON `global_notes` (`videoId`)"
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `free_notes` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`content` TEXT NOT NULL, `contentPlain` TEXT NOT NULL, " +
                "`createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)"
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `plans` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`title` TEXT NOT NULL, `detail` TEXT NOT NULL, " +
                "`detailPlain` TEXT NOT NULL, `priority` TEXT NOT NULL, " +
                "`status` TEXT NOT NULL, `sortOrder` REAL NOT NULL, " +
                "`completedAt` INTEGER)"
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "DELETE FROM `global_notes` WHERE EXISTS (" +
                "SELECT 1 FROM `global_notes` AS `newer` " +
                "WHERE `newer`.`videoId` = `global_notes`.`videoId` AND (" +
                "`newer`.`updatedAt` > `global_notes`.`updatedAt` OR (" +
                "`newer`.`updatedAt` = `global_notes`.`updatedAt` AND " +
                "`newer`.`id` > `global_notes`.`id`)))"
        )
        database.execSQL("DROP INDEX IF EXISTS `index_global_notes_videoId`")
        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_global_notes_videoId` " +
                "ON `global_notes` (`videoId`)"
        )
        database.execSQL(
            "UPDATE `albums` SET `parentId` = NULL WHERE `parentId` IS NOT NULL " +
                "AND `parentId` NOT IN (SELECT `id` FROM `albums`)"
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `albums_new` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `parentId` INTEGER, " +
                "`sortOrder` INTEGER NOT NULL, " +
                "FOREIGN KEY(`parentId`) REFERENCES `albums`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE SET NULL )"
        )
        database.execSQL(
            "INSERT INTO `albums_new` (`id`, `name`, `parentId`, `sortOrder`) " +
                "SELECT `id`, `name`, `parentId`, `sortOrder` FROM `albums`"
        )
        database.execSQL("DROP TABLE `albums`")
        database.execSQL("ALTER TABLE `albums_new` RENAME TO `albums`")
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_albums_parentId` ON `albums` (`parentId`)"
        )
    }
}
