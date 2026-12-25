package com.example.servisku.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servisku.data.LayananEntity

@Composable
fun AddEditLayananDialog(
    layananToEdit: LayananEntity? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, price: Double, unit: String) -> Unit
) {
    var name by remember { mutableStateOf(layananToEdit?.name ?: "") }
    var priceText by remember { mutableStateOf(layananToEdit?.price?.toInt()?.toString() ?: "") }
    var unit by remember { mutableStateOf(layananToEdit?.unit ?: "Pcs") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        containerColor = Color(0xFF1E1E1E),
        titleContentColor = Color.White,
        textContentColor = Color.LightGray,
        onDismissRequest = onDismiss,
        title = { Text(if (layananToEdit == null) "Tambah Jenis Jasa / Sparepart" else "Ubah Layanan") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text("Nama Layanan / Suku Cadang (Cth: Kampas Rem)", color = Color.White) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it; errorMessage = null },
                    label = { Text("Harga (Contoh: 45000)", color = Color.White) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it; errorMessage = null },
                    label = { Text("Jenis Kategori / Satuan (Cth: Pcs, Botol, Paket, Set)", color = Color.White) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                if (errorMessage != null) {
                    Text(text = errorMessage ?: "", color = Color(0xFFFF8A80), fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || priceText.isBlank() || unit.isBlank()) {
                        errorMessage = "Semua kolom harus diisi!"
                        return@Button
                    }
                    val price = priceText.toDoubleOrNull()
                    if (price == null || price <= 0) {
                        errorMessage = "Harga harus berupa angka yang valid!"
                        return@Button
                    }
                    onSave(name.trim(), price, unit.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color(0xFFFF8A80))
            }
        }
    )
}
