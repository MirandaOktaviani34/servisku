package com.example.servisku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val name: String,
    val password: String, // SHA-256
    val role: String = "PELANGGAN" // "PELANGGAN" or "BENGKEL"
)
