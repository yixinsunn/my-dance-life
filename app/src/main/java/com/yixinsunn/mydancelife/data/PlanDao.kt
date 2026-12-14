package com.yixinsunn.mydancelife.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {

    @Query("SELECT * FROM plans ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<PlanEntity>>

    @Query("SELECT * FROM plans WHERE id = :id")
    suspend fun getById(id: Long): PlanEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), 0.0) FROM plans")
    suspend fun maxSortOrder(): Double

    @Insert
    suspend fun insert(plan: PlanEntity): Long

    @Update
    suspend fun update(plan: PlanEntity)

    @Delete
    suspend fun delete(plan: PlanEntity)

    @Query(
        "SELECT * FROM plans WHERE title LIKE '%' || :pattern || '%' ESCAPE '\\' " +
            "OR detailPlain LIKE '%' || :pattern || '%' ESCAPE '\\' " +
            "ORDER BY sortOrder ASC, id ASC"
    )
    suspend fun searchByPlain(pattern: String): List<PlanEntity>

    @Query("SELECT * FROM plans ORDER BY id ASC")
    suspend fun getAll(): List<PlanEntity>

    @Insert
    suspend fun insertAll(plans: List<PlanEntity>)
}
