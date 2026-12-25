package com.example.servisku.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.servisku.data.AppDatabase
import com.example.servisku.data.AppRepository
import com.example.servisku.data.LayananEntity
import com.example.servisku.data.MekanikEntity
import com.example.servisku.data.NotificationEntity
import com.example.servisku.data.PaymentAccountEntity
import com.example.servisku.data.PerbaikanEntity
import com.example.servisku.data.PesananEntity
import com.example.servisku.utils.NotificationHelper
import com.example.servisku.utils.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(AppDatabase.getDatabase(application))
    val sessionManager = SessionManager(application)

    val allLayanan: StateFlow<List<LayananEntity>> = repository.allLayanan.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allPesanan: StateFlow<List<PesananEntity>> = repository.allPesanan.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allPaymentAccounts: StateFlow<List<PaymentAccountEntity>> = repository.allPaymentAccounts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allMekanik: StateFlow<List<MekanikEntity>> = repository.allMekanik.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allPerbaikan: StateFlow<List<PerbaikanEntity>> = repository.allPerbaikan.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allNotifications: StateFlow<List<NotificationEntity>> = repository.allNotifications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addLayanan(name: String, price: Double, unit: String) {
        viewModelScope.launch {
            repository.insertLayanan(LayananEntity(name = name, price = price, unit = unit))
        }
    }

    fun updateLayanan(layanan: LayananEntity) {
        viewModelScope.launch {
            repository.updateLayanan(layanan)
        }
    }

    fun deleteLayanan(layanan: LayananEntity) {
        viewModelScope.launch {
            repository.deleteLayanan(layanan)
        }
    }

    fun addPaymentAccount(methodName: String, accountNumber: String, accountHolder: String, qrisId: String) {
        viewModelScope.launch {
            repository.insertPaymentAccount(PaymentAccountEntity(methodName = methodName, accountNumber = accountNumber, accountHolder = accountHolder, qrisId = qrisId))
        }
    }

    fun updatePaymentAccount(account: PaymentAccountEntity) {
        viewModelScope.launch {
            repository.updatePaymentAccount(account)
        }
    }

    fun deletePaymentAccount(account: PaymentAccountEntity) {
        viewModelScope.launch {
            repository.deletePaymentAccount(account)
        }
    }

    fun addMekanik(name: String) {
        viewModelScope.launch {
            repository.insertMekanik(MekanikEntity(name = name))
        }
    }

    fun updateMekanik(mekanik: MekanikEntity) {
        viewModelScope.launch {
            repository.updateMekanik(mekanik)
        }
    }

    fun deleteMekanik(mekanik: MekanikEntity) {
        viewModelScope.launch {
            repository.deleteMekanik(mekanik)
        }
    }

    fun addPerbaikan(
        customerName: String,
        phoneNumber: String,
        policeNumber: String,
        vehicleModel: String,
        complaints: String,
        partsDetails: String,
        partsCost: Double,
        laborCost: Double,
        estimatedDuration: String,
        status: String,
        approvalStatus: String,
        statusHistory: String,
        date: String
    ) {
        viewModelScope.launch {
            repository.insertPerbaikan(
                PerbaikanEntity(
                    customerName = customerName,
                    phoneNumber = phoneNumber,
                    policeNumber = policeNumber,
                    vehicleModel = vehicleModel,
                    complaints = complaints,
                    partsDetails = partsDetails,
                    partsCost = partsCost,
                    laborCost = laborCost,
                    estimatedDuration = estimatedDuration,
                    status = status,
                    approvalStatus = approvalStatus,
                    statusHistory = statusHistory,
                    date = date
                )
            )
        }
    }

    fun updatePerbaikan(perbaikan: PerbaikanEntity) {
        viewModelScope.launch {
            val oldItem = allPerbaikan.value.find { it.id == perbaikan.id }
            repository.updatePerbaikan(perbaikan)
            if (perbaikan.status == "Selesai" && oldItem?.status != "Selesai") {
                val title = "Servis Kendaraan Anda Telah Selesai ✅"
                val message = "Motor ${perbaikan.policeNumber} dengan Nomer Antrian [${perbaikan.policeNumber}] sudah selesai. Ketuk untuk melihat nota."
                repository.insertNotification(
                    NotificationEntity(
                        customerName = perbaikan.customerName,
                        title = title,
                        message = message,
                        referenceId = perbaikan.policeNumber,
                        date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                    )
                )
                NotificationHelper.showServiceCompletedNotification(
                    getApplication(),
                    perbaikan.policeNumber,
                    perbaikan.policeNumber,
                    perbaikan.id,
                    perbaikan.id.toInt() + 1000
                )
            }
        }
    }

    fun deletePerbaikan(perbaikan: PerbaikanEntity) {
        viewModelScope.launch {
            repository.deletePerbaikan(perbaikan)
        }
    }

    fun addPesanan(
        customerName: String,
        phoneNumber: String,
        serviceName: String,
        quantity: Int,
        totalPrice: Double,
        paymentStatus: String,
        paymentMethod: String,
        mechanicName: String,
        date: String,
        onQueueGenerated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val nextNumber = allPesanan.value.size + 1
            val queueNum = String.format(Locale.getDefault(), "GMW-%02d", nextNumber)
            repository.insertPesanan(
                PesananEntity(
                    customerName = customerName,
                    phoneNumber = phoneNumber,
                    serviceName = serviceName,
                    quantity = quantity,
                    totalPrice = totalPrice,
                    status = "Diterima",
                    paymentStatus = paymentStatus,
                    paymentMethod = paymentMethod,
                    queueNumber = queueNum,
                    mechanicName = mechanicName,
                    workSheetNumber = "LK-$queueNum",
                    policeNumber = "B 1234 GMW",
                    vehicleModel = "Sepeda Motor",
                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                )
            )
            onQueueGenerated(queueNum)
        }
    }

    fun updatePesananStatus(pesanan: PesananEntity, newStatus: String) {
        viewModelScope.launch {
            val oldStatus = pesanan.status
            val updated = pesanan.copy(status = newStatus)
            repository.updatePesanan(updated)

            if (newStatus == "Selesai" && oldStatus != "Selesai") {
                val title = "Servis Kendaraan Anda Telah Selesai ✅"
                val platNum = pesanan.policeNumber.ifBlank { "Kendaraan" }
                val message = "Motor $platNum dengan Nomer Antrian [${pesanan.queueNumber}] sudah selesai. Ketuk untuk melihat nota."
                repository.insertNotification(
                    NotificationEntity(
                        customerName = pesanan.customerName,
                        title = title,
                        message = message,
                        referenceId = pesanan.queueNumber,
                        date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                    )
                )
                NotificationHelper.showServiceCompletedNotification(
                    getApplication(),
                    platNum,
                    pesanan.queueNumber,
                    pesanan.id,
                    pesanan.id.toInt()
                )
            }
        }
    }

    fun updatePesananPayment(pesanan: PesananEntity, newPaymentStatus: String) {
        viewModelScope.launch {
            repository.updatePesanan(pesanan.copy(paymentStatus = newPaymentStatus))
        }
    }

    fun updatePesananPaymentMethod(pesanan: PesananEntity, paymentMethod: String, paymentStatus: String) {
        viewModelScope.launch {
            repository.updatePesanan(pesanan.copy(paymentMethod = paymentMethod, paymentStatus = paymentStatus))
        }
    }

    fun deletePesanan(pesanan: PesananEntity) {
        viewModelScope.launch {
            if (pesanan.status == "Selesai" || pesanan.status == "Diarsipkan") {
                repository.updatePesanan(pesanan.copy(status = "Diarsipkan"))
            } else {
                repository.deletePesanan(pesanan)
            }
        }
    }

    fun logout() {
        sessionManager.logout()
    }
}
