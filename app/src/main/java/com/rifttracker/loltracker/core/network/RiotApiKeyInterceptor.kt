package com.rifttracker.loltracker.core.network

import okhttp3.Interceptor
import okhttp3.Response

class RiotApiKeyInterceptor(
    private val apiKey: String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestWithKey = originalRequest.newBuilder()
            .addHeader("X-Riot-Token", apiKey)
            .build()
        return chain.proceed(requestWithKey)
    }
}
