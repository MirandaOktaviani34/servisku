package com.example.servisku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val title: String,
    val message: String,
    val referenceId: String, // order id or police number
    val date: String,
    val isRead: Boolean = false
)
