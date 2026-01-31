package com.hanee.medicinereminder.data.api

import com.hanee.medicinereminder.data.model.*
import retrofit2.Response
import retrofit2.http.*
import com.hanee.medicinereminder.data.model.AuthResponse

interface ApiService {

    // ---------- AUTH ----------
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("auth/register")
    suspend fun signup(
        @Body request: SignupRequest
    ): Response<AuthResponse>

    // ---------- MEDICINE ----------
    @POST("medicine")
    suspend fun addMedicine(
        @Header("Authorization") token: String,
        @Body medicine: Medicine
    ): Response<Medicine>

    @GET("medicine")
    suspend fun getMedicines(
        @Header("Authorization") token: String
    ): Response<List<Medicine>>

    @GET("medicine/day/{day}")
    suspend fun getMedicinesByDay(
        @Header("Authorization") token: String,
        @Path("day") day: String
    ): Response<List<Medicine>>

    @DELETE("medicine/{id}")
    suspend fun deleteMedicine(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Unit>

    // ---------- DOCUMENT ----------
    @Multipart
    @POST("documents")
    suspend fun uploadDocument(
        @Header("Authorization") token: String,
        @Part("name") name: okhttp3.RequestBody,
        @Part file: okhttp3.MultipartBody.Part
    ): Response<Document>

    @GET("documents")
    suspend fun getDocuments(
        @Header("Authorization") token: String
    ): Response<List<Document>>

    @DELETE("documents/{id}")
    suspend fun deleteDocument(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Unit>

    @PUT("medicine/taken/{id}")
    suspend fun reduceMedicine(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Medicine>


}
