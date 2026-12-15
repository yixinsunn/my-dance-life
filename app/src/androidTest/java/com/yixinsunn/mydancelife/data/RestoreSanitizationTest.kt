package com.yixinsunn.mydancelife.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yixinsunn.mydancelife.domain.PlanPriority
import com.yixinsunn.mydancelife.domain.PlanStatus
import com.yixinsunn.mydancelife.domain.PlanUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RestoreSanitizationTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun malformedBackupValuesAreSanitizedDuringRestore() = runBlocking {
        val snapshot = MetadataSnapshot(
            schemaVersion = 3,
            exportedAt = 1_000L,
            videos = listOf(
                VideoExport(
                    id = 1,
                    storedName = "s.mp4",
                    originalName = "v.mp4",
                    durationMs = -5,
                    sizeBytes = -10,
                    takenAt = 1,
                    importedAt = 1
                )
            ),
            timelineNotes = listOf(
                TimelineNoteExport(
                    id = 1,
                    videoId = 1,
                    positionMs = -100,
                    content = "note",
                    createdAt = 1,
                    updatedAt = 1
                )
            ),
            plans = listOf(
                PlanExport(
                    id = 1,
                    title = "plan",
                    detail = "",
                    detailPlain = "",
                    priority = "URGENT",
                    status = "BROKEN",
                    sortOrder = Double.NaN,
                    completedAt = -1
                )
            )
        )

        RoomRestoreVideoStore(database).restoreFull(snapshot)

        val video = database.videoDao().getAll().first()
        assertEquals(0L, video.durationMs)
        assertEquals(0L, video.sizeBytes)
        assertEquals(0L, database.timelineNoteDao().getAll().first().positionMs)
        val plan = PlanUseCase(database.planDao()).observeAll().first().first()
        assertEquals(PlanPriority.MEDIUM, plan.priority)
        assertEquals(PlanStatus.TODO, plan.status)
        assertEquals(0.0, plan.sortOrder, 0.0)
        assertNull(plan.completedAt)
    }

    @Test
    fun invalidFrameRateIsClearedDuringRestore() = runBlocking {
        val snapshot = MetadataSnapshot(
            schemaVersion = 3,
            exportedAt = 1_000L,
            videos = listOf(
                VideoExport(
                    id = 1,
                    storedName = "s.mp4",
                    originalName = "v.mp4",
                    durationMs = 39_000,
                    sizeBytes = 1024,
                    takenAt = 1,
                    importedAt = 1,
                    frameRate = Double.NaN
                )
            )
        )

        RoomRestoreVideoStore(database).restoreFull(snapshot)

        assertNull(database.videoDao().getById(1)?.frameRate)
    }

    @Test
    fun duplicateGlobalNotesAreDeduplicatedDuringRestore() = runBlocking {
        val snapshot = MetadataSnapshot(
            schemaVersion = 3,
            exportedAt = 1_000L,
            videos = listOf(
                VideoExport(
                    id = 1,
                    storedName = "s.mp4",
                    originalName = "v.mp4",
                    durationMs = 39_000,
                    sizeBytes = 1024,
                    takenAt = 1,
                    importedAt = 1
                )
            ),
            globalNotes = listOf(
                GlobalNoteExport(
                    id = 1,
                    videoId = 1,
                    content = "旧内容",
                    contentPlain = "旧内容",
                    updatedAt = 1
                ),
                GlobalNoteExport(
                    id = 2,
                    videoId = 1,
                    content = "新内容",
                    contentPlain = "新内容",
                    updatedAt = 2
                )
            )
        )

        RoomRestoreVideoStore(database).restoreFull(snapshot)

        val notes = database.globalNoteDao().getAll()
        assertEquals(1, notes.size)
        assertEquals("新内容", notes.single().contentPlain)
    }
}
