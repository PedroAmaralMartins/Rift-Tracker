package com.rifttracker.loltracker.domain.repository

import com.rifttracker.loltracker.core.result.ApiResult
import com.rifttracker.loltracker.domain.model.MatchDetail
import com.rifttracker.loltracker.domain.model.MatchSummary
import com.rifttracker.loltracker.domain.model.RankInfo
import com.rifttracker.loltracker.domain.model.RiotRegion
import com.rifttracker.loltracker.domain.model.SummonerProfile

interface SummonerRepository {
    suspend fun getSummonerByRiotId(
        gameName: String,
        tagLine: String,
        region: RiotRegion,
    ): ApiResult<SummonerProfile>

    suspend fun getSoloRank(
        puuid: String,
        region: RiotRegion,
    ): ApiResult<RankInfo?>

    suspend fun getProfileIconUrl(
        iconId: Int,
    ): ApiResult<String>

    suspend fun getMatchHistory(
        puuid: String,
        region: RiotRegion,
        count: Int = 10,
    ): ApiResult<List<MatchSummary>>

    suspend fun getMatchDetail(
        matchId: String,
        myPuuid: String,
        region: RiotRegion,
    ): ApiResult<MatchDetail>
}
