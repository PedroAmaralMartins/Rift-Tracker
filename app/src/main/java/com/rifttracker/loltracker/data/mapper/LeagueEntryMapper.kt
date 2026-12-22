package com.rifttracker.loltracker.data.mapper

import com.rifttracker.loltracker.data.remote.dto.LeagueEntryDto
import com.rifttracker.loltracker.domain.model.RankInfo

fun LeagueEntryDto.toDomain() = RankInfo(
    tier = tier,
    division = rank,
    leaguePoints = leaguePoints,
    wins = wins,
    losses = losses,
)
