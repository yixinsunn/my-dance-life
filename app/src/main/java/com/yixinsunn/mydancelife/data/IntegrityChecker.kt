package com.yixinsunn.mydancelife.data

import android.database.sqlite.SQLiteDatabase
import java.io.File

object IntegrityChecker {

    /**
     * Returns true when the database is healthy or does not exist yet.
     * Any failure while opening or querying the database is treated as corruption.
     */
    fun check(databaseFile: File): Boolean {
        if (!databaseFile.exists()) return true
        return try {
            SQLiteDatabase.openDatabase(
                databaseFile.path,
                null,
                SQLiteDatabase.OPEN_READONLY
            ).use { database ->
                database.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                    cursor.moveToFirst() && cursor.getString(0).equals("ok", ignoreCase = true)
                }
            }
        } catch (_: Throwable) {
            false
        }
    }
}
