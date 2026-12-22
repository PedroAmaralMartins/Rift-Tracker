package com.rifttracker.loltracker.core.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.rifttracker.loltracker.data.remote.api.DDragonApiService
import com.rifttracker.loltracker.data.remote.api.RiotApiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

class RetrofitProvider(
    private val okHttpClientProvider: OkHttpClientProvider,
    private val riotApiKey: String
) {

    companion object {
        // O Retrofit exige uma baseUrl, mas todas as chamadas usam @Url com a URL
        // montada por RiotUrls, que escolhe o host conforme a região.
        private const val RIOT_BASE_URL = "https://americas.api.riotgames.com/"
        private const val DDRAGON_BASE_URL = "https://ddragon.leagueoflegends.com/"
    }

    private val json = Json { ignoreUnknownKeys = true }

    private val riotRetrofit = Retrofit.Builder()
        .baseUrl(RIOT_BASE_URL)
        .client(okHttpClientProvider.createRiotApiClient(riotApiKey))
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val ddragonRetrofit = Retrofit.Builder()
        .baseUrl(DDRAGON_BASE_URL)
        .client(okHttpClientProvider.createDataDragonClient())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val riotApi: RiotApiService by lazy {
        riotRetrofit.create(RiotApiService::class.java)
    }

    val ddragonApi: DDragonApiService by lazy {
        ddragonRetrofit.create(DDragonApiService::class.java)
    }
}
