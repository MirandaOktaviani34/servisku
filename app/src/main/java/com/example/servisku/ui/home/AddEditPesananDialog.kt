package com.example.servisku.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.servisku.data.LayananEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPesananDialog(
    layananList: List<LayananEntity>,
    userRole: String,
    onDismiss: () -> Unit,
    onSave: (customerName: String, phone: String, serviceName: String, qty: Int, totalPrice: Double, paymentStatus: String, paymentMethod: String, date: String) -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }

    val categories = listOf("Servis", "Ganti Oli")
    var selectedCategory by remember { mutableStateOf("Servis") }
    var expandedCategoryDropdown by remember { mutableStateOf(false) }

    val servisList = layananList.filter { it.name.contains("Tune Up", true) || it.name.contains("Tambal Ban", true) }
    val oliList = layananList.filter { !servisList.contains(it) }

    val currentFilteredList = if (selectedCategory == "Servis") servisList else oliList

    var selectedService by remember { mutableStateOf<LayananEntity?>(currentFilteredList.firstOrNull() ?: layananList.firstOrNull()) }
    var expandedServiceDropdown by remember { mutableStateOf(false) }

    var quantityText by remember { mutableStateOf("1") }

    // If customer role, payment status is automatic ("Belum Bayar", "-"). If admin/owner, they can set it.
    var paymentStatus by remember { mutableStateOf("Belum Bayar") }
    var expandedPaymentDropdown by remember { mutableStateOf(false) }

    var paymentMethod by remember { mutableStateOf(if (userRole == "PELANGGAN") "-" else "DANA") }
    var expandedMethodDropdown by remember { mutableStateOf(false) }

    val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    var date by remember { mutableStateOf(currentDate) }

    val quantity = quantityText.toIntOrNull() ?: 1
    val unitPrice = selectedService?.price ?: 0.0
    val totalPrice = unitPrice * quantity

    val paymentOptions = listOf("Belum Bayar", "Sudah Bayar")
    val methodOptions = listOf("DANA", "QRIS", "Bank BNI", "Bank BCA")

    AlertDialog(
        containerColor = Color(0xFF1E1E1E),
        titleContentColor = Color.White,
        textContentColor = Color.LightGray,
        onDismissRequest = onDismiss,
        title = { Text("Tambah Pesanan Servis / Ganti Oli") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Nama Pelanggan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Red,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = Color.Red,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Nomor HP") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Red,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = Color.Red,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                // Category Dropdown (Servis vs Ganti Oli)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Kategori Layanan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategoryDropdown) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Red,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedLabelColor = Color.Red,
                            unfocusedLabelColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expandedCategoryDropdown = true }
                    ) {}

                    DropdownMenu(
                        expanded = expandedCategoryDropdown,
                        onDismissRequest = { expandedCategoryDropdown = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    selectedCategory = category
                                    expandedCategoryDropdown = false
                                    val newList = if (category == "Servis") servisList else oliList
                                    selectedService = newList.firstOrNull()
                                }
                            )
                        }
                    }
                }

                // Specific Service / Oil Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedService?.let { "${it.name} (Rp ${it.price.toInt()} / ${it.unit})" } ?: "Pilih Jenis",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(if (selectedCategory == "Servis") "Pilih Jenis Servis" else "Pilih Merk & Jenis Oli") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedServiceDropdown) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Red,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedLabelColor = Color.Red,
                            unfocusedLabelColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expandedServiceDropdown = true }
                    ) {}

                    DropdownMenu(
                        expanded = expandedServiceDropdown,
                        onDismissRequest = { expandedServiceDropdown = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        if (currentFilteredList.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Tidak ada pilihan tersedia") },
                                onClick = { expandedServiceDropdown = false }
                            )
                        } else {
                            currentFilteredList.forEach { layanan ->
                                DropdownMenuItem(
                                    text = { Text("${layanan.name} - Rp ${layanan.price.toInt()} / ${layanan.unit}") },
                                    onClick = {
                                        selectedService = layanan
                                        expandedServiceDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text("Jumlah (${selectedService?.unit ?: "unit"})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Red,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = Color.Red,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                // If userRole is BENGKEL or PEMILIK, show payment method & status selection in add dialog
                if (userRole == "BENGKEL" || userRole == "PEMILIK") {
                    // Payment Method Dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = paymentMethod,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Metode Pembayaran") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMethodDropdown) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Red,
                                unfocusedBorderColor = Color.DarkGray,
                                focusedLabelColor = Color.Red,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { expandedMethodDropdown = true }
                        ) {}

                        DropdownMenu(
                            expanded = expandedMethodDropdown,
                            onDismissRequest = { expandedMethodDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            methodOptions.forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method) },
                                    onClick = {
                                        paymentMethod = method
                                        expandedMethodDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // Payment Status Dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = paymentStatus,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status Pembayaran") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPaymentDropdown) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Red,
                                unfocusedBorderColor = Color.DarkGray,
                                focusedLabelColor = Color.Red,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { expandedPaymentDropdown = true }
                        ) {}

                        DropdownMenu(
                            expanded = expandedPaymentDropdown,
                            onDismissRequest = { expandedPaymentDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            paymentOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        paymentStatus = option
                                        expandedPaymentDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Red,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = Color.Red,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Text(
                    text = "Total Harga: Rp ${totalPrice.toInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFFF5252)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customerName.isNotBlank() && selectedService != null) {
                        onSave(
                            customerName.trim(),
                            phoneNumber.trim(),
                            selectedService!!.name,
                            quantity,
                            totalPrice,
                            paymentStatus,
                            paymentMethod,
                            date.trim()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                enabled = customerName.isNotBlank() && selectedService != null
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color(0xFFFF8A80))
            }
        }
    )
}
