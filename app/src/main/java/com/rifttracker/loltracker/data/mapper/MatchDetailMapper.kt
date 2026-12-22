package com.rifttracker.loltracker.data.mapper

import com.rifttracker.loltracker.core.util.DDragonUrls
import com.rifttracker.loltracker.data.remote.dto.MatchDto
import com.rifttracker.loltracker.data.remote.dto.ParticipantDto
import com.rifttracker.loltracker.domain.model.MatchDetail
import com.rifttracker.loltracker.domain.model.ParticipantInfo

fun MatchDto.toMatchDetail(myPuuid: String, version: String): MatchDetail {
    val myTeamId = info.participants.first { it.puuid == myPuuid }.teamId

    return MatchDetail(
        matchId = metadata.matchId,
        participants = info.participants.map { it.toParticipantInfo(myTeamId, version) }
    )
}

private fun ParticipantDto.toParticipantInfo(myTeamId: Int, version: String): ParticipantInfo {
    val itemIds = listOf(item0, item1, item2, item3, item4, item5)

    return ParticipantInfo(
        puuid = puuid,
        summonerName = riotIdGameName ?: "?",
        championName = championName,
        championIconUrl = DDragonUrls.championIcon(version, championName),
        kills = kills,
        deaths = deaths,
        assists = assists,
        teamID = teamId,
        isAlly = teamId == myTeamId,
        itemUrls = itemIds.map { id -> if (id == 0) null else DDragonUrls.item(version, id) }
    )
}
