package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.Hewan
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.launch

class HewanViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    var daftarHewan by mutableStateOf<List<Hewan>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var pesan by mutableStateOf("")
        private set

    fun muatHewan(token: String) {
        viewModelScope.launch {
            loading = true
            pesan = ""

            try {
                val response = repository.getHewan("Bearer $token")

                if (response.isSuccessful) {
                    daftarHewan = response.body()?.data ?: emptyList()

                    pesan = if (daftarHewan.isEmpty()) {
                        "Belum ada data hewan."
                    } else {
                        ""
                    }
                } else {
                    pesan = "Gagal mengambil data: ${response.code()}"
                }
            } catch (e: Exception) {
                pesan = "Koneksi gagal: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    fun tambahHewan(
        token: String,
        request: HewanRequest,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            loading = true

            try {
                val response = repository.tambahHewan(
                    "Bearer $token",
                    request
                )

                if (response.isSuccessful) {
                    onResult(true, "Hewan berhasil ditambahkan")
                } else {
                    onResult(false, "Gagal menambahkan hewan: ${response.code()}")
                }
            } catch (e: Exception) {
                onResult(false, "Koneksi gagal: ${e.message}")
            } finally {
                loading = false
            }
        }
    }

    fun editHewan(
        token: String,
        id: Int,
        request: HewanRequest,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            loading = true

            try {
                val response = repository.editHewan(
                    "Bearer $token",
                    id,
                    request
                )

                if (response.isSuccessful) {
                    onResult(true, "Data hewan berhasil diperbarui")
                } else {
                    onResult(false, "Gagal mengedit hewan: ${response.code()}")
                }
            } catch (e: Exception) {
                onResult(false, "Koneksi gagal: ${e.message}")
            } finally {
                loading = false
            }
        }
    }

    fun hapusHewan(
        token: String,
        id: Int,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            loading = true

            try {
                val response = repository.hapusHewan(
                    "Bearer $token",
                    id
                )

                if (response.isSuccessful) {
                    onResult(true, "Hewan berhasil dihapus")
                } else {
                    onResult(false, "Gagal menghapus hewan: ${response.code()}")
                }
            } catch (e: Exception) {
                onResult(false, "Koneksi gagal: ${e.message}")
            } finally {
                loading = false
            }
        }
    }
}
