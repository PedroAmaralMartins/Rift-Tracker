package com.rifttracker.loltracker.domain.model

data class MatchDetail(
    val matchId: String,
    val participants: List<ParticipantInfo>
)

data class ParticipantInfo(
    val puuid: String,
    val summonerName: String,
    val championName: String,
    val championIconUrl: String,
    val kills: Int,
    val deaths: Int,
    val assists: Int,
    val teamID: Int,
    val isAlly: Boolean,
    val itemUrls: List<String?>
)
