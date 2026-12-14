package com.yixinsunn.mydancelife.util

import java.io.File

object CrashLogger {

    fun log(throwable: Throwable, logDir: File): File? = try {
        logDir.mkdirs()
        File(logDir, "crash-${System.currentTimeMillis()}.log").apply {
            writeText(
                buildString {
                    appendLine("thread=${Thread.currentThread().name}")
                    appendLine(throwable.stackTraceToString())
                }
            )
        }
    } catch (_: Throwable) {
        null
    }

    fun install(logDir: File) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            log(throwable, logDir)
            previous?.uncaughtException(thread, throwable)
        }
    }
}
