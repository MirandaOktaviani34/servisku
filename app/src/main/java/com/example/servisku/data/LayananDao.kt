package com.example.servisku.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LayananDao {
    @Query("SELECT * FROM layanan")
    fun getAllLayanan(): Flow<List<LayananEntity>>

    @Query("SELECT COUNT(*) FROM layanan")
    suspend fun getLayananCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLayanan(layanan: LayananEntity)

    @Update
    suspend fun updateLayanan(layanan: LayananEntity)

    @Delete
    suspend fun deleteLayanan(layanan: LayananEntity)
}
