package com.aichat.app.data.repository

import com.aichat.app.data.api.*
import com.aichat.app.data.database.dao.ChatMessageDao
import com.aichat.app.data.database.entity.ChatMessage
import com.aichat.app.data.datastore.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val chatMessageDao: ChatMessageDao,
    private val gson: com.google.gson.Gson
) {
    /** Retrofit 要求 baseUrl 以 / 结尾 */
    private fun ensureTrailingSlash(url: String): String {
        val trimmed = url.trim()
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    fun getAllMessages(): Flow<List<ChatMessage>> {
        return chatMessageDao.getAllMessages()
    }

    suspend fun insertMessage(message: ChatMessage) {
        withContext(Dispatchers.IO) {
            chatMessageDao.insertMessage(message)
        }
    }

    suspend fun clearAllMessages() {
        withContext(Dispatchers.IO) {
            chatMessageDao.clearAllMessages()
        }
    }

    suspend fun sendMessage(
        messages: List<ChatMessage>,
        apiConfig: ApiConfig,
        autoRetryEnabled: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        if (apiConfig.chatBaseUrl.isEmpty() || apiConfig.chatApiKey.isEmpty()) {
            throw IllegalArgumentException("请先配置API地址和密钥")
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val retryInterceptor = RetryInterceptor(
            isAutoRetryEnabled = { autoRetryEnabled }
        )

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(UserAgentInterceptor())
            .addInterceptor(retryInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(ensureTrailingSlash(apiConfig.chatBaseUrl))
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        val chatApiService = retrofit.create(ChatApiService::class.java)

        val requestMessages = messages.map {
            Message(role = it.role, content = it.content)
        }

        val request = ChatRequest(
            model = apiConfig.chatModelName,
            messages = requestMessages
        )
        val response = chatApiService.sendMessage(
            authHeader = "Bearer ${apiConfig.chatApiKey}",
            request = request
        )

        if (response.isSuccessful) {
            response.body()?.choices?.firstOrNull()?.message?.content ?: ""
        } else {
            throw Exception("请求失败: ${response.code()}")
        }
    }

    suspend fun fetchModels(apiConfig: ApiConfig): Result<List<ModelInfo>> = withContext(Dispatchers.IO) {
        android.util.Log.d("ChatRepo", "fetchModels called, baseUrl=${apiConfig.chatBaseUrl}, apiKey length=${apiConfig.chatApiKey.length}")
        if (apiConfig.chatBaseUrl.isEmpty() || apiConfig.chatApiKey.isEmpty()) {
            throw IllegalArgumentException("请先配置API地址和密钥")
        }

        val baseUrl = ensureTrailingSlash(apiConfig.chatBaseUrl)
        android.util.Log.d("ChatRepo", "baseUrl after normalize: $baseUrl")

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(UserAgentInterceptor())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(ensureTrailingSlash(apiConfig.chatBaseUrl))
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        val chatApiService = retrofit.create(ChatApiService::class.java)
        val response = chatApiService.listModels(
            authHeader = "Bearer ${apiConfig.chatApiKey}"
        )

        android.util.Log.d("ChatRepo", "listModels: code=${response.code()}, success=${response.isSuccessful}")

        if (response.isSuccessful) {
            val body = response.body()?.string() ?: ""
            android.util.Log.d("ChatRepo", "listModels body length=${body.length}, preview=${body.take(200)}")

            if (body.isEmpty()) {
                Result.success(emptyList())
            } else {
                try {
                    val modelListResponse = gson.fromJson(body, ModelListResponse::class.java)
                    val models = modelListResponse.getModelList()
                    android.util.Log.d("ChatRepo", "Parsed ${models.size} models from response")

                    val rawModels = models.filter { model ->
                        val id = model.effectiveId().lowercase()
                        !id.startsWith("dall-e") &&
                            !id.startsWith("tts-") &&
                            !id.startsWith("whisper-") &&
                            !id.contains("imagine")
                    }.map { it.copy(id = it.effectiveId()) }

                    android.util.Log.d("ChatRepo", "After filter: ${rawModels.size} models, ids=${rawModels.map { it.id }}")
                    Result.success(rawModels)
                } catch (e: Exception) {
                    android.util.Log.e("ChatRepo", "Parse error", e)
                    Result.failure(Exception("解析模型列表失败: ${e.message}"))
                }
            }
        } else {
            val errorBody = response.errorBody()?.string() ?: ""
            android.util.Log.e("ChatRepo", "listModels error: code=${response.code()}, body=$errorBody")
            Result.failure(Exception("获取模型列表失败(${response.code()}): $errorBody"))
        }
    }
}
