package com.rifttracker.loltracker.data.remote.api

import com.rifttracker.loltracker.data.remote.dto.LeagueEntryDto
import com.rifttracker.loltracker.data.remote.dto.MatchDto
import com.rifttracker.loltracker.data.remote.dto.RiotAccountDto
import com.rifttracker.loltracker.data.remote.dto.SummonerDto
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface RiotApiService {

    @GET
    suspend fun getAccountByRiotId(@Url url: String): RiotAccountDto

    @GET
    suspend fun getSummonerByPuuid(@Url url: String): SummonerDto

    @GET
    suspend fun getLeagueEntriesByPuuid(@Url url: String): List<LeagueEntryDto>

    @GET
    suspend fun getMatchIds(
        @Url url: String,
        @Query("start") start: Int = 0,
        @Query("count") count: Int = 10,
    ): List<String>

    @GET
    suspend fun getMatch(@Url url: String): MatchDto
}
