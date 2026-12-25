package com.example.servisku.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servisku.data.LayananEntity

@Composable
fun LayananTab(
    layananList: List<LayananEntity>,
    onAddLayanan: (String, Double, String) -> Unit,
    onUpdateLayanan: (LayananEntity) -> Unit,
    onDeleteLayanan: (LayananEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var layananToEdit by remember { mutableStateOf<LayananEntity?>(null) }
    var layananToDelete by remember { mutableStateOf<LayananEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (layananList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada data layanan.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(layananList) { layanan ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF222222)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = layanan.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rp ${layanan.price.toInt()} / ${layanan.unit}",
                                    color = Color(0xFFFF5252),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            }

                            Row {
                                IconButton(onClick = { layananToEdit = layanan }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = Color(0xFF90CAF9))
                                }
                                IconButton(onClick = { layananToDelete = layanan }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFFF5252))
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = Color.Red,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah Layanan")
        }

        // Add Dialog
        if (showAddDialog) {
            AddEditLayananDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, price, unit ->
                    onAddLayanan(name, price, unit)
                    showAddDialog = false
                }
            )
        }

        // Edit Dialog
        if (layananToEdit != null) {
            AddEditLayananDialog(
                layananToEdit = layananToEdit,
                onDismiss = { layananToEdit = null },
                onSave = { name, price, unit ->
                    layananToEdit?.let {
                        onUpdateLayanan(it.copy(name = name, price = price, unit = unit))
                    }
                    layananToEdit = null
                }
            )
        }

        // Delete Confirmation Dialog
        if (layananToDelete != null) {
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { layananToDelete = null },
                title = { Text("Konfirmasi Hapus") },
                text = { Text("Apakah Anda yakin ingin menghapus layanan \"${layananToDelete?.name}\"?") },
                confirmButton = {
                    Button(
                        onClick = {
                            layananToDelete?.let { onDeleteLayanan(it) }
                            layananToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { layananToDelete = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }
    }
}
