
package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.launch
import java.io.IOException

class AuthViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    var loading by mutableStateOf(false)
        private set

    private fun pesanError(kode: Int): String {
        return when (kode) {
            400 -> "Data yang dimasukkan tidak valid"
            401 -> "Email atau password salah"
            403 -> "Anda tidak memiliki akses"
            404 -> "Layanan tidak ditemukan"
            409 -> "Email sudah terdaftar"
            503 -> "Database belum terhubung. Silakan coba lagi nanti"
            in 500..599 -> "Terjadi kesalahan pada server"
            else -> "Permintaan gagal. Silakan coba lagi"
        }
    }

    private fun pesanKoneksi(e: Exception): String {
        return when (e) {
            is IOException ->
                "Server tidak dapat dihubungi. Periksa koneksi backend"
            else ->
                "Terjadi kesalahan. Silakan coba lagi"
        }
    }

    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String, String?) -> Unit
    ) {
        viewModelScope.launch {
            loading = true

            try {
                val response = repository.login(
                    LoginRequest(email, password)
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    val token = body?.token

                    if (!token.isNullOrBlank()) {
                        onResult(true, body.message, token)
                    } else {
                        onResult(
                            false,
                            "Token login tidak ditemukan",
                            null
                        )
                    }
                } else {
                    onResult(
                        false,
                        pesanError(response.code()),
                        null
                    )
                }
            } catch (e: Exception) {
                onResult(
                    false,
                    pesanKoneksi(e),
                    null
                )
            } finally {
                loading = false
            }
        }
    }

    fun register(
        username: String,
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            loading = true

            try {
                val response = repository.register(
                    RegisterRequest(username, email, password)
                )

                if (response.isSuccessful) {
                    onResult(
                        true,
                        response.body()?.message ?: "Registrasi berhasil"
                    )
                } else {
                    onResult(
                        false,
                        pesanError(response.code())
                    )
                }
            } catch (e: Exception) {
                onResult(
                    false,
                    pesanKoneksi(e)
                )
            } finally {
                loading = false
            }
        }
    }
}
