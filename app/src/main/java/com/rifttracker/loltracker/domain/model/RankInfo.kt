package com.rifttracker.loltracker.domain.model

data class RankInfo(
    val tier: String,
    val division: String,
    val leaguePoints: Int,
    val wins: Int,
    val losses: Int
)

data class ProfileData(
    val summoner: SummonerProfile,
    val soloRank: RankInfo?,
    val profileIconUrl: String? = null,
    val matches: List<MatchSummary> = emptyList()
)
