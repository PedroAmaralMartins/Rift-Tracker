package com.rifttracker.loltracker.data.mapper

import com.rifttracker.loltracker.core.util.DDragonUrls
import com.rifttracker.loltracker.data.remote.dto.MatchDto
import com.rifttracker.loltracker.domain.model.MatchSummary

fun MatchDto.toSummary(puuid: String, ddragonVersion: String): MatchSummary? {
    val me = info.participants.firstOrNull { it.puuid == puuid } ?: return null

    val itemUrls = listOf(me.item0, me.item1, me.item2, me.item3, me.item4, me.item5)
        .map { itemId ->
            itemId.takeIf { it != 0 }?.let { DDragonUrls.item(ddragonVersion, itemId) }
        }

    return MatchSummary(
        id = metadata.matchId,
        championName = me.championName,
        championIconUrl = DDragonUrls.championIcon(ddragonVersion, me.championName),
        win = me.win,
        kills = me.kills,
        deaths = me.deaths,
        assists = me.assists,
        durationSeconds = info.gameDuration,
        playedAt = info.gameEndTimestamp ?: info.gameCreation,
        itemUrls = itemUrls,
    )
}
