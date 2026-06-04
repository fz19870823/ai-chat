package com.aichat.app.data.repository

import com.aichat.app.data.api.*
import com.aichat.app.data.database.dao.GeneratedImageDao
import com.aichat.app.data.database.entity.GeneratedImage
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
class ImageGenRepository @Inject constructor(
    private val generatedImageDao: GeneratedImageDao,
    private val gson: com.google.gson.Gson
) {
    fun getAllImages(): Flow<List<GeneratedImage>> {
        return generatedImageDao.getAllImages()
    }

    suspend fun insertImage(image: GeneratedImage) {
        withContext(Dispatchers.IO) {
            generatedImageDao.insertImage(image)
        }
    }

    suspend fun clearAllImages() {
        withContext(Dispatchers.IO) {
            generatedImageDao.clearAllImages()
        }
    }

    private fun getEffectiveBaseUrl(config: ApiConfig): String {
        return if (config.useSharedApi) config.chatBaseUrl else config.imageBaseUrl
    }

    private fun getEffectiveApiKey(config: ApiConfig): String {
        return if (config.useSharedApi) config.chatApiKey else config.imageApiKey
    }

    private fun ensureTrailingSlash(url: String): String {
        val trimmed = url.trim()
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    private fun isImagineModel(modelName: String): Boolean {
        return modelName.lowercase().contains("imagine")
    }

    suspend fun generateImage(
        prompt: String,
        size: String,
        n: Int,
        apiConfig: ApiConfig
    ): List<String> = withContext(Dispatchers.IO) {
        return@withContext if (isImagineModel(apiConfig.imageModelName)) {
            generateImageViaChat(prompt, apiConfig)
        } else {
            generateImageViaApi(prompt, size, n, apiConfig)
        }
    }

    private suspend fun generateImageViaChat(
        prompt: String,
        apiConfig: ApiConfig
    ): List<String> {
        val baseUrl = ensureTrailingSlash(getEffectiveBaseUrl(apiConfig))
        val apiKey = getEffectiveApiKey(apiConfig)

        if (baseUrl.isEmpty() || apiKey.isEmpty()) {
            throw IllegalArgumentException("请先配置API地址和密钥")
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(UserAgentInterceptor())
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .connectTimeout(120, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        val chatApiService = retrofit.create(ChatApiService::class.java)
        val request = ChatRequest(
            model = apiConfig.imageModelName,
            messages = listOf(Message(role = "user", content = prompt))
        )
        val response = chatApiService.sendMessage(
            authHeader = "Bearer $apiKey",
            request = request
        )

        if (response.isSuccessful) {
            val content = response.body()?.choices?.firstOrNull()?.message?.content ?: ""
            val urls = extractImageUrls(content)
            if (urls.isEmpty()) {
                throw Exception("未检测到图片: ${content.take(100)}")
            }
            return urls
        } else {
            val errorBody = response.errorBody()?.string() ?: ""
            throw Exception("图片生成失败(${response.code()}): $errorBody")
        }
    }

    private fun extractImageUrls(content: String): List<String> {
        val regex = Regex("""!\[.*?]\(([^)]+)\)""")
        return regex.findAll(content).map { it.groupValues[1] }.toList()
    }

    private suspend fun generateImageViaApi(
        prompt: String,
        size: String,
        n: Int,
        apiConfig: ApiConfig
    ): List<String> {
        val baseUrl = getEffectiveBaseUrl(apiConfig)
        val apiKey = getEffectiveApiKey(apiConfig)

        if (baseUrl.isEmpty() || apiKey.isEmpty()) {
            throw IllegalArgumentException("请先配置API地址和密钥")
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(UserAgentInterceptor())
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(ensureTrailingSlash(baseUrl))
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        val imageApiService = retrofit.create(ImageApiService::class.java)

        val request = ImageGenerationRequest(
            model = apiConfig.imageModelName,
            prompt = prompt,
            size = size,
            n = n
        )
        val response = imageApiService.generateImage(
            authHeader = "Bearer $apiKey",
            request = request
        )

        if (response.isSuccessful) {
            return response.body()?.data?.map { it.url } ?: emptyList()
        } else {
            val errorBody = response.errorBody()?.string() ?: ""
            throw Exception("图片生成失败(${response.code()}): $errorBody")
        }
    }

    suspend fun fetchModels(apiConfig: ApiConfig): Result<List<ModelInfo>> = withContext(Dispatchers.IO) {
        val baseUrl = getEffectiveBaseUrl(apiConfig)
        val apiKey = getEffectiveApiKey(apiConfig)

        if (baseUrl.isEmpty() || apiKey.isEmpty()) {
            throw IllegalArgumentException("请先配置API地址和密钥")
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(UserAgentInterceptor())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(ensureTrailingSlash(baseUrl))
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        val imageApiService = retrofit.create(ImageApiService::class.java)
        val response = imageApiService.listModels(
            authHeader = "Bearer $apiKey"
        )

        if (response.isSuccessful) {
            val body = response.body()?.string() ?: ""
            if (body.isEmpty()) {
                return@withContext Result.success(emptyList())
            }
            val modelListResponse = gson.fromJson(body, ModelListResponse::class.java)
            val rawModels = modelListResponse.getModelList().filter { model ->
                val id = model.effectiveId().lowercase()
                id.startsWith("dall-e") || id.contains("imagine")
            }.map { it.copy(id = it.effectiveId()) }
            return@withContext Result.success(rawModels)
        } else {
            val errorBody = response.errorBody()?.string() ?: ""
            return@withContext Result.failure(Exception("获取模型列表失败(${response.code()}): $errorBody"))
        }
    }
}
