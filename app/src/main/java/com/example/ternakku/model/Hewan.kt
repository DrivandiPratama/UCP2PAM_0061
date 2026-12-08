package com.example.ternakku.model

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Int,
    val status: String
)

data class HewanResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan>
)

data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan
)
