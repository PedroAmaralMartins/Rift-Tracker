package com.rifttracker.loltracker.core.network

import com.rifttracker.loltracker.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

class OkHttpClientProvider {

    companion object {
        private const val TIMEOUT_SECONDS = 30L

    }

    private fun baseLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("X-Riot-Token")
        }
    }

    private val baseOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    fun createRiotApiClient(apikey: String): OkHttpClient {
        return baseOkHttpClient.newBuilder()
            .addInterceptor(RiotApiKeyInterceptor(apikey))
            .addInterceptor(baseLoggingInterceptor())
            .build()
    }

    fun createDataDragonClient(): OkHttpClient {
        return baseOkHttpClient.newBuilder()
            .addInterceptor(baseLoggingInterceptor())
            .build()
    }
}
