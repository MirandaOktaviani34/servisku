package com.example.servisku.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payment_accounts")
    fun getAllAccounts(): Flow<List<PaymentAccountEntity>>

    @Query("SELECT COUNT(*) FROM payment_accounts")
    suspend fun getAccountCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: PaymentAccountEntity)

    @Update
    suspend fun updateAccount(account: PaymentAccountEntity)

    @Delete
    suspend fun deleteAccount(account: PaymentAccountEntity)
}
