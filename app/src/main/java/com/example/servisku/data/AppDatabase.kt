package com.example.servisku.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.servisku.utils.SecurityUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Database(entities = [UserEntity::class, LayananEntity::class, PesananEntity::class, PaymentAccountEntity::class, MekanikEntity::class, PerbaikanEntity::class, NotificationEntity::class], version = 20, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun layananDao(): LayananDao
    abstract fun pesananDao(): PesananDao
    abstract fun paymentDao(): PaymentDao
    abstract fun mekanikDao(): MekanikDao
    abstract fun perbaikanDao(): PerbaikanDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "servisku_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateSeedData(database)
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        if (database.layananDao().getLayananCount() == 0) {
                            populateSeedData(database)
                        }
                    }
                }
            }

            suspend fun populateSeedData(database: AppDatabase) {
                val userDao = database.userDao()
                val layananDao = database.layananDao()
                val pesananDao = database.pesananDao()
                val paymentDao = database.paymentDao()
                val mekanikDao = database.mekanikDao()

                // Default users with fixed login info
                val hashedPass = SecurityUtils.hashSha256("123456")
                if (userDao.getUserByEmail("pemilik@ganyong.com") == null) {
                    userDao.insertUser(UserEntity(email = "pemilik@ganyong.com", name = "Bapak Pemilik (Owner)", password = hashedPass, role = "PEMILIK"))
                }
                if (userDao.getUserByEmail("bengkel@ganyong.com") == null) {
                    userDao.insertUser(UserEntity(email = "bengkel@ganyong.com", name = "Admin Ganyong", password = hashedPass, role = "BENGKEL"))
                }
                if (userDao.getUserByEmail("fikri@gmail.com") == null) {
                    userDao.insertUser(UserEntity(email = "fikri@gmail.com", name = "Fikri Susanto", password = hashedPass, role = "PELANGGAN"))
                }

                // Default Mechanics
                if (mekanikDao.getMekanikCount() == 0) {
                    mekanikDao.insertMekanik(MekanikEntity(name = "Reiki Indi Prabudita"))
                    mekanikDao.insertMekanik(MekanikEntity(name = "Hufas"))
                }

                // Default Payment Accounts if empty
                if (paymentDao.getAccountCount() == 0) {
                    paymentDao.insertAccount(PaymentAccountEntity(methodName = "DANA", accountNumber = "0812-3456-7890", accountHolder = "REIKI INDI PRABUDITA"))
                    paymentDao.insertAccount(PaymentAccountEntity(methodName = "QRIS", accountNumber = "GMW-QRIS-001", accountHolder = "REIKI INDI PRABUDITA", qrisId = "GMW-QRIS-001"))
                    paymentDao.insertAccount(PaymentAccountEntity(methodName = "Bank BNI", accountNumber = "2078635302", accountHolder = "REIKI INDI PRABUDITA"))
                    paymentDao.insertAccount(PaymentAccountEntity(methodName = "Bank BCA", accountNumber = "7006285511", accountHolder = "REIKI INDI PRABUDITA"))
                }

                // Layanan & Suku Cadang Lengkap
                val layananList = listOf(
                    LayananEntity(name = "Servis Berat - Turun Mesin (Overhaul)", price = 250000.0, unit = "paket"),
                    LayananEntity(name = "Servis Berat - Skir Klep & Cleaning Blok", price = 150000.0, unit = "paket"),
                    LayananEntity(name = "Servis Sedang - Servis CVT / V-Belt", price = 65000.0, unit = "paket"),
                    LayananEntity(name = "Servis Sedang - Ganti Kampas Rem", price = 35000.0, unit = "pasang"),
                    LayananEntity(name = "Servis Ringan - Pembersihan Injektor/Karbu", price = 45000.0, unit = "paket"),
                    LayananEntity(name = "Servis Ringan - Setel Rem & Rantai", price = 20000.0, unit = "paket"),
                    LayananEntity(name = "Tune Up", price = 75000.0, unit = "paket"),
                    LayananEntity(name = "Tambah Angin", price = 5000.0, unit = "ban"),
                    LayananEntity(name = "Tambal Ban", price = 15000.0, unit = "ban"),
                    LayananEntity(name = "Ganti Oli - Oli Honda MPX1", price = 55000.0, unit = "botol"),
                    LayananEntity(name = "Ganti Oli - Oli Honda MPX2", price = 55000.0, unit = "botol"),
                    LayananEntity(name = "Ganti Oli - Oli Yamaha RS4GP", price = 110000.0, unit = "botol"),
                    LayananEntity(name = "Ganti Oli - Oli Suzuki R5000", price = 50000.0, unit = "botol"),
                    LayananEntity(name = "Ganti Oli - Oli Kawasaki Motul 10W-40", price = 140000.0, unit = "botol"),
                    LayananEntity(name = "Ganti Oli - Oli Shell Advance AX7", price = 60000.0, unit = "botol"),
                    LayananEntity(name = "Ganti Oli - Oli Federal Matic 30", price = 45000.0, unit = "botol")
                )

                layananList.forEach { layanan ->
                    layananDao.insertLayanan(layanan)
                }

                if (database.pesananDao().getPesananCount() == 0) {
                    val pesananFikri = PesananEntity(
                        customerName = "Fikri Susanto",
                        phoneNumber = "081234567890",
                        serviceName = "Tune Up",
                        quantity = 1,
                        totalPrice = 75000.0,
                        status = "Diterima",
                        paymentStatus = "Belum Bayar",
                        paymentMethod = "-",
                        queueNumber = "GMW-01",
                        mechanicName = "Reiki Indi Prabudita",
                        workSheetNumber = "LK-GMW-01",
                        policeNumber = "B 1234 ABC",
                        vehicleModel = "Honda Beat",
                        date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    )
                    pesananDao.insertPesanan(pesananFikri)
                }
            }
        }
    }
}
