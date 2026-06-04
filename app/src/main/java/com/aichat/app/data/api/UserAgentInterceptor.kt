package com.aichat.app.data.api

import okhttp3.Interceptor
import okhttp3.Response

/**
 * 注入浏览器 User-Agent，ai.fzserver.top 等 Grok 代理需要浏览器 UA
 */
class UserAgentInterceptor : Interceptor {
    companion object {
        const val BROWSER_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("User-Agent", BROWSER_UA)
            .build()
        return chain.proceed(request)
    }
}
