package com.example.servisku.ui.home

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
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
import com.example.servisku.data.MekanikEntity
import com.example.servisku.data.PaymentAccountEntity
import com.example.servisku.ui.components.GMWLogo
import com.example.servisku.utils.SessionManager

@Composable
fun ProfileTab(
    sessionManager: SessionManager,
    paymentAccounts: List<PaymentAccountEntity> = emptyList(),
    mekanikList: List<MekanikEntity> = emptyList(),
    userRole: String,
    onAddPaymentAccount: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onUpdatePaymentAccount: (PaymentAccountEntity) -> Unit = {},
    onDeletePaymentAccount: (PaymentAccountEntity) -> Unit = {},
    onAddMekanik: (String) -> Unit = {},
    onUpdateMekanik: (MekanikEntity) -> Unit = {},
    onDeleteMekanik: (MekanikEntity) -> Unit = {},
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val userName = sessionManager.userName ?: "Pengguna"
    val userEmail = sessionManager.userEmail ?: "email@example.com"
    val roleDisplayName = when (userRole) {
        "PEMILIK" -> "Pemilik Bengkel"
        "BENGKEL" -> "Admin Bengkel"
        else -> "Pelanggan"
    }

    var showPaymentManagerDialog by remember { mutableStateOf(false) }
    var showMekanikManagerDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        GMWLogo(size = 90)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Ganyong Motor Works",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFF5252)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF222222)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFFF5252))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Nama Akun", fontSize = 12.sp, color = Color.Gray)
                        Text(userName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                HorizontalDivider(color = Color(0xFF333333))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFFFF5252))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Email", fontSize = 12.sp, color = Color.Gray)
                        Text(userEmail, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                HorizontalDivider(color = Color(0xFF333333))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = Color(0xFFFF5252))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Jenis Akun (Role)", fontSize = 12.sp, color = Color.Gray)
                        Text(roleDisplayName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Only Pemilik Bengkel (Owner) can manage Payment Accounts (with unclipped text layout)
        if (userRole == "PEMILIK") {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { showPaymentManagerDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Payment, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kelola Metode Pembayaran & Rekening",
                    fontSize = 12.5.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Only Pemilik Bengkel (Owner) or Admin Bengkel can manage Mechanics
        if (userRole == "PEMILIK" || userRole == "BENGKEL") {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { showMekanikManagerDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Engineering, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kelola Data Mekanik Bengkel",
                    fontSize = 13.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keluar (Logout)", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }

    // Mekanik Manager Dialog (Exclusive to Owner and Admin Bengkel)
    if (showMekanikManagerDialog) {
        var showAddMekanikDialog by remember { mutableStateOf(false) }
        var mekanikToEdit by remember { mutableStateOf<MekanikEntity?>(null) }
        var mekanikToDelete by remember { mutableStateOf<MekanikEntity?>(null) }

        AlertDialog(
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color.LightGray,
            onDismissRequest = { showMekanikManagerDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kelola Data Mekanik", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { showAddMekanikDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Mekanik", tint = Color(0xFF4CAF50))
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Daftar Mekanik Bengkel Ganyong Motor Works:", fontSize = 12.sp, color = Color.LightGray)

                    if (mekanikList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada data mekanik. Tekan tombol + di atas untuk menambah.", color = Color.Gray, textAlign = TextAlign.Center, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(mekanikList) { mek ->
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
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Default.Engineering, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(mek.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                        }

                                        Row {
                                            IconButton(onClick = { mekanikToEdit = mek }, modifier = Modifier.size(36.dp)) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF1976D2), modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { mekanikToDelete = mek }, modifier = Modifier.size(36.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showMekanikManagerDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )

        if (showAddMekanikDialog) {
            var newMekanikName by remember { mutableStateOf("") }
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { showAddMekanikDialog = false },
                title = { Text("Tambah Mekanik Baru") },
                text = {
                    OutlinedTextField(
                        value = newMekanikName,
                        onValueChange = { newMekanikName = it },
                        label = { Text("Nama Mekanik", color = Color.White) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newMekanikName.isNotBlank()) {
                                onAddMekanik(newMekanikName.trim())
                                showAddMekanikDialog = false
                                Toast.makeText(context, "Mekanik berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Simpan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddMekanikDialog = false }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }

        if (mekanikToEdit != null) {
            val mek = mekanikToEdit!!
            var editName by remember { mutableStateOf(mek.name) }
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { mekanikToEdit = null },
                title = { Text("Edit Nama Mekanik") },
                text = {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nama Mekanik", color = Color.White) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editName.isNotBlank()) {
                                onUpdateMekanik(mek.copy(name = editName.trim()))
                                mekanikToEdit = null
                                Toast.makeText(context, "Mekanik berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Perbarui")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mekanikToEdit = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }

        if (mekanikToDelete != null) {
            val mek = mekanikToDelete!!
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { mekanikToDelete = null },
                title = { Text("Hapus Mekanik") },
                text = { Text("Apakah Anda yakin ingin menghapus mekanik \"${mek.name}\"?") },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteMekanik(mek)
                            mekanikToDelete = null
                            Toast.makeText(context, "Mekanik berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mekanikToDelete = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }
    }

    // Payment Account Manager Dialog (Exclusive to Owner)
    if (showPaymentManagerDialog) {
        var showAddAccountDialog by remember { mutableStateOf(false) }
        var accountToEdit by remember { mutableStateOf<PaymentAccountEntity?>(null) }
        var accountToDelete by remember { mutableStateOf<PaymentAccountEntity?>(null) }

        AlertDialog(
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color.LightGray,
            onDismissRequest = { showPaymentManagerDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kelola Metode Pembayaran", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { showAddAccountDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Rekening", tint = Color(0xFF4CAF50))
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Daftar Rekening & Akun Tujuan GMW:", fontSize = 12.sp, color = Color.LightGray)

                    if (paymentAccounts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada akun pembayaran. Tekan tombol + di atas untuk menambah.", color = Color.Gray, textAlign = TextAlign.Center, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(paymentAccounts) { acc ->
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
                                            Text(acc.methodName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                                            Text("No: ${acc.accountNumber}", fontSize = 13.sp, color = Color.LightGray)
                                            Text("a/n ${acc.accountHolder}", fontSize = 12.sp, color = Color.Gray)
                                        }

                                        Row {
                                            IconButton(onClick = { accountToEdit = acc }, modifier = Modifier.size(36.dp)) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF1976D2), modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { accountToDelete = acc }, modifier = Modifier.size(36.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPaymentManagerDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )

        if (showAddAccountDialog) {
            var mName by remember { mutableStateOf("") }
            var aNum by remember { mutableStateOf("") }
            var aHold by remember { mutableStateOf("REIKI INDI PRABUDITA") }
            var qId by remember { mutableStateOf("") }

            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { showAddAccountDialog = false },
                title = { Text("Tambah Rekening Baru") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mName,
                            onValueChange = { mName = it },
                            label = { Text("Nama Metode (cth: DANA / BCA)", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = aNum,
                            onValueChange = { aNum = it },
                            label = { Text("Nomor Rekening / No HP / QR ID", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = aHold,
                            onValueChange = { aHold = it },
                            label = { Text("Atas Nama (a/n)", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (mName.isNotBlank() && aNum.isNotBlank()) {
                                onAddPaymentAccount(mName.trim(), aNum.trim(), aHold.trim(), qId.trim())
                                showAddAccountDialog = false
                                Toast.makeText(context, "Rekening berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Simpan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddAccountDialog = false }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }

        if (accountToEdit != null) {
            val acc = accountToEdit!!
            var editName by remember { mutableStateOf(acc.methodName) }
            var editNum by remember { mutableStateOf(acc.accountNumber) }
            var editHold by remember { mutableStateOf(acc.accountHolder) }

            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { accountToEdit = null },
                title = { Text("Edit Rekening") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Nama Metode", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = editNum,
                            onValueChange = { editNum = it },
                            label = { Text("Nomor Rekening", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = editHold,
                            onValueChange = { editHold = it },
                            label = { Text("Atas Nama", color = Color.White) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Red, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editName.isNotBlank() && editNum.isNotBlank()) {
                                onUpdatePaymentAccount(acc.copy(methodName = editName.trim(), accountNumber = editNum.trim(), accountHolder = editHold.trim()))
                                accountToEdit = null
                                Toast.makeText(context, "Rekening berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Perbarui")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { accountToEdit = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }

        if (accountToDelete != null) {
            val acc = accountToDelete!!
            AlertDialog(
                containerColor = Color(0xFF1E1E1E),
                titleContentColor = Color.White,
                textContentColor = Color.LightGray,
                onDismissRequest = { accountToDelete = null },
                title = { Text("Hapus Rekening") },
                text = { Text("Apakah Anda yakin ingin menghapus metode ${acc.methodName}?") },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeletePaymentAccount(acc)
                            accountToDelete = null
                            Toast.makeText(context, "Rekening berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { accountToDelete = null }) {
                        Text("Batal", color = Color(0xFFFF8A80))
                    }
                }
            )
        }
    }
}
