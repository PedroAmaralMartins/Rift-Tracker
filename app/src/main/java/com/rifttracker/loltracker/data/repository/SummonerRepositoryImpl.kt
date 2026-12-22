package com.rifttracker.loltracker.data.repository

import android.util.Log
import com.rifttracker.loltracker.core.network.DDragonVersionProvider
import com.rifttracker.loltracker.core.network.NetworkResult
import com.rifttracker.loltracker.core.network.safeApiCall
import com.rifttracker.loltracker.core.result.ApiResult
import com.rifttracker.loltracker.core.result.flatMapSuspend
import com.rifttracker.loltracker.core.result.map
import com.rifttracker.loltracker.core.util.DDragonUrls
import com.rifttracker.loltracker.core.util.RiotUrls
import com.rifttracker.loltracker.data.mapper.toDomain
import com.rifttracker.loltracker.data.mapper.toMatchDetail
import com.rifttracker.loltracker.data.mapper.toSummary
import com.rifttracker.loltracker.data.mapper.toSummonerProfile
import com.rifttracker.loltracker.data.remote.api.RiotApiService
import com.rifttracker.loltracker.domain.model.MatchDetail
import com.rifttracker.loltracker.domain.model.MatchSummary
import com.rifttracker.loltracker.domain.model.RankInfo
import com.rifttracker.loltracker.domain.model.RiotRegion
import com.rifttracker.loltracker.domain.model.SummonerProfile
import com.rifttracker.loltracker.domain.repository.SummonerRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class SummonerRepositoryImpl(
    private val riotApiService: RiotApiService,
    private val ddragonVersionProvider: DDragonVersionProvider,
) : SummonerRepository {

    companion object {
        private const val ERROR_404 = 404
        private const val QUEUE_SOLO_5X5 = "RANKED_SOLO_5x5"
        private const val MAX_CONCURRENT_MATCH_REQUESTS = 4
    }

    private data class RiotIdKey(
        val region: RiotRegion,
        val gameName: String,
        val tagLine: String,
    )

    private val matchSemaphore = Semaphore(MAX_CONCURRENT_MATCH_REQUESTS)
    private val summonerCache = mutableMapOf<RiotIdKey, SummonerProfile>()

    private fun <T> NetworkResult<T>.toApiResult(): ApiResult<T> = when (this) {
        is NetworkResult.Success -> ApiResult.Success(data)
        is NetworkResult.Error -> if (code == ERROR_404) {
            ApiResult.NotFound
        } else {
            ApiResult.Error(message, code)
        }
    }

    override suspend fun getSummonerByRiotId(
        gameName: String,
        tagLine: String,
        region: RiotRegion,
    ): ApiResult<SummonerProfile> {
        val cacheKey = RiotIdKey(region, gameName.lowercase(), tagLine.lowercase())
        summonerCache[cacheKey]?.let { return ApiResult.Success(it) }

        val accountUrl = RiotUrls.accountByRiotId(region, gameName, tagLine)

        val accountResult = safeApiCall {
            riotApiService.getAccountByRiotId(accountUrl)
        }.toApiResult()

        return accountResult.flatMapSuspend { accountDto ->
            val summonerUrl = RiotUrls.summonerByPuuid(region, accountDto.puuid)
            val summonerResult = safeApiCall {
                riotApiService.getSummonerByPuuid(summonerUrl)
            }.toApiResult()

            summonerResult.map { summonerDto -> accountDto.toSummonerProfile(summonerDto) }
        }.also { result ->
            if (result is ApiResult.Success) summonerCache[cacheKey] = result.data
        }
    }

    override suspend fun getSoloRank(
        puuid: String,
        region: RiotRegion,
    ): ApiResult<RankInfo?> {
        val leagueUrl = RiotUrls.leagueByPuuid(region, puuid)
        return safeApiCall {
            riotApiService.getLeagueEntriesByPuuid(leagueUrl)
                .firstOrNull { it.queueType == QUEUE_SOLO_5X5 }
                ?.toDomain()
        }.toApiResult()
    }

    override suspend fun getProfileIconUrl(iconId: Int): ApiResult<String> =
        safeApiCall {
            val version = ddragonVersionProvider.getVersion()
            DDragonUrls.profileIcon(version, iconId)
        }.toApiResult()

    override suspend fun getMatchHistory(
        puuid: String,
        region: RiotRegion,
        count: Int,
    ): ApiResult<List<MatchSummary>> =
        safeApiCall { ddragonVersionProvider.getVersion() }
            .toApiResult()
            .flatMapSuspend { version ->
                val matchIdsUrl = RiotUrls.matchIdsByPuuid(region, puuid)
                safeApiCall { riotApiService.getMatchIds(matchIdsUrl, count = count) }
                    .toApiResult()
                    .flatMapSuspend { ids ->
                        val matches = coroutineScope {
                            ids.map { id ->
                                async { fetchMatchSummary(id, puuid, region, version) }
                            }.awaitAll().filterNotNull()
                        }
                        ApiResult.Success(matches)
                    }
            }

    private suspend fun fetchMatchSummary(
        matchId: String,
        puuid: String,
        region: RiotRegion,
        version: String,
    ): MatchSummary? {
        val matchUrl = RiotUrls.matchById(region, matchId)
        return when (val result = safeApiCall {
            matchSemaphore.withPermit { riotApiService.getMatch(matchUrl) }
        }) {
            is NetworkResult.Success -> result.data.toSummary(puuid, version)
            is NetworkResult.Error -> {
                Log.e(
                    "MatchRepository",
                    "Erro ao buscar partida $matchId [${result.code}]: ${result.message}",
                )
                null
            }
        }
    }

    override suspend fun getMatchDetail(
        matchId: String,
        myPuuid: String,
        region: RiotRegion,
    ): ApiResult<MatchDetail> =
        safeApiCall { ddragonVersionProvider.getVersion() }
            .toApiResult()
            .flatMapSuspend { version ->
                val matchUrl = RiotUrls.matchById(region, matchId)
                safeApiCall { riotApiService.getMatch(matchUrl) }
                    .toApiResult()
                    .map { matchDto -> matchDto.toMatchDetail(myPuuid, version) }
            }
}
