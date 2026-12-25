package com.example.servisku.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servisku.data.LayananEntity
import com.example.servisku.data.MekanikEntity
import com.example.servisku.data.PaymentAccountEntity
import com.example.servisku.data.PesananEntity
import java.text.NumberFormat
import java.util.*

@Composable
fun PesananTab(
    pesananList: List<PesananEntity>,
    layananList: List<LayananEntity>,
    paymentAccounts: List<PaymentAccountEntity> = emptyList(),
    mekanikList: List<MekanikEntity> = emptyList(),
    userRole: String,
    currentUserName: String = "",
    onAddPesanan: (String, String, String, Int, Double, String, String, String, String, (String) -> Unit) -> Unit,
    onUpdateStatus: (PesananEntity, String) -> Unit,
    onUpdatePaymentMethod: (PesananEntity, String, String) -> Unit,
    onDeletePesanan: (PesananEntity) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var pesananToDelete by remember { mutableStateOf<PesananEntity?>(null) }
    var selectedFilterStatus by remember { mutableStateOf("Semua") }
    var pesananForPayment by remember { mutableStateOf<PesananEntity?>(null) }
    var completedPopupPesanan by remember { mutableStateOf<PesananEntity?>(null) }
    var pesananForNotaDialog by remember { mutableStateOf<PesananEntity?>(null) }
    var paymentErrorMessage by remember { mutableStateOf<String?>(null) }
    var newlyGeneratedQueue by remember { mutableStateOf<String?>(null) }
    var showQueueBoardDialog by remember { mutableStateOf(false) }

    // Sequential workflow stages (Selesai -> Diambil)
    val statusStages = listOf("Diterima", "Menunggu Pengecekan", "Menunggu Persetujuan", "Diproses", "Menunggu Part", "Selesai", "Diambil", "Dibatalkan")
    val filterOptions = listOf("Semua") + statusStages

    // 1. Role Access Isolation:
    // - PELANGGAN: only their own orders
    // - BENGKEL / PEMILIK: view all orders
    val userScopedList = if (userRole == "PELANGGAN" && currentUserName.isNotBlank()) {
        pesananList.filter { it.customerName.equals(currentUserName.trim(), ignoreCase = true) }
    } else {
        pesananList
    }

    // Automatically synchronize filter chips to follow status updates sequentially in real time for all accounts
    val previousStatuses = remember { mutableStateOf(mapOf<Long, String>()) }
    LaunchedEffect(pesananList) {
        val relevantOrders = if (userRole == "PELANGGAN" && currentUserName.isNotBlank()) {
            pesananList.filter { it.customerName.equals(currentUserName.trim(), ignoreCase = true) }
        } else {
            pesananList
        }
        relevantOrders.forEach { order ->
            val oldStatus = previousStatuses.value[order.id]
            if (oldStatus != null && oldStatus != order.status) {
                // Status changed sequentially! Automatically switch selected filter chip to follow the new status
                selectedFilterStatus = order.status
                if (order.status == "Selesai" && userRole == "PELANGGAN") {
                    completedPopupPesanan = order
                }
            }
        }
        previousStatuses.value = relevantOrders.associate { it.id to it.status }
    }

    // Hide "Diambil", "Diarsipkan", and "Dibatalkan" from default "Semua" view so active list stays clean
    val roleFilteredList = if (selectedFilterStatus == "Semua") {
        userScopedList.filter { it.status != "Diambil" && it.status != "Diarsipkan" && it.status != "Dibatalkan" }
    } else {
        if (userRole == "PELANGGAN") {
            userScopedList.filter { it.status == selectedFilterStatus }
        } else {
            pesananList.filter { it.status == selectedFilterStatus }
        }
    }

    val filteredList = roleFilteredList

    // Active queues for Queue Board
    val activeQueueList = pesananList.filter { it.status != "Selesai" && it.status != "Diambil" && it.status != "Dibatalkan" && it.status != "Diarsipkan" }

    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header banner on Pesanan tab only, with matching app bar background color (0xFF141414)
            Surface(
                color = Color(0xFF141414),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Dikelola oleh IT Support Ganyong Motor W",
                    fontSize = 15.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    softWrap = true,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Queue Board Button for Customers
            if (userRole == "PELANGGAN") {
                Button(
                    onClick = { showQueueBoardDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Queue, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lihat Daftar Antrian", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // Status Filter Chips at Top (Sequential workflow stages)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterOptions.forEach { status ->
                    if (userRole != "PELANGGAN" || (status != "Diambil")) {
                        FilterChip(
                            selected = selectedFilterStatus == status,
                            onClick = { selectedFilterStatus = status },
                            label = { Text(status, color = if (selectedFilterStatus == status) Color.White else Color.LightGray) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFF1E1E1E),
                                selectedContainerColor = Color.Red
                            )
                        )
                    }
                }
            }

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (userRole == "PELANGGAN") "Tidak ada pesanan aktif." else "Tidak ada data pesanan.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList) { pesanan ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF222222)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (pesanan.queueNumber.isNotBlank()) {
                                            Surface(
                                                color = Color.Red,
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier.clickable {
                                                    newlyGeneratedQueue = pesanan.queueNumber
                                                }
                                            ) {
                                                Text(
                                                    text = " ${pesanan.queueNumber} 🎟️ ",
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Text(
                                            text = pesanan.customerName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    // Status Badge
                                    Surface(
                                        color = when (pesanan.status) {
                                            "Diterima" -> Color(0xFF1976D2)
                                            "Menunggu Pengecekan" -> Color(0xFF00ACC1)
                                            "Menunggu Persetujuan" -> Color(0xFF3949AB)
                                            "Diproses" -> Color(0xFFF57C00)
                                            "Menunggu Part" -> Color(0xFFE65100)
                                            "Selesai" -> Color(0xFF388E3C)
                                            "Dibatalkan" -> Color(0xFFC62828)
                                            "Diambil" -> Color(0xFF7B1FA2)
                                            else -> Color.Gray
                                        },
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = pesanan.status,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text("No. HP: ${pesanan.phoneNumber}", fontSize = 14.sp, color = Color.LightGray)
                                val qtySuffix = if (pesanan.quantity > 1) " (${pesanan.quantity})" else ""
                                Text("Layanan: ${pesanan.serviceName}$qtySuffix", fontSize = 14.sp, color = Color.LightGray)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Engineering, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Mekanik: ${pesanan.mechanicName}", fontSize = 13.sp, color = Color.LightGray, fontWeight = FontWeight.Medium)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Total: ${rupiahFormat.format(pesanan.totalPrice).replace("Rp", "Rp ")}",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = Color(0xFFFF5252)
                                    )
                                    // Payment Badge (with maxLines = 2 and softWrap = true so text is never clipped or cut off)
                                    Surface(
                                        color = if (pesanan.paymentStatus == "Sudah Bayar") Color(0xFF2E7D32) else Color(0xFFC62828),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.widthIn(max = 160.dp)
                                    ) {
                                        val paymentText = if (pesanan.paymentStatus == "Sudah Bayar") {
                                            "✓ Sudah dibayar (${pesanan.paymentMethod})"
                                        } else {
                                            "Belum Bayar (${pesanan.paymentMethod})"
                                        }
                                        Text(
                                            text = paymentText,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            softWrap = true
                                        )
                                    }
                                }

                                Text("Tanggal: ${pesanan.date}", fontSize = 12.sp, color = Color.Gray)

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        val currentIndex = statusStages.indexOf(pesanan.status)
                                        // Admin Bengkel (BENGKEL) can update status sequentially up to "Diambil"
                                        if (userRole == "BENGKEL") {
                                            if (currentIndex in 0 until statusStages.size - 2) { // up to Selesai -> Diambil
                                                val nextStatus = statusStages[currentIndex + 1]
                                                OutlinedButton(
                                                    onClick = {
                                                        onUpdateStatus(pesanan, nextStatus)
                                                        selectedFilterStatus = nextStatus // Admin filter shifts immediately to next sequential status
                                                    },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text("Lanjut: $nextStatus", fontSize = 11.sp)
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }

                                        // Customer payment option
                                        if (userRole == "PELANGGAN" && pesanan.paymentStatus != "Sudah Bayar") {
                                            OutlinedButton(
                                                onClick = { pesananForPayment = pesanan },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("Pilih Pembayaran", fontSize = 11.sp)
                                            }
                                        }

                                        // View Nota button for finished/completed orders
                                        if (pesanan.status == "Selesai" || pesanan.status == "Diambil" || pesanan.status == "Diarsipkan") {
                                            OutlinedButton(
                                                onClick = { pesananForNotaDialog = pesanan },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4CAF50)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text("Lihat Nota", fontSize = 11.sp)
                                            }
                                        }

                                        // Cancellation button STRICTLY for PELANGGAN when status is Diterima or Menunggu Persetujuan
                                        if (userRole == "PELANGGAN" && (pesanan.status == "Diterima" || pesanan.status == "Menunggu Persetujuan")) {
                                            OutlinedButton(
                                                onClick = {
                                                    onUpdateStatus(pesanan, "Dibatalkan")
                                                    Toast.makeText(context, "Pesanan berhasil dibatalkan.", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF8A80)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("Batalkan", fontSize = 11.sp)
                                            }
                                        }
                                    }

                                    if (userRole == "BENGKEL" || userRole == "PEMILIK") {
                                        IconButton(onClick = { pesananToDelete = pesanan }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFFF5252))
                                        }
                                    }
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
            Icon(Icons.Default.Add, contentDescription = "Form Service Advisor")
        }

        if (showAddDialog) {
            ServiceAdvisorFormDialog(
                layananList = layananList,
                mekanikList = mekanikList,
                userRole = userRole,
                onDismiss = { showAddDialog = false },
                onSave = { name, phone, serviceName, qty, totalPrice, paymentStatus, paymentMethod, mechanicName, date, _, _, _, _, _, _ ->
                    onAddPesanan(name, phone, serviceName, qty, totalPrice, paymentStatus, paymentMethod, mechanicName, date) { queueNum ->
                        newlyGeneratedQueue = queueNum
                    }
                    showAddDialog = false
                }
            )
        }

        // Service Completed In-App Pop-up Dialog matching exact requested wording and buttons [Lihat Nota] [Tutup]
        if (completedPopupPesanan != null) {
            val p = completedPopupPesanan!!
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { completedPopupPesanan = null },
                title = { Text("Servis Selesai", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50), fontSize = 18.sp) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Yth. Bapak/Ibu ${p.customerName} ,", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Pengerjaan kendaraan Anda dengan nomor antrean [ ${p.queueNumber} ] (${p.phoneNumber}) telah selesai dan siap diambil.", fontSize = 13.sp, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Terima kasih telah mempercayakan perawatan kendaraan Anda kepada Ganyong Motor Works.", fontSize = 12.sp, color = Color.Gray)
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val target = p
                                completedPopupPesanan = null
                                pesananForNotaDialog = target
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Lihat Nota", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = { completedPopupPesanan = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Tutup", color = Color(0xFFFF8A80))
                        }
                    }
                }
            )
        }

        // Nota / Invoice Dialog
        if (pesananForNotaDialog != null) {
            val p = pesananForNotaDialog!!
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { pesananForNotaDialog = null },
                title = { Text("Nota Bukti Transaksi") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("GANYONG MOTOR WORKS", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Red, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Text("Nota Resmi Servis & Ganti Oli", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                        HorizontalDivider(color = Color.Gray, thickness = 1.dp)

                        Text("• Nama Pelanggan: ${p.customerName}", fontSize = 13.sp, color = Color.White)
                        Text("• No. Antrean: ${p.queueNumber}", fontSize = 13.sp, color = Color.White)
                        Text("• No. HP: ${p.phoneNumber}", fontSize = 13.sp, color = Color.White)
                        Text("• Layanan: ${p.serviceName}", fontSize = 13.sp, color = Color.White)
                        Text("• Mekanik: ${p.mechanicName}", fontSize = 13.sp, color = Color.White)
                        Text("• Tanggal: ${p.date}", fontSize = 13.sp, color = Color.White)

                        HorizontalDivider(color = Color.DarkGray, thickness = 0.5.dp)

                        Text("• Status Pembayaran: ${p.paymentStatus} (${p.paymentMethod})", fontSize = 13.sp, color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        Text("• Total Biaya: ${rupiahFormat.format(p.totalPrice)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5252))
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { pesananForNotaDialog = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                }
            )
        }

        // Queue Board Dialog for Customers with active queues only
        if (showQueueBoardDialog) {
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { showQueueBoardDialog = false },
                title = { Text("Daftar Antrian") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Berikut adalah daftar antrian servis dan ganti oli yang sedang aktif:", fontSize = 12.sp, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        if (activeQueueList.isEmpty()) {
                            Text("Tidak ada antrian aktif saat ini.", color = Color.Gray, fontSize = 13.sp)
                        } else {
                            activeQueueList.forEach { q ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Surface(color = Color.Red, shape = MaterialTheme.shapes.small) {
                                                    Text(q.queueNumber, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Text(q.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, maxLines = 1)
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("Layanan: ${q.serviceName}", fontSize = 11.sp, color = Color.LightGray)
                                            Text("Mekanik: ${q.mechanicName}", fontSize = 11.sp, color = Color.LightGray)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = when (q.status) {
                                                "Diterima" -> Color(0xFF1976D2)
                                                "Menunggu Pengecekan" -> Color(0xFF00ACC1)
                                                "Menunggu Persetujuan" -> Color(0xFF3949AB)
                                                "Diproses" -> Color(0xFFF57C00)
                                                "Menunggu Part" -> Color(0xFFE65100)
                                                "Selesai" -> Color(0xFF388E3C)
                                                else -> Color.Gray
                                            },
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Text(
                                                text = q.status,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showQueueBoardDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tutup")
                    }
                }
            )
        }

        // Queue Number Ticket Dialog
        if (newlyGeneratedQueue != null) {
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { newlyGeneratedQueue = null },
                title = { Text("Tiket Nomor Antrian") },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = Color.Red,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = newlyGeneratedQueue ?: "",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Terima kasih telah mempercayakan Ganyong motor works sebagai bagian dari perawatan motor anda 😊",
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            color = Color.LightGray,
                            lineHeight = 20.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { newlyGeneratedQueue = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Payment Method Selection & Separate Accounts (DANA, QRIS with Code Input, BNI, BCA)
        if (pesananForPayment != null) {
            val pesanan = pesananForPayment!!
            val availableMethods = paymentAccounts.map { it.methodName }.ifEmpty { listOf("DANA", "QRIS", "Bank BNI", "Bank BCA") }
            var selectedMethod by remember { mutableStateOf(if (pesanan.paymentMethod != "-" && pesanan.paymentMethod.isNotBlank()) pesanan.paymentMethod else (availableMethods.firstOrNull() ?: "DANA")) }
            var qrisCodeInput by remember { mutableStateOf("") }

            val currentAccount = paymentAccounts.find { it.methodName.equals(selectedMethod, ignoreCase = true) }

            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { pesananForPayment = null },
                title = { Text("Pilih Metode Pembayaran") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Total Tagihan: Rp ${pesanan.totalPrice.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5252))
                        Spacer(modifier = Modifier.height(2.dp))

                        availableMethods.forEach { method ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = selectedMethod == method,
                                    onClick = { selectedMethod = method },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color.Red, unselectedColor = Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(method, fontSize = 15.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Informasi Rekening / Akun Tujuan GMW:", fontSize = 12.sp, color = Color.Gray)

                                if (selectedMethod.equals("QRIS", ignoreCase = true)) {
                                    Text("Scan QRIS Ganyong Motor Works:", fontSize = 11.sp, color = Color.LightGray)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(90.dp)
                                            .background(Color.White, RoundedCornerShape(4.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.QrCode, contentDescription = null, tint = Color.Black, modifier = Modifier.size(50.dp))
                                            Text("ID: ${currentAccount?.qrisId ?: "GMW-QRIS-001"}", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = qrisCodeInput,
                                        onValueChange = { qrisCodeInput = it },
                                        label = { Text("Masukkan Kode Ref / Scan QRIS (Ketik 'error' untuk uji gagal)", fontSize = 11.sp) },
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
                                } else {
                                    Text("Tujuan Pembayaran $selectedMethod:", fontSize = 11.sp, color = Color.LightGray)
                                    Text(currentAccount?.accountNumber ?: "-", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                                    Text("a/n ${currentAccount?.accountHolder ?: "REIKI INDI PRABUDITA"}", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val detailMethod = if (selectedMethod.equals("QRIS", ignoreCase = true) && qrisCodeInput.isNotBlank()) {
                                "QRIS (Ref: $qrisCodeInput)"
                            } else {
                                selectedMethod
                            }

                            // Payment Failure Simulation Check
                            if (qrisCodeInput.equals("gagal", ignoreCase = true) || qrisCodeInput.equals("error", ignoreCase = true)) {
                                paymentErrorMessage = "Pembayaran GAGAL! Dana belum masuk atau kode referensi tidak valid. Silakan periksa kembali transaksi Anda."
                                pesananForPayment = null
                                return@Button
                            }

                            val holderName = currentAccount?.accountHolder ?: "REIKI INDI PRABUDITA"
                            onUpdatePaymentMethod(pesanan, detailMethod, "Sudah Bayar")
                            pesananForPayment = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Bayar & Konfirmasi")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pesananForPayment = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }

        // Notification Dialog for Failed / Unsuccessful Payment
        if (paymentErrorMessage != null) {
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { paymentErrorMessage = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pembayaran Tidak Berhasil")
                    }
                },
                text = {
                    Text(
                        text = paymentErrorMessage ?: "",
                        fontSize = 15.sp,
                        textAlign = TextAlign.Start
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { paymentErrorMessage = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                    ) {
                        Text("Coba Lagi")
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        if (pesananToDelete != null) {
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { pesananToDelete = null },
                title = { Text("Konfirmasi Hapus") },
                text = { Text("Apakah Anda yakin ingin menghapus pesanan atas nama \"${pesananToDelete?.customerName}\"?") },
                confirmButton = {
                    Button(
                        onClick = {
                            pesananToDelete?.let { onDeletePesanan(it) }
                            pesananToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pesananToDelete = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }
    }
}
