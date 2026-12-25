package com.example.servisku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mekanik")
data class MekanikEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)
