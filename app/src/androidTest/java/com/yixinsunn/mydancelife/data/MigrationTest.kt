package com.yixinsunn.mydancelife.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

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
}
