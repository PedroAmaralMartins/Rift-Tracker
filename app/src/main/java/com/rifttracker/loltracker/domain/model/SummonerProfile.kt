package com.rifttracker.loltracker.domain.model

data class SummonerProfile(
    val puuid: String,
    val gameName: String,
    val tagLine: String,
    val profileIconId: Int,
    val summonerLevel: Long
)
