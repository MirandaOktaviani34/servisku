package com.example.servisku.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    openNotaPolice: String? = null,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    val layananList by homeViewModel.allLayanan.collectAsState()
    val pesananList by homeViewModel.allPesanan.collectAsState()
    val perbaikanList by homeViewModel.allPerbaikan.collectAsState()
    val paymentAccounts by homeViewModel.allPaymentAccounts.collectAsState()
    val mekanikList by homeViewModel.allMekanik.collectAsState()

    val userRole = homeViewModel.sessionManager.userRole ?: "PELANGGAN"
    val currentUserName = homeViewModel.sessionManager.userName ?: ""
    val isOwner = userRole == "PEMILIK"

    val elegantBackgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1A1A1A),
            Color(0xFF0A0A0A),
            Color(0xFF1F0505)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(elegantBackgroundBrush)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Ganyong Motor Works",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF141414),
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF141414),
                    contentColor = Color.White
                ) {
                    if (isOwner) {
                        // Pemilik Bengkel: Pesanan, Layanan, Laporan, Profil (No Perbaikan)
                        NavigationBarItem(
                            icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Pesanan") },
                            label = { Text("Pesanan") },
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Red, selectedTextColor = Color.Red,
                                unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF2C2C2C)
                            )
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Build, contentDescription = "Layanan") },
                            label = { Text("Layanan") },
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Red, selectedTextColor = Color.Red,
                                unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF2C2C2C)
                            )
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Assessment, contentDescription = "Laporan") },
                            label = { Text("Laporan") },
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Red, selectedTextColor = Color.Red,
                                unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF2C2C2C)
                            )
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                            label = { Text("Profil") },
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Red, selectedTextColor = Color.Red,
                                unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF2C2C2C)
                            )
                        )
                    } else {
                        // Pelanggan & Admin Bengkel: Pesanan, Layanan, Perbaikan, Profil
                        NavigationBarItem(
                            icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Pesanan") },
                            label = { Text("Pesanan") },
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Red, selectedTextColor = Color.Red,
                                unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF2C2C2C)
                            )
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Build, contentDescription = "Layanan") },
                            label = { Text("Layanan") },
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Red, selectedTextColor = Color.Red,
                                unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF2C2C2C)
                            )
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Handyman, contentDescription = "Perbaikan") },
                            label = { Text("Perbaikan") },
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Red, selectedTextColor = Color.Red,
                                unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF2C2C2C)
                            )
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                            label = { Text("Profil") },
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Red, selectedTextColor = Color.Red,
                                unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFF2C2C2C)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isOwner) {
                    when (selectedTab) {
                        0 -> PesananTab(
                            pesananList = pesananList,
                            layananList = layananList,
                            paymentAccounts = paymentAccounts,
                            mekanikList = mekanikList,
                            userRole = userRole,
                            currentUserName = currentUserName,
                            onAddPesanan = { name, phone, serviceName, qty, totalPrice, paymentStatus, paymentMethod, mechanicName, date, onQueueGenerated ->
                                homeViewModel.addPesanan(name, phone, serviceName, qty, totalPrice, paymentStatus, paymentMethod, mechanicName, date, onQueueGenerated)
                            },
                            onUpdateStatus = { pesanan, status ->
                                homeViewModel.updatePesananStatus(pesanan, status)
                            },
                            onUpdatePaymentMethod = { pesanan, method, status ->
                                homeViewModel.updatePesananPaymentMethod(pesanan, method, status)
                            },
                            onDeletePesanan = { pesanan ->
                                homeViewModel.deletePesanan(pesanan)
                            }
                        )
                        1 -> LayananTab(
                            layananList = layananList,
                            onAddLayanan = { name, price, unit ->
                                homeViewModel.addLayanan(name, price, unit)
                            },
                            onUpdateLayanan = { layanan ->
                                homeViewModel.updateLayanan(layanan)
                            },
                            onDeleteLayanan = { layanan ->
                                homeViewModel.deleteLayanan(layanan)
                            }
                        )
                        2 -> LaporanTab(
                            pesananList = pesananList
                        )
                        3 -> ProfileTab(
                            sessionManager = homeViewModel.sessionManager,
                            paymentAccounts = paymentAccounts,
                            mekanikList = mekanikList,
                            userRole = userRole,
                            onAddPaymentAccount = { m, a, h, q -> homeViewModel.addPaymentAccount(m, a, h, q) },
                            onUpdatePaymentAccount = { acc -> homeViewModel.updatePaymentAccount(acc) },
                            onDeletePaymentAccount = { acc -> homeViewModel.deletePaymentAccount(acc) },
                            onAddMekanik = { name -> homeViewModel.addMekanik(name) },
                            onUpdateMekanik = { mek -> homeViewModel.updateMekanik(mek) },
                            onDeleteMekanik = { mek -> homeViewModel.deleteMekanik(mek) },
                            onLogout = {
                                homeViewModel.logout()
                                onLogout()
                            }
                        )
                    }
                } else {
                    when (selectedTab) {
                        0 -> PesananTab(
                            pesananList = pesananList,
                            layananList = layananList,
                            paymentAccounts = paymentAccounts,
                            mekanikList = mekanikList,
                            userRole = userRole,
                            currentUserName = currentUserName,
                            onAddPesanan = { name, phone, serviceName, qty, totalPrice, paymentStatus, paymentMethod, mechanicName, date, onQueueGenerated ->
                                homeViewModel.addPesanan(name, phone, serviceName, qty, totalPrice, paymentStatus, paymentMethod, mechanicName, date, onQueueGenerated)
                            },
                            onUpdateStatus = { pesanan, status ->
                                homeViewModel.updatePesananStatus(pesanan, status)
                            },
                            onUpdatePaymentMethod = { pesanan, method, status ->
                                homeViewModel.updatePesananPaymentMethod(pesanan, method, status)
                            },
                            onDeletePesanan = { pesanan ->
                                homeViewModel.deletePesanan(pesanan)
                            }
                        )
                        1 -> LayananTab(
                            layananList = layananList,
                            onAddLayanan = { name, price, unit ->
                                homeViewModel.addLayanan(name, price, unit)
                            },
                            onUpdateLayanan = { layanan ->
                                homeViewModel.updateLayanan(layanan)
                            },
                            onDeleteLayanan = { layanan ->
                                homeViewModel.deleteLayanan(layanan)
                            }
                        )
                        2 -> PerbaikanTab(
                            perbaikanList = perbaikanList,
                            userRole = userRole,
                            currentUserName = currentUserName,
                            openNotaPolice = openNotaPolice,
                            onAddPerbaikan = { cName, cPhone, cPolice, cModel, cComplaints, pDetails, pCost, lCost, duration, status, approval, history, date ->
                                homeViewModel.addPerbaikan(cName, cPhone, cPolice, cModel, cComplaints, pDetails, pCost, lCost, duration, status, approval, history, date)
                            },
                            onUpdatePerbaikan = { item -> homeViewModel.updatePerbaikan(item) },
                            onDeletePerbaikan = { item -> homeViewModel.deletePerbaikan(item) }
                        )
                        3 -> ProfileTab(
                            sessionManager = homeViewModel.sessionManager,
                            paymentAccounts = paymentAccounts,
                            mekanikList = mekanikList,
                            userRole = userRole,
                            onAddPaymentAccount = { m, a, h, q -> homeViewModel.addPaymentAccount(m, a, h, q) },
                            onUpdatePaymentAccount = { acc -> homeViewModel.updatePaymentAccount(acc) },
                            onDeletePaymentAccount = { acc -> homeViewModel.deletePaymentAccount(acc) },
                            onAddMekanik = { name -> homeViewModel.addMekanik(name) },
                            onUpdateMekanik = { mek -> homeViewModel.updateMekanik(mek) },
                            onDeleteMekanik = { mek -> homeViewModel.deleteMekanik(mek) },
                            onLogout = {
                                homeViewModel.logout()
                                onLogout()
                            }
                        )
                    }
                }
            }
        }
    }
}
