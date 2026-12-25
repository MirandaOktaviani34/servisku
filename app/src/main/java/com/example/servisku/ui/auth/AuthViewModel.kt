package com.example.servisku.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.servisku.data.AppDatabase
import com.example.servisku.data.AppRepository
import com.example.servisku.data.UserEntity
import com.example.servisku.utils.SecurityUtils
import com.example.servisku.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(AppDatabase.getDatabase(application))
    private val sessionManager = SessionManager(application)

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _registerError = MutableStateFlow<String?>(null)
    val registerError: StateFlow<String?> = _registerError.asStateFlow()

    private val _registerSuccess = MutableStateFlow(false)
    val registerSuccess: StateFlow<Boolean> = _registerSuccess.asStateFlow()

    fun login(email: String, pass: String, onResult: (Boolean) -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            _loginError.value = "Semua kolom harus diisi"
            onResult(false)
            return
        }

        viewModelScope.launch {
            val user = repository.getUserByEmail(email.trim())
            val hashedPassword = SecurityUtils.hashSha256(pass)
            if (user != null && user.password == hashedPassword) {
                sessionManager.isLoggedIn = true
                sessionManager.userEmail = user.email
                sessionManager.userName = user.name
                sessionManager.userRole = user.role
                _loginError.value = null
                onResult(true)
            } else {
                _loginError.value = "Email atau password salah"
                onResult(false)
            }
        }
    }

    fun forgotPassword(email: String, newPass: String, onResult: (Boolean, String) -> Unit) {
        if (email.isBlank() || newPass.isBlank()) {
            onResult(false, "Email dan password baru harus diisi")
            return
        }
        if (newPass.length < 6) {
            onResult(false, "Password baru minimal 6 karakter")
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByEmail(email.trim())
            if (user != null) {
                val hashed = SecurityUtils.hashSha256(newPass)
                val updatedUser = user.copy(password = hashed)
                repository.insertUser(updatedUser)
                onResult(true, "Sandi baru berhasil dibuat! Notifikasi: Silakan masuk dengan sandi baru.")
            } else {
                onResult(false, "Email tidak terdaftar di sistem.")
            }
        }
    }

    fun googleSignIn(email: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val lowerEmail = email.trim().lowercase()

            // Auto-detect role based on user name/email rules:
            // - Reiki / pemilik -> PEMILIK
            // - Hufas / bengkel / admin -> BENGKEL
            // - Others -> PELANGGAN
            val assignedRole = when {
                lowerEmail.contains("reiki") || lowerEmail.contains("pemilik") -> "PEMILIK"
                lowerEmail.contains("hufas") || lowerEmail.contains("bengkel") || lowerEmail.contains("admin") -> "BENGKEL"
                else -> "PELANGGAN"
            }

            val realName = when {
                lowerEmail.contains("reiki") -> "Reiki Indi Prabudita"
                lowerEmail.contains("hufas") -> "Hufas Setiawan"
                else -> email.substringBefore("@").replaceFirstChar { it.uppercase() }
            }

            var user = repository.getUserByEmail(email.trim())
            if (user == null) {
                val newUser = UserEntity(
                    email = email.trim(),
                    name = realName,
                    password = SecurityUtils.hashSha256("google123"),
                    role = assignedRole
                )
                repository.insertUser(newUser)
                user = newUser
            } else {
                // Keep updated role
                val updatedUser = user.copy(role = assignedRole, name = realName)
                repository.insertUser(updatedUser)
                user = updatedUser
            }

            sessionManager.isLoggedIn = true
            sessionManager.userEmail = user.email
            sessionManager.userName = user.name
            sessionManager.userRole = user.role
            onResult(true)
        }
    }

    fun register(
        name: String,
        email: String,
        pass: String,
        confirmPass: String,
        role: String,
        onResult: (Boolean) -> Unit
    ) {
        if (name.isBlank() || email.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            _registerError.value = "Semua kolom harus diisi"
            onResult(false)
            return
        }

        if (!SecurityUtils.isValidEmail(email)) {
            _registerError.value = "Format email tidak valid"
            onResult(false)
            return
        }

        if (pass.length < 6) {
            _registerError.value = "Password minimal 6 karakter"
            onResult(false)
            return
        }

        if (pass != confirmPass) {
            _registerError.value = "Dua password harus sama"
            onResult(false)
            return
        }

        viewModelScope.launch {
            val existingUser = repository.getUserByEmail(email.trim())
            if (existingUser != null) {
                _registerError.value = "Email yang sudah pernah dipakai tidak boleh daftar lagi"
                onResult(false)
                return@launch
            }

            val hashed = SecurityUtils.hashSha256(pass)
            val newUser = UserEntity(
                email = email.trim(),
                name = name.trim(),
                password = hashed,
                role = role
            )
            repository.insertUser(newUser)
            _registerError.value = null
            _registerSuccess.value = true
            onResult(true)
        }
    }

    fun clearErrors() {
        _loginError.value = null
        _registerError.value = null
    }
}
