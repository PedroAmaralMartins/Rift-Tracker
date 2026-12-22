package com.rifttracker.loltracker.data.remote.api

import retrofit2.http.GET

interface DDragonApiService {
    @GET("api/versions.json")
    suspend fun getVersions(): List<String>
}
