package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.ApiResponse
import com.example.ternakku.modeldata.Katalog
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceApiKatalog {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("api/v1/hewan")
    suspend fun getKatalog(): ApiResponse<List<Katalog>>

    @GET("api/v1/hewan/{id}")
    suspend fun getKatalogById(@Path("id") id: Int): ApiResponse<Katalog>

    @POST("api/v1/hewan")
    suspend fun tambahKatalog(@Body katalog: Katalog): ApiResponse<Katalog>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateKatalog(@Path("id") id: Int, @Body katalog: Katalog): ApiResponse<Katalog>

    @DELETE("api/v1/hewan/{id}")
    suspend fun hapusKatalog(@Path("id") id: Int): ApiResponse<String>
}