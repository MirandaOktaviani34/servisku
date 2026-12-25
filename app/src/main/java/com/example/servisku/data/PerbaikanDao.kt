package com.example.servisku.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PerbaikanDao {
    @Query("SELECT * FROM perbaikan ORDER BY id DESC")
    fun getAllPerbaikan(): Flow<List<PerbaikanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerbaikan(perbaikan: PerbaikanEntity)

    @Update
    suspend fun updatePerbaikan(perbaikan: PerbaikanEntity)

    @Delete
    suspend fun deletePerbaikan(perbaikan: PerbaikanEntity)

    @Query("SELECT COUNT(*) FROM perbaikan")
    suspend fun getPerbaikanCount(): Int
}
