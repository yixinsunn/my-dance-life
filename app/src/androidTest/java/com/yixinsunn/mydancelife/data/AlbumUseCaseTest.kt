package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.AlbumUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AlbumUseCaseTest {

    private lateinit var database: AppDatabase
    private lateinit var useCase: AlbumUseCase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        useCase = AlbumUseCase(database.albumDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun supportsNestedAlbumsAndRejectsCycles() = runBlocking {
        val root = requireNotNull(useCase.create("全部赛事", parentId = null))
        val child = requireNotNull(useCase.create("2026 上海", parentId = root))
        val grandChild = requireNotNull(useCase.create("决赛", parentId = child))

        assertFalse(useCase.move(root, grandChild))
        assertTrue(useCase.move(grandChild, root))

        val albums = useCase.observeAll().first()
        assertEquals(root, albums.first { it.id == grandChild }.parentId)
    }

    @Test
    fun nonRecursiveDeleteReparentsChildren() = runBlocking {
        val root = requireNotNull(useCase.create("根", parentId = null))
        val middle = requireNotNull(useCase.create("中", parentId = root))
        val leaf = requireNotNull(useCase.create("叶", parentId = middle))

        useCase.delete(middle, recursive = false)

        val albums = useCase.observeAll().first()
        assertTrue(albums.none { it.id == middle })
        assertEquals(root, albums.first { it.id == leaf }.parentId)
    }

    @Test
    fun recursiveDeleteRemovesWholeSubtree() = runBlocking {
        val root = requireNotNull(useCase.create("根", parentId = null))
        val middle = requireNotNull(useCase.create("中", parentId = root))
        useCase.create("叶", parentId = middle)

        useCase.delete(root, recursive = true)

        assertTrue(useCase.observeAll().first().isEmpty())
    }

    @Test
    fun videoCanBelongToMultipleAlbums() = runBlocking {
        val videoId = database.videoDao().insert(sampleVideo())
        val first = requireNotNull(useCase.create("相簿一", parentId = null))
        val second = requireNotNull(useCase.create("相簿二", parentId = null))
        useCase.addVideoToAlbum(videoId, first)
        useCase.addVideoToAlbum(videoId, second)

        val albums = useCase.observeAlbumsForVideo(videoId).first()

        assertEquals(setOf("相簿一", "相簿二"), albums.map { it.name }.toSet())
        assertNull(albums.firstOrNull { it.name == "不存在" })
    }

    @Test
    fun rejectsBlankAndOverlongAlbumNames() = runBlocking {
        useCase.create("   ", parentId = null)
        useCase.create("x".repeat(101), parentId = null)

        assertTrue(useCase.observeAll().first().isEmpty())
    }

    @Test
    fun rejectsOverlongAlbumRename() = runBlocking {
        val albumId = requireNotNull(useCase.create("赛事合集", parentId = null))

        useCase.rename(albumId, "x".repeat(101))

        assertEquals("赛事合集", useCase.observeAll().first().single().name)
    }

    private fun sampleVideo() = VideoEntity(
        storedName = "video.mp4",
        originalName = "video.mp4",
        durationMs = 39_000,
        sizeBytes = 1024,
        mimeType = "video/avc",
        codec = "video/avc",
        frameRate = 30.0,
        frameRateMode = "CFR",
        takenAt = 1,
        importedAt = 1,
        thumbPath = null
    )
}
