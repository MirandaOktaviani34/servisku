package com.example.servisku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "perbaikan")
data class PerbaikanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val phoneNumber: String,
    val policeNumber: String,
    val vehicleModel: String,
    val complaints: String,
    val partsDetails: String, // rincian part & kerusakan
    val partsCost: Double,
    val laborCost: Double,
    val estimatedDuration: String,
    val status: String, // "Menunggu Estimasi", "Menunggu Persetujuan", "Disetujui", "Ditolak", "Sedang Dikerjakan", "Selesai"
    val approvalStatus: String, // "Menunggu", "Disetujui", "Ditolak"
    val statusHistory: String = "", // Audit trail: siapa yang mengubah dan jam berapa
    val photoData: String = "", // Foto kondisi kerusakan motor
    val date: String
)
