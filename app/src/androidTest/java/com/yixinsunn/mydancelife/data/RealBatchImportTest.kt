package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yixinsunn.mydancelife.domain.BatchImportCoordinator
import com.yixinsunn.mydancelife.domain.ImportSource
import com.yixinsunn.mydancelife.domain.ImportUseCase
import java.io.File
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RealBatchImportTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun importsFirstRealFileAndSkipsDuplicateSecond() = runBlocking {
        val first = copyAssetToCache("batch-one.mp4")
        val second = copyAssetToCache("batch-two.mp4")
        val videosDirectory = File(context.cacheDir, "batch-videos")
        val thumbnailsDirectory = File(context.cacheDir, "batch-thumbnails")
        val importUseCase = ImportUseCase(
            videosDirectory = videosDirectory,
            availableBytesProvider = { Long.MAX_VALUE / 2 },
            store = RoomImportVideoStore(database.videoDao()),
            thumbnailsDirectory = thumbnailsDirectory
        )
        val coordinator = BatchImportCoordinator(
            importOne = { source, allowDuplicate ->
                importUseCase.import(source.file, source.displayName, allowDuplicate)
            },
            duplicateDecision = { false }
        )

        val states = coordinator.run(
            listOf(
                ImportSource("batch-one.mp4", first),
                ImportSource("batch-two.mp4", second)
            )
        ).toList()
        val finalState = states.last()

        assertEquals(1, finalState.successCount)
        assertEquals(1, finalState.failures.size)
        assertTrue(finalState.failures.first().reason.contains("疑似重复"))
    }

    private fun copyAssetToCache(name: String): File {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val target = File(context.cacheDir, name)
        assets.open("sample.mp4").use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        return target
    }
}
