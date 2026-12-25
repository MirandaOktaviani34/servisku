package com.example.servisku.ui.home

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servisku.data.LayananEntity
import com.example.servisku.data.MekanikEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceAdvisorFormDialog(
    layananList: List<LayananEntity>,
    mekanikList: List<MekanikEntity> = emptyList(),
    userRole: String,
    onDismiss: () -> Unit,
    onSave: (
        customerName: String,
        phone: String,
        serviceName: String,
        qty: Int,
        totalPrice: Double,
        paymentStatus: String,
        paymentMethod: String,
        mechanicName: String,
        date: String,
        policeNumber: String,
        vehicleBrandType: String,
        vehicleYear: String,
        currentKm: String,
        initialCondition: String,
        customerComplaints: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // 1. Data Pelanggan dan Motor
    var customerName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var policeNumber by remember { mutableStateOf("") }
    var vehicleBrandType by remember { mutableStateOf("") }
    var vehicleYear by remember { mutableStateOf("") }
    var currentKm by remember { mutableStateOf("") }

    val assignedMechanic = "Reiki Indi Prabudita"

    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    var arrivalTime by remember { mutableStateOf(dateFormat.format(Date())) }

    // 2. Keluhan Pelanggan
    var customerComplaints by remember { mutableStateOf("") }

    // 3. Pilihan Layanan (Multi-select)
    val selectedServices = remember { mutableStateListOf<LayananEntity>() }

    // Option to also add a linked repair ("Tambah Perbaikan") from Service menu
    var includeLinkedRepair by remember { mutableStateOf(false) }

    // Grouping services by category for collapsible tree view
    val categoriesMap = remember(layananList) {
        layananList.groupBy { layanan ->
            when {
                layanan.name.contains("Ringan", true) -> "Servis Ringan"
                layanan.name.contains("Sedang", true) -> "Servis Sedang"
                layanan.name.contains("Berat", true) || layanan.name.contains("Overhaul", true) || layanan.name.contains("Klep", true) -> "Servis Berat"
                layanan.name.contains("Oli", true) || layanan.name.contains("Tune Up", true) -> "Ganti Oli & Tune Up"
                else -> "Lainnya"
            }
        }
    }

    val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }

    // 4. Total Cost (Services only)
    val totalPrice = selectedServices.sumOf { it.price }

    val isFormComplete = customerName.isNotBlank() && selectedServices.isNotEmpty()

    // Foto Kerusakan Motor
    val capturedPhotos = remember { mutableStateListOf<Bitmap>() }
    var largeViewPhoto by remember { mutableStateOf<Bitmap?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        try {
            if (bitmap != null) {
                if (capturedPhotos.size < 6) {
                    capturedPhotos.add(bitmap)
                    Toast.makeText(context, "Foto kerusakan berhasil diambil (${capturedPhotos.size})", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Maksimal 6 foto kerusakan!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Pengambilan foto dibatalkan", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal memproses foto: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    // Tanda Tangan Digital Pelanggan (Fully Responsive Touch Drag)
    var advisorName by remember { mutableStateOf("Service Advisor GMW") }
    val customerPaths = remember { mutableStateListOf<Path>() }
    var customerCurrentPath by remember { mutableStateOf(Path()) }

    // Preview / Cetak Mode
    var isPrintPreview by remember { mutableStateOf(false) }
    var isWhatsAppEditDialog by remember { mutableStateOf(false) }
    var whatsAppMessageText by remember { mutableStateOf("") }

    val workSheetNumber = remember { "LK-GMW-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault()).format(Date()) }
    val paymentStatus = "Belum Bayar"
    val paymentMethod = "-"
    val dateOnly = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    if (isPrintPreview) {
        // Print-ready A4 Clean Layout with Plain Open Space for Mechanic Signature
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Form Advisor", fontSize = 18.sp, color = Color.Red, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Lembar Kerja Tindakan", fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("No: $workSheetNumber | Tgl: $arrivalTime", fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                }

                HorizontalDivider(color = Color.Black, thickness = 1.5.dp)

                // 1. Data Pelanggan & Kendaraan
                Text("1. DATA PELANGGAN & KENDARAAN", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                Column(modifier = Modifier.fillMaxWidth().border(1.dp, Color.Gray, RoundedCornerShape(4.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("• Nama Pelanggan: $customerName", fontSize = 11.sp, color = Color.Black)
                    Text("• Nomor HP: $phoneNumber", fontSize = 11.sp, color = Color.Black)
                    Text("• Nomor Polisi: $policeNumber", fontSize = 11.sp, color = Color.Black)
                    Text("• Merek & Tipe: $vehicleBrandType (Sepeda Motor) - Tahun: $vehicleYear", fontSize = 11.sp, color = Color.Black)
                    Text("• Kilometer: $currentKm KM", fontSize = 11.sp, color = Color.Black)
                    Text("• Mekanik: $assignedMechanic", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                    if (includeLinkedRepair) {
                        Text("• Catatan: Disertai Pengajuan Perbaikan & Ganti Part", fontSize = 10.sp, color = Color.Blue, fontWeight = FontWeight.Bold)
                    }
                }

                // 2. Kondisi Awal & Foto Kerusakan
                Text("2. KONDISI AWAL & FOTO KERUSAKAN KENDARAAN", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                Column(modifier = Modifier.fillMaxWidth().border(1.dp, Color.Gray, RoundedCornerShape(4.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Checklist Kondisi:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("[   ] Lecet / Baret", fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1f))
                        Text("[   ] Penyok / Ringsek", fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1f))
                        Text("[   ] Lampu & Klakson", fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("[   ] Kondisi Ban", fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1f))
                        Text("[   ] Indikator / Speedometer", fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1f))
                        Text("[   ] Lainnya: ________", fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1f))
                    }

                    if (capturedPhotos.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• Dokumentasi Foto Kerusakan (${capturedPhotos.size}):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            capturedPhotos.forEach { bmp ->
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Foto Kerusakan",
                                    modifier = Modifier
                                        .size(70.dp)
                                        .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                                        .clickable { largeViewPhoto = bmp },
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }

                // 3. Keluhan
                Text("3. KELUHAN PELANGGAN", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                Box(modifier = Modifier.fillMaxWidth().border(1.dp, Color.Gray, RoundedCornerShape(4.dp)).padding(8.dp)) {
                    Text(customerComplaints.ifBlank { "Tidak ada keluhan khusus." }, fontSize = 11.sp, color = Color.Black)
                }

                // 4. Rencana Tindakan & Biaya
                Text("4. RENCANA TINDAKAN & ESTIMASI BIAYA", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                Column(modifier = Modifier.fillMaxWidth().border(1.dp, Color.Gray, RoundedCornerShape(4.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("• Layanan Dipilih:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    if (selectedServices.isEmpty()) {
                        Text("  - (Belum ada layanan dipilih)", fontSize = 10.sp, color = Color.DarkGray)
                    } else {
                        selectedServices.forEach { s ->
                            Text("  - ${s.name} (Rp ${s.price.toInt()})", fontSize = 10.sp, color = Color.Black)
                        }
                    }
                    Text("• Total Biaya: Rp ${totalPrice.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                // 5. Persetujuan & Tanda Tangan Pelanggan & Plain Space for Mechanic
                Text("5. PERSETUJUAN PENGERJAAN", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                Text("\"Saya telah memeriksa kondisi kendaraan dan menyetujui pekerjaan serta estimasi biaya di atas.\"", fontSize = 10.sp, color = Color.DarkGray)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Customer Signature
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Pelanggan,", fontSize = 11.sp, color = Color.Black)
                        Spacer(modifier = Modifier.height(28.dp))
                        Box(
                            modifier = Modifier
                                .width(130.dp)
                                .height(45.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (customerPaths.isNotEmpty()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    customerPaths.forEach { path ->
                                        drawPath(path = path, color = Color.Black, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("($customerName)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }

                    // Plain Open Space for Mechanic Signature (No Box)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Mekanik Pemeriksa,", fontSize = 11.sp, color = Color.Black)
                        Spacer(modifier = Modifier.height(36.dp))
                        Spacer(modifier = Modifier.height(45.dp)) // blank open space
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("($assignedMechanic)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons (Edit, Kirim WA, Cetak)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = { isPrintPreview = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Edit", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val serviceNamesStr = selectedServices.joinToString(", ") { s -> s.name }
                            whatsAppMessageText = "Halo, Bapak/Ibu\nYth.\n$customerName\n\n\nTerima kasih telah mempercayakan perawatan kendaraan $policeNumber Anda kepada Ganyong Motor Works. Semoga perjalanan Anda selalu aman dan nyaman. Jika ada pertanyaan atau keluhan setelah servis, Silakan hubungi Call center kami:\n\n\n📞 Telepon: +62812-1395-9807\n\n💬 WhatsApp: +62812-1395-9807\n\n🕗 Layanan: Senin–Minggu, 17.00 - Selesai\n\n\nMekanik yang menangani: $assignedMechanic\n\n\nLayanan: \n$serviceNamesStr\n\n\nEstimasi biaya: Rp ${totalPrice.toInt()}\n\n\nSampai jumpa pada kunjungan berikutnya.\n\n\n\nSalam hangat,\n\nGanyong Motor Works"
                            isWhatsAppEditDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.sp.value.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Kirim WA", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val serviceNamesStr = if (selectedServices.isNotEmpty()) selectedServices.joinToString(", ") { s -> s.name } else "Servis Umum"
                            onSave(
                                customerName.trim(),
                                phoneNumber.trim(),
                                serviceNamesStr,
                                1,
                                totalPrice,
                                paymentStatus,
                                paymentMethod,
                                assignedMechanic,
                                dateOnly,
                                policeNumber.trim(),
                                vehicleBrandType.trim(),
                                vehicleYear.trim(),
                                currentKm.trim(),
                                "Kondisi awal normal",
                                customerComplaints.trim()
                            )
                            Toast.makeText(context, "Lembar Kerja $workSheetNumber berhasil disimpan & dicetak!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.sp.value.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Cetak", fontSize = 12.sp)
                    }
                }
            }
        }

        // WhatsApp Edit Dialog
        if (isWhatsAppEditDialog) {
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { isWhatsAppEditDialog = false },
                title = { Text("Kirim Lembar Kerja ke WhatsApp") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Edit pesan sebelum dikirim ke pelanggan:", fontSize = 12.sp, color = Color.LightGray)
                        OutlinedTextField(
                            value = whatsAppMessageText,
                            onValueChange = { whatsAppMessageText = it },
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (phoneNumber.isBlank()) {
                                Toast.makeText(context, "Nomor HP pelanggan kosong atau tidak valid!", Toast.LENGTH_LONG).show()
                                return@Button
                            }
                            var formattedPhone = phoneNumber.trim().replace(Regex("[^0-9]"), "")
                            if (formattedPhone.startsWith("0")) {
                                formattedPhone = "62" + formattedPhone.substring(1)
                            } else if (!formattedPhone.startsWith("62")) {
                                formattedPhone = "62$formattedPhone"
                            }

                            val url = "https://api.whatsapp.com/send?phone=$formattedPhone&text=${Uri.encode(whatsAppMessageText)}"
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                                isWhatsAppEditDialog = false
                            } catch (e: Exception) {
                                Toast.makeText(context, "Gagal membuka WhatsApp: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Text("Kirim Sekarang", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { isWhatsAppEditDialog = false }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }
    } else {
        // Input Form Dialog
        AlertDialog(
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color.LightGray,
            onDismissRequest = onDismiss,
            title = { Text("Form Service Advisor (Lembar Kerja)") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(480.dp)
                        .verticalScroll(scrollState)
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Data Pelanggan dan Motor
                    Text("1. Data Pelanggan & Kendaraan", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Nama Pelanggan", color = Color.White) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.White, unfocusedBorderColor = Color.DarkGray, focusedLabelColor = Color.White, unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Nomor HP (cth: 0812xxxx)", color = Color.White) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.White, unfocusedBorderColor = Color.DarkGray, focusedLabelColor = Color.White, unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = policeNumber,
                        onValueChange = { policeNumber = it },
                        label = { Text("Nomor Polisi (Plat Nomor)", color = Color.White) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.White, unfocusedBorderColor = Color.DarkGray, focusedLabelColor = Color.White, unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = vehicleBrandType,
                        onValueChange = { vehicleBrandType = it },
                        label = { Text("Tipe Motor (cth: Honda Beat)", color = Color.White) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.White, unfocusedBorderColor = Color.DarkGray, focusedLabelColor = Color.White, unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = vehicleYear,
                            onValueChange = { vehicleYear = it },
                            label = { Text("Tahun", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.White, unfocusedBorderColor = Color.DarkGray, focusedLabelColor = Color.White, unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = currentKm,
                            onValueChange = { currentKm = it },
                            label = { Text("Kilometer (KM)", color = Color.White) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.White, unfocusedBorderColor = Color.DarkGray, focusedLabelColor = Color.White, unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }

                    // Shift Mechanic Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mekanik: $assignedMechanic", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 2. Foto Kondisi Kerusakan Motor
                    Text("2. Foto Kondisi Kerusakan Motor", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dokumentasi (${capturedPhotos.size}/6 foto):", fontSize = 12.sp, color = Color.LightGray)
                        Button(
                            onClick = {
                                try {
                                    if (capturedPhotos.size < 6) {
                                        cameraLauncher.launch(null)
                                    } else {
                                        Toast.makeText(context, "Maksimal 6 foto!", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Kamera tidak tersedia: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ambil Foto Kerusakan", fontSize = 11.sp)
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
                                        .size(70.dp)
                                        .border(1.dp, Color.Gray, RoundedCornerShape(6.dp))
                                        .clickable { largeViewPhoto = bmp }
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
                                            .size(24.dp)
                                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFFF5252), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 3. Keluhan Pelanggan
                    Text("3. Keluhan Pelanggan", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    OutlinedTextField(
                        value = customerComplaints,
                        onValueChange = { customerComplaints = it },
                        label = { Text("Tulis keluhan pelanggan", color = Color.White) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.White, unfocusedBorderColor = Color.DarkGray, focusedLabelColor = Color.White, unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // 4. Pilihan Layanan
                    Text("4. Pilihan Layanan", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    Text("Pilih kategori servis (ketuk untuk melihat pilihan & pilih layanan):", fontSize = 11.sp, color = Color.LightGray)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF262626), RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoriesMap.forEach { (categoryName, servicesInCat) ->
                            val isExpanded = expandedCategories[categoryName] == true
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF1E1E1E), RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expandedCategories[categoryName] = !isExpanded },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = categoryName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = Color.LightGray
                                    )
                                }

                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    servicesInCat.forEach { layanan ->
                                        val isSelected = selectedServices.contains(layanan)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    if (isSelected) selectedServices.remove(layanan)
                                                    else selectedServices.add(layanan)
                                                }
                                                .padding(vertical = 4.dp, horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = { checked ->
                                                    if (checked) selectedServices.add(layanan)
                                                    else selectedServices.remove(layanan)
                                                },
                                                colors = CheckboxDefaults.colors(checkedColor = Color.Red, uncheckedColor = Color.Gray)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(layanan.name, fontSize = 13.sp, color = Color.LightGray, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Tambah Perbaikan & Ganti Part button/checkbox in Service form
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { includeLinkedRepair = !includeLinkedRepair }
                            .background(Color(0xFF2A2A2A), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = includeLinkedRepair,
                            onCheckedChange = { includeLinkedRepair = it },
                            colors = CheckboxDefaults.colors(checkedColor = Color.Red, uncheckedColor = Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tambah Perbaikan & Ganti Part Terkait (Gabung dalam Nota)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Total Biaya
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E331E)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Total Biaya: Rp ${totalPrice.toInt()}", fontSize = 15.sp, color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("5. Persetujuan & Tanda Tangan Digital", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(Color(0xFF2A2A2A), RoundedCornerShape(8.dp))
                            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        customerCurrentPath = Path().apply { moveTo(offset.x, offset.y) }
                                        customerPaths.add(customerCurrentPath)
                                    },
                                    onDrag = { change, _ ->
                                        customerCurrentPath.lineTo(change.position.x, change.position.y)
                                    }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            customerPaths.forEach { path ->
                                drawPath(path = path, color = Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
                            }
                        }
                        Text("Tandatangani di sini (Sentuh & Geser)", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp))
                    }
                    TextButton(onClick = { customerPaths.clear() }) {
                        Icon(Icons.Default.Clear, contentDescription = null, tint = Color(0xFFFF8A80), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hapus Tanda Tangan", color = Color(0xFFFF8A80), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isFormComplete) {
                            isPrintPreview = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFormComplete) Color.Red else Color.DarkGray
                    ),
                    enabled = isFormComplete
                ) {
                    Text("Pratinjau & Cetak Lembar Kerja")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Tutup", color = Color(0xFFFF8A80))
                }
            }
        )
    }

    // Large View Dialog for Captured Damage Photos
    if (largeViewPhoto != null) {
        AlertDialog(
            containerColor = Color(0xFF1E1E1E),
            onDismissRequest = { largeViewPhoto = null },
            title = { Text("Pratinjau Foto Kerusakan", color = Color.White) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = largeViewPhoto!!.asImageBitmap(),
                        contentDescription = "Zoomed Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { largeViewPhoto = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Tutup")
                }
            }
        )
    }
}
