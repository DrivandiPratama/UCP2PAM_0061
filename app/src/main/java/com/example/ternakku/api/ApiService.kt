package com.example.ternakku.api

import com.example.ternakku.model.AuthResponse
import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.model.HewanResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Header
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.model.HewanSingleResponse
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.DELETE
import okhttp3.ResponseBody

interface ApiService {

    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("api/v1/hewan")
    suspend fun getHewan(
        @Header("Authorization") token: String
    ): Response<HewanResponse>

    @POST("api/v1/hewan")
    suspend fun tambahHewan(
        @Header("Authorization") token: String,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @PUT("api/v1/hewan/{id}")
    suspend fun editHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @DELETE("api/v1/hewan/{id}")
    suspend fun hapusHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ResponseBody>
}
