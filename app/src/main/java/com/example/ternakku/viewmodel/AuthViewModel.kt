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

class AuthViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    var loading by mutableStateOf(false)
        private set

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
                            body?.message ?: "Token tidak ditemukan",
                            null
                        )
                    }
                } else {
                    onResult(
                        false,
                        "Login gagal: ${response.code()}",
                        null
                    )
                }
            } catch (e: Exception) {
                onResult(
                    false,
                    e.message ?: "Terjadi kesalahan",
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
                        "Registrasi gagal: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                onResult(
                    false,
                    e.message ?: "Terjadi kesalahan"
                )
            } finally {
                loading = false
            }
        }
    }
}
