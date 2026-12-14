package com.yixinsunn.mydancelife.data

import android.database.sqlite.SQLiteConstraintException
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertThrows

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun createsV1DatabaseFromExportedSchema() {
        helper.createDatabase("migration-test-v1", 1).close()
    }

    @Test
    fun migratesV1ToV2AndPreservesVideos() {
        helper.createDatabase("migration-test-v1-v2", 1).use { database ->
            database.execSQL(
                "INSERT INTO videos " +
                    "(storedName, originalName, durationMs, sizeBytes, mimeType, codec, " +
                    "frameRate, frameRateMode, takenAt, importedAt, thumbPath) " +
                    "VALUES ('stored.mp4', 'battle.mp4', 39000, 1024, 'video/mp4', " +
                    "'video/avc', 30.0, 'CFR', 1000, 2000, NULL)"
            )
        }

        val migrated = helper.runMigrationsAndValidate(
            "migration-test-v1-v2",
            2,
            true,
            MIGRATION_1_2
        )
        migrated.query("SELECT originalName FROM videos").use { cursor ->
            cursor.moveToFirst()
            org.junit.Assert.assertEquals("battle.mp4", cursor.getString(0))
        }
        migrated.close()
    }

    @Test
    fun migratesV2ToV3AndAddsPlansTable() {
        helper.createDatabase("migration-test-v2-v3", 2).use { database ->
            database.execSQL(
                "INSERT INTO videos " +
                    "(storedName, originalName, durationMs, sizeBytes, mimeType, codec, " +
                    "frameRate, frameRateMode, takenAt, importedAt, thumbPath) " +
                    "VALUES ('stored.mp4', 'battle.mp4', 39000, 1024, 'video/mp4', " +
                    "'video/avc', 30.0, 'CFR', 1000, 2000, NULL)"
            )
        }

        val migrated = helper.runMigrationsAndValidate(
            "migration-test-v2-v3",
            3,
            true,
            MIGRATION_2_3
        )
        migrated.execSQL(
            "INSERT INTO plans (title, detail, detailPlain, priority, status, sortOrder, completedAt) " +
                "VALUES ('每天 30 分钟律动', '', '', 'HIGH', 'TODO', 0.0, NULL)"
        )
        migrated.query("SELECT title FROM plans").use { cursor ->
            cursor.moveToFirst()
            org.junit.Assert.assertEquals("每天 30 分钟律动", cursor.getString(0))
        }
        migrated.query("SELECT originalName FROM videos").use { cursor ->
            cursor.moveToFirst()
            org.junit.Assert.assertEquals("battle.mp4", cursor.getString(0))
        }
        migrated.close()
    }

    @Test
    fun migratesV3ToV4DeduplicatesGlobalNotesByLatestUpdatedAtAndAddsUniqueIndex() {
        helper.createDatabase("migration-test-v3-v4", 3).use { database ->
            database.execSQL(
                "INSERT INTO videos " +
                    "(storedName, originalName, durationMs, sizeBytes, mimeType, codec, " +
                    "frameRate, frameRateMode, takenAt, importedAt, thumbPath) " +
                    "VALUES ('stored.mp4', 'battle.mp4', 39000, 1024, 'video/mp4', " +
                    "'video/avc', 30.0, 'CFR', 1000, 2000, NULL)"
            )
            database.execSQL(
                "INSERT INTO global_notes (videoId, content, contentPlain, updatedAt) " +
                    "VALUES (1, 'latest-by-time', 'latest-by-time', 20)"
            )
            database.execSQL(
                "INSERT INTO global_notes (videoId, content, contentPlain, updatedAt) " +
                    "VALUES (1, 'newer-id-older-time', 'newer-id-older-time', 10)"
            )
            database.execSQL(
                "INSERT INTO videos " +
                    "(storedName, originalName, durationMs, sizeBytes, mimeType, codec, " +
                    "frameRate, frameRateMode, takenAt, importedAt, thumbPath) " +
                    "VALUES ('stored2.mp4', 'battle2.mp4', 39000, 1024, 'video/mp4', " +
                    "'video/avc', 30.0, 'CFR', 1000, 2000, NULL)"
            )
            database.execSQL(
                "INSERT INTO global_notes (videoId, content, contentPlain, updatedAt) " +
                    "VALUES (2, 'lower-id-same-time', 'lower-id-same-time', 5)"
            )
            database.execSQL(
                "INSERT INTO global_notes (videoId, content, contentPlain, updatedAt) " +
                    "VALUES (2, 'higher-id-same-time', 'higher-id-same-time', 5)"
            )
        }

        val migrated = helper.runMigrationsAndValidate(
            "migration-test-v3-v4",
            4,
            true,
            MIGRATION_3_4
        )
        migrated.query("SELECT contentPlain FROM global_notes WHERE videoId = 1").use { cursor ->
            org.junit.Assert.assertEquals(1, cursor.count)
            cursor.moveToFirst()
            org.junit.Assert.assertEquals("latest-by-time", cursor.getString(0))
        }
        migrated.query("SELECT contentPlain FROM global_notes WHERE videoId = 2").use { cursor ->
            org.junit.Assert.assertEquals(1, cursor.count)
            cursor.moveToFirst()
            org.junit.Assert.assertEquals("higher-id-same-time", cursor.getString(0))
        }
        assertThrows(SQLiteConstraintException::class.java) {
            migrated.execSQL(
                "INSERT INTO global_notes (videoId, content, contentPlain, updatedAt) " +
                    "VALUES (1, 'duplicate', 'duplicate', 30)"
            )
        }
        migrated.close()
    }

    @Test
    fun migratesV3ToV4PreservesAlbumsAndAddsSelfForeignKey() {
        helper.createDatabase("migration-test-v3-v4-albums", 3).use { database ->
            database.execSQL(
                "INSERT INTO albums (id, name, parentId, sortOrder) VALUES (1, '根', NULL, 0)"
            )
            database.execSQL(
                "INSERT INTO albums (id, name, parentId, sortOrder) VALUES (2, '子', 1, 0)"
            )
            database.execSQL(
                "INSERT INTO albums (id, name, parentId, sortOrder) VALUES (3, '孤儿', 999, 0)"
            )
            database.execSQL(
                "INSERT INTO videos " +
                    "(id, storedName, originalName, durationMs, sizeBytes, mimeType, codec, " +
                    "frameRate, frameRateMode, takenAt, importedAt, thumbPath) " +
                    "VALUES (1, 'stored.mp4', 'battle.mp4', 39000, 1024, 'video/mp4', " +
                    "'video/avc', 30.0, 'CFR', 1000, 2000, NULL)"
            )
            database.execSQL(
                "INSERT INTO video_albums (videoId, albumId) VALUES (1, 2)"
            )
        }

        val migrated = helper.runMigrationsAndValidate(
            "migration-test-v3-v4-albums",
            4,
            true,
            MIGRATION_3_4
        )
        migrated.query("SELECT id, parentId FROM albums ORDER BY id ASC").use { cursor ->
            org.junit.Assert.assertEquals(3, cursor.count)
            cursor.moveToFirst()
            org.junit.Assert.assertEquals(1L, cursor.getLong(0))
            org.junit.Assert.assertTrue(cursor.isNull(1))
            cursor.moveToNext()
            org.junit.Assert.assertEquals(2L, cursor.getLong(0))
            org.junit.Assert.assertEquals(1L, cursor.getLong(1))
            cursor.moveToNext()
            org.junit.Assert.assertEquals(3L, cursor.getLong(0))
            org.junit.Assert.assertTrue(cursor.isNull(1))
        }
        migrated.query("SELECT COUNT(*) FROM video_albums WHERE videoId = 1 AND albumId = 2").use {
            cursor ->
            cursor.moveToFirst()
            org.junit.Assert.assertEquals(1, cursor.getInt(0))
        }

        migrated.execSQL("PRAGMA foreign_keys = ON")
        assertThrows(SQLiteConstraintException::class.java) {
            migrated.execSQL(
                "INSERT INTO albums (name, parentId, sortOrder) VALUES ('坏引用', 999, 0)"
            )
        }
        migrated.close()
    }
}
