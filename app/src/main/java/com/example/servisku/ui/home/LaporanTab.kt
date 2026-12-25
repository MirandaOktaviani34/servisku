package com.example.servisku.ui.home

import android.app.DatePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servisku.data.PesananEntity
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanTab(pesananList: List<PesananEntity>) {
    val context = LocalContext.current
    var selectedPeriod by remember { mutableStateOf("Bulan Ini") }
    val periods = listOf("Hari Ini", "Bulan Ini", "Tahun Ini", "7 Hari Terakhir")

    val months = listOf("Semua Bulan", "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
    val currentMonthCalendar = Calendar.getInstance().get(Calendar.MONTH) + 1
    var selectedMonthFilter by remember { mutableStateOf(months[currentMonthCalendar]) }
    var expandedMonthDropdown by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())

    val todayStr = dateFormat.format(Date())
    val currentMonthStr = monthFormat.format(Date())
    val currentYearStr = yearFormat.format(Date())

    var customDateFilter by remember { mutableStateOf("") }
    var expandedExportMenu by remember { mutableStateOf(false) }

    val calendarInstance = Calendar.getInstance()
    val cYear = calendarInstance.get(Calendar.YEAR)
    val cMonth = calendarInstance.get(Calendar.MONTH)
    val cDay = calendarInstance.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        context,
        { _, selectedYear, selectedMonth, selectedDay ->
            val formattedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
            customDateFilter = formattedDate
        },
        cYear,
        cMonth,
        cDay
    )

    calendarInstance.time = Date()
    calendarInstance.add(Calendar.DAY_OF_YEAR, -7)
    val sevenDaysAgo = calendarInstance.time

    val sortedPesananList = pesananList.sortedByDescending { it.date }

    val filteredOrders = sortedPesananList.filter { pesanan ->
        try {
            if (customDateFilter.isNotBlank()) {
                return@filter pesanan.date.contains(customDateFilter.trim())
            }

            // Month filter precedence if selected
            if (selectedMonthFilter != "Semua Bulan") {
                val monthIndex = months.indexOf(selectedMonthFilter)
                val monthString = String.format(Locale.getDefault(), "-%02d", monthIndex)
                if (!pesanan.date.contains(monthString)) {
                    return@filter false
                }
            }

            val pesananDate = dateFormat.parse(pesanan.date) ?: return@filter false
            when (selectedPeriod) {
                "Hari Ini" -> if (selectedMonthFilter == "Semua Bulan") pesanan.date == todayStr else true
                "Bulan Ini" -> pesanan.date.startsWith(currentMonthStr)
                "Tahun Ini" -> pesanan.date.startsWith(currentYearStr)
                "7 Hari Terakhir" -> !pesananDate.before(sevenDaysAgo) && !pesananDate.after(Date())
                else -> true
            }
        } catch (_: Exception) {
            true
        }
    }

    val completedOrders = filteredOrders.filter { it.status == "Selesai" || it.status == "Diambil" || it.status == "Diarsipkan" }
    val totalRevenue = completedOrders.sumOf { it.totalPrice }

    val countDiterima = filteredOrders.count { it.status == "Diterima" }
    val countDiproses = filteredOrders.count { it.status == "Diproses" }
    val countSelesai = filteredOrders.count { it.status == "Selesai" || it.status == "Diarsipkan" }
    val countDiambil = filteredOrders.count { it.status == "Diambil" }

    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Laporan & Aktivitas Transaksi",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Month Selector Dropdown for Monthly Income Recap
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = "Pilih Bulan Rekapan: $selectedMonthFilter",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMonthDropdown) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF388E3C),
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expandedMonthDropdown = true }
            ) {}
            DropdownMenu(expanded = expandedMonthDropdown, onDismissRequest = { expandedMonthDropdown = false }) {
                months.forEach { m ->
                    DropdownMenuItem(
                        text = { Text(m) },
                        onClick = {
                            selectedMonthFilter = m
                            expandedMonthDropdown = false
                        }
                    )
                }
            }
        }

        // Period Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            periods.forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period && customDateFilter.isBlank(),
                    onClick = {
                        selectedPeriod = period
                        customDateFilter = ""
                    },
                    label = { Text(period, fontSize = 11.sp, color = if (selectedPeriod == period && customDateFilter.isBlank()) Color.White else Color.LightGray) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color(0xFF1E1E1E),
                        selectedContainerColor = Color.Red
                    )
                )
            }
        }

        // Calendar Date Filter Input
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = customDateFilter,
                onValueChange = { customDateFilter = it },
                label = { Text("Pilih Tanggal (YYYY-MM-DD)", color = Color.White) },
                singleLine = true,
                leadingIcon = {
                    IconButton(onClick = { datePickerDialog.show() }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih Kalender", tint = Color.White)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Red,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedLabelColor = Color.White,
                    unfocusedLabelColor = Color.LightGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { datePickerDialog.show() }
            ) {}
        }

        // Export Button (Dropdown without "Tabel A4")
        Box(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { expandedExportMenu = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Unduh Rekapan Pemasukan Perbulan", fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White)
            }

            DropdownMenu(
                expanded = expandedExportMenu,
                onDismissRequest = { expandedExportMenu = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                DropdownMenuItem(
                    text = { Text("📄 Unduh Rekapan PDF") },
                    onClick = {
                        expandedExportMenu = false
                        generateAndSavePdfReport(context, selectedMonthFilter, totalRevenue, completedOrders, rupiahFormat)
                    }
                )
                DropdownMenuItem(
                    text = { Text("📊 Unduh Rekapan ke Excel (.csv)") },
                    onClick = {
                        expandedExportMenu = false
                        generateAndSaveExcelReport(context, selectedMonthFilter, totalRevenue, completedOrders, rupiahFormat)
                    }
                )
                DropdownMenuItem(
                    text = { Text("📈 Unduh Rekapan ke Spreadsheet (.txt)") },
                    onClick = {
                        expandedExportMenu = false
                        generateAndSaveSpreadsheetsReport(context, selectedMonthFilter, totalRevenue, completedOrders, rupiahFormat)
                    }
                )
                DropdownMenuItem(
                    text = { Text("📝 Unduh Rekapan ke Microsoft Word") },
                    onClick = {
                        expandedExportMenu = false
                        generateAndSaveWordReport(context, selectedMonthFilter, totalRevenue, completedOrders, rupiahFormat)
                    }
                )
            }
        }

        // Total Revenue Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF261212)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Total Pendapatan (Bulan: $selectedMonthFilter)",
                    fontSize = 14.sp,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = rupiahFormat.format(totalRevenue).replace("Rp", "Rp "),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF5252)
                )
            }
        }

        // Status Counts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusCountCard(title = "Diterima", count = countDiterima, modifier = Modifier.weight(1f))
            StatusCountCard(title = "Diproses", count = countDiproses, modifier = Modifier.weight(1f))
            StatusCountCard(title = "Selesai", count = countSelesai, modifier = Modifier.weight(1f))
            StatusCountCard(title = "Diambil", count = countDiambil, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Rincian Transaksi",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Transaction Activity List
        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Tidak ada transaksi pada bulan/periode ini.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredOrders) { pesanan ->
                    val isOil = pesanan.serviceName.contains("Oli", true)
                    val categoryName = if (isOil) "Ganti Oli" else "Servis"
                    val itemName = pesanan.serviceName
                    val statusDisplay = if (pesanan.status == "Diarsipkan") "Selesai" else pesanan.status

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF222222)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pesanan.customerName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Surface(
                                    color = when (pesanan.status) {
                                        "Diterima" -> Color(0xFF1976D2)
                                        "Menunggu Pengecekan" -> Color(0xFF00ACC1)
                                        "Menunggu Persetujuan" -> Color(0xFF3949AB)
                                        "Diproses" -> Color(0xFFF57C00)
                                        "Menunggu Part" -> Color(0xFFE65100)
                                        "Selesai", "Diarsipkan" -> Color(0xFF388E3C)
                                        "Dibatalkan" -> Color(0xFFC62828)
                                        "Diambil" -> Color(0xFF7B1FA2)
                                        else -> Color.Gray
                                    },
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = statusDisplay,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            HorizontalDivider(color = Color(0xFF333333), thickness = 0.5.dp)

                            Text("• Layanan: $categoryName", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFF8A80))
                            Text("• Merk/Jenis: $itemName", fontSize = 12.sp, color = Color.LightGray)
                            Text("• Kuantiti: ${pesanan.quantity}", fontSize = 12.sp, color = Color.LightGray)
                            Text("• Harga Total: ${rupiahFormat.format(pesanan.totalPrice).replace("Rp", "Rp ")}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5252))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Pembayaran: ${pesanan.paymentStatus} (${pesanan.paymentMethod})", fontSize = 11.sp, color = Color.Gray)
                                Text("Tgl: ${pesanan.date}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- DOCUMENT GENERATORS WITH CUSTOMER DETAILS ---

fun generateAndSavePdfReport(
    context: Context,
    selectedMonth: String,
    totalRevenue: Double,
    orders: List<PesananEntity>,
    rupiahFormat: NumberFormat
) {
    try {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        // Header
        paint.color = android.graphics.Color.BLACK
        paint.textSize = 20f
        paint.isFakeBoldText = true
        canvas.drawText("Ganyong Motor Works", 40f, 50f, paint)

        paint.textSize = 14f
        canvas.drawText("Rekapan Pendapatan Bulan $selectedMonth", 40f, 75f, paint)

        paint.textSize = 11f
        paint.isFakeBoldText = false
        canvas.drawText("Total Pemasukan: ${rupiahFormat.format(totalRevenue)}", 40f, 98f, paint)

        // Divider
        paint.color = android.graphics.Color.DKGRAY
        paint.strokeWidth = 1.5f
        canvas.drawLine(40f, 112f, 555f, 112f, paint)

        // Table Header Background
        paint.color = android.graphics.Color.LTGRAY
        canvas.drawRect(40f, 125f, 555f, 150f, paint)

        // Table Header Text
        paint.color = android.graphics.Color.BLACK
        paint.textSize = 10f
        paint.isFakeBoldText = true
        canvas.drawText("No", 45f, 142f, paint)
        canvas.drawText("Tanggal", 75f, 142f, paint)
        canvas.drawText("Nama Pelanggan", 145f, 142f, paint)
        canvas.drawText("Layanan", 270f, 142f, paint)
        canvas.drawText("Status", 410f, 142f, paint)
        canvas.drawText("Total", 480f, 142f, paint)

        // Table Rows per Date with Customer Details
        paint.isFakeBoldText = false
        var y = 170f
        var index = 1

        orders.sortedBy { it.date }.forEach { p ->
            if (y > 780f) return@forEach
            canvas.drawText(index.toString(), 45f, y, paint)
            canvas.drawText(p.date, 75f, y, paint)
            canvas.drawText(if (p.customerName.length > 18) p.customerName.substring(0, 18) else p.customerName, 145f, y, paint)
            canvas.drawText(if (p.serviceName.length > 22) p.serviceName.substring(0, 22) else p.serviceName, 270f, y, paint)
            canvas.drawText(p.status, 410f, y, paint)
            canvas.drawText("Rp ${p.totalPrice.toInt()}", 480f, y, paint)

            paint.color = android.graphics.Color.GRAY
            paint.strokeWidth = 0.5f
            canvas.drawLine(40f, y + 6f, 555f, y + 6f, paint)
            paint.color = android.graphics.Color.BLACK

            y += 24f
            index++
        }

        pdfDocument.finishPage(page)

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Rekapan_Pendapatan_${selectedMonth}_$timeStamp.pdf"
        saveDocumentToDownloads(context, pdfDocument, fileName, "application/pdf")
        pdfDocument.close()
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membuat PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}

fun generateAndSaveExcelReport(context: Context, selectedMonth: String, totalRevenue: Double, orders: List<PesananEntity>, rupiahFormat: NumberFormat) {
    val csvContent = buildString {
        appendLine("Ganyong Motor Works")
        appendLine("Rekapan Pendapatan Bulan $selectedMonth")
        appendLine("Total Pendapatan,${rupiahFormat.format(totalRevenue)}")
        appendLine()
        appendLine("No,Tanggal,Nama Pelanggan,No HP,Layanan,Jumlah,Total Harga,Status Pembayaran,Metode,Status Kendaraan")
        var idx = 1
        orders.sortedBy { it.date }.forEach { p ->
            appendLine("$idx,${p.date},\"${p.customerName}\",\"${p.phoneNumber}\",\"${p.serviceName}\",${p.quantity},${p.totalPrice},\"${p.paymentStatus}\",\"${p.paymentMethod}\",\"${p.status}\"")
            idx++
        }
    }
    saveTextFileToDownloads(context, "Rekapan_Pendapatan_${selectedMonth}_Excel", "csv", csvContent, "text/csv")
}

fun generateAndSaveSpreadsheetsReport(context: Context, selectedMonth: String, totalRevenue: Double, orders: List<PesananEntity>, rupiahFormat: NumberFormat) {
    val txtContent = buildString {
        appendLine("================================================================================")
        appendLine("                       Ganyong Motor Works                                      ")
        appendLine("                  Rekapan Pendapatan Bulan $selectedMonth                       ")
        appendLine("================================================================================")
        appendLine("Total Pendapatan: ${rupiahFormat.format(totalRevenue)}")
        appendLine("--------------------------------------------------------------------------------")
        appendLine("NO\tTANGGAL\t\tNAMA PELANGGAN\t\tLAYANAN\t\tTOTAL BIAYA\t\tSTATUS")
        var idx = 1
        orders.sortedBy { it.date }.forEach { p ->
            appendLine("$idx\t${p.date}\t${p.customerName}\t\t${p.serviceName}\tRp ${p.totalPrice.toInt()}\t\t${p.status}")
            idx++
        }
    }
    saveTextFileToDownloads(context, "Rekapan_Pendapatan_${selectedMonth}_Spreadsheet", "txt", txtContent, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
}

fun generateAndSaveWordReport(context: Context, selectedMonth: String, totalRevenue: Double, orders: List<PesananEntity>, rupiahFormat: NumberFormat) {
    val wordContent = buildString {
        appendLine("Ganyong Motor Works")
        appendLine("Rekapan Pendapatan Bulan $selectedMonth")
        appendLine("Total Pendapatan: ${rupiahFormat.format(totalRevenue)}")
        appendLine("\nTabel Rincian Transaksi Pelanggan per Tanggal:")
        appendLine("--------------------------------------------------------------------------------")
        var idx = 1
        orders.sortedBy { it.date }.forEach { p ->
            appendLine("$idx. Tanggal: ${p.date} | Pelanggan: ${p.customerName}")
            appendLine("    Layanan: ${p.serviceName} | Total: Rp ${p.totalPrice.toInt()} | Status: ${p.status}")
            appendLine("    ----------------------------------------------------------------------------")
            idx++
        }
    }
    saveTextFileToDownloads(context, "Rekapan_Pendapatan_${selectedMonth}_Word", "doc", wordContent, "application/msword")
}

fun saveDocumentToDownloads(context: Context, pdfDocument: PdfDocument, fileName: String, mimeType: String) {
    try {
        var saved = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { os ->
                    pdfDocument.writeTo(os)
                }
                saved = true
            }
        }
        if (!saved) {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { fos ->
                pdfDocument.writeTo(fos)
            }
            MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf(mimeType), null)
        }
        Toast.makeText(context, "Laporan berhasil diunduh ke folder Download:\n$fileName", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal menyimpan PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}

fun saveTextFileToDownloads(context: Context, formatName: String, extension: String, content: String, mimeType: String) {
    try {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "${formatName}_$timeStamp.$extension"
        var saved = false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { os ->
                    os.write(content.toByteArray())
                }
                saved = true
            }
        }
        if (!saved) {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { fos ->
                fos.write(content.toByteArray())
            }
            MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf(mimeType), null)
        }
        Toast.makeText(context, "Laporan berhasil diunduh ke folder Download:\n$fileName", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal menyimpan file: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun StatusCountCard(title: String, count: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF222222)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = count.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
