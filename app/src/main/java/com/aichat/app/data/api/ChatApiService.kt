package com.aichat.app.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ChatApiService {
    @POST("chat/completions")
    suspend fun sendMessage(
        @Header("Authorization") authHeader: String,
        @Body request: ChatRequest
    ): Response<ChatResponse>

    @GET("models")
    suspend fun listModels(
        @Header("Authorization") authHeader: String
    ): Response<okhttp3.ResponseBody>
}
