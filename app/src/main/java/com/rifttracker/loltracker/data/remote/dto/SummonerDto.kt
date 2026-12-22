package com.rifttracker.loltracker.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SummonerDto(
    val puuid: String,
    val profileIconId: Int,
    val summonerLevel: Long
)
