package com.example.servisku.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val database: AppDatabase) {
    val allLayanan: Flow<List<LayananEntity>> = database.layananDao().getAllLayanan()
    val allPesanan: Flow<List<PesananEntity>> = database.pesananDao().getAllPesanan()
    val allPaymentAccounts: Flow<List<PaymentAccountEntity>> = database.paymentDao().getAllAccounts()
    val allMekanik: Flow<List<MekanikEntity>> = database.mekanikDao().getAllMekanik()
    val allPerbaikan: Flow<List<PerbaikanEntity>> = database.perbaikanDao().getAllPerbaikan()
    val allNotifications: Flow<List<NotificationEntity>> = database.notificationDao().getAllNotifications()

    suspend fun getUserByEmail(email: String): UserEntity? {
        return database.userDao().getUserByEmail(email)
    }

    suspend fun insertUser(user: UserEntity) {
        database.userDao().insertUser(user)
    }

    suspend fun insertLayanan(layanan: LayananEntity) {
        database.layananDao().insertLayanan(layanan)
    }

    suspend fun updateLayanan(layanan: LayananEntity) {
        database.layananDao().updateLayanan(layanan)
    }

    suspend fun deleteLayanan(layanan: LayananEntity) {
        database.layananDao().deleteLayanan(layanan)
    }

    suspend fun insertPesanan(pesanan: PesananEntity) {
        database.pesananDao().insertPesanan(pesanan)
    }

    suspend fun updatePesanan(pesanan: PesananEntity) {
        database.pesananDao().updatePesanan(pesanan)
    }

    suspend fun deletePesanan(pesanan: PesananEntity) {
        database.pesananDao().deletePesanan(pesanan)
    }

    suspend fun insertPaymentAccount(account: PaymentAccountEntity) {
        database.paymentDao().insertAccount(account)
    }

    suspend fun updatePaymentAccount(account: PaymentAccountEntity) {
        database.paymentDao().updateAccount(account)
    }

    suspend fun deletePaymentAccount(account: PaymentAccountEntity) {
        database.paymentDao().deleteAccount(account)
    }

    suspend fun insertMekanik(mekanik: MekanikEntity) {
        database.mekanikDao().insertMekanik(mekanik)
    }

    suspend fun updateMekanik(mekanik: MekanikEntity) {
        database.mekanikDao().updateMekanik(mekanik)
    }

    suspend fun deleteMekanik(mekanik: MekanikEntity) {
        database.mekanikDao().deleteMekanik(mekanik)
    }

    suspend fun insertPerbaikan(perbaikan: PerbaikanEntity) {
        database.perbaikanDao().insertPerbaikan(perbaikan)
    }

    suspend fun updatePerbaikan(perbaikan: PerbaikanEntity) {
        database.perbaikanDao().updatePerbaikan(perbaikan)
    }

    suspend fun deletePerbaikan(perbaikan: PerbaikanEntity) {
        database.perbaikanDao().deletePerbaikan(perbaikan)
    }

    suspend fun insertNotification(notification: NotificationEntity) {
        database.notificationDao().insertNotification(notification)
    }
}
