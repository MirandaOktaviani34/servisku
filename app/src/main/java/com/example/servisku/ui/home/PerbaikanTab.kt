package com.example.servisku.ui.home

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servisku.data.PerbaikanEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PerbaikanTab(
    perbaikanList: List<PerbaikanEntity>,
    userRole: String,
    currentUserName: String = "",
    openNotaPolice: String? = null,
    onAddPerbaikan: (String, String, String, String, String, String, Double, Double, String, String, String, String, String) -> Unit,
    onUpdatePerbaikan: (PerbaikanEntity) -> Unit,
    onDeletePerbaikan: (PerbaikanEntity) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedPerbaikanForEstimate by remember { mutableStateOf<PerbaikanEntity?>(null) }
    var selectedPerbaikanForNota by remember { mutableStateOf<PerbaikanEntity?>(null) }
    var selectedPerbaikanForHistory by remember { mutableStateOf<PerbaikanEntity?>(null) }
    var perbaikanToDelete by remember { mutableStateOf<PerbaikanEntity?>(null) }
    var notificationMessage by remember { mutableStateOf<String?>(null) }

    // Role scoping: Pelanggan views only their own repairs; Admin and Pemilik view all
    val scopedList = if (userRole == "PELANGGAN" && currentUserName.isNotBlank()) {
        perbaikanList.filter { it.customerName.equals(currentUserName.trim(), ignoreCase = true) }
    } else {
        perbaikanList
    }

    LaunchedEffect(openNotaPolice) {
        if (!openNotaPolice.isNullOrBlank()) {
            val matchingRepair = perbaikanList.find { it.policeNumber.equals(openNotaPolice.trim(), ignoreCase = true) }
            if (matchingRepair != null) {
                selectedPerbaikanForNota = matchingRepair
            }
        }
    }

    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    val todayStr = dateFormat.format(Date())

    fun logHistory(item: PerbaikanEntity, action: String): String {
        val entry = "[$action oleh $currentUserName ($userRole) pada $todayStr]"
        return if (item.statusHistory.isBlank()) entry else "${item.statusHistory}\n$entry"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Perbaikan & Ganti Part",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Layanan bongkar motor, ganti kampas kopling, bearing, seher, atau turun mesin.",
                fontSize = 12.sp,
                color = Color.LightGray
            )

            if (scopedList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (userRole == "PELANGGAN") "Tidak ada riwayat perbaikan motor." else "Belum ada data perbaikan & ganti part.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(scopedList) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF222222)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.customerName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White
                                    )
                                    Surface(
                                        color = when (item.status) {
                                            "Menunggu Estimasi" -> Color(0xFFF57C00)
                                            "Menunggu Persetujuan" -> Color(0xFF1976D2)
                                            "Disetujui", "Sedang Dikerjakan" -> Color(0xFF388E3C)
                                            "Ditolak" -> Color(0xFFC62828)
                                            "Selesai" -> Color(0xFF7B1FA2)
                                            else -> Color.Gray
                                        },
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = item.status,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                HorizontalDivider(color = Color(0xFF333333), thickness = 0.5.dp)

                                Text("• No. Polisi: ${item.policeNumber} (${item.vehicleModel})", fontSize = 13.sp, color = Color.LightGray)
                                Text("• Keluhan: ${item.complaints}", fontSize = 13.sp, color = Color.LightGray)

                                if (item.partsDetails.isNotBlank()) {
                                    Text("• Rincian Part & Kerusakan: ${item.partsDetails}", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                                    Text("• Estimasi Part: ${rupiahFormat.format(item.partsCost)} | Ongkos: ${rupiahFormat.format(item.laborCost)}", fontSize = 12.sp, color = Color(0xFFFF8A80))
                                    Text("• Total Estimasi: ${rupiahFormat.format(item.partsCost + item.laborCost)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                                    Text("• Estimasi Waktu: ${item.estimatedDuration}", fontSize = 12.sp, color = Color.Gray)
                                } else {
                                    Text("• Status: Menunggu pemeriksaan & estimasi dari mekanik bengkel.", fontSize = 12.sp, color = Color.Yellow)
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        // 1. Admin Bengkel action: Input Estimate (Mechanic inspection result)
                                        if (userRole == "BENGKEL" && item.status == "Menunggu Estimasi") {
                                            OutlinedButton(
                                                onClick = { selectedPerbaikanForEstimate = item },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("Catat Estimasi", fontSize = 11.sp)
                                            }
                                        }

                                        // 2. Pelanggan approval action: Setuju or Tolak
                                        if (userRole == "PELANGGAN" && item.approvalStatus == "Menunggu" && item.partsDetails.isNotBlank()) {
                                            Button(
                                                onClick = {
                                                    val updatedHistory = logHistory(item, "Disetujui oleh Pelanggan")
                                                    onUpdatePerbaikan(item.copy(approvalStatus = "Disetujui", status = "Disetujui", statusHistory = updatedHistory))
                                                    Toast.makeText(context, "Perbaikan disetujui! Pekerjaan dapat dimulai.", Toast.LENGTH_LONG).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("Setuju", fontSize = 11.sp)
                                            }
                                            Button(
                                                onClick = {
                                                    val updatedHistory = logHistory(item, "Ditolak oleh Pelanggan")
                                                    onUpdatePerbaikan(item.copy(approvalStatus = "Ditolak", status = "Ditolak", statusHistory = updatedHistory))
                                                    Toast.makeText(context, "Perbaikan ditolak.", Toast.LENGTH_LONG).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Default.ThumbDown, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("Tolak", fontSize = 11.sp)
                                            }
                                        }

                                        // 3. Admin Bengkel action: Add extra damage if disassembly finds extra parts (re-approval workflow) & Complete
                                        if (userRole == "BENGKEL" && (item.status == "Disetujui" || item.status == "Sedang Dikerjakan")) {
                                            OutlinedButton(
                                                onClick = { selectedPerbaikanForEstimate = item },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text("Tambah Kerusakan Tambahan", fontSize = 11.sp)
                                            }
                                            Button(
                                                onClick = {
                                                    val updatedHistory = logHistory(item, "Diselesaikan oleh Admin Bengkel")
                                                    onUpdatePerbaikan(item.copy(status = "Selesai", statusHistory = updatedHistory))
                                                    notificationMessage = "Pemberitahuan: Perbaikan motor (${item.policeNumber}) telah SELESAI!"
                                                    Toast.makeText(context, "Perbaikan Selesai! Notifikasi terkirim ke pelanggan.", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text("Selesaikan", fontSize = 11.sp)
                                            }
                                        }

                                        // 4. Cancellation before work starts (Pelanggan or Admin if status is Menunggu Estimasi or Menunggu Persetujuan)
                                        if ((userRole == "PELANGGAN" || userRole == "BENGKEL") && (item.status == "Menunggu Estimasi" || item.status == "Menunggu Persetujuan")) {
                                            OutlinedButton(
                                                onClick = {
                                                    val updatedHistory = logHistory(item, "Dibatalkan")
                                                    onUpdatePerbaikan(item.copy(status = "Dibatalkan", statusHistory = updatedHistory))
                                                    Toast.makeText(context, "Perbaikan dibatalkan.", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF8A80)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text("Batalkan", fontSize = 11.sp)
                                            }
                                        }

                                        // 5. Nota / Invoice button & History button (Visible to all roles)
                                        if (item.status == "Selesai" || item.status == "Disetujui" || item.status == "Sedang Dikerjakan") {
                                            OutlinedButton(
                                                onClick = { selectedPerbaikanForNota = item },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4CAF50)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("Nota", fontSize = 11.sp)
                                            }
                                        }

                                        // History button for Pemilik & Admin
                                        if (userRole == "PEMILIK" || userRole == "BENGKEL") {
                                            IconButton(onClick = { selectedPerbaikanForHistory = item }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.Default.History, contentDescription = "Riwayat Status", tint = Color(0xFF00ACC1), modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    // Delete action restricted to Admin Bengkel
                                    if (userRole == "BENGKEL") {
                                        IconButton(onClick = { perbaikanToDelete = item }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button to Add Repair Request (Accessible by Pelanggan and Admin)
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = Color.Red,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah Perbaikan")
        }

        // Add Repair Request Dialog (With Photo Feature)
        if (showAddDialog) {
            var cName by remember { mutableStateOf(if (userRole == "PELANGGAN") currentUserName else "") }
            var cPhone by remember { mutableStateOf("") }
            var cPolice by remember { mutableStateOf("") }
            var cModel by remember { mutableStateOf("") }
            var cComplaints by remember { mutableStateOf("") }
            val capturedPhotos = remember { mutableStateListOf<Bitmap>() }

            val cameraLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicturePreview()
            ) { bitmap ->
                try {
                    if (bitmap != null) {
                        if (capturedPhotos.size < 4) {
                            capturedPhotos.add(bitmap)
                            Toast.makeText(context, "Foto kerusakan motor berhasil diambil (${capturedPhotos.size}/4)", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Maksimal 4 foto!", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Gagal mengambil foto: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }

            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { showAddDialog = false },
                title = { Text("Pengajuan Perbaikan & Ganti Part") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Isi data motor, keluhan, dan ambil foto kondisi motor:", fontSize = 12.sp, color = Color.LightGray)
                        OutlinedTextField(
                            value = cName,
                            onValueChange = { cName = it },
                            label = { Text("Nama Pelanggan", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = cPhone,
                            onValueChange = { cPhone = it },
                            label = { Text("Nomor HP", color = Color.White) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = cPolice,
                            onValueChange = { cPolice = it },
                            label = { Text("Nomor Polisi (Plat Nomor)", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = cModel,
                            onValueChange = { cModel = it },
                            label = { Text("Tipe/Model Motor", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = cComplaints,
                            onValueChange = { cComplaints = it },
                            label = { Text("Keluhan / Gejala Kerusakan", color = Color.White) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Foto Kondisi (${capturedPhotos.size}/4):", fontSize = 12.sp, color = Color.White)
                            Button(
                                onClick = {
                                    try {
                                        if (capturedPhotos.size < 4) {
                                            cameraLauncher.launch(null)
                                        } else {
                                            Toast.makeText(context, "Maksimal 4 foto!", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Kamera tidak tersedia", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ambil Foto", fontSize = 11.sp)
                            }
                        }

                        if (capturedPhotos.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                capturedPhotos.forEachIndexed { index, bmp ->
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                                    ) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Foto",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        IconButton(
                                            onClick = { capturedPhotos.removeAt(index) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(20.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFFF5252), modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (cName.isNotBlank() && cPolice.isNotBlank() && cComplaints.isNotBlank()) {
                                val initialHistory = "[Diajukan oleh $currentUserName ($userRole) pada $todayStr]"
                                onAddPerbaikan(
                                    cName.trim(),
                                    cPhone.trim(),
                                    cPolice.trim(),
                                    cModel.trim(),
                                    cComplaints.trim(),
                                    "",
                                    0.0,
                                    0.0,
                                    "",
                                    "Menunggu Estimasi",
                                    "Menunggu",
                                    initialHistory,
                                    todayStr
                                )
                                showAddDialog = false
                                notificationMessage = "Pemberitahuan: Estimasi perbaikan untuk motor ($cPolice) sedang disiapkan oleh mekanik."
                                Toast.makeText(context, "Pengajuan perbaikan berhasil dikirim ke mekanik!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Nama, plat nomor, dan keluhan harus diisi!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Kirim Pengajuan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }

        // Mechanic Estimate / Extra Parts Dialog (Admin Bengkel only)
        if (selectedPerbaikanForEstimate != null) {
            val item = selectedPerbaikanForEstimate!!
            var partsDesc by remember { mutableStateOf(item.partsDetails) }
            var partsCostText by remember { mutableStateOf(item.partsCost.toInt().toString()) }
            var laborCostText by remember { mutableStateOf(item.laborCost.toInt().toString()) }
            var durationText by remember { mutableStateOf(item.estimatedDuration) }

            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { selectedPerbaikanForEstimate = null },
                title = { Text("Catat Estimasi / Tambah Kerusakan") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Catat rincian part dan biaya (jika ada pembongkaran & kerusakan tambahan, pelanggan harus menyetujui ulang):", fontSize = 12.sp, color = Color.LightGray)
                        OutlinedTextField(
                            value = partsDesc,
                            onValueChange = { partsDesc = it },
                            label = { Text("Rincian Part & Kerusakan Tambahan", color = Color.White) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = partsCostText,
                            onValueChange = { partsCostText = it },
                            label = { Text("Harga Total Part (Rp)", color = Color.White) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = laborCostText,
                            onValueChange = { laborCostText = it },
                            label = { Text("Ongkos Kerja / Jasa (Rp)", color = Color.White) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = durationText,
                            onValueChange = { durationText = it },
                            label = { Text("Perkiraan Waktu (cth: 2 Hari)", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val pCost = partsCostText.toDoubleOrNull() ?: 0.0
                            val lCost = laborCostText.toDoubleOrNull() ?: 0.0
                            if (partsDesc.isNotBlank()) {
                                val updatedHistory = logHistory(item, "Estimasi dicatat/diperbarui oleh Admin")
                                onUpdatePerbaikan(
                                    item.copy(
                                        partsDetails = partsDesc.trim(),
                                        partsCost = pCost,
                                        laborCost = lCost,
                                        estimatedDuration = durationText.trim(),
                                        status = "Menunggu Persetujuan",
                                        approvalStatus = "Menunggu",
                                        statusHistory = updatedHistory
                                    )
                                )
                                selectedPerbaikanForEstimate = null
                                notificationMessage = "Pemberitahuan: Estimasi perbaikan untuk ${item.customerName} sudah siap ditinjau."
                                Toast.makeText(context, "Estimasi dikirim ke pelanggan untuk persetujuan.", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Rincian part harus diisi!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Kirim Estimasi / Minta Persetujuan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedPerbaikanForEstimate = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }

        // Status History Log Dialog (Visible to Pemilik Bengkel & Admin Bengkel)
        if (selectedPerbaikanForHistory != null) {
            val item = selectedPerbaikanForHistory!!
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { selectedPerbaikanForHistory = null },
                title = { Text("Riwayat Perubahan Status") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Catatan riwayat status untuk ${item.customerName} (${item.policeNumber}):", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.statusHistory.ifBlank { "Belum ada catatan riwayat status." },
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { selectedPerbaikanForHistory = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tutup")
                    }
                }
            )
        }

        // Nota / Invoice Dialog
        if (selectedPerbaikanForNota != null) {
            val item = selectedPerbaikanForNota!!
            val totalCost = item.partsCost + item.laborCost

            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { selectedPerbaikanForNota = null },
                title = { Text("Nota Perbaikan & Ganti Part") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("GANYONG MOTOR WORKS", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Red, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Text("Nota Resmi Perbaikan & Penggantian Part", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                        HorizontalDivider(color = Color.Gray, thickness = 1.dp)

                        Text("• Nama Pelanggan: ${item.customerName}", fontSize = 13.sp, color = Color.White)
                        Text("• No. Polisi: ${item.policeNumber} (${item.vehicleModel})", fontSize = 13.sp, color = Color.White)
                        Text("• Tanggal: ${item.date}", fontSize = 13.sp, color = Color.White)

                        HorizontalDivider(color = Color.DarkGray, thickness = 0.5.dp)

                        Text("Rincian Part & Ongkos Kerja:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text(item.partsDetails, fontSize = 12.sp, color = Color.LightGray)

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• Total Biaya Part: ${rupiahFormat.format(item.partsCost)}", fontSize = 13.sp, color = Color.White)
                        Text("• Ongkos Kerja / Jasa: ${rupiahFormat.format(item.laborCost)}", fontSize = 13.sp, color = Color.White)
                        Text("• Total Keseluruhan: ${rupiahFormat.format(totalCost)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedPerbaikanForNota = null
                            Toast.makeText(context, "Nota berhasil dicetak!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cetak Nota")
                    }
                }
            )
        }

        // Notification Dialog
        if (notificationMessage != null) {
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { notificationMessage = null },
                title = { Text("Pemberitahuan Sistem") },
                text = { Text(notificationMessage ?: "", fontSize = 14.sp) },
                confirmButton = {
                    Button(
                        onClick = { notificationMessage = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("OK")
                    }
                }
            )
        }

        // Delete Confirmation
        if (perbaikanToDelete != null) {
            val item = perbaikanToDelete!!
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { perbaikanToDelete = null },
                title = { Text("Konfirmasi Hapus") },
                text = { Text("Hapus data perbaikan untuk pelanggan \"${item.customerName}\"?") },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeletePerbaikan(item)
                            perbaikanToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { perbaikanToDelete = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }
    }
}
