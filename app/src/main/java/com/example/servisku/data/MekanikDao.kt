package com.example.servisku.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MekanikDao {
    @Query("SELECT * FROM mekanik")
    fun getAllMekanik(): Flow<List<MekanikEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMekanik(mekanik: MekanikEntity)

    @Update
    suspend fun updateMekanik(mekanik: MekanikEntity)

    @Delete
    suspend fun deleteMekanik(mekanik: MekanikEntity)

    @Query("SELECT COUNT(*) FROM mekanik")
    suspend fun getMekanikCount(): Int
}
