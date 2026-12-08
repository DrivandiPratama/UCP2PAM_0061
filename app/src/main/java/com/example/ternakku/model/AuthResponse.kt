package com.example.ternakku.model

data class UserData(
    val id: String,
    val username: String,
    val email: String? = null
)

data class AuthResponse(
    val message: String,
    val token: String? = null,
    val user: UserData? = null,
    val data: UserData? = null
)
