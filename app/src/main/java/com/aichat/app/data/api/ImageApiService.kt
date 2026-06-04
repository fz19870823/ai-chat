package com.aichat.app.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ImageApiService {
    @POST("images/generations")
    suspend fun generateImage(
        @Header("Authorization") authHeader: String,
        @Body request: ImageGenerationRequest
    ): Response<ImageGenerationResponse>

    @GET("models")
    suspend fun listModels(
        @Header("Authorization") authHeader: String
    ): Response<okhttp3.ResponseBody>
}
