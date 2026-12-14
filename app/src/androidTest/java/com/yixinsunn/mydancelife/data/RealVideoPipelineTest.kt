package com.yixinsunn.mydancelife.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yixinsunn.mydancelife.domain.ImportFormatPolicy
import com.yixinsunn.mydancelife.domain.ImportResult
import com.yixinsunn.mydancelife.domain.ImportUseCase
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RealVideoPipelineTest {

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
    fun importsRealMp4WithProbeMetadataThumbnailAndDatabaseRecord() = runBlocking {
        val source = copyAssetToCache("sample.mp4")
        val probe = FormatProbe.probe(source)
        assertTrue(probe != null)
        assertTrue(
            ImportFormatPolicy.isSupported(
                probe!!.containerExtension,
                probe.videoMime
            )
        )
        val metadata = MetadataExtractor.extract(source)
        assertTrue(metadata != null && metadata.durationMs > 0)

        val videosDirectory = File(context.cacheDir, "real-videos")
        val thumbnailsDirectory = File(context.cacheDir, "real-thumbnails")
        val useCase = ImportUseCase(
            videosDirectory = videosDirectory,
            availableBytesProvider = { Long.MAX_VALUE / 2 },
            store = RoomImportVideoStore(database.videoDao()),
            thumbnailsDirectory = thumbnailsDirectory
        )

        val result = useCase.import(source, "sample.mp4")

        assertTrue(result is ImportResult.Success)
        val success = result as ImportResult.Success
        val stored = database.videoDao().getById(success.videoId)
        assertTrue(stored != null)
        assertTrue(File(videosDirectory, stored!!.storedName).exists())
        assertTrue(stored.thumbPath != null && File(stored.thumbPath!!).exists())
        assertTrue(stored.durationMs > 0)
        assertEquals("CFR", stored.frameRateMode)
    }

    private fun copyAssetToCache(assetName: String): File {
        val testAssets = InstrumentationRegistry.getInstrumentation().context.assets
        val target = File(context.cacheDir, "asset-$assetName")
        testAssets.open(assetName).use { input ->
            target.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return target
    }
}
