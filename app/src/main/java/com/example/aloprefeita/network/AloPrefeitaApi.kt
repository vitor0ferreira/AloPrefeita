package com.example.aloprefeita.network

import com.example.aloprefeita.model.Alerta
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface AloPrefeitaApi {
    // Sincronizado com a rota GET do backend (/alerts)
    @GET("alerts")
    suspend fun getAlertas(): List<Alerta>

    // Sincronizado com a rota POST do backend (/alerts)
    @Multipart
    @POST("alerts")
    suspend fun enviarAlerta(
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("category") category: RequestBody,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part("userId") userId: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<Unit>
}