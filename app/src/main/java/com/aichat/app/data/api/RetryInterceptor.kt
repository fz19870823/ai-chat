package com.aichat.app.data.api

import kotlinx.coroutines.delay
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer
import java.io.IOException

class RetryInterceptor(
    private val maxRetries: Int = 5,
    private val initialDelayMillis: Long = 2000,
    private val isAutoRetryEnabled: () -> Boolean
) : Interceptor {

    private val rejectKeywords = listOf(
        "抱歉", "无法", "不能", "拒绝",
        "sorry", "cannot", "unable", "can't", "afraid"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        var response: Response? = null
        var exception: IOException? = null
        var retryCount = 0

        while (retryCount <= maxRetries) {
            try {
                response = chain.proceed(request)

                if (!isAutoRetryEnabled()) {
                    return response
                }

                if (isRejectResponse(response)) {
                    response.close()
                    retryCount++
                    if (retryCount > maxRetries) {
                        throw IOException("达到最大重试次数")
                    }
                    val delayMillis = initialDelayMillis * retryCount
                    Thread.sleep(delayMillis)
                    continue
                }

                return response
            } catch (e: IOException) {
                exception = e
                retryCount++
                if (retryCount > maxRetries) {
                    throw e
                }
                val delayMillis = initialDelayMillis * retryCount
                Thread.sleep(delayMillis)
            }
        }

        throw exception ?: IOException("未知错误")
    }

    private fun isRejectResponse(response: Response): Boolean {
        if (!response.isSuccessful) return false

        val responseBody = response.body ?: return false
        val source = responseBody.source()
        source.request(Long.MAX_VALUE)
        val buffer = source.buffer
        val responseString = buffer.clone().readString(Charsets.UTF_8)

        return rejectKeywords.any { keyword ->
            responseString.contains(keyword, ignoreCase = true)
        }
    }
}
