package com.rifttracker.loltracker.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MatchDto(
    val metadata: MatchMetadataDto,
    val info: MatchInfoDto,
)

@Serializable
data class MatchMetadataDto(
    val matchId: String,
)

@Serializable
data class MatchInfoDto(
    val gameCreation: Long,
    val gameEndTimestamp: Long? = null,
    val gameDuration: Long,
    val participants: List<ParticipantDto>,
)

@Serializable
data class ParticipantDto(
    val puuid: String,
    val riotIdGameName: String? = null,
    val championName: String,
    val kills: Int,
    val deaths: Int,
    val assists: Int,
    val win: Boolean,
    val teamId: Int,
    val item0: Int,
    val item1: Int,
    val item2: Int,
    val item3: Int,
    val item4: Int,
    val item5: Int,
)
