package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.core.content.FileProvider
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yixinsunn.mydancelife.domain.ImportResult
import com.yixinsunn.mydancelife.domain.ImportUseCase
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ImportChainIntegrationTest {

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
    fun safResolvedUriImportsAndAppearsInObservableVideoList() = runBlocking {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val source = File(context.cacheDir, "chain-sample.mp4")
        assets.open("sample.mp4").use { input ->
            source.outputStream().use { output -> input.copyTo(output) }
        }
        val uri = FileProvider.getUriForFile(
            context,
            "com.yixinsunn.mydancelife.debug.fileprovider",
            source
        )
        val resolved = ContentUriResolver(context).resolve(listOf(uri))
        assertEquals(1, resolved.size)

        val useCase = ImportUseCase(
            videosDirectory = File(context.cacheDir, "chain-videos"),
            availableBytesProvider = { Long.MAX_VALUE / 2 },
            store = RoomImportVideoStore(database.videoDao()),
            thumbnailsDirectory = File(context.cacheDir, "chain-thumbs")
        )
        val result = useCase.import(resolved.first().file, resolved.first().displayName, false)

        assertTrue(result is ImportResult.Success)
        val videos = database.videoDao().getAllFlow().first()
        assertEquals("chain-sample.mp4", videos.single().originalName)
    }
}
