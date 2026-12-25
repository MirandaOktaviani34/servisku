package com.example.servisku.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PesananDao {
    @Query("SELECT * FROM pesanan ORDER BY id DESC")
    fun getAllPesanan(): Flow<List<PesananEntity>>

    @Query("SELECT COUNT(*) FROM pesanan")
    suspend fun getPesananCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPesanan(pesanan: PesananEntity)

    @Update
    suspend fun updatePesanan(pesanan: PesananEntity)

    @Delete
    suspend fun deletePesanan(pesanan: PesananEntity)
}
