package com.example.servisku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_accounts")
data class PaymentAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val methodName: String, // "DANA", "QRIS", "Bank BNI", "Bank BCA"
    val accountNumber: String, // "0812-3456-7890", "2078635302"
    val accountHolder: String = "REIKI INDI PRABUDITA",
    val qrisId: String = "GMW-QRIS-001"
)
