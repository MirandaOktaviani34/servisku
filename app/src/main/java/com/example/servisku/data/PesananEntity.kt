package com.example.servisku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pesanan")
data class PesananEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val phoneNumber: String,
    val serviceName: String,
    val quantity: Int,
    val totalPrice: Double,
    val status: String, // "Diterima", "Diproses", "Selesai", "Diambil", "Diarsipkan"
    val paymentStatus: String = "Belum Bayar", // "Belum Bayar" or "Sudah Bayar"
    val paymentMethod: String = "-", // "DANA", "QRIS", "BNI", "BCA"
    val queueNumber: String = "", // e.g. "GMW-01"
    val mechanicName: String = "Reiki", // Assigned mechanic name
    val spareParts: String = "", // Spare parts notes
    val photoData: String = "", // Saved photo data reference
    val workSheetNumber: String = "", // e.g. "LK-GMW-01"
    val policeNumber: String = "", // e.g. "B 1234 XYZ"
    val vehicleModel: String = "", // e.g. "Honda Beat"
    val date: String
)
