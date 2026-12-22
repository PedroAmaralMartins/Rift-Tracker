package com.rifttracker.loltracker.data.mapper

import com.rifttracker.loltracker.data.remote.dto.RiotAccountDto
import com.rifttracker.loltracker.data.remote.dto.SummonerDto
import com.rifttracker.loltracker.domain.model.SummonerProfile

fun RiotAccountDto.toSummonerProfile(summoner: SummonerDto): SummonerProfile {
    return SummonerProfile(
        puuid = this.puuid,
        gameName = this.gameName,
        tagLine = this.tagLine,
        profileIconId = summoner.profileIconId,
        summonerLevel = summoner.summonerLevel
    )
}
