package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Query

@Dao
interface VideoSearchDao {

    @Query(
        "SELECT * FROM videos WHERE originalName LIKE '%' || :pattern || '%' " +
            "ESCAPE '\\' ORDER BY takenAt DESC"
    )
    suspend fun searchByName(pattern: String): List<VideoEntity>

    @Query(
        "SELECT * FROM timeline_notes WHERE content LIKE '%' || :pattern || '%' " +
            "ESCAPE '\\' ORDER BY positionMs ASC"
    )
    suspend fun searchTimelineNotes(pattern: String): List<TimelineNoteEntity>

    @Query(
        "SELECT * FROM global_notes WHERE contentPlain LIKE '%' || :pattern || '%' " +
            "ESCAPE '\\'"
    )
    suspend fun searchGlobalNotes(pattern: String): List<GlobalNoteEntity>

    @Query("SELECT * FROM videos WHERE id IN (:ids) ORDER BY takenAt DESC")
    suspend fun getVideosByIds(ids: List<Long>): List<VideoEntity>

    @Query(
        "SELECT v.* FROM videos v " +
            "INNER JOIN video_tags vt ON v.id = vt.videoId " +
            "INNER JOIN tags t ON t.id = vt.tagId " +
            "WHERE t.name IN (:tagNames) " +
            "GROUP BY v.id HAVING COUNT(DISTINCT t.id) = :tagCount " +
            "ORDER BY v.takenAt DESC"
    )
    suspend fun searchVideosByTags(
        tagNames: List<String>,
        tagCount: Int
    ): List<VideoEntity>

    @Query(
        "SELECT DISTINCT v.* FROM videos v " +
            "INNER JOIN video_tags vt ON v.id = vt.videoId " +
            "INNER JOIN tags t ON t.id = vt.tagId " +
            "WHERE t.name LIKE '%' || :pattern || '%' ESCAPE '\\' " +
            "ORDER BY v.takenAt DESC"
    )
    suspend fun searchVideosByTagName(pattern: String): List<VideoEntity>
}
