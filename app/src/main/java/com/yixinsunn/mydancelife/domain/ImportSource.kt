package com.yixinsunn.mydancelife.domain

import java.io.File

class ImportSource(
    val displayName: String,
    val declaredSizeBytes: Long? = null,
    private val fileProvider: () -> File
) {
    @Volatile
    private var materializedFile: File? = null

    val file: File
        get() = materializedFile ?: synchronized(this) {
            materializedFile ?: fileProvider().also { materializedFile = it }
        }

    constructor(displayName: String, file: File) : this(displayName, null, { file }) {
        materializedFile = file
    }

    fun existingFileOrNull(): File? = materializedFile
}
