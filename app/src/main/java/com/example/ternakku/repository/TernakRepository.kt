package com.example.ternakku.repository

import com.example.ternakku.api.ApiService
import com.example.ternakku.model.*

class TernakRepository(
    private val apiService: ApiService
) {
    suspend fun login(request: LoginRequest) =
        apiService.login(request)

    suspend fun register(request: RegisterRequest) =
        apiService.register(request)

    suspend fun getHewan(token: String) =
        apiService.getHewan(token)

    suspend fun tambahHewan(
        token: String,
        request: HewanRequest
    ) = apiService.tambahHewan(token, request)

    suspend fun editHewan(
        token: String,
        id: Int,
        request: HewanRequest
    ) = apiService.editHewan(token, id, request)

    suspend fun hapusHewan(
        token: String,
        id: Int
    ) = apiService.hapusHewan(token, id)
}
