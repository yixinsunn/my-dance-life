package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {

    @Query("SELECT * FROM albums ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<AlbumEntity>>

    @Query("SELECT * FROM albums WHERE id = :id")
    suspend fun getById(id: Long): AlbumEntity?

    @Query("SELECT * FROM albums WHERE parentId = :parentId")
    suspend fun getChildren(parentId: Long?): List<AlbumEntity>

    @Insert
    suspend fun insert(album: AlbumEntity): Long

    @Query("UPDATE albums SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("UPDATE albums SET parentId = :parentId WHERE id = :id")
    suspend fun updateParent(id: Long, parentId: Long?)

    @Query("DELETE FROM albums WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addVideoToAlbum(relation: VideoAlbumEntity)

    @Query("DELETE FROM video_albums WHERE videoId = :videoId AND albumId = :albumId")
    suspend fun removeVideoFromAlbum(videoId: Long, albumId: Long)

    @Query(
        "SELECT a.* FROM albums a " +
            "INNER JOIN video_albums va ON a.id = va.albumId " +
            "WHERE va.videoId = :videoId ORDER BY a.sortOrder ASC, a.id ASC"
    )
    fun observeAlbumsForVideo(videoId: Long): Flow<List<AlbumEntity>>

    @Query(
        "SELECT v.* FROM videos v " +
            "INNER JOIN video_albums va ON v.id = va.videoId " +
            "WHERE va.albumId = :albumId ORDER BY v.takenAt DESC"
    )
    fun observeVideosForAlbum(albumId: Long): Flow<List<VideoEntity>>

    @Query("SELECT * FROM albums ORDER BY id ASC")
    suspend fun getAll(): List<AlbumEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(albums: List<AlbumEntity>)

    @Query("SELECT * FROM video_albums")
    suspend fun getAllVideoAlbums(): List<VideoAlbumEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllVideoAlbums(relations: List<VideoAlbumEntity>)

    @Query("DELETE FROM video_albums")
    suspend fun deleteAllVideoAlbums()
}
