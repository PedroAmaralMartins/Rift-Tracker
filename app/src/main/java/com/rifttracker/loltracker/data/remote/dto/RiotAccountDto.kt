package com.rifttracker.loltracker.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RiotAccountDto(
    val puuid: String,
    val gameName: String,
    val tagLine: String
)
